package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.BillingTerm
import com.example.myapplication.portal.InstallmentItem
import com.example.myapplication.portal.Payment
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.ScreenHeader
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.buildReceiptPdfSpec
import com.example.myapplication.ui.portal.buildTermSoaPdfSpec
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private enum class FinanceTabMode(val label: String) {
    Breakdown("Breakdown"),
    Payments("Payments"),
    History("Past Terms"),
}

/**
 * Revamped Student Tuition & Finance screen in a distinct Material 3 Expressive Tonal Atelier flavor:
 * - Sculpted NotchShape tonal account card (Cobalt when balance due, Mint when settled) with
 *   a 10-lobe starburst completion seal and wavy LinearWavyProgressIndicator
 * - Shape-morphing semester switcher pills (`KoMorphChip`) for instant current & previous semester lookup
 * - Connected `KoSegmentedTrack` switching between Breakdown (installment milestones + fee chart + split planner),
 *   Payments (tappable receipts), and Past Terms (side-by-side semester billing archive with one-tap SOA PDF)
 * - Built-in native A4 Statement of Account (SOA) PDF viewer sheet with external viewer & share actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFinanceScreen(
    data: StudentPortalData,
    innerPadding: PaddingValues,
    account: PortalAccount = PortalDirectory.resolve("2024-00123"),
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()

    val billingTerms = remember(data) { data.effectiveBillingTerms }
    var selectedTermId by rememberSaveable(billingTerms.firstOrNull()?.id) {
        mutableStateOf(billingTerms.firstOrNull()?.id ?: "current")
    }
    val activeTerm = billingTerms.firstOrNull { it.id == selectedTermId } ?: billingTerms.first()

    var tabMode by rememberSaveable { mutableStateOf(FinanceTabMode.Breakdown) }
    var splitCount by rememberSaveable { mutableIntStateOf(2) }
    var copiedAccountId by remember { mutableStateOf(false) }
    var selectedPaymentRef by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSoaTermId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedPayment = activeTerm.payments.firstOrNull { it.reference == selectedPaymentRef }
        ?: data.payments.firstOrNull { it.reference == selectedPaymentRef }
    val activeSoaTerm = activeSoaTermId?.let { id ->
        billingTerms.firstOrNull { it.id == id } ?: activeTerm
    }

    PortalPage(innerPadding) {
        ScreenHeader(
            eyebrow = "Student account",
            title = "Tuition & finance",
            subtitle = activeTerm.termFull,
        )

        // 1. Shape-morphing Semester Switcher (Current + Previous Billings)
        if (billingTerms.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                billingTerms.forEach { term ->
                    KoMorphChip(
                        label = term.termLabel,
                        selected = term.id == activeTerm.id,
                        onClick = {
                            selectedTermId = term.id
                            if (tabMode == FinanceTabMode.History) {
                                tabMode = FinanceTabMode.Breakdown
                            }
                        },
                        icon = if (term.isSettled) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                    )
                }
            }
        }

        // 2. Sculpted Material 3 Expressive Tonal Balance Atelier Card (animates smoothly across terms)
        AnimatedContent(
            targetState = activeTerm,
            transitionSpec = {
                (
                    fadeIn(tween(220)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 360f,
                            ),
                        ) { it / 16 }
                    ) togetherWith fadeOut(tween(120))
            },
            label = "financeHeroTerm",
        ) { term ->
            FinanceTonalAccountCard(
                term = term,
                accountId = account.id,
                copiedAccountId = copiedAccountId,
                onViewSoaPdf = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    activeSoaTermId = term.id
                },
                onCopyId = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    platformActions.copyToClipboard("Student payment reference", account.id)
                    copiedAccountId = true
                },
            )
        }

        // 3. Connected M3 Expressive Section Switcher
        KoSegmentedTrack(
            items = FinanceTabMode.entries,
            selected = tabMode,
            onSelect = { tabMode = it },
            label = { mode ->
                when (mode) {
                    FinanceTabMode.Payments -> if (activeTerm.payments.isNotEmpty()) {
                        "Payments (${activeTerm.payments.size})"
                    } else {
                        mode.label
                    }
                    FinanceTabMode.History -> if (billingTerms.size > 1) {
                        "Past (${billingTerms.size})"
                    } else {
                        mode.label
                    }
                    else -> mode.label
                }
            },
        )

        // 4. Animated Mode Content
        AnimatedContent(
            targetState = tabMode to activeTerm.id,
            transitionSpec = {
                (
                    fadeIn(tween(220)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 360f,
                            ),
                        ) { (it / 20).coerceAtMost(44) }
                    ) togetherWith fadeOut(tween(120))
            },
            label = "financeTabContent",
        ) { (currentTab, _) ->
            when (currentTab) {
                FinanceTabMode.Breakdown -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (activeTerm.installments.isNotEmpty()) {
                            InstallmentMilestonesCard(installments = activeTerm.installments)
                        }

                        FeeAssessmentLedgerCard(term = activeTerm)

                        if (!activeTerm.isSettled && activeTerm.tuitionBalanceAmount > 0.0) {
                            SplitPlannerCard(
                                remainingAmount = activeTerm.tuitionBalanceAmount,
                                dueLabel = activeTerm.tuitionDue,
                                splitCount = splitCount,
                                onSelectSplit = { count ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    splitCount = count
                                },
                            )
                        }
                    }
                }

                FinanceTabMode.Payments -> {
                    TermPaymentsSection(
                        term = activeTerm,
                        onSelectPayment = { ref ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedPaymentRef = ref
                        },
                    )
                }

                FinanceTabMode.History -> {
                    BillingHistoryArchiveSection(
                        terms = billingTerms,
                        activeTermId = activeTerm.id,
                        onInspectTerm = { term ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTermId = term.id
                            tabMode = FinanceTabMode.Breakdown
                        },
                        onViewTermSoa = { term ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            activeSoaTermId = term.id
                        },
                    )
                }
            }
        }

        InfoNote(
            "Online payments post within one banking day. Tap View SOA PDF to preview, open, or save your Statement of Account for any semester.",
        )
    }

    // Native In-App A4 Statement of Account (SOA) PDF Viewer Sheet
    activeSoaTerm?.let { soaTerm ->
        val soaSpec = remember(account.id, data.program, soaTerm) {
            buildTermSoaPdfSpec(account, data, soaTerm)
        }
        SoaPdfViewerSheet(
            term = soaTerm,
            spec = soaSpec,
            onDismiss = { activeSoaTermId = null },
            onOpenExternal = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                platformActions.openPdfInViewer(soaSpec)
            },
            onSharePdf = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                platformActions.exportAndSharePdf(soaSpec)
            },
        )
    }

    // Perforated Official Payment Receipt Sheet
    selectedPayment?.let { payment ->
        var copiedRef by remember(payment.reference) { mutableStateOf(false) }
        KoBottomSheet(
            onDismissRequest = { selectedPaymentRef = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TicketCutoutShape(cutoutFraction = 0.36f),
                    color = colors.surfaceContainer,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Official payment receipt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = payment.amount,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                            StatusPill(text = "Posted", tone = StatusTone.Success)
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .height(1.dp),
                        ) {
                            drawLine(
                                color = colors.outlineVariant,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DetailRow(label = "Reference", value = payment.reference, emphasize = true)
                            DetailRow(label = "Channel", value = payment.method)
                            DetailRow(label = "Date posted", value = payment.date)
                            DetailRow(label = "Term", value = activeTerm.termLabel)
                            DetailRow(label = "Student ID", value = account.id)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KoButton(
                        text = if (copiedRef) "Copied" else "Copy ref",
                        onClick = {
                            platformActions.copyToClipboard("Receipt reference", payment.reference)
                            copiedRef = true
                        },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        leadingIcon = if (copiedRef) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = "Receipt PDF",
                        onClick = {
                            platformActions.openPdfInViewer(
                                buildReceiptPdfSpec(account, payment, activeTerm.termFull),
                            )
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.PictureAsPdf,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceTonalAccountCard(
    term: BillingTerm,
    accountId: String,
    copiedAccountId: Boolean,
    onViewSoaPdf: () -> Unit,
    onCopyId: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val settled = term.isSettled
    val paidPercent = (term.paidFraction * 100f).roundToInt()
    val containerFg = if (settled) colors.onTertiaryContainer else colors.onPrimaryContainer
    val accentTone = if (settled) colors.tertiary else colors.primary

    KoBentoTile(
        tone = if (settled) BentoTone.Mint else BentoTone.Cobalt,
        shape = NotchShape,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = accentTone.copy(alpha = 0.14f),
                        contentColor = containerFg,
                    ) {
                        Text(
                            text = when {
                                settled -> "SETTLED · ${term.termLabel.uppercase()}"
                                term.isCurrent -> "CURRENT TERM · ${term.status.uppercase()}"
                                else -> "PREVIOUS · ${term.status.uppercase()}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.7.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (settled) "Balance settled" else "Remaining balance",
                        style = MaterialTheme.typography.labelMedium,
                        color = containerFg.copy(alpha = 0.78f),
                    )
                    Text(
                        text = term.tuitionBalance,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 34.sp,
                            lineHeight = 38.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = containerFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = term.tuitionDue,
                        style = MaterialTheme.typography.bodySmall,
                        color = containerFg.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(12.dp))

                // Expressive 10-lobe Starburst Paid Seal
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = SoftStarburstShape(lobes = 10, depthFraction = 0.085f),
                    color = accentTone,
                    contentColor = if (settled) colors.onTertiary else colors.onPrimary,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "$paidPercent%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                        Text(
                            text = "paid",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }

            // M3 Expressive Wavy Progress Track
            KoProgressTrack(
                progress = term.paidFraction,
                color = accentTone,
                trackColor = containerFg.copy(alpha = 0.16f),
            )

            // Crisp 3-column inline ledger figures
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface.copy(alpha = 0.52f),
                contentColor = colors.onSurface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FinanceMicroFigure(
                        label = "Assessed",
                        value = formatMoney(term.tuitionTotal),
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        color = colors.outlineVariant.copy(alpha = 0.55f),
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp),
                    )
                    FinanceMicroFigure(
                        label = "Paid",
                        value = formatMoney(term.tuitionPaid),
                        accent = true,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDivider(
                        color = colors.outlineVariant.copy(alpha = 0.55f),
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp),
                    )
                    FinanceMicroFigure(
                        label = "Student Ref",
                        value = accountId,
                        modifier = Modifier.weight(0.95f),
                    )
                }
            }

            // Expressive Morphing Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "View SOA PDF",
                    onClick = onViewSoaPdf,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.PictureAsPdf,
                    modifier = Modifier.weight(1.35f),
                )
                KoButton(
                    text = if (copiedAccountId) "Copied" else "Copy ID",
                    onClick = onCopyId,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = if (copiedAccountId) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FinanceMicroFigure(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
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
private fun InstallmentMilestonesCard(
    installments: List<InstallmentItem>,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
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
            ) {
                Text(
                    text = "Installment schedule",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                val paidCount = installments.count { it.paid }
                StatusPill(
                    text = "$paidCount/${installments.size} cleared",
                    tone = if (paidCount == installments.size) StatusTone.Success else StatusTone.Primary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                installments.forEach { inst ->
                    val bg = if (inst.paid) colors.tertiaryContainer else colors.surfaceContainerHigh
                    val fg = if (inst.paid) colors.onTertiaryContainer else colors.onSurface
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = bg,
                        contentColor = fg,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (inst.paid) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = inst.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = inst.amount,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (inst.paid) "Paid" else "Due",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeAssessmentLedgerCard(term: BillingTerm) {
    val colors = MaterialTheme.colorScheme
    val feeColors = listOf(
        colors.primary,
        colors.secondary,
        colors.tertiary,
        colors.primary.copy(alpha = 0.50f),
    )
    val parsedFees = remember(term.fees) {
        term.fees.map { it to parsePesoAmount(it.amount) }
    }
    val feeSum = remember(parsedFees) {
        parsedFees.sumOf { it.second }.coerceAtLeast(1.0)
    }

    GroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Assessment breakdown",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${term.fees.size} items",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (parsedFees.isEmpty()) {
                Text(
                    text = "No itemized fees recorded for this term.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                ExpressiveFeeBreakdownBar(
                    weights = parsedFees.map { (it.second / feeSum).toFloat() },
                    colors = parsedFees.indices.map { idx -> feeColors[idx % feeColors.size] },
                )
                Spacer(Modifier.height(12.dp))
                parsedFees.forEachIndexed { index, (fee, amount) ->
                    val dotColor = feeColors[index % feeColors.size]
                    val pct = ((amount / feeSum) * 100.0).roundToInt()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = fee.label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        Text(
                            text = fee.amount,
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
            HorizontalDivider(
                color = colors.outlineVariant.copy(alpha = 0.50f),
                modifier = Modifier.padding(vertical = 8.dp),
            )
            DetailRow(
                label = "Total assessment",
                value = formatMoney(term.tuitionTotal),
                emphasize = true,
            )
        }
    }
}

@Composable
private fun SplitPlannerCard(
    remainingAmount: Double,
    dueLabel: String,
    splitCount: Int,
    onSelectSplit: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Balance split planner",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Estimate equal installments",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    text = formatMoney(remainingAmount / splitCount),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.primary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to "Full", 2 to "2×", 3 to "3×", 4 to "4×").forEach { (count, label) ->
                    val selected = splitCount == count
                    val corner by animateDpAsState(
                        targetValue = if (selected) 20.dp else 12.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                        label = "splitChipCorner",
                    )
                    val bg by animateColorAsState(
                        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                        animationSpec = KoMotion.color,
                        label = "splitChipBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        animationSpec = KoMotion.color,
                        label = "splitChipFg",
                    )
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(corner),
                        color = bg,
                        contentColor = fg,
                        onClick = { onSelectSplit(count) },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (splitCount == 1) {
                    "Single payment clears your balance ($dueLabel)."
                } else {
                    "$splitCount equal payments of ${formatMoney(remainingAmount / splitCount)} each."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TermPaymentsSection(
    term: BillingTerm,
    onSelectPayment: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (term.payments.isEmpty()) {
        InfoNote("No posted payments recorded yet for ${term.termFull}.")
        return
    }

    GroupedCard {
        term.payments.forEachIndexed { index, payment ->
            if (index > 0) {
                HorizontalDivider(
                    color = colors.outlineVariant.copy(alpha = 0.45f),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPayment(payment.reference) }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = SquircleShape,
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = payment.method,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${payment.date} · ${payment.reference}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = payment.amount,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Open receipt",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun BillingHistoryArchiveSection(
    terms: List<BillingTerm>,
    activeTermId: String,
    onInspectTerm: (BillingTerm) -> Unit,
    onViewTermSoa: (BillingTerm) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val totalAssessedAll = remember(terms) { terms.sumOf { it.tuitionTotal } }
    val totalPaidAll = remember(terms) { terms.sumOf { it.tuitionPaid } }
    val settledCount = remember(terms) { terms.count { it.isSettled } }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Multi-semester lifetime ledger banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceContainerHigh.copy(alpha = 0.65f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${terms.size} billed semesters · $settledCount settled",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Total paid ${formatMoney(totalPaidAll)} of ${formatMoney(totalAssessedAll)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        terms.forEach { term ->
            val isSelected = term.id == activeTermId
            val interactionSource = remember { MutableInteractionSource() }
            val scale = pressScale(interactionSource, pressedScale = 0.985f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) colors.surfaceContainerHigh else colors.surfaceContainerLow,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) colors.primary.copy(alpha = 0.45f) else colors.outlineVariant.copy(alpha = 0.45f),
                ),
                onClick = { onInspectTerm(term) },
                interactionSource = interactionSource,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp, vertical = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = term.termFull,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Assessed ${formatMoney(term.tuitionTotal)} · Paid ${formatMoney(term.tuitionPaid)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(
                            text = if (term.isSettled) "Settled" else term.tuitionBalance,
                            tone = if (term.isSettled) StatusTone.Success else StatusTone.Primary,
                        )
                    }

                    KoProgressTrack(
                        progress = term.paidFraction,
                        color = if (term.isSettled) colors.tertiary else colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${term.payments.size} payments · ${term.fees.size} fee items",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = { onViewTermSoa(term) },
                            shape = CircleShape,
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "SOA PDF",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SoaPdfViewerSheet(
    term: BillingTerm,
    spec: PdfDocumentSpec,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit,
    onSharePdf: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    var pages by remember(spec) { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var rendering by remember(spec) { mutableStateOf(true) }

    LaunchedEffect(spec) {
        rendering = true
        pages = withContext(Dispatchers.Default) {
            platformActions.renderPdfPreviewPages(spec)
        }
        rendering = false
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = SquircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Statement of Account (PDF)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = term.termFull,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    text = if (pages.isNotEmpty()) "${pages.size}p A4" else "PDF",
                    tone = StatusTone.Primary,
                )
            }

            // Native rendered A4 PDF Preview
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
            ) {
                when {
                    rendering -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Rendering A4 Statement of Account…",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurfaceVariant,
                                )
                                KoProgressTrack(progress = null, modifier = Modifier.width(180.dp))
                            }
                        }
                    }

                    pages.isNotEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pages.forEachIndexed { pageIndex, pageBitmap ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(595f / 842f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                ) {
                                    Image(
                                        bitmap = pageBitmap,
                                        contentDescription = "SOA PDF page ${pageIndex + 1}",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = spec.eyebrow,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                            )
                            Text(text = spec.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = spec.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                            DetailRow(label = spec.highlightLabel, value = spec.highlightValue, emphasize = true)
                            spec.rows.forEach { row ->
                                DetailRow(label = row.label, value = row.value)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Open PDF App",
                    onClick = onOpenExternal,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                    modifier = Modifier.weight(1.1f),
                )
                KoButton(
                    text = "Share / Save",
                    onClick = onSharePdf,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.Share,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ExpressiveFeeBreakdownBar(
    weights: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val animatedScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = KoMotion.gentle,
        label = "feeBarReveal",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp),
    ) {
        val totalW = size.width
        val h = size.height
        val radius = CornerRadius(h / 2f, h / 2f)
        drawRoundRect(color = trackColor, size = size, cornerRadius = radius)
        val gap = 4.dp.toPx()
        val usable = (totalW - gap * (weights.size - 1).coerceAtLeast(0)).coerceAtLeast(1f)
        var x = 0f
        weights.forEachIndexed { idx, w ->
            val segW = (usable * w.coerceAtLeast(0.02f) * animatedScale).coerceAtMost(totalW - x)
            if (segW > 0f) {
                drawRoundRect(
                    color = colors[idx],
                    topLeft = Offset(x, 0f),
                    size = Size(segW, h),
                    cornerRadius = radius,
                )
            }
            x += segW + gap
        }
    }
}

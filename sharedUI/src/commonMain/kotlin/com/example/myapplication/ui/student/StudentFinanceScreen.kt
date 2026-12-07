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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.portal.StudentHoldItem
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.ui.DownloadedOfficialFinancePdf
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.StudentTuitionUpdateRequestItem
import com.example.myapplication.ui.TuitionUpdateConcernType
import com.example.myapplication.ui.TuitionUpdateEventRecord
import com.example.myapplication.ui.TuitionUpdateReceiptRecord
import com.example.myapplication.ui.TuitionUpdateRequestStatus
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.downloadOfficialAssessmentPdf
import com.example.myapplication.ui.downloadOfficialReceiptPdf
import com.example.myapplication.ui.fetchStudentTuitionUpdateRequests
import com.example.myapplication.ui.formatTuitionPeriodLabel
import com.example.myapplication.ui.issueAndDownloadOfficialSoaPdf
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.PortalPage
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.buildReceiptPdfSpec
import com.example.myapplication.ui.portal.buildTermSoaPdfSpec
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.sampleStudentTuitionUpdateRequestsBoard
import com.example.myapplication.ui.submitStudentTuitionUpdateRequest
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.withdrawStudentTuitionUpdateRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private enum class FinanceTabMode(val label: String) {
    Overview("Overview"),
    Payments("Payments"),
    Requests("Requests"),
}

/**
 * Minimalist Material 3 Expressive Student Finance screen ("Calm Ledger"):
 * - Clean title row + single tappable Term Picker pill (keeps all past semester billings & SOAs 1 tap away)
 * - Breathable NotchShape tonal Balance Card with animated SoftStarburstShape progress seal & wavy KoProgressTrack
 * - Crisp 2-pill action bar: View SOA PDF & Request update
 * - Simple 3-tab KoSegmentedTrack: Overview (itemized fees + collapsible Installments & Split planner + Past terms shortcut),
 *   Payments (tappable receipt tickets), and Requests (Tuition Update Requests tracker + composer)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFinanceScreen(
    data: StudentPortalData,
    innerPadding: PaddingValues,
    account: PortalAccount = PortalDirectory.resolve("2024-00123"),
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    authToken: String? = null,
    openRequestsSignal: Boolean = false,
    onConsumeOpenRequestsSignal: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    val billingTerms = remember(data) { data.effectiveBillingTerms }
    var selectedTermId by rememberSaveable(billingTerms.firstOrNull()?.id) {
        mutableStateOf(billingTerms.firstOrNull()?.id ?: "current")
    }
    val activeTerm = billingTerms.firstOrNull { it.id == selectedTermId } ?: billingTerms.first()

    var tabMode by rememberSaveable { mutableStateOf(FinanceTabMode.Overview) }
    LaunchedEffect(openRequestsSignal) {
        if (openRequestsSignal) {
            tabMode = FinanceTabMode.Requests
            onConsumeOpenRequestsSignal()
        }
    }
    var splitCount by rememberSaveable { mutableIntStateOf(2) }
    var showInstallmentsDrawer by rememberSaveable { mutableStateOf(false) }
    var showTermArchiveSheet by remember { mutableStateOf(false) }
    var showHowToPaySheet by remember { mutableStateOf(false) }
    var copiedAccountId by remember { mutableStateOf(false) }
    var selectedPaymentRef by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSoaTermId by rememberSaveable { mutableStateOf<String?>(null) }
    var assessmentDownloading by remember { mutableStateOf(false) }
    var documentBannerMessage by remember { mutableStateOf<String?>(null) }
    var receiptDownloading by remember { mutableStateOf(false) }
    var receiptDownloadError by remember { mutableStateOf<String?>(null) }

    val unpaidOtherTerms = remember(billingTerms, activeTerm.id) {
        billingTerms.filter { it.id != activeTerm.id && !it.isSettled && it.tuitionBalanceAmount > 0.009 }
    }
    val composerSuggestedAmounts = remember(activeTerm, splitCount) {
        buildList {
            val nextMilestone = activeTerm.nextUnpaidMilestone
            if (nextMilestone != null && nextMilestone.remainingAmount > 0.009) {
                add(nextMilestone.label to nextMilestone.remainingAmount)
            }
            if (activeTerm.tuitionBalanceAmount > 0.009) {
                val alreadyHasBalance = any { kotlin.math.abs(it.second - activeTerm.tuitionBalanceAmount) < 0.01 }
                if (!alreadyHasBalance) {
                    add("Full balance" to activeTerm.tuitionBalanceAmount)
                }
            }
            if (splitCount > 1 && activeTerm.tuitionBalanceAmount > 0.009) {
                val splitAmt = kotlin.math.round((activeTerm.tuitionBalanceAmount / splitCount) * 100.0) / 100.0
                val alreadyHasSplit = any { kotlin.math.abs(it.second - splitAmt) < 0.01 }
                if (!alreadyHasSplit && splitAmt > 0.009) {
                    add("${splitCount}× split" to splitAmt)
                }
            }
        }
    }

    fun openAssessmentPdf(term: BillingTerm) {
        if (assessmentDownloading) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        documentBannerMessage = null
        assessmentDownloading = true
        scope.launch {
            when (
                val res = downloadOfficialAssessmentPdf(
                    serverUrl = institution.serverUrl,
                    bearerToken = authToken.orEmpty(),
                    schoolYear = term.schoolYear,
                    semester = term.semester,
                    enrollmentId = term.enrollmentId,
                )
            ) {
                is KoApiResult.Success -> {
                    platformActions.openPdfBytesInViewer(res.value.fileName, res.value.bytes)
                }
                is KoApiResult.Failure -> {
                    documentBannerMessage = res.message
                }
            }
            assessmentDownloading = false
        }
    }

    // Tuition Update Requests state (live API when connected, interactive sample board in Demo mode)
    val demoBoard = remember(billingTerms) { sampleStudentTuitionUpdateRequestsBoard(billingTerms) }
    var requestsBoard by remember(isLive, billingTerms) { mutableStateOf(demoBoard) }
    var requestsLoading by remember { mutableStateOf(false) }
    var requestSubmitting by remember { mutableStateOf(false) }
    var requestWithdrawing by remember { mutableStateOf(false) }
    var requestSubmitError by remember { mutableStateOf<String?>(null) }
    var requestBanner by remember { mutableStateOf<String?>(null) }
    var composerPrefill by remember { mutableStateOf<TuitionUpdateComposerPrefill?>(null) }
    var selectedRequestId by remember { mutableStateOf<Long?>(null) }

    fun refreshRequestsFromServer() {
        if (!isLive) return
        requestsLoading = true
        scope.launch {
            when (val res = fetchStudentTuitionUpdateRequests(institution.serverUrl, authToken.orEmpty())) {
                is KoApiResult.Success -> requestsBoard = res.value
                is KoApiResult.Failure -> if (!res.unsupported) requestBanner = res.message
            }
            requestsLoading = false
        }
    }

    LaunchedEffect(isLive, institution.serverUrl, authToken) {
        if (isLive) {
            refreshRequestsFromServer()
        }
    }

    val selectedRequest = selectedRequestId?.let { id ->
        requestsBoard.requests.firstOrNull { it.id == id }
    }
    val selectedPayment = activeTerm.payments.firstOrNull { it.reference == selectedPaymentRef }
        ?: data.payments.firstOrNull { it.reference == selectedPaymentRef }
    val activeSoaTerm = activeSoaTermId?.let { id ->
        billingTerms.firstOrNull { it.id == id } ?: activeTerm
    }

    if (!data.financeEnabled) {
        PortalPage(innerPadding) {
            Text(
                text = "Finance",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.onBackground,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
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
                        shape = SquircleShape,
                        color = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                    }
                    Text(
                        text = "Student Finance is currently unavailable",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Your institution has temporarily disabled Tuition & Fees access for your account. Please contact the Finance Office or Registrar for assistance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        return
    }

    PortalPage(innerPadding) {
        // 1. Minimal Editorial Header + Single Tappable Term Selector Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Finance",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onBackground,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            platformActions.copyToClipboard("Student payment reference", account.id)
                            copiedAccountId = true
                        }
                        .padding(vertical = 2.dp),
                ) {
                    Text(
                        text = if (copiedAccountId) "Copied Ref · ${account.id}" else "Ref · ${account.id}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = if (copiedAccountId) colors.primary else colors.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = if (copiedAccountId) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy student reference",
                        tint = if (copiedAccountId) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            // Single sleek term picker pill (opens all current & previous semesters)
            Surface(
                shape = CircleShape,
                color = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showTermArchiveSheet = true
                    },
            ) {
                Row(
                    modifier = Modifier.padding(start = 13.dp, end = 9.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = activeTerm.termLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                    if (billingTerms.size > 1) {
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Switch semester",
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Enrollment Downpayment Due strip when continuing enrollment is awaiting Cashier payment
        val inProgressJourney = data.enrollmentStatus.journey
        if (data.enrollmentStatus.state == StudentEnrollmentState.InProgress &&
            inProgressJourney != null &&
            inProgressJourney.downpaymentRemaining > 0.009
        ) {
            StudentEnrollmentDownpaymentBanner(
                journey = inProgressJourney,
                currencySymbol = data.currencySymbol,
                onUploadReceipt = {
                    tabMode = FinanceTabMode.Requests
                    requestSubmitError = null
                    composerPrefill = TuitionUpdateComposerPrefill(
                        schoolYear = activeTerm.schoolYear,
                        semester = activeTerm.semester,
                    )
                },
            )
        }

        // Alumni Financial Clearance strip for graduated accounts
        if (data.isGraduated) {
            val alumniProfile = data.effectiveAlumniProfile
            val hasUnpaid = alumniProfile?.hasUnpaidBalance == true || !activeTerm.isSettled || unpaidOtherTerms.isNotEmpty()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = if (hasUnpaid) colors.errorContainer.copy(alpha = 0.42f) else colors.primaryContainer.copy(alpha = 0.42f),
                border = BorderStroke(
                    1.dp,
                    if (hasUnpaid) colors.error.copy(alpha = 0.25f) else colors.primary.copy(alpha = 0.25f),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (hasUnpaid) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (hasUnpaid) colors.error else colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (hasUnpaid) {
                            "Settle remaining tuition balance to unlock Official TOR and Diploma release."
                        } else {
                            "Financial clearance settled · Archived SOAs and eReceipts remain downloadable below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Prior-Term Unpaid Arrears Banner (1-tap jump to any other unsettled semester)
        if (unpaidOtherTerms.isNotEmpty()) {
            val firstUnpaid = unpaidOtherTerms.first()
            val totalArrears = unpaidOtherTerms.sumOf { it.tuitionBalanceAmount }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = if (unpaidOtherTerms.size == 1) {
                                "Unpaid balance · ${firstUnpaid.termLabel}"
                            } else {
                                "${unpaidOtherTerms.size} other terms have unpaid balances"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (unpaidOtherTerms.size == 1) {
                                "${firstUnpaid.tuitionBalance} remaining"
                            } else {
                                "${formatMoney(totalArrears, activeTerm.currencySymbol)} total remaining"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.onSecondaryContainer.copy(alpha = 0.14f),
                        contentColor = colors.onSecondaryContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTermId = firstUnpaid.id
                            },
                    ) {
                        Text(
                            text = "Switch",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Actionable Campus / Finance Hold Card (structured holds with office, blocked scopes & 1-tap resolution)
        if (data.activeHolds.isNotEmpty()) {
            ActionableHoldsBanner(
                holds = data.activeHolds,
                onReportPayment = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    requestSubmitError = null
                    composerPrefill = TuitionUpdateComposerPrefill(
                        schoolYear = activeTerm.schoolYear,
                        semester = activeTerm.semester,
                        concernType = TuitionUpdateConcernType.MissingPayment,
                    )
                },
            )
        } else {
            data.holdNote?.takeIf { it.isNotBlank() }?.let { hold ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Account hold notice",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = hold,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }

        // 2. Breathable Minimalist Material 3 Expressive Balance Hero (with inline SOA/Assessment pills)
        val showAssessmentBtn = isLive && activeTerm.hasAssessmentPdf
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
            label = "minimalBalanceHero",
        ) { term ->
            MinimalExpressiveBalanceHero(
                term = term,
                showAssessmentPdf = isLive && term.hasAssessmentPdf,
                assessmentDownloading = assessmentDownloading,
                onOpenSoa = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    activeSoaTermId = term.id
                },
                onOpenAssessment = { openAssessmentPdf(term) },
            )
        }

        // 3. Actionable Primary Bar: How to pay + Report payment (unpaid) or SOA PDF + Billing inquiry (settled)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!activeTerm.isSettled) {
                KoButton(
                    text = "How to pay",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        showHowToPaySheet = true
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.AccountBalanceWallet,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = "Report payment",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        requestSubmitError = null
                        composerPrefill = TuitionUpdateComposerPrefill(
                            schoolYear = activeTerm.schoolYear,
                            semester = activeTerm.semester,
                            concernType = TuitionUpdateConcernType.MissingPayment,
                        )
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.EditNote,
                    modifier = Modifier.weight(1.1f),
                )
            } else {
                KoButton(
                    text = "SOA PDF",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        activeSoaTermId = activeTerm.id
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.PictureAsPdf,
                    modifier = Modifier.weight(1f),
                )
                KoButton(
                    text = if (showAssessmentBtn) "Inquiry" else "Billing inquiry",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        requestSubmitError = null
                        composerPrefill = TuitionUpdateComposerPrefill(
                            schoolYear = activeTerm.schoolYear,
                            semester = activeTerm.semester,
                            concernType = TuitionUpdateConcernType.Other,
                        )
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.EditNote,
                    modifier = Modifier.weight(1.05f),
                )
            }
        }

        AnimatedVisibility(visible = !documentBannerMessage.isNullOrBlank()) {
            documentBannerMessage?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // 4. Clean 3-Tab Morphing Segmented Track (Overview · Payments · Requests)
        KoSegmentedTrack(
            items = FinanceTabMode.entries,
            selected = tabMode,
            onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                tabMode = it
            },
            label = { mode ->
                when (mode) {
                    FinanceTabMode.Payments -> if (activeTerm.payments.isNotEmpty()) {
                        "Payments (${activeTerm.payments.size})"
                    } else {
                        mode.label
                    }
                    FinanceTabMode.Requests -> if (requestsBoard.summary.open > 0) {
                        "Requests (${requestsBoard.summary.open})"
                    } else {
                        mode.label
                    }
                    else -> mode.label
                }
            },
        )

        // 5. Focused Tab Body
        AnimatedContent(
            targetState = tabMode to activeTerm.id,
            transitionSpec = {
                (
                    fadeIn(tween(200)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 360f,
                            ),
                        ) { (it / 20).coerceAtMost(36) }
                    ) togetherWith fadeOut(tween(110))
            },
            label = "minimalFinanceContent",
        ) { (currentTab, _) ->
            when (currentTab) {
                FinanceTabMode.Overview -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MinimalAssessmentCard(term = activeTerm)

                        // Progressive-disclosure drawer for Installments & Split Estimator
                        if (activeTerm.milestoneSchedule.isNotEmpty() || (!activeTerm.isSettled && activeTerm.tuitionBalanceAmount > 0.0)) {
                            MinimalInstallmentAndSplitDrawer(
                                term = activeTerm,
                                expanded = showInstallmentsDrawer,
                                splitCount = splitCount,
                                onToggleExpand = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showInstallmentsDrawer = !showInstallmentsDrawer
                                },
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

                FinanceTabMode.Requests -> {
                    TuitionUpdateRequestsSection(
                        board = requestsBoard,
                        loading = requestsLoading,
                        bannerMessage = requestBanner,
                        onDismissBanner = { requestBanner = null },
                        onNewRequest = {
                            requestSubmitError = null
                            composerPrefill = TuitionUpdateComposerPrefill(
                                schoolYear = activeTerm.schoolYear,
                                semester = activeTerm.semester,
                            )
                        },
                        onSelectRequest = { item -> selectedRequestId = item.id },
                        onRefresh = if (isLive) ::refreshRequestsFromServer else null,
                    )
                }
            }
        }
    }

    // How To Pay Guided Sheet (Student ID copy, suggested amount copy, official channels & 1-tap Submit Proof)
    if (showHowToPaySheet) {
        HowToPaySheet(
            term = activeTerm,
            account = account,
            institution = institution,
            onCopyReference = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                platformActions.copyToClipboard("Student payment reference", account.id)
                copiedAccountId = true
            },
            onCopyAmount = { amountStr ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                platformActions.copyToClipboard("Payment amount", amountStr)
            },
            onSubmitProof = { suggestedAmount ->
                showHowToPaySheet = false
                requestSubmitError = null
                val formatted = suggestedAmount?.takeIf { it > 0.009 }?.let { amt ->
                    if (amt % 1.0 == 0.0) {
                        amt.toLong().toString()
                    } else {
                        val cents = kotlin.math.round(amt * 100.0).toLong()
                        "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
                    }
                }.orEmpty()
                composerPrefill = TuitionUpdateComposerPrefill(
                    schoolYear = activeTerm.schoolYear,
                    semester = activeTerm.semester,
                    concernType = TuitionUpdateConcernType.MissingPayment,
                    amountText = formatted,
                )
            },
            onDismiss = { showHowToPaySheet = false },
        )
    }

    // Past Semesters & Term Switcher Bottom Sheet
    if (showTermArchiveSheet) {
        BillingTermsArchiveSheet(
            terms = billingTerms,
            activeTermId = activeTerm.id,
            onSelectTerm = { term ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedTermId = term.id
                showTermArchiveSheet = false
            },
            onViewTermSoa = { term ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showTermArchiveSheet = false
                activeSoaTermId = term.id
            },
            onDismiss = { showTermArchiveSheet = false },
        )
    }

    // Native In-App A4 Statement of Account (SOA) PDF Viewer Sheet (fast local preview + 1-tap Official Server-Signed SOA)
    activeSoaTerm?.let { soaTerm ->
        val soaSpec = remember(account.id, data.program, soaTerm) {
            buildTermSoaPdfSpec(account, data, soaTerm)
        }
        SoaPdfViewerSheet(
            term = soaTerm,
            spec = soaSpec,
            isLive = isLive,
            serverUrl = institution.serverUrl,
            authToken = authToken,
            onDismiss = { activeSoaTermId = null },
            onOpenExternal = { officialPdf ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (officialPdf != null) {
                    platformActions.openPdfBytesInViewer(officialPdf.fileName, officialPdf.bytes)
                } else {
                    platformActions.openPdfInViewer(soaSpec)
                }
            },
            onSharePdf = { officialPdf ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                if (officialPdf != null) {
                    platformActions.sharePdfBytes(
                        officialPdf.fileName,
                        officialPdf.documentNumber?.let { "Official SOA $it" } ?: soaSpec.shareTitle,
                        officialPdf.bytes,
                    )
                } else {
                    platformActions.exportAndSharePdf(soaSpec)
                }
            },
        )
    }

    // Material 3 Expressive Tuition Update Request Composer Sheet
    composerPrefill?.let { prefill ->
        TuitionUpdateComposerSheet(
            board = requestsBoard,
            prefill = prefill,
            submitting = requestSubmitting,
            serverError = requestSubmitError,
            suggestedAmounts = composerSuggestedAmounts,
            onInspectExisting = { dup ->
                tabMode = FinanceTabMode.Requests
                selectedRequestId = dup.id
            },
            onSubmit = { payload ->
                requestSubmitError = null
                if (isLive) {
                    requestSubmitting = true
                    scope.launch {
                        when (val res = submitStudentTuitionUpdateRequest(institution.serverUrl, authToken.orEmpty(), payload)) {
                            is KoApiResult.Success -> {
                                requestsBoard = res.value.board
                                requestBanner = res.value.message
                                composerPrefill = null
                                tabMode = FinanceTabMode.Requests
                            }
                            is KoApiResult.Failure -> {
                                requestSubmitError = res.message
                            }
                        }
                        requestSubmitting = false
                    }
                } else {
                    val nextId = (requestsBoard.requests.maxOfOrNull { it.id } ?: 200L) + 1L
                    val mappedReceipts = payload.receipts
                        .filter { it.receiptNumber.isNotBlank() || it.amountText.isNotBlank() || it.attachment != null }
                        .mapIndexed { idx, slot ->
                            TuitionUpdateReceiptRecord(
                                id = nextId * 10L + idx + 1L,
                                receiptNumber = slot.receiptNumber.trim().ifEmpty { "OR-${idx + 1}" },
                                amount = slot.amountText.trim().toDoubleOrNull(),
                                fileName = slot.attachment?.fileName,
                                mimeType = slot.attachment?.mimeType,
                                fileSize = slot.attachment?.sizeBytes,
                                hasImage = slot.attachment != null,
                                localPreviewBytes = slot.attachment?.bytes,
                            )
                        }
                    val created = StudentTuitionUpdateRequestItem(
                        id = nextId,
                        schoolYear = payload.schoolYear,
                        semester = payload.semester,
                        periodLabel = formatTuitionPeriodLabel(payload.schoolYear, payload.semester),
                        concernType = payload.concernType,
                        amount = payload.amount,
                        receiptNumber = payload.receiptNumber,
                        details = payload.details,
                        status = TuitionUpdateRequestStatus.Pending,
                        canWithdraw = true,
                        submittedAtLabel = "Just now",
                        receipts = mappedReceipts,
                        events = listOf(
                            TuitionUpdateEventRecord(
                                id = 1L,
                                event = "submitted",
                                toStatus = "pending",
                                createdAtLabel = "Just now",
                            ),
                        ),
                    )
                    requestsBoard = requestsBoard.withLocalCreated(created)
                    requestBanner = "Request #$nextId submitted to Finance."
                    composerPrefill = null
                    tabMode = FinanceTabMode.Requests
                }
            },
            onDismiss = {
                composerPrefill = null
                requestSubmitError = null
            },
        )
    }

    // Material 3 Expressive Request Detail & Timeline Sheet
    selectedRequest?.let { req ->
        TuitionRequestDetailSheet(
            item = req,
            currency = requestsBoard.currency,
            serverUrl = institution.serverUrl,
            authToken = authToken,
            withdrawing = requestWithdrawing,
            onWithdraw = {
                if (isLive) {
                    requestWithdrawing = true
                    scope.launch {
                        when (val res = withdrawStudentTuitionUpdateRequest(institution.serverUrl, authToken.orEmpty(), req.id)) {
                            is KoApiResult.Success -> {
                                requestsBoard = res.value.board
                                requestBanner = res.value.message
                                selectedRequestId = null
                            }
                            is KoApiResult.Failure -> {
                                requestBanner = res.message
                                selectedRequestId = null
                            }
                        }
                        requestWithdrawing = false
                    }
                } else {
                    requestsBoard = requestsBoard.withLocalWithdrawn(req.id)
                    requestBanner = "Request #${req.id} withdrawn."
                    selectedRequestId = null
                }
            },
            onReviseAndResubmit = {
                selectedRequestId = null
                requestSubmitError = null
                composerPrefill = TuitionUpdateComposerPrefill(
                    schoolYear = req.schoolYear,
                    semester = req.semester,
                    concernType = req.concernType,
                    amountText = req.amount?.toString().orEmpty(),
                    details = req.details,
                )
            },
            onDismiss = { selectedRequestId = null },
        )
    }

    // Perforated Official Payment Receipt Sheet
    selectedPayment?.let { payment ->
        var copiedRef by remember(payment.reference) { mutableStateOf(false) }
        LaunchedEffect(payment.reference) {
            receiptDownloadError = null
            receiptDownloading = false
        }
        val statusTone = when (payment.status.lowercase()) {
            "verified", "paid", "completed", "posted" -> StatusTone.Success
            "pending" -> StatusTone.Warning
            "reversed", "voided", "cancelled" -> StatusTone.Error
            else -> StatusTone.Primary
        }
        val canDownloadOfficialReceipt = isLive && payment.officialReceiptAvailable && payment.transactionId != null

        KoBottomSheet(onDismissRequest = { selectedPaymentRef = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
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
                                    text = payment.officialReceiptDocumentNumber?.let { "Official eReceipt · $it" }
                                        ?: "Official payment receipt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = payment.amount,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                )
                            }
                            StatusPill(text = payment.status, tone = statusTone)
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
                            payment.description?.takeIf { it.isNotBlank() }?.let { desc ->
                                DetailRow(label = "Particulars", value = desc)
                            }
                            DetailRow(label = "Payment method", value = payment.method)
                            payment.originLabel?.takeIf { it.isNotBlank() }?.let { origin ->
                                DetailRow(label = "Recorded via", value = origin)
                            }
                            payment.cashierName?.takeIf { it.isNotBlank() }?.let { cashier ->
                                DetailRow(label = "Processed by", value = cashier)
                            }
                            payment.officialReceiptDocumentNumber?.takeIf { it.isNotBlank() }?.let { docNo ->
                                DetailRow(label = "eReceipt #", value = docNo)
                            }
                            DetailRow(label = "Date posted", value = payment.date)
                            DetailRow(label = "Term", value = activeTerm.termLabel)
                            DetailRow(label = "Student ID", value = account.id)

                            if (payment.allocations.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Applied to",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurfaceVariant,
                                )
                                payment.allocations.forEach { alloc ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = alloc.label,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.onSurface,
                                            )
                                            alloc.notes?.takeIf { it.isNotBlank() }?.let { note ->
                                                Text(
                                                    text = note,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = alloc.amount,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = colors.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                receiptDownloadError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoButton(
                        text = when {
                            receiptDownloading -> "Loading…"
                            canDownloadOfficialReceipt -> "Open Official eReceipt PDF"
                            else -> "Open Receipt PDF"
                        },
                        onClick = {
                            if (receiptDownloading) return@KoButton
                            receiptDownloadError = null
                            val txId = payment.transactionId
                            if (canDownloadOfficialReceipt && txId != null) {
                                receiptDownloading = true
                                scope.launch {
                                    when (
                                        val res = downloadOfficialReceiptPdf(
                                            serverUrl = institution.serverUrl,
                                            bearerToken = authToken.orEmpty(),
                                            transactionId = txId,
                                            fallbackReference = payment.reference,
                                        )
                                    ) {
                                        is KoApiResult.Success -> {
                                            platformActions.openPdfBytesInViewer(res.value.fileName, res.value.bytes)
                                        }
                                        is KoApiResult.Failure -> {
                                            receiptDownloadError = "Opened local summary receipt (${res.message})"
                                            platformActions.openPdfInViewer(
                                                buildReceiptPdfSpec(account, payment, activeTerm.termFull),
                                            )
                                        }
                                    }
                                    receiptDownloading = false
                                }
                            } else {
                                platformActions.openPdfInViewer(
                                    buildReceiptPdfSpec(account, payment, activeTerm.termFull),
                                )
                            }
                        },
                        enabled = !receiptDownloading,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        leadingIcon = if (canDownloadOfficialReceipt) Icons.Outlined.VerifiedUser else Icons.Outlined.PictureAsPdf,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KoButton(
                            text = if (copiedRef) "Copied" else "Copy ref",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                platformActions.copyToClipboard("Receipt reference", payment.reference)
                                copiedRef = true
                            },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Medium,
                            leadingIcon = if (copiedRef) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            modifier = Modifier.weight(1f),
                        )
                        KoButton(
                            text = "Share",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                platformActions.shareText(
                                    title = "Payment receipt · ${payment.reference}",
                                    body = buildReceiptShareText(account, payment, activeTerm.termFull),
                                )
                            },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.Share,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionableHoldsBanner(
    holds: List<StudentHoldItem>,
    onReportPayment: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hasBlocking = holds.any { it.isBlocking }
    val hasFinanceHold = holds.any { it.isFinanceRelated }
    val bg = if (hasBlocking) colors.errorContainer else colors.secondaryContainer
    val fg = if (hasBlocking) colors.onErrorContainer else colors.onSecondaryContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = bg,
        contentColor = fg,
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (holds.size == 1) {
                        holds.first().officeLabel
                    } else {
                        "${holds.size} active account holds"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (hasFinanceHold) {
                    Surface(
                        shape = CircleShape,
                        color = fg.copy(alpha = 0.14f),
                        contentColor = fg,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onReportPayment),
                    ) {
                        Text(
                            text = "Report payment",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            holds.forEachIndexed { idx, hold ->
                if (idx > 0) {
                    HorizontalDivider(color = fg.copy(alpha = 0.14f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (holds.size > 1) "${hold.officeLabel} · ${hold.title}" else hold.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (hold.reason.isNotBlank()) {
                        Text(
                            text = hold.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = fg.copy(alpha = 0.85f),
                        )
                    }
                    val impactTags = buildList {
                        if (hold.blocksEnrollment) add("Blocks enrollment")
                        if (hold.blocksGradeRelease) add("Blocks grade release")
                    }
                    if (impactTags.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            impactTags.forEach { tag ->
                                Surface(
                                    shape = CircleShape,
                                    color = fg.copy(alpha = 0.12f),
                                    contentColor = fg,
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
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

/**
 * Serene, ultra-clean Material 3 Expressive Balance Hero:
 * smooth tonal color morph between Cobalt (`primaryContainer`) and Mint (`tertiaryContainer`),
 * sculpted `NotchShape`, 10-lobe `SoftStarburstShape` percentage seal, wavy `KoProgressTrack`,
 * next-due milestone summary, clearance status, and inline SOA / Assessment PDF footer pills.
 */
@Composable
private fun MinimalExpressiveBalanceHero(
    term: BillingTerm,
    showAssessmentPdf: Boolean,
    assessmentDownloading: Boolean,
    onOpenSoa: () -> Unit,
    onOpenAssessment: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val settled = term.isSettled
    val paidPercent = (term.paidFraction * 100f).roundToInt()
    val nextMilestone = remember(term) { term.nextUnpaidMilestone }

    val containerBg by animateColorAsState(
        targetValue = if (settled) colors.tertiaryContainer else colors.primaryContainer,
        animationSpec = KoMotion.color,
        label = "heroBg",
    )
    val containerFg by animateColorAsState(
        targetValue = if (settled) colors.onTertiaryContainer else colors.onPrimaryContainer,
        animationSpec = KoMotion.color,
        label = "heroFg",
    )
    val accent by animateColorAsState(
        targetValue = if (settled) colors.tertiary else colors.primary,
        animationSpec = KoMotion.color,
        label = "heroAccent",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = containerBg,
        contentColor = containerFg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accent),
                        )
                        Text(
                            text = if (settled) "Balance settled" else "Remaining balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = containerFg.copy(alpha = 0.8f),
                        )
                        if (term.gradeClearanceCleared == true) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.16f),
                                contentColor = containerFg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.VerifiedUser,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = "Grades cleared",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = term.tuitionBalance,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (settled) {
                            "${formatMoney(term.tuitionPaid, term.currencySymbol)} paid in full"
                        } else {
                            "Paid ${formatMoney(term.tuitionPaid, term.currencySymbol)} of ${formatMoney(term.tuitionTotal, term.currencySymbol)}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = containerFg.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (term.creditAmount > 0.009) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.16f),
                            contentColor = containerFg,
                        ) {
                            Text(
                                text = "Overpayment credit · ${term.creditFormatted ?: formatMoney(term.creditAmount, term.currencySymbol)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (!settled) {
                        val nextDueLine = when {
                            nextMilestone != null && nextMilestone.remainingAmount > 0.009 ->
                                "Next due · ${nextMilestone.label}: ${formatMoney(nextMilestone.remainingAmount, term.currencySymbol)}"
                            term.tuitionDue.isNotBlank() -> term.tuitionDue
                            else -> ""
                        }
                        if (nextDueLine.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = nextDueLine,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = containerFg.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Surface(
                    modifier = Modifier.size(62.dp),
                    shape = SoftStarburstShape(lobes = 10, depthFraction = 0.085f),
                    color = accent,
                    contentColor = if (settled) colors.onTertiary else colors.onPrimary,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "$paidPercent%",
                            style = MaterialTheme.typography.titleSmall.copy(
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

            KoProgressTrack(
                progress = term.paidFraction,
                color = accent,
                trackColor = containerFg.copy(alpha = 0.14f),
            )

            // Inline document shortcuts tucked seamlessly in the hero footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = containerFg.copy(alpha = 0.11f),
                    contentColor = containerFg,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSoa),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text(
                            text = "SOA PDF",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                if (showAssessmentPdf) {
                    Surface(
                        shape = CircleShape,
                        color = containerFg.copy(alpha = 0.11f),
                        contentColor = containerFg,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !assessmentDownloading, onClick = onOpenAssessment),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (assessmentDownloading) "Loading…" else "Assessment PDF",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalAssessmentCard(term: BillingTerm) {
    val colors = MaterialTheme.colorScheme
    val feeColors = listOf(
        colors.primary,
        colors.secondary,
        colors.tertiary,
        colors.primary.copy(alpha = 0.45f),
    )
    val parsedFees = remember(term.fees) {
        term.fees.map { fee ->
            val trimmed = fee.amount.trim()
            val isCredit = trimmed.startsWith("-") || trimmed.startsWith("−") || trimmed.contains("Waived", ignoreCase = true)
            Triple(fee, parsePesoAmount(fee.amount), isCredit)
        }
    }
    val positiveFees = remember(parsedFees) {
        parsedFees.filter { !it.third && it.second > 0.0 }
    }
    val feeSum = remember(positiveFees) {
        positiveFees.sumOf { it.second }.coerceAtLeast(1.0)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Assessment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = formatMoney(term.tuitionTotal, term.currencySymbol),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
            }

            if (term.needsFinanceReview) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.72f),
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Re-assessment pending Finance review",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            if (term.discountPercent > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.tertiaryContainer.copy(alpha = 0.65f),
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = buildString {
                                append(term.discountName ?: "Scholarship / Discount")
                                append(" · ${term.discountPercent}% applied")
                                if (term.discountAmount > 0.009) {
                                    append(" (−${formatMoney(term.discountAmount, term.currencySymbol)})")
                                }
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (parsedFees.isEmpty()) {
                Text(
                    text = "No itemized fees recorded for this term.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                if (positiveFees.isNotEmpty()) {
                    ExpressiveFeeBreakdownBar(
                        weights = positiveFees.map { (it.second / feeSum).toFloat() },
                        colors = positiveFees.indices.map { idx -> feeColors[idx % feeColors.size] },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    var positiveColorIdx = 0
                    parsedFees.forEach { (fee, _, isCredit) ->
                        val dotColor = if (isCredit) {
                            colors.tertiary
                        } else {
                            feeColors[positiveColorIdx++ % feeColors.size]
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = fee.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCredit) colors.tertiary else colors.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = fee.amount,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (isCredit) colors.tertiary else colors.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Progressive-disclosure drawer that keeps Installments & Split Planner cleanly tucked away
 * behind a single serene expandable row with spring-animated morphing corners.
 */
@Composable
private fun MinimalInstallmentAndSplitDrawer(
    term: BillingTerm,
    expanded: Boolean,
    splitCount: Int,
    onToggleExpand: () -> Unit,
    onSelectSplit: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val corner by animateDpAsState(
        targetValue = if (expanded) 26.dp else 22.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "drawerCorner",
    )
    val milestones = remember(term) { term.milestoneSchedule }
    val nextMilestone = remember(term) { term.nextUnpaidMilestone }
    val paidCount = milestones.count { it.paid }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
        shape = RoundedCornerShape(corner),
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = SquircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.primary,
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (term.isSettled) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Payment schedule & split plan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = when {
                            milestones.isNotEmpty() && nextMilestone != null ->
                                "$paidCount of ${milestones.size} cleared · Next ${nextMilestone.label}"
                            milestones.isNotEmpty() ->
                                "$paidCount of ${milestones.size} milestones cleared"
                            else ->
                                "Estimate ${splitCount}× payments of ${formatMoney(term.tuitionBalanceAmount / splitCount, term.currencySymbol)}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = colors.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(180)) + expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)),
                exit = fadeOut(tween(120)) + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (milestones.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            milestones.forEachIndexed { idx, milestone ->
                                val isNext = nextMilestone != null &&
                                    nextMilestone.label == milestone.label &&
                                    nextMilestone.isDownpayment == milestone.isDownpayment &&
                                    !milestone.paid
                                val isLast = idx == milestones.lastIndex
                                val nodeColor = when {
                                    milestone.paid -> colors.tertiary
                                    isNext -> colors.primary
                                    else -> colors.outlineVariant
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    // Vertical timeline rail + node
                                    Column(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .fillMaxHeight(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(18.dp),
                                            shape = CircleShape,
                                            color = when {
                                                milestone.paid -> colors.tertiaryContainer
                                                isNext -> colors.primaryContainer
                                                else -> colors.surfaceContainerHigh
                                            },
                                            border = if (isNext) BorderStroke(1.5.dp, colors.primary) else null,
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (milestone.paid) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = null,
                                                        tint = colors.tertiary,
                                                        modifier = Modifier.size(12.dp),
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(nodeColor),
                                                    )
                                                }
                                            }
                                        }
                                        if (!isLast) {
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .weight(1f)
                                                    .padding(vertical = 2.dp)
                                                    .background(
                                                        if (milestone.paid) {
                                                            colors.tertiary.copy(alpha = 0.35f)
                                                        } else {
                                                            colors.outlineVariant.copy(alpha = 0.5f)
                                                        },
                                                    ),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(bottom = if (isLast) 2.dp else 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = milestone.label,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (milestone.paid) colors.onSurfaceVariant else colors.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (isNext) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = colors.primaryContainer,
                                                        contentColor = colors.onPrimaryContainer,
                                                    ) {
                                                        Text(
                                                            text = "Next",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = milestone.amount,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                                    fontFeatureSettings = "tnum",
                                                ),
                                                color = when {
                                                    milestone.paid -> colors.tertiary
                                                    isNext -> colors.primary
                                                    else -> colors.onSurface
                                                },
                                            )
                                        }
                                        val subStatus = when {
                                            milestone.paid -> "Cleared"
                                            milestone.isPartiallyPaid ->
                                                "Paid ${formatMoney(milestone.paidAmount, term.currencySymbol)} · ${formatMoney(milestone.remainingAmount, term.currencySymbol)} left"
                                            isNext -> "Due next"
                                            else -> "Upcoming"
                                        }
                                        Text(
                                            text = subStatus,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = if (milestone.isPartiallyPaid) colors.primary else colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!term.isSettled && term.tuitionBalanceAmount > 0.0) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Split remaining balance",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = "${formatMoney(term.tuitionBalanceAmount / splitCount, term.currencySymbol)} / pay",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.primary,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1 to "Full", 2 to "2×", 3 to "3×", 4 to "4×").forEach { (count, label) ->
                                    val selected = splitCount == count
                                    val chipCorner by animateDpAsState(
                                        targetValue = if (selected) 20.dp else 12.dp,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                                        label = "splitCorner$count",
                                    )
                                    val bg by animateColorAsState(
                                        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                                        animationSpec = KoMotion.color,
                                        label = "splitBg$count",
                                    )
                                    val fg by animateColorAsState(
                                        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                        animationSpec = KoMotion.color,
                                        label = "splitFg$count",
                                    )
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(chipCorner),
                                        color = bg,
                                        contentColor = fg,
                                        onClick = { onSelectSplit(count) },
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(text = label, style = MaterialTheme.typography.labelLarge)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HowToPaySheet(
    term: BillingTerm,
    account: PortalAccount,
    institution: InstitutionBrandConfig,
    onCopyReference: () -> Unit,
    onCopyAmount: (String) -> Unit,
    onSubmitProof: (Double?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val nextMilestone = remember(term) { term.nextUnpaidMilestone }
    val suggestedAmountValue = nextMilestone?.remainingAmount?.takeIf { it > 0.009 }
        ?: term.tuitionBalanceAmount.takeIf { it > 0.009 }
    val suggestedAmountLabel = suggestedAmountValue?.let { formatMoney(it, term.currencySymbol) }
        ?: term.tuitionBalance
    val suggestedTitle = nextMilestone?.let { "Next due · ${it.label}" } ?: "Remaining balance"
    var copiedId by remember { mutableStateOf(false) }
    var copiedAmt by remember { mutableStateOf(false) }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "PAYMENT GUIDE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "How to settle tuition",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = term.termFull,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            // Quick-copy reference & amount card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Student reference ID",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                            Text(
                                text = account.id,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.onPrimaryContainer.copy(alpha = 0.14f),
                            contentColor = colors.onPrimaryContainer,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onCopyReference()
                                    copiedId = true
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (copiedId) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (copiedId) "Copied" else "Copy ID",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = colors.onPrimaryContainer.copy(alpha = 0.14f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = suggestedTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                            Text(
                                text = suggestedAmountLabel,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.onPrimaryContainer.copy(alpha = 0.14f),
                            contentColor = colors.onPrimaryContainer,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onCopyAmount(suggestedAmountLabel)
                                    copiedAmt = true
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (copiedAmt) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (copiedAmt) "Copied" else "Copy amount",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // Official payment channels
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Official payment channels",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                PaymentChannelRow(
                    icon = Icons.Outlined.Storefront,
                    title = "Campus Cashier Window",
                    subtitle = "Present Student ID ${account.id} (${account.name}) at the ${institution.name} Accounting / Cashier counter. Official receipts post directly to your ledger.",
                )
                PaymentChannelRow(
                    icon = Icons.Outlined.AccountBalance,
                    title = "Bank Transfer / Online Payment",
                    subtitle = "Include your Student ID (${account.id}) and term (${term.termLabel}) in the payment reference or remarks, then save your confirmation receipt.",
                )
                PaymentChannelRow(
                    icon = Icons.Outlined.UploadFile,
                    title = "Submit Proof for Verification",
                    subtitle = "Paid through a bank or external channel? Upload a photo or PDF of your receipt below so Finance can verify and deduct it from your balance.",
                )
            }

            val contactLine = listOf(institution.supportEmail, institution.supportPhone)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
            if (contactLine.isNotEmpty()) {
                Text(
                    text = "Finance & Registrar support: $contactLine",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }

            KoButton(
                text = "I've already paid — Submit proof",
                onClick = { onSubmitProof(suggestedAmountValue) },
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Medium,
                leadingIcon = Icons.Outlined.UploadFile,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PaymentChannelRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = SquircleShape,
                color = colors.surfaceContainerHigh,
                contentColor = colors.primary,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillingTermsArchiveSheet(
    terms: List<BillingTerm>,
    activeTermId: String,
    onSelectTerm: (BillingTerm) -> Unit,
    onViewTermSoa: (BillingTerm) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "BILLING TERMS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                )
                Text(
                    text = "Current & past semesters",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            terms.forEach { term ->
                val isSelected = term.id == activeTermId
                val interaction = remember { MutableInteractionSource() }
                val scale = pressScale(interaction, 0.985f)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                    shape = if (isSelected) NotchShape else RoundedCornerShape(22.dp),
                    color = if (isSelected) colors.primaryContainer.copy(alpha = 0.45f) else colors.surfaceContainerLow,
                    border = if (isSelected) BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.45f)) else null,
                    onClick = { onSelectTerm(term) },
                    interactionSource = interaction,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = term.termFull,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Paid ${formatMoney(term.tuitionPaid, term.currencySymbol)} of ${formatMoney(term.tuitionTotal, term.currencySymbol)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            StatusPill(
                                text = if (term.isSettled) "Settled" else term.tuitionBalance,
                                tone = if (term.isSettled) StatusTone.Success else StatusTone.Primary,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${term.payments.size} payments",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                            Surface(
                                onClick = { onViewTermSoa(term) },
                                shape = CircleShape,
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("SOA PDF", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TermPaymentsSection(
    term: BillingTerm,
    onSelectPayment: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var searchQuery by rememberSaveable(term.id) { mutableStateOf("") }

    if (term.payments.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = SquircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Text(
                    text = "No posted payments yet",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Payments for ${term.termLabel} will appear here once posted by Cashier.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        return
    }

    val filteredPayments = remember(term.payments, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            term.payments
        } else {
            term.payments.filter { p ->
                p.reference.lowercase().contains(q) ||
                    p.method.lowercase().contains(q) ||
                    p.date.lowercase().contains(q) ||
                    (p.description?.lowercase()?.contains(q) == true) ||
                    (p.originLabel?.lowercase()?.contains(q) == true)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (term.payments.size >= 4) {
            KoTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search OR #, method, or description",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
            )
        }

        if (filteredPayments.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
            ) {
                Text(
                    text = "No payments match \"$searchQuery\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                )
            }
        } else {
            GroupedCard {
                filteredPayments.forEachIndexed { index, payment ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = colors.outlineVariant.copy(alpha = 0.45f),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                    val title = payment.description?.takeIf { it.isNotBlank() } ?: payment.method
                    val subtitle = buildList {
                        add(payment.date)
                        if (!payment.description.isNullOrBlank()) add(payment.method)
                        add(payment.reference)
                    }.joinToString(" · ")
                    val badgeTone = when (payment.status.lowercase()) {
                        "verified", "paid", "completed", "posted" -> StatusTone.Success
                        "pending" -> StatusTone.Warning
                        "reversed", "voided", "cancelled" -> StatusTone.Error
                        else -> StatusTone.Primary
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPayment(payment.reference) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = SquircleShape,
                            color = colors.tertiaryContainer,
                            contentColor = colors.onTertiaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!payment.originLabel.isNullOrBlank() || !payment.officialReceiptDocumentNumber.isNullOrBlank()) {
                                val meta = listOfNotNull(
                                    payment.originLabel?.takeIf { it.isNotBlank() },
                                    payment.officialReceiptDocumentNumber?.takeIf { it.isNotBlank() },
                                ).joinToString(" · ")
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = payment.amount,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.onSurface,
                            )
                            if (!payment.status.equals("Posted", ignoreCase = true)) {
                                StatusPill(text = payment.status, tone = badgeTone)
                            }
                        }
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SoaPdfViewerSheet(
    term: BillingTerm,
    spec: PdfDocumentSpec,
    isLive: Boolean,
    serverUrl: String,
    authToken: String?,
    onDismiss: () -> Unit,
    onOpenExternal: (DownloadedOfficialFinancePdf?) -> Unit,
    onSharePdf: (DownloadedOfficialFinancePdf?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    var pages by remember(spec) { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var rendering by remember(spec) { mutableStateOf(true) }
    var officialPdf by remember(spec) { mutableStateOf<DownloadedOfficialFinancePdf?>(null) }
    var issuingOfficial by remember(spec) { mutableStateOf(false) }
    var officialError by remember(spec) { mutableStateOf<String?>(null) }

    LaunchedEffect(spec) {
        rendering = true
        pages = withContext(Dispatchers.Default) {
            platformActions.renderPdfPreviewPages(spec)
        }
        rendering = false
    }

    val canIssueOfficial = isLive && term.schoolYear.isNotBlank() && !authToken.isNullOrBlank()

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = SquircleShape,
                    color = if (officialPdf != null) colors.tertiaryContainer else colors.primaryContainer,
                    contentColor = if (officialPdf != null) colors.onTertiaryContainer else colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (officialPdf != null) Icons.Outlined.VerifiedUser else Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (officialPdf != null) "Official Statement of Account" else "Statement of Account",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = officialPdf?.documentNumber?.let { "$it · ${term.termLabel}" } ?: term.termFull,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    text = when {
                        officialPdf != null -> "Verified QR"
                        pages.isNotEmpty() -> "${pages.size}p Preview"
                        else -> "Preview"
                    },
                    tone = if (officialPdf != null) StatusTone.Success else StatusTone.Primary,
                )
            }

            if (canIssueOfficial && officialPdf == null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !issuingOfficial) {
                            officialError = null
                            issuingOfficial = true
                            scope.launch {
                                when (
                                    val res = issueAndDownloadOfficialSoaPdf(
                                        serverUrl = serverUrl,
                                        bearerToken = authToken.orEmpty(),
                                        schoolYear = term.schoolYear,
                                        semester = term.semester,
                                    )
                                ) {
                                    is KoApiResult.Success -> {
                                        officialPdf = res.value
                                        rendering = true
                                        val officialPages = withContext(Dispatchers.Default) {
                                            platformActions.renderPdfBytesPreviewPages(res.value.fileName, res.value.bytes)
                                        }
                                        if (officialPages.isNotEmpty()) {
                                            pages = officialPages
                                        }
                                        rendering = false
                                    }
                                    is KoApiResult.Failure -> {
                                        officialError = res.message
                                    }
                                }
                                issuingOfficial = false
                            }
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = colors.tertiaryContainer.copy(alpha = 0.72f),
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (issuingOfficial) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (issuingOfficial) "Generating Official Signed SOA…" else "Generate Official Signed PDF",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Server-stamped with official document # & verification QR code",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.8f),
                            )
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            officialPdf?.verificationCode?.takeIf { it.isNotBlank() }?.let { code ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.tertiaryContainer.copy(alpha = 0.55f),
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Verification code · $code",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                        officialPdf?.issuedAt?.let { ts ->
                            Text(
                                text = ts,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }

            officialError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.error,
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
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
                            Text(
                                text = if (officialPdf != null) "Rendering Official Signed SOA…" else "Rendering Statement of Account…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    pages.isNotEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pages.forEachIndexed { idx, bitmap ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                ) {
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = "Statement of Account page ${idx + 1}",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat()),
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Tap Open PDF below to view your A4 Statement of Account.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = if (officialPdf != null) "Open Official PDF" else "Open PDF",
                    onClick = { onOpenExternal(officialPdf) },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                    modifier = Modifier.weight(1.2f),
                )
                KoButton(
                    text = "Share / Save",
                    onClick = { onSharePdf(officialPdf) },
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
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = KoMotion.gentle,
        label = "feeBar",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(CircleShape),
    ) {
        val gap = 3.dp.toPx()
        val totalGap = gap * (weights.size - 1).coerceAtLeast(0)
        val usable = (size.width - totalGap).coerceAtLeast(0f) * progress
        var x = 0f
        weights.forEachIndexed { idx, w ->
            val segW = (usable * w.coerceAtLeast(0f)).coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                color = colors.getOrElse(idx) { Color.Gray },
                topLeft = Offset(x, 0f),
                size = Size(segW, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
            )
            x += segW + gap
        }
    }
}

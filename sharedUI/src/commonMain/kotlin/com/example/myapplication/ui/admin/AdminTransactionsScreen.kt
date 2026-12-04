package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminTransactionAnalytics
import com.example.myapplication.portal.AdminTransactionCashierSlice
import com.example.myapplication.portal.AdminTransactionCategorySlice
import com.example.myapplication.portal.AdminTransactionChargeItem
import com.example.myapplication.portal.AdminTransactionDetail
import com.example.myapplication.portal.AdminTransactionItem
import com.example.myapplication.portal.AdminTransactionMethodSlice
import com.example.myapplication.portal.AdminTransactionOrigin
import com.example.myapplication.portal.AdminTransactionOriginSlice
import com.example.myapplication.portal.AdminTransactionProgramSlice
import com.example.myapplication.portal.AdminTransactionRange
import com.example.myapplication.portal.AdminTransactionTrendPoint
import com.example.myapplication.portal.AdminTransactionsFeed
import com.example.myapplication.portal.buildTransactionsCsv
import com.example.myapplication.portal.computeLocalTransactionsFeed
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.SampleAdminTransactions
import com.example.myapplication.ui.buildDemoTransactionDetail
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.fetchAdminTransactionDetail
import com.example.myapplication.ui.fetchAdminTransactions
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.recordAdminTuitionPayment
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class TransactionsViewMode(val label: String) {
    Analytics("Analytics"),
    Ledger("Ledger"),
}

private enum class BreakdownLens(val label: String) {
    Channels("Channels"),
    Fees("Fee Types"),
    Programs("Programs"),
    Cashiers("Cashiers"),
}

private val QuickCashierMethods = listOf("GCash", "Cash", "Bank Transfer", "Maya", "Online Payment")

internal data class OriginVisualSpec(
    val icon: ImageVector,
    val shape: Shape,
    val accent: Color,
    val container: Color,
    val onContainer: Color,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun rememberOriginVisual(origin: AdminTransactionOrigin, colors: ColorScheme): OriginVisualSpec {
    val cookie = MaterialShapes.Cookie7Sided.toShape()
    val clover = MaterialShapes.Clover4Leaf.toShape()
    val arch = MaterialShapes.Arch.toShape()
    val burst = SoftStarburstShape(lobes = 8, depthFraction = 0.08f)

    return remember(origin, colors) {
        when (origin) {
            AdminTransactionOrigin.CashierWeb -> OriginVisualSpec(
                icon = Icons.Outlined.AccountBalance,
                shape = SquircleShape,
                accent = colors.primary,
                container = colors.primaryContainer,
                onContainer = colors.onPrimaryContainer,
            )

            AdminTransactionOrigin.Enrollment -> OriginVisualSpec(
                icon = Icons.Outlined.School,
                shape = cookie,
                accent = colors.tertiary,
                container = colors.tertiaryContainer,
                onContainer = colors.onTertiaryContainer,
            )

            AdminTransactionOrigin.MobileAdmin -> OriginVisualSpec(
                icon = Icons.Outlined.PhoneAndroid,
                shape = arch,
                accent = colors.secondary,
                container = colors.secondaryContainer,
                onContainer = colors.onSecondaryContainer,
            )

            AdminTransactionOrigin.TuitionRequest -> OriginVisualSpec(
                icon = Icons.Outlined.UploadFile,
                shape = clover,
                accent = Color(0xFFD97706),
                container = colors.errorContainer.copy(alpha = 0.65f),
                onContainer = colors.onErrorContainer,
            )

            AdminTransactionOrigin.CampusStore -> OriginVisualSpec(
                icon = Icons.Outlined.ShoppingBag,
                shape = burst,
                accent = Color(0xFF059669),
                container = colors.tertiaryContainer.copy(alpha = 0.78f),
                onContainer = colors.onTertiaryContainer,
            )

            AdminTransactionOrigin.BatchImport -> OriginVisualSpec(
                icon = Icons.Outlined.Layers,
                shape = CircleShape,
                accent = colors.primary.copy(alpha = 0.72f),
                container = colors.surfaceContainerHighest,
                onContainer = colors.onSurfaceVariant,
            )

            AdminTransactionOrigin.System -> OriginVisualSpec(
                icon = Icons.Outlined.AutoAwesome,
                shape = SquircleShape,
                accent = colors.onSurfaceVariant,
                container = colors.surfaceContainerHigh,
                onContainer = colors.onSurfaceVariant,
            )
        }
    }
}

/**
 * Dedicated full-screen Material 3 Expressive **Transactions & Analytics** screen for Admins.
 *
 * Designed with a calm, minimal, cardless editorial hierarchy:
 * - Sculpted asymmetric tonal header stage (`bottomStart = 36.dp, bottomEnd = 12.dp`) with
 *   morphing timeframe pills (`Today · 7D · 30D · Term · All`), tabular display volume,
 *   honest period-over-period delta badge, and expressive `Analytics | Ledger` switcher.
 * - **Analytics**: Interactive trend capsule bars, **Where They Came From** origin donut +
 *   hairline-ruled provenance ledger (tap any origin to drill straight into the Ledger),
 *   switchable breakdown lens (`Channels · Fee Types · Programs · Cashiers`), and recent feed.
 * - **Ledger**: Search + QR scan filter, origin & method morph chips, hairline-separated rows
 *   with organic `MaterialShapes` origin glyphs, pagination, and tap-to-open Provenance & Receipt
 *   Dossier sheet.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdminTransactionsScreen(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    initialMode: String? = null,
    initialQuery: String = "",
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    PlatformBackHandler(enabled = true, onBack = onBack)

    var viewMode by remember(initialMode) {
        mutableStateOf(
            if (initialMode.equals("ledger", ignoreCase = true)) {
                TransactionsViewMode.Ledger
            } else {
                TransactionsViewMode.Analytics
            },
        )
    }
    var activeRange by remember { mutableStateOf(AdminTransactionRange.Month) }
    var originFilter by remember { mutableStateOf("all") }
    var methodFilter by remember { mutableStateOf("all") }
    var categoryFilter by remember { mutableStateOf("all") }
    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var debouncedQuery by remember(initialQuery) { mutableStateOf(initialQuery) }

    var demoItems by remember { mutableStateOf(SampleAdminTransactions) }
    var feed by remember(isLive) {
        mutableStateOf(
            if (isLive) {
                AdminTransactionsFeed()
            } else {
                computeLocalTransactionsFeed(SampleAdminTransactions, AdminTransactionRange.Month)
            },
        )
    }
    var loading by remember { mutableStateOf(isLive) }
    var loadingMore by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    // Receipt & Provenance Detail Sheet state
    var inspectedDetail by remember { mutableStateOf<AdminTransactionDetail?>(null) }
    var loadingDetail by remember { mutableStateOf(false) }

    // Quick Cashier Payment Sheet state
    var showRecordPaymentSheet by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery) {
        delay(240)
        debouncedQuery = searchQuery
    }

    LaunchedEffect(
        isLive,
        activeRange,
        originFilter,
        methodFilter,
        categoryFilter,
        debouncedQuery,
        refreshNonce,
        demoItems,
    ) {
        if (!isLive) {
            feed = computeLocalTransactionsFeed(
                allItems = demoItems,
                range = activeRange,
                originFilter = originFilter,
                methodFilter = methodFilter,
                categoryFilter = categoryFilter,
                query = debouncedQuery,
            )
            loading = false
            errorMessage = null
            return@LaunchedEffect
        }
        loading = true
        errorMessage = null
        fetchAdminTransactions(
            serverUrl = institution.serverUrl,
            token = authToken.orEmpty(),
            range = activeRange,
            origin = originFilter,
            method = methodFilter,
            category = categoryFilter,
            query = debouncedQuery,
            page = 1,
            perPage = 25,
        ).onSuccess { result ->
            feed = result
            errorMessage = null
        }.onFailure { err ->
            errorMessage = err.message ?: "Unable to load transactions & analytics."
        }
        loading = false
    }

    fun loadMorePage() {
        if (!isLive || loadingMore || !feed.hasMore) return
        loadingMore = true
        val nextPage = feed.currentPage + 1
        scope.launch {
            fetchAdminTransactions(
                serverUrl = institution.serverUrl,
                token = authToken.orEmpty(),
                range = activeRange,
                origin = originFilter,
                method = methodFilter,
                category = categoryFilter,
                query = debouncedQuery,
                page = nextPage,
                perPage = feed.perPage,
            ).onSuccess { next ->
                val merged = (feed.items + next.items).distinctBy { it.id }
                feed = next.copy(items = merged)
            }.onFailure { err ->
                statusBanner = err.message ?: "Failed to load more transactions."
            }
            loadingMore = false
        }
    }

    fun openTransactionDetail(item: AdminTransactionItem) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        inspectedDetail = buildDemoTransactionDetail(item).copy(
            studentBalance = null,
            linkedEnrollment = null,
            linkedTuitionRequest = null,
        )
        if (!isLive) {
            inspectedDetail = buildDemoTransactionDetail(item)
            return
        }
        loadingDetail = true
        scope.launch {
            fetchAdminTransactionDetail(institution.serverUrl, authToken.orEmpty(), item.id)
                .onSuccess { detail -> inspectedDetail = detail }
                .onFailure {
                    // Keep the rich list item details already shown while noting server detail failure.
                    statusBanner = "Showing summary details (full receipt unavailable)."
                }
            loadingDetail = false
        }
    }

    fun drillIntoLedger(origin: String? = null, method: String? = null, category: String? = null) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        originFilter = origin ?: "all"
        methodFilter = method ?: "all"
        categoryFilter = category ?: "all"
        viewMode = TransactionsViewMode.Ledger
    }

    fun clearAllFilters() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        originFilter = "all"
        methodFilter = "all"
        categoryFilter = "all"
        searchQuery = ""
    }

    fun scanStudentForTransactions() {
        platformActions.scanStudentCode(
            title = "Filter Transactions by Student",
            subtitle = "Scan student QR or barcode to inspect their payment history",
            onScanned = { result ->
                scope.launch {
                    val resolved = resolveScannedStudent(
                        rawValue = result.rawValue,
                        formatLabel = result.formatLabel,
                        data = data,
                        institution = institution,
                        authToken = authToken,
                    )
                    if (resolved != null) {
                        searchQuery = resolved.studentId.ifBlank { resolved.fullName }
                        viewMode = TransactionsViewMode.Ledger
                        platformActions.performHapticFeedback(HapticPattern.Success)
                        statusBanner = "Filtered transactions for ${resolved.badgeTitle}."
                    } else {
                        statusBanner = "Could not extract a student ID from scanned code."
                    }
                }
            },
            onInfo = { statusBanner = it },
        )
    }

    val hasActiveFilters = originFilter != "all" || methodFilter != "all" || categoryFilter != "all" || searchQuery.isNotBlank()
    val canRecordPayments = data.hasPermission(AdminPermission.RECORD_PAYMENTS)
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = colors.surface,
        topBar = {
            TransactionsPinnedTopBar(
                elevated = scrollState.value > 24,
                canExport = feed.items.isNotEmpty(),
                canRecord = canRecordPayments,
                onBack = onBack,
                onRefresh = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    refreshNonce++
                },
                onExportCsv = {
                    if (feed.items.isNotEmpty()) {
                        val csv = buildTransactionsCsv(feed.items)
                        val filename = "koakademy-transactions-${activeRange.apiValue}.csv"
                        platformActions.exportCsv(
                            fileName = filename,
                            csvContent = csv,
                            shareTitle = "Transactions (${activeRange.fullLabel})",
                        )
                        platformActions.performHapticFeedback(HapticPattern.Success)
                    }
                },
                onRecordPayment = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showRecordPaymentSheet = true
                },
            )
        },
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = scaffoldPadding.calculateTopPadding())
                .verticalScroll(scrollState)
                .padding(bottom = scaffoldPadding.calculateBottomPadding() + 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Sculpted Full-Bleed Tonal Stage (Timeframe + Hero Readout + Mode Track)
            TransactionsEditorialStage(
                analytics = feed.analytics,
                totalMatchingCount = feed.total,
                activeRange = activeRange,
                viewMode = viewMode,
                originFilter = originFilter,
                methodFilter = methodFilter,
                categoryFilter = categoryFilter,
                loading = loading,
                onSelectRange = { next ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeRange = next
                },
                onSelectMode = { next ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewMode = next
                },
            )

            // Status / Error banners
            AnimatedVisibility(
                visible = statusBanner != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                statusBanner?.let { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(IntrinsicSize.Min)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.primaryContainer.copy(alpha = 0.65f))
                            .clickable { statusBanner = null }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(colors.primary),
                        )
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss",
                            tint = colors.onPrimaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                errorMessage?.let { err ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.errorContainer.copy(alpha = 0.72f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = { refreshNonce++ },
                            shape = CircleShape,
                            color = colors.error,
                            contentColor = colors.onError,
                        ) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // 2. Main Animated Content: Analytics vs Ledger
            AnimatedContent(
                targetState = viewMode,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f)) { it / 18 }) togetherWith
                        fadeOut(tween(120))
                },
                label = "adminTransactionsMode",
            ) { mode ->
                when (mode) {
                    TransactionsViewMode.Analytics -> TransactionsAnalyticsContent(
                        analytics = feed.analytics,
                        recentItems = feed.items.take(4),
                        totalCount = feed.total,
                        loading = loading && feed.items.isEmpty(),
                        onDrillOrigin = { originKey -> drillIntoLedger(origin = originKey) },
                        onDrillMethod = { method -> drillIntoLedger(method = method) },
                        onDrillCategory = { catKey -> drillIntoLedger(category = catKey) },
                        onOpenLedgerAll = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewMode = TransactionsViewMode.Ledger
                        },
                        onInspectTransaction = ::openTransactionDetail,
                    )

                    TransactionsViewMode.Ledger -> TransactionsLedgerContent(
                        feed = feed,
                        searchQuery = searchQuery,
                        originFilter = originFilter,
                        methodFilter = methodFilter,
                        categoryFilter = categoryFilter,
                        hasActiveFilters = hasActiveFilters,
                        loading = loading,
                        loadingMore = loadingMore,
                        onSearchChange = { searchQuery = it },
                        onScanStudent = ::scanStudentForTransactions,
                        onSelectOrigin = { originFilter = it },
                        onSelectMethod = { methodFilter = it },
                        onClearCategory = { categoryFilter = "all" },
                        onClearAllFilters = ::clearAllFilters,
                        onInspectTransaction = ::openTransactionDetail,
                        onLoadMore = ::loadMorePage,
                    )
                }
            }
        }
    }

    // 3. Transaction Provenance & Receipt Detail Sheet
    inspectedDetail?.let { detail ->
        AdminTransactionDetailSheet(
            detail = detail,
            loading = loadingDetail,
            onDismiss = { inspectedDetail = null },
            onCopyReceipt = { text ->
                platformActions.copyToClipboard("Receipt Number", text)
                platformActions.performHapticFeedback(HapticPattern.Tick)
                statusBanner = "Copied $text to clipboard."
            },
            onShareSummary = { summary ->
                platformActions.shareText("Transaction ${detail.item.receiptNumber}", summary)
            },
        )
    }

    // 4. Quick Mobile Cashier Record Payment Sheet
    if (showRecordPaymentSheet) {
        QuickMobileCashierSheet(
            data = data,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onDismiss = { showRecordPaymentSheet = false },
            onRecorded = { studentId, studentName, amount, method, ref, msg ->
                showRecordPaymentSheet = false
                portalState.adminDeductedTotal += amount
                platformActions.performHapticFeedback(HapticPattern.Success)
                statusBanner = msg
                if (isLive) {
                    refreshNonce++
                } else {
                    val newItem = AdminTransactionItem(
                        id = "tx-new-${demoItems.size + 1}",
                        transactionNumber = "${4829109000L + demoItems.size}",
                        receiptNumber = ref.ifBlank { "OR-2026-${9200 + demoItems.size}" },
                        referenceNumber = ref,
                        studentId = studentId,
                        studentName = studentName,
                        studentProgram = data.offlineRoster.firstOrNull { it.studentId.equals(studentId, true) }?.program ?: "BSCS",
                        amount = amount,
                        paymentMethod = method,
                        status = "Paid",
                        originKey = AdminTransactionOrigin.MobileAdmin.key,
                        originLabel = AdminTransactionOrigin.MobileAdmin.label,
                        originChannel = AdminTransactionOrigin.MobileAdmin.channel,
                        originDetail = "Recorded via Mobile Admin Quick Cashier",
                        cashierName = "You",
                        cashierRole = "Administrator",
                        primaryCategory = "tuition_fee",
                        primaryCategoryLabel = "Tuition Fee",
                        description = "Cashier payment recorded via mobile admin",
                        chargeItems = listOf(AdminTransactionChargeItem("tuition_fee", "Tuition Fee", "assessment", amount)),
                        academicPeriod = "2026–2027 · Sem 1",
                        receiptEmailStatus = "queued",
                        paidAt = "Today · Just now",
                        relativeTime = "Just now",
                    )
                    demoItems = listOf(newItem) + demoItems
                }
            },
            onError = { err -> statusBanner = err },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. Pinned Minimal Top Bar + Sculpted Asymmetric Tonal Stage
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TransactionsPinnedTopBar(
    elevated: Boolean,
    canExport: Boolean,
    canRecord: Boolean = true,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onExportCsv: () -> Unit,
    onRecordPayment: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val barBg by animateColorAsState(
        targetValue = if (elevated) colors.surfaceContainer else colors.surfaceContainerLow,
        animationSpec = KoMotion.color,
        label = "txTopBarBg",
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = barBg,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface,
                        )
                    }
                    Text(
                        text = "Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh transactions",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (canExport) {
                        IconButton(onClick = onExportCsv, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = "Export CSV",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (canRecord) {
                        Surface(
                            onClick = onRecordPayment,
                            shape = CircleShape,
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Record",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            if (elevated) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionsEditorialStage(
    analytics: AdminTransactionAnalytics,
    totalMatchingCount: Int,
    activeRange: AdminTransactionRange,
    viewMode: TransactionsViewMode,
    originFilter: String,
    methodFilter: String,
    categoryFilter: String,
    loading: Boolean,
    onSelectRange: (AdminTransactionRange) -> Unit,
    onSelectMode: (TransactionsViewMode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val stageShape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 12.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = stageShape,
        color = colors.surfaceContainerLow,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle upper-right architectural contour arcs (Material 3 Expressive calm depth)
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.96f, 0f)
                val ringColor = colors.primary.copy(alpha = 0.06f)
                listOf(96.dp.toPx(), 156.dp.toPx(), 218.dp.toPx()).forEach { r ->
                    drawCircle(
                        color = ringColor,
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Morphing Timeframe Pill Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AdminTransactionRange.entries.forEach { range ->
                        val selected = range == activeRange
                        val corner by animateDpAsState(
                            targetValue = if (selected) 12.dp else 20.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            label = "rangeCorner_${range.apiValue}",
                        )
                        val bg by animateColorAsState(
                            targetValue = if (selected) colors.primary else colors.surfaceContainerHigh,
                            animationSpec = KoMotion.color,
                            label = "rangeBg_${range.apiValue}",
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            animationSpec = KoMotion.color,
                            label = "rangeFg_${range.apiValue}",
                        )
                        Surface(
                            onClick = { onSelectRange(range) },
                            shape = RoundedCornerShape(corner),
                            color = bg,
                            contentColor = fg,
                        ) {
                            Text(
                                text = range.chipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                // Editorial Big-Number Readout
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val filterQualifier = listOfNotNull(
                        originFilter.takeIf { it != "all" }?.let { AdminTransactionOrigin.fromKey(it).label },
                        methodFilter.takeIf { it != "all" },
                        categoryFilter.takeIf { it != "all" }?.replace('_', ' ')?.replaceFirstChar { it.uppercase() },
                    ).joinToString(" · ")

                    Text(
                        text = buildString {
                            append("COLLECTED · ")
                            append(analytics.rangeLabel.uppercase())
                            if (filterQualifier.isNotBlank()) {
                                append(" · ")
                                append(filterQualifier.uppercase())
                            }
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatTuitionAmount(analytics.totalVolume),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                                letterSpacing = (-0.6).sp,
                            ),
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        analytics.growthPercent?.let { growth ->
                            val positive = growth >= 0.0
                            val rounded = (abs(growth) * 10.0).roundToInt() / 10.0
                            val badgeBg = if (positive) colors.primaryContainer else colors.errorContainer
                            val badgeFg = if (positive) colors.onPrimaryContainer else colors.onErrorContainer
                            Surface(
                                shape = CircleShape,
                                color = badgeBg,
                                contentColor = badgeFg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = if (positive) {
                                            Icons.AutoMirrored.Outlined.TrendingUp
                                        } else {
                                            Icons.AutoMirrored.Outlined.TrendingDown
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "${if (positive) "+" else "-"}$rounded%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // Hairline-spaced compact KPI ribbon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StageInlineStat(
                            value = "${analytics.transactionCount}",
                            label = if (analytics.transactionCount == 1) "txn" else "txns",
                        )
                        StageStatDot()
                        StageInlineStat(
                            value = formatCompactCurrency(analytics.averageTicket),
                            label = "avg",
                        )
                        StageStatDot()
                        StageInlineStat(
                            value = formatCompactCurrency(analytics.todayVolume),
                            label = "today",
                        )
                    }
                }

                // Subtle loading wave when fetching live updates
                AnimatedVisibility(visible = loading) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }

                // Expressive Segmented Mode Switcher: Analytics vs Ledger
                KoSegmentedTrack(
                    items = TransactionsViewMode.entries,
                    selected = viewMode,
                    onSelect = onSelectMode,
                    label = { mode ->
                        if (mode == TransactionsViewMode.Ledger && totalMatchingCount > 0) {
                            "${mode.label} ($totalMatchingCount)"
                        } else {
                            mode.label
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun StageInlineStat(value: String, label: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = colors.onSurface,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

@Composable
private fun StageStatDot() {
    Box(
        modifier = Modifier
            .size(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. ANALYTICS TAB — Cardless, Editorial Material 3 Expressive Intelligence
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionsAnalyticsContent(
    analytics: AdminTransactionAnalytics,
    recentItems: List<AdminTransactionItem>,
    totalCount: Int,
    loading: Boolean,
    onDrillOrigin: (String) -> Unit,
    onDrillMethod: (String) -> Unit,
    onDrillCategory: (String) -> Unit,
    onOpenLedgerAll: () -> Unit,
    onInspectTransaction: (AdminTransactionItem) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var activeLens by remember { mutableStateOf(BreakdownLens.Channels) }

    if (loading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 56.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LoadingIndicator(color = colors.primary)
                Text(
                    text = "Analyzing transactions & origins…",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        return
    }

    if (analytics.transactionCount == 0 && recentItems.isEmpty()) {
        MinimalEmptyTransactionsState(
            title = "No transactions in ${analytics.rangeLabel.lowercase()}",
            subtitle = "Switch timeframe above or tap Record to log a new cashier payment.",
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        // Chapter 1: Interactive Collection Trend Bar Chart
        if (analytics.trend.isNotEmpty()) {
            TransactionTrendSection(series = analytics.trend)
        }

        // Chapter 2: Where Transactions Came From — Origin Donut & Provenance Ledger
        if (analytics.byOrigin.isNotEmpty()) {
            TransactionOriginAnalyticsSection(
                slices = analytics.byOrigin,
                totalVolume = analytics.totalVolume,
                onDrillOrigin = onDrillOrigin,
            )
        }

        // Chapter 3: Switchable Multi-Lens Breakdown (Channels · Fee Types · Programs · Cashiers)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            EditorialRuleHeader(
                eyebrow = "REVENUE BREAKDOWN",
                trailing = when (activeLens) {
                    BreakdownLens.Channels, BreakdownLens.Fees -> "Tap to filter"
                    BreakdownLens.Programs -> "Top programs"
                    BreakdownLens.Cashiers -> "By processor"
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BreakdownLens.entries.forEach { lens ->
                    KoMorphChip(
                        label = lens.label,
                        selected = activeLens == lens,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeLens = lens
                        },
                    )
                }
            }

            AnimatedContent(
                targetState = activeLens,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(110)) },
                label = "breakdownLens",
            ) { lens ->
                when (lens) {
                    BreakdownLens.Channels -> MethodBreakdownList(
                        slices = analytics.byMethod,
                        onSelectMethod = onDrillMethod,
                    )

                    BreakdownLens.Fees -> CategoryBreakdownList(
                        slices = analytics.byCategory,
                        onSelectCategory = onDrillCategory,
                    )

                    BreakdownLens.Programs -> ProgramBreakdownList(
                        slices = analytics.byProgram,
                    )

                    BreakdownLens.Cashiers -> CashierBreakdownList(
                        slices = analytics.topCashiers,
                    )
                }
            }
        }

        // Chapter 4: Recent Transactions Preview
        if (recentItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "RECENT TRANSACTIONS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.3.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = colors.outlineVariant.copy(alpha = 0.5f),
                    )
                    Text(
                        text = "View all ($totalCount) →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenLedgerAll)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    recentItems.forEachIndexed { idx, item ->
                        EditorialTransactionRow(
                            item = item,
                            onClick = { onInspectTransaction(item) },
                        )
                        if (idx < recentItems.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 54.dp),
                                color = colors.outlineVariant.copy(alpha = 0.42f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionTrendSection(
    series: List<AdminTransactionTrendPoint>,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val peakIdx = remember(series) {
        series.indices.maxByOrNull { series[it].volume } ?: series.lastIndex.coerceAtLeast(0)
    }
    var selectedIdx by remember(series) { mutableIntStateOf(peakIdx) }
    val selected = series.getOrNull(selectedIdx.coerceIn(0, series.lastIndex)) ?: series.last()
    val maxVol = remember(series) { (series.maxOfOrNull { it.volume } ?: 1.0).coerceAtLeast(1.0) }
    val avgVol = remember(series) {
        val nonZero = series.filter { it.volume > 0.0 }
        if (nonZero.isNotEmpty()) nonZero.sumOf { it.volume } / nonZero.size else 0.0
    }
    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(series) { animateIn = true }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EditorialRuleHeader(
            eyebrow = "COLLECTION TREND",
            trailing = "${selected.label} · ${formatCompactCurrency(selected.volume)} (${selected.count})",
            trailingHighlight = true,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp),
            ) {
                val avgFrac = (avgVol / maxVol).toFloat().coerceIn(0f, 0.92f)
                val dashColor = colors.outlineVariant
                if (avgVol > 0.0) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val y = size.height * (1f - avgFrac)
                        drawLine(
                            color = dashColor.copy(alpha = 0.7f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                        )
                    }
                }

                Row(
                    modifier = Modifier.matchParentSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    series.forEachIndexed { idx, pt ->
                        val isSel = idx == selectedIdx
                        val target = if (animateIn && pt.volume > 0.0) {
                            (pt.volume / maxVol).toFloat().coerceIn(0.10f, 1f)
                        } else {
                            0.05f
                        }
                        val animFrac by animateFloatAsState(
                            targetValue = target,
                            animationSpec = spring(dampingRatio = 0.74f, stiffness = 280f),
                            label = "txBar_$idx",
                        )
                        val barColor by animateColorAsState(
                            targetValue = when {
                                isSel -> colors.primary
                                pt.volume > 0.0 -> colors.primary.copy(alpha = 0.24f)
                                else -> colors.surfaceContainerHighest
                            },
                            animationSpec = KoMotion.color,
                            label = "txBarColor_$idx",
                        )
                        val topRadius by animateDpAsState(
                            targetValue = if (isSel) 10.dp else 16.dp,
                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 360f),
                            label = "txBarRad_$idx",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIdx = idx
                                },
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.78f)
                                    .fillMaxHeight(animFrac)
                                    .clip(RoundedCornerShape(topStart = topRadius, topEnd = topRadius, bottomStart = 5.dp, bottomEnd = 5.dp))
                                    .background(barColor),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                series.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIdx
                    // Avoid crowding labels when 10 buckets exist (show every other + selected)
                    val showLabel = series.size <= 8 || idx % 2 == 0 || isSel || idx == series.lastIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedIdx = idx
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (showLabel) pt.label else "",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionOriginAnalyticsSection(
    slices: List<AdminTransactionOriginSlice>,
    totalVolume: Double,
    onDrillOrigin: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var selectedIdx by remember(slices) { mutableIntStateOf(0) }
    val selected = slices.getOrNull(selectedIdx.coerceIn(0, slices.lastIndex)) ?: slices.first()

    val visualSpecs = slices.map { rememberOriginVisual(it.origin, colors) }
    var animateRing by remember { mutableStateOf(false) }
    LaunchedEffect(slices) { animateRing = true }
    val sweepScale by animateFloatAsState(
        targetValue = if (animateRing) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 210f),
        label = "originRingSweep",
    )
    val safeTotal = totalVolume.coerceAtLeast(0.01)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        EditorialRuleHeader(
            eyebrow = "WHERE TRANSACTIONS CAME FROM",
            trailing = "Tap source to inspect",
        )

        // Asymmetric Ring + Active Origin Callout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(120.dp)) {
                    val strokeW = 13.dp.toPx()
                    val inset = strokeW / 2f + 3.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    var startAngle = -90f
                    slices.forEachIndexed { idx, slice ->
                        val rawSweep = ((slice.volume / safeTotal).toFloat() * 360f) * sweepScale
                        val gap = if (slices.size > 1) 4.5f else 0f
                        val drawSweep = (rawSweep - gap).coerceAtLeast(2.5f)
                        val isSel = idx == selectedIdx
                        val accent = visualSpecs[idx].accent
                        drawArc(
                            color = accent.copy(alpha = if (isSel) 1f else 0.58f),
                            startAngle = startAngle,
                            sweepAngle = drawSweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(
                                width = if (isSel) strokeW + 3.5.dp.toPx() else strokeW,
                                cap = StrokeCap.Round,
                            ),
                        )
                        startAngle += rawSweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${selected.percent}%",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.onSurface,
                    )
                    Text(
                        text = selected.origin.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val selVisual = visualSpecs.getOrNull(selectedIdx)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (selVisual != null) {
                        Surface(
                            shape = selVisual.shape,
                            color = selVisual.container,
                            contentColor = selVisual.onContainer,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(selVisual.icon, contentDescription = null, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    Text(
                        text = selected.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = formatTuitionAmount(selected.volume),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "${selected.count} ${if (selected.count == 1) "transaction" else "transactions"} · ${selected.percent}% of total",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
                Surface(
                    onClick = { onDrillOrigin(selected.key) },
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.primary,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "View in Ledger",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Hairline-Ruled Origin Provenance Ledger
        Column(modifier = Modifier.fillMaxWidth()) {
            slices.forEachIndexed { idx, slice ->
                val visual = visualSpecs[idx]
                val isSel = idx == selectedIdx
                val barFill by animateFloatAsState(
                    targetValue = if (animateRing) (slice.percent / 100f).coerceIn(0.05f, 1f) else 0.04f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
                    label = "originBar_$idx",
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSel) colors.surfaceContainerLow else Color.Transparent)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (selectedIdx == idx) {
                                onDrillOrigin(slice.key)
                            } else {
                                selectedIdx = idx
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = visual.shape,
                        color = visual.container,
                        contentColor = visual.onContainer,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(visual.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatCompactCurrency(slice.volume),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.onSurface,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceContainerHighest),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barFill)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(visual.accent),
                                )
                            }
                            Text(
                                text = "${slice.count} · ${slice.percent}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Filter by ${slice.label}",
                        tint = colors.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onDrillOrigin(slice.key) },
                    )
                }

                if (idx < slices.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        color = colors.outlineVariant.copy(alpha = 0.38f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MethodBreakdownList(
    slices: List<AdminTransactionMethodSlice>,
    onSelectMethod: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.tertiary, colors.secondary, colors.primary.copy(alpha = 0.6f))
    if (slices.isEmpty()) {
        Text("No payment method data yet.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        slices.forEachIndexed { idx, slice ->
            ProportionalBreakdownRow(
                title = slice.method,
                subtitle = "${slice.count} ${if (slice.count == 1) "txn" else "txns"}",
                amountText = formatCompactCurrency(slice.volume),
                percent = slice.percent,
                accentColor = palette[idx % palette.size],
                onClick = { onSelectMethod(slice.method) },
            )
        }
    }
}

@Composable
private fun CategoryBreakdownList(
    slices: List<AdminTransactionCategorySlice>,
    onSelectCategory: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.tertiary, colors.secondary, Color(0xFF059669))
    if (slices.isEmpty()) {
        Text("No fee category breakdown available.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        slices.forEachIndexed { idx, slice ->
            ProportionalBreakdownRow(
                title = slice.label,
                subtitle = "${slice.count} ${if (slice.count == 1) "entry" else "entries"}",
                amountText = formatCompactCurrency(slice.volume),
                percent = slice.percent,
                accentColor = palette[idx % palette.size],
                onClick = { onSelectCategory(slice.key) },
            )
        }
    }
}

@Composable
private fun ProgramBreakdownList(
    slices: List<AdminTransactionProgramSlice>,
) {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.tertiary, colors.secondary, colors.primary.copy(alpha = 0.6f))
    if (slices.isEmpty()) {
        Text("No program revenue breakdown available.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        slices.forEachIndexed { idx, slice ->
            ProportionalBreakdownRow(
                title = "${slice.code} · ${slice.title}",
                subtitle = "${slice.count} ${if (slice.count == 1) "payment" else "payments"}",
                amountText = formatCompactCurrency(slice.volume),
                percent = slice.percent,
                accentColor = palette[idx % palette.size],
                onClick = null,
            )
        }
    }
}

@Composable
private fun CashierBreakdownList(
    slices: List<AdminTransactionCashierSlice>,
) {
    val colors = MaterialTheme.colorScheme
    if (slices.isEmpty()) {
        Text("No processor attribution recorded.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        return
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        slices.forEachIndexed { idx, cashier ->
            val initials = cashier.name
                .split(' ')
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifEmpty { "S" }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = SquircleShape,
                    color = if (idx == 0) colors.primaryContainer else colors.surfaceContainerHigh,
                    contentColor = if (idx == 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = cashier.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${cashier.role} · ${cashier.count} txns · Avg ${formatCompactCurrency(cashier.avgTicket)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatCompactCurrency(cashier.volume),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.onSurface,
                    )
                    Text(
                        text = "${cashier.percent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.primary,
                    )
                }
            }
            if (idx < slices.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 50.dp),
                    color = colors.outlineVariant.copy(alpha = 0.38f),
                )
            }
        }
    }
}

@Composable
private fun ProportionalBreakdownRow(
    title: String,
    subtitle: String,
    amountText: String,
    percent: Int,
    accentColor: Color,
    onClick: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    val fill by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0.05f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
        label = "breakdownFill",
    )
    val rowMod = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    } else {
        Modifier.fillMaxWidth().padding(vertical = 2.dp)
    }

    Column(
        modifier = rowMod,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$amountText · $percent%",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.onSurface,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHighest),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fill)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(accentColor),
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. LEDGER TAB — Searchable, Filterable Editorial Transaction Feed
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionsLedgerContent(
    feed: AdminTransactionsFeed,
    searchQuery: String,
    originFilter: String,
    methodFilter: String,
    categoryFilter: String,
    hasActiveFilters: Boolean,
    loading: Boolean,
    loadingMore: Boolean,
    onSearchChange: (String) -> Unit,
    onScanStudent: () -> Unit,
    onSelectOrigin: (String) -> Unit,
    onSelectMethod: (String) -> Unit,
    onClearCategory: () -> Unit,
    onClearAllFilters: () -> Unit,
    onInspectTransaction: (AdminTransactionItem) -> Unit,
    onLoadMore: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val availableOrigins = feed.analytics.availableOrigins
    val availableMethods = feed.analytics.availableMethods

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Search pill + QR scan button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                KoTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    leadingIcon = Icons.Outlined.Search,
                    placeholder = "Student, OR #, cashier, origin…",
                    singleLine = true,
                    cornerRadius = 999.dp,
                )
            }
            if (searchQuery.isNotBlank()) {
                Surface(
                    onClick = { onSearchChange("") },
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Surface(
                onClick = onScanStudent,
                shape = CircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = "Scan student ID",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Origin Provenance Filter Chips
        if (availableOrigins.isNotEmpty() || originFilter != "all") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KoMorphChip(
                        label = "All Origins",
                        selected = originFilter == "all",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectOrigin("all")
                        },
                    )
                    availableOrigins.forEach { facet ->
                        KoMorphChip(
                            label = facet.label,
                            count = facet.count,
                            selected = originFilter.equals(facet.key, ignoreCase = true),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectOrigin(if (originFilter == facet.key) "all" else facet.key)
                            },
                        )
                    }
                }

                // Secondary Payment Method Filter Row
                if (availableMethods.size > 1 || methodFilter != "all") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CompactFilterPill(
                            label = "All Methods",
                            selected = methodFilter == "all",
                            onClick = { onSelectMethod("all") },
                        )
                        availableMethods.forEach { m ->
                            CompactFilterPill(
                                label = "${m.label} (${m.count})",
                                selected = methodFilter.equals(m.key, ignoreCase = true),
                                onClick = { onSelectMethod(if (methodFilter.equals(m.key, true)) "all" else m.key) },
                            )
                        }
                    }
                }
            }
        }

        // Active Filter Summary Strip
        AnimatedVisibility(visible = hasActiveFilters) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${feed.total} matching · ${formatTuitionAmount(feed.filteredVolume)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (categoryFilter != "all") {
                        Surface(
                            onClick = onClearCategory,
                            shape = CircleShape,
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Text(
                                text = "${categoryFilter.replace('_', ' ')} ×",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onClearAllFilters)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

        // Results
        if (loading && feed.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                LoadingIndicator(color = colors.primary)
            }
        } else if (feed.items.isEmpty()) {
            MinimalEmptyTransactionsState(
                title = "No matching transactions",
                subtitle = if (hasActiveFilters) {
                    "Try clearing origin, method, or search filters."
                } else {
                    "Transactions recorded across Web Cashier, Enrollment, Mobile, and Tuition Requests appear here."
                },
                actionLabel = if (hasActiveFilters) "Reset Filters" else null,
                onAction = if (hasActiveFilters) onClearAllFilters else null,
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                feed.items.forEachIndexed { idx, item ->
                    EditorialTransactionRow(
                        item = item,
                        onClick = { onInspectTransaction(item) },
                    )
                    if (idx < feed.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp),
                            color = colors.outlineVariant.copy(alpha = 0.42f),
                        )
                    }
                }
            }

            if (feed.hasMore) {
                Spacer(Modifier.height(4.dp))
                KoButton(
                    text = "Load more (${feed.total - feed.items.size} remaining)",
                    loading = loadingMore,
                    loadingText = "Loading more…",
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onLoadMore,
                )
            }
        }
    }
}

@Composable
private fun CompactFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
        )
    }
}

/**
 * Minimal, cardless editorial transaction row showcasing student, receipt, method,
 * exact amount, and unmistakable origin provenance pill.
 */
@Composable
internal fun EditorialTransactionRow(
    item: AdminTransactionItem,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val visual = rememberOriginVisual(item.origin, colors)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = visual.shape,
            color = visual.container,
            contentColor = visual.onContainer,
            modifier = Modifier.size(42.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = item.originLabel,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = item.studentName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.receiptNumber} · ${item.paymentMethod} · ${item.relativeTime}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // Provenance line: Where it came from + processor/category
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = visual.container.copy(alpha = 0.72f),
                    contentColor = visual.onContainer,
                ) {
                    Text(
                        text = item.originReferenceId?.let { ref ->
                            if (item.origin == AdminTransactionOrigin.TuitionRequest) {
                                "${item.originLabel} #$ref"
                            } else {
                                item.originLabel
                            }
                        } ?: item.originLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = buildString {
                        if (item.cashierName.isNotBlank() && !item.cashierName.equals("System", true)) {
                            append(item.cashierName)
                            append(" · ")
                        }
                        append(item.primaryCategoryLabel)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = colors.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = formatTuitionAmount(item.amount),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.primary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (item.statusKey == "paid") Color(0xFF16A34A) else colors.tertiary,
                        ),
                )
                Text(
                    text = item.status,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. TRANSACTION PROVENANCE & RECEIPT DETAIL SHEET (Reusable across Admin)
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AdminTransactionDetailSheet(
    detail: AdminTransactionDetail,
    loading: Boolean,
    onDismiss: () -> Unit,
    onCopyReceipt: (String) -> Unit,
    onShareSummary: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val item = detail.item
    val visual = rememberOriginVisual(item.origin, colors)

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Sculpted Official Receipt Header (TicketCutoutShape)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TicketCutoutShape(cutoutFraction = 0.62f, cornerRadius = 24.dp, notchRadius = 8.dp),
                color = colors.surfaceContainerHigh.copy(alpha = 0.65f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "TRANSACTION RECEIPT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.primary,
                            )
                            Text(
                                text = formatTuitionAmount(item.amount),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.onSurface,
                            )
                        }
                        Surface(
                            shape = SoftStarburstShape(lobes = 10, depthFraction = 0.08f),
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                            modifier = Modifier.size(46.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = item.status, modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    // Dashed perforation divider
                    val dashColor = colors.outlineVariant
                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                        drawLine(
                            color = dashColor.copy(alpha = 0.7f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.receiptNumber,
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "TX #${item.transactionNumber} · ${item.paidAt}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Surface(
                            onClick = { onCopyReceipt(item.receiptNumber) },
                            shape = CircleShape,
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.primary,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("Copy", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (loading) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }

            // Section 1: Where This Transaction Came From (Provenance Trail)
            val channelDisplay = when (item.originChannel.lowercase()) {
                "student_portal" -> "Student Portal"
                "web" -> "Web Portal"
                "mobile" -> "Mobile App"
                "enrollment" -> "Enrollment"
                "pos" -> "Campus POS"
                "batch" -> "Batch Upload"
                else -> "System"
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialRuleHeader(eyebrow = "WHERE IT CAME FROM", trailing = channelDisplay)

                ProvenanceStepRow(
                    icon = visual.icon,
                    iconShape = visual.shape,
                    iconContainer = visual.container,
                    iconTint = visual.onContainer,
                    label = "Origin Source",
                    value = item.originLabel,
                    detail = item.originDetail.ifBlank { detail.adminLedgerDescription },
                    showConnector = true,
                )
                ProvenanceStepRow(
                    icon = Icons.Outlined.CreditCard,
                    iconShape = CircleShape,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.primary,
                    label = "Payment Channel",
                    value = item.paymentMethod,
                    detail = item.referenceNumber.takeIf { it.isNotBlank() && it != item.receiptNumber }?.let { "Reference: $it" }
                        ?: "Settled · ${item.status}",
                    showConnector = true,
                )
                ProvenanceStepRow(
                    icon = Icons.Outlined.Person,
                    iconShape = SquircleShape,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    label = "Processed By",
                    value = item.cashierName,
                    detail = item.cashierRole,
                    showConnector = true,
                )
                val delivery = detail.receiptDelivery
                val deliveryText = when (delivery.status.lowercase()) {
                    "sent", "delivered" -> buildString {
                        append("eReceipt Sent")
                        if (delivery.documentNumber.isNotBlank()) append(" · ${delivery.documentNumber}")
                    }
                    "queued", "pending" -> "eReceipt Queued"
                    "failed" -> "eReceipt Delivery Failed"
                    else -> if (delivery.documentNumber.isNotBlank()) "Receipt ${delivery.documentNumber}" else "Not emailed yet"
                }
                ProvenanceStepRow(
                    icon = Icons.Outlined.Email,
                    iconShape = CircleShape,
                    iconContainer = colors.surfaceContainerHigh,
                    iconTint = colors.onSurfaceVariant,
                    label = "Receipt Delivery",
                    value = deliveryText,
                    detail = listOfNotNull(
                        delivery.recipient.takeIf { it.isNotBlank() },
                        delivery.sentAt.takeIf { it.isNotBlank() },
                    ).joinToString(" · "),
                    showConnector = false,
                )
            }

            // Linked Tuition Request or Enrollment provenance note
            detail.linkedTuitionRequest?.let { req ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceContainerLow)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Linked Tuition Update Request #${req.id}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        if (req.resolutionNote.isNotBlank()) {
                            Text(
                                text = req.resolutionNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        if (req.submittedAt.isNotBlank()) {
                            Text(
                                text = "Submitted ${req.submittedAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            }

            detail.linkedEnrollment?.let { enr ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceContainerLow)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Linked Enrollment #${enr.id}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        Text(
                            text = "${enr.schoolYear} · Semester ${enr.semester}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                    ) {
                        Text(
                            text = enr.status.ifBlank { "Enrolled" },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Section 2: Student & Account Standing
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialRuleHeader(
                    eyebrow = "STUDENT ACCOUNT",
                    trailing = item.academicPeriod.ifBlank { item.studentProgram },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.studentName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                        Text(
                            text = listOfNotNull(
                                item.studentId.takeIf { it.isNotBlank() && it != "—" },
                                item.studentProgram.takeIf { it.isNotBlank() },
                                item.studentYearLevel.takeIf { it.isNotBlank() },
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                detail.studentBalance?.let { bal ->
                    val paidFrac = if (bal.overallTuition > 0.0) {
                        (bal.totalPaid / bal.overallTuition).toFloat().coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceContainerHighest),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(paidFrac)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(colors.primary),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Paid ${formatTuitionAmount(bal.totalPaid)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                text = if (bal.remainingBalance <= 0.0) {
                                    "Fully Paid"
                                } else {
                                    "Balance ${formatTuitionAmount(bal.remainingBalance)}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (bal.remainingBalance <= 0.0) Color(0xFF16A34A) else colors.primary,
                            )
                        }
                    }
                }
            }

            // Section 3: Itemized Charge Allocation
            val charges = item.chargeItems.ifEmpty {
                listOf(AdminTransactionChargeItem(item.primaryCategory, item.primaryCategoryLabel, "assessment", item.amount))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialRuleHeader(
                    eyebrow = "CHARGE ALLOCATION",
                    trailing = "${charges.size} ${if (charges.size == 1) "item" else "items"}",
                )
                charges.forEachIndexed { idx, charge ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = charge.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurface,
                            )
                            if (charge.notes.isNotBlank()) {
                                Text(
                                    text = charge.notes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            text = formatTuitionAmount(charge.amount),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onSurface,
                        )
                    }
                    if (idx < charges.lastIndex) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                    }
                }
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.65f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total Settled",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = formatTuitionAmount(item.amount),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.primary,
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "REMARKS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold),
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KoButton(
                    text = "Share Summary",
                    leadingIcon = Icons.Outlined.Share,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val summary = buildString {
                            appendLine("KoAkademy Transaction Receipt")
                            appendLine("Receipt: ${item.receiptNumber} (TX #${item.transactionNumber})")
                            appendLine("Student: ${item.studentName} (${item.studentId})")
                            appendLine("Amount: ${formatTuitionAmount(item.amount)} via ${item.paymentMethod}")
                            appendLine("Origin: ${item.originLabel}${item.originDetail.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()}")
                            appendLine("Processed by: ${item.cashierName}")
                            appendLine("Date: ${item.paidAt}")
                        }
                        onShareSummary(summary)
                    },
                )
                KoButton(
                    text = "Done",
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    modifier = Modifier.weight(0.7f),
                    onClick = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun ProvenanceStepRow(
    icon: ImageVector,
    iconShape: Shape,
    iconContainer: Color,
    iconTint: Color,
    label: String,
    value: String,
    detail: String,
    showConnector: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(34.dp),
        ) {
            Surface(
                shape = iconShape,
                color = iconContainer,
                contentColor = iconTint,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .padding(vertical = 3.dp)
                        .background(colors.outlineVariant.copy(alpha = 0.6f)),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showConnector) 12.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.8.sp),
                color = colors.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. Quick Mobile Cashier Sheet
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickMobileCashierSheet(
    data: AdminPortalData,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onDismiss: () -> Unit,
    onRecorded: (studentId: String, studentName: String, amount: Double, method: String, ref: String, message: String) -> Unit,
    onError: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()

    var studentQuery by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("GCash") }
    var refText by remember { mutableStateOf("") }
    var remarksText by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "MOBILE CASHIER",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Record transaction",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Surface(
                    onClick = {
                        platformActions.scanStudentCode(
                            title = "Scan Student for Payment",
                            subtitle = "Scan student QR or barcode to prefill ID",
                            onScanned = { res ->
                                scope.launch {
                                    val r = resolveScannedStudent(
                                        rawValue = res.rawValue,
                                        formatLabel = res.formatLabel,
                                        data = data,
                                        institution = institution,
                                        authToken = authToken,
                                    )
                                    if (r != null) studentQuery = r.studentId
                                }
                            },
                            onInfo = onError,
                        )
                    },
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Scan ID", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            KoTextField(
                value = studentQuery,
                onValueChange = { studentQuery = it },
                label = "Student ID or Email *",
                placeholder = "2024-00123",
                singleLine = true,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KoTextField(
                    value = amountText,
                    onValueChange = { raw -> if (raw.all { it.isDigit() || it == '.' }) amountText = raw },
                    label = "Amount (₱) *",
                    placeholder = "5000.00",
                    singleLine = true,
                    tabularFigures = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                KoTextField(
                    value = refText,
                    onValueChange = { refText = it },
                    label = "OR / Ref #",
                    placeholder = "OR-2026-9201",
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickCashierMethods.forEach { m ->
                    KoMorphChip(label = m, selected = method == m, onClick = { method = m })
                }
            }

            KoTextField(
                value = remarksText,
                onValueChange = { remarksText = it },
                label = "Remarks (optional)",
                placeholder = "Prelim / Midterm payment note",
                singleLine = true,
            )

            val parsedAmount = amountText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }
            KoButton(
                text = parsedAmount?.let { "Post ${formatTuitionAmount(it)}" } ?: "Post Payment",
                loading = submitting,
                loadingText = "Recording…",
                enabled = studentQuery.isNotBlank() && parsedAmount != null && !submitting,
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Large,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val amt = parsedAmount ?: return@KoButton
                    if (isLive) {
                        submitting = true
                        scope.launch {
                            recordAdminTuitionPayment(
                                serverUrl = institution.serverUrl,
                                token = authToken.orEmpty(),
                                studentQuery = studentQuery.trim(),
                                amount = amt,
                                paymentMethod = method,
                                referenceNumber = refText.trim().ifBlank { null },
                                remarks = remarksText.trim().ifBlank { null },
                            ).onSuccess { msg ->
                                onRecorded(studentQuery.trim(), studentQuery.trim(), amt, method, refText.trim(), msg)
                            }.onFailure { err ->
                                submitting = false
                                onError(err.message ?: "Failed to record payment.")
                            }
                        }
                    } else {
                        val name = data.offlineRoster.firstOrNull {
                            it.studentId.equals(studentQuery.trim(), true)
                        }?.fullName ?: "Student ${studentQuery.trim()}"
                        onRecorded(
                            studentQuery.trim(),
                            name,
                            amt,
                            method,
                            refText.trim(),
                            "Posted ${formatTuitionAmount(amt)} ($method) via Mobile Cashier.",
                        )
                    }
                },
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared Editorial Primitives
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EditorialRuleHeader(
    eyebrow: String,
    trailing: String = "",
    trailingHighlight: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.onSurfaceVariant,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = colors.outlineVariant.copy(alpha = 0.5f),
        )
        if (trailing.isNotBlank()) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = if (trailingHighlight) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (trailingHighlight) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MinimalEmptyTransactionsState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = SquircleShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.primary,
            modifier = Modifier.size(54.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(26.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            KoButton(
                text = actionLabel,
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Small,
                onClick = onAction,
            )
        }
    }
}

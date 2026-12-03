package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.myapplication.portal.AdminApprovalStatus
import com.example.myapplication.portal.AdminPageMeta
import com.example.myapplication.portal.AdminTuitionReceiptAttachment
import com.example.myapplication.portal.AdminTuitionUpdateQueueItem
import com.example.myapplication.portal.AdminTuitionUpdateQueueSummary
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.LocalOfflineMutationQueue
import com.example.myapplication.ui.LocalSilentPortalRefresh
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.SampleAdminTuitionUpdateQueue
import com.example.myapplication.ui.approveAdminTuitionUpdateRequest
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoEmptyStateCard
import com.example.myapplication.ui.components.KoFullScreenPageDialog
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoRecordSkeletonList
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.downloadTuitionRequestReceiptFile
import com.example.myapplication.ui.fetchAdminTuitionUpdateRequests
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rejectAdminTuitionUpdateRequest
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TuitionQueueStatusFilters = listOf(
    "open" to "Open",
    "pending" to "Pending",
    "in_review" to "In Review",
    "resolved" to "Resolved",
    "rejected" to "Returned",
    "all" to "All",
)

private val QueuePaymentMethods = listOf("GCash", "Cash", "Bank Transfer", "Maya", "Online Payment")

internal fun AdminTuitionReceiptAttachment.isPdfAttachment(): Boolean =
    mimeType.equals("application/pdf", ignoreCase = true) ||
        fileName?.endsWith(".pdf", ignoreCase = true) == true

internal fun AdminTuitionReceiptAttachment.isImageAttachment(): Boolean =
    !isPdfAttachment() && (
        mimeType?.startsWith("image/", ignoreCase = true) == true ||
            fileName?.let { fn ->
                fn.endsWith(".jpg", true) || fn.endsWith(".jpeg", true) || fn.endsWith(".png", true) || fn.endsWith(".webp", true)
            } == true ||
            !imageUrl.isNullOrBlank()
        )

/**
 * Full-screen interactive proof-of-payment receipt viewer supporting pinch-to-zoom, pan,
 * double-tap zoom toggle, multi-receipt switching, and external PDF/document viewing.
 */
@Composable
fun AdminReceiptZoomViewerDialog(
    receipts: List<AdminTuitionReceiptAttachment>,
    initialIndex: Int = 0,
    serverUrl: String,
    authToken: String?,
    currency: String = "₱",
    onDismiss: () -> Unit,
) {
    if (receipts.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val openDocument = rememberDocumentOpener()

    var currentIndex by remember(receipts, initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, receipts.lastIndex))
    }
    var zoomScale by remember(currentIndex) { mutableFloatStateOf(1f) }
    var panOffset by remember(currentIndex) { mutableStateOf(Offset.Zero) }
    var downloadingPdf by remember { mutableStateOf(false) }
    var viewerStatus by remember { mutableStateOf<String?>(null) }

    val active = receipts[currentIndex.coerceIn(0, receipts.lastIndex)]
    val isPdf = active.isPdfAttachment()
    val isLive = serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    fun openReceiptExternally() {
        if (!isLive) {
            viewerStatus = "Connect to your live KoAkademy server to download original receipt files."
            return
        }
        downloadingPdf = true
        viewerStatus = null
        scope.launch {
            when (
                val res = downloadTuitionRequestReceiptFile(
                    serverUrl = serverUrl,
                    bearerToken = authToken.orEmpty(),
                    receiptId = active.id,
                    fallbackFileName = active.fileName,
                    fallbackMimeType = active.mimeType,
                )
            ) {
                is KoApiResult.Success -> {
                    downloadingPdf = false
                    val doc = res.value
                    openDocument(doc.fileName, doc.mimeType, doc.bytes) { err ->
                        viewerStatus = err
                    }
                }
                is KoApiResult.Failure -> {
                    downloadingPdf = false
                    viewerStatus = res.message
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0C10)),
        ) {
            // Main zoomable image canvas or PDF card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 84.dp, bottom = 112.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isPdf) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = SoftStarburstShape(10),
                                color = colors.errorContainer,
                                contentColor = colors.onErrorContainer,
                                modifier = Modifier.size(64.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(30.dp))
                                }
                            }
                            Text(
                                text = active.fileName ?: "Proof of Payment (PDF)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                            )
                            Text(
                                text = buildString {
                                    if (active.receiptNumber.isNotBlank()) append("Receipt #${active.receiptNumber}")
                                    active.amount?.let { amt ->
                                        if (isNotEmpty()) append(" · ")
                                        append(formatTuitionAmount(amt, currency))
                                    }
                                }.ifBlank { "PDF proof of payment attachment" },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            KoButton(
                                text = if (downloadingPdf) "Opening PDF…" else "Open PDF in Viewer",
                                leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Medium,
                                loading = downloadingPdf,
                                onClick = ::openReceiptExternally,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentIndex) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextScale = (zoomScale * zoom).coerceIn(1f, 5f)
                                    zoomScale = nextScale
                                    panOffset = if (nextScale > 1.02f) {
                                        Offset(
                                            x = (panOffset.x + pan.x).coerceIn(-650f * nextScale, 650f * nextScale),
                                            y = (panOffset.y + pan.y).coerceIn(-900f * nextScale, 900f * nextScale),
                                        )
                                    } else {
                                        Offset.Zero
                                    }
                                }
                            }
                            .pointerInput(currentIndex) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (zoomScale > 1.15f) {
                                            zoomScale = 1f
                                            panOffset = Offset.Zero
                                        } else {
                                            zoomScale = 2.5f
                                        }
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val resolvedUrl = active.imageUrl?.takeIf { it.isNotBlank() }
                            ?: if (isLive) "${serverUrl.trimEnd('/')}/api/v1/student/tuition-update-requests/receipts/${active.id}" else null
                        KoRemotePhoto(
                            url = resolvedUrl,
                            contentDescription = active.fileName ?: "Receipt ${active.receiptNumber}",
                            bearerToken = authToken,
                            cacheKey = "admin-receipt-${active.id}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoomScale
                                    scaleY = zoomScale
                                    translationX = panOffset.x
                                    translationY = panOffset.y
                                },
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFF1A1E26),
                                modifier = Modifier.padding(24.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(44.dp),
                                    )
                                    Text(
                                        text = active.receiptNumber.ifBlank { "Receipt #${active.id}" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = active.fileName ?: if (isLive) "Loading proof of payment…" else "Demo receipt preview (connect live server to inspect image)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Top Floating Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close receipt viewer", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = active.receiptNumber.ifBlank { active.fileName ?: "Receipt #${active.id}" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            active.amount?.let { append(formatTuitionAmount(it, currency)) }
                            if (!active.fileName.isNullOrBlank()) {
                                if (isNotEmpty()) append(" · ")
                                append(active.fileName)
                            }
                        }.ifBlank { "Pinch or double-tap to zoom" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isLive) {
                    IconButton(onClick = ::openReceiptExternally, enabled = !downloadingPdf) {
                        if (downloadingPdf) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open externally", tint = Color.White)
                        }
                    }
                }
            }

            // Bottom Zoom & Multi-Receipt Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                viewerStatus?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFCA5A5),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (receipts.size > 1) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            receipts.forEachIndexed { idx, r ->
                                val selected = idx == currentIndex
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) colors.primary else Color.White.copy(alpha = 0.16f),
                                    contentColor = if (selected) colors.onPrimary else Color.White,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { currentIndex = idx },
                                ) {
                                    Text(
                                        text = r.receiptNumber.ifBlank { "Receipt ${idx + 1}" },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = if (isPdf) "PDF Document" else "${(zoomScale * 100).toInt()}% · Double-tap or pinch to zoom",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (!isPdf) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    zoomScale = (zoomScale - 0.5f).coerceAtLeast(1f)
                                    if (zoomScale <= 1.02f) panOffset = Offset.Zero
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Outlined.ZoomOut, contentDescription = "Zoom out", tint = Color.White)
                            }
                            IconButton(
                                onClick = {
                                    zoomScale = 1f
                                    panOffset = Offset.Zero
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset zoom", tint = Color.White)
                            }
                            IconButton(
                                onClick = { zoomScale = (zoomScale + 0.5f).coerceAtMost(5f) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom in", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated full-screen Admin Finance Tuition Update Requests Queue (`GET /api/v1/admin/tuition-update-requests`,
 * `/approve`, `/reject`) with server search, status filter tabs, pagination, and full-screen receipt verification.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTuitionQueueScreen(
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    initialQuery: String = "",
    initialRequestId: Long? = null,
    embeddedInPane: Boolean = false,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    var refreshNonce by remember { mutableIntStateOf(0) }

    if (embeddedInPane) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tuition Update Queue",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Verify student proof-of-payment receipts & deduct tuition balances",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (isLive) {
                    IconButton(onClick = { refreshNonce++ }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh tuition queue")
                    }
                }
            }
            AdminTuitionQueueBody(
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                initialQuery = initialQuery,
                initialRequestId = initialRequestId,
                refreshNonce = refreshNonce,
            )
            Spacer(Modifier.height(16.dp))
        }
        return
    }

    PlatformBackHandler(enabled = true, onBack = onBack)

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
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Tuition Update Queue",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Finance receipt review & ledger deduction",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    if (isLive) {
                        IconButton(onClick = { refreshNonce++ }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh queue")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AdminTuitionQueueBody(
                institution = institution,
                authToken = authToken,
                portalState = portalState,
                initialQuery = initialQuery,
                initialRequestId = initialRequestId,
                refreshNonce = refreshNonce,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AdminTuitionQueueBody(
    institution: InstitutionBrandConfig,
    authToken: String?,
    portalState: PortalSessionState,
    initialQuery: String = "",
    initialRequestId: Long? = null,
    refreshNonce: Int = 0,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val mutationQueue = LocalOfflineMutationQueue.current
    val silentPortalRefresh = LocalSilentPortalRefresh.current
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var statusFilter by remember { mutableStateOf("open") }
    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var currency by remember { mutableStateOf("₱") }
    var summary by remember {
        mutableStateOf(
            if (isLive) {
                AdminTuitionUpdateQueueSummary()
            } else {
                AdminTuitionUpdateQueueSummary(
                    total = SampleAdminTuitionUpdateQueue.size,
                    open = SampleAdminTuitionUpdateQueue.count { it.isOpen },
                    pending = SampleAdminTuitionUpdateQueue.count { it.status == "pending" },
                    inReview = SampleAdminTuitionUpdateQueue.count { it.status == "in_review" },
                    resolved = SampleAdminTuitionUpdateQueue.count { it.status == "resolved" },
                    rejected = SampleAdminTuitionUpdateQueue.count { it.status == "rejected" },
                )
            },
        )
    }
    var items by remember(isLive) {
        mutableStateOf(if (isLive) emptyList() else SampleAdminTuitionUpdateQueue)
    }
    var pageMeta by remember { mutableStateOf(AdminPageMeta()) }
    var loading by remember { mutableStateOf(isLive) }
    var loadingMore by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var selectedItem by remember { mutableStateOf<AdminTuitionUpdateQueueItem?>(null) }
    var consumedInitialId by remember(initialRequestId) { mutableStateOf(false) }

    fun loadPage(page: Int, append: Boolean) {
        if (!isLive) return
        scope.launch {
            if (append) loadingMore = true else loading = true
            errorMessage = null
            fetchAdminTuitionUpdateRequests(
                serverUrl = institution.serverUrl,
                token = authToken.orEmpty(),
                status = statusFilter,
                query = searchQuery,
                page = page,
                perPage = 30,
            ).onSuccess { res ->
                currency = res.currency
                summary = res.summary
                pageMeta = res.meta
                items = if (append) {
                    val existingIds = items.map { it.id }.toSet()
                    items + res.requests.filterNot { it.id in existingIds }
                } else {
                    res.requests
                }
                if (initialRequestId != null && !consumedInitialId) {
                    items.firstOrNull { it.id == initialRequestId }?.let {
                        selectedItem = it
                        consumedInitialId = true
                    }
                }
            }.onFailure { err ->
                errorMessage = err.message ?: "Failed to load tuition update requests."
            }
            loading = false
            loadingMore = false
        }
    }

    // Debounced server-side search + filter reload
    LaunchedEffect(statusFilter, searchQuery, isLive, refreshNonce) {
        if (!isLive) {
            if (initialRequestId != null && !consumedInitialId) {
                items.firstOrNull { it.id == initialRequestId }?.let {
                    selectedItem = it
                    consumedInitialId = true
                }
            }
            return@LaunchedEffect
        }
        if (searchQuery.isNotBlank()) delay(300L)
        loadPage(page = 1, append = false)
    }

    val visibleItems = remember(items, statusFilter, searchQuery, isLive) {
        if (isLive) {
            items
        } else {
            val needle = searchQuery.trim().lowercase()
            items.filter { row ->
                val matchesStatus = when (statusFilter) {
                    "open" -> row.isOpen
                    "all" -> true
                    else -> row.status.equals(statusFilter, ignoreCase = true)
                }
                val matchesQ = needle.isEmpty() ||
                    row.studentName.lowercase().contains(needle) ||
                    row.studentId.lowercase().contains(needle) ||
                    (row.receiptNumber?.lowercase()?.contains(needle) == true) ||
                    row.details.lowercase().contains(needle)
                matchesStatus && matchesQ
            }
        }
    }

    // 1. Summary KPI Strip
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QueueKpiCell("Open", summary.open.toString(), highlight = summary.open > 0, modifier = Modifier.weight(1f))
            VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 6.dp))
            QueueKpiCell("Pending", summary.pending.toString(), modifier = Modifier.weight(1f))
            VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 6.dp))
            QueueKpiCell("Resolved", summary.resolved.toString(), modifier = Modifier.weight(1f))
            VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 6.dp))
            QueueKpiCell("Returned", summary.rejected.toString(), modifier = Modifier.weight(1f))
        }
    }

    // 2. Search Bar
    KoTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = "Search student name, ID, receipt #, or note…",
        leadingIcon = Icons.Outlined.Search,
        singleLine = true,
    )

    // 3. Status Filter Chips
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TuitionQueueStatusFilters.forEach { (key, label) ->
            val count = when (key) {
                "open" -> summary.open
                "pending" -> summary.pending
                "in_review" -> summary.inReview
                "resolved" -> summary.resolved
                "rejected" -> summary.rejected
                else -> summary.total
            }
            KoMorphChip(
                label = label,
                count = count.takeIf { it > 0 },
                selected = statusFilter == key,
                onClick = { statusFilter = key },
            )
        }
    }

    // 4. Feedback Banner
    AnimatedVisibility(
        visible = !feedbackBanner.isNullOrBlank(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        feedbackBanner?.let { msg ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { feedbackBanner = null }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    // 5. Loading Skeletons / Error / Empty / List
    when {
        loading && visibleItems.isEmpty() -> {
            KoRecordSkeletonList(count = 4)
        }

        errorMessage != null && visibleItems.isEmpty() -> {
            KoEmptyStateCard(
                icon = Icons.Outlined.ErrorOutline,
                title = "Couldn't load tuition queue",
                subtitle = errorMessage.orEmpty(),
                actionLabel = "Retry",
                onAction = { loadPage(page = 1, append = false) },
            )
        }

        visibleItems.isEmpty() -> {
            KoEmptyStateCard(
                icon = Icons.Outlined.Payments,
                title = if (statusFilter == "open") "No open tuition requests" else "No matching requests",
                subtitle = if (searchQuery.isNotBlank()) {
                    "Try a different student name, ID, or receipt reference."
                } else {
                    "Student proof-of-payment submissions and fee adjustment requests appear here."
                },
                actionLabel = if (searchQuery.isNotBlank() || statusFilter != "all") "Show All" else null,
                onAction = if (searchQuery.isNotBlank() || statusFilter != "all") {
                    {
                        searchQuery = ""
                        statusFilter = "all"
                    }
                } else {
                    null
                },
            )
        }

        else -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleItems.forEach { req ->
                    TuitionQueueItemCard(
                        item = req,
                        currency = currency,
                        onClick = {
                            platformActions.performHapticFeedback(HapticPattern.Tick)
                            selectedItem = req
                        },
                    )
                }

                if (isLive && pageMeta.hasMore) {
                    KoButton(
                        text = if (loadingMore) "Loading more…" else "Load more (${items.size} of ${pageMeta.total})",
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Medium,
                        loading = loadingMore,
                        onClick = { loadPage(page = pageMeta.currentPage + 1, append = true) },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    )
                }
            }
        }
    }

    // 6. Full-Screen Review & Receipt Verification Page
    selectedItem?.let { current ->
        AdminTuitionReviewFullScreenPage(
            item = current,
            currency = currency,
            serverUrl = institution.serverUrl,
            authToken = authToken,
            onDismiss = { selectedItem = null },
            onApprove = { approvedAmt, method, refNo, note ->
                portalState.updateAdminApproval(current.approvalId, AdminApprovalStatus.Approved, true, note)
                if (approvedAmt > 0.0) portalState.adminDeductedTotal += approvedAmt
                items = items.map {
                    if (it.id == current.id) it.copy(status = "resolved", resolutionNote = note) else it
                }
                summary = summary.copy(
                    open = (summary.open - if (current.isOpen) 1 else 0).coerceAtLeast(0),
                    resolved = summary.resolved + if (current.isOpen) 1 else 0,
                )
                selectedItem = null
                platformActions.performHapticFeedback(HapticPattern.Success)

                if (isLive) {
                    if (!platformActions.isNetworkAvailable()) {
                        mutationQueue?.enqueue(
                            kind = OfflineMutationKind.TuitionApprove,
                            summary = "Approve ${current.approvalId} (${current.studentName}, ${formatTuitionAmount(approvedAmt, currency)})",
                            payload = buildMap {
                                put("request_id", current.id.toString())
                                put("approved_amount", approvedAmt.toString())
                                put("payment_method", method)
                                if (!refNo.isNullOrBlank()) put("reference_number", refNo)
                                if (!note.isNullOrBlank()) put("note", note)
                            },
                            dedupeKey = "tur-approve-${current.id}",
                        )
                        feedbackBanner = "Queued approval for ${current.studentName} — will sync automatically when online."
                    } else {
                        scope.launch {
                            approveAdminTuitionUpdateRequest(
                                serverUrl = institution.serverUrl,
                                token = authToken.orEmpty(),
                                requestId = current.id,
                                approvedAmount = approvedAmt,
                                paymentMethod = method,
                                referenceNumber = refNo,
                                note = note,
                            ).onSuccess { outcome ->
                                feedbackBanner = outcome.message
                                outcome.request?.let { updated ->
                                    items = items.map { if (it.id == updated.id) updated else it }
                                }
                                silentPortalRefresh()
                                loadPage(page = 1, append = false)
                            }.onFailure { err ->
                                mutationQueue?.enqueue(
                                    kind = OfflineMutationKind.TuitionApprove,
                                    summary = "Approve ${current.approvalId} (${current.studentName})",
                                    payload = buildMap {
                                        put("request_id", current.id.toString())
                                        put("approved_amount", approvedAmt.toString())
                                        put("payment_method", method)
                                        if (!refNo.isNullOrBlank()) put("reference_number", refNo)
                                        if (!note.isNullOrBlank()) put("note", note)
                                    },
                                    dedupeKey = "tur-approve-${current.id}",
                                )
                                feedbackBanner = "Saved to offline queue (${err.message})."
                            }
                        }
                    }
                } else {
                    feedbackBanner = "Approved & deducted ${formatTuitionAmount(approvedAmt, currency)} for ${current.studentName}."
                }
            },
            onReject = { note ->
                portalState.updateAdminApproval(current.approvalId, AdminApprovalStatus.Returned, false, note)
                items = items.map {
                    if (it.id == current.id) it.copy(status = "rejected", resolutionNote = note) else it
                }
                summary = summary.copy(
                    open = (summary.open - if (current.isOpen) 1 else 0).coerceAtLeast(0),
                    rejected = summary.rejected + if (current.isOpen) 1 else 0,
                )
                selectedItem = null
                platformActions.performHapticFeedback(HapticPattern.Tick)

                if (isLive) {
                    if (!platformActions.isNetworkAvailable()) {
                        mutationQueue?.enqueue(
                            kind = OfflineMutationKind.TuitionReject,
                            summary = "Return ${current.approvalId} (${current.studentName})",
                            payload = mapOf(
                                "request_id" to current.id.toString(),
                                "note" to note,
                            ),
                            dedupeKey = "tur-reject-${current.id}",
                        )
                        feedbackBanner = "Queued return for ${current.studentName} — will sync automatically when online."
                    } else {
                        scope.launch {
                            rejectAdminTuitionUpdateRequest(
                                serverUrl = institution.serverUrl,
                                token = authToken.orEmpty(),
                                requestId = current.id,
                                note = note,
                            ).onSuccess { updated ->
                                items = items.map { if (it.id == updated.id) updated else it }
                                feedbackBanner = "Returned ${current.approvalId} to ${current.studentName}."
                                silentPortalRefresh()
                                loadPage(page = 1, append = false)
                            }.onFailure { err ->
                                mutationQueue?.enqueue(
                                    kind = OfflineMutationKind.TuitionReject,
                                    summary = "Return ${current.approvalId} (${current.studentName})",
                                    payload = mapOf(
                                        "request_id" to current.id.toString(),
                                        "note" to note,
                                    ),
                                    dedupeKey = "tur-reject-${current.id}",
                                )
                                feedbackBanner = "Saved return to offline queue (${err.message})."
                            }
                        }
                    }
                } else {
                    feedbackBanner = "Returned ${current.approvalId} to ${current.studentName}."
                }
            },
        )
    }
}

@Composable
private fun QueueKpiCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = if (highlight) colors.primary else colors.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun TuitionQueueItemCard(
    item: AdminTuitionUpdateQueueItem,
    currency: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val statusTone = when (item.status.lowercase()) {
        "pending" -> StatusTone.Warning
        "in_review" -> StatusTone.Primary
        "resolved" -> StatusTone.Success
        "rejected" -> StatusTone.Error
        else -> StatusTone.Neutral
    }
    val statusLabel = when (item.status.lowercase()) {
        "in_review" -> "In Review"
        "resolved" -> "Resolved"
        "rejected" -> "Returned"
        else -> "Pending"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = "${item.studentName}, ${item.concernLabel}, $statusLabel"
            },
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${item.approvalId} · ${item.concernLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.studentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.studentId} · ${item.schoolYear} · Sem ${item.semester}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(text = statusLabel, tone = statusTone)
                    item.amount?.let { amt ->
                        Text(
                            text = formatTuitionAmount(amt, currency),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.primary,
                        )
                    }
                }
            }

            if (item.details.isNotBlank()) {
                Text(
                    text = item.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.receipts.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryContainer.copy(alpha = 0.7f),
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "${item.receipts.size} proof${if (item.receipts.size == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    item.receiptNumber?.takeIf { it.isNotBlank() }?.let { ref ->
                        Text(
                            text = ref,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = item.submittedAt,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Full-screen Finance review page for a single [AdminTuitionUpdateQueueItem], featuring
 * tappable receipt thumbnails with full-screen zoom viewer, live deduction preview, and
 * biometric-verified Approve & Deduct or Return controls.
 */
@Composable
private fun AdminTuitionReviewFullScreenPage(
    item: AdminTuitionUpdateQueueItem,
    currency: String,
    serverUrl: String,
    authToken: String?,
    onDismiss: () -> Unit,
    onApprove: (approvedAmount: Double, paymentMethod: String, referenceNumber: String?, note: String?) -> Unit,
    onReject: (note: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()

    var amountText by remember(item.id) {
        mutableStateOf(
            item.amount?.let { amt ->
                if (amt == amt.toLong().toDouble()) amt.toLong().toString() else amt.toString()
            }.orEmpty(),
        )
    }
    var selectedMethod by remember(item.id) {
        mutableStateOf(
            when {
                item.receiptNumber?.contains("GCASH", ignoreCase = true) == true -> "GCash"
                item.receiptNumber?.contains("MAYA", ignoreCase = true) == true -> "Maya"
                item.receiptNumber?.contains("BPI", ignoreCase = true) == true ||
                    item.receiptNumber?.contains("BDO", ignoreCase = true) == true -> "Bank Transfer"
                item.receiptNumber?.contains("OR", ignoreCase = true) == true -> "Cash"
                else -> "GCash"
            },
        )
    }
    var refText by remember(item.id) { mutableStateOf(item.receiptNumber.orEmpty()) }
    var noteText by remember(item.id) { mutableStateOf(item.resolutionNote.orEmpty()) }
    var showReturnBox by remember(item.id) { mutableStateOf(false) }
    var requireBiometric by remember { mutableStateOf(true) }
    var validationError by remember(item.id) { mutableStateOf<String?>(null) }
    var viewingReceiptIndex by remember(item.id) { mutableStateOf<Int?>(null) }

    val parsedAmount = amountText.trim().toDoubleOrNull()?.takeIf { it > 0.0 }
    val overallTuition = item.overallTuition ?: 0.0
    val paidBefore = item.paidBefore ?: 0.0
    val balanceBefore = item.balanceBefore ?: (overallTuition - paidBefore).coerceAtLeast(0.0)
    val maxAllowed = if (item.isMissingPayment) balanceBefore else overallTuition
    val exceedsLimit = parsedAmount != null && maxAllowed > 0.0 && parsedAmount > maxAllowed + 0.001
    val projectedBalance = if (parsedAmount != null) (balanceBefore - parsedAmount).coerceAtLeast(0.0) else balanceBefore
    val willSettle = parsedAmount != null && !exceedsLimit && projectedBalance <= 0.005

    val previewBg by animateColorAsState(
        targetValue = when {
            exceedsLimit -> colors.errorContainer
            willSettle -> colors.tertiaryContainer
            else -> colors.primaryContainer
        },
        animationSpec = KoMotion.color,
        label = "queueDeductBg",
    )
    val previewFg by animateColorAsState(
        targetValue = when {
            exceedsLimit -> colors.onErrorContainer
            willSettle -> colors.onTertiaryContainer
            else -> colors.onPrimaryContainer
        },
        animationSpec = KoMotion.color,
        label = "queueDeductFg",
    )

    KoFullScreenPageDialog(
        title = item.studentName,
        subtitle = "${item.approvalId} · ${item.studentId} · ${item.concernLabel}",
        onDismiss = onDismiss,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Student Current Tuition Ledger
            if (item.overallTuition != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QueueLedgerMetric("Overall Fee", formatTuitionAmount(overallTuition, currency), modifier = Modifier.weight(1f))
                        VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 8.dp))
                        QueueLedgerMetric("Paid", formatTuitionAmount(paidBefore, currency), modifier = Modifier.weight(1f))
                        VerticalDivider(color = colors.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 8.dp))
                        QueueLedgerMetric("Balance", formatTuitionAmount(balanceBefore, currency), accent = true, modifier = Modifier.weight(1f))
                    }
                }
            }

            // 2. Student Statement & Proof-of-Payment Receipts (tap any to zoom full-screen)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colors.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "STUDENT STATEMENT & PROOF OF PAYMENT",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.details.ifBlank { "No additional remarks provided." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )

                    if (item.receipts.isNotEmpty()) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Text(
                            text = "Tap any receipt below to open full-screen zoom viewer",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        item.receipts.forEachIndexed { idx, receipt ->
                            val isPdf = receipt.isPdfAttachment()
                            val thumbUrl = receipt.imageUrl?.takeIf { it.isNotBlank() }
                                ?: if (serverUrl.isNotBlank() && !authToken.isNullOrBlank()) {
                                    "${serverUrl.trimEnd('/')}/api/v1/student/tuition-update-requests/receipts/${receipt.id}"
                                } else {
                                    null
                                }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { viewingReceiptIndex = idx },
                                shape = RoundedCornerShape(18.dp),
                                color = colors.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isPdf) colors.errorContainer else colors.primaryContainer,
                                        modifier = Modifier.size(56.dp),
                                    ) {
                                        if (isPdf) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Outlined.PictureAsPdf,
                                                    contentDescription = "PDF receipt",
                                                    tint = colors.onErrorContainer,
                                                    modifier = Modifier.size(26.dp),
                                                )
                                            }
                                        } else {
                                            KoRemotePhoto(
                                                url = thumbUrl,
                                                contentDescription = receipt.fileName ?: "Receipt photo",
                                                bearerToken = authToken,
                                                cacheKey = "admin-receipt-thumb-${receipt.id}",
                                                modifier = Modifier.fillMaxSize(),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.AutoMirrored.Outlined.ReceiptLong,
                                                        contentDescription = null,
                                                        tint = colors.onPrimaryContainer,
                                                        modifier = Modifier.size(24.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = receipt.receiptNumber.ifBlank { "Receipt #${receipt.id}" },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = receipt.fileName ?: if (isPdf) "PDF Document" else "Receipt Photo",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (isPdf) "Tap to open PDF" else "Tap to inspect & zoom",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        receipt.amount?.let { amt ->
                                            Text(
                                                text = formatTuitionAmount(amt, currency),
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFeatureSettings = "tnum",
                                                ),
                                                color = colors.primary,
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isPdf) Icons.Outlined.Description else Icons.Outlined.ZoomIn,
                                            contentDescription = "View receipt",
                                            tint = colors.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (item.isOpen) {
                // 3. Verified Deduction Inputs
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            label = "Verified Amount ($currency)",
                            placeholder = "6500.00",
                            singleLine = true,
                            tabularFigures = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        if (item.isMissingPayment) {
                            KoTextField(
                                value = refText,
                                onValueChange = { refText = it },
                                label = "OR / Ref #",
                                placeholder = "GCASH-88341",
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    if (item.isMissingPayment) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QueuePaymentMethods.forEach { method ->
                                KoMorphChip(
                                    label = method,
                                    selected = selectedMethod == method,
                                    onClick = { selectedMethod = method },
                                )
                            }
                        }
                    }

                    // Live Animated Deduction Calculator
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NotchShape,
                        color = previewBg,
                        contentColor = previewFg,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = when {
                                    exceedsLimit -> "AMOUNT EXCEEDS REMAINING BALANCE"
                                    willSettle -> "SETTLES FULL REMAINING BALANCE"
                                    else -> "PROJECTED BALANCE AFTER DEDUCTION"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Text(
                                    text = formatTuitionAmount(projectedBalance, currency),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                                parsedAmount?.let { amt ->
                                    Text(
                                        text = "−${formatTuitionAmount(amt, currency)}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    KoTextField(
                        value = noteText,
                        onValueChange = {
                            noteText = it
                            validationError = null
                        },
                        label = if (showReturnBox) "Return reason (required)" else "Finance note (optional)",
                        placeholder = if (showReturnBox) {
                            "Explain what receipt detail or proof is missing…"
                        } else {
                            "e.g. Verified against bank statement"
                        },
                        singleLine = false,
                        minLines = 2,
                    )

                    validationError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = colors.error)
                    }

                    // Biometric Confirmation Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Biometric sign-off on approval",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant,
                        )
                        KoMorphChip(
                            label = if (requireBiometric) "Bio ON" else "Bio OFF",
                            icon = Icons.Outlined.Fingerprint,
                            selected = requireBiometric,
                            onClick = { requireBiometric = !requireBiometric },
                        )
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KoButton(
                            text = if (showReturnBox) "Confirm Return" else "Return",
                            variant = KoButtonVariant.Danger,
                            size = KoButtonSize.Large,
                            modifier = Modifier.weight(0.9f),
                            onClick = {
                                if (!showReturnBox) {
                                    showReturnBox = true
                                } else {
                                    val cleanNote = noteText.trim()
                                    if (cleanNote.length < 3) {
                                        validationError = "Enter a brief reason (at least 3 characters) before returning."
                                    } else {
                                        onReject(cleanNote)
                                    }
                                }
                            },
                        )
                        KoButton(
                            text = "Approve & Deduct",
                            leadingIcon = if (requireBiometric) Icons.Outlined.Fingerprint else Icons.Outlined.CheckCircle,
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Large,
                            enabled = parsedAmount != null && !exceedsLimit,
                            modifier = Modifier.weight(1.3f),
                            onClick = {
                                val amt = parsedAmount
                                if (amt == null || exceedsLimit) {
                                    validationError = "Enter a valid amount within the remaining balance."
                                    return@KoButton
                                }
                                val commit = {
                                    onApprove(
                                        amt,
                                        selectedMethod,
                                        refText.trim().takeIf { it.isNotEmpty() },
                                        noteText.trim().takeIf { it.isNotEmpty() },
                                    )
                                }
                                if (requireBiometric) {
                                    platformActions.authenticateWithPasskeyOrDeviceLock(
                                        title = "Approve ${item.approvalId}",
                                        subtitle = "Deduct ${formatTuitionAmount(amt, currency)} for ${item.studentName}",
                                        onSuccess = commit,
                                        onError = { validationError = it },
                                    )
                                } else {
                                    commit()
                                }
                            },
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "RESOLUTION RECORD",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = colors.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Status: ${item.status.replace('_', ' ').replaceFirstChar { it.uppercase() }}" +
                                (item.reviewerName?.let { " · Reviewed by $it" }.orEmpty()),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        item.resolutionNote?.takeIf { it.isNotBlank() }?.let { note ->
                            Text(text = note, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    viewingReceiptIndex?.let { idx ->
        AdminReceiptZoomViewerDialog(
            receipts = item.receipts,
            initialIndex = idx,
            serverUrl = serverUrl,
            authToken = authToken,
            currency = currency,
            onDismiss = { viewingReceiptIndex = null },
        )
    }
}

@Composable
private fun QueueLedgerMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = if (accent) colors.primary else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

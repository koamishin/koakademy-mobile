package com.example.myapplication.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoErrorCategory
import com.example.myapplication.ui.KoErrorDiagnosticsStore
import com.example.myapplication.ui.rememberPlatformActions
import kotlinx.coroutines.delay

private fun iconForCategory(category: KoErrorCategory): ImageVector = when (category) {
    KoErrorCategory.NoInternet -> Icons.Outlined.WifiOff
    KoErrorCategory.DnsError -> Icons.Outlined.Dns
    KoErrorCategory.ConnectionRefused -> Icons.Outlined.CloudOff
    KoErrorCategory.Timeout -> Icons.Outlined.Schedule
    KoErrorCategory.SslError, KoErrorCategory.Unauthorized, KoErrorCategory.Forbidden -> Icons.Outlined.Lock
    KoErrorCategory.DecodeError -> Icons.Outlined.Code
    KoErrorCategory.ServerError, KoErrorCategory.BadGateway -> Icons.Outlined.BugReport
    else -> Icons.Outlined.ErrorOutline
}

private fun segmentedTileShape(index: Int, count: Int): Shape = when {
    count <= 1 -> RoundedCornerShape(22.dp)
    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    index == count - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    else -> RoundedCornerShape(6.dp)
}

/**
 * Pure Material 3 Expressive inline error banner showing the exact error status/endpoint,
 * a readable explanation, and direct **Details** (opens [KoErrorDiagnosticsSheet]),
 * **Retry**, or **Sign in** recovery controls.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KoErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    apiError: KoApiError? = null,
    subtitle: String? = null,
    onInspectDetails: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    onSignInAgain: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val icon = apiError?.let { iconForCategory(it.category) } ?: Icons.Outlined.ErrorOutline
    val displayText = apiError?.detail?.takeIf { it.isNotBlank() } ?: message
    val showDetails = apiError != null && onInspectDetails != null
    val showSignIn = apiError?.requiresReauth == true && onSignInAgain != null
    val showRetry = onRetry != null && !showSignIn

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (apiError != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.error.copy(alpha = 0.16f),
                                contentColor = colors.onErrorContainer,
                            ) {
                                Text(
                                    text = apiError.statusBadgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            apiError.endpoint?.takeIf { it.isNotBlank() }?.let { ep ->
                                Text(
                                    text = ep,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = colors.onErrorContainer.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                        }
                    }

                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onErrorContainer.copy(alpha = 0.76f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss error",
                            tint = colors.onErrorContainer,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (showDetails || showRetry || showSignIn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showDetails) {
                        FilledTonalButton(
                            onClick = onInspectDetails,
                            shapes = ButtonDefaults.shapesFor(36.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.onErrorContainer.copy(alpha = 0.12f),
                                contentColor = colors.onErrorContainer,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Why?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (showSignIn) {
                        Button(
                            onClick = onSignInAgain,
                            shapes = ButtonDefaults.shapesFor(36.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.error,
                                contentColor = colors.onError,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Login,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Sign in", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (showRetry) {
                        Button(
                            onClick = onRetry,
                            shapes = ButtonDefaults.shapesFor(36.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.error,
                                contentColor = colors.onError,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Retry", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pure Material 3 Expressive Error Diagnostics Bottom Sheet explaining exactly why an API request
 * failed (endpoint, HTTP code, server exception/validation errors, request ID, redirect info,
 * raw response preview) with one-tap **Copy report**, **Share**, and recovery actions.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun KoErrorDiagnosticsSheet(
    error: KoApiError,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
    onSignInAgain: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    var copied by remember { mutableStateOf(false) }
    var expandRaw by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2_200)
            copied = false
        }
    }

    val technicalRows = remember(error) {
        buildList<Pair<String, String>> {
            error.requestLabel?.let { add("Request" to it) }
            error.serverHost?.takeIf { it.isNotBlank() }?.let { add("Server" to it) }
            error.finalUrl?.takeIf { it.isNotBlank() }?.let { add("Redirected to" to it) }
            if (error.httpStatus != null && error.httpStatus > 0) {
                val label = buildString {
                    append("HTTP ${error.httpStatus}")
                    if (!error.httpReason.isNullOrBlank()) append(" · ${error.httpReason}")
                }
                add("HTTP status" to label)
            }
            error.contentType?.takeIf { it.isNotBlank() }?.let { add("Content-Type" to it) }
            error.requestId?.takeIf { it.isNotBlank() }?.let { add("Request / Trace ID" to it) }
            if (error.durationMs != null || error.timestamp.isNotBlank()) {
                val timing = listOfNotNull(
                    error.timestamp.takeIf { it.isNotBlank() },
                    error.durationMs?.let { "${it} ms" },
                ).joinToString(" · ")
                add("Time & latency" to timing)
            }
            error.exceptionName?.takeIf { it.isNotBlank() }?.let { add("Client exception" to it) }
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(54.dp),
                        shape = MaterialShapes.SoftBurst.toShape(),
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = iconForCategory(error.category),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.errorContainer,
                                contentColor = colors.onErrorContainer,
                            ) {
                                Text(
                                    text = error.statusBadgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                            if (error.durationMs != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.surfaceContainerHigh,
                                    contentColor = colors.onSurfaceVariant,
                                ) {
                                    Text(
                                        text = "${error.durationMs} ms",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = error.headline,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                    }
                }

                // What happened card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "WHAT HAPPENED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.error,
                        )
                        Text(
                            text = error.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                        )
                        if (!error.serverException.isNullOrBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceContainerHighest,
                            ) {
                                Text(
                                    text = error.serverException,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = colors.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                        if (error.validationErrors.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                error.validationErrors.forEach { item ->
                                    Text(
                                        text = "• $item",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.error,
                                    )
                                }
                            }
                        }
                    }
                }

                // Actionable suggestion
                if (error.suggestion.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = error.suggestion,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                // Segmented technical details
                if (technicalRows.isNotEmpty()) {
                    Text(
                        text = "TECHNICAL DETAILS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        technicalRows.forEachIndexed { idx, (label, value) ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = segmentedTileShape(idx, technicalRows.size),
                                color = colors.surfaceContainerLow,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = if (label in setOf("Request", "Redirected to", "Request / Trace ID", "Client exception")) {
                                                FontFamily.Monospace
                                            } else {
                                                FontFamily.Default
                                            },
                                        ),
                                        color = colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Collapsible raw response preview
                if (!error.rawSnippet.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandRaw = !expandRaw }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Code,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Server response preview",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = if (expandRaw) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = if (expandRaw) "Collapse" else "Expand",
                                    tint = colors.onSurfaceVariant,
                                )
                            }
                            AnimatedVisibility(
                                visible = expandRaw,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceContainerHighest,
                                ) {
                                    Text(
                                        text = error.rawSnippet,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                        color = colors.onSurface,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pinned bottom action bar
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = {
                        platformActions.copyToClipboard("KoAkademy Error Report", error.toDiagnosticReport())
                        copied = true
                    },
                    shapes = ButtonDefaults.shapesFor(44.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (copied) "Copied" else "Copy report",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        platformActions.shareText(
                            title = "KoAkademy Error Report (${error.statusBadgeLabel})",
                            body = error.toDiagnosticReport(),
                        )
                    },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share diagnostics",
                        modifier = Modifier.size(18.dp),
                    )
                }

                if (error.requiresReauth && onSignInAgain != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onSignInAgain()
                        },
                        shapes = ButtonDefaults.shapesFor(44.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Login,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Sign in", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                } else if (onRetry != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onRetry()
                        },
                        shapes = ButtonDefaults.shapesFor(44.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Retry", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * Session-wide Connection & Error Log bottom sheet opened from Profile → Settings.
 * Displays every failed API request recorded in [KoErrorDiagnosticsStore] so intermittent
 * 500s, timeouts, and background fetch errors can always be inspected and copied.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KoErrorLogSheet(
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val entries by KoErrorDiagnosticsStore.entries.collectAsState()
    var selectedError by remember { mutableStateOf<KoApiError?>(null) }
    var copiedAll by remember { mutableStateOf(false) }

    LaunchedEffect(copiedAll) {
        if (copiedAll) {
            delay(2_200)
            copiedAll = false
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                        color = if (entries.isEmpty()) colors.tertiaryContainer else colors.errorContainer,
                        contentColor = if (entries.isEmpty()) colors.onTertiaryContainer else colors.onErrorContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (entries.isEmpty()) Icons.Outlined.CheckCircle else Icons.Outlined.BugReport,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connection & error log",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (entries.isEmpty()) {
                                "No API errors recorded in this session."
                            } else {
                                "${entries.size} recent ${if (entries.size == 1) "error" else "errors"} · Tap any item to inspect why it failed."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                if (entries.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Everything looks healthy",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Whenever a request fails with HTTP 500, timeout, SSL error, or malformed response, full diagnostics (endpoint, status, trace ID, and response preview) appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        entries.forEachIndexed { idx, err ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(segmentedTileShape(idx, entries.size))
                                    .clickable { selectedError = err },
                                shape = segmentedTileShape(idx, entries.size),
                                color = colors.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = colors.errorContainer,
                                        contentColor = colors.onErrorContainer,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = iconForCategory(err.category),
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.errorContainer,
                                                contentColor = colors.onErrorContainer,
                                            ) {
                                                Text(
                                                    text = err.statusBadgeLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                )
                                            }
                                            if (err.timestamp.isNotBlank()) {
                                                Text(
                                                    text = err.timestamp,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        err.requestLabel?.let { req ->
                                            Text(
                                                text = req,
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = err.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = "Inspect error",
                                        tint = colors.outline,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (entries.isNotEmpty()) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = { KoErrorDiagnosticsStore.clear() },
                        shapes = ButtonDefaults.shapesFor(44.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Clear log", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            platformActions.copyToClipboard(
                                "KoAkademy Error Log",
                                KoErrorDiagnosticsStore.exportAllReports(),
                            )
                            copiedAll = true
                        },
                        shapes = ButtonDefaults.shapesFor(44.dp),
                        modifier = Modifier.weight(1.25f),
                    ) {
                        Icon(
                            imageVector = if (copiedAll) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (copiedAll) "Copied all" else "Copy all", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    selectedError?.let { chosen ->
        KoErrorDiagnosticsSheet(
            error = chosen,
            onDismiss = { selectedError = null },
        )
    }
}

package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SystemUpdate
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
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.update.ReleaseChangelogInfo
import com.example.myapplication.ui.update.fetchCurrentReleaseChangelog
import com.example.myapplication.ui.update.normalizeUpdateRepo
import com.example.myapplication.ui.update.parseReleaseNotesMarkdown
import kotlinx.coroutines.delay

/**
 * Pure Material 3 Expressive About sheet for KoAkademy Mobile:
 * - Editorial brand hero with institution logo, connection mode badge, and 1-tap diagnostics copy
 * - Side-by-side Bento telemetry cards for Installed App Version and live-verified Server Version
 * - Live GitHub Release Changelog section for the current release (with offline built-in fallback)
 * - Direct shortcuts to GitHub Release notes, Commit Diff, and in-app Update Checker
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
internal fun AboutAppSheet(
    institution: InstitutionBrandConfig,
    preferences: AppPreferences,
    platformActions: PlatformActions,
    appVersionName: String,
    updateRepo: String,
    onCheckForUpdates: (() -> Unit)? = null,
    onServerVersionResolved: (serverVersion: String, apiVersion: Int) -> Unit = { _, _ -> },
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val cleanAppVersion = appVersionName.trim().trimStart('v', 'V').ifBlank { "1.0" }
    val isLiveServer = !institution.isDemo && institution.serverUrl.isNotBlank()
    val hostLabel = remember(institution.serverUrl) {
        institution.serverUrl
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')
            .ifBlank { "Preview campus" }
    }

    var refreshNonce by remember { mutableIntStateOf(0) }
    var serverVersion by remember(institution.serverUrl, institution.serverVersion) {
        mutableStateOf(
            when {
                !isLiveServer -> "Preview"
                institution.serverVersion.isNotBlank() &&
                    !institution.serverVersion.equals("1.0.0-preview", ignoreCase = true) -> institution.serverVersion

                else -> preferences.institutionServerVersion?.takeIf { it.isNotBlank() } ?: "Unknown"
            },
        )
    }
    var serverApiVersion by remember(institution.serverUrl, institution.apiVersion) {
        mutableIntStateOf(institution.apiVersion.coerceAtLeast(1))
    }
    var probingServer by remember(isLiveServer) { mutableStateOf(isLiveServer) }

    var changelog by remember { mutableStateOf<ReleaseChangelogInfo?>(null) }
    var loadingChangelog by remember { mutableStateOf(true) }
    var copiedFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback != null) {
            delay(2200)
            copiedFeedback = null
        }
    }

    // Live-probe connected campus server for its latest version & API version
    LaunchedEffect(institution.serverUrl, isLiveServer, refreshNonce) {
        if (!isLiveServer) {
            probingServer = false
            return@LaunchedEffect
        }
        probingServer = true
        when (val probe = probeKoAkademyServer(institution.serverUrl)) {
            is ServerProbeResult.Success -> {
                val resolvedVersion = probe.config.serverVersion.trim().ifBlank { serverVersion }
                val resolvedApi = probe.config.apiVersion.coerceAtLeast(1)
                serverVersion = resolvedVersion
                serverApiVersion = resolvedApi
                preferences.institutionServerVersion = resolvedVersion.takeIf { it != "Unknown" }
                preferences.institutionApiVersion = resolvedApi
                onServerVersionResolved(resolvedVersion, resolvedApi)
            }

            is ServerProbeResult.Failure -> Unit
        }
        probingServer = false
    }

    // Load current release changelog from GitHub Releases (with graceful offline fallback)
    LaunchedEffect(updateRepo, cleanAppVersion, refreshNonce) {
        loadingChangelog = true
        changelog = fetchCurrentReleaseChangelog(
            platformActions = platformActions,
            updateRepo = updateRepo,
            installedVersion = cleanAppVersion,
        )
        loadingChangelog = false
    }

    fun formatServerVersionBadge(raw: String): String {
        val clean = raw.trim()
        return when {
            !isLiveServer -> "Preview"
            clean.isEmpty() || clean.equals("Unknown", ignoreCase = true) -> if (probingServer) "Checking…" else "Unavailable"
            clean.startsWith("v", ignoreCase = true) -> clean
            else -> "v$clean"
        }
    }

    val appPackage = remember(platformActions) { platformActions.currentAppPackageName() }
    val appSigningSha256 = remember(platformActions) { platformActions.currentAppSigningSha256() }
    val serverVersionDisplay = formatServerVersionBadge(serverVersion)
    val copyAllSummary = {
        val report = buildString {
            appendLine("${institution.name} · KoAkademy Mobile")
            appendLine("App version: v$cleanAppVersion")
            if (appPackage.isNotBlank()) appendLine("Package ID: $appPackage")
            if (appSigningSha256.isNotBlank()) appendLine("Signing SHA-256: $appSigningSha256")
            appendLine(
                if (isLiveServer) {
                    "Server version: $serverVersionDisplay (API v$serverApiVersion)"
                } else {
                    "Server mode: Built-in preview campus"
                },
            )
            if (isLiveServer) appendLine("Server host: ${institution.serverUrl}")
            normalizeUpdateRepo(updateRepo)?.let { append("Repository: github.com/$it") }
        }.trim()
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        platformActions.copyToClipboard("KoAkademy About Info", report)
        copiedFeedback = "Version & signing info copied to clipboard"
    }

    KoBottomSheet(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sheet Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "About",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Versions, server status & current release notes",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                FilledTonalIconButton(
                    onClick = { refreshNonce++ },
                    enabled = !probingServer && !loadingChangelog,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
                    ),
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh version & changelog",
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Editorial Brand Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = colors.surfaceContainerLow,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HeroOrbits(
                        modifier = Modifier.matchParentSize(),
                        color = colors.primary,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        InstitutionLogoBadge(
                            institution = institution,
                            size = 54.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = institution.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "KoAkademy Mobile · Material 3 Expressive",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    text = if (isLiveServer) "Live campus" else "Preview mode",
                                    tone = if (isLiveServer) StatusTone.Success else StatusTone.Neutral,
                                )
                            }
                        }
                        FilledTonalIconButton(
                            onClick = copyAllSummary,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = colors.surfaceContainerHigh,
                                contentColor = colors.onSurface,
                            ),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = if (copiedFeedback != null) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                contentDescription = "Copy version details",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = copiedFeedback != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                copiedFeedback?.let { feedback ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = feedback,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Dual Version Telemetry Bento Cards: App Version & Server Version
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KoBentoTile(
                    tone = BentoTone.Cobalt,
                    shape = RoundedCornerShape(24.dp),
                    onClick = {
                        platformActions.copyToClipboard("App version", "v$cleanAppVersion")
                        copiedFeedback = "Copied app version v$cleanAppVersion"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconBadge(
                            icon = Icons.Outlined.PhoneAndroid,
                            size = 38.dp,
                            containerColor = colors.primary.copy(alpha = 0.14f),
                            contentColor = colors.primary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "APP VERSION",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                            Text(
                                text = "v$cleanAppVersion",
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Installed build",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.74f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                KoBentoTile(
                    tone = BentoTone.Mint,
                    shape = RoundedCornerShape(24.dp),
                    onClick = {
                        val copyText = if (isLiveServer) "$serverVersionDisplay (API v$serverApiVersion)" else "Preview mode"
                        platformActions.copyToClipboard("Server version", copyText)
                        copiedFeedback = "Copied server version $copyText"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconBadge(
                            icon = Icons.Outlined.Dns,
                            size = 38.dp,
                            containerColor = colors.tertiary.copy(alpha = 0.14f),
                            contentColor = colors.tertiary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "SERVER VERSION",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                color = colors.onTertiaryContainer.copy(alpha = 0.78f),
                            )
                            Text(
                                text = serverVersionDisplay,
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = colors.onTertiaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isLiveServer) "API v$serverApiVersion · $hostLabel" else "Demo campus",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.74f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (probingServer) {
                            LinearWavyProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.tertiary,
                                trackColor = colors.onTertiaryContainer.copy(alpha = 0.14f),
                            )
                        }
                    }
                }
            }

            if (appPackage.isNotBlank() || appSigningSha256.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "PASSKEY & APP LINK IDENTITY",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = colors.onSurfaceVariant,
                            )
                            if (appPackage.isNotBlank()) {
                                Text(
                                    text = appPackage,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (appSigningSha256.isNotBlank()) {
                                Text(
                                    text = "SHA-256: $appSigningSha256",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (appSigningSha256.isNotBlank()) {
                            FilledTonalIconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    platformActions.copyToClipboard("Signing SHA-256", appSigningSha256)
                                    copiedFeedback = "Copied signing SHA-256 to clipboard"
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = colors.surfaceContainerHigh,
                                    contentColor = colors.onSurface,
                                ),
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy signing SHA-256",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Release Changelog Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val activeChangelog = changelog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = SoftStarburstShape(lobes = 8, depthFraction = 0.1f),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeChangelog != null && !activeChangelog.matchesInstalledVersion) {
                                "Latest release changelog"
                            } else {
                                "What's new in v$cleanAppVersion"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                        )
                        val metaLine = buildList {
                            activeChangelog?.tag?.let { add(it) }
                            activeChangelog?.publishedAt?.let { add(it) }
                            if (activeChangelog?.fromFallback == true) add("Built-in summary")
                        }.joinToString(" · ")
                        if (metaLine.isNotBlank()) {
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = loadingChangelog to activeChangelog,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "aboutChangelogContent",
                ) { (loading, info) ->
                    if (loading && info == null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Fetching release notes…",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                )
                                LinearWavyProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = colors.primary,
                                    trackColor = colors.surfaceContainerHighest,
                                )
                            }
                        }
                    } else if (info != null) {
                        val parsed = remember(info.notes) { parseReleaseNotesMarkdown(info.notes) }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                if (loading) {
                                    LinearWavyProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = colors.primary,
                                        trackColor = colors.surfaceContainerHighest,
                                    )
                                }

                                if (parsed.sections.isEmpty()) {
                                    Text(
                                        text = "No detailed release notes were published for ${info.tag}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                } else {
                                    parsed.sections.forEachIndexed { sectionIndex, section ->
                                        if (sectionIndex > 0) {
                                            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (!section.heading.isNullOrBlank()) {
                                                Text(
                                                    text = section.heading.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.primary,
                                                )
                                            }
                                            section.items.forEach { item ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.Top,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 7.dp)
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (item.badge == "Fix") colors.tertiary else colors.primary,
                                                            ),
                                                    )
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Text(
                                                            text = item.text,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = colors.onSurface,
                                                        )
                                                        if (!item.badge.isNullOrBlank()) {
                                                            Surface(
                                                                shape = CircleShape,
                                                                color = when (item.badge) {
                                                                    "New" -> colors.primaryContainer
                                                                    "Fix" -> colors.tertiaryContainer
                                                                    else -> colors.surfaceContainerHigh
                                                                },
                                                                contentColor = when (item.badge) {
                                                                    "New" -> colors.onPrimaryContainer
                                                                    "Fix" -> colors.onTertiaryContainer
                                                                    else -> colors.onSurfaceVariant
                                                                },
                                                            ) {
                                                                Text(
                                                                    text = item.badge,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                val hasExternalLinks = info.pageUrl.isNotBlank() || !parsed.fullChangelogUrl.isNullOrBlank()
                                if (hasExternalLinks || info.repoSlug.isNotBlank()) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (info.pageUrl.isNotBlank()) {
                                            Surface(
                                                onClick = { platformActions.openExternalAuthUrl(info.pageUrl) },
                                                shape = CircleShape,
                                                color = colors.secondaryContainer,
                                                contentColor = colors.onSecondaryContainer,
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                    Text(
                                                        text = "View release",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                            }
                                        }
                                        parsed.fullChangelogUrl?.let { compareUrl ->
                                            Surface(
                                                onClick = { platformActions.openExternalAuthUrl(compareUrl) },
                                                shape = CircleShape,
                                                color = colors.surfaceContainerHigh,
                                                contentColor = colors.onSurfaceVariant,
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.History,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                    Text(
                                                        text = "Full changelog",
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
                }
            }

            // Bottom Morphing Action Row
            val showUpdateAction = onCheckForUpdates != null && updateRepo.isNotBlank()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (showUpdateAction) {
                    FilledTonalButton(
                        onClick = {
                            onClose()
                            onCheckForUpdates()
                        },
                        shapes = ButtonDefaults.shapesFor(48.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                        modifier = Modifier.weight(1.1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Check updates", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Button(
                    onClick = onClose,
                    shapes = ButtonDefaults.shapesFor(48.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Done", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

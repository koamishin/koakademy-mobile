package com.example.myapplication.ui.update

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val SIGNING_MISMATCH_PREFIX = "SIGNING_MISMATCH:"

private sealed interface UpdateState {
    data object Idle : UpdateState
    data class Checking(val repoSlug: String) : UpdateState
    data class Available(val info: AppUpdateInfo) : UpdateState
    data class Downloading(val info: AppUpdateInfo, val done: Long, val total: Long) : UpdateState
    data class Ready(val info: AppUpdateInfo, val path: String, val message: String?) : UpdateState
    data class UpToDate(val latestVersion: String, val repoSlug: String) : UpdateState
    data class Failed(val info: AppUpdateInfo?, val message: String, val repoSlug: String) : UpdateState
}

private fun formatMegabytes(bytes: Long): String {
    val tenths = ((bytes * 10L) / (1024L * 1024L)).toInt().coerceAtLeast(1)
    return "${tenths / 10}.${tenths % 10} MB"
}

/**
 * Pure Material 3 Expressive in-app updater host using official M3 Expressive
 * [ContainedLoadingIndicator], [LinearWavyProgressIndicator], [NotchShape] hero banner,
 * [SoftStarburstShape] completion seal, and [KoMotion] springs.
 *
 * Must be composed INSIDE `AppTheme` so it inherits the institution's dynamic M3 Expressive tokens.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppUpdateHost(
    platformActions: PlatformActions,
    preferences: AppPreferences,
    updateRepo: String,
    currentVersion: String,
    manualCheckNonce: Int = 0,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val resolvedSlug = remember(updateRepo) { normalizeUpdateRepo(updateRepo) ?: updateRepo.trim() }

    suspend fun runCheck(interactive: Boolean) {
        if (!isValidUpdateRepo(updateRepo) || currentVersion.isBlank()) {
            if (interactive) {
                state = UpdateState.Failed(
                    info = null,
                    message = "No GitHub update repository is configured for this build.",
                    repoSlug = resolvedSlug,
                )
            }
            return
        }
        if (interactive) {
            state = UpdateState.Checking(resolvedSlug)
        }
        when (val result = checkForAppUpdate(platformActions, updateRepo, currentVersion)) {
            is AppUpdateCheckResult.UpdateAvailable -> {
                if (interactive || result.info.versionName != preferences.skippedUpdateVersion) {
                    state = UpdateState.Available(result.info)
                }
            }

            is AppUpdateCheckResult.UpToDate -> {
                if (interactive) {
                    state = UpdateState.UpToDate(result.latestVersion, result.repoSlug)
                }
            }

            is AppUpdateCheckResult.Error -> {
                if (interactive) {
                    state = UpdateState.Failed(null, result.message, result.repoSlug)
                }
            }
        }
    }

    LaunchedEffect(updateRepo, currentVersion) {
        runCheck(interactive = false)
    }

    LaunchedEffect(manualCheckNonce) {
        if (manualCheckNonce > 0) {
            runCheck(interactive = true)
        }
    }

    fun startDownload(info: AppUpdateInfo) {
        state = UpdateState.Downloading(info, 0L, info.sizeBytes)
        job = scope.launch {
            try {
                val path = platformActions.downloadUpdateApk(info.apkUrl) { done, total ->
                    state = UpdateState.Downloading(info, done, if (total > 0) total else info.sizeBytes)
                }
                if (path == null) {
                    state = UpdateState.Failed(
                        info = info,
                        message = "The download failed or the APK package ID didn't match this app.",
                        repoSlug = info.repoSlug.ifBlank { resolvedSlug },
                    )
                } else {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    var message: String? = null
                    platformActions.installUpdateApk(path) { message = it }
                    state = UpdateState.Ready(info, path, message)
                }
            } catch (cancel: CancellationException) {
                state = UpdateState.Idle
                throw cancel
            }
        }
    }

    val activeState = state
    if (activeState == UpdateState.Idle) return

    val canDismiss = activeState !is UpdateState.Downloading
    ModalBottomSheet(
        onDismissRequest = { if (canDismiss) state = UpdateState.Idle },
        containerColor = colors.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        AnimatedContent(
            targetState = activeState,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 12 }) togetherWith fadeOut(tween(150))
            },
            contentKey = { it::class },
            label = "appUpdateSheet",
        ) { current ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (current) {
                    UpdateState.Idle -> Unit

                    is UpdateState.Checking -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ContainedLoadingIndicator(
                                modifier = Modifier.size(72.dp),
                                containerColor = colors.primaryContainer,
                                indicatorColor = colors.onPrimaryContainer,
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "CHECKING RELEASES",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                    color = colors.primary,
                                )
                                Text(
                                    text = "Looking for updates",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.onSurface,
                                )
                                Text(
                                    text = "github.com/${current.repoSlug}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            LinearWavyProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.primary,
                                trackColor = colors.surfaceContainerHighest,
                            )
                        }
                    }

                    is UpdateState.Available -> {
                        ExpressiveUpdateHero(
                            currentVersion = currentVersion,
                            nextVersion = current.info.versionName,
                            sizeLabel = current.info.sizeBytes.takeIf { it > 0 }?.let(::formatMegabytes),
                            repoSlug = current.info.repoSlug.ifBlank { resolvedSlug },
                        )

                        if (current.info.notes.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "WHAT'S NEW",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                        color = colors.primary,
                                    )
                                    Text(
                                        text = current.info.notes.take(450),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { state = UpdateState.Idle },
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = CircleShape,
                            ) {
                                Text("Later", style = MaterialTheme.typography.titleSmall)
                            }
                            Button(
                                onClick = { startDownload(current.info) },
                                modifier = Modifier.weight(1.45f).height(54.dp),
                                shape = CircleShape,
                            ) {
                                Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Download", style = MaterialTheme.typography.titleSmall)
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(
                                onClick = {
                                    preferences.skippedUpdateVersion = current.info.versionName
                                    state = UpdateState.Idle
                                },
                            ) {
                                Text("Skip v${current.info.versionName}")
                            }
                        }
                    }

                    is UpdateState.Downloading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ContainedLoadingIndicator(
                                modifier = Modifier.size(56.dp),
                                containerColor = colors.primaryContainer,
                                indicatorColor = colors.onPrimaryContainer,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DOWNLOADING UPDATE",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                    color = colors.primary,
                                )
                                Text(
                                    text = "Version ${current.info.versionName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.onSurface,
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainerHigh,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                val rawFraction = if (current.total > 0) {
                                    (current.done.toFloat() / current.total.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    null
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Text(
                                        text = if (rawFraction != null) "${(rawFraction * 100).toInt()}%" else "Downloading…",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = colors.primary,
                                    )
                                    Text(
                                        text = if (current.total > 0) {
                                            "${formatMegabytes(current.done)} / ${formatMegabytes(current.total)}"
                                        } else if (current.done > 0) {
                                            formatMegabytes(current.done)
                                        } else {
                                            "Connecting…"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                if (rawFraction != null) {
                                    val animated by animateFloatAsState(
                                        targetValue = rawFraction,
                                        animationSpec = KoMotion.gentle,
                                        label = "updateDownloadWave",
                                    )
                                    LinearWavyProgressIndicator(
                                        progress = { animated },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = colors.primary,
                                        trackColor = colors.surfaceContainerHighest,
                                    )
                                } else {
                                    LinearWavyProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = colors.primary,
                                        trackColor = colors.surfaceContainerHighest,
                                    )
                                }
                                Text(
                                    text = "Fetching signed APK from github.com/${current.info.repoSlug.ifBlank { resolvedSlug }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                job?.cancel()
                                state = UpdateState.Idle
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = CircleShape,
                        ) {
                            Text("Cancel download", style = MaterialTheme.typography.titleSmall)
                        }
                    }

                    is UpdateState.Ready -> {
                        val isSigningMismatch = current.message?.startsWith(SIGNING_MISMATCH_PREFIX) == true
                        val cleanMessage = current.message?.removePrefix(SIGNING_MISMATCH_PREFIX)?.trim()

                        if (isSigningMismatch) {
                            UpdateSheetHeader(
                                eyebrow = "Different signing key",
                                title = "Reinstall required once",
                                subtitle = cleanMessage.orEmpty(),
                                icon = Icons.Outlined.WarningAmber,
                                badgeShape = SquircleShape,
                                badgeContainerColor = colors.tertiaryContainer,
                                badgeContentColor = colors.onTertiaryContainer,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { state = UpdateState.Idle },
                                    modifier = Modifier.weight(1f).height(54.dp),
                                    shape = CircleShape,
                                ) { Text("Close", style = MaterialTheme.typography.titleSmall) }
                                if (current.info.pageUrl.isNotBlank()) {
                                    Button(
                                        onClick = { platformActions.openExternalAuthUrl(current.info.pageUrl) },
                                        modifier = Modifier.weight(1.45f).height(54.dp),
                                        shape = CircleShape,
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Open release", style = MaterialTheme.typography.titleSmall)
                                    }
                                }
                            }
                        } else {
                            UpdateSheetHeader(
                                eyebrow = "Download complete",
                                title = "Ready to install",
                                subtitle = cleanMessage
                                    ?: "Version ${current.info.versionName} is verified and ready. Confirm Android's install prompt to finish.",
                                icon = Icons.Outlined.Verified,
                                badgeShape = SoftStarburstShape(),
                                badgeContainerColor = colors.tertiaryContainer,
                                badgeContentColor = colors.onTertiaryContainer,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { state = UpdateState.Idle },
                                    modifier = Modifier.weight(1f).height(54.dp),
                                    shape = CircleShape,
                                ) { Text("Close", style = MaterialTheme.typography.titleSmall) }
                                Button(
                                    onClick = {
                                        var message: String? = null
                                        platformActions.installUpdateApk(current.path) { message = it }
                                        state = UpdateState.Ready(current.info, current.path, message)
                                    },
                                    modifier = Modifier.weight(1.45f).height(54.dp),
                                    shape = CircleShape,
                                ) {
                                    Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Install now", style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }

                    is UpdateState.UpToDate -> {
                        UpdateSheetHeader(
                            eyebrow = "Up to date",
                            title = "You're on v$currentVersion",
                            subtitle = "Latest published release on github.com/${current.repoSlug} is v${current.latestVersion}.",
                            icon = Icons.Outlined.CheckCircle,
                            badgeShape = SoftStarburstShape(),
                            badgeContainerColor = colors.tertiaryContainer,
                            badgeContentColor = colors.onTertiaryContainer,
                        )
                        Button(
                            onClick = { state = UpdateState.Idle },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = CircleShape,
                        ) { Text("Done", style = MaterialTheme.typography.titleSmall) }
                    }

                    is UpdateState.Failed -> {
                        UpdateSheetHeader(
                            eyebrow = "Update check",
                            title = "Couldn't update",
                            subtitle = current.message,
                            icon = Icons.Outlined.ErrorOutline,
                            badgeContainerColor = colors.errorContainer,
                            badgeContentColor = colors.onErrorContainer,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { state = UpdateState.Idle },
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = CircleShape,
                            ) { Text("Close", style = MaterialTheme.typography.titleSmall) }
                            Button(
                                onClick = {
                                    val info = current.info
                                    if (info != null) {
                                        startDownload(info)
                                    } else {
                                        scope.launch { runCheck(interactive = true) }
                                    }
                                },
                                modifier = Modifier.weight(1.4f).height(52.dp),
                                shape = CircleShape,
                            ) {
                                Text("Try again", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveUpdateHero(
    currentVersion: String,
    nextVersion: String,
    sizeLabel: String?,
    repoSlug: String,
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = Color.Transparent,
        contentColor = onHero,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(NotchShape)
                .background(colors.heroGradient()),
        ) {
            HeroOrbits(modifier = Modifier.matchParentSize(), color = onHero)
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = SoftStarburstShape(),
                        color = onHero.copy(alpha = 0.20f),
                        contentColor = onHero,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.NewReleases, contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NEW RELEASE READY",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                            color = onHero.copy(alpha = 0.82f),
                        )
                        Text(
                            text = "Version $nextVersion",
                            style = MaterialTheme.typography.headlineSmall,
                            color = onHero,
                        )
                    }
                    if (sizeLabel != null) {
                        Surface(
                            shape = CircleShape,
                            color = onHero.copy(alpha = 0.18f),
                            contentColor = onHero,
                        ) {
                            Text(
                                text = sizeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = onHero.copy(alpha = 0.16f),
                        contentColor = onHero,
                    ) {
                        Text(
                            text = "v$currentVersion",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = onHero,
                    )
                    Surface(
                        shape = CircleShape,
                        color = onHero,
                        contentColor = colors.primary,
                    ) {
                        Text(
                            text = "v$nextVersion",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                if (repoSlug.isNotBlank()) {
                    Text(
                        text = "github.com/$repoSlug",
                        style = MaterialTheme.typography.labelSmall,
                        color = onHero.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateSheetHeader(
    eyebrow: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeShape: Shape = SquircleShape,
    badgeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    badgeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(54.dp),
            shape = badgeShape,
            color = badgeContainerColor,
            contentColor = badgeContentColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(25.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = colors.primary,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
            )
        }
    }
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
    )
}

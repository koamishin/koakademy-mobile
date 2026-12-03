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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.UpdateApkInspection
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

private sealed interface UpdateState {
    data object Idle : UpdateState
    data class Checking(val repoSlug: String) : UpdateState
    data class Available(val info: AppUpdateInfo) : UpdateState
    data class Downloading(val info: AppUpdateInfo, val done: Long, val total: Long) : UpdateState
    data class Ready(val info: AppUpdateInfo, val path: String, val message: String?) : UpdateState
    data class MigrationRequired(
        val info: AppUpdateInfo,
        val inspection: UpdateApkInspection,
        val savedDownloadsLocation: String? = null,
        val savingToDownloads: Boolean = false,
        val browserDownloadTriggered: Boolean = false,
        val newPackageInstalled: Boolean = false,
        val statusMessage: String? = null,
    ) : UpdateState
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
 * Handles both standard in-place updates and incompatible credential migrations
 * (changed Android `applicationId`, rotated/different signing key, or versionCode downgrade)
 * by preserving the APK safely in public Downloads and walking the user through every step.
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
    val lifecycleOwner = LocalLifecycleOwner.current
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val resolvedSlug = remember(updateRepo) { normalizeUpdateRepo(updateRepo) ?: updateRepo.trim() }
    val currentPackageId = remember(platformActions) { platformActions.currentAppPackageName() }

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

    val activePackageMigrationTarget = (state as? UpdateState.MigrationRequired)
        ?.inspection
        ?.let { it as? UpdateApkInspection.PackageIdChanged }
        ?.newPackageName

    DisposableEffect(lifecycleOwner, activePackageMigrationTarget) {
        if (activePackageMigrationTarget.isNullOrBlank()) {
            return@DisposableEffect onDispose {}
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val current = state as? UpdateState.MigrationRequired ?: return@LifecycleEventObserver
                val installedNow = platformActions.isPackageInstalled(activePackageMigrationTarget)
                if (installedNow != current.newPackageInstalled) {
                    state = current.copy(
                        newPackageInstalled = installedNow,
                        statusMessage = if (installedNow) {
                            "New app detected! Open it to sign in, then remove this older app."
                        } else {
                            current.statusMessage
                        },
                    )
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun exportMigrationApkToDownloads(path: String, info: AppUpdateInfo) {
        val snapshot = state as? UpdateState.MigrationRequired ?: return
        if (snapshot.savingToDownloads) return
        state = snapshot.copy(savingToDownloads = true, statusMessage = null)
        scope.launch {
            val savedLocation = platformActions.saveUpdateApkToDownloads(
                path = path,
                suggestedFileName = suggestedDownloadFileName(info),
            )
            val latest = state as? UpdateState.MigrationRequired ?: return@launch
            state = latest.copy(
                savedDownloadsLocation = savedLocation ?: latest.savedDownloadsLocation,
                savingToDownloads = false,
                statusMessage = if (savedLocation != null) {
                    "Saved installer to $savedLocation so it stays available after uninstalling."
                } else {
                    "Couldn't save automatically to Downloads. Tap Download in Browser before uninstalling so you keep the APK."
                },
            )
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
                        message = "Couldn't download a valid update APK. Check your connection or grab it directly from GitHub Releases.",
                        repoSlug = info.repoSlug.ifBlank { resolvedSlug },
                    )
                    return@launch
                }

                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                when (val inspection = platformActions.inspectDownloadedUpdateApk(path)) {
                    is UpdateApkInspection.Compatible -> {
                        var message: String? = null
                        platformActions.installUpdateApk(path, allowDifferentPackage = false) { message = it }
                        state = UpdateState.Ready(info, path, message)
                    }

                    is UpdateApkInspection.PackageIdChanged -> {
                        val alreadyInstalled = platformActions.isPackageInstalled(inspection.newPackageName)
                        state = UpdateState.MigrationRequired(
                            info = info,
                            inspection = inspection,
                            newPackageInstalled = alreadyInstalled,
                        )
                    }

                    is UpdateApkInspection.SigningKeyMismatch,
                    is UpdateApkInspection.VersionDowngrade,
                    -> {
                        state = UpdateState.MigrationRequired(
                            info = info,
                            inspection = inspection,
                            savingToDownloads = true,
                        )
                        val savedLocation = platformActions.saveUpdateApkToDownloads(
                            path = path,
                            suggestedFileName = suggestedDownloadFileName(info),
                        )
                        val latest = state as? UpdateState.MigrationRequired
                        if (latest != null) {
                            state = latest.copy(
                                savedDownloadsLocation = savedLocation,
                                savingToDownloads = false,
                                statusMessage = if (savedLocation == null) {
                                    "Couldn't save automatically to Downloads. Tap Download in Browser first so you don't lose the installer."
                                } else {
                                    null
                                },
                            )
                        }
                    }

                    is UpdateApkInspection.Invalid -> {
                        state = UpdateState.Failed(
                            info = info,
                            message = inspection.reason,
                            repoSlug = info.repoSlug.ifBlank { resolvedSlug },
                        )
                    }
                }
            } catch (cancel: CancellationException) {
                state = UpdateState.Idle
                throw cancel
            }
        }
    }

    val activeState = state
    if (activeState == UpdateState.Idle) return

    val canDismiss = activeState !is UpdateState.Downloading &&
        !(activeState is UpdateState.MigrationRequired && activeState.savingToDownloads)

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
                        val migrationHint = remember(current.info.notes, currentPackageId) {
                            detectReleaseMigrationHint(current.info.notes, currentPackageId)
                        }
                        val parsedNotes = remember(current.info.notes) {
                            parseReleaseNotesMarkdown(current.info.notes)
                        }

                        ExpressiveUpdateHero(
                            currentVersion = currentVersion,
                            nextVersion = current.info.versionName,
                            sizeLabel = current.info.sizeBytes.takeIf { it > 0 }?.let(::formatMegabytes),
                            repoSlug = current.info.repoSlug.ifBlank { resolvedSlug },
                        )

                        if (migrationHint != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = colors.tertiaryContainer,
                                contentColor = colors.onTertiaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = if (migrationHint.kind == UpdateMigrationKind.PackageIdChange) {
                                            Icons.Outlined.SwapHoriz
                                        } else {
                                            Icons.Outlined.WarningAmber
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.padding(top = 2.dp).size(20.dp),
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "MIGRATION NOTICE",
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                            color = colors.onTertiaryContainer.copy(alpha = 0.85f),
                                        )
                                        Text(
                                            text = migrationHint.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                        Text(
                                            text = migrationHint.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onTertiaryContainer.copy(alpha = 0.92f),
                                        )
                                    }
                                }
                            }
                        }

                        if (parsedNotes.sections.isNotEmpty() || current.info.notes.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "WHAT'S NEW",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                        color = colors.primary,
                                    )
                                    if (parsedNotes.sections.isNotEmpty()) {
                                        val flatBullets = parsedNotes.sections.flatMap { it.items }
                                        flatBullets.take(6).forEach { bullet ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top,
                                            ) {
                                                Text(
                                                    text = "•",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.primary,
                                                )
                                                Text(
                                                    text = bullet.text,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.onSurfaceVariant,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        if (flatBullets.size > 6 && current.info.pageUrl.isNotBlank()) {
                                            TextButton(
                                                onClick = { platformActions.openExternalAuthUrl(current.info.pageUrl) },
                                                modifier = Modifier.align(Alignment.End),
                                            ) {
                                                Text("View full notes (${flatBullets.size - 6} more)")
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = current.info.notes.take(450),
                                            style = MaterialTheme.typography.bodySmall,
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
                                Text(
                                    text = if (migrationHint != null) "Download & Guide" else "Download",
                                    style = MaterialTheme.typography.titleSmall,
                                )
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
                        UpdateSheetHeader(
                            eyebrow = "Download complete",
                            title = "Ready to install",
                            subtitle = current.message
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
                                    platformActions.installUpdateApk(current.path, allowDifferentPackage = false) {
                                        message = it
                                    }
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

                    is UpdateState.MigrationRequired -> {
                        when (val inspection = current.inspection) {
                            is UpdateApkInspection.PackageIdChanged -> {
                                PackageIdMigrationSheetContent(
                                    state = current,
                                    inspection = inspection,
                                    onInstallNewApp = {
                                        var msg: String? = null
                                        platformActions.installUpdateApk(
                                            path = inspection.path,
                                            allowDifferentPackage = true,
                                        ) { msg = it }
                                        val latest = state as? UpdateState.MigrationRequired ?: return@PackageIdMigrationSheetContent
                                        state = latest.copy(
                                            statusMessage = msg ?: "Confirm Android's installer prompt. Return here once finished to remove this old app.",
                                        )
                                    },
                                    onSaveBackupToDownloads = {
                                        exportMigrationApkToDownloads(inspection.path, current.info)
                                    },
                                    onOpenDownloads = {
                                        val opened = platformActions.openDownloadsFolder()
                                        if (!opened) {
                                            val latest = state as? UpdateState.MigrationRequired ?: return@PackageIdMigrationSheetContent
                                            state = latest.copy(
                                                statusMessage = "Open your phone's Files or Downloads app to find ${latest.savedDownloadsLocation ?: suggestedDownloadFileName(current.info)}.",
                                            )
                                        }
                                    },
                                    onRefreshInstalled = {
                                        val installedNow = platformActions.isPackageInstalled(inspection.newPackageName)
                                        val latest = state as? UpdateState.MigrationRequired ?: return@PackageIdMigrationSheetContent
                                        state = latest.copy(
                                            newPackageInstalled = installedNow,
                                            statusMessage = if (installedNow) {
                                                "Verified! ${inspection.newAppLabel} is installed on this device."
                                            } else {
                                                "Haven't detected ${inspection.newPackageName} yet. Tap Install New App above first."
                                            },
                                        )
                                    },
                                    onOpenNewApp = {
                                        val launched = platformActions.launchInstalledPackage(inspection.newPackageName)
                                        if (!launched) {
                                            val latest = state as? UpdateState.MigrationRequired ?: return@PackageIdMigrationSheetContent
                                            state = latest.copy(
                                                statusMessage = "Couldn't launch ${inspection.newAppLabel} directly. Open it from your app drawer.",
                                            )
                                        }
                                    },
                                    onUninstallOldApp = {
                                        var msg: String? = null
                                        platformActions.requestUninstallCurrentApp { msg = it }
                                        val latest = state as? UpdateState.MigrationRequired ?: return@PackageIdMigrationSheetContent
                                        state = latest.copy(statusMessage = msg)
                                    },
                                    onClose = { state = UpdateState.Idle },
                                )
                            }

                            is UpdateApkInspection.SigningKeyMismatch,
                            is UpdateApkInspection.VersionDowngrade,
                            -> {
                                CleanReinstallSheetContent(
                                    state = current,
                                    inspection = inspection,
                                    onDownloadInBrowser = {
                                        platformActions.openExternalAuthUrl(current.info.apkUrl)
                                        val latest = state as? UpdateState.MigrationRequired ?: return@CleanReinstallSheetContent
                                        state = latest.copy(
                                            browserDownloadTriggered = true,
                                            statusMessage = "Wait for your browser download to finish, then tap Uninstall This App below.",
                                        )
                                    },
                                    onUninstallCurrentApp = {
                                        var msg: String? = null
                                        platformActions.requestUninstallCurrentApp { msg = it }
                                        val latest = state as? UpdateState.MigrationRequired ?: return@CleanReinstallSheetContent
                                        state = latest.copy(statusMessage = msg)
                                    },
                                    onOpenDownloads = {
                                        val opened = platformActions.openDownloadsFolder()
                                        if (!opened) {
                                            val latest = state as? UpdateState.MigrationRequired ?: return@CleanReinstallSheetContent
                                            state = latest.copy(
                                                statusMessage = "Open your phone's Files → Downloads folder and tap ${latest.savedDownloadsLocation?.substringAfterLast('/') ?: suggestedDownloadFileName(current.info)}.",
                                            )
                                        }
                                    },
                                    onOpenReleasePage = {
                                        if (current.info.pageUrl.isNotBlank()) {
                                            platformActions.openExternalAuthUrl(current.info.pageUrl)
                                        }
                                    },
                                    onClose = { state = UpdateState.Idle },
                                )
                            }

                            else -> {
                                UpdateSheetHeader(
                                    eyebrow = "Update notice",
                                    title = "Manual reinstall needed",
                                    subtitle = current.statusMessage ?: "Open the GitHub Release page to install v${current.info.versionName}.",
                                    icon = Icons.Outlined.WarningAmber,
                                    badgeContainerColor = colors.tertiaryContainer,
                                    badgeContentColor = colors.onTertiaryContainer,
                                )
                                Button(
                                    onClick = { state = UpdateState.Idle },
                                    modifier = Modifier.fillMaxWidth().height(54.dp),
                                    shape = CircleShape,
                                ) { Text("Close", style = MaterialTheme.typography.titleSmall) }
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
                        val failedPageUrl = current.info?.pageUrl?.takeIf { it.isNotBlank() }
                        if (failedPageUrl != null) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                TextButton(
                                    onClick = { platformActions.openExternalAuthUrl(failedPageUrl) },
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open GitHub Release")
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
private fun PackageIdMigrationSheetContent(
    state: UpdateState.MigrationRequired,
    inspection: UpdateApkInspection.PackageIdChanged,
    onInstallNewApp: () -> Unit,
    onSaveBackupToDownloads: () -> Unit,
    onOpenDownloads: () -> Unit,
    onRefreshInstalled: () -> Unit,
    onOpenNewApp: () -> Unit,
    onUninstallOldApp: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val versionLabel = state.info.versionName.ifBlank { inspection.newVersionName }

    if (state.newPackageInstalled) {
        UpdateSheetHeader(
            eyebrow = "New app installed",
            title = "Switch to v$versionLabel",
            subtitle = "${inspection.newAppLabel} is now installed alongside this app. Open it and sign in, then remove this old version so you don't keep duplicate icons.",
            icon = Icons.Outlined.Verified,
            badgeShape = SoftStarburstShape(),
            badgeContainerColor = colors.primaryContainer,
            badgeContentColor = colors.onPrimaryContainer,
        )
    } else {
        UpdateSheetHeader(
            eyebrow = "App ID changed",
            title = "Install new app version",
            subtitle = "Version $versionLabel uses a new Android app ID, so Android installs it alongside this build instead of overwriting it. Your campus data stays safe on your school server.",
            icon = Icons.Outlined.SwapHoriz,
            badgeShape = SquircleShape,
            badgeContainerColor = colors.tertiaryContainer,
            badgeContentColor = colors.onTertiaryContainer,
        )
    }

    // Package ID transition summary card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CURRENT APP ID",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = inspection.currentPackageName,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NEW APP ID",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                )
                Text(
                    text = inspection.newPackageName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (inspection.sameSigningKey) {
                    "✓ Verified publisher signing certificate"
                } else {
                    "Note: This release also switches to a new publisher signing key."
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (inspection.sameSigningKey) colors.primary else colors.onSurfaceVariant,
            )
        }
    }

    // 2-step checklist card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MigrationStepRow(
                stepNumber = 1,
                title = "Install ${inspection.newAppLabel} (v$versionLabel)",
                description = if (state.newPackageInstalled) {
                    "Installed and verified on this device."
                } else {
                    "Installs side-by-side right away — you don't need to uninstall this app first."
                },
                completed = state.newPackageInstalled,
                active = !state.newPackageInstalled,
            )
            MigrationStepRow(
                stepNumber = 2,
                title = "Open new app, then remove this old one",
                description = "Sign in once in the new app (all grades & schedules sync from your campus server), then tap Uninstall Old App.",
                completed = false,
                active = state.newPackageInstalled,
            )
        }
    }

    if (!state.statusMessage.isNullOrBlank()) {
        MigrationStatusCallout(message = state.statusMessage)
    }

    if (state.newPackageInstalled) {
        Button(
            onClick = onOpenNewApp,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
        ) {
            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open ${inspection.newAppLabel}", style = MaterialTheme.typography.titleSmall)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = onUninstallOldApp,
                modifier = Modifier.weight(1.35f).height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ),
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Uninstall Old App", style = MaterialTheme.typography.titleSmall)
            }
            FilledTonalButton(
                onClick = onClose,
                modifier = Modifier.weight(0.85f).height(52.dp),
                shape = CircleShape,
            ) {
                Text("Done", style = MaterialTheme.typography.titleSmall)
            }
        }
    } else {
        Button(
            onClick = onInstallNewApp,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
        ) {
            Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Install New App (v$versionLabel)", style = MaterialTheme.typography.titleSmall)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = if (state.savedDownloadsLocation != null) onOpenDownloads else onSaveBackupToDownloads,
                enabled = !state.savingToDownloads,
                modifier = Modifier.weight(1.3f).height(50.dp),
                shape = CircleShape,
            ) {
                Icon(
                    imageVector = if (state.savedDownloadsLocation != null) Icons.Outlined.FolderOpen else Icons.Outlined.SaveAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        state.savingToDownloads -> "Saving…"
                        state.savedDownloadsLocation != null -> "Open Downloads"
                        else -> "Save APK Copy"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            FilledTonalButton(
                onClick = onClose,
                modifier = Modifier.weight(0.8f).height(50.dp),
                shape = CircleShape,
            ) {
                Text("Later", style = MaterialTheme.typography.labelLarge)
            }
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(onClick = onRefreshInstalled) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Already installed? Check now")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CleanReinstallSheetContent(
    state: UpdateState.MigrationRequired,
    inspection: UpdateApkInspection,
    onDownloadInBrowser: () -> Unit,
    onUninstallCurrentApp: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isDowngrade = inspection is UpdateApkInspection.VersionDowngrade
    val apkSafeOutsideApp = state.savedDownloadsLocation != null || state.browserDownloadTriggered
    val fileLabel = state.savedDownloadsLocation?.substringAfterLast('/')
        ?: suggestedDownloadFileName(state.info)

    UpdateSheetHeader(
        eyebrow = if (isDowngrade) "Version code mismatch" else "Signing key changed",
        title = "One-time clean reinstall",
        subtitle = when (inspection) {
            is UpdateApkInspection.VersionDowngrade ->
                "Release v${state.info.versionName} has Android build #${inspection.newVersionCode}, which is lower than this build (#${inspection.currentVersionCode}). Android blocks downgrading in place — remove this build once, then install the saved APK."

            else ->
                "This installed build uses a different signing certificate than the official v${state.info.versionName} release. Android blocks overwriting across different keys — uninstall once, install the saved APK, and all future updates will install in place."
        },
        icon = Icons.Outlined.WarningAmber,
        badgeShape = SquircleShape,
        badgeContainerColor = colors.tertiaryContainer,
        badgeContentColor = colors.onTertiaryContainer,
    )

    // Reassurance note so users know server data is safe
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.secondaryContainer.copy(alpha = 0.65f),
        contentColor = colors.onSecondaryContainer,
    ) {
        Text(
            text = "Your account, grades, and schedules are stored on your campus server — uninstalling only clears local app cache.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }

    // 3-step guided checklist
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MigrationStepRow(
                stepNumber = 1,
                title = "Keep the v${state.info.versionName} APK in Downloads",
                description = when {
                    state.savingToDownloads -> "Copying $fileLabel to your Downloads folder so it survives uninstall…"
                    state.savedDownloadsLocation != null -> "Saved to ${state.savedDownloadsLocation} — safe to uninstall this build."
                    state.browserDownloadTriggered -> "Download started in your browser. Wait for it to finish before uninstalling."
                    else -> "Tap Download in Browser first so you don't lose the installer when removing this app."
                },
                completed = apkSafeOutsideApp,
                active = !apkSafeOutsideApp,
            )
            if (state.savingToDownloads) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }
            MigrationStepRow(
                stepNumber = 2,
                title = "Uninstall this older build",
                description = "Tap Uninstall This App below and confirm Android's uninstall dialog.",
                completed = false,
                active = apkSafeOutsideApp,
            )
            MigrationStepRow(
                stepNumber = 3,
                title = "Install from your Downloads folder",
                description = "Open your device's Files / Downloads app and tap $fileLabel to finish updating.",
                completed = false,
                active = false,
            )
        }
    }

    if (!state.statusMessage.isNullOrBlank()) {
        MigrationStatusCallout(message = state.statusMessage)
    }

    if (apkSafeOutsideApp) {
        Button(
            onClick = onUninstallCurrentApp,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.error,
                contentColor = colors.onError,
            ),
        ) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Uninstall This App", style = MaterialTheme.typography.titleSmall)
        }
    } else if (!state.savingToDownloads) {
        Button(
            onClick = onDownloadInBrowser,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = CircleShape,
        ) {
            Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Download APK in Browser", style = MaterialTheme.typography.titleSmall)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FilledTonalButton(
            onClick = onOpenDownloads,
            modifier = Modifier.weight(1f).height(50.dp),
            shape = CircleShape,
        ) {
            Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Downloads", style = MaterialTheme.typography.labelLarge)
        }
        if (state.info.pageUrl.isNotBlank()) {
            FilledTonalButton(
                onClick = onOpenReleasePage,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = CircleShape,
            ) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Release Page", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClose, enabled = !state.savingToDownloads) {
            Text("Close")
        }
    }
}

@Composable
private fun MigrationStepRow(
    stepNumber: Int,
    title: String,
    description: String,
    completed: Boolean,
    active: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Surface(
            modifier = Modifier.size(28.dp),
            shape = CircleShape,
            color = when {
                completed -> colors.primary
                active -> colors.primaryContainer
                else -> colors.surfaceContainerHighest
            },
            contentColor = when {
                completed -> colors.onPrimary
                active -> colors.onPrimaryContainer
                else -> colors.onSurfaceVariant
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                } else {
                    Text(
                        text = stepNumber.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (active || completed) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (active || completed) colors.onSurface else colors.onSurfaceVariant,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MigrationStatusCallout(message: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerHighest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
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

package com.example.myapplication.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoModalSheet
import com.example.myapplication.ui.components.KoProgressTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private sealed interface UpdateState {
    data object Idle : UpdateState
    data class Available(val info: AppUpdateInfo) : UpdateState
    data class Downloading(val info: AppUpdateInfo, val done: Long, val total: Long) : UpdateState
    data class Ready(val info: AppUpdateInfo, val path: String, val message: String?) : UpdateState
    data class Failed(val info: AppUpdateInfo, val message: String) : UpdateState
}

private fun formatMegabytes(bytes: Long): String {
    val tenths = (bytes * 10 / (1024 * 1024)).toInt()
    return "${tenths / 10}.${tenths % 10} MB"
}

/**
 * Checks [updateRepo]'s latest GitHub Release once at launch, asks the user in a bottom-anchored
 * [KoModalSheet], downloads the APK with [KoProgressTrack], and hands it to the system installer.
 */
@Composable
fun AppUpdateHost(
    platformActions: PlatformActions,
    preferences: AppPreferences,
    updateRepo: String,
    currentVersion: String,
) {
    val colors = MaterialTheme.colorScheme
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(updateRepo, currentVersion) {
        if (!isValidUpdateRepo(updateRepo) || currentVersion.isBlank()) return@LaunchedEffect
        val body = platformActions.httpGetText(updateReleaseApiUrl(updateRepo)) ?: return@LaunchedEffect
        val info = parseLatestRelease(body) ?: return@LaunchedEffect
        if (isNewerVersion(info.versionName, currentVersion) && info.versionName != preferences.skippedUpdateVersion) {
            state = UpdateState.Available(info)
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
                    state = UpdateState.Failed(info, "The download failed or the file is not a valid update for this app.")
                } else {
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

    when (val current = state) {
        UpdateState.Idle -> Unit
        is UpdateState.Available -> {
            val size = if (current.info.sizeBytes > 0) " (${formatMegabytes(current.info.sizeBytes)})" else ""
            KoModalSheet(
                onDismissRequest = { state = UpdateState.Idle },
                eyebrow = "App update",
                title = "Version ${current.info.versionName}",
                body = "An update$size is ready to install. You currently have $currentVersion.",
                icon = Icons.Outlined.SystemUpdate,
                dismissText = "Later",
                onDismissClick = { state = UpdateState.Idle },
                confirmText = "Download",
                onConfirm = { startDownload(current.info) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (current.info.notes.isNotBlank()) {
                        Text(
                            text = current.info.notes.take(400),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    KoButton(
                        text = "Skip this version",
                        onClick = {
                            preferences.skippedUpdateVersion = current.info.versionName
                            state = UpdateState.Idle
                        },
                        variant = KoButtonVariant.Subtle,
                        size = KoButtonSize.Small,
                    )
                }
            }
        }

        is UpdateState.Downloading -> KoModalSheet(
            onDismissRequest = {},
            eyebrow = "Downloading update",
            title = "Version ${current.info.versionName}",
            icon = Icons.Outlined.CloudDownload,
            dismissOnClickOutside = false,
            dismissText = "Cancel download",
            onDismissClick = {
                job?.cancel()
                state = UpdateState.Idle
            },
        ) {
            if (current.total > 0) {
                val fraction = (current.done.toFloat() / current.total).coerceIn(0f, 1f)
                KoProgressTrack(
                    progress = fraction,
                    label = "Downloading APK",
                    valueLabel = "${formatMegabytes(current.done)} / ${formatMegabytes(current.total)}",
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                KoProgressTrack(
                    progress = null,
                    label = "Downloading APK…",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        is UpdateState.Ready -> KoModalSheet(
            onDismissRequest = { state = UpdateState.Idle },
            eyebrow = "Download complete",
            title = "Ready to install",
            body = current.message ?: "Version ${current.info.versionName} was downloaded. Confirm the install prompt to finish updating.",
            icon = Icons.Outlined.Verified,
            iconContainerColor = colors.tertiaryContainer,
            iconContentColor = colors.onTertiaryContainer,
            dismissText = "Close",
            onDismissClick = { state = UpdateState.Idle },
            confirmText = "Install now",
            onConfirm = {
                var message: String? = null
                platformActions.installUpdateApk(current.path) { message = it }
                state = UpdateState.Ready(current.info, current.path, message)
            },
        )

        is UpdateState.Failed -> KoModalSheet(
            onDismissRequest = { state = UpdateState.Idle },
            eyebrow = "Update failed",
            title = "Couldn't update",
            body = current.message,
            icon = Icons.Outlined.ErrorOutline,
            iconContainerColor = colors.errorContainer,
            iconContentColor = colors.onErrorContainer,
            dismissText = "Close",
            onDismissClick = { state = UpdateState.Idle },
            confirmText = "Retry",
            onConfirm = { startDownload(current.info) },
        )
    }
}

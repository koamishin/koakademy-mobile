package com.example.myapplication.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
 * Checks [updateRepo]'s latest GitHub Release once at launch, asks the user, downloads the APK
 * inside the app and hands it to the system installer. White-label builds pass their own repo.
 */
@Composable
fun AppUpdateHost(
    platformActions: PlatformActions,
    preferences: AppPreferences,
    updateRepo: String,
    currentVersion: String,
) {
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
        is UpdateState.Available -> AlertDialog(
            onDismissRequest = { state = UpdateState.Idle },
            title = { Text("Update available") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val size = if (current.info.sizeBytes > 0) " (${formatMegabytes(current.info.sizeBytes)})" else ""
                    Text("Version ${current.info.versionName}$size is available. You have $currentVersion.")
                    if (current.info.notes.isNotBlank()) {
                        Text(current.info.notes.take(400), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = {
                        preferences.skippedUpdateVersion = current.info.versionName
                        state = UpdateState.Idle
                    }) { Text("Skip this version") }
                }
            },
            confirmButton = { TextButton(onClick = { startDownload(current.info) }) { Text("Download & install") } },
            dismissButton = { TextButton(onClick = { state = UpdateState.Idle }) { Text("Later") } },
        )
        is UpdateState.Downloading -> AlertDialog(
            onDismissRequest = {},
            title = { Text("Downloading ${current.info.versionName}") },
            text = {
                Column(Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (current.total > 0) {
                        LinearProgressIndicator(
                            progress = { (current.done.toFloat() / current.total).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("${formatMegabytes(current.done)} of ${formatMegabytes(current.total)}")
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { job?.cancel(); state = UpdateState.Idle }) { Text("Cancel") }
            },
        )
        is UpdateState.Ready -> AlertDialog(
            onDismissRequest = { state = UpdateState.Idle },
            title = { Text("Ready to install") },
            text = { Text(current.message ?: "Version ${current.info.versionName} was downloaded. Confirm the install prompt to finish updating.") },
            confirmButton = {
                TextButton(onClick = {
                    var message: String? = null
                    platformActions.installUpdateApk(current.path) { message = it }
                    state = UpdateState.Ready(current.info, current.path, message)
                }) { Text("Install") }
            },
            dismissButton = { TextButton(onClick = { state = UpdateState.Idle }) { Text("Close") } },
        )
        is UpdateState.Failed -> AlertDialog(
            onDismissRequest = { state = UpdateState.Idle },
            title = { Text("Update failed") },
            text = { Text(current.message) },
            confirmButton = { TextButton(onClick = { startDownload(current.info) }) { Text("Retry") } },
            dismissButton = { TextButton(onClick = { state = UpdateState.Idle }) { Text("Close") } },
        )
    }
}
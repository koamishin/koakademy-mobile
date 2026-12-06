package com.example.myapplication.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun PlatformBackgroundRelockEffect(
    enabled: Boolean,
    minBackgroundMs: Long,
    onRelock: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnRelock by rememberUpdatedState(onRelock)
    DisposableEffect(lifecycleOwner, enabled, minBackgroundMs) {
        if (!enabled) return@DisposableEffect onDispose {}
        var stoppedAtMs = 0L
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    stoppedAtMs = System.currentTimeMillis()
                }
                Lifecycle.Event.ON_START -> {
                    if (stoppedAtMs > 0L) {
                        val elapsed = System.currentTimeMillis() - stoppedAtMs
                        stoppedAtMs = 0L
                        if (elapsed >= minBackgroundMs) {
                            latestOnRelock()
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

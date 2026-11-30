package com.example.myapplication.server

/** Staged push architecture stages documented in `docs/SELF_HOSTED_ARCHITECTURE.md`. */
enum class PushDeliveryStage(val title: String, val summary: String) {
    LocalAndPolling(
        title = "Stage 1 · Local & background sync",
        summary = "AlarmManager reminders + periodic background poll with zero cloud relay.",
    ),
    SelfHostedNtfy(
        title = "Stage 2 · Self-hosted ntfy / UnifiedPush",
        summary = "Instant self-hosted topic delivery via your school's ntfy server.",
    ),
    StatelessRelay(
        title = "Stage 3 · Stateless encrypted relay",
        summary = "End-to-end encrypted payloads via push.koakademy.org when enabled.",
    ),
}

data class PushDeliveryConfig(
    val backgroundPollingEnabled: Boolean = false,
    val ntfyServerUrl: String = "",
    val ntfyTopic: String = "",
)

/**
 * Builds an `ntfy` JSON poll endpoint URL for Stage 2 self-hosted push without external SDKs.
 * Example: `https://ntfy.myschool.edu.ph/koakademy-2024-00123/json?poll=1&since=30m`
 */
fun buildNtfyPollUrl(serverUrl: String, topic: String): String? {
    val cleanServer = normalizeServerUrl(serverUrl) ?: return null
    val cleanTopic = topic.trim().trim('/').replace(Regex("\\s+"), "-")
    if (cleanTopic.isEmpty() || '/' in cleanTopic) return null
    return "$cleanServer/$cleanTopic/json?poll=1&since=30m"
}

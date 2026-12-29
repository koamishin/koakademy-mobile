package com.example.myapplication.ui

import android.app.job.JobParameters
import android.app.job.JobService
import com.example.myapplication.server.buildNtfyPollUrl
import com.example.myapplication.server.isSecureOrLocalUrl
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal const val SYNC_JOB_ID = 401
internal const val EXTRA_SYNC_NTFY_SERVER = "extra_ntfy_server"
internal const val EXTRA_SYNC_NTFY_TOPIC = "extra_ntfy_topic"
internal const val EXTRA_SYNC_BASE_URL = "extra_server_url"

private val syncNotifCounter = AtomicInteger(4000)

/**
 * Play-Services-free periodic background job supporting Stage 1 (self-hosted poll) and Stage 2
 * (self-hosted `ntfy` topic poll). Registered in AndroidManifest with `BIND_JOB_SERVICE`.
 */
class KoAkademySyncJobService : JobService() {
    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val extras = params.extras
        val ntfyServer = extras.getString(EXTRA_SYNC_NTFY_SERVER).orEmpty()
        val ntfyTopic = extras.getString(EXTRA_SYNC_NTFY_TOPIC).orEmpty()
        val baseUrl = extras.getString(EXTRA_SYNC_BASE_URL).orEmpty()

        activeJob = CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val pollUrl = buildNtfyPollUrl(ntfyServer, ntfyTopic)
                if (pollUrl != null) {
                    val lastSeenId = KoWidgetBridge.lastSeenNtfyId()
                    val messages = pollNtfyJsonLines(pollUrl)
                    val unseen = if (lastSeenId.isNullOrBlank()) {
                        messages.takeLast(3)
                    } else {
                        val idx = messages.indexOfLast { it.id == lastSeenId }
                        if (idx >= 0) messages.drop(idx + 1).takeLast(5) else messages.takeLast(3)
                    }
                    unseen.forEach { msg ->
                        postLocalNotification(
                            context = applicationContext,
                            notificationId = syncNotifCounter.incrementAndGet(),
                            channelId = CHANNEL_ACADEMIC,
                            title = msg.title,
                            body = msg.body,
                        )
                    }
                    messages.lastOrNull()?.id?.takeIf { it.isNotBlank() }?.let { newestId ->
                        KoWidgetBridge.saveLastSeenNtfyId(newestId)
                    }
                } else if (baseUrl.isNotBlank()) {
                    // Stage 1 lightweight availability check
                    checkEndpointReachable("$baseUrl/api/v1/public/mobile-config")
                }
            }
            // Refresh cached portal, flush pending offline mutations, update notification badges & widgets
            runCatching { KoWidgetBridge.runBackgroundNetworkSync() }
            KoWidgetBridge.refreshAll()
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        activeJob?.cancel()
        return true
    }
}

internal data class NtfyMessage(
    val id: String = "",
    val title: String,
    val body: String,
)

internal fun pollNtfyJsonLines(pollUrl: String): List<NtfyMessage> {
    if (!isSecureOrLocalUrl(pollUrl)) return emptyList()
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(pollUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = 5_000
            readTimeout = 5_000
            setRequestProperty("Accept", "application/x-ndjson, application/json")
            setRequestProperty("User-Agent", "KoAkademyMobile/${currentKoClientAppVersion()}")
        }
        if (conn.responseCode !in 200..299) return emptyList()
        val raw = conn.inputStream.use { readBoundedUtf8(it, maxBytes = 512 * 1024) }
        parseNtfyNdjson(raw)
    } catch (_: Exception) {
        emptyList()
    } finally {
        conn?.disconnect()
    }
}

private fun parseNtfyNdjson(ndjson: String): List<NtfyMessage> {
    val idPattern = Regex(""""id"\s*:\s*"([^"]*)"""")
    val msgPattern = Regex(""""message"\s*:\s*"((?:\\.|[^"\\])*)"""")
    val titlePattern = Regex(""""title"\s*:\s*"((?:\\.|[^"\\])*)"""")
    val eventPattern = Regex(""""event"\s*:\s*"([^"]*)"""")

    return ndjson.lineSequence()
        .map { it.trim() }
        .filter { it.startsWith("{") }
        .mapNotNull { line ->
            val event = eventPattern.find(line)?.groupValues?.get(1) ?: "message"
            if (event != "message") return@mapNotNull null
            val body = msgPattern.find(line)?.groupValues?.get(1)
                ?.replace("\\n", " ")
                ?.replace("\\\"", "\"")
                ?: return@mapNotNull null
            val title = titlePattern.find(line)?.groupValues?.get(1)
                ?.replace("\\\"", "\"")
                ?.takeIf { it.isNotBlank() }
                ?: "KoAkademy Notice"
            val id = idPattern.find(line)?.groupValues?.get(1).orEmpty()
                .ifBlank { "${title.hashCode()}:${body.hashCode()}" }
            NtfyMessage(id = id, title = title, body = body)
        }
        .toList()
}

private fun checkEndpointReachable(url: String): Boolean {
    if (!isSecureOrLocalUrl(url)) return false
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = 4_000
            readTimeout = 4_000
        }
        conn.responseCode in 200..299
    } catch (_: Exception) {
        false
    } finally {
        conn?.disconnect()
    }
}

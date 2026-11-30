package com.example.myapplication.ui.update

import com.example.myapplication.ui.KoJson
import com.example.myapplication.ui.parseKoJson

/** A newer release discovered on the app's update source (GitHub Releases). */
data class AppUpdateInfo(
    val tag: String,
    val versionName: String,
    val apkUrl: String,
    val sizeBytes: Long,
    val notes: String,
    val pageUrl: String,
)

private val repoPattern = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

/** True when [repo] looks like a GitHub `owner/name` slug. */
fun isValidUpdateRepo(repo: String): Boolean = repoPattern.matches(repo.trim())

/** Release feed for the repo this build updates from (white-label builds use their own repo). */
fun updateReleaseApiUrl(repo: String): String =
    "https://api.github.com/repos/${repo.trim().trim('/')}/releases/latest"

private fun versionParts(raw: String): List<Int> {
    val core = raw.trim().trimStart('v', 'V').substringBefore('-').substringBefore('+')
    return core.split('.').map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
}

/** Numeric dotted-version comparison ignoring a leading `v` and any `-pre`/`+build` suffix. */
fun compareVersions(a: String, b: String): Int {
    val pa = versionParts(a)
    val pb = versionParts(b)
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val diff = (pa.getOrElse(i) { 0 }).compareTo(pb.getOrElse(i) { 0 })
        if (diff != 0) return diff
    }
    return 0
}

fun isNewerVersion(candidate: String, current: String): Boolean =
    candidate.isNotBlank() && current.isNotBlank() && compareVersions(candidate, current) > 0

/** Parses a GitHub `releases/latest` payload; null when it is a draft/prerelease or has no APK asset. */
internal fun parseLatestRelease(json: String): AppUpdateInfo? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    if (root.bool("draft") || root.bool("prerelease")) return null
    val tag = root.str("tag_name")?.trim().orEmpty()
    if (tag.isEmpty()) return null
    val apks = root.arr("assets").mapNotNull { it as? KoJson.Obj }
        .filter { (it.str("name") ?: "").endsWith(".apk", ignoreCase = true) && !it.str("browser_download_url").isNullOrBlank() }
    val asset = apks.firstOrNull { !(it.str("name") ?: "").contains("unsigned", ignoreCase = true) }
        ?: apks.firstOrNull()
        ?: return null
    val url = asset.str("browser_download_url") ?: return null
    if (!url.startsWith("https://")) return null
    return AppUpdateInfo(
        tag = tag,
        versionName = tag.trimStart('v', 'V'),
        apkUrl = url,
        sizeBytes = asset.str("size")?.toLongOrNull() ?: 0L,
        notes = root.str("body").orEmpty().trim(),
        pageUrl = root.str("html_url").orEmpty(),
    )
}
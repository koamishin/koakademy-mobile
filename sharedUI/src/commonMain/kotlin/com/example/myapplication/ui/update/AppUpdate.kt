package com.example.myapplication.ui.update

import com.example.myapplication.ui.KoJson
import com.example.myapplication.ui.PlatformActions
import com.example.myapplication.ui.parseKoJson

/** A newer release discovered on the app's update source (GitHub Releases). */
data class AppUpdateInfo(
    val tag: String,
    val versionName: String,
    val apkUrl: String,
    val sizeBytes: Long,
    val notes: String,
    val pageUrl: String,
    val repoSlug: String = "",
)

/** Outcome of querying GitHub Releases for an update. */
sealed interface AppUpdateCheckResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : AppUpdateCheckResult
    data class UpToDate(val latestVersion: String, val repoSlug: String) : AppUpdateCheckResult
    data class Error(val message: String, val repoSlug: String) : AppUpdateCheckResult
}

private val repoPattern = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

/**
 * Normalizes a GitHub repository reference (`owner/name`, `github.com/owner/name`,
 * or `https://github.com/owner/name.git`) into a clean `owner/name` slug, or null if invalid.
 */
fun normalizeUpdateRepo(raw: String): String? {
    val cleaned = raw.trim()
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .removePrefix("github.com/")
        .trim('/')
        .removeSuffix(".git")
    return cleaned.takeIf { repoPattern.matches(it) }
}

/** True when [repo] resolves to a valid GitHub `owner/name` slug. */
fun isValidUpdateRepo(repo: String): Boolean = normalizeUpdateRepo(repo) != null

/** Primary release feed for the repo this build updates from (white-label builds use their own repo). */
fun updateReleaseApiUrl(repo: String): String {
    val slug = normalizeUpdateRepo(repo) ?: repo.trim().trim('/')
    return "https://api.github.com/repos/$slug/releases/latest"
}

/** Fallback feed when `/releases/latest` is absent or its APK is still being attached. */
fun updateReleasesListApiUrl(repo: String): String {
    val slug = normalizeUpdateRepo(repo) ?: repo.trim().trim('/')
    return "https://api.github.com/repos/$slug/releases?per_page=5"
}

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

private fun parseReleaseObj(root: KoJson.Obj, repoSlug: String = ""): AppUpdateInfo? {
    if (root.bool("draft") || root.bool("prerelease")) return null
    val tag = root.str("tag_name")?.trim().orEmpty()
    if (tag.isEmpty()) return null
    val apks = root.arr("assets").mapNotNull { it as? KoJson.Obj }
        .filter {
            (it.str("name") ?: "").endsWith(".apk", ignoreCase = true) &&
                !it.str("browser_download_url").isNullOrBlank()
        }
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
        repoSlug = repoSlug,
    )
}

/** Parses a GitHub `releases/latest` payload; null when it is a draft/prerelease or has no APK asset. */
internal fun parseLatestRelease(json: String, repoSlug: String = ""): AppUpdateInfo? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    return parseReleaseObj(root, repoSlug)
}

/** Parses a GitHub `releases?per_page=N` JSON array, returning the newest release that has a signed APK. */
internal fun parseLatestReleaseFromList(json: String, repoSlug: String = ""): AppUpdateInfo? {
    val arr = parseKoJson(json) as? KoJson.Arr ?: return null
    return arr.items
        .mapNotNull { it as? KoJson.Obj }
        .mapNotNull { parseReleaseObj(it, repoSlug) }
        .maxWithOrNull { a, b -> compareVersions(a.versionName, b.versionName) }
}

/**
 * Queries GitHub Releases for [updateRepo], falling back from `/releases/latest` to `/releases?per_page=5`
 * so white-label repos whose newest tag hasn't attached its APK yet (or isn't flagged `latest`) still resolve.
 */
suspend fun checkForAppUpdate(
    platformActions: PlatformActions,
    updateRepo: String,
    currentVersion: String,
): AppUpdateCheckResult {
    val slug = normalizeUpdateRepo(updateRepo)
        ?: return AppUpdateCheckResult.Error("No valid GitHub update repository is configured.", updateRepo)
    if (currentVersion.isBlank()) {
        return AppUpdateCheckResult.Error("Installed app version is unavailable.", slug)
    }

    val latestBody = platformActions.httpGetText(updateReleaseApiUrl(slug))
    val fromLatest = latestBody?.let { parseLatestRelease(it, slug) }
    val info = fromLatest ?: run {
        val listBody = platformActions.httpGetText(updateReleasesListApiUrl(slug))
            ?: return AppUpdateCheckResult.Error(
                "Couldn't reach GitHub Releases for $slug. Check your internet connection or try again later.",
                slug,
            )
        parseLatestReleaseFromList(listBody, slug)
            ?: return AppUpdateCheckResult.UpToDate(currentVersion, slug)
    }

    return if (isNewerVersion(info.versionName, currentVersion)) {
        AppUpdateCheckResult.UpdateAvailable(info)
    } else {
        AppUpdateCheckResult.UpToDate(info.versionName, slug)
    }
}

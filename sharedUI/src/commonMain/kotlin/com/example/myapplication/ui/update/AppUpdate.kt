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
    val apkFileName: String = "",
)

/** Pre-download migration hint extracted from GitHub Release notes when an update changes app credentials. */
enum class UpdateMigrationKind {
    PackageIdChange,
    SigningKeyChange,
    CleanReinstall,
}

data class UpdateMigrationHint(
    val kind: UpdateMigrationKind,
    val title: String,
    val summary: String,
    val newPackageId: String? = null,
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

/** Exact tag lookup for the currently installed release's changelog notes. */
fun releaseByTagApiUrl(repo: String, tag: String): String {
    val slug = normalizeUpdateRepo(repo) ?: repo.trim().trim('/')
    val cleanTag = tag.trim().trim('/')
    return "https://api.github.com/repos/$slug/releases/tags/$cleanTag"
}

/** Release changelog payload shown in the About screen. */
data class ReleaseChangelogInfo(
    val tag: String,
    val versionName: String,
    val title: String,
    val publishedAt: String? = null,
    val notes: String = "",
    val pageUrl: String = "",
    val repoSlug: String = "",
    val matchesInstalledVersion: Boolean = true,
    val fromFallback: Boolean = false,
)

data class ChangelogBullet(
    val text: String,
    val badge: String? = null,
)

data class ChangelogSection(
    val heading: String?,
    val items: List<ChangelogBullet>,
)

data class ParsedReleaseNotes(
    val sections: List<ChangelogSection>,
    val fullChangelogUrl: String? = null,
)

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
        apkFileName = asset.str("name")?.trim().orEmpty(),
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

private fun formatReleaseIsoDate(raw: String?): String? {
    val datePart = raw?.trim()?.substringBefore('T')?.takeIf { it.length == 10 } ?: return null
    val parts = datePart.split('-')
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    val monthLabel = when (month) {
        1 -> "Jan"
        2 -> "Feb"
        3 -> "Mar"
        4 -> "Apr"
        5 -> "May"
        6 -> "Jun"
        7 -> "Jul"
        8 -> "Aug"
        9 -> "Sep"
        10 -> "Oct"
        11 -> "Nov"
        12 -> "Dec"
        else -> return null
    }
    return "$monthLabel $day, $year"
}

private fun parseReleaseChangelogObj(
    root: KoJson.Obj,
    installedVersion: String,
    repoSlug: String,
): ReleaseChangelogInfo? {
    if (root.bool("draft")) return null
    val tag = root.str("tag_name")?.trim().orEmpty()
    if (tag.isEmpty()) return null
    val versionName = tag.trimStart('v', 'V').ifBlank { tag }
    val title = root.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: "Release $tag"
    val body = root.str("body").orEmpty().trim()
    val pageUrl = root.str("html_url")?.trim().orEmpty()
    val publishedAt = formatReleaseIsoDate(root.str("published_at") ?: root.str("created_at"))
    val matches = installedVersion.isNotBlank() && compareVersions(versionName, installedVersion) == 0

    return ReleaseChangelogInfo(
        tag = tag,
        versionName = versionName,
        title = title,
        publishedAt = publishedAt,
        notes = body,
        pageUrl = pageUrl,
        repoSlug = repoSlug,
        matchesInstalledVersion = matches,
        fromFallback = false,
    )
}

/** Parses a single GitHub release JSON object for changelog display (does not require an APK asset). */
internal fun parseReleaseChangelog(
    json: String,
    installedVersion: String,
    repoSlug: String = "",
): ReleaseChangelogInfo? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    return parseReleaseChangelogObj(root, installedVersion, repoSlug)
}

/** Parses a GitHub releases array, preferring an exact match for [installedVersion] before falling back to newest. */
internal fun parseReleaseChangelogFromList(
    json: String,
    installedVersion: String,
    repoSlug: String = "",
): ReleaseChangelogInfo? {
    val arr = parseKoJson(json) as? KoJson.Arr ?: return null
    val releases = arr.items
        .mapNotNull { it as? KoJson.Obj }
        .mapNotNull { parseReleaseChangelogObj(it, installedVersion, repoSlug) }
    if (releases.isEmpty()) return null
    return releases.firstOrNull { it.matchesInstalledVersion }
        ?: releases.maxWithOrNull { a, b -> compareVersions(a.versionName, b.versionName) }
}

/**
 * Loads the changelog for the currently installed release from GitHub Releases, falling back cleanly
 * to the latest published release or an embedded built-in release summary when offline.
 */
suspend fun fetchCurrentReleaseChangelog(
    platformActions: PlatformActions,
    updateRepo: String,
    installedVersion: String,
): ReleaseChangelogInfo {
    val cleanVersion = installedVersion.trim().trimStart('v', 'V')
    val slug = normalizeUpdateRepo(updateRepo)

    if (slug != null) {
        val exactMatch = if (cleanVersion.isNotEmpty()) {
            val tagCandidates = listOf("v$cleanVersion", cleanVersion)
            tagCandidates.firstNotNullOfOrNull { tag ->
                platformActions.httpGetText(releaseByTagApiUrl(slug, tag))
                    ?.let { parseReleaseChangelog(it, cleanVersion, slug) }
            }
        } else {
            null
        }

        val resolved = exactMatch
            ?: platformActions.httpGetText(updateReleasesListApiUrl(slug))
                ?.let { parseReleaseChangelogFromList(it, cleanVersion, slug) }
            ?: platformActions.httpGetText(updateReleaseApiUrl(slug))
                ?.let { parseReleaseChangelog(it, cleanVersion, slug) }

        if (resolved != null) {
            val parsed = parseReleaseNotesMarkdown(resolved.notes)
            val effectiveNotes = if (parsed.sections.isEmpty()) {
                val fallback = embeddedReleaseNotesFor(resolved.versionName)
                val compareFooter = parsed.fullChangelogUrl?.let { "\n\n**Full Changelog**: $it" }.orEmpty()
                fallback + compareFooter
            } else {
                resolved.notes
            }
            return resolved.copy(
                notes = effectiveNotes,
                fromFallback = parsed.sections.isEmpty(),
            )
        }
    }

    return embeddedReleaseChangelogFor(
        installedVersion = cleanVersion.ifBlank { "1.0" },
        repoSlug = slug.orEmpty(),
    )
}

/** Curated offline fallback changelog so the About sheet always shows helpful release highlights. */
internal fun embeddedReleaseChangelogFor(
    installedVersion: String,
    repoSlug: String = "",
): ReleaseChangelogInfo {
    val cleanVersion = installedVersion.trim().trimStart('v', 'V').ifBlank { "1.0" }
    val tag = "v$cleanVersion"
    return ReleaseChangelogInfo(
        tag = tag,
        versionName = cleanVersion,
        title = "KoAkademy Mobile $tag",
        publishedAt = null,
        notes = embeddedReleaseNotesFor(cleanVersion),
        pageUrl = if (repoSlug.isNotBlank()) "https://github.com/$repoSlug/releases/tag/$tag" else "",
        repoSlug = repoSlug,
        matchesInstalledVersion = true,
        fromFallback = true,
    )
}

private fun embeddedReleaseNotesFor(versionName: String): String {
    val clean = versionName.trim().trimStart('v', 'V')
    return when {
        clean.startsWith("0.5.2") || compareVersions(clean, "0.5.2") >= 0 -> """
            ## What's New
            - Student Information & Direct Editor — view full academic, personal, family/emergency, education, classes, and document records with 4-section direct editing
            - Full Admin User Management — create users, inspect device tokens, edit roles/departments/2FA, suspend, archive/restore, and jump to linked student records
            - Native Social Login — Android Credential Manager Google Sign-In and themed Custom Tab OAuth for campus-enabled Socialite providers
            - Visual Room Timetable Planner — weekly visual grid & list views (By Room / By Subject) with slot create, edit, status, remove, and room/instructor conflict checks
        """.trimIndent()

        clean.startsWith("0.5.1") -> """
            ## What's New
            - Redesigned Admin Pulse with Material 3 Expressive analytics, room utilization, payment health, and enrollment funnel telemetry
            - Added unified searchable Admin Records hub with drill-down detail sheets for Students, Classes, Schedules, Faculty, Departments, Documents, Holds, and Payments
        """.trimIndent()

        clean.startsWith("0.5.0") -> """
            ## What's New
            - Configured official Android package `com.koamishin.koakademy` with `direct` (GitHub self-updating APK) and `play` (Google Play AAB) distribution flavors
            - Added automated Play manifest compliance checks and dual APK + AAB release artifacts
        """.trimIndent()

        clean.startsWith("0.4") -> """
            ## What's New
            - Profile Photo Studio — upload or capture a profile portrait with live Material 3 Expressive preview across your header, profile, and Digital Campus ID
            - Student Record Document Vault — scan or upload ID photos, PSA birth certificates, Form 138, and track registrar review status right from your phone
            - Upgraded Student Finance with A4 SOA PDF preview and receipt-based tuition deduction workflow
            - Native camera QR & barcode scanner across admin workflows and upgraded About screen with live server version & release changelogs
        """.trimIndent()

        else -> """
            ## Highlights
            - Material 3 Expressive student, faculty, and administrator campus portal
            - Offline-cached schedules, grades, tuition ledger, and digital Campus ID
            - Detailed API error diagnostics and in-app GitHub release updates
        """.trimIndent()
    }
}

private val fullChangelogRegex = Regex(
    """(?i)(?:\*\*)?full\s+changelog(?:\*\*)?\s*:\s*(https?://\S+)""",
)
private val horizontalRuleRegex = Regex("""^([-*_])\1{2,}$""")
private val markdownLinkRegex = Regex("""\[([^\]]+)]\((https?://[^)]+)\)""")
private val trailingCommitShaRegex = Regex("""\s+\(`?[0-9a-f]{7,10}`?\)\s*$""", RegexOption.IGNORE_CASE)
private val prLinkSuffixRegex = Regex(
    """\s+(?:by\s+@[\w-]+\s+)?in\s+https?://github\.com/[^/\s]+/[^/\s]+/pull/(\d+)\s*$""",
    RegexOption.IGNORE_CASE,
)
private val commitLinkSuffixRegex = Regex(
    """\s+(?:by\s+@[\w-]+\s+)?in\s+https?://\S+\s*$""",
    RegexOption.IGNORE_CASE,
)
private val conventionalPrefixRegex = Regex(
    """^(feat|fix|perf|refactor|chore|docs|style|ci|build)(?:\(([^)]+)\))?!?:\s*""",
    RegexOption.IGNORE_CASE,
)

/**
 * Parses GitHub release notes Markdown (including `--generate-notes` and CHANGELOG.md sections)
 * into structured sections, human-readable bullet lines, optional PR/category badges, and an extracted compare URL.
 */
fun parseReleaseNotesMarkdown(raw: String): ParsedReleaseNotes {
    if (raw.isBlank()) return ParsedReleaseNotes(emptyList(), null)

    var fullChangelogUrl: String? = null
    val sections = mutableListOf<ChangelogSection>()
    var currentHeading: String? = null
    var currentItems = mutableListOf<ChangelogBullet>()

    fun flushSection() {
        if (currentItems.isNotEmpty()) {
            sections += ChangelogSection(heading = currentHeading, items = currentItems.toList())
            currentItems = mutableListOf()
        }
    }

    for (rawLine in raw.lines()) {
        val line = rawLine.trim()
        if (line.isEmpty()) continue
        if (line.startsWith("<!--") && line.endsWith("-->")) continue
        if (horizontalRuleRegex.matches(line)) continue

        val changelogMatch = fullChangelogRegex.find(line)
        if (changelogMatch != null) {
            fullChangelogUrl = changelogMatch.groupValues[1].trimEnd(')', '.', ',')
            continue
        }

        if (line.startsWith("#")) {
            val headingText = line.trimStart('#').trim().replace("**", "")
            if (headingText.isNotEmpty()) {
                flushSection()
                currentHeading = headingText
            }
            continue
        }

        val bulletBody = when {
            line.startsWith("- ") -> line.substring(2).trim()
            line.startsWith("* ") -> line.substring(2).trim()
            line.startsWith("• ") -> line.substring(2).trim()
            line.matches(Regex("^\\d+\\.\\s+.+")) -> line.substringAfter('.').trim()
            else -> null
        }

        val candidate = bulletBody ?: line
        var badge: String? = null
        var cleaned = candidate

        val prMatch = prLinkSuffixRegex.find(cleaned)
        if (prMatch != null) {
            badge = "#${prMatch.groupValues[1]}"
            cleaned = cleaned.removeRange(prMatch.range).trim()
        } else {
            cleaned = commitLinkSuffixRegex.replace(cleaned, "").trim()
        }

        cleaned = trailingCommitShaRegex.replace(cleaned, "").trim()

        val convMatch = conventionalPrefixRegex.find(cleaned)
        if (convMatch != null) {
            val type = convMatch.groupValues[1].lowercase()
            if (badge == null) {
                badge = when (type) {
                    "feat" -> "New"
                    "fix" -> "Fix"
                    "perf" -> "Speed"
                    "ci", "build" -> "Build"
                    "chore", "refactor" -> "Update"
                    else -> null
                }
            }
            cleaned = cleaned.removeRange(convMatch.range).trim()
        }

        cleaned = markdownLinkRegex.replace(cleaned, "$1")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("`([^`]+)`"), "$1")
            .trim()
            .replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }

        if (cleaned.isNotEmpty()) {
            currentItems += ChangelogBullet(text = cleaned, badge = badge)
        }
    }

    flushSection()
    return ParsedReleaseNotes(sections = sections, fullChangelogUrl = fullChangelogUrl)
}

private val unsafeFileNameCharsRegex = Regex("""[^A-Za-z0-9._-]+""")
private val migrationMarkerRegex = Regex(
    """<!--\s*koakademy-migration\s*:\s*([a-z0-9_-]+)(?:\s+([^>]*?))?\s*-->""",
    RegexOption.IGNORE_CASE,
)
private val migrationNewPkgRegex = Regex(
    """(?:^|\s)(?:new|package|id|target)\s*=\s*([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)""",
    RegexOption.IGNORE_CASE,
)

/**
 * Returns a clean, filesystem-safe `.apk` filename suitable for exporting to the device's public
 * Downloads folder so the installer survives uninstalling the current build.
 */
fun suggestedDownloadFileName(info: AppUpdateInfo): String {
    val rawName = info.apkFileName
        .substringAfterLast('/')
        .substringAfterLast('\\')
        .trim()
    val base = if (rawName.isNotBlank()) {
        rawName
    } else {
        val safeVersion = info.versionName.trim().ifBlank { info.tag.trim().trimStart('v', 'V') }
        if (safeVersion.isNotBlank()) "KoAkademy-v$safeVersion.apk" else "KoAkademy-update.apk"
    }
    val sanitized = unsafeFileNameCharsRegex.replace(base, "-").trim('-', '.')
        .replace(Regex("""-+(\.apk)$""", RegexOption.IGNORE_CASE), "$1")
        .ifBlank { "KoAkademy-update.apk" }
    return if (sanitized.endsWith(".apk", ignoreCase = true)) sanitized else "$sanitized.apk"
}

/**
 * Inspects GitHub release notes for an upfront migration notice (before downloading the APK).
 *
 * Release authors can embed an invisible HTML marker in the release body:
 * - `<!-- koakademy-migration: package_id new=ph.edu.dccp.mobile -->`
 * - `<!-- koakademy-migration: signing_key -->`
 * - `<!-- koakademy-migration: clean_reinstall -->`
 *
 * When `new=<packageId>` matches [currentPackageId], the notice is suppressed automatically so users
 * who are already on the new package ID are not shown an unnecessary warning.
 */
fun detectReleaseMigrationHint(
    notes: String,
    currentPackageId: String = "",
): UpdateMigrationHint? {
    if (notes.isBlank()) return null

    val marker = migrationMarkerRegex.find(notes)
    if (marker != null) {
        val kindToken = marker.groupValues[1].trim().lowercase()
        val attrs = marker.groupValues.getOrElse(2) { "" }
        val targetPkg = migrationNewPkgRegex.find(attrs)?.groupValues?.getOrNull(1)?.trim()

        if (!targetPkg.isNullOrBlank() &&
            currentPackageId.isNotBlank() &&
            currentPackageId.equals(targetPkg, ignoreCase = true)
        ) {
            return null
        }

        return when (kindToken) {
            "package_id", "package-id", "app_id", "app-id", "application_id" -> UpdateMigrationHint(
                kind = UpdateMigrationKind.PackageIdChange,
                title = "New app identity in this release",
                summary = if (!targetPkg.isNullOrBlank()) {
                    "This release migrates the app ID to $targetPkg. We'll install the new app alongside this one and guide you to switch cleanly."
                } else {
                    "This release uses a new Android app ID. We'll install the new app alongside this one and guide you to switch cleanly."
                },
                newPackageId = targetPkg,
            )

            "signing_key", "signing-key", "keystore", "certificate" -> UpdateMigrationHint(
                kind = UpdateMigrationKind.SigningKeyChange,
                title = "One-time clean reinstall required",
                summary = "This release is signed with a new publisher certificate. We'll save the APK to Downloads first, then walk you through uninstalling this build and installing the new one.",
            )

            "clean_reinstall", "clean-reinstall", "reinstall" -> UpdateMigrationHint(
                kind = UpdateMigrationKind.CleanReinstall,
                title = "Clean reinstall required",
                summary = "This update changes app installation credentials and cannot overwrite the current build in place. We'll save the installer to Downloads and guide you step by step.",
            )

            else -> null
        }
    }

    val normalized = notes.lowercase()
    return when {
        listOf(
            "new package id",
            "package id changed",
            "application id changed",
            "applicationid changed",
            "app id changed",
            "different package id",
            "new app id",
        ).any { it in normalized } -> UpdateMigrationHint(
            kind = UpdateMigrationKind.PackageIdChange,
            title = "New app identity in this release",
            summary = "This release mentions a new Android app ID. After download, we'll guide you to install the new app side-by-side and remove this older version.",
        )

        listOf(
            "different signing key",
            "new signing key",
            "signing key changed",
            "keystore changed",
            "signing certificate changed",
        ).any { it in normalized } -> UpdateMigrationHint(
            kind = UpdateMigrationKind.SigningKeyChange,
            title = "One-time clean reinstall required",
            summary = "This release uses a new signing key. We'll save the APK to your Downloads folder first so you won't lose it when uninstalling this older build.",
        )

        listOf(
            "reinstall required",
            "clean reinstall",
            "uninstall the old",
            "uninstall previous",
            "uninstall the current",
            "must uninstall",
        ).any { it in normalized } -> UpdateMigrationHint(
            kind = UpdateMigrationKind.CleanReinstall,
            title = "Clean reinstall required",
            summary = "This update requires removing the old app before installing. We'll keep the installer safely in Downloads and guide you through every step.",
        )

        else -> null
    }
}

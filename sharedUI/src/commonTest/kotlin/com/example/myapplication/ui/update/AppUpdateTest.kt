package com.example.myapplication.ui.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppUpdateTest {
    @Test
    fun versionComparisonIgnoresPrefixAndSuffix() {
        assertTrue(isNewerVersion("v0.2", "0.1"))
        assertTrue(isNewerVersion("1.0.1", "1.0.0"))
        assertFalse(isNewerVersion("v0.1", "0.1.0"))
        assertFalse(isNewerVersion("0.1", "0.2"))
        assertEquals(0, compareVersions("v1.2.3-beta", "1.2.3"))
        assertTrue(isNewerVersion("0.10", "0.9"))
    }

    @Test
    fun repoValidationAndNormalization() {
        assertTrue(isValidUpdateRepo("dccp-developers/DCCPHub"))
        assertTrue(isValidUpdateRepo("https://github.com/koamishin/koakademy-mobile-whitelabel.git"))
        assertEquals(
            "koamishin/koakademy-mobile-whitelabel",
            normalizeUpdateRepo(" https://github.com/koamishin/koakademy-mobile-whitelabel/ "),
        )
        assertFalse(isValidUpdateRepo("not a repo"))
        assertFalse(isValidUpdateRepo("a/b/c"))
        assertEquals("https://api.github.com/repos/o/r/releases/latest", updateReleaseApiUrl(" o/r "))
        assertEquals("https://api.github.com/repos/o/r/releases?per_page=5", updateReleasesListApiUrl("https://github.com/o/r"))
    }

    @Test
    fun parsesReleaseAndPrefersSignedApk() {
        val json = """{"tag_name":"v0.2","draft":false,"prerelease":false,"html_url":"https://github.com/o/r/releases/tag/v0.2","body":"Fixes",
            "assets":[{"name":"app-unsigned.apk","browser_download_url":"https://x/u.apk","size":1},
            {"name":"St-Jude-0.2.apk","browser_download_url":"https://x/s.apk","size":2048},
            {"name":"St-Jude-0.2.aab","browser_download_url":"https://x/s.aab","size":9}]}"""
        val info = assertNotNull(parseLatestRelease(json, "o/r"))
        assertEquals("0.2", info.versionName)
        assertEquals("https://x/s.apk", info.apkUrl)
        assertEquals(2048L, info.sizeBytes)
        assertEquals("o/r", info.repoSlug)
    }

    @Test
    fun parsesListFallbackAndSkipsReleasesWithoutApk() {
        val listJson = """[
            {"tag_name":"v0.3.0","draft":false,"prerelease":false,"assets":[]},
            {"tag_name":"v0.2.1","draft":false,"prerelease":false,"assets":[{"name":"School-0.2.1.apk","browser_download_url":"https://x/021.apk","size":500}]},
            {"tag_name":"v0.1.4","draft":false,"prerelease":false,"assets":[{"name":"School-0.1.4.apk","browser_download_url":"https://x/014.apk","size":400}]}
        ]"""
        val info = assertNotNull(parseLatestReleaseFromList(listJson, "school/app"))
        assertEquals("0.2.1", info.versionName)
        assertEquals("https://x/021.apk", info.apkUrl)
    }

    @Test
    fun rejectsPrereleaseNoApkAndInsecureUrls() {
        assertNull(parseLatestRelease("""{"tag_name":"v1","prerelease":true,"assets":[]}"""))
        assertNull(parseLatestRelease("""{"tag_name":"v1","assets":[{"name":"a.aab","browser_download_url":"https://x/a.aab"}]}"""))
        assertNull(parseLatestRelease("""{"tag_name":"v1","assets":[{"name":"a.apk","browser_download_url":"http://x/a.apk"}]}"""))
        assertNull(parseLatestRelease("not json"))
    }

    @Test
    fun parsesReleaseChangelogEvenWithoutApkAndMatchesInstalledVersion() {
        assertEquals(
            "https://api.github.com/repos/koamishin/koakademy-mobile/releases/tags/v0.4.0",
            releaseByTagApiUrl("koamishin/koakademy-mobile", "v0.4.0"),
        )

        val releaseJson = """
            {
              "tag_name": "v0.4.0",
              "name": "KoAkademy Mobile v0.4.0",
              "draft": false,
              "prerelease": false,
              "published_at": "2026-12-02T01:59:30Z",
              "html_url": "https://github.com/koamishin/koakademy-mobile/releases/tag/v0.4.0",
              "body": "## What's Changed\n* feat(profile): add M3 Expressive profile photo studio by @koamishin in https://github.com/koamishin/koakademy-mobile/pull/42\n* fix(api): handle boolean error flags\n\n**Full Changelog**: https://github.com/koamishin/koakademy-mobile/compare/v0.3.5...v0.4.0",
              "assets": []
            }
        """.trimIndent()

        val info = assertNotNull(parseReleaseChangelog(releaseJson, "0.4.0", "koamishin/koakademy-mobile"))
        assertEquals("v0.4.0", info.tag)
        assertEquals("0.4.0", info.versionName)
        assertEquals("Dec 2, 2026", info.publishedAt)
        assertTrue(info.matchesInstalledVersion)
        assertFalse(info.fromFallback)

        val parsedNotes = parseReleaseNotesMarkdown(info.notes)
        assertEquals(1, parsedNotes.sections.size)
        assertEquals("What's Changed", parsedNotes.sections[0].heading)
        assertEquals(2, parsedNotes.sections[0].items.size)
        assertEquals("Add M3 Expressive profile photo studio", parsedNotes.sections[0].items[0].text)
        assertEquals("#42", parsedNotes.sections[0].items[0].badge)
        assertEquals("Handle boolean error flags", parsedNotes.sections[0].items[1].text)
        assertEquals("Fix", parsedNotes.sections[0].items[1].badge)
        assertEquals(
            "https://github.com/koamishin/koakademy-mobile/compare/v0.3.5...v0.4.0",
            parsedNotes.fullChangelogUrl,
        )
    }

    @Test
    fun releaseChangelogListPrefersMatchingVersionOverNewerTag() {
        val listJson = """
            [
              {"tag_name":"v0.5.0","draft":false,"name":"v0.5.0","body":"- Future release"},
              {"tag_name":"v0.4.0","draft":false,"name":"v0.4.0","body":"- Current installed notes"},
              {"tag_name":"v0.3.5","draft":false,"name":"v0.3.5","body":"- Older notes"}
            ]
        """.trimIndent()

        val matched = assertNotNull(parseReleaseChangelogFromList(listJson, "0.4.0", "koamishin/koakademy-mobile"))
        assertEquals("0.4.0", matched.versionName)
        assertTrue(matched.matchesInstalledVersion)
        assertTrue(matched.notes.contains("Current installed notes"))

        val fallback = embeddedReleaseChangelogFor("0.4.0", "koamishin/koakademy-mobile")
        assertTrue(fallback.fromFallback)
        assertTrue(parseReleaseNotesMarkdown(fallback.notes).sections.isNotEmpty())

        val fallback052 = embeddedReleaseChangelogFor("0.5.2", "koamishin/koakademy-mobile")
        assertTrue(fallback052.notes.contains("Student Information & Direct Editor"))
        assertTrue(fallback052.notes.contains("Visual Room Timetable Planner"))
    }

    @Test
    fun parsesCategorizedChangelogNotesStripsRulesLinksAndTrailingShas() {
        val raw = """
            ## What's New
            - **Visual Room Timetable**: Added weekly grid & list views (`b781cf7`)
            - Synced with [KoAkademy Mobile v0.5.2](https://github.com/koamishin/koakademy-mobile/releases/tag/v0.5.2)

            ---

            ## Bug Fixes
            - fix(auth): normalize trailing slashes on deep links

            **Full Changelog**: https://github.com/koamishin/koakademy-mobile/compare/v0.5.1...v0.5.2
        """.trimIndent()

        val parsed = parseReleaseNotesMarkdown(raw)
        assertEquals(2, parsed.sections.size)
        assertEquals("What's New", parsed.sections[0].heading)
        assertEquals(2, parsed.sections[0].items.size)
        assertEquals("Visual Room Timetable: Added weekly grid & list views", parsed.sections[0].items[0].text)
        assertEquals("Synced with KoAkademy Mobile v0.5.2", parsed.sections[0].items[1].text)
        assertEquals("Bug Fixes", parsed.sections[1].heading)
        assertEquals("Normalize trailing slashes on deep links", parsed.sections[1].items[0].text)
        assertEquals("Fix", parsed.sections[1].items[0].badge)
        assertEquals(
            "https://github.com/koamishin/koakademy-mobile/compare/v0.5.1...v0.5.2",
            parsed.fullChangelogUrl,
        )
    }

    @Test
    fun extractsApkFileNameAndSanitizesDownloadFileName() {
        val json = """{"tag_name":"v0.6.0","draft":false,"prerelease":false,"html_url":"https://github.com/o/r/releases/tag/v0.6.0","body":"Notes",
            "assets":[{"name":"DCCP Hub v0.6.0 (release).apk","browser_download_url":"https://x/dccp.apk","size":4096}]}"""
        val info = assertNotNull(parseLatestRelease(json, "dccp/hub"))
        assertEquals("DCCP Hub v0.6.0 (release).apk", info.apkFileName)
        assertEquals("DCCP-Hub-v0.6.0-release.apk", suggestedDownloadFileName(info))

        val fallback = AppUpdateInfo(
            tag = "v0.6.1",
            versionName = "0.6.1",
            apkUrl = "https://x/app.apk",
            sizeBytes = 1024L,
            notes = "",
            pageUrl = "",
            apkFileName = "",
        )
        assertEquals("KoAkademy-v0.6.1.apk", suggestedDownloadFileName(fallback))

        val traversal = fallback.copy(apkFileName = "../../weird folder/app release")
        assertEquals("app-release.apk", suggestedDownloadFileName(traversal))
    }

    @Test
    fun detectsExplicitMigrationMarkersAndSuppressesWhenAlreadyOnTargetPackage() {
        val notes = """
            <!-- koakademy-migration: package_id new=ph.edu.dccp.mobile -->
            ## What's New
            - Switched to official campus package ID
        """.trimIndent()

        val hintForOldApp = assertNotNull(detectReleaseMigrationHint(notes, currentPackageId = "ph.edu.dccp.hub"))
        assertEquals(UpdateMigrationKind.PackageIdChange, hintForOldApp.kind)
        assertEquals("ph.edu.dccp.mobile", hintForOldApp.newPackageId)
        assertTrue(hintForOldApp.summary.contains("ph.edu.dccp.mobile"))

        // Already migrated users shouldn't see an unnecessary migration warning.
        assertNull(detectReleaseMigrationHint(notes, currentPackageId = "ph.edu.dccp.mobile"))
        assertNull(detectReleaseMigrationHint(notes, currentPackageId = "PH.EDU.DCCP.MOBILE"))

        // And the HTML marker stays invisible in What's New bullets.
        val parsed = parseReleaseNotesMarkdown(notes)
        assertEquals(1, parsed.sections.size)
        assertEquals(1, parsed.sections[0].items.size)
        assertEquals("Switched to official campus package ID", parsed.sections[0].items[0].text)

        val signingHint = assertNotNull(
            detectReleaseMigrationHint("<!-- koakademy-migration: signing_key -->\n- New release keystore"),
        )
        assertEquals(UpdateMigrationKind.SigningKeyChange, signingHint.kind)

        val cleanHint = assertNotNull(
            detectReleaseMigrationHint("<!-- koakademy-migration: clean_reinstall -->\n- Major upgrade"),
        )
        assertEquals(UpdateMigrationKind.CleanReinstall, cleanHint.kind)
    }

    @Test
    fun detectsNaturalLanguageMigrationHintsAndIgnoresNormalReleases() {
        val pkgHint = assertNotNull(
            detectReleaseMigrationHint("This update uses a new package ID so install alongside the old app."),
        )
        assertEquals(UpdateMigrationKind.PackageIdChange, pkgHint.kind)

        val keyHint = assertNotNull(
            detectReleaseMigrationHint("Note: Signed with a different signing key for production releases."),
        )
        assertEquals(UpdateMigrationKind.SigningKeyChange, keyHint.kind)

        val reinstallHint = assertNotNull(
            detectReleaseMigrationHint("Clean reinstall required for older beta installs."),
        )
        assertEquals(UpdateMigrationKind.CleanReinstall, reinstallHint.kind)

        assertNull(
            detectReleaseMigrationHint("## What's New\n- Faster timetable loading\n- Updated grade badges"),
        )
    }
}

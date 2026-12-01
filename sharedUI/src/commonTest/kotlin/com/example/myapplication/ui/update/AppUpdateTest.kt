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
}

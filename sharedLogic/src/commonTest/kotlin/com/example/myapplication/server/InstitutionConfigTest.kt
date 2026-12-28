package com.example.myapplication.server

import com.example.myapplication.auth.InMemoryAppPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InstitutionConfigTest {

    @Test
    fun normalizeServerUrlHandlesProductionAndLocalHosts() {
        assertEquals("https://portal.stjude.edu.ph", normalizeServerUrl("portal.stjude.edu.ph/"))
        assertEquals("https://portal.stjude.edu.ph", normalizeServerUrl("  https://portal.stjude.edu.ph/// "))
        assertEquals("http://localhost:8000", normalizeServerUrl("localhost:8000"))
        assertEquals("http://10.0.2.2:8000", normalizeServerUrl("10.0.2.2:8000/"))
        assertEquals("http://127.0.0.1:8000", normalizeServerUrl("http://127.0.0.1:8000"))
        assertNull(normalizeServerUrl("http://portal.stjude.edu.ph"))
        assertFalse(isSecureOrLocalUrl("http://portal.stjude.edu.ph/api/v1/auth/login"))
        assertTrue(isSecureOrLocalUrl("https://portal.stjude.edu.ph/api/v1/auth/login"))
        assertTrue(isSecureOrLocalUrl("http://10.0.2.2:8000/api/v1/auth/login"))
        assertNull(normalizeServerUrl(""))
        assertNull(normalizeServerUrl("ftp://invalid.example.com"))
        assertNull(normalizeServerUrl("bad host with spaces"))

        assertTrue(isLocalNetworkUrl("http://10.0.2.2:8000"))
        assertTrue(isLocalNetworkUrl("10.0.2.2:8000"))
        assertTrue(isLocalNetworkUrl("koakademy://connect?server=http://10.0.2.2:8000"))
        assertTrue(isLocalNetworkUrl("https://192.168.1.50:8443"))
        assertTrue(isLocalNetworkUrl("https://172.16.4.20"))
        assertTrue(isLocalNetworkUrl("https://campus.local"))
        assertFalse(isLocalNetworkUrl("https://portal.stjude.edu.ph"))
        assertFalse(isLocalNetworkUrl("https://172.32.0.1"))
    }

    @Test
    fun parseConnectDeepLinkDecodesQrPayloads() {
        assertEquals(
            "https://portal.stjude.edu.ph",
            parseConnectDeepLink("koakademy://connect?server=https%3A%2F%2Fportal.stjude.edu.ph"),
        )
        assertEquals(
            "https://my.northbridge.edu.ph",
            parseConnectDeepLink("koakademy://connect?url=my.northbridge.edu.ph/"),
        )
        assertNull(parseConnectDeepLink("https://evil.example.com?server=x"))
        assertNull(parseConnectDeepLink("koakademy://connect"))
    }

    @Test
    fun parseInstitutionManifestSupportsExtendedMobileConfigAndLaravelSettingsFallback() {
        val mobileConfigJson = """
            {
              "api_version": 2,
              "server_version": "1.4.0",
              "min_mobile_version": "1.0.0",
              "institution": {
                "name": "St. Jude College",
                "short_name": "SJC",
                "primary_color": "#1B6B4A",
                "support_email": "registrar@stjude.edu.ph",
                "support_phone": "+63284440100",
                "currency": "PHP"
              },
              "capabilities": ["auth.sanctum", "auth.passkeys", "module.library"]
            }
        """.trimIndent()

        val extended = parseInstitutionManifestJson("https://portal.stjude.edu.ph", mobileConfigJson)
        assertEquals("St. Jude College", extended.name)
        assertEquals("SJC", extended.shortCode)
        assertEquals("#1B6B4A", extended.primaryColorHex)
        assertEquals("registrar@stjude.edu.ph", extended.supportEmail)
        assertEquals("1.4.0", extended.serverVersion)
        assertEquals(2, extended.apiVersion)
        assertTrue("auth.passkeys" in extended.capabilities)
        assertFalse("student.finance" in extended.capabilities)

        val laravelSettingsJson = """
            {
              "message": "Public website settings retrieved successfully",
              "data": {
                "site_name": "KoAkademy University",
                "school_portal_title": "Northbridge Institute",
                "theme_color": "#1D5FA7",
                "currency": "USD",
                "support_email": "help@northbridge.edu",
                "support_phone": "+15550100",
                "library_module_enabled": true,
                "enable_clearance_check": true,
                "online_enrollment_enabled": false
              }
            }
        """.trimIndent()

        val fallback = parseInstitutionManifestJson("my.northbridge.edu", laravelSettingsJson)
        assertEquals("Northbridge Institute", fallback.name)
        assertEquals("NI", fallback.shortCode)
        assertEquals("#1D5FA7", fallback.primaryColorHex)
        assertEquals("$", fallback.currencySymbol)
        assertTrue("module.library" in fallback.capabilities)
        assertTrue("module.clearance" in fallback.capabilities)
        assertFalse("module.enrollment" in fallback.capabilities)
    }

    @Test
    fun versionCompatibilityHslAndShortCodesWork() {
        assertTrue(isMobileVersionCompatible("1.0.0", "1.0.0"))
        assertTrue(isMobileVersionCompatible("1.2.0", "1.1.5"))
        assertFalse(isMobileVersionCompatible("1.0.0", "1.2.0"))

        val hsl = parseHexColorToHsl("#1B6B4A")
        assertNotNull(hsl)
        assertTrue(hsl.first in 140f..170f)
        assertTrue(hsl.second > 0.4f)
        assertNull(parseHexColorToHsl("not-a-hex"))

        assertEquals("K", deriveShortCode("KoAkademy"))
        assertEquals("SJC", deriveShortCode("St. Jude College"))
    }

    @Test
    fun launcherIconVariantMatchesInstitutionHue() {
        assertEquals(LauncherIconVariant.Terracotta, matchLauncherIconVariant("#9C4128"))
        assertEquals(LauncherIconVariant.Emerald, matchLauncherIconVariant("#1B6B4A"))
        assertEquals(LauncherIconVariant.Cobalt, matchLauncherIconVariant("#1D5FA7"))
        assertEquals(LauncherIconVariant.Plum, matchLauncherIconVariant("#6D3B8E"))
        assertEquals(LauncherIconVariant.Amber, matchLauncherIconVariant("#C87A14"))
        assertEquals(LauncherIconVariant.Terracotta, matchLauncherIconVariant("#808080"))
        assertEquals(LauncherIconVariant.Terracotta, matchLauncherIconVariant("invalid"))
        assertEquals(LauncherIconVariant.Terracotta, matchLauncherIconVariant(null))
    }

    @Test
    fun resolvesAssetUrlsAndExtractsHtmlServerIcons() {
        assertEquals(
            "https://portal.dccp.edu.ph/storage/logo.png",
            resolveAssetUrl("https://portal.dccp.edu.ph", "/storage/logo.png"),
        )
        assertEquals(
            "https://r2.dccp.edu.ph/icon.png",
            resolveAssetUrl("https://portal.dccp.edu.ph", "//r2.dccp.edu.ph/icon.png"),
        )
        assertNull(resolveAssetUrl("https://portal.dccp.edu.ph", "data:image/png;base64,AAA"))

        val dccpLikeHtml = """
            <!doctype html>
            <html>
            <head>
                <link rel="icon" href="https://r2.dccp.edu.ph/branding/favicon.png">
                <link rel="apple-touch-icon" href="https://r2.dccp.edu.ph/branding/apple-touch.png">
                <meta property="og:image" content="https://r2.dccp.edu.ph/og_image.png">
            </head>
            </html>
        """.trimIndent()
        assertEquals(
            "https://r2.dccp.edu.ph/branding/apple-touch.png",
            extractIconUrlFromHtml("https://portal.dccp.edu.ph", dccpLikeHtml),
        )

        val fallbackIconHtml = """
            <html><head>
              <link href='/branding/seal.svg' rel='icon'>
              <link rel="shortcut icon" href="/branding/seal.png">
            </head></html>
        """.trimIndent()
        assertEquals(
            "https://school.edu/branding/seal.png",
            extractIconUrlFromHtml("https://school.edu", fallbackIconHtml),
        )

        val manifestWithLogo = """
            {
              "api_version": 1,
              "institution": {
                "name": "DCCP Baguio",
                "icon_url": "/branding/crest.png"
              }
            }
        """.trimIndent()
        val parsed = parseInstitutionManifestJson("https://portal.dccp.edu.ph", manifestWithLogo)
        assertEquals("https://portal.dccp.edu.ph/branding/crest.png", parsed.iconUrl)
        assertNull(parsed.primaryColorHex)
    }

    @Test
    fun preferencesPersistTier1AndWhiteLabelLocksTier2() {
        val prefs = InMemoryAppPreferences()
        val preset = InstitutionDirectory.sampleInstitutions.first { it.name == "St. Jude College" }
            .copy(
                iconUrl = "https://portal.stjude.edu.ph/logo.png",
                serverVersion = "1.32.0",
                apiVersion = 2,
            )
        prefs.saveInstitutionConfig(preset)

        val restored = prefs.loadInstitutionConfig()
        assertEquals("St. Jude College", restored.name)
        assertEquals("https://portal.stjude.edu.ph", restored.serverUrl)
        assertEquals("#1B6B4A", restored.primaryColorHex)
        assertEquals("https://portal.stjude.edu.ph/logo.png", restored.iconUrl)
        assertEquals("registrar@stjude.edu.ph", restored.supportEmail)
        assertEquals("1.32.0", restored.serverVersion)
        assertEquals(2, restored.apiVersion)

        val whiteLabel = WhiteLabelBrand(
            appName = "Locked Campus Portal",
            shortCode = "LCP",
            lockedServerUrl = "https://locked.campus.edu.ph",
            defaultPrimaryHex = "#245588",
            supportEmail = "help@locked.campus.edu.ph",
        )
        assertTrue(whiteLabel.isLocked)
        val lockedResolved = prefs.loadInstitutionConfig(whiteLabel)
        assertEquals("Locked Campus Portal", lockedResolved.name)
        assertEquals("https://locked.campus.edu.ph", lockedResolved.serverUrl)
        assertEquals("#245588", lockedResolved.primaryColorHex)
        assertFalse(lockedResolved.isDemo)
    }

    @Test
    fun appLinksCapabilitiesAndNtfyUrlWork() {
        assertEquals(
            "https://portal.stjude.edu.ph",
            normalizeServerUrl("koakademy://connect?server=https://portal.stjude.edu.ph"),
        )
        assertEquals(
            "https://portal.dccp.edu.ph",
            parseConnectDeepLink("https://portal.dccp.edu.ph/mobile/connect"),
        )
        assertEquals(
            "https://custom.school.edu.ph",
            parseConnectDeepLink("https://portal.stjude.edu.ph/mobile/connect?server=https://custom.school.edu.ph"),
        )

        val olderCampus = InstitutionDirectory.defaultPreview().copy(
            capabilities = setOf(KoCapabilities.AUTH_SANCTUM, KoCapabilities.STUDENT_SCHEDULE),
        )
        assertTrue(olderCampus.supports(KoCapabilities.STUDENT_SCHEDULE))
        assertFalse(olderCampus.supports(KoCapabilities.STUDENT_FINANCE))
        assertFalse(olderCampus.supports(KoCapabilities.AUTH_PASSKEYS))

        assertEquals(
            "https://ntfy.myschool.edu.ph/koakademy-2024-00123/json?poll=1&since=30m",
            buildNtfyPollUrl("ntfy.myschool.edu.ph/", "/koakademy-2024-00123/"),
        )
        assertNull(buildNtfyPollUrl("", "topic"))
        assertNull(buildNtfyPollUrl("https://ntfy.myschool.edu.ph", "invalid/topic"))
    }
}

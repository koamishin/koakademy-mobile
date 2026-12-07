package com.example.myapplication.auth

import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthMethodsTest {

    @Test
    fun customSchemeMagicLinkCarriesTokenAndServer() {
        val target = parseMagicLinkDeepLink(
            "koakademy://auth/magic?token=abc123&server=https%3A%2F%2Fportal.stjude.edu.ph",
        )
        assertEquals("abc123", target?.token)
        assertEquals("https://portal.stjude.edu.ph", target?.serverUrl)
    }

    @Test
    fun httpsAppLinkInfersServerFromOrigin() {
        val target = parseMagicLinkDeepLink("https://portal.stjude.edu.ph/mobile/magic-link?token=t%2B1")
        assertEquals("t+1", target?.token)
        assertEquals("https://portal.stjude.edu.ph", target?.serverUrl)
    }

    @Test
    fun magicLinkRejectsMissingTokenAndForeignLinks() {
        assertNull(parseMagicLinkDeepLink("koakademy://auth/magic"))
        assertNull(parseMagicLinkDeepLink("koakademy://auth/magic?token="))
        assertNull(parseMagicLinkDeepLink("koakademy://connect?server=portal.stjude.edu.ph"))
        assertNull(parseMagicLinkDeepLink("https://evil.example/other?token=abc"))
    }

    @Test
    fun socialCallbackDeepLinksParseCustomAndHttpsSchemes() {
        val custom = parseSocialCallbackDeepLink(
            "koakademy://auth/social?code=xyz789&server=https%3A%2F%2Fportal.stjude.edu.ph",
        )
        assertEquals("xyz789", custom?.code)
        assertEquals("https://portal.stjude.edu.ph", custom?.serverUrl)

        val https = parseSocialCallbackDeepLink("https://portal.stjude.edu.ph/mobile/social-callback?code=c1")
        assertEquals("c1", https?.code)
        assertEquals("https://portal.stjude.edu.ph", https?.serverUrl)
        assertNull(https?.error)

        val err = parseSocialCallbackDeepLink(
            "koakademy://auth/social?error=Account%20not%20found&provider=google&server=https%3A%2F%2Fportal.stjude.edu.ph",
        )
        assertEquals("", err?.code)
        assertEquals("Account not found", err?.error)
        assertEquals("google", err?.provider)
        assertEquals("https://portal.stjude.edu.ph", err?.serverUrl)

        assertNull(parseSocialCallbackDeepLink("koakademy://auth/social"))
        assertNull(parseSocialCallbackDeepLink("koakademy://auth/social?provider=google"))
        assertNull(parseSocialCallbackDeepLink("koakademy://auth/magic?token=abc"))

        val withFragmentAndTokenAlias = parseSocialCallbackDeepLink(
            "KOAKADEMY://AUTH/SOCIAL?token=legacy_code&provider=GitHub&server=https%3A%2F%2Fportal.stjude.edu.ph%2F#done",
        )
        assertEquals("legacy_code", withFragmentAndTokenAlias?.code)
        assertEquals("github", withFragmentAndTokenAlias?.provider)
        assertEquals("https://portal.stjude.edu.ph", withFragmentAndTokenAlias?.serverUrl)
    }

    @Test
    fun webSocialProvidersDeduplicateNativeGoogle() {
        // Default: self-hosted schools without explicit Android SHA-1 opt-in route Google through Custom Tabs
        val defaultSelfHosted = AuthMethods(
            googleClientId = "123.apps.googleusercontent.com",
            socialProviders = listOf(
                SocialProvider("google", "Google", "https://portal.stjude.edu.ph/auth/google/redirect?mobile=1"),
                SocialProvider("github", "GitHub"),
                SocialProvider("linkedin", "LinkedIn"),
            ),
        )
        assertFalse(defaultSelfHosted.google)
        assertTrue(defaultSelfHosted.hasAlternatives)
        assertEquals(listOf("google", "github", "linkedin"), defaultSelfHosted.webSocialProviders.map { it.key })

        // Opted-in native Google Credential Manager deduplicates Google from webSocialProviders while keeping fallback
        val nativeEnabled = defaultSelfHosted.copy(googleNativeEnabled = true)
        assertTrue(nativeEnabled.google)
        assertTrue(nativeEnabled.hasAlternatives)
        assertEquals("google", nativeEnabled.googleProvider?.key)
        assertEquals(listOf("github", "linkedin"), nativeEnabled.webSocialProviders.map { it.key })

        val onlyGithub = AuthMethods(socialProviders = listOf(SocialProvider("github", "GitHub")))
        assertFalse(onlyGithub.google)
        assertNull(onlyGithub.googleProvider)
        assertTrue(onlyGithub.hasAlternatives)
        assertEquals(listOf("github"), onlyGithub.webSocialProviders.map { it.key })
    }

    @Test
    fun serverUrlsMatchCampusToleratesSchemeDifferencesBehindProxies() {
        assertTrue(serverUrlsMatchCampus(null, "https://portal.stjude.edu.ph"))
        assertTrue(serverUrlsMatchCampus("https://portal.stjude.edu.ph/", "https://portal.stjude.edu.ph"))
        assertTrue(serverUrlsMatchCampus("http://portal.stjude.edu.ph", "https://portal.stjude.edu.ph"))
        assertFalse(serverUrlsMatchCampus("https://other.school.edu", "https://portal.stjude.edu.ph"))
        assertFalse(serverUrlsMatchCampus("https://portal.stjude.edu.ph:8443", "https://portal.stjude.edu.ph"))
        assertFalse(serverUrlsMatchCampus("https://evilportal.stjude.edu.ph", "https://portal.stjude.edu.ph"))
        assertFalse(serverUrlsMatchCampus("https://portal.stjude.edu.ph.evil.com", "https://portal.stjude.edu.ph"))
        assertFalse(serverUrlsMatchCampus("https://portal.stjude.edu.ph@evil.com", "https://portal.stjude.edu.ph"))
        assertFalse(serverUrlsMatchCampus("javascript://portal.stjude.edu.ph", "https://portal.stjude.edu.ph"))
    }

    @Test
    fun advertisedMethodsFollowCapabilities() {
        val plain = InstitutionDirectory.defaultPreview().advertisedAuthMethods()
        assertFalse(plain.hasAlternatives)

        val rich = InstitutionDirectory.defaultPreview().copy(
            capabilities = setOf(
                KoCapabilities.AUTH_SANCTUM,
                KoCapabilities.AUTH_PASSKEYS,
                KoCapabilities.AUTH_MAGIC_LINK,
                KoCapabilities.AUTH_PASSWORD_RESET,
            ),
        ).advertisedAuthMethods()
        assertTrue(rich.passkeys && rich.magicLink && rich.passwordReset)
        assertFalse(rich.google)
    }

    @Test
    fun newPasswordValidation() {
        assertEquals("Use at least 8 characters", validateNewPassword("short", "short"))
        assertEquals("Passwords don't match", validateNewPassword("longenough", "different1"))
        assertNull(validateNewPassword("longenough", "longenough"))
        assertTrue(isValidEmail("a@b.co"))
        assertFalse(isValidEmail("nope"))
    }
}

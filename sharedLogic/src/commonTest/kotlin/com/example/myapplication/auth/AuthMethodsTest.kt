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

package com.example.myapplication.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KoMfaApiParserTest {

    @Test
    fun parsesFullMfaStatusPayload() {
        val json = """
            {
              "data": {
                "security_two_factor_enabled": true,
                "requires_two_factor_challenge": true,
                "has_password": true,
                "authenticator_app": {
                  "enabled": true,
                  "recovery_codes_count": 8
                },
                "email_authentication": {
                  "enabled": true,
                  "email": "ada.santos@koakademy.edu"
                },
                "passkeys": {
                  "supported": true,
                  "count": 2
                },
                "configured_methods_count": 3
              }
            }
        """.trimIndent()

        val status = parseMfaStatus(json)
        assertNotNull(status)
        assertTrue(status.securityTwoFactorEnabled)
        assertTrue(status.requiresTwoFactorChallenge)
        assertTrue(status.hasPassword)
        assertTrue(status.authenticatorAppEnabled)
        assertEquals(8, status.recoveryCodesCount)
        assertTrue(status.emailAuthEnabled)
        assertEquals("ada.santos@koakademy.edu", status.emailAddress)
        assertTrue(status.passkeysSupported)
        assertEquals(2, status.passkeysCount)
        assertEquals(3, status.configuredMethodsCount)
        assertTrue(status.hasAnyMethodConfigured)
    }

    @Test
    fun parsesAppSetupPayloadAndRejectsIncompleteSetup() {
        val json = """
            {
              "data": {
                "setup_id": "abc123setup",
                "secret": "JBSWY3DPEHPK3PXP",
                "otpauth_uri": "otpauth://totp/KoAkademy:ada@school.edu?secret=JBSWY3DPEHPK3PXP",
                "qr_code": "data:image/png;base64,iVBORw0KGgo=",
                "expires_at": "2026-12-02T22:30:00Z"
              }
            }
        """.trimIndent()

        val setup = parseMfaAppSetup(json)
        assertNotNull(setup)
        assertEquals("abc123setup", setup.setupId)
        assertEquals("JBSWY3DPEHPK3PXP", setup.secret)
        assertTrue(setup.otpauthUri.startsWith("otpauth://totp/"))
        assertEquals("data:image/png;base64,iVBORw0KGgo=", setup.qrCodeDataUri)

        assertNull(parseMfaAppSetup("""{"data":{"setup_id":"only-id"}}"""))
    }

    @Test
    fun parsesMfaActionOutcomeWithRecoveryCodes() {
        val json = """
            {
              "message": "Authenticator app enabled. Save your recovery codes now.",
              "recovery_codes": ["ABCD-1234", "EFGH-5678"],
              "data": {
                "security_two_factor_enabled": true,
                "requires_two_factor_challenge": true,
                "has_password": false,
                "authenticator_app": { "enabled": true, "recovery_codes_count": 2 },
                "email_authentication": { "enabled": false, "email": "ada@school.edu" },
                "passkeys": { "supported": true, "count": 0 },
                "configured_methods_count": 1
              }
            }
        """.trimIndent()

        val outcome = parseMfaActionOutcome(json, "Fallback")
        assertNotNull(outcome)
        assertEquals("Authenticator app enabled. Save your recovery codes now.", outcome.message)
        assertEquals(listOf("ABCD-1234", "EFGH-5678"), outcome.recoveryCodes)
        assertFalse(outcome.status.hasPassword)
        assertTrue(outcome.status.authenticatorAppEnabled)
        assertEquals(2, outcome.status.recoveryCodesCount)
    }
}

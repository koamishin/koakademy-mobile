package com.example.myapplication.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KoPasskeyApiParserTest {

    @Test
    fun parsesAuthMethodsWithPasskeyAppVerificationAndRpId() {
        val body = """
            {
              "data": {
                "password_reset": true,
                "magic_link": false,
                "email_otp": false,
                "passkeys": true,
                "passkey_rp_id": "portal.dccp.edu.ph",
                "passkey_app_verified": true,
                "social": {
                  "google": null,
                  "providers": []
                }
              }
            }
        """.trimIndent()

        val methods = parseAuthMethods(body)
        assertNotNull(methods)
        assertTrue(methods.passkeys)
        assertEquals(true, methods.passkeyAppVerified)
        assertEquals("portal.dccp.edu.ph", methods.passkeyRpId)
    }

    @Test
    fun parsesUnverifiedWhiteLabelAppFlagInMfaStatus() {
        val body = """
            {
              "data": {
                "security_two_factor_enabled": true,
                "requires_two_factor_challenge": true,
                "has_password": true,
                "authenticator_app": { "enabled": false, "recovery_codes_count": 0 },
                "email_authentication": { "enabled": false, "email": "student@dccp.edu.ph" },
                "passkeys": {
                  "supported": true,
                  "count": 2,
                  "rp_id": "portal.dccp.edu.ph",
                  "app_verified": false
                },
                "configured_methods_count": 1
              }
            }
        """.trimIndent()

        val status = parseMfaStatus(body)
        assertNotNull(status)
        assertTrue(status.passkeysSupported)
        assertEquals(2, status.passkeysCount)
        assertEquals(false, status.passkeyAppVerified)
        assertEquals("portal.dccp.edu.ph", status.passkeyRpId)
        assertTrue(status.hasAnyMethodConfigured)
    }

    @Test
    fun parsesTwoFactorPasskeyChallengeFromLogin202Response() {
        val response = ApiHttpResponse(
            code = 202,
            body = """
                {
                  "message": "Additional authentication is required.",
                  "data": {
                    "challenge_id": "${"a".repeat(64)}",
                    "methods": ["authenticator", "passkey"],
                    "email_code_sent": false,
                    "expires_at": "2026-12-28T22:00:00+08:00"
                  }
                }
            """.trimIndent(),
        )

        val result = toLoginResult(response, "https://portal.dccp.edu.ph", "student@dccp.edu.ph")
        val twoFactor = assertIs<KoLoginResult.TwoFactorRequired>(result)
        assertEquals(listOf("authenticator", "passkey"), twoFactor.methods)
        assertFalse(twoFactor.emailCodeSent)
        assertEquals("a".repeat(64), twoFactor.challengeId)
    }
}

package com.example.myapplication.auth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PasskeyDiagnosticsTest {

    @Test
    fun formatsRawSha256BytesIntoUppercaseColonSeparatedFingerprint() {
        val bytes = byteArrayOf(
            0x5A, 0x55, 0x5B, 0x44, 0x80.toByte(), 0x07, 0x3A, 0x4E,
            0x68, 0x89.toByte(), 0x03, 0x8D.toByte(), 0xD5.toByte(), 0xFC.toByte(), 0x85.toByte(), 0x98.toByte(),
            0x1A, 0x27, 0x0D, 0xE1.toByte(), 0x6A, 0xC4.toByte(), 0x46, 0xC0.toByte(),
            0x4F, 0x12, 0xFA.toByte(), 0xBB.toByte(), 0x96.toByte(), 0xF8.toByte(), 0x3B, 0x84.toByte(),
        )
        assertEquals(
            "5A:55:5B:44:80:07:3A:4E:68:89:03:8D:D5:FC:85:98:1A:27:0D:E1:6A:C4:46:C0:4F:12:FA:BB:96:F8:3B:84",
            formatSha256Fingerprint(bytes),
        )
    }

    @Test
    fun normalizesLowercaseUncolonizedAndRejectsInvalidFingerprints() {
        val raw = "9f7cc83ddda444748cb34fbb2369919c6f2b4868b386968522cf7e3530d76e2b"
        assertEquals(
            "9F:7C:C8:3D:DD:A4:44:74:8C:B3:4F:BB:23:69:91:9C:6F:2B:48:68:B3:86:96:85:22:CF:7E:35:30:D7:6E:2B",
            normalizeSha256Fingerprint(raw),
        )
        assertNull(normalizeSha256Fingerprint("not-a-valid-sha256"))
        assertNull(normalizeSha256Fingerprint("AA:BB:CC"))
    }

    @Test
    fun buildsValidAssetLinksSnippetForWhiteLabelApp() {
        val snippet = buildAssetLinksSnippet(
            packageName = "edu.dccp.hub",
            sha256 = "9f7cc83ddda444748cb34fbb2369919c6f2b4868b386968522cf7e3530d76e2b",
        )
        assertTrue(snippet.contains("\"package_name\": \"edu.dccp.hub\""))
        assertTrue(snippet.contains("delegate_permission/common.get_login_creds"))
        assertTrue(snippet.contains("9F:7C:C8:3D:DD:A4:44:74:8C:B3:4F:BB:23:69:91:9C:6F:2B:48:68:B3:86:96:85:22:CF:7E:35:30:D7:6E:2B"))
    }

    @Test
    fun classifiesAssetLinksHttpsAndAlreadyRegisteredErrorsClearly() {
        val assetLinksMsg = classifyPasskeyError(
            rawMessage = "The incoming request cannot be validated",
            domErrorType = "androidx.credentials.TYPE_NOT_ALLOWED_ERROR",
            isCreate = true,
            appPackage = "edu.dccp.hub",
            appSha256 = "9F:7C:C8:3D:DD:A4",
        )
        assertTrue(assetLinksMsg.contains("edu.dccp.hub"))
        assertTrue(assetLinksMsg.contains("assetlinks.json"))

        val httpsMsg = classifyPasskeyError(
            rawMessage = "Request requires HTTPS secure context",
            isCreate = false,
        )
        assertTrue(httpsMsg.contains("HTTPS"))

        val dupMsg = classifyPasskeyError(
            rawMessage = "Credential already exists",
            domErrorType = "InvalidStateError",
            isCreate = true,
        )
        assertTrue(dupMsg.contains("already saved"))
    }
}

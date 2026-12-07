package com.example.myapplication.ui

import com.sun.net.httpserver.HttpServer
import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MobileSecurityHardeningTest {

    @Test
    fun generatePkcePairProducesValidRfc7636S256Challenge() {
        val pairA = generatePkcePair()
        val pairB = generatePkcePair()

        assertTrue(pairA.codeVerifier.length in 43..128)
        assertTrue(pairA.codeChallenge.matches(Regex("^[A-Za-z0-9\\-_]{43,128}$")))
        assertNotEquals(pairA.codeVerifier, pairB.codeVerifier)

        val expectedChallenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
            MessageDigest.getInstance("SHA-256").digest(pairA.codeVerifier.toByteArray(Charsets.US_ASCII)),
        )
        assertEquals(expectedChallenge, pairA.codeChallenge)
    }

    @Test
    fun pendingSocialPkceStoreIsSingleUseAndServerScoped() {
        PendingSocialPkceStore.store("https://portal.school.edu/", "verifier-secret-value")
        assertNull(PendingSocialPkceStore.consume("https://other.school.edu"))

        PendingSocialPkceStore.store("https://portal.school.edu/", "verifier-secret-value")
        assertEquals("verifier-secret-value", PendingSocialPkceStore.consume("https://portal.school.edu"))
        assertNull(PendingSocialPkceStore.consume("https://portal.school.edu"))
    }

    @Test
    fun generateAuthNonceReturnsHighEntropyUniqueValues() {
        val a = generateAuthNonce()
        val b = generateAuthNonce()
        assertTrue(a.length >= 32)
        assertNotEquals(a, b)
    }

    @Test
    fun executeApiRequestBlocksNonLocalInsecureHttp() {
        val response = executeApiRequest(
            endpoint = "http://portal.example.edu/api/v1/auth/login",
            method = "POST",
            bearerToken = "should-never-be-sent-in-cleartext",
        )
        assertEquals(-1, response.code)
        assertEquals("SecurityException", response.exceptionClass)
    }

    @Test
    fun executeApiRequestRefusesCrossOriginRedirectsAndStripsAuthOffApiPaths() {
        var loginAuthHeader: String? = "UNSET"
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            when (exchange.requestURI.path) {
                "/api/v1/cross-origin" -> {
                    exchange.responseHeaders.add("Location", "https://evil.example.com/steal")
                    exchange.sendResponseHeaders(302, -1)
                    exchange.close()
                }
                "/api/v1/expired" -> {
                    exchange.responseHeaders.add("Location", "/login")
                    exchange.sendResponseHeaders(302, -1)
                    exchange.close()
                }
                "/login" -> {
                    loginAuthHeader = exchange.requestHeaders.getFirst("Authorization")
                    val body = "<html><title>Login</title></html>".toByteArray()
                    exchange.responseHeaders.add("Content-Type", "text/html")
                    exchange.sendResponseHeaders(200, body.size.toLong())
                    exchange.responseBody.use { it.write(body) }
                }
            }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val cross = executeApiRequest(
                endpoint = "$base/api/v1/cross-origin",
                method = "GET",
                bearerToken = "super-secret-token",
            )
            assertEquals(302, cross.code)

            val expired = executeApiRequest(
                endpoint = "$base/api/v1/expired",
                method = "GET",
                bearerToken = "super-secret-token",
            )
            assertEquals(200, expired.code)
            assertNull(loginAuthHeader)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun multipartUploadAndBinaryDownloadBlockInsecureNonLocalHttp() {
        val upload = executeMultiFileMultipartApiRequest(
            endpoint = "http://portal.example.edu/api/v1/student/documents",
            bearerToken = "secret-upload-token",
        )
        assertEquals(-1, upload.code)
        assertEquals("SecurityException", upload.exceptionClass)

        val download = executeBinaryGetRequest(
            endpoint = "http://portal.example.edu/api/v1/student/finance/assessment/download",
            bearerToken = "secret-download-token",
        )
        assertEquals(-1, download.code)
        assertEquals("SecurityException", download.errorResponse?.exceptionClass)
    }

    @Test
    fun binaryDownloadStripsBearerTokenOnCrossOriginPresignedRedirect() {
        var originAuthHeader: String? = null
        var storageAuthHeader: String? = "UNSET"
        val pdfBytes = "%PDF-1.4\nSigned Assessment".toByteArray(Charsets.UTF_8)

        val storageServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        storageServer.createContext("/presigned/assessment.pdf") { exchange ->
            storageAuthHeader = exchange.requestHeaders.getFirst("Authorization")
            exchange.responseHeaders.add("Content-Type", "application/pdf")
            exchange.sendResponseHeaders(200, pdfBytes.size.toLong())
            exchange.responseBody.use { it.write(pdfBytes) }
        }
        storageServer.start()

        val apiServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        apiServer.createContext("/api/v1/student/finance/assessment/download") { exchange ->
            originAuthHeader = exchange.requestHeaders.getFirst("Authorization")
            exchange.responseHeaders.add(
                "Location",
                "http://127.0.0.1:${storageServer.address.port}/presigned/assessment.pdf?sig=abc",
            )
            exchange.sendResponseHeaders(302, -1)
            exchange.close()
        }
        apiServer.start()

        try {
            val result = executeBinaryGetRequest(
                endpoint = "http://127.0.0.1:${apiServer.address.port}/api/v1/student/finance/assessment/download",
                bearerToken = "student-bearer-secret",
            )
            assertEquals(200, result.code)
            assertEquals("Bearer student-bearer-secret", originAuthHeader)
            assertNull(storageAuthHeader)
            assertContentEquals(pdfBytes, result.bytes)
        } finally {
            apiServer.stop(0)
            storageServer.stop(0)
        }
    }

    @Test
    fun boundedStreamReadersRejectOversizedPayloads() {
        val okBytes = readBoundedBytes(ByteArrayInputStream("hello".toByteArray()), maxBytes = 10)
        assertEquals("hello", okBytes.toString(Charsets.UTF_8))

        val oversized = ByteArray(1024) { 'A'.code.toByte() }
        assertFailsWith<IOException> {
            readBoundedBytes(ByteArrayInputStream(oversized), maxBytes = 256)
        }
        assertFailsWith<IOException> {
            readBoundedUtf8(ByteArrayInputStream(oversized), maxBytes = 256)
        }
    }
}

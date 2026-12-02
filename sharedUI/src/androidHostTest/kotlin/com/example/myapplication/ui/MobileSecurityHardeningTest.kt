package com.example.myapplication.ui

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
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
}

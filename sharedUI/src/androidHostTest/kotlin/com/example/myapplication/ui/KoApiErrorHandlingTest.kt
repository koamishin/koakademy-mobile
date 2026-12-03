package com.example.myapplication.ui

import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class KoApiErrorHandlingTest {

    @BeforeTest
    fun resetDiagnostics() {
        KoErrorDiagnosticsStore.clear()
    }

    private fun withMockServer(
        handler: (path: String, headers: Map<String, String>) -> MockResponse,
        block: (baseUrl: String) -> Unit,
    ) {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val reqHeaders = exchange.requestHeaders.entries.associate { (k, v) -> k.lowercase() to v.joinToString(",") }
            val resp = handler(exchange.requestURI.path, reqHeaders)
            resp.headers.forEach { (k, v) -> exchange.responseHeaders.add(k, v) }
            val bytes = resp.body.toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(resp.code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            block("http://127.0.0.1:${server.address.port}")
        } finally {
            server.stop(0)
        }
    }

    private data class MockResponse(
        val code: Int,
        val body: String,
        val headers: Map<String, String> = mapOf("Content-Type" to "application/json"),
    )

    @Test
    fun enrichesGenericLaravel500WithEndpointRequestIdAndServerLogHint() = runBlocking {
        withMockServer(
            handler = { path, _ ->
                if (path == "/api/v1/student/portal") {
                    MockResponse(
                        code = 500,
                        body = """{"message":"An internal server error occurred."}""",
                        headers = mapOf(
                            "Content-Type" to "application/json",
                            "X-Request-Id" to "req-99421",
                        ),
                    )
                } else {
                    MockResponse(404, """{"message":"Not found"}""")
                }
            },
        ) { baseUrl ->
            val result = runBlocking {
                fetchStudentPortalFromServer(
                    serverUrl = baseUrl,
                    token = "secret-bearer-token-should-not-leak",
                    fallbackAccount = PortalAccount("2024-00123", "Ada", PortalRole.Student, "BSCS"),
                )
            }
            val failure = assertIs<KoPortalSyncResult.Failure>(result)
            val err = assertNotNull(failure.error)
            assertEquals(KoErrorCategory.ServerError, err.category)
            assertEquals(500, err.httpStatus)
            assertEquals("/api/v1/student/portal", err.endpoint)
            assertEquals("req-99421", err.requestId)
            assertTrue(err.detail.contains("/api/v1/student/portal"))
            assertTrue(err.suggestion.contains("laravel.log"))
            assertTrue(err.suggestion.contains("req-99421"))
            assertTrue(failure.message.contains("HTTP 500"))
            assertTrue(failure.message.contains("Ref req-99421"))

            val report = err.toDiagnosticReport()
            assertFalse(report.contains("secret-bearer-token-should-not-leak"))
            assertEquals(1, KoErrorDiagnosticsStore.entries.value.size)
        }
    }

    @Test
    fun promotesConcreteServerExceptionAndSqlDetailOverGeneric500Message() {
        val body = """
            {
              "message": "An internal server error occurred.",
              "error": "SQLSTATE[42S22]: Column not found: 1054 Unknown column 'hold_note'",
              "exception": "Illuminate\\Database\\QueryException",
              "file": "/var/www/koakademy/app/Http/Controllers/Api/StudentPortalController.php",
              "line": 84,
              "trace_id": "trc-551"
            }
        """.trimIndent()

        val err = buildHttpApiError(
            actionLabel = "Failed to load student portal",
            method = "GET",
            endpointUrl = "https://campus.school.edu.ph/api/v1/student/portal",
            httpStatus = 500,
            httpReason = "Internal Server Error",
            body = body,
            contentType = "application/json",
            timestamp = "Dec 2, 5:45 AM",
        )

        assertEquals(KoErrorCategory.ServerError, err.category)
        assertTrue(err.detail.contains("SQLSTATE[42S22]"))
        assertEquals(
            "QueryException in app/Http/Controllers/Api/StudentPortalController.php:84",
            err.serverException,
        )
        assertEquals("trc-551", err.requestId)
    }

    @Test
    fun extractsLaravel422ValidationFieldErrors() {
        val body = """
            {
              "message": "The given data was invalid.",
              "errors": {
                "email": ["The email has already been taken."],
                "phone": ["Must be a valid mobile number."]
              }
            }
        """.trimIndent()

        val err = buildHttpApiError(
            actionLabel = "Could not update profile",
            method = "PUT",
            endpointUrl = "https://campus.school.edu.ph/api/v1/profile/me",
            httpStatus = 422,
            body = body,
        )

        assertEquals(KoErrorCategory.Validation, err.category)
        assertEquals("The email has already been taken. (+1 more)", err.detail)
        assertEquals(2, err.validationErrors.size)
        assertTrue(err.validationErrors[1].contains("Phone"))
    }

    @Test
    fun extractsReadableTitleFromNginxHtml502GatewayPage() {
        val html = """
            <!DOCTYPE html>
            <html>
              <head><title>502 Bad Gateway</title></head>
              <body><center><h1>502 Bad Gateway</h1></center><hr><center>nginx/1.24.0</center></body>
            </html>
        """.trimIndent()

        val err = buildHttpApiError(
            actionLabel = "Failed to load student portal",
            method = "GET",
            endpointUrl = "https://campus.school.edu.ph/api/v1/student/portal",
            httpStatus = 502,
            body = html,
            contentType = "text/html",
        )

        assertEquals(KoErrorCategory.BadGateway, err.category)
        assertEquals("Bad gateway (HTTP 502)", err.headline)
        assertTrue(err.detail.contains("502 Bad Gateway"))
        assertFalse(err.rawSnippet.orEmpty().contains("<html>"))
    }

    @Test
    fun detectsHtmlLoginRedirectReturningHttp200AsUnauthorizedDecodeError() = runBlocking {
        withMockServer(
            handler = { path, _ ->
                when (path) {
                    "/api/v1/student/portal" -> MockResponse(
                        code = 302,
                        body = "",
                        headers = mapOf("Location" to "/login"),
                    )
                    "/login" -> MockResponse(
                        code = 200,
                        body = "<!DOCTYPE html><html><head><title>Login - KoAkademy</title></head><body>Sign in</body></html>",
                        headers = mapOf("Content-Type" to "text/html; charset=UTF-8"),
                    )
                    else -> MockResponse(404, "{}")
                }
            },
        ) { baseUrl ->
            val result = runBlocking {
                fetchStudentPortalFromServer(
                    serverUrl = baseUrl,
                    token = "expired-token",
                    fallbackAccount = PortalAccount("2024-00123", "Ada", PortalRole.Student, "BSCS"),
                )
            }
            val failure = assertIs<KoPortalSyncResult.Failure>(result)
            val err = assertNotNull(failure.error)
            assertTrue(failure.isUnauthorized)
            assertTrue(err.requiresReauth)
            assertEquals(KoErrorCategory.Unauthorized, err.category)
            assertEquals("/login", err.finalUrl)
            assertEquals("text/html", err.contentType)
            assertTrue(err.detail.contains("HTML login page"))
        }
    }

    @Test
    fun detectsPhpFatalErrorInsideMalformedJsonResponse() {
        val raw = "<br /><b>Fatal error</b>: Allowed memory size of 134217728 bytes exhausted in /app/Portal.php on line 12"
        val err = buildDecodeApiError(
            actionLabel = "Failed to decode admin portal",
            method = "GET",
            endpointUrl = "https://campus.school.edu.ph/api/v1/admin/portal",
            httpStatus = 200,
            body = raw,
            parseError = "Unexpected char < at 0",
            contentType = "text/html",
        )

        assertEquals(KoErrorCategory.DecodeError, err.category)
        assertTrue(err.detail.contains("Allowed memory size"))
        assertNotNull(err.serverException)
    }

    @Test
    fun adminActionNetworkFailureReturnsStructuredErrorInsteadOfHttpMinusOne() = runBlocking {
        // Reserve and immediately close a local port so connection is reliably refused.
        val closedPort = java.net.ServerSocket(0).use { it.localPort }
        val result = searchAdminUsers(
            serverUrl = "http://127.0.0.1:$closedPort",
            token = "tok",
            query = "ada",
        )
        assertTrue(result.isFailure)
        val ex = assertIs<KoApiException>(result.exceptionOrNull())
        assertEquals(KoErrorCategory.ConnectionRefused, ex.apiError.category)
        assertFalse(ex.message.orEmpty().contains("HTTP -1"))
        assertEquals("/api/v1/admin/users?q=ada&filter=all&page=1&per_page=40", ex.apiError.endpoint)
        assertEquals(1, KoErrorDiagnosticsStore.entries.value.size)
    }

    @Test
    fun sanitizesSensitiveQueryParamsAndJsonTokensInDiagnosticSnippets() {
        val safePath = sanitizeEndpointPath("https://campus.edu/api/v1/auth/magic?token=abc123&email=ada@edu&password=pw")
        assertEquals("/api/v1/auth/magic?token=[redacted]&email=ada@edu&password=[redacted]", safePath)

        val safeBody = sanitizeRawBodySnippet("""{"token":"super-secret-jwt","password":"my-password","message":"Server error"}""")
        assertNotNull(safeBody)
        assertFalse(safeBody.contains("super-secret-jwt"))
        assertFalse(safeBody.contains("my-password"))
        assertTrue(safeBody.contains("[redacted]"))
    }

    @Test
    fun serverProbe500ReturnsRichDiagnosticErrorInsteadOfBareHttpStatus() = runBlocking {
        withMockServer(
            handler = { path, _ ->
                if (path == "/api/v1/public/mobile-config" || path == "/api/v1/public/settings") {
                    MockResponse(
                        code = 500,
                        body = """{"message":"An internal server error occurred.","error":"Database connection refused"}""",
                        headers = mapOf("Content-Type" to "application/json", "X-Request-Id" to "probe-77"),
                    )
                } else {
                    MockResponse(404, "{}")
                }
            },
        ) { baseUrl ->
            val result = runBlocking { probeKoAkademyServer(baseUrl) }
            val failure = assertIs<ServerProbeResult.Failure>(result)
            val err = assertNotNull(failure.error)
            assertEquals(500, err.httpStatus)
            assertEquals("probe-77", err.requestId)
            assertTrue(err.detail.contains("Database connection refused"))
            assertTrue(failure.reason.contains("Database connection refused"))
        }
    }

    @Test
    fun ignoresBooleanErrorFlagInKoAkademy500Envelope() {
        val body = """{"error":true,"message":"An internal server error occurred.","code":"SERVER_ERROR"}"""

        val err = buildHttpApiError(
            actionLabel = "Failed to load student portal",
            method = "GET",
            endpointUrl = "https://campus.school.edu.ph/api/v1/student/portal",
            httpStatus = 500,
            httpReason = "Internal Server Error",
            body = body,
            contentType = "application/json",
        )

        assertEquals(KoErrorCategory.ServerError, err.category)
        assertFalse(err.detail.equals("true", ignoreCase = true))
        assertTrue(err.detail.contains("/api/v1/student/portal"))
        assertTrue(err.suggestion.contains("laravel.log"))
    }
}

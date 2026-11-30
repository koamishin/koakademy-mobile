package com.example.myapplication

import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.probeKoAkademyServer
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class ServerDiscoveryAndroidTest {

    private fun withMockServer(
        handler: (path: String) -> Pair<Int, String>,
        block: (baseUrl: String) -> Unit,
    ) {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val (code, body) = handler(exchange.requestURI.path)
            val bytes = body.toByteArray(Charsets.UTF_8)
            val contentType = if (body.trimStart().startsWith("<")) "text/html" else "application/json"
            exchange.responseHeaders.add("Content-Type", contentType)
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            block("http://127.0.0.1:${server.address.port}")
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun probesMobileConfigEndpointOverLiveHttp() = runBlocking {
        withMockServer(
            handler = { path ->
                if (path == "/api/v1/public/mobile-config") {
                    200 to """
                        {
                          "api_version": 1,
                          "server_version": "1.5.2",
                          "min_mobile_version": "1.0.0",
                          "institution": {
                            "name": "Cebu Tech Academy",
                            "short_name": "CTA",
                            "primary_color": "#0F6B6E",
                            "support_email": "help@cta.edu.ph",
                            "support_phone": "+63325550101"
                          },
                          "capabilities": ["auth.sanctum", "student.grades", "auth.passkeys"]
                        }
                    """.trimIndent()
                } else {
                    404 to "{}"
                }
            },
        ) { baseUrl ->
            val result = runBlocking { probeKoAkademyServer(baseUrl) }
            val success = assertIs<ServerProbeResult.Success>(result)
            assertEquals("Cebu Tech Academy", success.config.name)
            assertEquals("CTA", success.config.shortCode)
            assertEquals("#0F6B6E", success.config.primaryColorHex)
            assertTrue("auth.passkeys" in success.config.capabilities)
        }
    }

    @Test
    fun fallsBackToLaravelPublicSettingsWhenMobileConfigReturns404() = runBlocking {
        withMockServer(
            handler = { path ->
                when (path) {
                    "/api/v1/public/mobile-config" -> 404 to """{"message":"Not found"}"""
                    "/api/v1/public/settings" -> 200 to """
                        {
                          "message": "Public website settings retrieved successfully",
                          "data": {
                            "site_name": "Legacy KoAkademy Node",
                            "theme_color": "#B3472B",
                            "support_email": "admin@legacy.edu.ph",
                            "library_module_enabled": true
                          }
                        }
                    """.trimIndent()
                    else -> 404 to "{}"
                }
            },
        ) { baseUrl ->
            val result = runBlocking { probeKoAkademyServer(baseUrl) }
            val success = assertIs<ServerProbeResult.Success>(result)
            assertEquals("Legacy KoAkademy Node", success.config.name)
            assertEquals("#B3472B", success.config.primaryColorHex)
            assertTrue("module.library" in success.config.capabilities)
        }
    }

    @Test
    fun rejectsServerRequiringNewerMobileVersion() = runBlocking {
        withMockServer(
            handler = { path ->
                if (path == "/api/v1/public/mobile-config") {
                    200 to """
                        {
                          "api_version": 3,
                          "server_version": "3.0.0",
                          "min_mobile_version": "2.5.0",
                          "institution": { "name": "Future Campus" }
                        }
                    """.trimIndent()
                } else {
                    404 to "{}"
                }
            },
        ) { baseUrl ->
            val result = runBlocking { probeKoAkademyServer(baseUrl) }
            val failure = assertIs<ServerProbeResult.Failure>(result)
            assertTrue("v2.5.0+" in failure.reason)
        }
    }

    @Test
    fun discoversAppleTouchIconFromServerHtmlWhenSettingsOmitLogoAndThemeColor() = runBlocking {
        withMockServer(
            handler = { path ->
                when (path) {
                    "/api/v1/public/mobile-config" -> 404 to "{}"
                    "/api/v1/public/settings" -> 200 to """
                        {
                          "data": {
                            "site_name": "exam",
                            "theme_color": null,
                            "school_portal_title": "DCCP Portal"
                          }
                        }
                    """.trimIndent()
                    "/" -> 200 to """
                        <html><head>
                          <link rel="icon" href="/branding/small.png">
                          <link rel="apple-touch-icon" href="https://r2.dccp.edu.ph/branding/crest.png">
                        </head></html>
                    """.trimIndent()
                    else -> 404 to "{}"
                }
            },
        ) { baseUrl ->
            val result = runBlocking { probeKoAkademyServer(baseUrl) }
            val success = assertIs<ServerProbeResult.Success>(result)
            assertEquals("DCCP Portal", success.config.name)
            assertEquals("https://r2.dccp.edu.ph/branding/crest.png", success.config.iconUrl)
            assertEquals(null, success.config.primaryColorHex)
        }
    }
}

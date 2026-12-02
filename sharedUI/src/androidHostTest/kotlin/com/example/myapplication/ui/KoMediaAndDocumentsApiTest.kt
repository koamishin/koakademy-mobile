package com.example.myapplication.ui

import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class KoMediaAndDocumentsApiTest {

    @Test
    fun uploadsAndRemovesProfileAvatarOverMultipartAndDelete() = runBlocking {
        var capturedAuth = ""
        var capturedContentType = ""
        var capturedMultipartBody = ""
        var deleteCalled = false

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/api/v1/profile/avatar") { exchange ->
            capturedAuth = exchange.requestHeaders.getFirst("Authorization").orEmpty()
            capturedContentType = exchange.requestHeaders.getFirst("Content-Type").orEmpty()
            if (exchange.requestMethod == "POST") {
                capturedMultipartBody = exchange.requestBody.readBytes().toString(Charsets.UTF_8)
                val response = """
                    {
                      "message": "Profile photo updated successfully.",
                      "avatar_url": "https://campus.example.edu/storage/avatars/avatar-42.jpg",
                      "data": {
                        "user": {
                          "id": 42,
                          "name": "Ada Santos",
                          "email": "ada@school.edu",
                          "role": "student",
                          "avatar_url": "https://campus.example.edu/storage/avatars/avatar-42.jpg"
                        }
                      }
                    }
                """.trimIndent().toByteArray(Charsets.UTF_8)
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(200, response.size.toLong())
                exchange.responseBody.use { it.write(response) }
            } else if (exchange.requestMethod == "DELETE") {
                deleteCalled = true
                val response = """
                    {
                      "message": "Profile photo removed successfully.",
                      "avatar_url": null,
                      "data": {
                        "user": {
                          "id": 42,
                          "name": "Ada Santos",
                          "email": "ada@school.edu",
                          "role": "student",
                          "avatar_url": null
                        }
                      }
                    }
                """.trimIndent().toByteArray(Charsets.UTF_8)
                exchange.responseHeaders.add("Content-Type", "application/json")
                exchange.sendResponseHeaders(200, response.size.toLong())
                exchange.responseBody.use { it.write(response) }
            }
        }
        server.start()

        try {
            val baseUrl = "http://127.0.0.1:${server.address.port}"
            val fakeJpeg = "FAKE-JPEG-DATA-12345".toByteArray(Charsets.UTF_8)
            val uploadResult = uploadUserAvatar(
                serverUrl = baseUrl,
                bearerToken = "tok-avatar-1",
                file = PickedMediaFile(
                    fileName = "portrait.jpg",
                    mimeType = "image/jpeg",
                    bytes = fakeJpeg,
                ),
            )

            val uploaded = assertIs<KoApiResult.Success<UserProfileSnapshot>>(uploadResult)
            assertEquals("Bearer tok-avatar-1", capturedAuth)
            assertTrue(capturedContentType.startsWith("multipart/form-data; boundary="))
            assertTrue(capturedMultipartBody.contains("""name="avatar"; filename="portrait.jpg""""))
            assertTrue(capturedMultipartBody.contains("Content-Type: image/jpeg"))
            assertTrue(capturedMultipartBody.contains("FAKE-JPEG-DATA-12345"))
            assertEquals("https://campus.example.edu/storage/avatars/avatar-42.jpg", uploaded.value.avatarUrl)

            val deleteResult = removeUserAvatar(serverUrl = baseUrl, bearerToken = "tok-avatar-1")
            val deleted = assertIs<KoApiResult.Success<UserProfileSnapshot>>(deleteResult)
            assertTrue(deleteCalled)
            assertNull(deleted.value.avatarUrl)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun listsUploadsDeletesAndDownloadsStudentDocuments() = runBlocking {
        var capturedUploadBody = ""
        val pdfBytes = "%PDF-1.4\nKoAkademy Sample PDF".toByteArray(Charsets.UTF_8)

        val vaultJson = """
            {
              "message": "Birth Certificate (PSA) uploaded and submitted for registrar review.",
              "data": {
                "student": {
                  "id": 9,
                  "student_id": "20263001",
                  "full_name": "Ada Santos",
                  "course": "BS Computer Science",
                  "academic_year": 2
                },
                "summary": {
                  "total_slots": 2,
                  "total_required": 2,
                  "uploaded_count": 2,
                  "compliant_count": 1,
                  "verified_count": 1,
                  "physical_count": 0,
                  "waived_count": 0,
                  "pending_review_count": 1,
                  "rejected_count": 0,
                  "missing_count": 0,
                  "compliance_percent": 50,
                  "is_complete": false
                },
                "documents": [
                  {
                    "key": "picture_1x1",
                    "label": "1x1 ID Photo",
                    "short_label": "ID Photo",
                    "description": "Recent clear 1x1 photo",
                    "accepted": "JPG, PNG, or WebP up to 5 MB",
                    "required": true,
                    "image_only": true,
                    "status": "verified",
                    "is_compliant": true,
                    "has_file": true,
                    "can_delete": false,
                    "file_revision": "rev1234",
                    "file_name": "id_photo.jpg",
                    "mime_type": "image/jpeg",
                    "file_size": 45200,
                    "verified_at_label": "Aug 11, 2026",
                    "verifier_name": "Registrar",
                    "preview_url": "https://campus.example.edu/api/v1/student/documents/picture_1x1/file?preview=1",
                    "download_url": "https://campus.example.edu/api/v1/student/documents/picture_1x1/file"
                  },
                  {
                    "key": "birth_certificate",
                    "label": "Birth Certificate (PSA)",
                    "short_label": "Birth Cert",
                    "description": "PSA Birth Certificate",
                    "accepted": "PDF, JPG, PNG, or WebP up to 5 MB",
                    "required": true,
                    "image_only": false,
                    "status": "pending_review",
                    "is_compliant": false,
                    "has_file": true,
                    "can_delete": true,
                    "file_revision": "rev5678",
                    "file_name": "psa_birth.pdf",
                    "mime_type": "application/pdf",
                    "file_size": 240000,
                    "uploaded_at_label": "Just now",
                    "preview_url": "https://campus.example.edu/api/v1/student/documents/birth_certificate/file?preview=1",
                    "download_url": "https://campus.example.edu/api/v1/student/documents/birth_certificate/file"
                  }
                ]
              }
            }
        """.trimIndent()

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/api/v1/student/documents") { exchange ->
            val path = exchange.requestURI.path
            when {
                path == "/api/v1/student/documents" && exchange.requestMethod == "GET" -> {
                    val bytes = vaultJson.toByteArray(Charsets.UTF_8)
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(200, bytes.size.toLong())
                    exchange.responseBody.use { it.write(bytes) }
                }

                path == "/api/v1/student/documents" && exchange.requestMethod == "POST" -> {
                    capturedUploadBody = exchange.requestBody.readBytes().toString(Charsets.UTF_8)
                    val bytes = vaultJson.toByteArray(Charsets.UTF_8)
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(201, bytes.size.toLong())
                    exchange.responseBody.use { it.write(bytes) }
                }

                path == "/api/v1/student/documents/picture_1x1" && exchange.requestMethod == "DELETE" -> {
                    val err = """{"error":true,"code":"DOCUMENT_LOCKED","message":"Verified documents cannot be deleted."}"""
                        .toByteArray(Charsets.UTF_8)
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(403, err.size.toLong())
                    exchange.responseBody.use { it.write(err) }
                }

                path == "/api/v1/student/documents/birth_certificate/file" && exchange.requestMethod == "GET" -> {
                    exchange.responseHeaders.add("Content-Type", "application/pdf")
                    exchange.responseHeaders.add("Content-Disposition", """attachment; filename="20263001_birth_certificate.pdf"""")
                    exchange.sendResponseHeaders(200, pdfBytes.size.toLong())
                    exchange.responseBody.use { it.write(pdfBytes) }
                }
            }
        }
        server.start()

        try {
            val baseUrl = "http://127.0.0.1:${server.address.port}"

            // 1. Fetch vault
            val fetched = assertIs<KoApiResult.Success<StudentDocumentVault>>(
                fetchStudentDocuments(baseUrl, "tok-student"),
            ).value
            assertEquals("20263001", fetched.studentId)
            assertEquals(50, fetched.summary.compliancePercent)
            assertEquals(2, fetched.documents.size)
            assertTrue(fetched.documents[0].imageOnly)
            assertFalse(fetched.documents[0].canDelete)
            assertEquals(StudentDocumentStatus.Verified, fetched.documents[0].status)
            assertTrue(fetched.documents[1].canDelete)
            assertTrue(fetched.documents[1].isPdfFile)

            // 2. Upload multipart document
            val uploadRes = assertIs<KoApiResult.Success<StudentDocumentMutationResponse>>(
                uploadStudentDocument(
                    serverUrl = baseUrl,
                    bearerToken = "tok-student",
                    documentType = "birth_certificate",
                    file = PickedMediaFile("psa_birth.pdf", "application/pdf", pdfBytes),
                ),
            ).value
            assertTrue(capturedUploadBody.contains("""name="document_type""""))
            assertTrue(capturedUploadBody.contains("birth_certificate"))
            assertTrue(capturedUploadBody.contains("""name="file"; filename="psa_birth.pdf""""))
            assertEquals("Birth Certificate (PSA) uploaded and submitted for registrar review.", uploadRes.message)

            // 3. Delete verified document returns 403 KoApiError
            val lockedDelete = assertIs<KoApiResult.Failure>(
                deleteStudentDocument(baseUrl, "tok-student", "picture_1x1"),
            )
            assertNotNull(lockedDelete.error)
            assertEquals(403, lockedDelete.error?.httpStatus)
            assertTrue(lockedDelete.message.contains("Verified documents cannot be deleted"))

            // 4. Download binary file
            val downloaded = assertIs<KoApiResult.Success<DownloadedStudentDocument>>(
                downloadStudentDocumentFile(baseUrl, "tok-student", "birth_certificate"),
            ).value
            assertEquals("20263001_birth_certificate.pdf", downloaded.fileName)
            assertEquals("application/pdf", downloaded.mimeType)
            assertContentEquals(pdfBytes, downloaded.bytes)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun demoVaultSupportsLocalUploadRemovalAndFileSizeFormatting() {
        val account = PortalAccount(
            id = "2024-00123",
            name = "Ada Santos",
            role = PortalRole.Student,
            affiliation = "BSCS",
        )
        val initial = sampleStudentDocumentVault(account)
        val goodMoralBefore = initial.documents.first { it.key == "good_moral_cert" }
        assertEquals(StudentDocumentStatus.Missing, goodMoralBefore.status)

        val fakePdf = PickedMediaFile("good_moral.pdf", "application/pdf", ByteArray(2048))
        val afterUpload = initial.withLocalUpload("good_moral_cert", fakePdf)
        val goodMoralAfter = afterUpload.documents.first { it.key == "good_moral_cert" }
        assertEquals(StudentDocumentStatus.PendingReview, goodMoralAfter.status)
        assertTrue(goodMoralAfter.hasFile)
        assertTrue(goodMoralAfter.canDelete)
        assertEquals("good_moral.pdf", goodMoralAfter.fileName)

        val afterRemoval = afterUpload.withLocalRemoval("good_moral_cert")
        assertEquals(StudentDocumentStatus.Missing, afterRemoval.documents.first { it.key == "good_moral_cert" }.status)

        // Verified picture_1x1 cannot be locally deleted
        val afterBlockedDelete = afterRemoval.withLocalRemoval("picture_1x1")
        assertEquals(StudentDocumentStatus.Verified, afterBlockedDelete.documents.first { it.key == "picture_1x1" }.status)

        assertEquals("512 B", formatFileSizeLabel(512L))
        assertEquals("2 KB", formatFileSizeLabel(2048L))
        assertEquals("1.5 MB", formatFileSizeLabel((1.5 * 1024 * 1024).toLong()))
    }
}

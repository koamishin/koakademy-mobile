package com.example.myapplication.portal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdminPortalTest {

    @Test
    fun resolvesAdminAccountsByDemoIdPrefixAndEmail() {
        val demo = PortalDirectory.resolve("A-2024-001")
        assertEquals(PortalRole.Admin, demo.role)
        assertEquals("Elena Reyes", demo.name)

        val byPrefix = PortalDirectory.resolve("A-2026-099")
        assertEquals(PortalRole.Admin, byPrefix.role)

        val byEmail = PortalDirectory.resolve("registrar.office@school.edu")
        assertEquals(PortalRole.Admin, byEmail.role)
    }

    @Test
    fun parsesDigitalCampusQrPayloadsAndRawIds() {
        assertEquals(
            "2024-00123" to "ada@school.edu",
            parseCampusQrScan("koakademy://verify?student_id=2024-00123&email=ada@school.edu"),
        )
        assertEquals(
            "2024-00123" to "ada.santos@school.edu",
            parseCampusQrScan("KOAKADEMY|2024-00123|Ada Santos|ada.santos@school.edu"),
        )
        assertEquals(
            "2024-00123" to null,
            parseCampusQrScan("ID:2024-00123"),
        )
        assertEquals(
            null to "ada.santos@school.edu",
            parseCampusQrScan("ada.santos@school.edu"),
        )
    }

    @Test
    fun parsesMultiFormatStudentQrAndBarcodePayloads() {
        val json = parseStudentScanPayload(
            """{"student_id":"2024-00123","email":"ada.santos@school.edu","name":"Ada Santos"}""",
            formatLabel = "QR Code",
        )
        assertEquals("2024-00123", json.studentId)
        assertEquals("ada.santos@school.edu", json.email)
        assertEquals("Ada Santos", json.displayName)
        assertEquals("2024-00123", json.primaryQuery)
        assertEquals("QR Code", json.formatLabel)

        val encodedUrl = parseStudentScanPayload(
            "koakademy://verify?student_id=2024-00123&email=ada.santos%40school.edu&name=Ada+Santos",
            formatLabel = "QR Code",
        )
        assertEquals("2024-00123", encodedUrl.studentId)
        assertEquals("ada.santos@school.edu", encodedUrl.email)
        assertEquals("Ada Santos", encodedUrl.displayName)

        val pathUrl = parseStudentScanPayload(
            "https://portal.school.edu/verify/student/2024-00123",
            formatLabel = "QR Code",
        )
        assertEquals("2024-00123", pathUrl.studentId)
        assertEquals(null, pathUrl.email)

        val pipe = parseStudentScanPayload(
            "KOAKADEMY|2024-00123|Ada Santos|ada.santos@school.edu",
            formatLabel = "QR Code",
        )
        assertEquals("2024-00123", pipe.studentId)
        assertEquals("ada.santos@school.edu", pipe.email)
        assertEquals("Ada Santos", pipe.displayName)

        val multiLine = parseStudentScanPayload(
            "STUDENT_ID: 2023-00819\nNAME: Marco Villanueva\nEMAIL: m.villanueva@school.edu",
            formatLabel = "QR Code",
        )
        assertEquals("2023-00819", multiLine.studentId)
        assertEquals("m.villanueva@school.edu", multiLine.email)
        assertEquals("Marco Villanueva", multiLine.displayName)

        val code128 = parseStudentScanPayload("2024-00123", formatLabel = "Code 128")
        assertEquals("2024-00123", code128.studentId)
        assertEquals(null, code128.email)
        assertEquals("Code 128", code128.formatLabel)
        assertTrue(code128.hasIdentity)

        val numericBarcode = parseStudentScanPayload("202600045", formatLabel = "Code 128")
        assertEquals("202600045", numericBarcode.studentId)
        assertTrue(numericBarcode.hasIdentity)

        val prefixed = parseStudentScanPayload("STU: 2024-00123", formatLabel = "Code 39")
        assertEquals("2024-00123", prefixed.studentId)

        val blank = parseStudentScanPayload("   ")
        assertEquals(false, blank.hasIdentity)
        assertEquals("", blank.primaryQuery)

        assertTrue(AdminScanTransactionType.entries.size >= 6)
        assertEquals("Exam Permit Desk", AdminScanTransactionType.ExamPermit.gateLabel)
    }

    @Test
    fun buildsGateScanAndApprovalAuditCsv() {
        val gateCsv = buildGateScanLogCsv(
            listOf(
                GateScanRecord(
                    id = "SCAN-1",
                    studentId = "2024-00123",
                    studentName = "Ada Santos",
                    program = "BSCS 2A",
                    gateLabel = "Main Gate",
                    status = GateScanStatus.Verified,
                    note = "Cleared",
                    timestamp = "8:01 AM",
                    syncedToServer = true,
                ),
            ),
        )
        assertTrue(gateCsv.contains("\"Main Gate\""))
        assertTrue(gateCsv.contains("\"2024-00123\""))
        assertTrue(gateCsv.contains("\"Verified\""))

        val auditCsv = buildApprovalAuditCsv(
            listOf(
                SampleAdminPortal.approvals.first().copy(
                    status = AdminApprovalStatus.Approved,
                    signedByBiometric = true,
                    decisionNote = "Approved on mobile",
                ),
            ),
        )
        assertTrue(auditCsv.contains("\"Approved\""))
        assertTrue(auditCsv.contains(",Yes,"))
        assertTrue(auditCsv.contains("\"Approved on mobile\""))
    }
}

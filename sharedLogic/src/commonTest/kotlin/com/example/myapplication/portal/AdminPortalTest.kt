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

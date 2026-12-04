package com.example.myapplication.ui

import com.example.myapplication.portal.AdminCampusRoom
import com.example.myapplication.portal.AdminClassDetail
import com.example.myapplication.portal.AdminClassRosterStudent
import com.example.myapplication.portal.AdminClassScheduleSlot
import com.example.myapplication.portal.AdminClassSnapshot
import com.example.myapplication.portal.AdminCourseRecord
import com.example.myapplication.portal.AdminDepartmentRecord
import com.example.myapplication.portal.AdminDocumentRecord
import com.example.myapplication.portal.AdminEnrollmentRecord
import com.example.myapplication.portal.AdminFacultyRecord
import com.example.myapplication.portal.AdminHoldRecord
import com.example.myapplication.portal.AdminManagedUser
import com.example.myapplication.portal.AdminPageResult
import com.example.myapplication.portal.AdminPaymentRecord
import com.example.myapplication.portal.AdminRoomScheduleSummary
import com.example.myapplication.portal.AdminRoomSchedulesPayload
import com.example.myapplication.portal.AdminScheduleCreatePayload
import com.example.myapplication.portal.AdminScheduleRecord
import com.example.myapplication.portal.AdminScheduleUpdatePayload
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.portal.AdminStudentDocMini
import com.example.myapplication.portal.AdminStudentDossier
import com.example.myapplication.portal.AdminStudentEnrolledClass
import com.example.myapplication.portal.AdminStudentLinkedUser
import com.example.myapplication.portal.AdminStudentPaymentMini
import com.example.myapplication.portal.AdminStudentUpdatePayload
import com.example.myapplication.portal.AdminTuitionReceiptAttachment
import com.example.myapplication.portal.AdminTuitionUpdateQueueItem
import com.example.myapplication.portal.AdminTuitionUpdateQueuePage
import com.example.myapplication.portal.AdminTuitionUpdateQueueSummary
import com.example.myapplication.portal.AdminUpcomingEvent
import com.example.myapplication.portal.AdminUserDepartmentOption
import com.example.myapplication.portal.AdminUserDetail
import com.example.myapplication.portal.AdminUserLinkedStudent
import com.example.myapplication.portal.AdminUserManagementOptions
import com.example.myapplication.portal.AdminUserRoleOption
import com.example.myapplication.portal.AdminUserSavePayload
import com.example.myapplication.portal.AdminUserTokenSummary

expect suspend fun fetchAdminFacultyRecords(
    serverUrl: String,
    token: String,
    query: String = "",
    status: String = "all",
): Result<List<AdminFacultyRecord>>

expect suspend fun updateAdminFacultyStatus(
    serverUrl: String,
    token: String,
    facultyId: String,
    status: String,
): Result<String>

expect suspend fun fetchAdminDepartments(
    serverUrl: String,
    token: String,
    query: String = "",
): Result<List<AdminDepartmentRecord>>

expect suspend fun createAdminDepartment(
    serverUrl: String,
    token: String,
    code: String,
    name: String,
    headName: String?,
    location: String?,
): Result<AdminDepartmentRecord>

expect suspend fun updateAdminDepartmentActive(
    serverUrl: String,
    token: String,
    departmentId: String,
    isActive: Boolean,
): Result<Boolean>

expect suspend fun fetchAdminCourses(
    serverUrl: String,
    token: String,
    query: String = "",
): Result<List<AdminCourseRecord>>

expect suspend fun createAdminRoom(
    serverUrl: String,
    token: String,
    name: String,
    building: String,
    type: String,
    capacity: Int,
): Result<AdminCampusRoom>

expect suspend fun createAdminEvent(
    serverUrl: String,
    token: String,
    title: String,
    category: String,
    location: String,
    maxAttendees: Int,
): Result<AdminUpcomingEvent>

expect suspend fun fetchAdminEnrollments(
    serverUrl: String,
    token: String,
    query: String = "",
    status: String = "all",
): Result<List<AdminEnrollmentRecord>>

expect suspend fun fetchAdminStudentDocuments(
    serverUrl: String,
    token: String,
    status: String = "pending_review",
    query: String = "",
): Result<List<AdminDocumentRecord>>

expect suspend fun decideAdminStudentDocument(
    serverUrl: String,
    token: String,
    documentId: String,
    decision: String,
    reason: String? = null,
): Result<String>

expect suspend fun fetchAdminHolds(
    serverUrl: String,
    token: String,
    office: String = "all",
    status: String = "active",
): Result<List<AdminHoldRecord>>

expect suspend fun releaseAdminHold(
    serverUrl: String,
    token: String,
    holdId: String,
    note: String? = null,
): Result<String>

expect suspend fun fetchAdminPayments(
    serverUrl: String,
    token: String,
    query: String = "",
): Result<List<AdminPaymentRecord>>

expect suspend fun recordAdminTuitionPayment(
    serverUrl: String,
    token: String,
    studentQuery: String,
    amount: Double,
    paymentMethod: String,
    referenceNumber: String?,
    remarks: String?,
): Result<String>

expect suspend fun toggleAdminMaintenanceMode(
    serverUrl: String,
    token: String,
    enabled: Boolean,
): Result<Boolean>

expect suspend fun fetchAdminSchedules(
    serverUrl: String,
    token: String,
    query: String = "",
    day: String = "All",
): Result<List<AdminScheduleRecord>>

expect suspend fun fetchAdminRoomSchedules(
    serverUrl: String,
    token: String,
    roomId: String = "",
    query: String = "",
    day: String = "All",
): Result<AdminRoomSchedulesPayload>

expect suspend fun updateAdminSchedule(
    serverUrl: String,
    token: String,
    scheduleId: String,
    payload: AdminScheduleUpdatePayload,
): Result<AdminScheduleRecord>

expect suspend fun createAdminSchedule(
    serverUrl: String,
    token: String,
    payload: AdminScheduleCreatePayload,
): Result<AdminScheduleRecord>

expect suspend fun deleteAdminSchedule(
    serverUrl: String,
    token: String,
    scheduleId: String,
): Result<Boolean>

expect suspend fun fetchAdminStudentDetail(
    serverUrl: String,
    token: String,
    studentId: String,
): Result<AdminStudentDetail>

expect suspend fun updateAdminStudentRecord(
    serverUrl: String,
    token: String,
    studentDbId: String,
    payload: AdminStudentUpdatePayload,
): Result<AdminStudentDetail>

expect suspend fun fetchAdminClassDetail(
    serverUrl: String,
    token: String,
    classId: String,
): Result<AdminClassDetail>

expect suspend fun fetchAdminUserOptions(
    serverUrl: String,
    token: String,
): Result<AdminUserManagementOptions>

expect suspend fun fetchAdminUserDetail(
    serverUrl: String,
    token: String,
    userId: String,
): Result<AdminUserDetail>

expect suspend fun createAdminUser(
    serverUrl: String,
    token: String,
    payload: AdminUserSavePayload,
): Result<AdminUserDetail>

expect suspend fun updateAdminUser(
    serverUrl: String,
    token: String,
    userId: String,
    payload: AdminUserSavePayload,
): Result<AdminUserDetail>

expect suspend fun archiveAdminUser(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String>

expect suspend fun restoreAdminUser(
    serverUrl: String,
    token: String,
    userId: String,
): Result<AdminUserDetail>

expect suspend fun resetAdminUserTwoFactor(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String>

// ── Paginated Admin Records APIs ─────────────────────────────────────────────

expect suspend fun fetchAdminFacultyRecordsPaged(
    serverUrl: String,
    token: String,
    query: String = "",
    status: String = "all",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminFacultyRecord>>

expect suspend fun fetchAdminDepartmentsPaged(
    serverUrl: String,
    token: String,
    query: String = "",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminDepartmentRecord>>

expect suspend fun fetchAdminCoursesPaged(
    serverUrl: String,
    token: String,
    query: String = "",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminCourseRecord>>

expect suspend fun fetchAdminEnrollmentsPaged(
    serverUrl: String,
    token: String,
    query: String = "",
    status: String = "all",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminEnrollmentRecord>>

expect suspend fun fetchAdminStudentDocumentsPaged(
    serverUrl: String,
    token: String,
    status: String = "all",
    query: String = "",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminDocumentRecord>>

expect suspend fun fetchAdminHoldsPaged(
    serverUrl: String,
    token: String,
    office: String = "all",
    status: String = "active",
    query: String = "",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminHoldRecord>>

expect suspend fun fetchAdminPaymentsPaged(
    serverUrl: String,
    token: String,
    query: String = "",
    page: Int = 1,
    perPage: Int = 40,
): Result<AdminPageResult<AdminPaymentRecord>>

// ── Dedicated Admin Tuition Update Requests Queue APIs ──────────────────────

data class AdminTuitionApproveResult(
    val message: String,
    val request: AdminTuitionUpdateQueueItem?,
    val deductedAmount: Double = 0.0,
    val balanceAfter: Double? = null,
    val transactionNumber: String? = null,
)

expect suspend fun fetchAdminTuitionUpdateRequests(
    serverUrl: String,
    token: String,
    status: String = "open",
    query: String = "",
    page: Int = 1,
    perPage: Int = 30,
): Result<AdminTuitionUpdateQueuePage>

expect suspend fun approveAdminTuitionUpdateRequest(
    serverUrl: String,
    token: String,
    requestId: Long,
    approvedAmount: Double? = null,
    paymentMethod: String? = null,
    referenceNumber: String? = null,
    note: String? = null,
): Result<AdminTuitionApproveResult>

expect suspend fun rejectAdminTuitionUpdateRequest(
    serverUrl: String,
    token: String,
    requestId: Long,
    note: String,
): Result<AdminTuitionUpdateQueueItem>

internal val SampleAdminTuitionUpdateQueue = listOf(
    AdminTuitionUpdateQueueItem(
        id = 101L,
        approvalId = "TUR-101",
        studentName = "Ada Santos",
        studentId = "2024-00123",
        schoolYear = "2026–2027",
        semester = 2,
        concernType = "missing_payment",
        amount = 6_500.0,
        receiptNumber = "GCASH-883410",
        details = "Paid prelim installment via GCash yesterday afternoon; uploaded screenshot receipt.",
        status = "pending",
        submittedAt = "25m ago",
        overallTuition = 28_500.0,
        paidBefore = 14_650.0,
        balanceBefore = 13_850.0,
        receipts = listOf(
            AdminTuitionReceiptAttachment(
                id = 501L,
                receiptNumber = "GCASH-883410",
                amount = 6_500.0,
                fileName = "gcash_receipt_ada.jpg",
                mimeType = "image/jpeg",
                imageUrl = null,
            ),
        ),
    ),
    AdminTuitionUpdateQueueItem(
        id = 102L,
        approvalId = "TUR-102",
        studentName = "Marco Villanueva",
        studentId = "2023-00819",
        schoolYear = "2026–2027",
        semester = 2,
        concernType = "discount",
        amount = 4_500.0,
        receiptNumber = "SCH-2026-441",
        details = "Dean's Lister 25% academic scholarship grant approved by Student Affairs; attaching PDF endorsement.",
        status = "in_review",
        reviewerName = "Elena Reyes",
        submittedAt = "2h ago",
        overallTuition = 26_000.0,
        paidBefore = 12_000.0,
        balanceBefore = 14_000.0,
        receipts = listOf(
            AdminTuitionReceiptAttachment(
                id = 502L,
                receiptNumber = "SCH-2026-441",
                amount = 4_500.0,
                fileName = "scholarship_endorsement_marco.pdf",
                mimeType = "application/pdf",
                imageUrl = null,
            ),
        ),
    ),
    AdminTuitionUpdateQueueItem(
        id = 103L,
        approvalId = "TUR-103",
        studentName = "Clarisse Mendoza",
        studentId = "2022-00412",
        schoolYear = "2026–2027",
        semester = 2,
        concernType = "missing_payment",
        amount = 9_950.0,
        receiptNumber = "BPI-904215",
        details = "Bank transfer for midterm tuition fee.",
        status = "resolved",
        resolutionNote = "Verified against BPI statement and posted OR-2026-9109.",
        reviewerName = "Elena Reyes",
        submittedAt = "Yesterday",
        overallTuition = 29_850.0,
        paidBefore = 19_900.0,
        balanceBefore = 9_950.0,
        receipts = listOf(
            AdminTuitionReceiptAttachment(
                id = 503L,
                receiptNumber = "BPI-904215",
                amount = 9_950.0,
                fileName = "bpi_transfer_clarisse.png",
                mimeType = "image/png",
                imageUrl = null,
            ),
        ),
    ),
)

/** Rich offline/demo seed data for the Admin Records Hub. */
internal val SampleAdminFacultyRecords = listOf(
    AdminFacultyRecord("f-1", "F-2019-004", "Prof. Marisol Cruz", "m.cruz@school.edu", "+63 917 555 0114", "Computer Studies", "Associate Professor", "active", 4),
    AdminFacultyRecord("f-2", "F-2018-012", "Dr. Ramon Bautista", "r.bautista@school.edu", "+63 917 555 0122", "Computer Studies", "Department Chair", "active", 3),
    AdminFacultyRecord("f-3", "F-2021-019", "Engr. Paolo Santos", "p.santos@school.edu", "+63 917 555 0149", "Engineering", "Assistant Professor", "active", 5),
    AdminFacultyRecord("f-4", "F-2020-008", "Prof. Carla Mendoza", "c.mendoza@school.edu", "+63 917 555 0188", "Accountancy", "Senior Lecturer", "on_leave", 2),
)

internal val SampleAdminDepartmentRecords = listOf(
    AdminDepartmentRecord("d-1", "CCS", "College of Computer Studies", "Dr. Ramon Bautista", "Science Wing 2F", "ccs@school.edu", "+63285550110", true, 3, 28),
    AdminDepartmentRecord("d-2", "CBA", "College of Business & Accountancy", "Dr. Evelyn Tan", "Commerce Hall 1F", "cba@school.edu", "+63285550112", true, 4, 34),
    AdminDepartmentRecord("d-3", "COE", "College of Engineering", "Engr. Victor Reyes", "Engineering Wing 3F", "coe@school.edu", "+63285550118", true, 5, 41),
    AdminDepartmentRecord("d-4", "CON", "College of Nursing", "Dr. Grace Navarro", "Health Sciences 2F", "con@school.edu", "+63285550125", true, 2, 24),
)

internal val SampleAdminCourseRecords = listOf(
    AdminCourseRecord("c-1", "BSCS", "BS Computer Science", 156, 4, true, 642, 48),
    AdminCourseRecord("c-2", "BSIT", "BS Information Technology", 152, 4, true, 594, 46),
    AdminCourseRecord("c-3", "BSA", "BS Accountancy", 174, 4, true, 488, 54),
    AdminCourseRecord("c-4", "BSN", "BS Nursing", 182, 4, true, 418, 52),
    AdminCourseRecord("c-5", "BSBA", "BS Business Administration", 148, 4, true, 338, 44),
)

internal val SampleAdminEnrollmentRecords = listOf(
    AdminEnrollmentRecord("e-101", "Ada Santos", "2024-00123", "BSCS", "2026–2027", 1, 2, "Enrolled", "2h ago"),
    AdminEnrollmentRecord("e-102", "Marco Villanueva", "2023-00819", "BSIT", "2026–2027", 1, 3, "For Assessment", "4h ago"),
    AdminEnrollmentRecord("e-103", "Clarisse Mendoza", "2022-00412", "BSA", "2026–2027", 1, 4, "Enrolled", "1d ago"),
    AdminEnrollmentRecord("e-104", "Rafael Lim", "2025-01102", "BSCS", "2026–2027", 1, 1, "Pending", "35m ago"),
)

internal val SampleAdminDocumentRecords = listOf(
    AdminDocumentRecord("doc-1", "Ada Santos", "2024-00123", "psa_birth_certificate", "PSA Birth Certificate", "pending_review", "psa_ada_santos.pdf", "application/pdf", null, "18m ago"),
    AdminDocumentRecord("doc-2", "Rafael Lim", "2025-01102", "form_138", "Form 138 / Report Card", "pending_review", "form138_rafael.jpg", "image/jpeg", null, "1h ago"),
    AdminDocumentRecord("doc-3", "Bianca Torres", "2024-00588", "good_moral", "Good Moral Certificate", "verified", "good_moral_bianca.pdf", "application/pdf", null, "Yesterday"),
)

internal val SampleAdminHoldRecords = listOf(
    AdminHoldRecord("h-1", "Marco Villanueva", "2023-00819", "accounting", "Accounting & Finance", "blocking", "Prelim Installment Past Due", "₱4,500.00 balance awaiting verification", "active", "2d ago"),
    AdminHoldRecord("h-2", "Daniel Gomez", "2024-00912", "library", "Library Services", "warning", "Unreturned Reference Book", "Data Structures 4th Ed. overdue by 6 days", "active", "3d ago"),
    AdminHoldRecord("h-3", "Rafael Lim", "2025-01102", "registrar", "Registrar Office", "blocking", "Missing Original Form 137", "Submit sealed copy to Window 3", "active", "5d ago"),
)

internal val SampleAdminPaymentRecords = listOf(
    AdminPaymentRecord("p-1", "Ada Santos", "2024-00123", "OR-2026-9104", "GCash", 14_650.0, "Paid", "Today · 10:15 AM", "tx-9104", "cashier_web", "Cashier Desk", "Web Cashier Desk · Maria Reyes", "Maria Reyes", "Tuition Fee", "Midterm tuition & lab fee"),
    AdminPaymentRecord("p-2", "Clarisse Mendoza", "2022-00412", "BPI-2026-9098", "Bank Transfer", 19_900.0, "Paid", "Today · 9:42 AM", "tx-9098", "tuition_request", "Tuition Request", "Verified from Student Tuition Request #42", "Carlo Lim", "Tuition Fee", "Verified BPI deposit slip"),
    AdminPaymentRecord("p-3", "Bianca Torres", "2024-00588", "OR-2026-9085", "Cash", 11_200.0, "Paid", "Yesterday · 3:20 PM", "tx-9085", "enrollment", "Enrollment Counter", "Enrollment tuition payment", "Elena Ramos", "Tuition Fee", "Enrollment downpayment & registration"),
    AdminPaymentRecord("p-4", "Marco Villanueva", "2023-00819", "OR-2026-9091", "Maya", 6_500.0, "Paid", "Today · 8:50 AM", "tx-9091", "mobile_admin", "Mobile Cashier", "Recorded via Mobile Admin by Maria Reyes", "Maria Reyes", "Tuition Fee", "Mobile quick cashier entry"),
)

internal val SampleAdminRoomScheduleSummaries = listOf(
    AdminRoomScheduleSummary("1", "CS Lab 301", "Science Wing", "Computer Lab", 42, true, 5),
    AdminRoomScheduleSummary("2", "Eng Hall 204", "Engineering Wing", "Lecture Hall", 60, true, 3),
    AdminRoomScheduleSummary("3", "Room 208", "Commerce Hall", "Classroom", 40, true, 2),
    AdminRoomScheduleSummary("4", "Health Lab 201", "Health Sciences", "Laboratory", 36, true, 1),
    AdminRoomScheduleSummary("5", "CS Lab 302", "Science Wing", "Computer Lab", 35, true, 1),
)

internal val SampleAdminScheduleRecords = listOf(
    AdminScheduleRecord("sch-1", "1", "Monday", "Mon", "9:00 AM", "10:30 AM", "9:00 AM – 10:30 AM", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", "CS Lab 301", "Science Wing", "Face to Face", 36, 40, roomId = "1", startTime24 = "09:00", endTime24 = "10:30", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-10", "5", "Monday", "Mon", "1:00 PM", "2:30 PM", "1:00 PM – 2:30 PM", "CS 312", "Mobile Systems & HCI Studio", "BSCS-3A", "Dr. Ramon Bautista", "CS Lab 301", "Science Wing", "Face to Face", 31, 35, roomId = "1", startTime24 = "13:00", endTime24 = "14:30", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-11", "2", "Tuesday", "Tue", "8:00 AM", "9:30 AM", "8:00 AM – 9:30 AM", "CS 101", "Intro to Computing Lab", "BSCS-1B", "Prof. Marisol Cruz", "CS Lab 301", "Science Wing", "Face to Face", 38, 40, roomId = "1", startTime24 = "08:00", endTime24 = "09:30", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-2", "1", "Wednesday", "Wed", "9:00 AM", "10:30 AM", "9:00 AM – 10:30 AM", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", "CS Lab 301", "Science Wing", "Face to Face", 36, 40, roomId = "1", startTime24 = "09:00", endTime24 = "10:30", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-9", "5", "Thursday", "Thu", "10:30 AM", "12:00 PM", "10:30 AM – 12:00 PM", "CS 312", "Mobile Systems & HCI Studio", "BSCS-3A", "Dr. Ramon Bautista", "CS Lab 301", "Science Wing", "Face to Face", 31, 35, roomId = "1", startTime24 = "10:30", endTime24 = "12:00", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-3", "2", "Tuesday", "Tue", "1:00 PM", "2:30 PM", "1:00 PM – 2:30 PM", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Eng Hall 204", "Engineering Wing", "Face to Face", 42, 42, roomId = "2", startTime24 = "13:00", endTime24 = "14:30", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-12", "2", "Friday", "Fri", "9:30 AM", "11:00 AM", "9:30 AM – 11:00 AM", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Eng Hall 204", "Engineering Wing", "Face to Face", 42, 42, roomId = "2", startTime24 = "09:30", endTime24 = "11:00", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-4", "2", "Thursday", "Thu", "1:00 PM", "2:30 PM", "1:00 PM – 2:30 PM", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Online", "", "Online Synchronous", 42, 42, roomId = "", startTime24 = "13:00", endTime24 = "14:30", deliveryModeRaw = "online_synchronous"),
    AdminScheduleRecord("sch-5", "3", "Monday", "Mon", "11:00 AM", "12:00 PM", "11:00 AM – 12:00 PM", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", "Room 208", "Commerce Hall", "Face to Face", 28, 40, roomId = "3", startTime24 = "11:00", endTime24 = "12:00", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-6", "3", "Friday", "Fri", "11:00 AM", "12:00 PM", "11:00 AM – 12:00 PM", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", "Room 208", "Commerce Hall", "Face to Face", 28, 40, roomId = "3", startTime24 = "11:00", endTime24 = "12:00", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-7", "4", "Tuesday", "Tue", "8:00 AM", "10:00 AM", "8:00 AM – 10:00 AM", "NUR 208", "Clinical Anatomy & Lab", "BSN-2A", "Dr. Grace Navarro", "Health Lab 201", "Health Sciences", "Face to Face", 34, 36, roomId = "4", startTime24 = "08:00", endTime24 = "10:00", deliveryModeRaw = "face_to_face"),
    AdminScheduleRecord("sch-8", "5", "Saturday", "Sat", "9:00 AM", "12:00 PM", "9:00 AM – 12:00 PM", "CS 312", "Mobile Systems & HCI Studio", "BSCS-3A", "Dr. Ramon Bautista", "CS Lab 302", "Science Wing", "Face to Face", 31, 35, roomId = "5", startTime24 = "09:00", endTime24 = "12:00", deliveryModeRaw = "face_to_face"),
)

internal val SampleAdminClassesList = listOf(
    AdminClassSnapshot("1", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", "CS Lab 301", "Mon/Wed 9:00 AM–10:30 AM", 36, 40),
    AdminClassSnapshot("2", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Eng Hall 204", "Tue/Thu 1:00 PM–2:30 PM", 42, 42),
    AdminClassSnapshot("3", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", "Room 208", "Mon/Wed/Fri 11:00 AM–12:00 PM", 28, 40),
    AdminClassSnapshot("4", "NUR 208", "Clinical Anatomy & Lab", "BSN-2A", "Dr. Grace Navarro", "Health Lab 201", "Tue 8:00 AM–10:00 AM", 34, 36),
    AdminClassSnapshot("5", "CS 312", "Mobile Systems & HCI Studio", "BSCS-3A", "Dr. Ramon Bautista", "CS Lab 302", "Sat 9:00 AM–12:00 PM", 31, 35),
)

internal fun buildDemoStudentDetail(dossier: AdminStudentDossier): AdminStudentDetail {
    val totalPaid = (dossier.overallTuition - dossier.balance).coerceAtLeast(0.0)
    val pct = if (dossier.overallTuition > 0.0) ((totalPaid / dossier.overallTuition) * 100.0).toInt().coerceIn(0, 100) else 100
    val matchingClasses = SampleAdminClassesList.take(3).map { cls ->
        AdminStudentEnrolledClass(
            classId = cls.id,
            subjectCode = cls.subjectCode,
            subjectTitle = cls.subjectTitle,
            section = cls.section,
            facultyName = cls.facultyName,
            roomName = cls.roomName,
            scheduleSummary = cls.scheduleSummary,
        )
    }
    val matchingPayments = SampleAdminPaymentRecords
        .filter { it.studentId == dossier.studentId }
        .ifEmpty { SampleAdminPaymentRecords.take(2) }
        .map { AdminStudentPaymentMini(it.id, it.receiptNumber, it.amount, it.paymentMethod, it.paidAt) }
    val matchingDocs = SampleAdminDocumentRecords
        .filter { it.studentId == dossier.studentId }
        .ifEmpty { SampleAdminDocumentRecords.take(2) }
        .map { AdminStudentDocMini(it.id, it.documentLabel, it.status) }
    val nameParts = dossier.fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val firstName = nameParts.firstOrNull().orEmpty()
    val lastName = if (nameParts.size >= 2) nameParts.last() else ""
    val middleName = if (nameParts.size >= 3) nameParts.subList(1, nameParts.lastIndex).joinToString(" ") else ""
    val statusKey = dossier.status.lowercase().replace(' ', '_')
    return AdminStudentDetail(
        id = dossier.id,
        studentId = dossier.studentId,
        fullName = dossier.fullName,
        email = dossier.email,
        phone = dossier.phone.ifBlank { "+63 917 555 0142" },
        program = dossier.program.substringBefore(" · "),
        programTitle = dossier.programTitle.ifBlank { dossier.program },
        yearLevel = dossier.yearLevel.ifBlank { dossier.program.split(" · ").getOrNull(1) ?: "2nd Year" },
        status = dossier.status,
        isCleared = dossier.isCleared,
        overallTuition = dossier.overallTuition,
        totalPaid = totalPaid,
        balance = dossier.balance,
        collectionPercent = pct,
        activeHolds = dossier.activeHolds,
        enrolledClasses = matchingClasses,
        recentPayments = matchingPayments,
        documents = matchingDocs,
        lrn = dossier.lrn.ifBlank { "109845120042" },
        firstName = firstName,
        middleName = middleName,
        lastName = lastName,
        studentType = dossier.studentType.ifBlank { "college" },
        studentTypeLabel = when (dossier.studentType.lowercase()) {
            "shs" -> "Senior High School Student"
            "tesda" -> "TESDA Student"
            "dhrt" -> "DHRT Student"
            else -> "College Student"
        },
        courseId = dossier.courseId,
        academicYear = dossier.academicYear.coerceAtLeast(1),
        statusKey = statusKey,
        birthDate = "2005-04-12",
        birthDateLabel = "Apr 12, 2005",
        age = 21,
        gender = dossier.gender.ifBlank { "Female" },
        civilStatus = "Single",
        nationality = "Filipino",
        religion = "Catholic",
        address = "42 Katipunan Ave, Quezon City",
        cityOfOrigin = "Quezon City",
        provinceOfOrigin = "Metro Manila",
        birthplace = "Manila",
        bloodType = "O+",
        currentAddress = "42 Katipunan Ave, Quezon City",
        permanentAddress = "42 Katipunan Ave, Quezon City",
        emergencyContactName = "Elena ${lastName.ifBlank { "Santos" }}",
        emergencyContactPhone = "+63 917 555 0199",
        emergencyContactRelationship = "Mother",
        emergencyContactAddress = "42 Katipunan Ave, Quezon City",
        fatherName = "Roberto ${lastName.ifBlank { "Santos" }}",
        fatherOccupation = "Civil Engineer",
        fatherContact = "+63 917 555 0180",
        motherName = "Elena ${lastName.ifBlank { "Santos" }}",
        motherOccupation = "Public School Teacher",
        motherContact = "+63 917 555 0199",
        guardianName = "Elena ${lastName.ifBlank { "Santos" }}",
        guardianRelationship = "Mother",
        guardianContact = "+63 917 555 0199",
        familyAddress = "42 Katipunan Ave, Quezon City",
        elementarySchool = "Quezon City Central Elementary",
        elementaryYearGraduated = "2017",
        juniorHighSchool = "Philippine Science High School",
        juniorHighYearGraduated = "2021",
        seniorHighSchool = "Philippine Science High School – STEM",
        seniorHighYearGraduated = "2023",
        linkedUser = AdminStudentLinkedUser(
            id = "u-${dossier.id}",
            name = dossier.fullName,
            email = dossier.email,
            roleLabel = "Student",
            isSuspended = false,
            emailVerified = true,
        ),
    )
}

internal fun buildDemoUserOptions(): AdminUserManagementOptions = AdminUserManagementOptions(
    roles = listOf(
        AdminUserRoleOption("admin", "System Administrator", "Administration"),
        AdminUserRoleOption("dean", "Dean", "Administration"),
        AdminUserRoleOption("department_head", "Department Head", "Administration"),
        AdminUserRoleOption("program_chair", "Program Chair", "Administration"),
        AdminUserRoleOption("professor", "Professor", "Faculty"),
        AdminUserRoleOption("associate_professor", "Associate Professor", "Faculty"),
        AdminUserRoleOption("assistant_professor", "Assistant Professor", "Faculty"),
        AdminUserRoleOption("instructor", "Instructor", "Faculty"),
        AdminUserRoleOption("registrar", "Registrar", "Student Services"),
        AdminUserRoleOption("assistant_registrar", "Assistant Registrar", "Student Services"),
        AdminUserRoleOption("librarian", "Librarian", "Student Services"),
        AdminUserRoleOption("cashier", "Cashier", "Finance"),
        AdminUserRoleOption("accounting_officer", "Accounting Officer", "Finance"),
        AdminUserRoleOption("it_support", "IT Support", "Staff"),
        AdminUserRoleOption("student", "Student", "Students"),
        AdminUserRoleOption("shs_student", "SHS Student", "Students"),
    ),
    departments = SampleAdminDepartmentRecords.map {
        AdminUserDepartmentOption(id = it.id, code = it.code, name = it.name)
    },
    canCreate = true,
)

internal fun buildDemoUserDetail(user: AdminManagedUser): AdminUserDetail = AdminUserDetail(
    id = user.id,
    name = user.name,
    email = user.email,
    role = user.role.ifBlank { "student" },
    roleLabel = user.roleLabel.ifBlank { "User" },
    phone = user.phone.ifBlank { "+63 917 555 0140" },
    departmentId = user.departmentId,
    department = user.department.ifBlank { "College of Computer Studies" },
    position = user.position.ifBlank { user.roleLabel },
    address = "Quezon City, Metro Manila",
    isOnline = user.isOnline,
    isSuspended = user.isSuspended,
    isDeleted = user.isDeleted,
    emailVerified = user.emailVerified,
    twoFactorEnabled = user.twoFactorEnabled,
    mfaConfigured = user.twoFactorEnabled,
    activeTokens = user.activeTokens,
    tokens = if (user.activeTokens > 0) {
        listOf(AdminUserTokenSummary("t-1", "KoAkademy Android", "2m ago", "Oct 12, 2026"))
    } else {
        emptyList()
    },
    createdAt = "Aug 15, 2026",
    lastActiveAt = user.lastActiveAt,
    linkedStudent = if (user.role.contains("student", ignoreCase = true)) {
        AdminUserLinkedStudent(id = "1", studentId = "2024-00123", fullName = user.name, program = "BSCS")
    } else {
        null
    },
    canEdit = user.canEdit,
    canChangeRole = user.canEdit,
    canDelete = user.canDelete,
    canManageAccess = user.canEdit,
)

internal fun buildDemoClassDetail(cls: AdminClassSnapshot): AdminClassDetail {
    val slots = SampleAdminScheduleRecords
        .filter { it.classId == cls.id }
        .ifEmpty {
            listOf(
                AdminScheduleRecord(
                    id = "s-${cls.id}",
                    classId = cls.id,
                    day = "Monday",
                    dayShort = "Mon",
                    startTime = "9:00 AM",
                    endTime = "10:30 AM",
                    timeRange = cls.scheduleSummary,
                    subjectCode = cls.subjectCode,
                    subjectTitle = cls.subjectTitle,
                    section = cls.section,
                    facultyName = cls.facultyName,
                    roomName = cls.roomName,
                ),
            )
        }
        .map { AdminClassScheduleSlot(it.id, it.day, it.timeRange, it.roomName, it.building, it.deliveryMode) }
    val fillPct = if (cls.capacity > 0) ((cls.enrolledCount.toDouble() / cls.capacity) * 100.0).toInt().coerceIn(0, 100) else 0
    return AdminClassDetail(
        id = cls.id,
        subjectCode = cls.subjectCode,
        subjectTitle = cls.subjectTitle,
        section = cls.section,
        schoolYear = "2026–2027",
        semester = 2,
        deliveryMode = slots.firstOrNull()?.deliveryMode ?: "Face to Face",
        facultyName = cls.facultyName,
        facultyEmail = "faculty@school.edu",
        roomName = cls.roomName,
        building = slots.firstOrNull()?.building.orEmpty(),
        enrolledCount = cls.enrolledCount,
        capacity = cls.capacity,
        fillPercent = fillPct,
        scheduleSummary = cls.scheduleSummary,
        schedules = slots,
        roster = listOf(
            AdminClassRosterStudent("1", "2024-00123", "Ada Santos", "BSCS", "Enrolled"),
            AdminClassRosterStudent("2", "2023-00819", "Marco Villanueva", "BSIT", "Enrolled"),
            AdminClassRosterStudent("3", "2022-00412", "Clarisse Mendoza", "BSA", "Enrolled"),
            AdminClassRosterStudent("4", "2025-01102", "Rafael Lim", "BSCS", "Enrolled"),
        ),
    )
}

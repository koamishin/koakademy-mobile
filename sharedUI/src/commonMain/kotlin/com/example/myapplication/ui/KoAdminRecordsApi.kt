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
import com.example.myapplication.portal.AdminPaymentRecord
import com.example.myapplication.portal.AdminScheduleRecord
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.portal.AdminStudentDocMini
import com.example.myapplication.portal.AdminStudentDossier
import com.example.myapplication.portal.AdminStudentEnrolledClass
import com.example.myapplication.portal.AdminStudentPaymentMini
import com.example.myapplication.portal.AdminUpcomingEvent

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

expect suspend fun fetchAdminStudentDetail(
    serverUrl: String,
    token: String,
    studentId: String,
): Result<AdminStudentDetail>

expect suspend fun fetchAdminClassDetail(
    serverUrl: String,
    token: String,
    classId: String,
): Result<AdminClassDetail>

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
    AdminPaymentRecord("p-1", "Ada Santos", "2024-00123", "OR-2026-9104", "GCash", 14_650.0, "Paid", "Today · 10:15 AM"),
    AdminPaymentRecord("p-2", "Clarisse Mendoza", "2022-00412", "OR-2026-9098", "Bank Transfer", 19_900.0, "Paid", "Today · 9:42 AM"),
    AdminPaymentRecord("p-3", "Bianca Torres", "2024-00588", "OR-2026-9085", "Cash", 8_500.0, "Paid", "Yesterday · 3:20 PM"),
    AdminPaymentRecord("p-4", "Marco Villanueva", "2023-00819", "OR-2026-9071", "Maya", 6_000.0, "Paid", "Yesterday · 11:05 AM"),
)

internal val SampleAdminScheduleRecords = listOf(
    AdminScheduleRecord("sch-1", "1", "Monday", "Mon", "9:00 AM", "10:30 AM", "9:00 AM – 10:30 AM", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", "CS Lab 301", "Science Wing", "Face to Face", 36, 40),
    AdminScheduleRecord("sch-2", "1", "Wednesday", "Wed", "9:00 AM", "10:30 AM", "9:00 AM – 10:30 AM", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", "CS Lab 301", "Science Wing", "Face to Face", 36, 40),
    AdminScheduleRecord("sch-3", "2", "Tuesday", "Tue", "1:00 PM", "2:30 PM", "1:00 PM – 2:30 PM", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Eng Hall 204", "Engineering Wing", "Face to Face", 42, 42),
    AdminScheduleRecord("sch-4", "2", "Thursday", "Thu", "1:00 PM", "2:30 PM", "1:00 PM – 2:30 PM", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Eng Hall 204", "Engineering Wing", "Online Synchronous", 42, 42),
    AdminScheduleRecord("sch-5", "3", "Monday", "Mon", "11:00 AM", "12:00 PM", "11:00 AM – 12:00 PM", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", "Room 208", "Commerce Hall", "Face to Face", 28, 40),
    AdminScheduleRecord("sch-6", "3", "Friday", "Fri", "11:00 AM", "12:00 PM", "11:00 AM – 12:00 PM", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", "Room 208", "Commerce Hall", "Face to Face", 28, 40),
    AdminScheduleRecord("sch-7", "4", "Tuesday", "Tue", "8:00 AM", "10:00 AM", "8:00 AM – 10:00 AM", "NUR 208", "Clinical Anatomy & Lab", "BSN-2A", "Dr. Grace Navarro", "Health Lab 201", "Health Sciences", "Face to Face", 34, 36),
    AdminScheduleRecord("sch-8", "5", "Saturday", "Sat", "9:00 AM", "12:00 PM", "9:00 AM – 12:00 PM", "CS 312", "Mobile Systems & HCI Studio", "BSCS-3A", "Dr. Ramon Bautista", "CS Lab 302", "Science Wing", "Face to Face", 31, 35),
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
    return AdminStudentDetail(
        id = dossier.id,
        studentId = dossier.studentId,
        fullName = dossier.fullName,
        email = dossier.email,
        phone = "+63 917 555 0142",
        program = dossier.program.substringBefore(" · "),
        programTitle = dossier.program,
        yearLevel = dossier.program.split(" · ").getOrNull(1) ?: "Regular",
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
    )
}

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

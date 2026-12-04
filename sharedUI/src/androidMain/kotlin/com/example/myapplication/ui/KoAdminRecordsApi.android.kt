package com.example.myapplication.ui

import com.example.myapplication.portal.AdminCampusRoom
import com.example.myapplication.portal.AdminClassDetail
import com.example.myapplication.portal.AdminClassRosterStudent
import com.example.myapplication.portal.AdminClassScheduleSlot
import com.example.myapplication.portal.AdminCourseRecord
import com.example.myapplication.portal.AdminDepartmentRecord
import com.example.myapplication.portal.AdminDocumentRecord
import com.example.myapplication.portal.AdminEnrollmentRecord
import com.example.myapplication.portal.AdminFacultyRecord
import com.example.myapplication.portal.AdminHoldRecord
import com.example.myapplication.portal.AdminPageResult
import com.example.myapplication.portal.AdminPaymentRecord
import com.example.myapplication.portal.AdminRoomScheduleSummary
import com.example.myapplication.portal.AdminRoomSchedulesPayload
import com.example.myapplication.portal.AdminScheduleCreatePayload
import com.example.myapplication.portal.AdminScheduleRecord
import com.example.myapplication.portal.AdminScheduleUpdatePayload
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.portal.AdminStudentDocMini
import com.example.myapplication.portal.AdminStudentEnrolledClass
import com.example.myapplication.portal.AdminStudentHoldBadge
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder

private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

actual suspend fun fetchAdminFacultyRecords(
    serverUrl: String,
    token: String,
    query: String,
    status: String,
): Result<List<AdminFacultyRecord>> =
    fetchAdminFacultyRecordsPaged(serverUrl, token, query, status, page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminFacultyRecordsPaged(
    serverUrl: String,
    token: String,
    query: String,
    status: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminFacultyRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/faculty?q=${enc(query.trim())}&status=${enc(status)}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load faculty directory")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { f ->
            AdminFacultyRecord(
                id = f.str("id").orEmpty(),
                facultyId = f.str("faculty_id").orEmpty().ifBlank { f.str("id").orEmpty() },
                fullName = f.str("full_name").orEmpty().ifBlank { "Faculty Member" },
                email = f.str("email").orEmpty(),
                phone = f.str("phone").orEmpty(),
                department = f.str("department").orEmpty().ifBlank { "General Faculty" },
                position = f.str("position").orEmpty().ifBlank { "Instructor" },
                status = f.str("status").orEmpty().ifBlank { "active" },
                classesCount = f.int("classes_count", 0),
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun updateAdminFacultyStatus(
    serverUrl: String,
    token: String,
    facultyId: String,
    status: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/faculty/${enc(facultyId)}/status",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(mapOf("status" to KoJson.Str(status))).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to update faculty status")
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Faculty status updated."
    Result.success(msg)
}

actual suspend fun fetchAdminDepartments(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminDepartmentRecord>> =
    fetchAdminDepartmentsPaged(serverUrl, token, query, page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminDepartmentsPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminDepartmentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/departments?q=${enc(query.trim())}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load departments")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { d ->
            AdminDepartmentRecord(
                id = d.str("id").orEmpty(),
                code = d.str("code").orEmpty(),
                name = d.str("name").orEmpty(),
                headName = d.str("head_name").orEmpty(),
                location = d.str("location").orEmpty(),
                email = d.str("email").orEmpty(),
                phone = d.str("phone").orEmpty(),
                isActive = d.bool("is_active", true),
                coursesCount = d.int("courses_count", 0),
                usersCount = d.int("users_count", 0),
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun createAdminDepartment(
    serverUrl: String,
    token: String,
    code: String,
    name: String,
    headName: String?,
    location: String?,
): Result<AdminDepartmentRecord> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "code" to KoJson.Str(code.trim().uppercase()),
        "name" to KoJson.Str(name.trim()),
    )
    if (!headName.isNullOrBlank()) fields["head_name"] = KoJson.Str(headName.trim())
    if (!location.isNullOrBlank()) fields["location"] = KoJson.Str(location.trim())
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/departments",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to create department")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(
        AdminDepartmentRecord(
            id = d?.str("id").orEmpty().ifBlank { "d-${System.currentTimeMillis()}" },
            code = d?.str("code").orEmpty().ifBlank { code.trim().uppercase() },
            name = d?.str("name").orEmpty().ifBlank { name.trim() },
            headName = d?.str("head_name").orEmpty(),
            location = d?.str("location").orEmpty(),
            isActive = d?.bool("is_active", true) ?: true,
        ),
    )
}

actual suspend fun updateAdminDepartmentActive(
    serverUrl: String,
    token: String,
    departmentId: String,
    isActive: Boolean,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/departments/${enc(departmentId)}",
        method = "PATCH",
        bearerToken = token,
        jsonBody = KoJson.Obj(mapOf("is_active" to KoJson.Bool(isActive))).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to update department")
    Result.success(isActive)
}

actual suspend fun fetchAdminCourses(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminCourseRecord>> =
    fetchAdminCoursesPaged(serverUrl, token, query, page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminCoursesPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminCourseRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/courses?q=${enc(query.trim())}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load courses")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { c ->
            AdminCourseRecord(
                id = c.str("id").orEmpty(),
                code = c.str("code").orEmpty(),
                title = c.str("title").orEmpty(),
                units = c.int("units", 0),
                yearLevel = c.int("year_level", 4),
                isActive = c.bool("is_active", true),
                studentsCount = c.int("students_count", 0),
                subjectsCount = c.int("subjects_count", 0),
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun createAdminRoom(
    serverUrl: String,
    token: String,
    name: String,
    building: String,
    type: String,
    capacity: Int,
): Result<AdminCampusRoom> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "name" to KoJson.Str(name.trim()),
            "building" to KoJson.Str(building.trim()),
            "type" to KoJson.Str(type.trim()),
            "capacity" to KoJson.Num(capacity.toString()),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/rooms",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to add room")
    val r = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(
        AdminCampusRoom(
            id = r?.str("id").orEmpty().ifBlank { "r-${System.currentTimeMillis()}" },
            name = r?.str("name").orEmpty().ifBlank { name.trim() },
            building = r?.str("building").orEmpty().ifBlank { building.trim() },
            type = r?.str("type").orEmpty().ifBlank { type.trim() },
            capacity = r?.int("capacity", capacity) ?: capacity,
            isActive = r?.bool("is_active", true) ?: true,
            classesCount = 0,
        ),
    )
}

actual suspend fun createAdminEvent(
    serverUrl: String,
    token: String,
    title: String,
    category: String,
    location: String,
    maxAttendees: Int,
): Result<AdminUpcomingEvent> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "title" to KoJson.Str(title.trim()),
            "category" to KoJson.Str(category.trim()),
            "location" to KoJson.Str(location.trim()),
            "max_attendees" to KoJson.Num(maxAttendees.toString()),
        ),
    ).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/events",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to create event")
    val ev = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    Result.success(
        AdminUpcomingEvent(
            id = ev?.str("id").orEmpty().ifBlank { "ev-${System.currentTimeMillis()}" },
            title = ev?.str("title").orEmpty().ifBlank { title.trim() },
            category = ev?.str("category").orEmpty().ifBlank { category.trim() },
            location = ev?.str("location").orEmpty().ifBlank { location.trim() },
            startsAt = ev?.str("starts_at").orEmpty().ifBlank { "Upcoming" },
            dayBadge = ev?.str("day_badge").orEmpty().ifBlank { "NEW" },
            monthBadge = ev?.str("month_badge").orEmpty().ifBlank { "EVT" },
            rsvpCount = ev?.int("rsvp_count", 0) ?: 0,
            maxAttendees = ev?.int("max_attendees", maxAttendees) ?: maxAttendees,
        ),
    )
}

actual suspend fun fetchAdminEnrollments(
    serverUrl: String,
    token: String,
    query: String,
    status: String,
): Result<List<AdminEnrollmentRecord>> =
    fetchAdminEnrollmentsPaged(serverUrl, token, query, status, page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminEnrollmentsPaged(
    serverUrl: String,
    token: String,
    query: String,
    status: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminEnrollmentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/enrollments?q=${enc(query.trim())}&status=${enc(status)}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load enrollments")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { e ->
            AdminEnrollmentRecord(
                id = e.str("id").orEmpty(),
                studentName = e.str("student_name").orEmpty().ifBlank { "Student" },
                studentId = e.str("student_id").orEmpty(),
                program = e.str("program").orEmpty(),
                schoolYear = e.str("school_year").orEmpty(),
                semester = e.int("semester", 1),
                yearLevel = e.int("year_level", 1),
                status = e.str("status").orEmpty().ifBlank { "Pending" },
                createdAt = e.str("created_at").orEmpty().ifBlank { "Recently" },
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun fetchAdminStudentDocuments(
    serverUrl: String,
    token: String,
    status: String,
    query: String,
): Result<List<AdminDocumentRecord>> =
    fetchAdminStudentDocumentsPaged(serverUrl, token, status, query, page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminStudentDocumentsPaged(
    serverUrl: String,
    token: String,
    status: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminDocumentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/documents?status=${enc(status)}&q=${enc(query.trim())}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load student documents")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { d ->
            AdminDocumentRecord(
                id = d.str("id").orEmpty(),
                studentName = d.str("student_name").orEmpty().ifBlank { "Student" },
                studentId = d.str("student_id").orEmpty(),
                documentKey = d.str("document_key").orEmpty(),
                documentLabel = d.str("document_label").orEmpty().ifBlank { "Student Document" },
                status = d.str("status").orEmpty().ifBlank { "pending_review" },
                fileName = d.str("file_name").orEmpty(),
                mimeType = d.str("mime_type").orEmpty(),
                rejectionReason = d.str("rejection_reason")?.takeIf { it.isNotBlank() },
                uploadedAt = d.str("uploaded_at").orEmpty().ifBlank { "Recently" },
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun decideAdminStudentDocument(
    serverUrl: String,
    token: String,
    documentId: String,
    decision: String,
    reason: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>("decision" to KoJson.Str(decision))
    if (!reason.isNullOrBlank()) fields["reason"] = KoJson.Str(reason.trim())
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/documents/${enc(documentId)}/decide",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to update document status")
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Document updated."
    Result.success(msg)
}

actual suspend fun fetchAdminHolds(
    serverUrl: String,
    token: String,
    office: String,
    status: String,
): Result<List<AdminHoldRecord>> =
    fetchAdminHoldsPaged(serverUrl, token, office, status, query = "", page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminHoldsPaged(
    serverUrl: String,
    token: String,
    office: String,
    status: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminHoldRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/holds?office=${enc(office)}&status=${enc(status)}&q=${enc(query.trim())}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load student holds")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { h ->
            AdminHoldRecord(
                id = h.str("id").orEmpty(),
                studentName = h.str("student_name").orEmpty().ifBlank { "Student" },
                studentId = h.str("student_id").orEmpty(),
                office = h.str("office").orEmpty(),
                officeLabel = h.str("office_label").orEmpty().ifBlank { h.str("office").orEmpty() },
                severity = h.str("severity").orEmpty().ifBlank { "blocking" },
                title = h.str("title").orEmpty(),
                reason = h.str("reason").orEmpty(),
                status = h.str("status").orEmpty().ifBlank { "active" },
                placedAt = h.str("placed_at").orEmpty().ifBlank { "Recently" },
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun releaseAdminHold(
    serverUrl: String,
    token: String,
    holdId: String,
    note: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>()
    if (!note.isNullOrBlank()) fields["note"] = KoJson.Str(note.trim())
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/holds/${enc(holdId)}/release",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to release hold")
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Hold released."
    Result.success(msg)
}

actual suspend fun fetchAdminPayments(
    serverUrl: String,
    token: String,
    query: String,
): Result<List<AdminPaymentRecord>> =
    fetchAdminPaymentsPaged(serverUrl, token, query, page = 1, perPage = 40).map { it.items }

actual suspend fun fetchAdminPaymentsPaged(
    serverUrl: String,
    token: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminPageResult<AdminPaymentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/payments?q=${enc(query.trim())}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load payments")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val list = root?.arr("data").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map { p ->
            AdminPaymentRecord(
                id = p.str("id").orEmpty(),
                studentName = p.str("student_name").orEmpty().ifBlank { "Student" },
                studentId = p.str("student_id").orEmpty(),
                receiptNumber = p.str("receipt_number").orEmpty(),
                paymentMethod = p.str("payment_method").orEmpty().ifBlank { "Cash" },
                amount = p.double("amount", 0.0),
                status = p.str("status").orEmpty().ifBlank { "Paid" },
                paidAt = p.str("paid_at").orEmpty().ifBlank { "Recent" },
                transactionId = p.str("transaction_id").orEmpty(),
                originKey = p.str("origin_key").orEmpty().ifBlank { "cashier_web" },
                originLabel = p.str("origin_label").orEmpty().ifBlank { "Cashier Desk" },
                originDetail = p.str("origin_detail").orEmpty(),
                cashierName = p.str("cashier_name").orEmpty().ifBlank { "System" },
                primaryCategoryLabel = p.str("primary_category_label").orEmpty().ifBlank { "Tuition Fee" },
                description = p.str("description").orEmpty(),
            )
        }
    Result.success(AdminPageResult(list, parseAdminPageMeta(root, list.size, page, perPage)))
}

actual suspend fun recordAdminTuitionPayment(
    serverUrl: String,
    token: String,
    studentQuery: String,
    amount: Double,
    paymentMethod: String,
    referenceNumber: String?,
    remarks: String?,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "student_query" to KoJson.Str(studentQuery.trim()),
        "amount" to KoJson.Num(amount.toString()),
        "payment_method" to KoJson.Str(paymentMethod.trim()),
    )
    if (!referenceNumber.isNullOrBlank()) fields["reference_number"] = KoJson.Str(referenceNumber.trim())
    if (!remarks.isNullOrBlank()) fields["remarks"] = KoJson.Str(remarks.trim())
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/payments",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to record tuition payment")
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Payment recorded."
    Result.success(msg)
}

actual suspend fun toggleAdminMaintenanceMode(
    serverUrl: String,
    token: String,
    enabled: Boolean,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/maintenance",
        method = "PATCH",
        bearerToken = token,
        jsonBody = KoJson.Obj(mapOf("enabled" to KoJson.Bool(enabled))).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to toggle maintenance mode")
    Result.success(enabled)
}

private fun parseScheduleRecord(r: KoJson.Obj): AdminScheduleRecord = AdminScheduleRecord(
    id = r.str("id").orEmpty(),
    classId = r.str("class_id").orEmpty(),
    day = r.str("day").orEmpty().ifBlank { "TBA" },
    dayShort = r.str("day_short").orEmpty().ifBlank { "TBA" },
    startTime = r.str("start_time").orEmpty().ifBlank { "TBA" },
    endTime = r.str("end_time").orEmpty(),
    timeRange = r.str("time_range").orEmpty().ifBlank { "Schedule TBA" },
    subjectCode = r.str("subject_code").orEmpty().ifBlank { "CLASS" },
    subjectTitle = r.str("subject_title").orEmpty().ifBlank { "Class" },
    section = r.str("section").orEmpty().ifBlank { "Section A" },
    facultyName = r.str("faculty_name").orEmpty().ifBlank { "TBA" },
    roomName = r.str("room_name").orEmpty().ifBlank { "TBA" },
    building = r.str("building").orEmpty(),
    deliveryMode = r.str("delivery_mode").orEmpty().ifBlank { "Face to Face" },
    enrolledCount = r.int("enrolled_count", 0),
    capacity = r.int("capacity", 40),
    roomId = r.str("room_id").orEmpty(),
    startTime24 = r.str("start_time_24").orEmpty().ifBlank { "09:00" },
    endTime24 = r.str("end_time_24").orEmpty().ifBlank { "10:30" },
    deliveryModeRaw = r.str("delivery_mode_raw").orEmpty().ifBlank { "face_to_face" },
    status = r.str("status").orEmpty().ifBlank { "active" },
    facultyId = r.str("faculty_id").orEmpty(),
)

actual suspend fun fetchAdminSchedules(
    serverUrl: String,
    token: String,
    query: String,
    day: String,
): Result<List<AdminScheduleRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val q = URLEncoder.encode(query.trim(), "UTF-8")
    val d = URLEncoder.encode(day.trim(), "UTF-8")
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/schedules?q=$q&day=$d",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load campus schedules")
    val rows = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data")?.filterIsInstance<KoJson.Obj>().orEmpty()
    Result.success(rows.map(::parseScheduleRecord))
}

actual suspend fun fetchAdminRoomSchedules(
    serverUrl: String,
    token: String,
    roomId: String,
    query: String,
    day: String,
): Result<AdminRoomSchedulesPayload> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val params = buildList {
        if (roomId.isNotBlank()) add("room_id=${URLEncoder.encode(roomId.trim(), "UTF-8")}")
        if (query.isNotBlank()) add("q=${URLEncoder.encode(query.trim(), "UTF-8")}")
        if (day.isNotBlank()) add("day=${URLEncoder.encode(day.trim(), "UTF-8")}")
    }.joinToString("&")
    val url = if (params.isNotBlank()) "$cleanBase/api/v1/admin/records/room-schedules?$params" else "$cleanBase/api/v1/admin/records/room-schedules"
    val res = executeApiRequest(
        endpoint = url,
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load room schedules")
    val dataObj = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
    val rooms = dataObj?.arr("rooms")?.filterIsInstance<KoJson.Obj>().orEmpty().map { rm ->
        AdminRoomScheduleSummary(
            id = rm.str("id").orEmpty(),
            name = rm.str("name").orEmpty().ifBlank { "Room" },
            building = rm.str("building").orEmpty().ifBlank { "Main Campus" },
            type = rm.str("type").orEmpty().ifBlank { "Classroom" },
            capacity = rm.int("capacity", 0),
            isActive = rm.bool("is_active", true),
            slotsCount = rm.int("slots_count", 0),
        )
    }
    val schedules = dataObj?.arr("schedules")?.filterIsInstance<KoJson.Obj>().orEmpty().map(::parseScheduleRecord)
    Result.success(AdminRoomSchedulesPayload(rooms = rooms, schedules = schedules))
}

actual suspend fun updateAdminSchedule(
    serverUrl: String,
    token: String,
    scheduleId: String,
    payload: AdminScheduleUpdatePayload,
): Result<AdminScheduleRecord> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "day_of_week" to KoJson.Str(payload.dayOfWeek),
        "start_time" to KoJson.Str(payload.startTime24),
        "end_time" to KoJson.Str(payload.endTime24),
        "delivery_mode" to KoJson.Str(payload.deliveryMode),
        "status" to KoJson.Str(payload.status),
        "force" to KoJson.Bool(payload.force),
    )
    val roomInt = payload.roomId?.trim()?.toIntOrNull()
    if (roomInt != null && payload.deliveryMode == "face_to_face") {
        fields["room_id"] = KoJson.Num(roomInt.toString())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/schedules/${URLEncoder.encode(scheduleId, "UTF-8")}",
        method = "PATCH",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code == 409) {
        val bodyObj = parseKoJson(res.body) as? KoJson.Obj
        val cType = bodyObj?.str("conflict_type").orEmpty().ifBlank { "room" }
        val msg = bodyObj?.str("message") ?: "Schedule conflict detected."
        return@withContext Result.failure(IllegalStateException("CONFLICT:$cType:$msg"))
    }
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to update schedule")
    val obj = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing updated schedule payload"))
    Result.success(parseScheduleRecord(obj))
}

actual suspend fun createAdminSchedule(
    serverUrl: String,
    token: String,
    payload: AdminScheduleCreatePayload,
): Result<AdminScheduleRecord> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val classIdInt = payload.classId.trim().toIntOrNull()
        ?: return@withContext Result.failure(IllegalArgumentException("Select a valid class to schedule."))
    val fields = linkedMapOf<String, KoJson>(
        "class_id" to KoJson.Num(classIdInt.toString()),
        "day_of_week" to KoJson.Str(payload.dayOfWeek),
        "start_time" to KoJson.Str(payload.startTime24),
        "end_time" to KoJson.Str(payload.endTime24),
        "delivery_mode" to KoJson.Str(payload.deliveryMode),
        "status" to KoJson.Str(payload.status),
        "force" to KoJson.Bool(payload.force),
    )
    val roomInt = payload.roomId?.trim()?.toIntOrNull()
    if (roomInt != null && payload.deliveryMode == "face_to_face") {
        fields["room_id"] = KoJson.Num(roomInt.toString())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/schedules",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code == 409) {
        val bodyObj = parseKoJson(res.body) as? KoJson.Obj
        val cType = bodyObj?.str("conflict_type").orEmpty().ifBlank { "room" }
        val msg = bodyObj?.str("message") ?: "Schedule conflict detected."
        return@withContext Result.failure(IllegalStateException("CONFLICT:$cType:$msg"))
    }
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to create schedule slot")
    val obj = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing created schedule payload"))
    Result.success(parseScheduleRecord(obj))
}

actual suspend fun deleteAdminSchedule(
    serverUrl: String,
    token: String,
    scheduleId: String,
): Result<Boolean> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/schedules/${URLEncoder.encode(scheduleId, "UTF-8")}",
        method = "DELETE",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to remove schedule slot")
    Result.success(true)
}

private fun parseAdminStudentDetail(d: KoJson.Obj): AdminStudentDetail {
    val holds = d.arr("active_holds")?.filterIsInstance<KoJson.Obj>()?.map { h ->
        AdminStudentHoldBadge(
            id = h.str("id").orEmpty(),
            title = h.str("title").orEmpty().ifBlank { "Hold" },
            office = h.str("office").orEmpty(),
            severity = h.str("severity").orEmpty().ifBlank { "blocking" },
        )
    }.orEmpty()
    val classes = d.arr("enrolled_classes")?.filterIsInstance<KoJson.Obj>()?.map { c ->
        AdminStudentEnrolledClass(
            classId = c.str("class_id").orEmpty(),
            subjectCode = c.str("subject_code").orEmpty(),
            subjectTitle = c.str("subject_title").orEmpty(),
            section = c.str("section").orEmpty(),
            facultyName = c.str("faculty_name").orEmpty().ifBlank { "TBA" },
            roomName = c.str("room_name").orEmpty().ifBlank { "TBA" },
            scheduleSummary = c.str("schedule_summary").orEmpty().ifBlank { "Schedule TBA" },
        )
    }.orEmpty()
    val payments = d.arr("recent_payments")?.filterIsInstance<KoJson.Obj>()?.map { p ->
        AdminStudentPaymentMini(
            id = p.str("id").orEmpty(),
            receiptNumber = p.str("receipt_number").orEmpty(),
            amount = p.double("amount", 0.0),
            paymentMethod = p.str("payment_method").orEmpty(),
            paidAt = p.str("paid_at").orEmpty(),
        )
    }.orEmpty()
    val docs = d.arr("documents")?.filterIsInstance<KoJson.Obj>()?.map { doc ->
        AdminStudentDocMini(
            id = doc.str("id").orEmpty(),
            label = doc.str("label").orEmpty(),
            status = doc.str("status").orEmpty(),
        )
    }.orEmpty()
    val linkedUserObj = d.obj("linked_user")
    val linkedUser = linkedUserObj?.let { u ->
        AdminStudentLinkedUser(
            id = u.str("id").orEmpty(),
            name = u.str("name").orEmpty(),
            email = u.str("email").orEmpty(),
            roleLabel = u.str("role_label").orEmpty().ifBlank { "Student" },
            isSuspended = u.bool("is_suspended", false),
            emailVerified = u.bool("email_verified", true),
        )
    }
    return AdminStudentDetail(
        id = d.str("id").orEmpty(),
        studentId = d.str("student_id").orEmpty(),
        fullName = d.str("full_name").orEmpty(),
        email = d.str("email").orEmpty(),
        phone = d.str("phone").orEmpty(),
        program = d.str("program").orEmpty(),
        programTitle = d.str("program_title").orEmpty().ifBlank { d.str("program").orEmpty() },
        yearLevel = d.str("year_level").orEmpty(),
        status = d.str("status").orEmpty().ifBlank { "Enrolled" },
        isCleared = d.bool("is_cleared", true),
        overallTuition = d.double("overall_tuition", 0.0),
        totalPaid = d.double("total_paid", 0.0),
        balance = d.double("balance", 0.0),
        collectionPercent = d.int("collection_percent", 100),
        activeHolds = holds,
        enrolledClasses = classes,
        recentPayments = payments,
        documents = docs,
        lrn = d.str("lrn").orEmpty(),
        firstName = d.str("first_name").orEmpty(),
        middleName = d.str("middle_name").orEmpty(),
        lastName = d.str("last_name").orEmpty(),
        suffix = d.str("suffix").orEmpty(),
        studentType = d.str("student_type").orEmpty().ifBlank { "college" },
        studentTypeLabel = d.str("student_type_label").orEmpty().ifBlank { "College Student" },
        courseId = d.str("course_id").orEmpty(),
        academicYear = d.int("academic_year", 1),
        statusKey = d.str("status_key").orEmpty().ifBlank { "enrolled" },
        shsTrack = d.str("shs_track").orEmpty(),
        shsStrand = d.str("shs_strand").orEmpty(),
        scholarshipType = d.str("scholarship_type").orEmpty(),
        scholarshipDetails = d.str("scholarship_details").orEmpty(),
        remarks = d.str("remarks").orEmpty(),
        birthDate = d.str("birth_date").orEmpty(),
        birthDateLabel = d.str("birth_date_label").orEmpty(),
        age = d.int("age", 0),
        gender = d.str("gender").orEmpty(),
        civilStatus = d.str("civil_status").orEmpty(),
        nationality = d.str("nationality").orEmpty(),
        religion = d.str("religion").orEmpty(),
        address = d.str("address").orEmpty(),
        cityOfOrigin = d.str("city_of_origin").orEmpty(),
        provinceOfOrigin = d.str("province_of_origin").orEmpty(),
        birthplace = d.str("birthplace").orEmpty(),
        bloodType = d.str("blood_type").orEmpty(),
        currentAddress = d.str("current_address").orEmpty(),
        permanentAddress = d.str("permanent_address").orEmpty(),
        hobbies = d.str("hobbies").orEmpty(),
        specialSkills = d.str("special_skills").orEmpty(),
        emergencyContactName = d.str("emergency_contact_name").orEmpty(),
        emergencyContactPhone = d.str("emergency_contact_phone").orEmpty(),
        emergencyContactRelationship = d.str("emergency_contact_relationship").orEmpty(),
        emergencyContactAddress = d.str("emergency_contact_address").orEmpty(),
        facebook = d.str("facebook").orEmpty(),
        fatherName = d.str("father_name").orEmpty(),
        fatherOccupation = d.str("father_occupation").orEmpty(),
        fatherContact = d.str("father_contact").orEmpty(),
        fatherEmail = d.str("father_email").orEmpty(),
        motherName = d.str("mother_name").orEmpty(),
        motherOccupation = d.str("mother_occupation").orEmpty(),
        motherContact = d.str("mother_contact").orEmpty(),
        motherEmail = d.str("mother_email").orEmpty(),
        guardianName = d.str("guardian_name").orEmpty(),
        guardianRelationship = d.str("guardian_relationship").orEmpty(),
        guardianContact = d.str("guardian_contact").orEmpty(),
        guardianEmail = d.str("guardian_email").orEmpty(),
        familyAddress = d.str("family_address").orEmpty(),
        elementarySchool = d.str("elementary_school").orEmpty(),
        elementaryYearGraduated = d.str("elementary_year_graduated").orEmpty(),
        juniorHighSchool = d.str("junior_high_school").orEmpty(),
        juniorHighYearGraduated = d.str("junior_high_year_graduated").orEmpty(),
        seniorHighSchool = d.str("senior_high_school").orEmpty(),
        seniorHighYearGraduated = d.str("senior_high_year_graduated").orEmpty(),
        collegeSchool = d.str("college_school").orEmpty(),
        collegeCourse = d.str("college_course").orEmpty(),
        collegeYearGraduated = d.str("college_year_graduated").orEmpty(),
        linkedUser = linkedUser,
    )
}

actual suspend fun fetchAdminStudentDetail(
    serverUrl: String,
    token: String,
    studentId: String,
): Result<AdminStudentDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/students/${URLEncoder.encode(studentId, "UTF-8")}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load student details")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing student detail payload"))
    Result.success(parseAdminStudentDetail(d))
}

actual suspend fun updateAdminStudentRecord(
    serverUrl: String,
    token: String,
    studentDbId: String,
    payload: AdminStudentUpdatePayload,
): Result<AdminStudentDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>(
        "first_name" to KoJson.Str(payload.firstName.trim()),
        "middle_name" to KoJson.Str(payload.middleName.trim()),
        "last_name" to KoJson.Str(payload.lastName.trim()),
        "suffix" to KoJson.Str(payload.suffix.trim()),
        "student_id" to KoJson.Str(payload.studentId.trim()),
        "lrn" to KoJson.Str(payload.lrn.trim()),
        "student_type" to KoJson.Str(payload.studentType.trim().lowercase().ifBlank { "college" }),
        "status" to KoJson.Str(payload.status.trim().lowercase().ifBlank { "enrolled" }),
        "scholarship_type" to KoJson.Str(payload.scholarshipType.trim()),
        "scholarship_details" to KoJson.Str(payload.scholarshipDetails.trim()),
        "remarks" to KoJson.Str(payload.remarks.trim()),
        "email" to KoJson.Str(payload.email.trim()),
        "phone" to KoJson.Str(payload.phone.trim()),
        "gender" to KoJson.Str(payload.gender.trim()),
        "civil_status" to KoJson.Str(payload.civilStatus.trim()),
        "nationality" to KoJson.Str(payload.nationality.trim()),
        "religion" to KoJson.Str(payload.religion.trim()),
        "address" to KoJson.Str(payload.address.trim()),
        "city_of_origin" to KoJson.Str(payload.cityOfOrigin.trim()),
        "province_of_origin" to KoJson.Str(payload.provinceOfOrigin.trim()),
        "birthplace" to KoJson.Str(payload.birthplace.trim()),
        "blood_type" to KoJson.Str(payload.bloodType.trim()),
        "current_address" to KoJson.Str(payload.currentAddress.trim()),
        "permanent_address" to KoJson.Str(payload.permanentAddress.trim()),
        "emergency_contact_name" to KoJson.Str(payload.emergencyContactName.trim()),
        "emergency_contact_phone" to KoJson.Str(payload.emergencyContactPhone.trim()),
        "emergency_contact_relationship" to KoJson.Str(payload.emergencyContactRelationship.trim()),
        "emergency_contact_address" to KoJson.Str(payload.emergencyContactAddress.trim()),
        "facebook" to KoJson.Str(payload.facebook.trim()),
        "father_name" to KoJson.Str(payload.fatherName.trim()),
        "father_occupation" to KoJson.Str(payload.fatherOccupation.trim()),
        "father_contact" to KoJson.Str(payload.fatherContact.trim()),
        "mother_name" to KoJson.Str(payload.motherName.trim()),
        "mother_occupation" to KoJson.Str(payload.motherOccupation.trim()),
        "mother_contact" to KoJson.Str(payload.motherContact.trim()),
        "guardian_name" to KoJson.Str(payload.guardianName.trim()),
        "guardian_relationship" to KoJson.Str(payload.guardianRelationship.trim()),
        "guardian_contact" to KoJson.Str(payload.guardianContact.trim()),
        "family_address" to KoJson.Str(payload.familyAddress.trim()),
        "elementary_school" to KoJson.Str(payload.elementarySchool.trim()),
        "elementary_year_graduated" to KoJson.Str(payload.elementaryYearGraduated.trim()),
        "junior_high_school" to KoJson.Str(payload.juniorHighSchool.trim()),
        "junior_high_year_graduated" to KoJson.Str(payload.juniorHighYearGraduated.trim()),
        "senior_high_school" to KoJson.Str(payload.seniorHighSchool.trim()),
        "senior_high_year_graduated" to KoJson.Str(payload.seniorHighYearGraduated.trim()),
        "college_school" to KoJson.Str(payload.collegeSchool.trim()),
        "college_course" to KoJson.Str(payload.collegeCourse.trim()),
        "college_year_graduated" to KoJson.Str(payload.collegeYearGraduated.trim()),
    )
    if (payload.birthDate.isNotBlank()) {
        fields["birth_date"] = KoJson.Str(payload.birthDate.trim())
    }
    payload.courseId.trim().toIntOrNull()?.let { cid ->
        fields["course_id"] = KoJson.Num(cid.toString())
    }
    payload.academicYear?.let { yr ->
        fields["academic_year"] = KoJson.Num(yr.toString())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/students/${enc(studentDbId)}",
        method = "PUT",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to update student record")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing updated student payload"))
    Result.success(parseAdminStudentDetail(d))
}

actual suspend fun fetchAdminClassDetail(
    serverUrl: String,
    token: String,
    classId: String,
): Result<AdminClassDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/classes/${URLEncoder.encode(classId, "UTF-8")}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load class details")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing class detail payload"))
    val slots = d.arr("schedules")?.filterIsInstance<KoJson.Obj>()?.map { s ->
        AdminClassScheduleSlot(
            id = s.str("id").orEmpty(),
            day = s.str("day").orEmpty(),
            timeRange = s.str("time_range").orEmpty(),
            roomName = s.str("room_name").orEmpty().ifBlank { "TBA" },
            building = s.str("building").orEmpty(),
            deliveryMode = s.str("delivery_mode").orEmpty().ifBlank { "Face to Face" },
        )
    }.orEmpty()
    val roster = d.arr("roster")?.filterIsInstance<KoJson.Obj>()?.map { r ->
        AdminClassRosterStudent(
            id = r.str("id").orEmpty(),
            studentId = r.str("student_id").orEmpty(),
            fullName = r.str("full_name").orEmpty(),
            program = r.str("program").orEmpty(),
            status = r.str("status").orEmpty().ifBlank { "Enrolled" },
        )
    }.orEmpty()
    Result.success(
        AdminClassDetail(
            id = d.str("id").orEmpty(),
            subjectCode = d.str("subject_code").orEmpty(),
            subjectTitle = d.str("subject_title").orEmpty(),
            section = d.str("section").orEmpty(),
            schoolYear = d.str("school_year").orEmpty(),
            semester = d.int("semester", 1),
            deliveryMode = d.str("delivery_mode").orEmpty().ifBlank { "Face to Face" },
            facultyName = d.str("faculty_name").orEmpty().ifBlank { "TBA" },
            facultyEmail = d.str("faculty_email").orEmpty(),
            roomName = d.str("room_name").orEmpty().ifBlank { "TBA" },
            building = d.str("building").orEmpty(),
            enrolledCount = d.int("enrolled_count", 0),
            capacity = d.int("capacity", 40),
            fillPercent = d.int("fill_percent", 0),
            scheduleSummary = d.str("schedule_summary").orEmpty().ifBlank { "Schedule TBA" },
            schedules = slots,
            roster = roster,
        ),
    )
}

private fun parseAdminUserDetail(d: KoJson.Obj): AdminUserDetail {
    val tokens = d.arr("tokens")?.filterIsInstance<KoJson.Obj>()?.map { t ->
        AdminUserTokenSummary(
            id = t.str("id").orEmpty(),
            name = t.str("name").orEmpty().ifBlank { "Device Token" },
            lastUsedAt = t.str("last_used_at").orEmpty().ifBlank { "Never used" },
            createdAt = t.str("created_at").orEmpty(),
        )
    }.orEmpty()
    val linked = d.obj("linked_student")?.let { st ->
        AdminUserLinkedStudent(
            id = st.str("id").orEmpty(),
            studentId = st.str("student_id").orEmpty(),
            fullName = st.str("full_name").orEmpty(),
            program = st.str("program").orEmpty(),
        )
    }
    return AdminUserDetail(
        id = d.str("id").orEmpty(),
        name = d.str("name").orEmpty().ifBlank { "User" },
        email = d.str("email").orEmpty(),
        role = d.str("role").orEmpty().ifBlank { "user" },
        roleLabel = d.str("role_label").orEmpty().ifBlank { "User" },
        phone = d.str("phone").orEmpty(),
        departmentId = d.str("department_id").orEmpty(),
        department = d.str("department").orEmpty(),
        position = d.str("position").orEmpty(),
        address = d.str("address").orEmpty(),
        bio = d.str("bio").orEmpty(),
        isOnline = d.bool("is_online", false),
        isSuspended = d.bool("is_suspended", false),
        isDeleted = d.bool("is_deleted", false),
        emailVerified = d.bool("email_verified", true),
        twoFactorEnabled = d.bool("two_factor_enabled", false),
        mfaConfigured = d.bool("mfa_configured", false),
        activeTokens = d.int("active_tokens", tokens.size),
        tokens = tokens,
        createdAt = d.str("created_at").orEmpty(),
        lastActiveAt = d.str("last_active_at").orEmpty().ifBlank { "Never" },
        linkedStudent = linked,
        canEdit = d.bool("can_edit", true),
        canChangeRole = d.bool("can_change_role", true),
        canDelete = d.bool("can_delete", false),
        canManageAccess = d.bool("can_manage_access", true),
    )
}

actual suspend fun fetchAdminUserOptions(
    serverUrl: String,
    token: String,
): Result<AdminUserManagementOptions> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/options",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load user management options")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing user options payload"))
    val roles = d.arr("roles")?.filterIsInstance<KoJson.Obj>()?.map { r ->
        AdminUserRoleOption(
            value = r.str("value").orEmpty(),
            label = r.str("label").orEmpty(),
            group = r.str("group").orEmpty().ifBlank { "Staff" },
        )
    }.orEmpty()
    val departments = d.arr("departments")?.filterIsInstance<KoJson.Obj>()?.map { dept ->
        AdminUserDepartmentOption(
            id = dept.str("id").orEmpty(),
            code = dept.str("code").orEmpty(),
            name = dept.str("name").orEmpty(),
        )
    }.orEmpty()
    Result.success(
        AdminUserManagementOptions(
            roles = roles,
            departments = departments,
            canCreate = d.bool("can_create", roles.isNotEmpty()),
        ),
    )
}

actual suspend fun fetchAdminUserDetail(
    serverUrl: String,
    token: String,
    userId: String,
): Result<AdminUserDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/${enc(userId)}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load user details")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing user detail payload"))
    Result.success(parseAdminUserDetail(d))
}

private fun buildUserSaveJson(payload: AdminUserSavePayload): String {
    val fields = linkedMapOf<String, KoJson>(
        "name" to KoJson.Str(payload.name.trim()),
        "email" to KoJson.Str(payload.email.trim()),
        "role" to KoJson.Str(payload.role.trim()),
        "email_verified" to KoJson.Bool(payload.emailVerified),
    )
    payload.password?.takeIf { it.isNotBlank() }?.let { fields["password"] = KoJson.Str(it) }
    payload.phone?.let { fields["phone"] = KoJson.Str(it.trim()) }
    payload.departmentId?.trim()?.toIntOrNull()?.let { deptId ->
        fields["department_id"] = KoJson.Num(deptId.toString())
    }
    payload.department?.let { fields["department"] = KoJson.Str(it.trim()) }
    payload.position?.let { fields["position"] = KoJson.Str(it.trim()) }
    payload.address?.let { fields["address"] = KoJson.Str(it.trim()) }
    payload.bio?.let { fields["bio"] = KoJson.Str(it.trim()) }
    payload.twoFactorEnabled?.let { fields["security_two_factor_enabled"] = KoJson.Bool(it) }
    return KoJson.Obj(fields).toJsonText()
}

actual suspend fun createAdminUser(
    serverUrl: String,
    token: String,
    payload: AdminUserSavePayload,
): Result<AdminUserDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users",
        method = "POST",
        bearerToken = token,
        jsonBody = buildUserSaveJson(payload),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to create user account")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing created user payload"))
    Result.success(parseAdminUserDetail(d))
}

actual suspend fun updateAdminUser(
    serverUrl: String,
    token: String,
    userId: String,
    payload: AdminUserSavePayload,
): Result<AdminUserDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/${enc(userId)}",
        method = "PUT",
        bearerToken = token,
        jsonBody = buildUserSaveJson(payload),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to update user account")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing updated user payload"))
    Result.success(parseAdminUserDetail(d))
}

actual suspend fun archiveAdminUser(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/${enc(userId)}",
        method = "DELETE",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to archive user account")
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "User archived."
    Result.success(msg)
}

actual suspend fun restoreAdminUser(
    serverUrl: String,
    token: String,
    userId: String,
): Result<AdminUserDetail> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/${enc(userId)}/restore",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to restore user account")
    val d = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing restored user payload"))
    Result.success(parseAdminUserDetail(d))
}

actual suspend fun resetAdminUserTwoFactor(
    serverUrl: String,
    token: String,
    userId: String,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/users/${enc(userId)}/reset-2fa",
        method = "POST",
        bearerToken = token,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to reset two-factor authentication")
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Two-factor authentication reset."
    Result.success(msg)
}

internal fun parseAdminTuitionQueueItem(obj: KoJson.Obj): AdminTuitionUpdateQueueItem {
    val receipts = obj.arr("receipts").filterIsInstance<KoJson.Obj>().mapIndexed { idx, r ->
        AdminTuitionReceiptAttachment(
            id = r.str("id")?.toLongOrNull() ?: (idx + 1L),
            receiptNumber = r.str("receipt_number")?.trim().orEmpty(),
            amount = r.str("amount")?.toDoubleOrNull(),
            fileName = r.str("file_name")?.trim()?.takeIf { it.isNotEmpty() },
            mimeType = r.str("mime_type")?.trim()?.takeIf { it.isNotEmpty() },
            imageUrl = r.str("image_url")?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
    val reqId = obj.str("id")?.toLongOrNull() ?: 0L
    return AdminTuitionUpdateQueueItem(
        id = reqId,
        approvalId = obj.str("approval_id")?.trim()?.ifEmpty { "TUR-$reqId" } ?: "TUR-$reqId",
        studentName = obj.str("student_name")?.trim()?.ifEmpty { "Student" } ?: "Student",
        studentId = obj.str("student_id")?.trim()?.ifEmpty { "—" } ?: "—",
        schoolYear = obj.str("school_year")?.trim().orEmpty(),
        semester = obj.int("semester", 1),
        concernType = obj.str("concern_type")?.trim()?.ifEmpty { "missing_payment" } ?: "missing_payment",
        amount = obj.str("amount")?.toDoubleOrNull(),
        receiptNumber = obj.str("receipt_number")?.trim()?.takeIf { it.isNotEmpty() },
        details = obj.str("details")?.trim().orEmpty(),
        status = obj.str("status")?.trim()?.ifEmpty { "pending" } ?: "pending",
        resolutionNote = obj.str("resolution_note")?.trim()?.takeIf { it.isNotEmpty() },
        reviewerName = obj.str("reviewer_name")?.trim()?.takeIf { it.isNotEmpty() },
        submittedAt = obj.str("submitted_at")?.trim()?.ifEmpty { "Recently" } ?: "Recently",
        overallTuition = obj.str("overall_tuition")?.toDoubleOrNull(),
        paidBefore = obj.str("paid_before")?.toDoubleOrNull(),
        balanceBefore = obj.str("balance_before")?.toDoubleOrNull(),
        receipts = receipts,
    )
}

internal fun parseAdminTuitionQueuePage(root: KoJson.Obj, page: Int = 1, perPage: Int = 30): AdminTuitionUpdateQueuePage {
    val data = root.obj("data") ?: root
    val sum = data.obj("summary")
    val requests = data.arr("requests").filterIsInstance<KoJson.Obj>().map(::parseAdminTuitionQueueItem)
    return AdminTuitionUpdateQueuePage(
        currency = data.str("currency")?.trim()?.ifEmpty { "₱" } ?: "₱",
        summary = AdminTuitionUpdateQueueSummary(
            total = sum?.int("total", requests.size) ?: requests.size,
            open = sum?.int("open", requests.count { it.isOpen }) ?: requests.count { it.isOpen },
            pending = sum?.int("pending", requests.count { it.status == "pending" }) ?: requests.count { it.status == "pending" },
            inReview = sum?.int("in_review", requests.count { it.status == "in_review" }) ?: requests.count { it.status == "in_review" },
            resolved = sum?.int("resolved", requests.count { it.status == "resolved" }) ?: requests.count { it.status == "resolved" },
            rejected = sum?.int("rejected", requests.count { it.status == "rejected" }) ?: requests.count { it.status == "rejected" },
        ),
        requests = requests,
        meta = parseAdminPageMeta(root, requests.size, page, perPage),
    )
}

actual suspend fun fetchAdminTuitionUpdateRequests(
    serverUrl: String,
    token: String,
    status: String,
    query: String,
    page: Int,
    perPage: Int,
): Result<AdminTuitionUpdateQueuePage> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/tuition-update-requests?status=${enc(status)}&q=${enc(query.trim())}&page=$page&per_page=$perPage",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load tuition update requests")
    val root = parseKoJson(res.body) as? KoJson.Obj
        ?: return@withContext Result.failure(IllegalStateException("Invalid tuition queue payload"))
    Result.success(parseAdminTuitionQueuePage(root, page, perPage))
}

actual suspend fun approveAdminTuitionUpdateRequest(
    serverUrl: String,
    token: String,
    requestId: Long,
    approvedAmount: Double?,
    paymentMethod: String?,
    referenceNumber: String?,
    note: String?,
): Result<AdminTuitionApproveResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = linkedMapOf<String, KoJson>()
    if (approvedAmount != null && approvedAmount > 0.0) {
        fields["approved_amount"] = KoJson.Num(approvedAmount.toString())
    }
    if (!paymentMethod.isNullOrBlank()) fields["payment_method"] = KoJson.Str(paymentMethod.trim())
    if (!referenceNumber.isNullOrBlank()) fields["reference_number"] = KoJson.Str(referenceNumber.trim())
    if (!note.isNullOrBlank()) fields["note"] = KoJson.Str(note.trim())

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/tuition-update-requests/$requestId/approve",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to approve tuition update request")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val data = root?.obj("data")
    val updatedReq = data?.obj("request")?.let(::parseAdminTuitionQueueItem)
    Result.success(
        AdminTuitionApproveResult(
            message = root?.str("message")?.ifBlank { "Tuition update request approved." } ?: "Tuition update request approved.",
            request = updatedReq,
            deductedAmount = data?.str("deducted_amount")?.toDoubleOrNull() ?: (approvedAmount ?: 0.0),
            balanceAfter = data?.str("balance_after")?.toDoubleOrNull(),
            transactionNumber = data?.str("transaction_number")?.takeIf { it.isNotBlank() },
        ),
    )
}

actual suspend fun rejectAdminTuitionUpdateRequest(
    serverUrl: String,
    token: String,
    requestId: Long,
    note: String,
): Result<AdminTuitionUpdateQueueItem> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(mapOf("note" to KoJson.Str(note.trim()))).toJsonText()
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/tuition-update-requests/$requestId/reject",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to return tuition update request")
    val root = parseKoJson(res.body) as? KoJson.Obj
    val reqObj = root?.obj("data")?.obj("request")
        ?: return@withContext Result.failure(IllegalStateException("Missing returned tuition request payload"))
    Result.success(parseAdminTuitionQueueItem(reqObj))
}

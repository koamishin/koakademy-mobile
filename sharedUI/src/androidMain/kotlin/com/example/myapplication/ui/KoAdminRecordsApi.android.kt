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
import com.example.myapplication.portal.AdminPaymentRecord
import com.example.myapplication.portal.AdminScheduleRecord
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.portal.AdminStudentDocMini
import com.example.myapplication.portal.AdminStudentEnrolledClass
import com.example.myapplication.portal.AdminStudentHoldBadge
import com.example.myapplication.portal.AdminStudentPaymentMini
import com.example.myapplication.portal.AdminUpcomingEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder

private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

actual suspend fun fetchAdminFacultyRecords(
    serverUrl: String,
    token: String,
    query: String,
    status: String,
): Result<List<AdminFacultyRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/faculty?q=${enc(query.trim())}&status=${enc(status)}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load faculty directory")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
    Result.success(list)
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
): Result<List<AdminDepartmentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/departments?q=${enc(query.trim())}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load departments")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
    Result.success(list)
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
): Result<List<AdminCourseRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/courses?q=${enc(query.trim())}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load courses")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
    Result.success(list)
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
): Result<List<AdminEnrollmentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/enrollments?q=${enc(query.trim())}&status=${enc(status)}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load enrollments")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
    Result.success(list)
}

actual suspend fun fetchAdminStudentDocuments(
    serverUrl: String,
    token: String,
    status: String,
    query: String,
): Result<List<AdminDocumentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/documents?status=${enc(status)}&q=${enc(query.trim())}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load student documents")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
    Result.success(list)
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
): Result<List<AdminHoldRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/holds?office=${enc(office)}&status=${enc(status)}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load student holds")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
    Result.success(list)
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
): Result<List<AdminPaymentRecord>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/records/payments?q=${enc(query.trim())}",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) return@withContext apiFailureResult(res, "Failed to load payments")
    val list = (parseKoJson(res.body) as? KoJson.Obj)?.arr("data").orEmpty()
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
            )
        }
    Result.success(list)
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
    Result.success(
        rows.map { r ->
            AdminScheduleRecord(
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
            )
        },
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
    Result.success(
        AdminStudentDetail(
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
        ),
    )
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

package com.example.myapplication.ui

data class StudentHelpReply(
    val id: String,
    val author: String,
    val isStaff: Boolean,
    val isMine: Boolean,
    val message: String,
    val createdAt: String,
)

data class StudentHelpTicket(
    val id: String,
    val type: String,
    val subject: String,
    val message: String,
    val status: String,
    val priority: String,
    val createdAt: String,
    val updatedAt: String,
    val replies: List<StudentHelpReply> = emptyList(),
)

expect suspend fun fetchStudentHelpTickets(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<StudentHelpTicket>>

expect suspend fun createStudentHelpTicket(
    serverUrl: String,
    bearerToken: String,
    type: String,
    priority: String,
    subject: String,
    message: String,
): KoApiResult<StudentHelpTicket>

expect suspend fun fetchStudentHelpTicketDetail(
    serverUrl: String,
    bearerToken: String,
    ticketId: String,
): KoApiResult<StudentHelpTicket>

expect suspend fun replyToStudentHelpTicket(
    serverUrl: String,
    bearerToken: String,
    ticketId: String,
    message: String,
): KoApiResult<StudentHelpTicket>

internal fun parseStudentHelpTicketObject(obj: KoJson.Obj): StudentHelpTicket? {
    val id = obj.str("id")?.trim().orEmpty()
    val subject = obj.str("subject")?.trim().orEmpty()
    if (id.isEmpty() || subject.isEmpty()) return null

    val replies = obj.arr("replies").orEmpty().mapNotNull { entry ->
        val r = entry as? KoJson.Obj ?: return@mapNotNull null
        val rId = r.str("id")?.trim().orEmpty()
        val rMsg = r.str("message")?.trim().orEmpty()
        if (rId.isEmpty() || rMsg.isEmpty()) return@mapNotNull null
        StudentHelpReply(
            id = rId,
            author = r.str("author")?.trim()?.takeIf { it.isNotEmpty() } ?: "Campus Support",
            isStaff = r.bool("is_staff", false) ?: false,
            isMine = r.bool("is_mine", false) ?: false,
            message = rMsg,
            createdAt = r.str("created_at")?.trim()?.takeIf { it.isNotEmpty() } ?: "Just now",
        )
    }

    return StudentHelpTicket(
        id = id,
        type = obj.str("type")?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: "support",
        subject = subject,
        message = obj.str("message")?.trim().orEmpty(),
        status = obj.str("status")?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: "open",
        priority = obj.str("priority")?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: "low",
        createdAt = obj.str("created_at")?.trim()?.takeIf { it.isNotEmpty() } ?: "Just now",
        updatedAt = obj.str("updated_at")?.trim()?.takeIf { it.isNotEmpty() } ?: "Just now",
        replies = replies,
    )
}

internal fun parseStudentHelpTicketsList(body: String): List<StudentHelpTicket> {
    val root = parseKoJson(body) as? KoJson.Obj ?: return emptyList()
    val items = root.arr("data") ?: return emptyList()
    return items.mapNotNull { entry ->
        (entry as? KoJson.Obj)?.let(::parseStudentHelpTicketObject)
    }
}

internal fun parseStudentHelpTicketSingle(body: String): StudentHelpTicket? {
    val root = parseKoJson(body) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    return parseStudentHelpTicketObject(data)
}

fun sampleStudentHelpTickets(): List<StudentHelpTicket> = listOf(
    StudentHelpTicket(
        id = "1042",
        type = "support",
        subject = "Registrar: Certificate of Enrollment request",
        message = "Good day! May I request a stamped Certificate of Enrollment for my scholarship renewal?",
        status = "open",
        priority = "medium",
        createdAt = "2 hours ago",
        updatedAt = "35 minutes ago",
        replies = listOf(
            StudentHelpReply(
                id = "501",
                author = "Office of the Registrar",
                isStaff = true,
                isMine = false,
                message = "Hi! Your request is queued. Please make sure your current term clearance is complete in your Documents Vault.",
                createdAt = "35 minutes ago",
            ),
        ),
    ),
    StudentHelpTicket(
        id = "1038",
        type = "issue",
        subject = "IT Support: Portal schedule sync delay",
        message = "My Tuesday lab room change did not appear right away on my schedule.",
        status = "resolved",
        priority = "low",
        createdAt = "3 days ago",
        updatedAt = "2 days ago",
        replies = listOf(
            StudentHelpReply(
                id = "490",
                author = "Campus IT Helpdesk",
                isStaff = true,
                isMine = false,
                message = "We refreshed the section room assignment cache. Pull to refresh on your Timetable tab and it will show Room LAB-302.",
                createdAt = "2 days ago",
            ),
        ),
    ),
)

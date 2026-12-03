package com.example.myapplication.ui

data class AdminPushAudienceStat(
    val key: String,
    val label: String,
    val users: Int,
    val devices: Int,
)

data class AdminPushTemplate(
    val id: Long,
    val slug: String = "",
    val name: String,
    val category: String = "announcement",
    val title: String,
    val body: String,
    val defaultAudience: String = "all",
    val channel: String = "ko_announcements",
    val isUrgent: Boolean = false,
    val isSystem: Boolean = false,
)

data class AdminPushCampaign(
    val id: Long,
    val templateId: Long? = null,
    val category: String = "announcement",
    val title: String,
    val body: String,
    val audience: String = "all",
    val audienceLabel: String = "All Students & Faculty",
    val channel: String = "ko_announcements",
    val isUrgent: Boolean = false,
    val publishAnnouncement: Boolean = true,
    val targetUsersCount: Int = 0,
    val inAppSentCount: Int = 0,
    val pushDevicesTargeted: Int = 0,
    val pushSentCount: Int = 0,
    val pushFailedCount: Int = 0,
    val status: String = "sent",
    val sentByName: String = "Administrator",
    val sentAtHuman: String = "Just now",
)

data class AdminPushOverview(
    val fcmConfigured: Boolean = false,
    val fcmEnabled: Boolean = false,
    val fcmProjectId: String = "",
    val dailyBriefingHour: Int = 7,
    val defaultLeadMinutes: Int = 15,
    val audienceStats: Map<String, AdminPushAudienceStat> = emptyMap(),
    val templates: List<AdminPushTemplate> = emptyList(),
    val recentCampaigns: List<AdminPushCampaign> = emptyList(),
)

data class AdminPushSendPayload(
    val title: String,
    val body: String,
    val category: String = "announcement",
    val audience: String = "all",
    val channel: String = "ko_announcements",
    val isUrgent: Boolean = false,
    val publishAnnouncement: Boolean = true,
    val templateId: Long? = null,
)

data class AdminPushTemplateSavePayload(
    val name: String,
    val category: String = "announcement",
    val title: String,
    val body: String,
    val defaultAudience: String = "all",
    val channel: String = "ko_announcements",
    val isUrgent: Boolean = false,
)

data class AdminPushSendResult(
    val message: String,
    val campaign: AdminPushCampaign,
)

fun demoAdminPushOverview(): AdminPushOverview = AdminPushOverview(
    fcmConfigured = true,
    fcmEnabled = true,
    fcmProjectId = "koakademy-demo",
    dailyBriefingHour = 7,
    defaultLeadMinutes = 15,
    audienceStats = mapOf(
        "all" to AdminPushAudienceStat("all", "All Students & Faculty", 1248, 842),
        "students" to AdminPushAudienceStat("students", "Students Only", 1120, 768),
        "faculty" to AdminPushAudienceStat("faculty", "Faculty Only", 104, 62),
        "admins" to AdminPushAudienceStat("admins", "Admins Only", 24, 12),
    ),
    templates = listOf(
        AdminPushTemplate(
            id = 1,
            slug = "class-suspension-weather",
            name = "Class Suspension (Weather)",
            category = "suspension",
            title = "Class Suspension Advisory",
            body = "Classes at all levels are suspended today due to inclement weather. Please stay safe indoors and watch for official resumption updates.",
            defaultAudience = "all",
            channel = "ko_announcements",
            isUrgent = true,
            isSystem = true,
        ),
        AdminPushTemplate(
            id = 2,
            slug = "school-wide-announcement",
            name = "School-Wide Announcement",
            category = "announcement",
            title = "Official Campus Announcement",
            body = "Please review the latest campus memorandum from the Administration Office. Open the portal for full details.",
            defaultAudience = "all",
            channel = "ko_announcements",
            isUrgent = false,
            isSystem = true,
        ),
        AdminPushTemplate(
            id = 3,
            slug = "upcoming-campus-event",
            name = "Upcoming Campus Event",
            category = "event",
            title = "Campus Event Invitation",
            body = "Join us for our upcoming campus event! Check your schedule and venue details inside the portal so you do not miss out.",
            defaultAudience = "all",
            channel = "ko_announcements",
            isUrgent = false,
            isSystem = true,
        ),
        AdminPushTemplate(
            id = 4,
            slug = "student-enrollment-exam-reminder",
            name = "Enrollment & Exam Reminder",
            category = "reminder",
            title = "Academic Deadline Reminder",
            body = "Friendly reminder to complete your enrollment clearance, tuition settlement, and exam permit requirements before the posted deadline.",
            defaultAudience = "students",
            channel = "ko_classes",
            isUrgent = false,
            isSystem = true,
        ),
        AdminPushTemplate(
            id = 5,
            slug = "campus-emergency-advisory",
            name = "Campus Emergency Advisory",
            category = "emergency",
            title = "URGENT: Campus Safety Advisory",
            body = "Immediate attention required: follow instructions from campus security and administration personnel until the all-clear notice is issued.",
            defaultAudience = "all",
            channel = "ko_announcements",
            isUrgent = true,
            isSystem = true,
        ),
    ),
    recentCampaigns = listOf(
        AdminPushCampaign(
            id = 101,
            category = "announcement",
            title = "Midterm Examination Schedule Posted",
            body = "Midterm exam rooms and schedules are now live in your student portal. Please check your timetable.",
            audience = "students",
            audienceLabel = "Students Only",
            targetUsersCount = 1120,
            inAppSentCount = 1120,
            pushDevicesTargeted = 768,
            pushSentCount = 764,
            pushFailedCount = 4,
            status = "partial",
            sentByName = "Office of the Registrar",
            sentAtHuman = "2 hours ago",
        ),
    ),
)

expect suspend fun fetchAdminPushOverview(
    serverUrl: String,
    token: String,
): Result<AdminPushOverview>

expect suspend fun sendAdminPushNotification(
    serverUrl: String,
    token: String,
    payload: AdminPushSendPayload,
): Result<AdminPushSendResult>

expect suspend fun createAdminPushTemplate(
    serverUrl: String,
    token: String,
    payload: AdminPushTemplateSavePayload,
): Result<AdminPushTemplate>

expect suspend fun updateAdminPushTemplate(
    serverUrl: String,
    token: String,
    templateId: Long,
    payload: AdminPushTemplateSavePayload,
): Result<AdminPushTemplate>

expect suspend fun deleteAdminPushTemplate(
    serverUrl: String,
    token: String,
    templateId: Long,
): Result<String>

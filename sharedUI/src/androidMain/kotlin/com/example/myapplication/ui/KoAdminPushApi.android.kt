package com.example.myapplication.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun parsePushTemplate(obj: KoJson.Obj): AdminPushTemplate = AdminPushTemplate(
    id = obj.int("id", 0).toLong(),
    slug = obj.str("slug").orEmpty(),
    name = obj.str("name").orEmpty().ifBlank { "Untitled Template" },
    category = obj.str("category").orEmpty().ifBlank { "announcement" },
    title = obj.str("title").orEmpty(),
    body = obj.str("body").orEmpty(),
    defaultAudience = obj.str("default_audience").orEmpty().ifBlank { "all" },
    channel = obj.str("channel").orEmpty().ifBlank { "ko_announcements" },
    isUrgent = obj.bool("is_urgent", false),
    isSystem = obj.bool("is_system", false),
)

private fun parsePushCampaign(obj: KoJson.Obj): AdminPushCampaign = AdminPushCampaign(
    id = obj.int("id", 0).toLong(),
    templateId = obj.int("template_id", -1).takeIf { it > 0 }?.toLong(),
    category = obj.str("category").orEmpty().ifBlank { "announcement" },
    title = obj.str("title").orEmpty(),
    body = obj.str("body").orEmpty(),
    audience = obj.str("audience").orEmpty().ifBlank { "all" },
    audienceLabel = obj.str("audience_label").orEmpty().ifBlank { "All Students & Faculty" },
    channel = obj.str("channel").orEmpty().ifBlank { "ko_announcements" },
    isUrgent = obj.bool("is_urgent", false),
    publishAnnouncement = obj.bool("publish_announcement", true),
    targetUsersCount = obj.int("target_users_count", 0),
    inAppSentCount = obj.int("in_app_sent_count", 0),
    pushDevicesTargeted = obj.int("push_devices_targeted", 0),
    pushSentCount = obj.int("push_sent_count", 0),
    pushFailedCount = obj.int("push_failed_count", 0),
    status = obj.str("status").orEmpty().ifBlank { "sent" },
    sentByName = obj.str("sent_by_name").orEmpty().ifBlank { "Administrator" },
    sentAtHuman = obj.str("sent_at_human").orEmpty().ifBlank { "Just now" },
)

actual suspend fun fetchAdminPushOverview(
    serverUrl: String,
    token: String,
): Result<AdminPushOverview> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/push-notifications",
        method = "GET",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to load push notification studio")
    }
    val root = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Malformed push notifications response"))

    val statsMap = buildMap<String, AdminPushAudienceStat> {
        val rawStats = root.obj("audience_stats")
        if (rawStats != null) {
            for (key in listOf("all", "students", "faculty", "admins")) {
                val entry = rawStats.obj(key) ?: continue
                put(
                    key,
                    AdminPushAudienceStat(
                        key = key,
                        label = entry.str("label").orEmpty().ifBlank { key },
                        users = entry.int("users", 0),
                        devices = entry.int("devices", 0),
                    ),
                )
            }
        }
    }

    val templates = root.arr("templates").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map(::parsePushTemplate)

    val campaigns = root.arr("recent_campaigns").orEmpty()
        .filterIsInstance<KoJson.Obj>()
        .map(::parsePushCampaign)

    Result.success(
        AdminPushOverview(
            fcmConfigured = root.bool("fcm_configured", false),
            fcmEnabled = root.bool("fcm_enabled", false),
            fcmProjectId = root.str("fcm_project_id").orEmpty(),
            dailyBriefingHour = root.int("daily_briefing_hour", 7),
            defaultLeadMinutes = root.int("default_lead_minutes", 15),
            audienceStats = statsMap,
            templates = templates,
            recentCampaigns = campaigns,
        ),
    )
}

actual suspend fun sendAdminPushNotification(
    serverUrl: String,
    token: String,
    payload: AdminPushSendPayload,
): Result<AdminPushSendResult> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val fields = mutableMapOf<String, KoJson>(
        "title" to KoJson.Str(payload.title.trim()),
        "body" to KoJson.Str(payload.body.trim()),
        "category" to KoJson.Str(payload.category),
        "audience" to KoJson.Str(payload.audience),
        "channel" to KoJson.Str(payload.channel),
        "is_urgent" to KoJson.Bool(payload.isUrgent),
        "publish_announcement" to KoJson.Bool(payload.publishAnnouncement),
    )
    if (payload.templateId != null && payload.templateId > 0) {
        fields["template_id"] = KoJson.Num(payload.templateId.toString())
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/push-notifications/send",
        method = "POST",
        bearerToken = token,
        jsonBody = KoJson.Obj(fields).toJsonText(),
        readTimeoutMs = 45_000,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to send push notification")
    }
    val root = parseKoJson(res.body) as? KoJson.Obj
    val dataObj = root?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing campaign data in response"))
    val message = root.str("message").orEmpty().ifBlank { "Push notification sent." }
    Result.success(
        AdminPushSendResult(
            message = message,
            campaign = parsePushCampaign(dataObj),
        ),
    )
}

actual suspend fun createAdminPushTemplate(
    serverUrl: String,
    token: String,
    payload: AdminPushTemplateSavePayload,
): Result<AdminPushTemplate> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "name" to KoJson.Str(payload.name.trim()),
            "category" to KoJson.Str(payload.category),
            "title" to KoJson.Str(payload.title.trim()),
            "body" to KoJson.Str(payload.body.trim()),
            "default_audience" to KoJson.Str(payload.defaultAudience),
            "channel" to KoJson.Str(payload.channel),
            "is_urgent" to KoJson.Bool(payload.isUrgent),
        ),
    ).toJsonText()

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/push-notifications/templates",
        method = "POST",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to create push template")
    }
    val dataObj = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing template data in response"))
    Result.success(parsePushTemplate(dataObj))
}

actual suspend fun updateAdminPushTemplate(
    serverUrl: String,
    token: String,
    templateId: Long,
    payload: AdminPushTemplateSavePayload,
): Result<AdminPushTemplate> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val body = KoJson.Obj(
        mapOf(
            "name" to KoJson.Str(payload.name.trim()),
            "category" to KoJson.Str(payload.category),
            "title" to KoJson.Str(payload.title.trim()),
            "body" to KoJson.Str(payload.body.trim()),
            "default_audience" to KoJson.Str(payload.defaultAudience),
            "channel" to KoJson.Str(payload.channel),
            "is_urgent" to KoJson.Bool(payload.isUrgent),
        ),
    ).toJsonText()

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/push-notifications/templates/$templateId",
        method = "PUT",
        bearerToken = token,
        jsonBody = body,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to update push template")
    }
    val dataObj = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data")
        ?: return@withContext Result.failure(IllegalStateException("Missing template data in response"))
    Result.success(parsePushTemplate(dataObj))
}

actual suspend fun deleteAdminPushTemplate(
    serverUrl: String,
    token: String,
    templateId: Long,
): Result<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/admin/push-notifications/templates/$templateId",
        method = "DELETE",
        bearerToken = token,
    )
    if (res.code !in 200..299) {
        return@withContext apiFailureResult(res, "Failed to delete push template")
    }
    val message = (parseKoJson(res.body) as? KoJson.Obj)?.str("message") ?: "Template deleted."
    Result.success(message)
}

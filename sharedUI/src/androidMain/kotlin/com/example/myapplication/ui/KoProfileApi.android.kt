package com.example.myapplication.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun fetchUserProfile(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<UserProfileSnapshot> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/me",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Profile endpoint not available on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load profile")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseUserProfileSnapshot(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode profile response", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

internal fun buildUserProfileUpdateJson(payload: UserProfileUpdatePayload): String {
    fun optStr(value: String?): KoJson =
        value?.trim()?.takeIf { it.isNotEmpty() }?.let { KoJson.Str(it) } ?: KoJson.Null

    val fields = linkedMapOf(
        "name" to KoJson.Str(payload.name.trim()),
        "email" to KoJson.Str(payload.email.trim()),
        "phone" to optStr(payload.phone),
        "address" to optStr(payload.address),
        "city" to optStr(payload.city),
        "state" to optStr(payload.state),
        "country" to optStr(payload.country),
        "postal_code" to optStr(payload.postalCode),
        "bio" to optStr(payload.bio),
        "website" to optStr(payload.website),
    )
    payload.currentPassword?.takeIf { it.isNotBlank() }?.let {
        fields["current_password"] = KoJson.Str(it)
    }
    payload.reauthCode?.trim()?.takeIf { it.isNotEmpty() }?.let {
        fields["reauth_code"] = KoJson.Str(it)
    }
    return KoJson.Obj(fields).toJsonText()
}

internal fun buildStudentPersonalUpdateJson(payload: StudentPersonalUpdatePayload): String {
    fun optStr(value: String?): KoJson =
        value?.trim()?.takeIf { it.isNotEmpty() }?.let { KoJson.Str(it) } ?: KoJson.Null

    return KoJson.Obj(
        linkedMapOf(
            "birth_date" to optStr(payload.birthDate),
            "gender" to optStr(payload.gender),
            "civil_status" to optStr(payload.civilStatus),
            "nationality" to optStr(payload.nationality),
            "religion" to optStr(payload.religion),
            "emergency_contact_name" to optStr(payload.emergencyContactName),
            "emergency_contact_phone" to optStr(payload.emergencyContactPhone),
            "emergency_contact_relationship" to optStr(payload.emergencyContactRelationship),
            "personal_contact" to optStr(payload.personalContact),
            "facebook" to optStr(payload.facebook),
            "father_name" to optStr(payload.fatherName),
            "mother_name" to optStr(payload.motherName),
            "senior_high_school" to optStr(payload.seniorHighSchool),
            "senior_high_year_graduated" to optStr(payload.seniorHighYear),
            "high_school" to optStr(payload.highSchool),
            "high_school_year_graduated" to optStr(payload.highSchoolYear),
            "elementary_school" to optStr(payload.elementarySchool),
            "elementary_year_graduated" to optStr(payload.elementaryYear),
        ),
    ).toJsonText()
}

actual suspend fun updateUserProfile(
    serverUrl: String,
    bearerToken: String,
    payload: UserProfileUpdatePayload,
): KoApiResult<UserProfileSnapshot?> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val json = buildUserProfileUpdateJson(payload)
    var res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/me",
        method = "PUT",
        bearerToken = bearerToken,
        jsonBody = json,
    )
    if (res.code == 405) {
        res = executeApiRequest(
            endpoint = "$cleanBase/api/v1/profile/me",
            method = "PATCH",
            bearerToken = bearerToken,
            jsonBody = json,
        )
    }
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure(
            "Your campus server hasn't enabled mobile profile sync yet.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not update profile")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(res.body.takeIf { it.isNotBlank() }?.let(::parseUserProfileSnapshot))
}

actual suspend fun updateStudentProfile(
    serverUrl: String,
    bearerToken: String,
    payload: StudentPersonalUpdatePayload,
): KoApiResult<UserProfileSnapshot?> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }

    val json = buildStudentPersonalUpdateJson(payload)
    var res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/student",
        method = "PUT",
        bearerToken = bearerToken,
        jsonBody = json,
    )
    if (res.code == 405) {
        res = executeApiRequest(
            endpoint = "$cleanBase/api/v1/profile/student",
            method = "PATCH",
            bearerToken = bearerToken,
            jsonBody = json,
        )
    }
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure(
            "Student personal info sync is not enabled on this server yet.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not update personal details")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(res.body.takeIf { it.isNotBlank() }?.let(::parseUserProfileSnapshot))
}

actual suspend fun updateFacultyProfile(
    serverUrl: String,
    bearerToken: String,
    phoneNumber: String?,
    officeHours: String?,
    biography: String?,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }

    val body = KoJson.Obj(
        buildMap {
            put("phone_number", phoneNumber?.trim()?.takeIf { it.isNotEmpty() }?.let { KoJson.Str(it) } ?: KoJson.Null)
            put("office_hours", officeHours?.trim()?.takeIf { it.isNotEmpty() }?.let { KoJson.Str(it) } ?: KoJson.Null)
            put("biography", biography?.trim()?.takeIf { it.isNotEmpty() }?.let { KoJson.Str(it) } ?: KoJson.Null)
        },
    ).toJsonText()

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/faculty/profile",
        method = "PUT",
        bearerToken = bearerToken,
        jsonBody = body,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Faculty profile editing is not available on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not update faculty profile")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.ifEmpty { null }
        ?: "Faculty profile updated."
    KoApiResult.Success(msg)
}

actual suspend fun fetchUserTermPreferences(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<UserTermPreferences> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/settings/user/preferences",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Academic term preferences are not supported on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load term preferences")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseUserTermPreferences(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode term preferences", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun updateUserTermPreferences(
    serverUrl: String,
    bearerToken: String,
    semester: Int,
    schoolYearStart: Int,
): KoApiResult<UserTermPreferences> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val payload = KoJson.Obj(
        mapOf(
            "semester" to KoJson.Num(semester.coerceIn(1, 3).toString()),
            "school_year_start" to KoJson.Num(schoolYearStart.coerceIn(2000, 2100).toString()),
        ),
    ).toJsonText()

    val res = executeApiRequest(
        endpoint = "$cleanBase/api/settings/user/preferences",
        method = "PATCH",
        bearerToken = bearerToken,
        jsonBody = payload,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Term switching is not supported on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not update term preferences")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseUserTermPreferences(res.body) ?: UserTermPreferences(
        currentSemester = semester,
        schoolYearStart = schoolYearStart,
        schoolYearLabel = "$schoolYearStart–${schoolYearStart + 1}",
    )
    KoApiResult.Success(parsed)
}

actual suspend fun fetchActiveDeviceTokens(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<ActiveDeviceToken>> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/auth/tokens",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Active device management is not supported on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load active devices")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parseActiveDeviceTokens(res.body))
}

actual suspend fun revokeDeviceToken(
    serverUrl: String,
    bearerToken: String,
    tokenId: Int,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/auth/tokens/$tokenId",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not revoke device session")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.ifEmpty { null }
        ?: "Device session revoked."
    KoApiResult.Success(msg)
}

actual suspend fun logoutAllDevices(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/auth/logout-all",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not sign out all devices")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.ifEmpty { null }
        ?: "All devices signed out."
    KoApiResult.Success(msg)
}

actual suspend fun uploadUserAvatar(
    serverUrl: String,
    bearerToken: String,
    file: PickedMediaFile,
): KoApiResult<UserProfileSnapshot> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeMultipartApiRequest(
        endpoint = "$cleanBase/api/v1/profile/avatar",
        bearerToken = bearerToken,
        filePart = MultipartFilePart(
            fieldName = "avatar",
            fileName = file.fileName,
            contentType = file.mimeType,
            bytes = file.bytes,
        ),
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure(
            "Profile photo upload is not enabled on this campus server yet.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not upload profile photo")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseUserProfileSnapshot(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode updated profile", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

actual suspend fun removeUserAvatar(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<UserProfileSnapshot> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.", unsupported = true)
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/avatar",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure(
            "Profile photo management is not enabled on this campus server yet.",
            unsupported = true,
        )
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not remove profile photo")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val parsed = parseUserProfileSnapshot(res.body)
    if (parsed == null) {
        val err = res.toDecodeApiError("Could not decode updated profile", parseKoJsonWithError(res.body).second)
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    KoApiResult.Success(parsed)
}

internal fun parseUserProfileSnapshot(json: String): UserProfileSnapshot? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val userObj = data.obj("user") ?: data
    val studentObj = data.obj("student")
    val facultyObj = data.obj("faculty")

    fun cleanStr(obj: KoJson.Obj?, key: String): String? =
        obj?.str(key)?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }

    val student = studentObj?.let { st ->
        val contacts = st.obj("contacts")
        val edu = st.obj("education")
        val parents = st.obj("parents")
        val course = st.obj("course")
        val fullName = listOfNotNull(
            cleanStr(st, "first_name"),
            cleanStr(st, "middle_name"),
            cleanStr(st, "last_name"),
        ).joinToString(" ").ifEmpty { cleanStr(userObj, "name").orEmpty() }

        StudentProfileDetails(
            studentId = cleanStr(st, "student_id").orEmpty(),
            fullName = fullName,
            email = cleanStr(st, "email") ?: cleanStr(userObj, "email"),
            phone = cleanStr(st, "phone") ?: cleanStr(userObj, "phone"),
            address = cleanStr(st, "address") ?: cleanStr(userObj, "address"),
            gender = cleanStr(st, "gender"),
            birthDate = cleanStr(st, "birth_date"),
            civilStatus = cleanStr(st, "civil_status"),
            nationality = cleanStr(st, "nationality"),
            religion = cleanStr(st, "religion"),
            academicYear = cleanStr(st, "formatted_academic_year") ?: cleanStr(st, "academic_year"),
            courseCode = cleanStr(course, "code"),
            courseTitle = cleanStr(course, "title"),
            emergencyContactName = cleanStr(contacts, "emergency_contact_name"),
            emergencyContactPhone = cleanStr(contacts, "emergency_contact_phone") ?: cleanStr(st, "emergency_contact"),
            emergencyContactRelationship = cleanStr(contacts, "emergency_contact_relationship"),
            personalContact = cleanStr(contacts, "personal_contact"),
            facebook = cleanStr(contacts, "facebook"),
            fatherName = cleanStr(parents, "father_name"),
            motherName = cleanStr(parents, "mother_name"),
            elementarySchool = cleanStr(edu, "elementary_school"),
            elementaryYear = cleanStr(edu, "elementary_year_graduated"),
            highSchool = cleanStr(edu, "high_school"),
            highSchoolYear = cleanStr(edu, "high_school_year_graduated"),
            seniorHighSchool = cleanStr(edu, "senior_high_school"),
            seniorHighYear = cleanStr(edu, "senior_high_year_graduated"),
        )
    }

    val faculty = facultyObj?.let { fac ->
        val fullName = listOfNotNull(
            cleanStr(fac, "first_name"),
            cleanStr(fac, "middle_name"),
            cleanStr(fac, "last_name"),
        ).joinToString(" ").ifEmpty { cleanStr(userObj, "name").orEmpty() }

        val coursesList = fac.arr("courses_taught").mapNotNull { el ->
            when (el) {
                is KoJson.Str -> el.value.trim().takeIf { it.isNotEmpty() }
                is KoJson.Obj -> cleanStr(el, "code") ?: cleanStr(el, "title") ?: cleanStr(el, "name")
                else -> null
            }
        }.ifEmpty {
            cleanStr(fac, "courses_taught")
                ?.split(',', ';')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
        }

        FacultyProfileDetails(
            facultyIdNumber = cleanStr(fac, "faculty_id_number").orEmpty(),
            fullName = fullName,
            email = cleanStr(fac, "email") ?: cleanStr(userObj, "email"),
            phoneNumber = cleanStr(fac, "phone_number") ?: cleanStr(userObj, "phone"),
            department = cleanStr(fac, "department") ?: cleanStr(userObj, "department"),
            officeHours = cleanStr(fac, "office_hours"),
            biography = cleanStr(fac, "biography") ?: cleanStr(userObj, "bio"),
            education = cleanStr(fac, "education"),
            coursesTaught = coursesList,
            addressLine1 = cleanStr(fac, "address_line1") ?: cleanStr(userObj, "address"),
            birthDate = cleanStr(fac, "birth_date"),
            gender = cleanStr(fac, "gender"),
        )
    }

    val pendingEmailObj = userObj.obj("pending_email_change")
    val pendingEmail = cleanStr(pendingEmailObj, "new_email") ?: cleanStr(userObj, "pending_email_change")
    val pendingExpires = compactIsoDate(
        cleanStr(pendingEmailObj, "expires_at") ?: cleanStr(userObj, "pending_email_change_expires_at"),
    )

    return UserProfileSnapshot(
        id = cleanStr(userObj, "id").orEmpty(),
        name = cleanStr(userObj, "name") ?: student?.fullName ?: faculty?.fullName ?: "",
        email = cleanStr(userObj, "email") ?: student?.email ?: faculty?.email ?: "",
        role = cleanStr(userObj, "role").orEmpty(),
        avatarUrl = cleanStr(userObj, "avatar_url"),
        phone = cleanStr(userObj, "phone") ?: faculty?.phoneNumber ?: student?.phone,
        address = cleanStr(userObj, "address") ?: student?.address ?: faculty?.addressLine1,
        city = cleanStr(userObj, "city"),
        state = cleanStr(userObj, "state"),
        country = cleanStr(userObj, "country"),
        postalCode = cleanStr(userObj, "postal_code"),
        bio = cleanStr(userObj, "bio") ?: faculty?.biography,
        website = cleanStr(userObj, "website"),
        department = cleanStr(userObj, "department") ?: faculty?.department,
        position = cleanStr(userObj, "position"),
        emailVerified = userObj.bool("email_verified", true),
        pendingEmailChange = pendingEmail,
        pendingEmailChangeExpiresAt = pendingExpires,
        student = student,
        faculty = faculty,
    )
}

internal fun parseActiveDeviceTokens(json: String): List<ActiveDeviceToken> {
    val root = parseKoJson(json) as? KoJson.Obj ?: return emptyList()
    return root.arr("data").filterIsInstance<KoJson.Obj>().mapNotNull { item ->
        val id = item.int("id", -1)
        if (id <= 0) return@mapNotNull null
        val abilities = item.arr("abilities").filterIsInstance<KoJson.Str>().map { it.value }
        ActiveDeviceToken(
            id = id,
            name = item.str("name")?.trim()?.ifEmpty { "Mobile Device #$id" } ?: "Mobile Device #$id",
            abilities = abilities,
            createdAt = compactIsoDate(item.str("created_at")),
            lastUsedAt = compactIsoDate(item.str("last_used_at")),
            expiresAt = compactIsoDate(item.str("expires_at")),
        )
    }
}

internal fun parseUserTermPreferences(json: String): UserTermPreferences? {
    val root = parseKoJson(json) as? KoJson.Obj ?: return null
    val data = root.obj("data") ?: root
    val rawSem = (data["current_semester"] as? KoJson.Num)?.toIntOrNull()
        ?: (data["semester"] as? KoJson.Num)?.toIntOrNull()
        ?: 1
    val sem = rawSem.coerceIn(1, 3)
    val rawYear = (data["current_school_year_start"] as? KoJson.Num)?.toIntOrNull()
        ?: (data["school_year_start"] as? KoJson.Num)?.toIntOrNull()
        ?: 2026
    val startYear = rawYear.coerceIn(2000, 2100)
    val label = data.str("current_school_year_string")?.trim()?.ifEmpty { null }
        ?: data.str("school_year_label")?.trim()?.ifEmpty { null }
        ?: "$startYear–${startYear + 1}"
    return UserTermPreferences(
        currentSemester = sem,
        schoolYearStart = startYear,
        schoolYearLabel = label,
    )
}

actual suspend fun sendEmailChangeReauthCode(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/email-change/reauth-code",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Email re-authentication codes are not supported on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not send verification code")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.ifEmpty { null }
        ?: "A verification code was sent to your current email address."
    KoApiResult.Success(msg)
}

actual suspend fun cancelPendingEmailChange(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/email-change",
        method = "DELETE",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Pending email cancellation is not supported on this server.", unsupported = true)
    }
    if (res.code !in 200..299) {
        val err = res.toKoApiError("Could not cancel pending email change")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val msg = (parseKoJson(res.body) as? KoJson.Obj)?.str("message")?.trim()?.ifEmpty { null }
        ?: "Pending email change request cancelled."
    KoApiResult.Success(msg)
}

actual suspend fun fetchCalendarFeedUrls(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<CalendarFeedInfo> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/calendar-feed",
        method = "GET",
        bearerToken = bearerToken,
    )
    if (res.code == 404 || res.code == 405 || res.code == 501) {
        return@withContext KoApiResult.Failure("Live calendar subscription feed is not enabled on this server.", unsupported = true)
    }
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not load calendar feed")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data") ?: (parseKoJson(res.body) as? KoJson.Obj)
    KoApiResult.Success(
        CalendarFeedInfo(
            enabled = data?.bool("enabled", false) ?: false,
            feedUrl = data?.str("feed_url")?.trim()?.takeIf { it.isNotEmpty() },
            webcalUrl = data?.str("webcal_url")?.trim()?.takeIf { it.isNotEmpty() },
        ),
    )
}

actual suspend fun regenerateCalendarFeedUrls(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<CalendarFeedInfo> = withContext(Dispatchers.IO) {
    val cleanBase = serverUrl.trim().trimEnd('/')
    if (cleanBase.isEmpty() || bearerToken.isBlank()) {
        return@withContext KoApiResult.Failure("Not signed in to a live campus server.")
    }
    val res = executeApiRequest(
        endpoint = "$cleanBase/api/v1/profile/calendar-feed/regenerate",
        method = "POST",
        bearerToken = bearerToken,
        jsonBody = "{}",
    )
    if (res.code !in 200..299 || res.body.isBlank()) {
        val err = res.toKoApiError("Could not regenerate calendar feed link")
        return@withContext KoApiResult.Failure(message = err.compactBannerMessage, error = err)
    }
    val data = (parseKoJson(res.body) as? KoJson.Obj)?.obj("data") ?: (parseKoJson(res.body) as? KoJson.Obj)
    KoApiResult.Success(
        CalendarFeedInfo(
            enabled = data?.bool("enabled", true) ?: true,
            feedUrl = data?.str("feed_url")?.trim()?.takeIf { it.isNotEmpty() },
            webcalUrl = data?.str("webcal_url")?.trim()?.takeIf { it.isNotEmpty() },
        ),
    )
}

private fun compactIsoDate(raw: String?): String? {
    val clean = raw?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
        ?: return null
    val datePart = clean.substringBefore('T').substringBefore(' ')
    val timePart = clean.substringAfter('T', "").take(5)
    return if (timePart.isNotEmpty()) "$datePart · $timePart" else datePart
}

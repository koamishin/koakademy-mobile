package com.example.myapplication.ui

import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole

/**
 * Unified profile snapshot returned by KoAkademy's `GET /api/v1/profile/me` endpoint for any
 * authenticated user (Student, Faculty, or Administrator/Staff).
 */
data class UserProfileSnapshot(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val avatarUrl: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    val postalCode: String? = null,
    val bio: String? = null,
    val website: String? = null,
    val department: String? = null,
    val position: String? = null,
    val emailVerified: Boolean = true,
    val pendingEmailChange: String? = null,
    val pendingEmailChangeExpiresAt: String? = null,
    val student: StudentProfileDetails? = null,
    val faculty: FacultyProfileDetails? = null,
) {
    val fullLocation: String?
        get() = listOfNotNull(
            address?.takeIf { it.isNotBlank() },
            city?.takeIf { it.isNotBlank() },
            state?.takeIf { it.isNotBlank() },
            country?.takeIf { it.isNotBlank() },
        ).joinToString(", ").takeIf { it.isNotBlank() }

    /** Computes profile completeness (0..100) and human-readable missing items. */
    fun completeness(): Pair<Int, List<String>> {
        val checks = buildList {
            add("Phone number" to (!phone.isNullOrBlank() || !student?.phone.isNullOrBlank() || !faculty?.phoneNumber.isNullOrBlank()))
            add("Address" to (!fullLocation.isNullOrBlank() || !student?.address.isNullOrBlank() || !faculty?.addressLine1.isNullOrBlank()))
            add("Bio" to (!bio.isNullOrBlank() || !faculty?.biography.isNullOrBlank()))
            if (student != null) {
                add("Emergency contact" to (!student.emergencyContactName.isNullOrBlank() && !student.emergencyContactPhone.isNullOrBlank()))
                add("Birth date" to !student.birthDate.isNullOrBlank())
            } else if (faculty != null) {
                add("Office hours" to !faculty.officeHours.isNullOrBlank())
            }
        }
        if (checks.isEmpty()) return 100 to emptyList()
        val done = checks.count { it.second }
        val pct = ((done * 100) / checks.size).coerceIn(0, 100)
        return pct to checks.filterNot { it.second }.map { it.first }
    }

    fun withAccountUpdate(update: UserProfileUpdatePayload): UserProfileSnapshot {
        val cleanName = update.name.trim().ifEmpty { name }
        val cleanEmail = update.email.trim().ifEmpty { email }
        val cleanPhone = update.phone?.trim()?.ifEmpty { null }
        val cleanAddress = update.address?.trim()?.ifEmpty { null }
        val cleanCity = update.city?.trim()?.ifEmpty { null }
        val cleanState = update.state?.trim()?.ifEmpty { null }
        val cleanCountry = update.country?.trim()?.ifEmpty { null }
        val cleanPostal = update.postalCode?.trim()?.ifEmpty { null }
        val cleanBio = update.bio?.trim()?.ifEmpty { null }
        val cleanWebsite = update.website?.trim()?.ifEmpty { null }
        val joinedAddress = listOfNotNull(cleanAddress, cleanCity, cleanState, cleanCountry)
            .joinToString(", ")
            .ifBlank { null }
        return copy(
            name = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            address = cleanAddress,
            city = cleanCity,
            state = cleanState,
            country = cleanCountry,
            postalCode = cleanPostal,
            bio = cleanBio,
            website = cleanWebsite,
            student = student?.copy(
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone ?: student.phone,
                address = joinedAddress ?: student.address,
            ),
            faculty = faculty?.copy(
                fullName = cleanName,
                email = cleanEmail,
                phoneNumber = cleanPhone ?: faculty.phoneNumber,
                addressLine1 = cleanAddress ?: faculty.addressLine1,
            ),
        )
    }

    fun withStudentPersonalUpdate(update: StudentPersonalUpdatePayload): UserProfileSnapshot {
        val current = student ?: return this
        return copy(
            student = current.copy(
                birthDate = update.birthDate?.trim()?.ifEmpty { null },
                gender = update.gender?.trim()?.ifEmpty { null },
                civilStatus = update.civilStatus?.trim()?.ifEmpty { null },
                nationality = update.nationality?.trim()?.ifEmpty { null },
                religion = update.religion?.trim()?.ifEmpty { null },
                emergencyContactName = update.emergencyContactName?.trim()?.ifEmpty { null },
                emergencyContactPhone = update.emergencyContactPhone?.trim()?.ifEmpty { null },
                emergencyContactRelationship = update.emergencyContactRelationship?.trim()?.ifEmpty { null },
                personalContact = update.personalContact?.trim()?.ifEmpty { null },
                facebook = update.facebook?.trim()?.ifEmpty { null },
                fatherName = update.fatherName?.trim()?.ifEmpty { null },
                motherName = update.motherName?.trim()?.ifEmpty { null },
                seniorHighSchool = update.seniorHighSchool?.trim()?.ifEmpty { null },
                seniorHighYear = update.seniorHighYear?.trim()?.ifEmpty { null },
                highSchool = update.highSchool?.trim()?.ifEmpty { null },
                highSchoolYear = update.highSchoolYear?.trim()?.ifEmpty { null },
                elementarySchool = update.elementarySchool?.trim()?.ifEmpty { null },
                elementaryYear = update.elementaryYear?.trim()?.ifEmpty { null },
            ),
        )
    }
}

/** Editable universal account & contact fields aligned with KoAkademy's `ProfileController::updateUser`. */
data class UserProfileUpdatePayload(
    val name: String,
    val email: String,
    val phone: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    val postalCode: String? = null,
    val bio: String? = null,
    val website: String? = null,
    val currentPassword: String? = null,
    val reauthCode: String? = null,
)

/** Live RFC-5545 webcal:// & https:// subscription feed URLs from `GET /api/v1/profile/calendar-feed`. */
data class CalendarFeedInfo(
    val enabled: Boolean,
    val feedUrl: String? = null,
    val webcalUrl: String? = null,
)

/** Editable student personal, emergency, family & education fields aligned with KoAkademy's `updateStudent`. */
data class StudentPersonalUpdatePayload(
    val birthDate: String? = null,
    val gender: String? = null,
    val civilStatus: String? = null,
    val nationality: String? = null,
    val religion: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val emergencyContactRelationship: String? = null,
    val personalContact: String? = null,
    val facebook: String? = null,
    val fatherName: String? = null,
    val motherName: String? = null,
    val seniorHighSchool: String? = null,
    val seniorHighYear: String? = null,
    val highSchool: String? = null,
    val highSchoolYear: String? = null,
    val elementarySchool: String? = null,
    val elementaryYear: String? = null,
)

/** Detailed student dossier nested inside `GET /api/v1/profile/me`. */
data class StudentProfileDetails(
    val studentId: String = "",
    val fullName: String = "",
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val gender: String? = null,
    val birthDate: String? = null,
    val civilStatus: String? = null,
    val nationality: String? = null,
    val religion: String? = null,
    val academicYear: String? = null,
    val courseCode: String? = null,
    val courseTitle: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val emergencyContactRelationship: String? = null,
    val personalContact: String? = null,
    val facebook: String? = null,
    val fatherName: String? = null,
    val motherName: String? = null,
    val elementarySchool: String? = null,
    val elementaryYear: String? = null,
    val highSchool: String? = null,
    val highSchoolYear: String? = null,
    val seniorHighSchool: String? = null,
    val seniorHighYear: String? = null,
)

/** Detailed faculty dossier nested inside `GET /api/v1/profile/me` and editable via `PUT /api/faculty/profile`. */
data class FacultyProfileDetails(
    val facultyIdNumber: String = "",
    val fullName: String = "",
    val email: String? = null,
    val phoneNumber: String? = null,
    val department: String? = null,
    val officeHours: String? = null,
    val biography: String? = null,
    val education: String? = null,
    val coursesTaught: List<String> = emptyList(),
    val addressLine1: String? = null,
    val birthDate: String? = null,
    val gender: String? = null,
)

/** Active Sanctum personal access token returned by `GET /api/v1/auth/tokens`. */
data class ActiveDeviceToken(
    val id: Int,
    val name: String,
    val abilities: List<String> = emptyList(),
    val createdAt: String? = null,
    val lastUsedAt: String? = null,
    val expiresAt: String? = null,
)

/** Academic term & school year preferences from `GET /api/settings/user/preferences`. */
data class UserTermPreferences(
    val currentSemester: Int = 1,
    val schoolYearStart: Int = 2026,
    val schoolYearLabel: String = "2026–2027",
)

/** Rich preview profile data so Preview / Demo Mode showcases every role's full KoAkademy profile. */
fun sampleUserProfileFor(account: PortalAccount): UserProfileSnapshot = when (account.role) {
    PortalRole.Student -> UserProfileSnapshot(
        id = "101",
        name = account.name ?: "Ada Santos",
        email = "ada.santos@koakademy.edu.ph",
        role = "student",
        phone = "+63 917 482 1034",
        address = "42 Katipunan Ave",
        city = "Quezon City",
        country = "Philippines",
        department = "College of Computer Studies",
        bio = "BS Computer Science sophomore focusing on algorithms and mobile engineering.",
        student = StudentProfileDetails(
            studentId = account.id,
            fullName = account.name ?: "Ada Santos",
            email = "ada.santos@koakademy.edu.ph",
            phone = "+63 917 482 1034",
            address = "42 Katipunan Ave, Quezon City",
            gender = "Female",
            birthDate = "2005-08-14",
            civilStatus = "Single",
            nationality = "Filipino",
            academicYear = "2nd Year",
            courseCode = "BSCS",
            courseTitle = "BS Computer Science",
            emergencyContactName = "Elena Santos",
            emergencyContactPhone = "+63 917 555 0198",
            emergencyContactRelationship = "Mother",
            fatherName = "Roberto Santos",
            motherName = "Elena Santos",
            elementarySchool = "Ateneo Grade School",
            elementaryYear = "2018",
            highSchool = "Quezon City Science High School",
            highSchoolYear = "2022",
            seniorHighSchool = "Quezon City Science High School — STEM",
            seniorHighYear = "2024",
        ),
    )

    PortalRole.Faculty -> UserProfileSnapshot(
        id = "204",
        name = account.name ?: "Dr. Ramon Bautista",
        email = "r.bautista@koakademy.edu.ph",
        role = "faculty",
        phone = "+63 918 320 4419",
        address = "Faculty Hall, Room 304",
        city = "Quezon City",
        country = "Philippines",
        department = "Department of Computer Science",
        position = "Associate Professor",
        bio = "Teaching Discrete Mathematics, Data Structures, and Algorithms since 2019.",
        faculty = FacultyProfileDetails(
            facultyIdNumber = account.id,
            fullName = account.name ?: "Dr. Ramon Bautista",
            email = "r.bautista@koakademy.edu.ph",
            phoneNumber = "+63 918 320 4419",
            department = "Department of Computer Science",
            officeHours = "Mon & Wed 1:00 PM – 4:00 PM · Rm 304",
            biography = "Associate Professor specializing in Discrete Mathematics, Algorithm Analysis, and Academic Advising.",
            education = "Ph.D. in Computer Science, University of the Philippines",
            coursesTaught = listOf("MATH 102", "CS 201", "CS 210"),
            addressLine1 = "Faculty Hall, Room 304",
            gender = "Male",
        ),
    )

    PortalRole.Admin -> UserProfileSnapshot(
        id = "1",
        name = account.name ?: "Marisol Reyes",
        email = "registrar@koakademy.edu.ph",
        role = "registrar",
        phone = "+63 2 8555 0142",
        address = "Administration Building, 2F",
        city = "Quezon City",
        country = "Philippines",
        department = "Office of the Registrar",
        position = "University Registrar & Portal Admin",
        bio = "Overseeing enrollment workflows, academic records, and campus portal operations.",
        website = "https://portal.koakademy.edu.ph",
    )
}

/** Sample device tokens shown in Preview Mode so users can inspect the Active Devices UX. */
fun sampleActiveDeviceTokens(): List<ActiveDeviceToken> = listOf(
    ActiveDeviceToken(
        id = 1,
        name = "KoAkademy Android (This device)",
        abilities = listOf("mobile:read", "mobile:write"),
        createdAt = "Today",
        lastUsedAt = "Just now",
    ),
    ActiveDeviceToken(
        id = 2,
        name = "Campus Web Portal · Chrome",
        abilities = listOf("mobile:read"),
        createdAt = "3 days ago",
        lastUsedAt = "Yesterday",
    ),
)

/** `GET /api/v1/profile/me` — loads the full profile dossier for the authenticated user. */
expect suspend fun fetchUserProfile(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<UserProfileSnapshot>

/** `PUT /api/v1/profile/me` (with `PATCH` fallback) — updates universal account & contact details. */
expect suspend fun updateUserProfile(
    serverUrl: String,
    bearerToken: String,
    payload: UserProfileUpdatePayload,
): KoApiResult<UserProfileSnapshot?>

/** `PUT /api/v1/profile/student` (with `PATCH` fallback) — updates student personal, emergency & education details. */
expect suspend fun updateStudentProfile(
    serverUrl: String,
    bearerToken: String,
    payload: StudentPersonalUpdatePayload,
): KoApiResult<UserProfileSnapshot?>

/** `PUT /api/faculty/profile` — updates editable faculty contact, office hours, and biography. */
expect suspend fun updateFacultyProfile(
    serverUrl: String,
    bearerToken: String,
    phoneNumber: String?,
    officeHours: String?,
    biography: String?,
): KoApiResult<String>

/** `GET /api/settings/user/preferences` — fetches active semester & school year preference. */
expect suspend fun fetchUserTermPreferences(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<UserTermPreferences>

/** `PATCH /api/settings/user/preferences` — updates active semester and/or school year start. */
expect suspend fun updateUserTermPreferences(
    serverUrl: String,
    bearerToken: String,
    semester: Int,
    schoolYearStart: Int,
): KoApiResult<UserTermPreferences>

/** `GET /api/v1/auth/tokens` — lists active mobile/API device tokens for the signed-in user. */
expect suspend fun fetchActiveDeviceTokens(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<List<ActiveDeviceToken>>

/** `DELETE /api/v1/auth/tokens/{tokenId}` — revokes a specific device token. */
expect suspend fun revokeDeviceToken(
    serverUrl: String,
    bearerToken: String,
    tokenId: Int,
): KoApiResult<String>

/** `POST /api/v1/auth/logout-all` — signs out all mobile/API device tokens for this user. */
expect suspend fun logoutAllDevices(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String>

/** `POST /api/v1/profile/avatar` — uploads a new profile photo and returns the refreshed profile. */
expect suspend fun uploadUserAvatar(
    serverUrl: String,
    bearerToken: String,
    file: PickedMediaFile,
): KoApiResult<UserProfileSnapshot>

/** `DELETE /api/v1/profile/avatar` — removes the user's current profile photo. */
expect suspend fun removeUserAvatar(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<UserProfileSnapshot>

/** `POST /api/v1/profile/email-change/reauth-code` — sends a 6-digit OTP to current email for passwordless/social email changes. */
expect suspend fun sendEmailChangeReauthCode(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String>

/** `DELETE /api/v1/profile/email-change` — cancels any pending unconfirmed email change request. */
expect suspend fun cancelPendingEmailChange(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<String>

/** `GET /api/v1/profile/calendar-feed` — fetches live webcal:// & https:// schedule feed URLs. */
expect suspend fun fetchCalendarFeedUrls(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<CalendarFeedInfo>

/** `POST /api/v1/profile/calendar-feed/regenerate` — rotates the user's calendar subscription token. */
expect suspend fun regenerateCalendarFeedUrls(
    serverUrl: String,
    bearerToken: String,
): KoApiResult<CalendarFeedInfo>

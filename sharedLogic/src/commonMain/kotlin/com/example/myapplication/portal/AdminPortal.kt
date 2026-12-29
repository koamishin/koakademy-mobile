package com.example.myapplication.portal

/** Category of an administrative approval item handled from mobile. */
enum class AdminApprovalCategory(val label: String) {
    Enrollment("Enrollment"),
    Clearance("Clearance"),
    Finance("Finance"),
    Document("Document"),
}

/** Resolution state of an approval item. */
enum class AdminApprovalStatus(val label: String) {
    Pending("Pending"),
    Approved("Approved"),
    Returned("Returned"),
}

/** Campus gate / event student ID verification outcome. */
enum class GateScanStatus(val label: String) {
    Verified("Verified"),
    FinancialHold("Hold"),
    NotFound("Not found"),
}

/** Campus transaction checkpoint recorded alongside a camera QR / barcode scan. */
enum class AdminScanTransactionType(
    val shortLabel: String,
    val gateLabel: String,
    val scanSubtitle: String,
) {
    GateEntry("Main Gate", "Main Gate", "Scan student QR or barcode for campus gate entry"),
    ExamPermit("Exam Permit", "Exam Permit Desk", "Verify student clearance & exam permit status"),
    Library("Library", "Main Library", "Scan student ID for library access & borrowing"),
    Registrar("Registrar", "Registrar Counter", "Verify student identity for registrar transaction"),
    Bursar("Bursar", "Bursar Window", "Verify student tuition balance & clearance"),
    EventCheckIn("Event", "Campus Event", "Check in student for campus event attendance"),
}

/** Structured identity extracted from any student QR code or 1D/2D barcode payload. */
data class ParsedStudentScan(
    val studentId: String?,
    val email: String?,
    val displayName: String? = null,
    val rawValue: String = "",
    val formatLabel: String = "QR / Barcode",
) {
    /** Best single search query for student dossiers, approvals, or user lookups. */
    val primaryQuery: String
        get() = studentId?.takeIf { it.isNotBlank() }
            ?: email?.takeIf { it.isNotBlank() }
            ?: displayName?.takeIf { it.isNotBlank() }
            ?: rawValue.trim()

    val hasIdentity: Boolean
        get() = !studentId.isNullOrBlank() || !email.isNullOrBlank()
}

/** Receipt proof submitted by a student alongside a tuition update request. */
data class AdminTuitionReceiptAttachment(
    val id: Long,
    val receiptNumber: String,
    val amount: Double? = null,
    val fileName: String? = null,
    val mimeType: String? = null,
    val imageUrl: String? = null,
)

/** Financial ledger context attached to a student tuition update request approval. */
data class AdminTuitionRequestMeta(
    val requestId: Long,
    val concernType: String = "missing_payment",
    val amount: Double? = null,
    val receiptNumber: String? = null,
    val schoolYear: String = "",
    val semester: Int = 1,
    val requestStatus: String = "pending",
    val reviewerName: String? = null,
    val overallTuition: Double? = null,
    val paidBefore: Double? = null,
    val balanceBefore: Double? = null,
    val receipts: List<AdminTuitionReceiptAttachment> = emptyList(),
) {
    val isMissingPayment: Boolean
        get() = concernType == "missing_payment"
}

/** An actionable approval item (enrollment, clearance, financial override, registrar document). */
data class AdminApprovalItem(
    val id: String,
    val studentName: String,
    val studentId: String,
    val program: String,
    val category: AdminApprovalCategory,
    val title: String,
    val detail: String,
    val submittedAt: String,
    val urgent: Boolean = false,
    val status: AdminApprovalStatus = AdminApprovalStatus.Pending,
    val signedByBiometric: Boolean = false,
    val decisionNote: String? = null,
    val tuitionRequest: AdminTuitionRequestMeta? = null,
)

/** A recorded campus gate, library, or event QR verification scan. */
data class GateScanRecord(
    val id: String,
    val studentId: String,
    val studentName: String,
    val program: String,
    val gateLabel: String,
    val status: GateScanStatus,
    val note: String,
    val timestamp: String,
    val syncedToServer: Boolean = false,
    val direction: String = "entry",
    val clientScanId: String? = null,
    val scannedAtIso: String? = null,
)

/** An urgent or routine broadcast posted by campus administration. */
data class AdminBroadcastItem(
    val id: String,
    val title: String,
    val message: String,
    val audience: String,
    val urgent: Boolean,
    val sentAt: String,
)

/** A mobile-first field inspection or campus incident report with optional camera evidence. */
data class FieldIncidentReport(
    val id: String,
    val location: String,
    val category: String,
    val notes: String,
    val photoPath: String? = null,
    val timestamp: String,
)

/** Key campus office contact for one-tap dial/email from Campus Ops. */
data class CampusKeyContact(
    val name: String,
    val role: String,
    val office: String,
    val phone: String,
    val email: String,
)

/** Known student lookup record for instant offline gate verification when server is unreachable. */
data class AdminRosterLookup(
    val studentId: String,
    val fullName: String,
    val email: String,
    val program: String,
    val status: GateScanStatus,
    val note: String,
)

/** Live server infrastructure & online presence metrics from KoAkademy. */
data class AdminServerMetrics(
    val onlineTotal: Int = 0,
    val onlineStudents: Int = 0,
    val onlineFaculty: Int = 0,
    val onlineAdmins: Int = 0,
    val onlineWeb: Int = 0,
    val onlineMobile: Int = 0,
    val onlineBoth: Int = 0,
    val phpVersion: String = "8.4",
    val laravelVersion: String = "12.x",
    val environment: String = "production",
    val dbDriver: String = "mysql",
    val cacheDriver: String = "redis",
    val queueDriver: String = "database",
    val pendingJobs: Int = 0,
    val failedJobs: Int = 0,
    val diskUsedPercent: Int = 42,
    val memoryMb: Int = 64,
)

/** Daily unique active users comparing Mobile App vs. Web Portal. */
data class AdminPlatformTrendPoint(
    val label: String,
    val web: Int,
    val mobile: Int,
)

/** Count of active users on a given Mobile or Web version. */
data class AdminAppVersionStat(
    val version: String,
    val users: Int,
    val sharePercent: Int = 0,
    val isLatest: Boolean = false,
)

/** Live online user entry showing exact active platform(s) and active version(s). */
data class AdminOnlineUserItem(
    val id: String,
    val name: String,
    val email: String = "",
    val role: String = "",
    val roleLabel: String = "User",
    val onMobile: Boolean = false,
    val onWeb: Boolean = false,
    val mobilePlatform: String = "",
    val activeMobileVersion: String = "",
    val activeWebVersion: String = "",
    val appVariant: String = "",
    val lastSeenAt: String = "",
    val lastSeenLabel: String = "Active now",
)

/** Real-time presence snapshot (15-minute sliding window) for Mobile & Web active users. */
data class AdminLivePresence(
    val windowMinutes: Int = 15,
    val onlineTotal: Int = 0,
    val onlineWeb: Int = 0,
    val onlineMobile: Int = 0,
    val onlineWebOnly: Int = 0,
    val onlineMobileOnly: Int = 0,
    val onlineBoth: Int = 0,
    val onlineStudents: Int = 0,
    val onlineFaculty: Int = 0,
    val onlineAdmins: Int = 0,
    val webCurrentVersion: String = "",
    val latestMobileVersion: String = "",
    val onlineAppVersions: List<AdminAppVersionStat> = emptyList(),
    val onlineWebVersions: List<AdminAppVersionStat> = emptyList(),
    val onlineUsers: List<AdminOnlineUserItem> = emptyList(),
    val refreshedAt: String = "",
)

/** Lightweight live-refresh payload from `GET /api/v1/admin/presence`. */
data class AdminPresenceRefreshPayload(
    val livePresence: AdminLivePresence,
    val platformUsage7d: AdminPlatformUsage,
    val platformUsage30d: AdminPlatformUsage,
)

/** Historical platform popularity breakdown (Mobile vs. Web) over [periodDays]. */
data class AdminPlatformUsage(
    val periodDays: Int = 7,
    val webUsers: Int = 0,
    val mobileUsers: Int = 0,
    val bothUsers: Int = 0,
    val totalActiveUsers: Int = 0,
    val webSharePercent: Int = 0,
    val mobileSharePercent: Int = 0,
    val popularPlatform: String = "tie",
    val dailyTrend: List<AdminPlatformTrendPoint> = emptyList(),
    val appVersions: List<AdminAppVersionStat> = emptyList(),
    val webVersions: List<AdminAppVersionStat> = emptyList(),
)

/** Single labeled point for native mobile dashboard bar/trend charts. */
data class AdminChartPoint(
    val label: String,
    val value: Int,
)

/** A user account manageable from the Admin mobile app. */
data class AdminManagedUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val roleLabel: String,
    val isOnline: Boolean,
    val isSuspended: Boolean,
    val lastActiveAt: String,
    val activeTokens: Int = 0,
    val emailVerified: Boolean = true,
    val phone: String = "",
    val departmentId: String = "",
    val department: String = "",
    val position: String = "",
    val isDeleted: Boolean = false,
    val twoFactorEnabled: Boolean = false,
    val canEdit: Boolean = true,
    val canDelete: Boolean = true,
    val lastPlatform: String = "",
    val lastAppVersion: String = "",
)

/** Assignable system role option returned for the signed-in administrator's hierarchy level. */
data class AdminUserRoleOption(
    val value: String,
    val label: String,
    val group: String = "Staff",
)

/** Active campus department option for user assignment. */
data class AdminUserDepartmentOption(
    val id: String,
    val code: String,
    val name: String,
)

/** Options bundle driving Create / Edit User sheets. */
data class AdminUserManagementOptions(
    val roles: List<AdminUserRoleOption> = emptyList(),
    val departments: List<AdminUserDepartmentOption> = emptyList(),
    val canCreate: Boolean = true,
)

/** Active mobile/API Sanctum token summary on a user's detail sheet. */
data class AdminUserTokenSummary(
    val id: String,
    val name: String,
    val lastUsedAt: String,
    val createdAt: String = "",
)

/** Summary of a student record linked to a portal user account. */
data class AdminUserLinkedStudent(
    val id: String,
    val studentId: String,
    val fullName: String,
    val program: String,
)

/** Full managed user detail record for viewing and editing. */
data class AdminUserDetail(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val roleLabel: String,
    val phone: String = "",
    val departmentId: String = "",
    val department: String = "",
    val position: String = "",
    val address: String = "",
    val bio: String = "",
    val isOnline: Boolean = false,
    val isSuspended: Boolean = false,
    val isDeleted: Boolean = false,
    val emailVerified: Boolean = true,
    val twoFactorEnabled: Boolean = false,
    val mfaConfigured: Boolean = false,
    val activeTokens: Int = 0,
    val tokens: List<AdminUserTokenSummary> = emptyList(),
    val createdAt: String = "",
    val lastActiveAt: String = "Never",
    val linkedStudent: AdminUserLinkedStudent? = null,
    val canEdit: Boolean = true,
    val canChangeRole: Boolean = true,
    val canDelete: Boolean = true,
    val canManageAccess: Boolean = true,
) {
    fun toManagedUser(): AdminManagedUser = AdminManagedUser(
        id = id,
        name = name,
        email = email,
        role = role,
        roleLabel = roleLabel,
        isOnline = isOnline,
        isSuspended = isSuspended,
        lastActiveAt = lastActiveAt,
        activeTokens = activeTokens,
        emailVerified = emailVerified,
        phone = phone,
        departmentId = departmentId,
        department = department,
        position = position,
        isDeleted = isDeleted,
        twoFactorEnabled = twoFactorEnabled,
        canEdit = canEdit,
        canDelete = canDelete,
    )
}

/** Form payload for creating or updating a campus user account. */
data class AdminUserSavePayload(
    val name: String,
    val email: String,
    val role: String,
    val password: String? = null,
    val phone: String? = null,
    val departmentId: String? = null,
    val department: String? = null,
    val position: String? = null,
    val address: String? = null,
    val bio: String? = null,
    val emailVerified: Boolean = true,
    val twoFactorEnabled: Boolean? = null,
)

/** A recent administrative or system audit trail event. */
data class AdminAuditLogItem(
    val id: String,
    val description: String,
    val event: String,
    val actor: String,
    val subject: String,
    val createdAt: String,
)

/** Single KPI highlight inside a role-scoped admin desk. */
data class AdminDeskHighlight(
    val label: String,
    val value: String,
)

/** Role-scoped operational desk summary (Executive, Registrar, Accounting, Academic, IT, Student Affairs). */
data class AdminDeskSummary(
    val key: String = "executive",
    val title: String = "Executive Desk",
    val subtitle: String = "Institution-wide pulse across academics & finance",
    val highlights: List<AdminDeskHighlight> = emptyList(),
)

/** Current active academic term context controllable by admins. */
data class AdminTermContext(
    val semester: Int = 2,
    val semesterLabel: String = "2nd Semester",
    val schoolYear: String = "2026–2027",
    val maintenanceMode: Boolean = false,
)

/** Finance & collection snapshot for on-the-go bursar/executive triage. */
data class AdminFinanceSummary(
    val totalAssessed: Double = 0.0,
    val totalCollected: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val collectionRatePercent: Int = 0,
    val openTuitionRequests: Int = 0,
    val activeHolds: Int = 0,
)

/** A campus room whose availability can be toggled from mobile. */
data class AdminCampusRoom(
    val id: String,
    val name: String,
    val building: String,
    val type: String,
    val capacity: Int,
    val isActive: Boolean,
    val classesCount: Int = 0,
)

/** An upcoming campus event with RSVP capacity tracking. */
data class AdminUpcomingEvent(
    val id: String,
    val title: String,
    val category: String,
    val location: String,
    val startsAt: String,
    val dayBadge: String,
    val monthBadge: String,
    val rsvpCount: Int = 0,
    val maxAttendees: Int = 0,
)

/** Active administrative or financial hold attached to a student dossier. */
data class AdminStudentHoldBadge(
    val id: String,
    val title: String,
    val office: String,
    val severity: String = "blocking",
)

/** Searchable student record summary for on-the-go registrar & academic lookup. */
data class AdminStudentDossier(
    val id: String,
    val studentId: String,
    val fullName: String,
    val email: String,
    val program: String,
    val status: String,
    val overallTuition: Double = 0.0,
    val balance: Double = 0.0,
    val isCleared: Boolean = true,
    val activeHolds: List<AdminStudentHoldBadge> = emptyList(),
    val lrn: String = "",
    val phone: String = "",
    val gender: String = "",
    val studentType: String = "college",
    val yearLevel: String = "",
    val academicYear: Int = 1,
    val courseId: String = "",
    val programTitle: String = program,
)

/** Searchable active class offering with live enrollment capacity. */
data class AdminClassSnapshot(
    val id: String,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String,
    val facultyName: String,
    val roomName: String,
    val scheduleSummary: String,
    val enrolledCount: Int = 0,
    val capacity: Int = 40,
)

/** Pending write-action approval card surfaced by KoAkademy's role-gated AI Copilot agents. */
data class AdminAiPendingApproval(
    val approvalId: String,
    val tool: String,
    val reason: String,
    val argumentsSummary: String = "",
)

/** Summary of a domain tool invocation executed by an AI Copilot agent. */
data class AdminAiToolCallSummary(
    val id: String,
    val name: String,
    val status: String,
    val successful: Boolean = true,
)

/** Role-gated AI agent option exposed by `GET /api/v1/ai/agents`. */
data class KoAiAgentOption(
    val key: String,
    val label: String,
    val subtitle: String,
    val suggestions: List<String> = emptyList(),
)

/** Structured response from the mobile AI Copilot / Admin AI Assistant. */
data class AdminAiReply(
    val answer: String,
    val metrics: List<AdminDeskHighlight> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val conversationId: String? = null,
    val agentKey: String? = null,
    val status: String = "completed",
    val mode: String = "kpi",
    val pendingApprovals: List<AdminAiPendingApproval> = emptyList(),
    val toolCalls: List<AdminAiToolCallSummary> = emptyList(),
)

/** Grade release readiness snapshot for a class offering. */
data class AdminGradeReleaseItem(
    val id: String,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String,
    val facultyName: String,
    val enrolledCount: Int = 0,
    val gradedCount: Int = 0,
    val finalizedCount: Int = 0,
    val isPublished: Boolean = false,
)

enum class AdminTicketStatus(val label: String, val apiValue: String) {
    Open("Open", "open"),
    InProgress("In Progress", "in_progress"),
    Resolved("Resolved", "resolved"),
    Closed("Closed", "closed"),
}

enum class AdminTicketPriority(val label: String) {
    Low("Low"),
    Normal("Normal"),
    High("High"),
    Urgent("Urgent"),
}

data class AdminTicketReply(
    val id: String,
    val author: String,
    val message: String,
    val createdAt: String,
)

data class AdminHelpTicket(
    val id: String,
    val subject: String,
    val message: String,
    val type: String,
    val status: AdminTicketStatus,
    val priority: AdminTicketPriority,
    val reporterName: String,
    val reporterEmail: String,
    val createdAt: String,
    val replies: List<AdminTicketReply> = emptyList(),
)

/** Emergency campus feature toggle / kill-switch controllable from mobile. */
data class AdminFeatureToggle(
    val key: String,
    val label: String,
    val description: String,
    val enabled: Boolean,
)

/** Single daily tuition/cashier collection bar point for the Admin Pulse revenue chart. */
data class AdminRevenuePoint(
    val label: String,
    val amount: Double,
)

/** Top program/course enrollment slice for the Admin Pulse donut & proportional chart. */
data class AdminProgramSlice(
    val code: String,
    val title: String,
    val count: Int,
    val percent: Int,
)

/** Tuition settlement status distribution across active students. */
data class AdminPaymentHealth(
    val fullyPaid: Int = 0,
    val partial: Int = 0,
    val unpaid: Int = 0,
) {
    val total: Int get() = (fullyPaid + partial + unpaid).coerceAtLeast(1)
}

/** Admissions, document compliance, and hold readiness funnel counts. */
data class AdminEnrollmentFunnel(
    val enrolled: Int = 0,
    val pendingApplicants: Int = 0,
    val pendingDocuments: Int = 0,
    val activeHolds: Int = 0,
)

/** Live counts surfaced in the Admin Records Hub. */
data class AdminRecordCounts(
    val students: Int = 0,
    val faculty: Int = 0,
    val departments: Int = 0,
    val courses: Int = 0,
    val rooms: Int = 0,
    val events: Int = 0,
    val pendingDocuments: Int = 0,
    val activeHolds: Int = 0,
)

/** Payment method / channel mix slice for Admin Pulse analytics. */
data class AdminPaymentMethodSlice(
    val label: String,
    val amount: Double,
    val count: Int,
    val percent: Int,
)

/** Active student distribution by year level. */
data class AdminYearLevelSlice(
    val label: String,
    val count: Int,
    val percent: Int,
)

/** Daily campus class schedule load (Mon–Sat). */
data class AdminScheduleDayLoad(
    val day: String,
    val classesCount: Int,
    val roomsUsed: Int,
)

/** Campus room & class capacity utilization metrics. */
data class AdminRoomUtilization(
    val activeRooms: Int = 0,
    val totalRooms: Int = 0,
    val scheduledRooms: Int = 0,
    val avgFillPercent: Int = 0,
    val fullClassesCount: Int = 0,
    val totalClasses: Int = 0,
)

/** Rich institutional analytics driving the revamped Admin Pulse charts. */
data class AdminPulseAnalytics(
    val revenueSeries: List<AdminRevenuePoint> = emptyList(),
    val collectedToday: Double = 0.0,
    val programDistribution: List<AdminProgramSlice> = emptyList(),
    val paymentMethods: List<AdminPaymentMethodSlice> = emptyList(),
    val yearLevels: List<AdminYearLevelSlice> = emptyList(),
    val scheduleLoad: List<AdminScheduleDayLoad> = emptyList(),
    val roomUtilization: AdminRoomUtilization = AdminRoomUtilization(),
    val paymentHealth: AdminPaymentHealth = AdminPaymentHealth(),
    val enrollmentFunnel: AdminEnrollmentFunnel = AdminEnrollmentFunnel(),
    val recordCounts: AdminRecordCounts = AdminRecordCounts(),
)

/** Searchable campus timetable / schedule item in Admin Records & Timetable planner. */
data class AdminScheduleRecord(
    val id: String,
    val classId: String,
    val day: String,
    val dayShort: String,
    val startTime: String,
    val endTime: String,
    val timeRange: String,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String,
    val facultyName: String,
    val roomName: String,
    val building: String = "",
    val deliveryMode: String = "Face to Face",
    val enrolledCount: Int = 0,
    val capacity: Int = 40,
    val roomId: String = "",
    val startTime24: String = "09:00",
    val endTime24: String = "10:30",
    val deliveryModeRaw: String = "face_to_face",
    val status: String = "active",
    val facultyId: String = "",
)

/** Summary card for a campus room inside the Admin Timetable planner. */
data class AdminRoomScheduleSummary(
    val id: String,
    val name: String,
    val building: String = "Main Campus",
    val type: String = "Classroom",
    val capacity: Int = 40,
    val isActive: Boolean = true,
    val slotsCount: Int = 0,
)

/** Combined room list + schedules payload from `/api/v1/admin/records/room-schedules`. */
data class AdminRoomSchedulesPayload(
    val rooms: List<AdminRoomScheduleSummary> = emptyList(),
    val schedules: List<AdminScheduleRecord> = emptyList(),
)

/** Editable schedule values submitted to `PATCH /api/v1/admin/records/schedules/{id}`. */
data class AdminScheduleUpdatePayload(
    val dayOfWeek: String,
    val startTime24: String,
    val endTime24: String,
    val roomId: String? = null,
    val deliveryMode: String = "face_to_face",
    val status: String = "active",
    val force: Boolean = false,
)

/** New schedule slot values submitted to `POST /api/v1/admin/records/schedules`. */
data class AdminScheduleCreatePayload(
    val classId: String,
    val dayOfWeek: String,
    val startTime24: String,
    val endTime24: String,
    val roomId: String? = null,
    val deliveryMode: String = "face_to_face",
    val status: String = "active",
    val force: Boolean = false,
)

data class AdminStudentEnrolledClass(
    val classId: String,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String,
    val facultyName: String,
    val roomName: String,
    val scheduleSummary: String,
)

data class AdminStudentPaymentMini(
    val id: String,
    val receiptNumber: String,
    val amount: Double,
    val paymentMethod: String,
    val paidAt: String,
)

data class AdminStudentDocMini(
    val id: String,
    val label: String,
    val status: String,
)

data class AdminStudentLinkedUser(
    val id: String,
    val name: String,
    val email: String,
    val roleLabel: String,
    val isSuspended: Boolean = false,
    val emailVerified: Boolean = true,
)

/** Full student information & related record displayed and edited in Admin Records. */
data class AdminStudentDetail(
    val id: String,
    val studentId: String,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val program: String,
    val programTitle: String = program,
    val yearLevel: String = "",
    val status: String = "Enrolled",
    val isCleared: Boolean = true,
    val overallTuition: Double = 0.0,
    val totalPaid: Double = 0.0,
    val balance: Double = 0.0,
    val collectionPercent: Int = 100,
    val activeHolds: List<AdminStudentHoldBadge> = emptyList(),
    val enrolledClasses: List<AdminStudentEnrolledClass> = emptyList(),
    val recentPayments: List<AdminStudentPaymentMini> = emptyList(),
    val documents: List<AdminStudentDocMini> = emptyList(),
    // Core Identity & Academic
    val lrn: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val suffix: String = "",
    val studentType: String = "college",
    val studentTypeLabel: String = "College Student",
    val courseId: String = "",
    val academicYear: Int = 1,
    val statusKey: String = "enrolled",
    val shsTrack: String = "",
    val shsStrand: String = "",
    val scholarshipType: String = "",
    val scholarshipDetails: String = "",
    val remarks: String = "",
    // Personal & Contact
    val birthDate: String = "",
    val birthDateLabel: String = "",
    val age: Int = 0,
    val gender: String = "",
    val civilStatus: String = "",
    val nationality: String = "",
    val religion: String = "",
    val address: String = "",
    val cityOfOrigin: String = "",
    val provinceOfOrigin: String = "",
    val birthplace: String = "",
    val bloodType: String = "",
    val currentAddress: String = "",
    val permanentAddress: String = "",
    val hobbies: String = "",
    val specialSkills: String = "",
    // Emergency & Social
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val emergencyContactRelationship: String = "",
    val emergencyContactAddress: String = "",
    val facebook: String = "",
    // Family / Parents & Guardian
    val fatherName: String = "",
    val fatherOccupation: String = "",
    val fatherContact: String = "",
    val fatherEmail: String = "",
    val motherName: String = "",
    val motherOccupation: String = "",
    val motherContact: String = "",
    val motherEmail: String = "",
    val guardianName: String = "",
    val guardianRelationship: String = "",
    val guardianContact: String = "",
    val guardianEmail: String = "",
    val familyAddress: String = "",
    // Educational Background
    val elementarySchool: String = "",
    val elementaryYearGraduated: String = "",
    val juniorHighSchool: String = "",
    val juniorHighYearGraduated: String = "",
    val seniorHighSchool: String = "",
    val seniorHighYearGraduated: String = "",
    val collegeSchool: String = "",
    val collegeCourse: String = "",
    val collegeYearGraduated: String = "",
    // Linked Portal Account
    val linkedUser: AdminStudentLinkedUser? = null,
) {
    fun toDossier(): AdminStudentDossier = AdminStudentDossier(
        id = id,
        studentId = studentId,
        fullName = fullName,
        email = email,
        program = program,
        status = status,
        overallTuition = overallTuition,
        balance = balance,
        isCleared = isCleared,
        activeHolds = activeHolds,
        lrn = lrn,
        phone = phone,
        gender = gender,
        studentType = studentType,
        yearLevel = yearLevel,
        academicYear = academicYear,
        courseId = courseId,
        programTitle = programTitle,
    )
}

/** Direct update payload for editing a student record and its related tables. */
data class AdminStudentUpdatePayload(
    val studentId: String,
    val lrn: String,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val suffix: String,
    val studentType: String,
    val status: String,
    val courseId: String,
    val academicYear: Int?,
    val scholarshipType: String,
    val scholarshipDetails: String,
    val remarks: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val gender: String,
    val civilStatus: String,
    val nationality: String,
    val religion: String,
    val address: String,
    val cityOfOrigin: String,
    val provinceOfOrigin: String,
    val birthplace: String,
    val bloodType: String,
    val currentAddress: String,
    val permanentAddress: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val emergencyContactRelationship: String,
    val emergencyContactAddress: String,
    val facebook: String,
    val fatherName: String,
    val fatherOccupation: String,
    val fatherContact: String,
    val motherName: String,
    val motherOccupation: String,
    val motherContact: String,
    val guardianName: String,
    val guardianRelationship: String,
    val guardianContact: String,
    val familyAddress: String,
    val elementarySchool: String,
    val elementaryYearGraduated: String,
    val juniorHighSchool: String,
    val juniorHighYearGraduated: String,
    val seniorHighSchool: String,
    val seniorHighYearGraduated: String,
    val collegeSchool: String,
    val collegeCourse: String,
    val collegeYearGraduated: String,
)

data class AdminClassScheduleSlot(
    val id: String,
    val day: String,
    val timeRange: String,
    val roomName: String,
    val building: String = "",
    val deliveryMode: String = "Face to Face",
)

data class AdminClassRosterStudent(
    val id: String,
    val studentId: String,
    val fullName: String,
    val program: String,
    val status: String = "Enrolled",
)

/** Rich class detail displayed in the Admin Records Class & Schedule Detail sheet. */
data class AdminClassDetail(
    val id: String,
    val subjectCode: String,
    val subjectTitle: String,
    val section: String,
    val schoolYear: String = "",
    val semester: Int = 1,
    val deliveryMode: String = "Face to Face",
    val facultyName: String,
    val facultyEmail: String = "",
    val roomName: String,
    val building: String = "",
    val enrolledCount: Int,
    val capacity: Int,
    val fillPercent: Int,
    val scheduleSummary: String,
    val schedules: List<AdminClassScheduleSlot> = emptyList(),
    val roster: List<AdminClassRosterStudent> = emptyList(),
)

/** Lightweight Faculty & Staff directory record for mobile viewing & status management. */
data class AdminFacultyRecord(
    val id: String,
    val facultyId: String,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val department: String,
    val position: String = "Instructor",
    val status: String = "active",
    val classesCount: Int = 0,
)

/** Lightweight Academic Department record for mobile viewing & quick CRUD. */
data class AdminDepartmentRecord(
    val id: String,
    val code: String,
    val name: String,
    val headName: String = "",
    val location: String = "",
    val email: String = "",
    val phone: String = "",
    val isActive: Boolean = true,
    val coursesCount: Int = 0,
    val usersCount: Int = 0,
)

/** Read-only Course / Program catalog reference record. */
data class AdminCourseRecord(
    val id: String,
    val code: String,
    val title: String,
    val units: Int = 0,
    val yearLevel: Int = 4,
    val isActive: Boolean = true,
    val studentsCount: Int = 0,
    val subjectsCount: Int = 0,
)

/** Simple Enrollment / Applicant record row. */
data class AdminEnrollmentRecord(
    val id: String,
    val studentName: String,
    val studentId: String,
    val program: String,
    val schoolYear: String,
    val semester: Int,
    val yearLevel: Int = 1,
    val status: String,
    val createdAt: String,
)

/** Student Document verification record (PSA, Form 138, ID Photo, Good Moral). */
data class AdminDocumentRecord(
    val id: String,
    val studentName: String,
    val studentId: String,
    val documentKey: String,
    val documentLabel: String,
    val status: String,
    val fileName: String = "",
    val mimeType: String = "",
    val rejectionReason: String? = null,
    val uploadedAt: String = "Recently",
)

/** Active or released student administrative/financial hold record. */
data class AdminHoldRecord(
    val id: String,
    val studentName: String,
    val studentId: String,
    val office: String,
    val officeLabel: String,
    val severity: String = "blocking",
    val title: String,
    val reason: String,
    val status: String = "active",
    val placedAt: String = "Recently",
)

/** Recent verified cashier/tuition payment receipt record. */
data class AdminPaymentRecord(
    val id: String,
    val studentName: String,
    val studentId: String,
    val receiptNumber: String,
    val paymentMethod: String,
    val amount: Double,
    val status: String = "Paid",
    val paidAt: String = "Today",
    val transactionId: String = "",
    val originKey: String = "cashier_web",
    val originLabel: String = "Cashier Desk",
    val originDetail: String = "",
    val cashierName: String = "Cashier",
    val primaryCategoryLabel: String = "Tuition Fee",
    val description: String = "",
)

/** Coarse-grained mobile admin permission keys returned by `GET /api/v1/admin/portal`. */
object AdminPermission {
    const val VIEW_DASHBOARD = "view_dashboard"
    const val GATE_VERIFICATION = "gate_verification"
    const val REPORT_FIELD_ISSUES = "report_field_issues"
    const val USE_CAMPUS_AI = "use_campus_ai"
    const val VIEW_REPORTS = "view_reports"
    const val MANAGE_APPROVALS = "manage_approvals"
    const val MANAGE_TUITION_REQUESTS = "manage_tuition_requests"
    const val RECORD_PAYMENTS = "record_payments"
    const val VIEW_FINANCE = "view_finance"
    const val MANAGE_STUDENTS = "manage_students"
    const val MANAGE_EVENTS = "manage_events"
    const val MANAGE_CLASSES = "manage_classes"
    const val MANAGE_SCHEDULES = "manage_schedules"
    const val MANAGE_DOCUMENTS = "manage_documents"
    const val MANAGE_DEPARTMENTS = "manage_departments"
    const val PUBLISH_GRADE_RELEASES = "publish_grade_releases"
    const val MANAGE_HOLDS = "manage_holds"
    const val MANAGE_FACULTY = "manage_faculty"
    const val MANAGE_ROOMS = "manage_rooms"
    const val MANAGE_USERS = "manage_users"
    const val SEND_PUSH_NOTIFICATIONS = "send_push_notifications"
    const val MANAGE_SYSTEM_OPERATIONS = "manage_system_operations"
    const val MANAGE_MAINTENANCE_MODE = "manage_maintenance_mode"
    const val MANAGE_FEATURE_TOGGLES = "manage_feature_toggles"
    const val MANAGE_ACADEMIC_TERM = "manage_academic_term"
    const val RETRY_FAILED_JOBS = "retry_failed_jobs"
    const val VIEW_AUDIT_LOGS = "view_audit_logs"
    const val MANAGE_TICKETS = "manage_tickets"

    /** Full permission set used in demo/preview mode and as backward-compatible default for legacy servers. */
    val ALL: Set<String> = setOf(
        VIEW_DASHBOARD,
        GATE_VERIFICATION,
        REPORT_FIELD_ISSUES,
        USE_CAMPUS_AI,
        VIEW_REPORTS,
        MANAGE_APPROVALS,
        MANAGE_TUITION_REQUESTS,
        RECORD_PAYMENTS,
        VIEW_FINANCE,
        MANAGE_STUDENTS,
        MANAGE_EVENTS,
        MANAGE_CLASSES,
        MANAGE_SCHEDULES,
        MANAGE_DOCUMENTS,
        MANAGE_DEPARTMENTS,
        PUBLISH_GRADE_RELEASES,
        MANAGE_HOLDS,
        MANAGE_FACULTY,
        MANAGE_ROOMS,
        MANAGE_USERS,
        SEND_PUSH_NOTIFICATIONS,
        MANAGE_SYSTEM_OPERATIONS,
        MANAGE_MAINTENANCE_MODE,
        MANAGE_FEATURE_TOGGLES,
        MANAGE_ACADEMIC_TERM,
        RETRY_FAILED_JOBS,
        VIEW_AUDIT_LOGS,
        MANAGE_TICKETS,
    )
}

/** Standard pagination envelope returned by paginated Admin V1 endpoints. */
data class AdminPageMeta(
    val currentPage: Int = 1,
    val perPage: Int = 40,
    val total: Int = 0,
    val lastPage: Int = 1,
    val hasMore: Boolean = false,
)

/** Generic paginated slice of Admin records. */
data class AdminPageResult<T>(
    val items: List<T>,
    val meta: AdminPageMeta = AdminPageMeta(total = items.size),
)

/** Summary counts returned by `GET /api/v1/admin/tuition-update-requests`. */
data class AdminTuitionUpdateQueueSummary(
    val total: Int = 0,
    val open: Int = 0,
    val pending: Int = 0,
    val inReview: Int = 0,
    val resolved: Int = 0,
    val rejected: Int = 0,
)

/** Individual student tuition update request inside the dedicated Admin Finance queue. */
data class AdminTuitionUpdateQueueItem(
    val id: Long,
    val approvalId: String,
    val studentName: String,
    val studentId: String,
    val schoolYear: String,
    val semester: Int,
    val concernType: String,
    val amount: Double? = null,
    val receiptNumber: String? = null,
    val details: String = "",
    val status: String = "pending",
    val resolutionNote: String? = null,
    val reviewerName: String? = null,
    val submittedAt: String = "Recently",
    val overallTuition: Double? = null,
    val paidBefore: Double? = null,
    val balanceBefore: Double? = null,
    val receipts: List<AdminTuitionReceiptAttachment> = emptyList(),
) {
    val isOpen: Boolean
        get() = status.equals("pending", ignoreCase = true) || status.equals("in_review", ignoreCase = true)

    val isMissingPayment: Boolean
        get() = concernType.equals("missing_payment", ignoreCase = true)

    val concernLabel: String
        get() = when (concernType.lowercase()) {
            "missing_payment" -> "Missing Payment"
            "discount" -> "Scholarship / Discount"
            "subject_change" -> "Added / Dropped Subject"
            else -> "Tuition Concern"
        }

    fun toTuitionMeta(): AdminTuitionRequestMeta = AdminTuitionRequestMeta(
        requestId = id,
        concernType = concernType,
        amount = amount,
        receiptNumber = receiptNumber,
        schoolYear = schoolYear,
        semester = semester,
        requestStatus = status,
        reviewerName = reviewerName,
        overallTuition = overallTuition,
        paidBefore = paidBefore,
        balanceBefore = balanceBefore,
        receipts = receipts,
    )
}

/** Paginated response from `GET /api/v1/admin/tuition-update-requests`. */
data class AdminTuitionUpdateQueuePage(
    val currency: String = "₱",
    val summary: AdminTuitionUpdateQueueSummary = AdminTuitionUpdateQueueSummary(),
    val requests: List<AdminTuitionUpdateQueueItem> = emptyList(),
    val meta: AdminPageMeta = AdminPageMeta(total = requests.size),
)

/** Snapshot of the Admin mobile command center. */
data class AdminPortalData(
    val term: String,
    val office: String,
    val activeStudents: Int,
    val activeFaculty: Int,
    val activeClasses: Int,
    val gateCheckInsToday: Int,
    val collectionRatePercent: Int,
    val serverHealthLabel: String,
    val approvals: List<AdminApprovalItem>,
    val recentBroadcasts: List<AdminBroadcastItem>,
    val keyContacts: List<CampusKeyContact>,
    val offlineRoster: List<AdminRosterLookup> = emptyList(),
    val totalUsers: Int = activeStudents + activeFaculty + 24,
    val suspendedUsers: Int = 2,
    val serverMetrics: AdminServerMetrics = AdminServerMetrics(),
    val livePresence: AdminLivePresence = AdminLivePresence(),
    val platformUsage7d: AdminPlatformUsage = AdminPlatformUsage(),
    val platformUsage30d: AdminPlatformUsage = AdminPlatformUsage(periodDays = 30),
    val activitySeries: List<AdminChartPoint> = emptyList(),
    val managedUsers: List<AdminManagedUser> = emptyList(),
    val tickets: List<AdminHelpTicket> = emptyList(),
    val featureToggles: List<AdminFeatureToggle> = emptyList(),
    val auditLogs: List<AdminAuditLogItem> = emptyList(),
    val desk: AdminDeskSummary = AdminDeskSummary(),
    val termContext: AdminTermContext = AdminTermContext(),
    val financeSummary: AdminFinanceSummary = AdminFinanceSummary(collectionRatePercent = collectionRatePercent),
    val rooms: List<AdminCampusRoom> = emptyList(),
    val upcomingEvents: List<AdminUpcomingEvent> = emptyList(),
    val analytics: AdminPulseAnalytics = AdminPulseAnalytics(),
    val staffRole: String = "admin",
    val permissions: Set<String> = AdminPermission.ALL,
) {
    fun hasPermission(permission: String): Boolean = permission in permissions

    fun hasAnyPermission(vararg required: String): Boolean = required.any { it in permissions }

    val pendingApprovalsCount: Int
        get() = approvals.count { it.status == AdminApprovalStatus.Pending }

    val urgentApprovalsCount: Int
        get() = approvals.count { it.status == AdminApprovalStatus.Pending && it.urgent }

    val openTicketsCount: Int
        get() = tickets.count { it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress }

    val urgentTicketsCount: Int
        get() = tickets.count {
            (it.status == AdminTicketStatus.Open || it.status == AdminTicketStatus.InProgress) &&
                (it.priority == AdminTicketPriority.Urgent || it.priority == AdminTicketPriority.High)
        }
}

private fun decodePercentParam(raw: String): String {
    val plusDecoded = raw.replace('+', ' ')
    val out = StringBuilder(plusDecoded.length)
    var i = 0
    while (i < plusDecoded.length) {
        val ch = plusDecoded[i]
        if (ch == '%' && i + 2 < plusDecoded.length) {
            val hex = plusDecoded.substring(i + 1, i + 3)
            val code = hex.toIntOrNull(16)
            if (code != null) {
                out.append(code.toChar())
                i += 3
                continue
            }
        }
        out.append(ch)
        i++
    }
    return out.toString().trim()
}

private fun extractJsonStringField(json: String, vararg keys: String): String? {
    for (key in keys) {
        val regex = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"([^\"]+)\"", RegexOption.IGNORE_CASE)
        val match = regex.find(json)?.groupValues?.getOrNull(1)?.trim()
        if (!match.isNullOrEmpty()) return match
    }
    return null
}

/**
 * Extracts student ID, email, and optional display name from any QR code or 1D/2D barcode payload:
 * - JSON QR (`{"student_id":"2024-00123","email":"ada@school.edu","name":"Ada Santos"}`)
 * - Deep links & verification URLs (`koakademy://verify?student_id=...&email=...`, `https://.../students/2024-00123`)
 * - Pipe-delimited Campus ID QR (`KOAKADEMY|2024-00123|Ada Santos|ada@school.edu`)
 * - Key-value / multi-line QR (`STUDENT_ID: 2024-00123\nEMAIL: ada@school.edu` or `ID:2024-00123`)
 * - 1D barcodes (Code 128B / Code 39 / numeric student IDs such as `2024-00123` or `202600045`)
 * - Plain institutional emails (`ada.santos@school.edu`)
 */
fun parseStudentScanPayload(
    raw: String,
    formatLabel: String = "QR / Barcode",
): ParsedStudentScan {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) {
        return ParsedStudentScan(null, null, null, "", formatLabel)
    }

    // 1. JSON payload e.g. {"student_id":"2024-00123","email":"ada@school.edu","name":"Ada Santos"}
    if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
        val id = extractJsonStringField(trimmed, "student_id", "studentId", "student_no", "studentNo", "id")
        val email = extractJsonStringField(trimmed, "email", "student_email", "studentEmail")
        val name = extractJsonStringField(trimmed, "full_name", "fullName", "name", "student_name")
        if (!id.isNullOrBlank() || !email.isNullOrBlank()) {
            return ParsedStudentScan(id, email, name, trimmed, formatLabel)
        }
    }

    // 2. Query parameters e.g. koakademy://verify?student_id=2024-00123&email=ada%40school.edu
    if (trimmed.contains("?")) {
        val query = trimmed.substringAfter("?").substringBefore("#")
        val params = query.split("&").mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) {
                null
            } else {
                part.substring(0, idx).lowercase() to decodePercentParam(part.substring(idx + 1))
            }
        }.toMap()
        val id = params["student_id"] ?: params["studentid"] ?: params["student"] ?: params["student_no"] ?: params["id"]
        val email = params["email"]
        val name = params["name"] ?: params["full_name"]
        if (!id.isNullOrBlank() || !email.isNullOrBlank()) {
            return ParsedStudentScan(
                studentId = id?.takeIf { it.isNotBlank() },
                email = email?.takeIf { it.isNotBlank() },
                displayName = name?.takeIf { it.isNotBlank() },
                rawValue = trimmed,
                formatLabel = formatLabel,
            )
        }
    }

    // 3. URL path segment containing student ID e.g. https://portal.school.edu/verify/student/2024-00123
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("koakademy://", ignoreCase = true)
    ) {
        val path = trimmed.substringBefore("?").substringBefore("#").trimEnd('/')
        val lastSegment = decodePercentParam(path.substringAfterLast('/'))
        if (Regex("^[A-Za-z0-9_-]*\\d{4}[-_]?\\d{3,}$").matches(lastSegment) ||
            Regex("^\\d{6,}$").matches(lastSegment)
        ) {
            return ParsedStudentScan(lastSegment, null, null, trimmed, formatLabel)
        }
    }

    // 4. Pipe-delimited campus ID format e.g. KOAKADEMY|2024-00123|Ada Santos|ada@school.edu
    if (trimmed.contains("|")) {
        val tokens = trimmed.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        val email = tokens.firstOrNull { it.contains("@") }
        val id = tokens.firstOrNull { Regex("^[A-Za-z]{0,4}[-_]?\\d{4}[-_]?\\d{3,}$").matches(it) }
            ?: tokens.getOrNull(1)?.takeIf { !it.contains("@") }
        val name = tokens.firstOrNull { token ->
            token != id && token != email &&
                !token.equals("KOAKADEMY", ignoreCase = true) &&
                !token.equals("STUDENT", ignoreCase = true)
        }
        if (id != null || email != null) {
            return ParsedStudentScan(id, email, name, trimmed, formatLabel)
        }
    }

    // 5. Multi-line or semicolon key-value QR e.g. STUDENT_ID: 2024-00123\nEMAIL: ada@school.edu
    if (trimmed.contains('\n') || trimmed.contains(';')) {
        val lines = trimmed.split('\n', ';').map { it.trim() }.filter { it.isNotEmpty() }
        var foundId: String? = null
        var foundEmail: String? = null
        var foundName: String? = null
        for (line in lines) {
            val sep = when {
                line.contains(':') -> ':'
                line.contains('=') -> '='
                else -> null
            }
            if (sep != null) {
                val key = line.substringBefore(sep).trim().lowercase()
                val value = line.substringAfter(sep).trim()
                if (value.isEmpty()) continue
                when {
                    key in listOf("student_id", "student id", "studentid", "id", "student_no", "student no") -> foundId = value
                    key in listOf("email", "student_email", "e-mail") -> foundEmail = value
                    key in listOf("name", "full_name", "full name", "student_name") -> foundName = value
                }
            } else if (line.contains("@") && !line.contains(" ")) {
                foundEmail = line
            } else if (foundId == null && Regex("^\\d{4}[-_]?\\d{3,}$").matches(line)) {
                foundId = line
            }
        }
        if (foundId != null || foundEmail != null) {
            return ParsedStudentScan(foundId, foundEmail, foundName, trimmed, formatLabel)
        }
    }

    // 6. Plain email
    if (trimmed.contains("@") && !trimmed.contains(" ")) {
        return ParsedStudentScan(null, trimmed, null, trimmed, formatLabel)
    }

    // 7. Prefixed or raw 1D barcode / student ID (Code 128B, Code 39, etc.)
    val cleanedId = trimmed
        .replace(Regex("^(STUDENT[_\\s-]?ID|STUDENT|STU|ID)\\s*[:=]\\s*", RegexOption.IGNORE_CASE), "")
        .trim()
    return ParsedStudentScan(cleanedId.ifEmpty { null }, null, null, trimmed, formatLabel)
}

/**
 * Extracts a student ID or email from a raw Digital Campus ID QR string, barcode, deep link,
 * or typed input. Supports JSON, `koakademy://verify?student_id=...`, pipe-delimited IDs,
 * `ID:2024-00123`, Code 128B barcodes, or plain student IDs / emails.
 */
fun parseCampusQrScan(raw: String): Pair<String?, String?> {
    val parsed = parseStudentScanPayload(raw)
    return parsed.studentId to parsed.email
}

/** Exports gate scan logs as a clean RFC-4180 CSV string for registrar/security archival. */
fun buildGateScanLogCsv(scans: List<GateScanRecord>): String = buildString {
    appendLine("Timestamp,Gate,Student ID,Student Name,Program,Status,Note,Synced")
    scans.forEach { scan ->
        fun esc(v: String) = "\"" + v.replace("\"", "\"\"") + "\""
        appendLine(
            listOf(
                esc(scan.timestamp),
                esc(scan.gateLabel),
                esc(scan.studentId),
                esc(scan.studentName),
                esc(scan.program),
                esc(scan.status.label),
                esc(scan.note),
                if (scan.syncedToServer) "Yes" else "Offline",
            ).joinToString(","),
        )
    }
}

/** Exports biometric-signed approval audit decisions as CSV. */
fun buildApprovalAuditCsv(approvals: List<AdminApprovalItem>): String = buildString {
    appendLine("ID,Category,Student ID,Student Name,Request,Status,Biometric Signed,Note")
    approvals.forEach { item ->
        fun esc(v: String) = "\"" + v.replace("\"", "\"\"") + "\""
        appendLine(
            listOf(
                esc(item.id),
                esc(item.category.label),
                esc(item.studentId),
                esc(item.studentName),
                esc(item.title),
                esc(item.status.label),
                if (item.signedByBiometric) "Yes" else "No",
                esc(item.decisionNote.orEmpty()),
            ).joinToString(","),
        )
    }
}

val SampleAdminPortal = AdminPortalData(
    term = "2nd Semester · AY 2026–2027",
    office = "Office of the Registrar & Campus Operations",
    activeStudents = 2480,
    activeFaculty = 134,
    activeClasses = 312,
    gateCheckInsToday = 1642,
    collectionRatePercent = 87,
    serverHealthLabel = "All campus services healthy",
    approvals = listOf(
        AdminApprovalItem(
            id = "TUR-204",
            studentName = "Ada Santos",
            studentId = "2024-00123",
            program = "2026–2027 · 1st Sem",
            category = AdminApprovalCategory.Finance,
            title = "Tuition Request · Payment Not Reflected",
            detail = "OR #GCASH-2026-88341 · Paid ₱4,500.00 via GCash Bills Payment on Oct 19 for Prelim installment; still unposted on ledger.",
            submittedAt = "12m ago",
            urgent = true,
            tuitionRequest = AdminTuitionRequestMeta(
                requestId = 204L,
                concernType = "missing_payment",
                amount = 4_500.0,
                receiptNumber = "GCASH-2026-88341",
                schoolYear = "2026-2027",
                semester = 1,
                requestStatus = "pending",
                overallTuition = 42_600.0,
                paidBefore = 30_150.0,
                balanceBefore = 12_450.0,
                receipts = listOf(
                    AdminTuitionReceiptAttachment(
                        id = 101L,
                        receiptNumber = "GCASH-2026-88341",
                        amount = 4_500.0,
                        fileName = "gcash_receipt_oct19.jpg",
                        mimeType = "image/jpeg",
                    ),
                ),
            ),
        ),
        AdminApprovalItem(
            id = "APR-1042",
            studentName = "Ada Santos",
            studentId = "2024-00123",
            program = "BSCS 2A",
            category = AdminApprovalCategory.Enrollment,
            title = "Late subject add · CS 204 Lab",
            detail = "Department chair endorsed; 21/24 units within load cap.",
            submittedAt = "25m ago",
            urgent = true,
        ),
        AdminApprovalItem(
            id = "APR-1041",
            studentName = "Marco Villanueva",
            studentId = "2023-00819",
            program = "BSIT 3B",
            category = AdminApprovalCategory.Clearance,
            title = "Final exam clearance override",
            detail = "Promissory note verified by Bursar; remaining ₱4,500 due Friday.",
            submittedAt = "38m ago",
            urgent = true,
        ),
        AdminApprovalItem(
            id = "TUR-201",
            studentName = "Clarisse Mendoza",
            studentId = "2022-00412",
            program = "2026–2027 · 1st Sem",
            category = AdminApprovalCategory.Finance,
            title = "Tuition Request · Discount Concern",
            detail = "Dean's Lister 50% academic grant (₱5,000.00) not yet deducted from overall assessment.",
            submittedAt = "1h ago",
            urgent = false,
            tuitionRequest = AdminTuitionRequestMeta(
                requestId = 201L,
                concernType = "discount",
                amount = 5_000.0,
                schoolYear = "2026-2027",
                semester = 1,
                requestStatus = "pending",
                overallTuition = 39_800.0,
                paidBefore = 24_800.0,
                balanceBefore = 15_000.0,
            ),
        ),
        AdminApprovalItem(
            id = "APR-1036",
            studentName = "Rafael Lim",
            studentId = "2025-01102",
            program = "BSCS 1C",
            category = AdminApprovalCategory.Document,
            title = "Certificate of Good Moral Character",
            detail = "Requested for DOST scholarship renewal · no disciplinary record.",
            submittedAt = "3h ago",
            urgent = false,
        ),
        AdminApprovalItem(
            id = "APR-1034",
            studentName = "Bianca Torres",
            studentId = "2024-00588",
            program = "BSN 2A",
            category = AdminApprovalCategory.Clearance,
            title = "Clinical rotation library clearance",
            detail = "All 4 borrowed reference texts returned at Main Library.",
            submittedAt = "5h ago",
            urgent = false,
        ),
    ),
    recentBroadcasts = listOf(
        AdminBroadcastItem(
            id = "BC-901",
            title = "Midterm permit validation open",
            message = "Students may present their Digital Campus ID QR at Main Gate and exam rooms starting 7:00 AM.",
            audience = "All Students & Faculty",
            urgent = false,
            sentAt = "Today · 7:15 AM",
        ),
        AdminBroadcastItem(
            id = "BC-900",
            title = "Science Wing Room 302 relocated",
            message = "AC maintenance in progress; 10:00 AM–2:00 PM classes moved to Engineering Hall 204.",
            audience = "College of Computing & Engineering",
            urgent = true,
            sentAt = "Yesterday · 4:40 PM",
        ),
    ),
    keyContacts = listOf(
        CampusKeyContact(
            name = "Chief Mateo Navarro",
            role = "Head of Campus Security",
            office = "Main Gate Command Post",
            phone = "+63285550199",
            email = "security@school.edu",
        ),
        CampusKeyContact(
            name = "Engr. Paolo Bautista",
            role = "IT Infrastructure & Network Lead",
            office = "MIS Data Center · Rm 104",
            phone = "+63285550188",
            email = "itsupport@school.edu",
        ),
        CampusKeyContact(
            name = "Atty. Sofia Delgado",
            role = "Dean of Student Affairs",
            office = "Student Center · 2F",
            phone = "+63285550177",
            email = "osa@school.edu",
        ),
        CampusKeyContact(
            name = "Ms. Lorna Perez",
            role = "Chief Bursar & Cashier",
            office = "Finance Wing · Window 1",
            phone = "+63285550166",
            email = "bursar@school.edu",
        ),
    ),
    offlineRoster = listOf(
        AdminRosterLookup(
            studentId = "2024-00123",
            fullName = "Ada Santos",
            email = "ada.santos@school.edu",
            program = "BS Computer Science · 2nd Year · CS-2A",
            status = GateScanStatus.Verified,
            note = "Enrolled · Cleared for campus & exams",
        ),
        AdminRosterLookup(
            studentId = "2023-00819",
            fullName = "Marco Villanueva",
            email = "m.villanueva@school.edu",
            program = "BS Information Technology · 3rd Year · IT-3B",
            status = GateScanStatus.FinancialHold,
            note = "Pending Bursar clearance · ₱4,500 balance",
        ),
        AdminRosterLookup(
            studentId = "2022-00412",
            fullName = "Clarisse Mendoza",
            email = "c.mendoza@school.edu",
            program = "BS Accountancy · 4th Year · BSA-4A",
            status = GateScanStatus.Verified,
            note = "Enrolled · Dean's Lister · Cleared",
        ),
    ),
    totalUsers = 2638,
    suspendedUsers = 2,
    serverMetrics = AdminServerMetrics(
        onlineTotal = 184,
        onlineStudents = 152,
        onlineFaculty = 26,
        onlineAdmins = 6,
        onlineWeb = 74,
        onlineMobile = 128,
        onlineBoth = 18,
        phpVersion = "8.4.5",
        laravelVersion = "12.4",
        environment = "production",
        dbDriver = "mysql",
        cacheDriver = "redis",
        queueDriver = "redis",
        pendingJobs = 3,
        failedJobs = 0,
        diskUsedPercent = 48,
        memoryMb = 92,
    ),
    livePresence = AdminLivePresence(
        windowMinutes = 15,
        onlineTotal = 184,
        onlineWeb = 74,
        onlineMobile = 128,
        onlineWebOnly = 56,
        onlineMobileOnly = 110,
        onlineBoth = 18,
        onlineStudents = 152,
        onlineFaculty = 26,
        onlineAdmins = 6,
        webCurrentVersion = "1.33.0",
        latestMobileVersion = "0.5.23",
        onlineAppVersions = listOf(
            AdminAppVersionStat(version = "0.5.23", users = 104, sharePercent = 81, isLatest = true),
            AdminAppVersionStat(version = "0.5.22", users = 19, sharePercent = 15, isLatest = false),
            AdminAppVersionStat(version = "0.5.21", users = 5, sharePercent = 4, isLatest = false),
        ),
        onlineWebVersions = listOf(
            AdminAppVersionStat(version = "1.33.0", users = 71, sharePercent = 96, isLatest = true),
            AdminAppVersionStat(version = "Previous build", users = 3, sharePercent = 4, isLatest = false),
        ),
        onlineUsers = listOf(
            AdminOnlineUserItem(
                id = "101",
                name = "Ada Santos",
                email = "ada.santos@school.edu",
                role = "student",
                roleLabel = "Student",
                onMobile = true,
                onWeb = true,
                mobilePlatform = "android",
                activeMobileVersion = "0.5.23",
                activeWebVersion = "1.33.0",
                appVariant = "official",
                lastSeenLabel = "Active now",
            ),
            AdminOnlineUserItem(
                id = "102",
                name = "Prof. Marisol Cruz",
                email = "m.cruz@school.edu",
                role = "instructor",
                roleLabel = "Instructor",
                onMobile = false,
                onWeb = true,
                activeWebVersion = "1.33.0",
                lastSeenLabel = "Active now",
            ),
            AdminOnlineUserItem(
                id = "108",
                name = "Elena Reyes",
                email = "elena.reyes@school.edu",
                role = "admin",
                roleLabel = "Administrator",
                onMobile = true,
                onWeb = true,
                mobilePlatform = "android",
                activeMobileVersion = "0.5.23",
                activeWebVersion = "1.33.0",
                appVariant = "official",
                lastSeenLabel = "Active now",
            ),
            AdminOnlineUserItem(
                id = "109",
                name = "Liam Navarro",
                email = "l.navarro@school.edu",
                role = "student",
                roleLabel = "Student",
                onMobile = true,
                onWeb = false,
                mobilePlatform = "android",
                activeMobileVersion = "0.5.23",
                appVariant = "official",
                lastSeenLabel = "1m ago",
            ),
            AdminOnlineUserItem(
                id = "110",
                name = "Sofia Dela Cruz",
                email = "s.delacruz@school.edu",
                role = "student",
                roleLabel = "Student",
                onMobile = true,
                onWeb = false,
                mobilePlatform = "ios",
                activeMobileVersion = "0.5.22",
                appVariant = "official",
                lastSeenLabel = "3m ago",
            ),
            AdminOnlineUserItem(
                id = "111",
                name = "Engr. Rafael Mendoza",
                email = "r.mendoza@school.edu",
                role = "instructor",
                roleLabel = "Faculty",
                onMobile = false,
                onWeb = true,
                activeWebVersion = "Previous build",
                lastSeenLabel = "4m ago",
            ),
            AdminOnlineUserItem(
                id = "112",
                name = "Katrina Villanueva",
                email = "k.villanueva@school.edu",
                role = "student",
                roleLabel = "Student",
                onMobile = true,
                onWeb = false,
                mobilePlatform = "android",
                activeMobileVersion = "0.5.21",
                appVariant = "official",
                lastSeenLabel = "6m ago",
            ),
        ),
        refreshedAt = "Just now",
    ),
    platformUsage7d = AdminPlatformUsage(
        periodDays = 7,
        webUsers = 412,
        mobileUsers = 688,
        bothUsers = 164,
        totalActiveUsers = 936,
        webSharePercent = 37,
        mobileSharePercent = 63,
        popularPlatform = "mobile",
        dailyTrend = listOf(
            AdminPlatformTrendPoint("Nov 30", web = 148, mobile = 264),
            AdminPlatformTrendPoint("Dec 1", web = 212, mobile = 390),
            AdminPlatformTrendPoint("Dec 2", web = 228, mobile = 432),
            AdminPlatformTrendPoint("Dec 3", web = 196, mobile = 418),
            AdminPlatformTrendPoint("Dec 4", web = 244, mobile = 468),
            AdminPlatformTrendPoint("Dec 5", web = 182, mobile = 352),
            AdminPlatformTrendPoint("Dec 6", web = 264, mobile = 514),
        ),
        appVersions = listOf(
            AdminAppVersionStat("0.5.23", 512, sharePercent = 74, isLatest = true),
            AdminAppVersionStat("0.5.22", 134, sharePercent = 19, isLatest = false),
            AdminAppVersionStat("0.5.21", 42, sharePercent = 6, isLatest = false),
        ),
        webVersions = listOf(
            AdminAppVersionStat("1.33.0", 398, sharePercent = 97, isLatest = true),
            AdminAppVersionStat("Previous build", 14, sharePercent = 3, isLatest = false),
        ),
    ),
    platformUsage30d = AdminPlatformUsage(
        periodDays = 30,
        webUsers = 980,
        mobileUsers = 1480,
        bothUsers = 420,
        totalActiveUsers = 2040,
        webSharePercent = 40,
        mobileSharePercent = 60,
        popularPlatform = "mobile",
        dailyTrend = List(30) { idx ->
            val dayNum = idx + 1
            val isWeekend = (dayNum % 7 == 0) || (dayNum % 7 == 6)
            val baseMobile = if (isWeekend) 240 + (idx * 5) else 410 + (idx * 6)
            val baseWeb = if (isWeekend) 120 + (idx * 2) else 250 + (idx * 3)
            AdminPlatformTrendPoint(
                label = if (dayNum <= 24) "Nov ${dayNum + 6}" else "Dec ${dayNum - 24}",
                web = baseWeb,
                mobile = baseMobile,
            )
        },
        appVersions = listOf(
            AdminAppVersionStat("0.5.23", 1042, sharePercent = 70, isLatest = true),
            AdminAppVersionStat("0.5.22", 318, sharePercent = 21, isLatest = false),
            AdminAppVersionStat("0.5.21", 120, sharePercent = 8, isLatest = false),
        ),
        webVersions = listOf(
            AdminAppVersionStat("1.33.0", 956, sharePercent = 98, isLatest = true),
            AdminAppVersionStat("Previous build", 24, sharePercent = 2, isLatest = false),
        ),
    ),
    activitySeries = listOf(
        AdminChartPoint("Wed", 612),
        AdminChartPoint("Thu", 745),
        AdminChartPoint("Fri", 698),
        AdminChartPoint("Sat", 284),
        AdminChartPoint("Sun", 196),
        AdminChartPoint("Mon", 884),
        AdminChartPoint("Tue", 942),
    ),
    managedUsers = listOf(
        AdminManagedUser(
            id = "101",
            name = "Ada Santos",
            email = "ada.santos@school.edu",
            role = "student",
            roleLabel = "Student",
            isOnline = true,
            isSuspended = false,
            lastActiveAt = "Active now",
            activeTokens = 2,
        ),
        AdminManagedUser(
            id = "102",
            name = "Marisol Cruz",
            email = "m.cruz@school.edu",
            role = "instructor",
            roleLabel = "Instructor",
            isOnline = true,
            isSuspended = false,
            lastActiveAt = "2m ago",
            activeTokens = 1,
        ),
        AdminManagedUser(
            id = "103",
            name = "Marco Villanueva",
            email = "m.villanueva@school.edu",
            role = "student",
            roleLabel = "Student",
            isOnline = false,
            isSuspended = false,
            lastActiveAt = "1h ago",
            activeTokens = 1,
        ),
        AdminManagedUser(
            id = "104",
            name = "Engr. Paolo Bautista",
            email = "itsupport@school.edu",
            role = "it_support",
            roleLabel = "IT Support",
            isOnline = true,
            isSuspended = false,
            lastActiveAt = "Active now",
            activeTokens = 3,
        ),
        AdminManagedUser(
            id = "105",
            name = "Daniel Gomez",
            email = "d.gomez@school.edu",
            role = "student",
            roleLabel = "Student",
            isOnline = false,
            isSuspended = true,
            lastActiveAt = "3d ago",
            activeTokens = 0,
        ),
    ),
    tickets = listOf(
        AdminHelpTicket(
            id = "408",
            subject = "Unable to view midterm grade sheet in CS 204",
            message = "I submitted my midterm exam last Friday, but the mobile portal still shows Pending.",
            type = "academic",
            status = AdminTicketStatus.Open,
            priority = AdminTicketPriority.High,
            reporterName = "Ada Santos",
            reporterEmail = "ada.santos@school.edu",
            createdAt = "18m ago",
        ),
        AdminHelpTicket(
            id = "407",
            subject = "OR #2026-8834 payment not reflected on balance",
            message = "Paid ₱4,500 at Window 2 this morning; my clearance is still on hold for tomorrow's exam.",
            type = "finance",
            status = AdminTicketStatus.Open,
            priority = AdminTicketPriority.Urgent,
            reporterName = "Marco Villanueva",
            reporterEmail = "m.villanueva@school.edu",
            createdAt = "42m ago",
        ),
        AdminHelpTicket(
            id = "405",
            subject = "Request passkey reset after phone replacement",
            message = "Switched to a new Android phone and need my previous session tokens revoked.",
            type = "account",
            status = AdminTicketStatus.InProgress,
            priority = AdminTicketPriority.Normal,
            reporterName = "Marisol Cruz",
            reporterEmail = "m.cruz@school.edu",
            createdAt = "2h ago",
            replies = listOf(
                AdminTicketReply(
                    id = "R-1",
                    author = "Elena Reyes",
                    message = "Revoking your old mobile tokens now — please try signing in again.",
                    createdAt = "1h ago",
                ),
            ),
        ),
    ),
    featureToggles = listOf(
        AdminFeatureToggle(
            key = "online_enrollment_enabled",
            label = "Online Enrollment",
            description = "Allow students to submit online enrollment requests.",
            enabled = true,
        ),
        AdminFeatureToggle(
            key = "enable_clearance_check",
            label = "Clearance Gate Check",
            description = "Require office clearances before exam/enrollment release.",
            enabled = true,
        ),
        AdminFeatureToggle(
            key = "enable_qr_codes",
            label = "Campus QR Verification",
            description = "Enable Digital Campus ID & mobile connect QR codes.",
            enabled = true,
        ),
        AdminFeatureToggle(
            key = "library_module_enabled",
            label = "Library Module",
            description = "Expose library catalog and borrowing checks.",
            enabled = false,
        ),
    ),
    auditLogs = listOf(
        AdminAuditLogItem(
            id = "AUD-1",
            description = "Approved enrollment application for Ada Santos",
            event = "updated",
            actor = "Elena Reyes",
            subject = "StudentEnrollment #1042",
            createdAt = "15m ago",
        ),
        AdminAuditLogItem(
            id = "AUD-2",
            description = "Published campus broadcast: Midterm permit validation open",
            event = "created",
            actor = "Elena Reyes",
            subject = "Announcement #901",
            createdAt = "2h ago",
        ),
    ),
    desk = AdminDeskSummary(
        key = "executive",
        title = "Executive Desk",
        subtitle = "Institution-wide pulse across academics & finance",
        highlights = listOf(
            AdminDeskHighlight("Collection", "87%"),
            AdminDeskHighlight("Pending Queue", "5"),
            AdminDeskHighlight("Active Rooms", "4"),
        ),
    ),
    termContext = AdminTermContext(
        semester = 2,
        semesterLabel = "2nd Semester",
        schoolYear = "2026–2027",
        maintenanceMode = false,
    ),
    financeSummary = AdminFinanceSummary(
        totalAssessed = 48_250_000.0,
        totalCollected = 41_977_500.0,
        totalOutstanding = 6_272_500.0,
        collectionRatePercent = 87,
        openTuitionRequests = 6,
        activeHolds = 14,
    ),
    rooms = listOf(
        AdminCampusRoom("1", "CS Lab 301", "Science Wing", "Computer Lab", 42, true, 6),
        AdminCampusRoom("2", "Eng Hall 204", "Engineering Wing", "Lecture Hall", 60, true, 5),
        AdminCampusRoom("3", "Science 302", "Science Wing", "Classroom", 40, false, 3),
        AdminCampusRoom("4", "Main Auditorium", "Admin Building", "Auditorium", 350, true, 2),
    ),
    upcomingEvents = listOf(
        AdminUpcomingEvent("1", "Midterm Permit Orientation", "Academic", "Main Auditorium", "Dec 4 · 9:00 AM", "04", "DEC", 218, 300),
        AdminUpcomingEvent("2", "Faculty Research Colloquium", "Faculty", "Eng Hall 204", "Dec 8 · 1:30 PM", "08", "DEC", 44, 60),
        AdminUpcomingEvent("3", "Campus Safety Drill", "Operations", "Main Quadrangle", "Dec 12 · 10:00 AM", "12", "DEC", 412, 500),
    ),
    analytics = AdminPulseAnalytics(
        revenueSeries = listOf(
            AdminRevenuePoint("Wed", 284_500.0),
            AdminRevenuePoint("Thu", 412_000.0),
            AdminRevenuePoint("Fri", 365_800.0),
            AdminRevenuePoint("Sat", 148_200.0),
            AdminRevenuePoint("Sun", 62_400.0),
            AdminRevenuePoint("Mon", 518_900.0),
            AdminRevenuePoint("Tue", 642_350.0),
        ),
        collectedToday = 642_350.0,
        programDistribution = listOf(
            AdminProgramSlice("BSCS", "BS Computer Science", 642, 26),
            AdminProgramSlice("BSIT", "BS Information Technology", 594, 24),
            AdminProgramSlice("BSA", "BS Accountancy", 488, 20),
            AdminProgramSlice("BSN", "BS Nursing", 418, 17),
            AdminProgramSlice("BSBA", "BS Business Administration", 338, 13),
        ),
        paymentMethods = listOf(
            AdminPaymentMethodSlice("GCash", 1_142_000.0, 94, 47),
            AdminPaymentMethodSlice("Bank Transfer", 680_400.0, 41, 28),
            AdminPaymentMethodSlice("Cash", 412_750.0, 52, 17),
            AdminPaymentMethodSlice("Maya", 199_000.0, 21, 8),
        ),
        yearLevels = listOf(
            AdminYearLevelSlice("1st Yr", 784, 32),
            AdminYearLevelSlice("2nd Yr", 648, 26),
            AdminYearLevelSlice("3rd Yr", 562, 23),
            AdminYearLevelSlice("4th Yr", 486, 19),
        ),
        scheduleLoad = listOf(
            AdminScheduleDayLoad("Mon", 48, 34),
            AdminScheduleDayLoad("Tue", 52, 37),
            AdminScheduleDayLoad("Wed", 46, 33),
            AdminScheduleDayLoad("Thu", 50, 36),
            AdminScheduleDayLoad("Fri", 38, 28),
            AdminScheduleDayLoad("Sat", 18, 14),
        ),
        roomUtilization = AdminRoomUtilization(
            activeRooms = 39,
            totalRooms = 42,
            scheduledRooms = 37,
            avgFillPercent = 82,
            fullClassesCount = 11,
            totalClasses = 148,
        ),
        paymentHealth = AdminPaymentHealth(
            fullyPaid = 1_488,
            partial = 744,
            unpaid = 248,
        ),
        enrollmentFunnel = AdminEnrollmentFunnel(
            enrolled = 2_480,
            pendingApplicants = 68,
            pendingDocuments = 34,
            activeHolds = 14,
        ),
        recordCounts = AdminRecordCounts(
            students = 2_480,
            faculty = 134,
            departments = 8,
            courses = 16,
            rooms = 42,
            events = 3,
            pendingDocuments = 34,
            activeHolds = 14,
        ),
    ),
)

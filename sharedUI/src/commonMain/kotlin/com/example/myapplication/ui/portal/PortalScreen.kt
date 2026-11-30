package com.example.myapplication.ui.portal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.FacultyPortalData
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.GradingItem
import com.example.myapplication.portal.GradingStatus
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.SampleFacultyPortal
import com.example.myapplication.portal.SampleStudentPortal
import com.example.myapplication.portal.avatarLabel
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.faculty.FacultyClassesScreen
import com.example.myapplication.ui.faculty.FacultyGradingScreen
import com.example.myapplication.ui.faculty.FacultyHomeScreen
import com.example.myapplication.ui.faculty.FacultyInboxScreen
import com.example.myapplication.ui.student.StudentFinanceScreen
import com.example.myapplication.ui.student.StudentGradesScreen
import com.example.myapplication.ui.student.StudentHomeScreen
import com.example.myapplication.ui.student.StudentScheduleScreen
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape

/**
 * Lightweight session state hoisted above the Portal/Profile destination switch so opening
 * settings and pressing Back returns the user to the exact tab, section, and edits in progress.
 */
class PortalSessionState {
    var selectedTabIndex by mutableIntStateOf(0)
    var selectedFacultySectionCode by mutableStateOf<String?>(null)
    var readMessageSubjects by mutableStateOf<Set<String>>(emptySet())
    var unreadOverrideSubjects by mutableStateOf<Set<String>>(emptySet())
    var gradingOverrides by mutableStateOf<Map<String, Pair<GradingStatus, String?>>>(emptyMap())
    var attendanceMarks by mutableStateOf<Map<String, String>>(emptyMap())
    var completedDeadlines by mutableStateOf<Set<String>>(emptySet())
    var contactedStudents by mutableStateOf<Set<String>>(emptySet())
    var sensitiveAreaUnlocked by mutableStateOf(false)
    var sentReplies by mutableStateOf<Map<String, List<String>>>(emptyMap())

    fun addReply(subject: String, reply: String) {
        val clean = reply.trim()
        if (clean.isEmpty()) return
        val existing = sentReplies[subject].orEmpty()
        sentReplies = sentReplies + (subject to (existing + clean))
        markRead(subject)
    }

    fun isUnread(subject: String, defaultUnread: Boolean): Boolean = when {
        subject in unreadOverrideSubjects -> true
        subject in readMessageSubjects -> false
        else -> defaultUnread
    }

    fun markRead(subject: String) {
        unreadOverrideSubjects = unreadOverrideSubjects - subject
        readMessageSubjects = readMessageSubjects + subject
    }

    fun markUnread(subject: String) {
        readMessageSubjects = readMessageSubjects - subject
        unreadOverrideSubjects = unreadOverrideSubjects + subject
    }

    fun gradingKey(item: GradingItem): String = "${item.sectionCode}|${item.activity}|${item.student}"

    fun updateGrade(item: GradingItem, status: GradingStatus, note: String?) {
        gradingOverrides = gradingOverrides + (gradingKey(item) to (status to note))
    }

    private fun attendanceKey(sectionCode: String, studentId: String): String = "$sectionCode|$studentId"

    fun attendanceFor(sectionCode: String, studentId: String): String =
        attendanceMarks[attendanceKey(sectionCode, studentId)] ?: "Unmarked"

    fun cycleAttendance(sectionCode: String, studentId: String) {
        val key = attendanceKey(sectionCode, studentId)
        val next = when (attendanceMarks[key]) {
            null -> "Present"
            "Present" -> "Late"
            "Late" -> "Absent"
            else -> "Present"
        }
        attendanceMarks = attendanceMarks + (key to next)
    }

    fun markAllPresent(section: FacultySection) {
        attendanceMarks = attendanceMarks + section.roster.associate {
            attendanceKey(section.code, it.id) to "Present"
        }
    }

    fun toggleDeadline(label: String) {
        completedDeadlines = if (label in completedDeadlines) {
            completedDeadlines - label
        } else {
            completedDeadlines + label
        }
    }

    fun toggleStudentContacted(studentId: String) {
        contactedStudents = if (studentId in contactedStudents) {
            contactedStudents - studentId
        } else {
            contactedStudents + studentId
        }
    }

    fun applyTo(data: FacultyPortalData): FacultyPortalData = data.copy(
        gradingQueue = data.gradingQueue.map { item ->
            val override = gradingOverrides[gradingKey(item)] ?: return@map item
            item.copy(
                status = override.first,
                note = override.second?.takeIf { it.isNotBlank() } ?: item.note,
            )
        },
        messages = data.messages.map { msg ->
            msg.copy(unread = isUnread(msg.subject, msg.unread))
        },
    )
}

fun tabsFor(
    role: PortalRole,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
): List<PortalTab> = when (role) {
    PortalRole.Student -> buildList {
        add(PortalTab.StudentHome)
        if (institution.supports(KoCapabilities.STUDENT_SCHEDULE)) add(PortalTab.StudentSchedule)
        if (institution.supports(KoCapabilities.STUDENT_GRADES)) add(PortalTab.StudentGrades)
        if (institution.supports(KoCapabilities.STUDENT_FINANCE)) add(PortalTab.StudentFinance)
    }

    PortalRole.Faculty -> buildList {
        add(PortalTab.FacultyHome)
        add(PortalTab.FacultyClasses)
        if (institution.supports(KoCapabilities.FACULTY_GRADING)) add(PortalTab.FacultyGrading)
        add(PortalTab.FacultyInbox)
    }
}

/**
 * The signed-in portal. The app bar carries the brand and the avatar shortcut to settings, the
 * content fades and rises between sections, and the floating dock keeps the four destinations
 * within thumb reach.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalScreen(
    account: PortalAccount,
    onOpenProfile: () -> Unit,
    portalState: PortalSessionState = remember(account.id) { PortalSessionState() },
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    biometricLockEnabled: Boolean = false,
    onBiometricLockChange: (Boolean) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val tabs = remember(account.role, institution.capabilities) { tabsFor(account.role, institution) }
    val selectedTab = tabs[portalState.selectedTabIndex.coerceIn(0, tabs.lastIndex)]
    val isSensitiveTab = selectedTab == PortalTab.StudentGrades ||
        selectedTab == PortalTab.StudentFinance ||
        selectedTab == PortalTab.FacultyGrading
    var showCampusId by rememberSaveable { mutableStateOf(false) }
    var biometricStatus by remember { mutableStateOf<String?>(null) }

    DisposableEffect(platformActions, biometricLockEnabled, isSensitiveTab) {
        val secure = biometricLockEnabled && isSensitiveTab
        platformActions.setSecureWindow(secure)
        onDispose { platformActions.setSecureWindow(false) }
    }
    val facultyData = portalState.applyTo(SampleFacultyPortal)
    val badges = if (account.role == PortalRole.Faculty) {
        mapOf(
            PortalTab.FacultyGrading to facultyData.pendingGrading,
            PortalTab.FacultyInbox to facultyData.unreadMessages,
        )
    } else {
        emptyMap()
    }

    fun openTab(tab: PortalTab) {
        val index = tabs.indexOf(tab)
        if (index >= 0) {
            if (tab != PortalTab.FacultyClasses) {
                portalState.selectedFacultySectionCode = null
            }
            portalState.selectedTabIndex = index
        }
    }

    fun openFacultySection(code: String) {
        portalState.selectedFacultySectionCode = code
        openTab(PortalTab.FacultyClasses)
    }

    PlatformBackHandler(
        enabled = portalState.selectedTabIndex != 0 && portalState.selectedFacultySectionCode == null,
    ) {
        portalState.selectedTabIndex = 0
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InstitutionLogoBadge(institution = institution, size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        val subtitle = when (account.role) {
                            PortalRole.Student -> if (account.id == "2024-00123" ||
                                account.id.equals("ada.santos@school.edu", ignoreCase = true)
                            ) {
                                "Student · ${SampleStudentPortal.section}"
                            } else {
                                account.role.portalName
                            }

                            PortalRole.Faculty -> if (account.id.equals("F-2019-004", ignoreCase = true) ||
                                account.id.equals("m.cruz@school.edu", ignoreCase = true)
                            ) {
                                "Faculty · Computer Science"
                            } else {
                                account.role.portalName
                            }
                        }
                        Column {
                            Text(
                                text = institution.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showCampusId = true },
                        modifier = Modifier.semantics { contentDescription = "Open digital campus ID" },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Badge,
                            contentDescription = null,
                        )
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .semantics { contentDescription = "Open profile and settings" },
                    ) {
                        AppAvatar(label = account.avatarLabel(), size = 34.dp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                    actionIconContentColor = colors.onSurfaceVariant,
                ),
            )
        },
        bottomBar = {
            FloatingDock(
                tabs = tabs,
                selected = selectedTab,
                onSelect = ::openTab,
                badges = badges,
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                (
                    fadeIn(tween(durationMillis = 260)) +
                        slideInVertically(animationSpec = KoMotion.offset) { height -> height / 24 }
                    ) togetherWith fadeOut(tween(durationMillis = 140))
            },
            label = "portalSection",
        ) { tab ->
            val tabLocked = biometricLockEnabled &&
                !portalState.sensitiveAreaUnlocked &&
                (tab == PortalTab.StudentGrades || tab == PortalTab.StudentFinance || tab == PortalTab.FacultyGrading)

            if (tabLocked) {
                val authCapability = rememberDeviceAuthCapability(platformActions)
                PrivacyGateView(
                    sectionName = tab.label,
                    capability = authCapability,
                    statusMessage = biometricStatus,
                    onUnlock = {
                        biometricStatus = null
                        platformActions.authenticateWithPasskeyOrDeviceLock(
                            title = "Unlock ${tab.label}",
                            subtitle = "Confirm with biometrics or device screen lock",
                            onSuccess = { portalState.sensitiveAreaUnlocked = true },
                            onError = { message -> biometricStatus = message },
                        )
                    },
                    onOpenDeviceSetup = { platformActions.openDeviceLockSetup() },
                    onDisableLock = { onBiometricLockChange(false) },
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                )
            } else {
                PortalSection(
                    tab = tab,
                    account = account,
                    facultyData = facultyData,
                    institution = institution,
                    portalState = portalState,
                    innerPadding = innerPadding,
                    onOpenTab = ::openTab,
                    onOpenFacultySection = ::openFacultySection,
                )
            }
        }
    }

    if (showCampusId) {
        DigitalCampusIdSheet(
            account = account,
            institutionName = institution.name,
            institution = institution,
            onDismiss = { showCampusId = false },
        )
    }
}

@Composable
private fun PortalSection(
    tab: PortalTab,
    account: PortalAccount,
    facultyData: FacultyPortalData,
    institution: InstitutionBrandConfig,
    portalState: PortalSessionState,
    innerPadding: PaddingValues,
    onOpenTab: (PortalTab) -> Unit,
    onOpenFacultySection: (String) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        when (tab) {
            PortalTab.StudentHome -> StudentHomeScreen(
                account = account,
                data = SampleStudentPortal,
                innerPadding = innerPadding,
                institution = institution,
                onOpenTab = onOpenTab,
            )

            PortalTab.StudentSchedule -> StudentScheduleScreen(
                data = SampleStudentPortal,
                innerPadding = innerPadding,
            )

            PortalTab.StudentGrades -> StudentGradesScreen(
                data = SampleStudentPortal,
                innerPadding = innerPadding,
                account = account,
            )

            PortalTab.StudentFinance -> StudentFinanceScreen(
                data = SampleStudentPortal,
                innerPadding = innerPadding,
                account = account,
            )

            PortalTab.FacultyHome -> FacultyHomeScreen(
                account = account,
                data = facultyData,
                innerPadding = innerPadding,
                institution = institution,
                onOpenTab = onOpenTab,
                onOpenSection = onOpenFacultySection,
                portalState = portalState,
                onUpdateGrade = portalState::updateGrade,
                onMarkRead = portalState::markRead,
            )

            PortalTab.FacultyClasses -> FacultyClassesScreen(
                data = facultyData,
                innerPadding = innerPadding,
                openSectionCode = portalState.selectedFacultySectionCode,
                onOpenSectionCodeChange = { portalState.selectedFacultySectionCode = it },
                portalState = portalState,
            )

            PortalTab.FacultyGrading -> FacultyGradingScreen(
                data = facultyData,
                innerPadding = innerPadding,
                onUpdateGrade = portalState::updateGrade,
            )

            PortalTab.FacultyInbox -> FacultyInboxScreen(
                data = facultyData,
                innerPadding = innerPadding,
                onMarkRead = portalState::markRead,
                onMarkUnread = portalState::markUnread,
                sentRepliesFor = { subject -> portalState.sentReplies[subject].orEmpty() },
                onSendReply = portalState::addReply,
            )
        }
    }
}

@Preview(name = "Student portal")
@Composable
private fun StudentPortalPreview() {
    AppTheme {
        PortalScreen(
            account = PortalDirectory.resolve("2024-00123"),
            onOpenProfile = {},
        )
    }
}

@Preview(name = "Faculty portal")
@Composable
private fun FacultyPortalPreview() {
    AppTheme {
        PortalScreen(
            account = PortalDirectory.resolve("F-2019-004"),
            onOpenProfile = {},
        )
    }
}

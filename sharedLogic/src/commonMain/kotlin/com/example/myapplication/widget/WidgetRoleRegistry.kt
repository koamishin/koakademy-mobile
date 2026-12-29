package com.example.myapplication.widget

import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.KoCapabilities

/**
 * Every Android Glance widget receiver slot shipped by KoAkademy.
 *
 * Role-exclusive slots are dynamically enabled/disabled in Android's `PackageManager`
 * whenever the signed-in role changes so only relevant widgets appear in the launcher picker.
 */
enum class WidgetSlot {
    Today,
    StudentStudy,
    StudentQuickDock,
    StudentTuition,
    StudentWeeklySchedule,
    FacultyProductivity,
    FacultyQuickDock,
    FacultyScheduleQueue,
    AdminOperations,
    AdminQuickDock,
    AdminCampusSummary,
}

/**
 * Dynamic Android launcher long-press shortcut specification for the active role.
 */
data class LauncherShortcutSpec(
    val id: String,
    val shortLabel: String,
    val longLabel: String,
    val iconKey: String,
    val target: PushDeepLinkTarget,
)

object WidgetRoleRegistry {

    /**
     * Exact set of [WidgetSlot]s enabled in Android's widget picker for [role].
     * - `null` (signed out): ONLY [WidgetSlot.Today] (shows sign-in prompt).
     * - [PortalRole.Student]: ONLY `Today` + Student productivity widgets.
     * - [PortalRole.Faculty]: ONLY `Today` + Faculty productivity widgets.
     * - [PortalRole.Admin]: ONLY `Today` + Admin operations widgets.
     */
    fun enabledWidgetsForRole(role: PortalRole?): Set<WidgetSlot> = when (role) {
        null -> setOf(WidgetSlot.Today)
        PortalRole.Student -> setOf(
            WidgetSlot.Today,
            WidgetSlot.StudentStudy,
            WidgetSlot.StudentQuickDock,
            WidgetSlot.StudentTuition,
            WidgetSlot.StudentWeeklySchedule,
        )
        PortalRole.Faculty -> setOf(
            WidgetSlot.Today,
            WidgetSlot.FacultyProductivity,
            WidgetSlot.FacultyQuickDock,
            WidgetSlot.FacultyScheduleQueue,
        )
        PortalRole.Admin -> setOf(
            WidgetSlot.Today,
            WidgetSlot.AdminOperations,
            WidgetSlot.AdminQuickDock,
            WidgetSlot.AdminCampusSummary,
        )
    }

    /** True when [slot] is allowed to render live data for [role]. */
    fun isSlotAllowedForRole(slot: WidgetSlot, role: PortalRole?): Boolean =
        slot in enabledWidgetsForRole(role)

    /**
     * Builds up to 4 dynamic launcher shortcuts strictly scoped to the active [role],
     * server [capabilities], [financeEnabled], and [adminPermissions].
     */
    fun launcherShortcutsForRole(
        role: PortalRole?,
        capabilities: Set<String> = DEFAULT_CAPABILITIES,
        financeEnabled: Boolean = true,
        adminPermissions: Set<String> = AdminPermission.ALL,
    ): List<LauncherShortcutSpec> = when (role) {
        null -> emptyList()

        PortalRole.Student -> buildList {
            if (KoCapabilities.LMS_CLASSROOM in capabilities) {
                add(
                    LauncherShortcutSpec(
                        id = "student_classwork",
                        shortLabel = "Classwork",
                        longLabel = "Open Student Classwork & Deadlines",
                        iconKey = "classwork",
                        target = PushDeepLinkTarget.StudentClasswork(),
                    ),
                )
            }
            add(
                LauncherShortcutSpec(
                    id = "student_schedule",
                    shortLabel = "Schedule",
                    longLabel = "Open Class Schedule",
                    iconKey = "schedule",
                    target = PushDeepLinkTarget.StudentSchedule,
                ),
            )
            add(
                LauncherShortcutSpec(
                    id = "student_campus_id",
                    shortLabel = "Campus ID",
                    longLabel = "Show Digital Campus ID",
                    iconKey = "campus_id",
                    target = PushDeepLinkTarget.OpenCampusId,
                ),
            )
            if (financeEnabled && KoCapabilities.STUDENT_FINANCE in capabilities) {
                add(
                    LauncherShortcutSpec(
                        id = "student_tuition",
                        shortLabel = "Tuition",
                        longLabel = "Open Tuition & Balance",
                        iconKey = "finance",
                        target = PushDeepLinkTarget.StudentFinance(),
                    ),
                )
            } else {
                add(
                    LauncherShortcutSpec(
                        id = "student_grades",
                        shortLabel = "Grades",
                        longLabel = "Open Academic Grades",
                        iconKey = "grades",
                        target = PushDeepLinkTarget.StudentGrades,
                    ),
                )
            }
        }.take(4)

        PortalRole.Faculty -> buildList {
            add(
                LauncherShortcutSpec(
                    id = "faculty_today",
                    shortLabel = "Today",
                    longLabel = "Open Today's Teaching Schedule",
                    iconKey = "schedule",
                    target = PushDeepLinkTarget.FacultyToday,
                ),
            )
            if (KoCapabilities.FACULTY_GRADING in capabilities) {
                add(
                    LauncherShortcutSpec(
                        id = "faculty_grading",
                        shortLabel = "Grading",
                        longLabel = "Open Grading Queue",
                        iconKey = "grading",
                        target = PushDeepLinkTarget.FacultyGrading,
                    ),
                )
            }
            add(
                LauncherShortcutSpec(
                    id = "faculty_classes",
                    shortLabel = "Classes",
                    longLabel = "Open Teaching Sections",
                    iconKey = "classwork",
                    target = PushDeepLinkTarget.FacultyClasses(),
                ),
            )
            add(
                LauncherShortcutSpec(
                    id = "faculty_campus_id",
                    shortLabel = "Faculty ID",
                    longLabel = "Show Faculty Digital ID",
                    iconKey = "campus_id",
                    target = PushDeepLinkTarget.OpenCampusId,
                ),
            )
        }.take(4)

        PortalRole.Admin -> buildList {
            if (AdminPermission.GATE_VERIFICATION in adminPermissions) {
                add(
                    LauncherShortcutSpec(
                        id = "admin_gate_scanner",
                        shortLabel = "Gate Scan",
                        longLabel = "Launch Campus Gate Scanner",
                        iconKey = "scanner",
                        target = PushDeepLinkTarget.AdminTool("gate_scanner"),
                    ),
                )
            }
            if (AdminPermission.MANAGE_APPROVALS in adminPermissions) {
                add(
                    LauncherShortcutSpec(
                        id = "admin_approvals",
                        shortLabel = "Approvals",
                        longLabel = "Open Pending Approvals",
                        iconKey = "inbox",
                        target = PushDeepLinkTarget.AdminInbox(),
                    ),
                )
            }
            if (AdminPermission.MANAGE_TUITION_REQUESTS in adminPermissions) {
                add(
                    LauncherShortcutSpec(
                        id = "admin_tuition_queue",
                        shortLabel = "Tuition Queue",
                        longLabel = "Open Tuition Update Queue",
                        iconKey = "finance",
                        target = PushDeepLinkTarget.AdminTuitionQueue(),
                    ),
                )
            }
            if (AdminPermission.MANAGE_TICKETS in adminPermissions && size < 4) {
                add(
                    LauncherShortcutSpec(
                        id = "admin_tickets",
                        shortLabel = "Help Desk",
                        longLabel = "Open Help Desk Tickets",
                        iconKey = "alerts",
                        target = PushDeepLinkTarget.AdminInbox(),
                    ),
                )
            }
            if (AdminPermission.MANAGE_SYSTEM_OPERATIONS in adminPermissions && size < 4) {
                add(
                    LauncherShortcutSpec(
                        id = "admin_sysops",
                        shortLabel = "System Ops",
                        longLabel = "Open System Operations",
                        iconKey = "sysops",
                        target = PushDeepLinkTarget.AdminTool("system_operations"),
                    ),
                )
            }
            if (size < 4) {
                add(
                    LauncherShortcutSpec(
                        id = "admin_staff_id",
                        shortLabel = "Staff ID",
                        longLabel = "Show Staff Digital ID",
                        iconKey = "campus_id",
                        target = PushDeepLinkTarget.OpenCampusId,
                    ),
                )
            }
        }.take(4)
    }
}

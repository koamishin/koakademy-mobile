package com.example.myapplication.widget

import com.example.myapplication.portal.AdminPermission
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.KoCapabilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WidgetRoleRegistryTest {

    @Test
    fun signedOutEnablesOnlyTodayWidgetAndNoShortcuts() {
        val slots = WidgetRoleRegistry.enabledWidgetsForRole(null)
        assertEquals(setOf(WidgetSlot.Today), slots)
        WidgetSlot.entries.filter { it != WidgetSlot.Today }.forEach { slot ->
            assertFalse(WidgetRoleRegistry.isSlotAllowedForRole(slot, null), "$slot must be disabled when signed out")
        }
        assertTrue(WidgetRoleRegistry.launcherShortcutsForRole(null).isEmpty())
    }

    @Test
    fun studentSeesOnlyStudentProductivityWidgets() {
        val slots = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Student)
        assertEquals(
            setOf(
                WidgetSlot.Today,
                WidgetSlot.StudentStudy,
                WidgetSlot.StudentQuickDock,
                WidgetSlot.StudentTuition,
                WidgetSlot.StudentWeeklySchedule,
            ),
            slots,
        )
        assertFalse(WidgetSlot.FacultyProductivity in slots)
        assertFalse(WidgetSlot.FacultyQuickDock in slots)
        assertFalse(WidgetSlot.FacultyScheduleQueue in slots)
        assertFalse(WidgetSlot.AdminOperations in slots)
        assertFalse(WidgetSlot.AdminQuickDock in slots)
        assertFalse(WidgetSlot.AdminCampusSummary in slots)

        val shortcutsWithFinance = WidgetRoleRegistry.launcherShortcutsForRole(
            role = PortalRole.Student,
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
            financeEnabled = true,
        )
        assertTrue(shortcutsWithFinance.any { it.id == "student_classwork" })
        assertTrue(shortcutsWithFinance.any { it.id == "student_tuition" })

        val shortcutsNoFinance = WidgetRoleRegistry.launcherShortcutsForRole(
            role = PortalRole.Student,
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
            financeEnabled = false,
        )
        assertFalse(shortcutsNoFinance.any { it.id == "student_tuition" })
        assertTrue(shortcutsNoFinance.any { it.id == "student_grades" })
    }

    @Test
    fun facultySeesOnlyFacultyProductivityWidgets() {
        val slots = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Faculty)
        assertEquals(
            setOf(
                WidgetSlot.Today,
                WidgetSlot.FacultyProductivity,
                WidgetSlot.FacultyQuickDock,
                WidgetSlot.FacultyScheduleQueue,
            ),
            slots,
        )
        assertFalse(WidgetSlot.StudentStudy in slots)
        assertFalse(WidgetSlot.StudentQuickDock in slots)
        assertFalse(WidgetSlot.StudentTuition in slots)
        assertFalse(WidgetSlot.StudentWeeklySchedule in slots)
        assertFalse(WidgetSlot.AdminOperations in slots)
        assertFalse(WidgetSlot.AdminQuickDock in slots)
        assertFalse(WidgetSlot.AdminCampusSummary in slots)

        val shortcuts = WidgetRoleRegistry.launcherShortcutsForRole(PortalRole.Faculty)
        assertEquals(4, shortcuts.size)
        assertTrue(shortcuts.any { it.id == "faculty_grading" })
        assertTrue(shortcuts.any { it.id == "faculty_today" })
    }

    @Test
    fun adminSeesOnlyAdminWidgetsAndPermissionScopedShortcuts() {
        val slots = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Admin)
        assertEquals(
            setOf(
                WidgetSlot.Today,
                WidgetSlot.AdminOperations,
                WidgetSlot.AdminQuickDock,
                WidgetSlot.AdminCampusSummary,
            ),
            slots,
        )
        assertFalse(WidgetSlot.StudentStudy in slots)
        assertFalse(WidgetSlot.StudentQuickDock in slots)
        assertFalse(WidgetSlot.StudentTuition in slots)
        assertFalse(WidgetSlot.StudentWeeklySchedule in slots)
        assertFalse(WidgetSlot.FacultyProductivity in slots)
        assertFalse(WidgetSlot.FacultyQuickDock in slots)
        assertFalse(WidgetSlot.FacultyScheduleQueue in slots)

        // Security guard with only GATE_VERIFICATION must NOT receive approvals or tuition shortcuts.
        val guardShortcuts = WidgetRoleRegistry.launcherShortcutsForRole(
            role = PortalRole.Admin,
            adminPermissions = setOf(AdminPermission.GATE_VERIFICATION),
        )
        assertTrue(guardShortcuts.any { it.id == "admin_gate_scanner" })
        assertFalse(guardShortcuts.any { it.id == "admin_approvals" })
        assertFalse(guardShortcuts.any { it.id == "admin_tuition_queue" })
        assertFalse(guardShortcuts.any { it.id == "admin_sysops" })
    }

    @Test
    fun allElevenSlotsPartitionCleanlyAcrossRolesWithNoCrossRoleOverlap() {
        assertEquals(11, WidgetSlot.entries.size)
        val studentOnly = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Student) - WidgetSlot.Today
        val facultyOnly = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Faculty) - WidgetSlot.Today
        val adminOnly = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Admin) - WidgetSlot.Today

        assertTrue((studentOnly intersect facultyOnly).isEmpty())
        assertTrue((studentOnly intersect adminOnly).isEmpty())
        assertTrue((facultyOnly intersect adminOnly).isEmpty())
        assertEquals(WidgetSlot.entries.toSet(), studentOnly + facultyOnly + adminOnly + WidgetSlot.Today)
    }
}

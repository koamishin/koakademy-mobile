package com.example.myapplication.widget

import com.example.myapplication.R
import com.example.myapplication.portal.PortalRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ShortcutIconMappingTest {

    @Test
    fun allRoleLauncherShortcutsResolveToDistinctNonLauncherVectorIcons() {
        val roles = listOf(PortalRole.Student, PortalRole.Faculty, PortalRole.Admin)
        roles.forEach { role ->
            val specs = WidgetRoleRegistry.launcherShortcutsForRole(role)
            val resolvedIcons = specs.map { spec ->
                val iconRes = KoWidgetManager.shortcutIconForKey(spec.iconKey)
                assertNotEquals(
                    R.mipmap.ic_launcher_round,
                    iconRes,
                    "Shortcut '${spec.id}' (iconKey='${spec.iconKey}') should use a dedicated vector drawable instead of launcher icon",
                )
                iconRes
            }
            assertEquals(
                resolvedIcons.size,
                resolvedIcons.toSet().size,
                "Shortcuts for role=$role should have distinct drawable icons",
            )
        }
    }
}

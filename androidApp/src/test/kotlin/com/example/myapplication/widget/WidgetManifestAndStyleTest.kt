package com.example.myapplication.widget

import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.StudentDueSoonItem
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WidgetManifestAndStyleTest {

    @Test
    fun everyWidgetSlotIsMappedToADistinctReceiverInKoWidgetManager() {
        val mapping = KoWidgetManager.receiverBySlot
        assertEquals(WidgetSlot.entries.toSet(), mapping.keys)
        assertEquals(11, mapping.size)

        val receivers = mapping.values.toList()
        assertEquals(
            receivers.size,
            receivers.toSet().size,
            "Every WidgetSlot must map to a distinct BroadcastReceiver class",
        )
    }

    @Test
    fun allWidgetStyleEnumsRoundTripCleanlyAndDefaultSafely() {
        // StudentTuitionWidgetStyle
        assertEquals(
            StudentTuitionWidgetStyle.entries.size,
            StudentTuitionWidgetStyle.entries.map { it.key }.toSet().size,
        )
        StudentTuitionWidgetStyle.entries.forEach { style ->
            assertEquals(style, StudentTuitionWidgetStyle.fromKey(style.key))
            assertEquals(style, StudentTuitionWidgetStyle.fromKey(style.key.uppercase()))
            assertTrue(style.label.isNotBlank())
            assertTrue(style.subtitle.isNotBlank())
        }
        assertEquals(StudentTuitionWidgetStyle.Minimalism, StudentTuitionWidgetStyle.fromKey(null))
        assertEquals(StudentTuitionWidgetStyle.Minimalism, StudentTuitionWidgetStyle.fromKey("invalid_style"))

        // StudentWeeklyScheduleStyle
        assertEquals(
            StudentWeeklyScheduleStyle.entries.size,
            StudentWeeklyScheduleStyle.entries.map { it.key }.toSet().size,
        )
        StudentWeeklyScheduleStyle.entries.forEach { style ->
            assertEquals(style, StudentWeeklyScheduleStyle.fromKey(style.key))
            assertEquals(style, StudentWeeklyScheduleStyle.fromKey(" ${style.key.uppercase()} "))
            assertTrue(style.label.isNotBlank())
            assertTrue(style.subtitle.isNotBlank())
        }
        assertEquals(StudentWeeklyScheduleStyle.WeatherForecast, StudentWeeklyScheduleStyle.fromKey(null))
        assertEquals(StudentWeeklyScheduleStyle.WeatherForecast, StudentWeeklyScheduleStyle.fromKey("unknown"))

        // FacultyScheduleQueueStyle
        assertEquals(
            FacultyScheduleQueueStyle.entries.size,
            FacultyScheduleQueueStyle.entries.map { it.key }.toSet().size,
        )
        FacultyScheduleQueueStyle.entries.forEach { style ->
            assertEquals(style, FacultyScheduleQueueStyle.fromKey(style.key))
            assertEquals(style, FacultyScheduleQueueStyle.fromKey(style.key.uppercase()))
            assertTrue(style.label.isNotBlank())
            assertTrue(style.subtitle.isNotBlank())
        }
        assertEquals(FacultyScheduleQueueStyle.TeachingWeek, FacultyScheduleQueueStyle.fromKey(null))
        assertEquals(FacultyScheduleQueueStyle.TeachingWeek, FacultyScheduleQueueStyle.fromKey("unknown"))

        // AdminCampusSummaryStyle
        assertEquals(
            AdminCampusSummaryStyle.entries.size,
            AdminCampusSummaryStyle.entries.map { it.key }.toSet().size,
        )
        AdminCampusSummaryStyle.entries.forEach { style ->
            assertEquals(style, AdminCampusSummaryStyle.fromKey(style.key))
            assertEquals(style, AdminCampusSummaryStyle.fromKey(style.key.uppercase()))
            assertTrue(style.label.isNotBlank())
            assertTrue(style.subtitle.isNotBlank())
        }
        assertEquals(AdminCampusSummaryStyle.ExecutivePulse, AdminCampusSummaryStyle.fromKey(null))
        assertEquals(AdminCampusSummaryStyle.ExecutivePulse, AdminCampusSummaryStyle.fromKey("unknown"))
    }

    @Test
    fun roleExclusiveWidgetSlotsHoldInAndroidAppAndMapToRegisteredReceivers() {
        val roles: List<PortalRole?> = listOf(null, PortalRole.Student, PortalRole.Faculty, PortalRole.Admin)
        roles.forEach { role ->
            val enabled = WidgetRoleRegistry.enabledWidgetsForRole(role)
            assertTrue(WidgetSlot.Today in enabled, "Today widget must remain enabled for role=$role")
            enabled.forEach { slot ->
                assertNotNull(
                    KoWidgetManager.receiverBySlot[slot],
                    "Enabled slot $slot for role=$role must have a registered receiver",
                )
            }
        }

        val studentSlots = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Student)
        val facultySlots = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Faculty)
        val adminSlots = WidgetRoleRegistry.enabledWidgetsForRole(PortalRole.Admin)

        assertEquals(setOf(WidgetSlot.Today), WidgetRoleRegistry.enabledWidgetsForRole(null))
        assertTrue(WidgetSlot.StudentTuition in studentSlots)
        assertTrue(WidgetSlot.StudentWeeklySchedule in studentSlots)
        assertTrue((studentSlots intersect facultySlots) == setOf(WidgetSlot.Today))
        assertTrue((studentSlots intersect adminSlots) == setOf(WidgetSlot.Today))
        assertTrue((facultySlots intersect adminSlots) == setOf(WidgetSlot.Today))
    }

    @Test
    fun widgetStyleConfigActivityIntentFilterDeclaresDefaultCategoryForImplicitWidgetClicks() {
        val manifestFile = listOf(
            File("src/main/AndroidManifest.xml"),
            File("androidApp/src/main/AndroidManifest.xml"),
        ).firstOrNull { it.exists() }
        assertNotNull(manifestFile, "AndroidManifest.xml must be readable from unit test working directory")

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile)
        val activities = doc.getElementsByTagName("activity")
        var configActivity: Element? = null
        for (i in 0 until activities.length) {
            val el = activities.item(i) as? Element ?: continue
            if (el.getAttribute("android:name") == "com.example.myapplication.widget.WidgetStyleConfigActivity") {
                configActivity = el
                break
            }
        }
        assertNotNull(configActivity, "WidgetStyleConfigActivity must be declared in AndroidManifest.xml")

        val filters = configActivity.getElementsByTagName("intent-filter")
        var hasAppWidgetConfigureWithDefaultCategory = false
        for (i in 0 until filters.length) {
            val filter = filters.item(i) as? Element ?: continue
            val actions = filter.getElementsByTagName("action")
            val hasAction = (0 until actions.length).any { idx ->
                (actions.item(idx) as? Element)?.getAttribute("android:name") ==
                    "android.appwidget.action.APPWIDGET_CONFIGURE"
            }
            val categories = filter.getElementsByTagName("category")
            val hasDefaultCategory = (0 until categories.length).any { idx ->
                (categories.item(idx) as? Element)?.getAttribute("android:name") ==
                    "android.intent.category.DEFAULT"
            }
            if (hasAction && hasDefaultCategory) {
                hasAppWidgetConfigureWithDefaultCategory = true
            }
        }
        assertTrue(
            hasAppWidgetConfigureWithDefaultCategory,
            "WidgetStyleConfigActivity's APPWIDGET_CONFIGURE intent-filter must include " +
                "android.intent.category.DEFAULT so implicit ACTION_APPWIDGET_CONFIGURE intents " +
                "launched by widgetStyleConfigureAction() resolve without ActivityNotFoundException",
        )
    }

    @Test
    fun widgetPreviewLayoutsUseOnlyRemoteViewAllowedTags() {
        val layoutDir = listOf(
            File("src/main/res/layout"),
            File("androidApp/src/main/res/layout"),
        ).firstOrNull { it.isDirectory }
        assertNotNull(layoutDir, "res/layout directory must be readable from unit test working directory")

        val previewFiles = layoutDir.listFiles { file ->
            file.isFile && file.name.startsWith("widget_preview_") && file.name.endsWith(".xml")
        }?.sortedBy { it.name }.orEmpty()
        assertTrue(previewFiles.size >= 11, "Expected at least 11 widget_preview_*.xml layouts, found ${previewFiles.size}")

        val allowedRemoteViewTags = setOf(
            "LinearLayout",
            "FrameLayout",
            "RelativeLayout",
            "GridLayout",
            "TextView",
            "ImageView",
            "ProgressBar",
            "ViewStub",
            "include",
            "Chronometer",
            "AnalogClock",
            "Button",
            "CheckBox",
            "RadioButton",
            "Switch",
            "ListView",
            "GridView",
            "StackView",
            "AdapterViewFlipper",
            "ViewFlipper",
        )

        val factory = DocumentBuilderFactory.newInstance()
        val violations = mutableListOf<String>()

        previewFiles.forEach { file ->
            val doc = factory.newDocumentBuilder().parse(file)
            val elements = doc.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val tag = (elements.item(i) as? Element)?.tagName ?: continue
                if (tag !in allowedRemoteViewTags) {
                    violations += "${file.name}: <$tag>"
                }
            }
        }

        assertTrue(
            violations.isEmpty(),
            "Widget preview layouts must only use @RemoteView-allowed tags (no <View>, ConstraintLayout, " +
                "CardView, androidx.*, or material components). Found violations: ${violations.joinToString()}",
        )

        val tintViolations = mutableListOf<String>()
        previewFiles.forEach { file ->
            val raw = file.readText()
            if ("app:tint=" in raw) {
                tintViolations += "${file.name}: uses app:tint (ignored by launcher RemoteViews; use android:tint)"
            }
            if ("android:tint=" in raw && "UseAppTint" !in raw) {
                tintViolations += "${file.name}: uses android:tint without tools:ignore=\"UseAppTint\""
            }
        }
        assertTrue(
            tintViolations.isEmpty(),
            "Widget preview layouts must keep android:tint for RemoteViews while suppressing UseAppTint: " +
                tintViolations.joinToString(),
        )
    }

    @Test
    fun manifestRegistersKoAkademyApplicationForColdStartWidgetBridge() {
        val manifestFile = listOf(
            File("src/main/AndroidManifest.xml"),
            File("androidApp/src/main/AndroidManifest.xml"),
        ).firstOrNull { it.exists() }
        assertNotNull(manifestFile, "AndroidManifest.xml must be readable from unit test working directory")

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile)
        val appEl = doc.getElementsByTagName("application").item(0) as? Element
        assertNotNull(appEl, "<application> element must exist in AndroidManifest.xml")
        assertEquals(
            ".KoAkademyApplication",
            appEl.getAttribute("android:name"),
            "KoAkademyApplication must be registered so cold-started FCM/reminder/sync processes install KoWidgetBridge",
        )
    }

    @Test
    fun emptyDueSoonCacheOverridesStalePortalItemsWhileNullFallsBack() {
        val stalePortalItem = StudentDueSoonItem(
            postId = 101L,
            classId = 7L,
            subjectCode = "CS 201",
            title = "Already Submitted Lab",
            type = ClassPostType.Assignment,
            isOverdue = false,
        )

        // Explicit empty JSON array ("[]") must clear stale portal items instead of resurrecting them.
        val (cleared, isAuthCleared) = KoWidgetManager.resolveWidgetStudentDueSoon(
            cachedDueSoonJson = "[]",
            portalDueSoon = listOf(stalePortalItem),
            isLive = true,
            demoFallback = { listOf(stalePortalItem) },
        )
        assertTrue(isAuthCleared)
        assertTrue(cleared.isEmpty(), "Explicit empty LMS cache [] must not fall back to stale portal dueSoon")

        // Null cache (not yet fetched) falls back to portal dueSoon in live mode and demo fallback in demo mode.
        val (fromPortal, isAuthPortal) = KoWidgetManager.resolveWidgetStudentDueSoon(
            cachedDueSoonJson = null,
            portalDueSoon = listOf(stalePortalItem),
            isLive = true,
            demoFallback = { emptyList() },
        )
        assertFalse(isAuthPortal)
        assertEquals(listOf(stalePortalItem), fromPortal)

        val (fromDemo, isAuthDemo) = KoWidgetManager.resolveWidgetStudentDueSoon(
            cachedDueSoonJson = null,
            portalDueSoon = emptyList(),
            isLive = false,
            demoFallback = { listOf(stalePortalItem) },
        )
        assertFalse(isAuthDemo)
        assertEquals(listOf(stalePortalItem), fromDemo)
    }

    @Test
    fun boundaryAlarmSchedulesIntraDayBoundaryAndMidnightRollover() {
        val tz = TimeZone.getTimeZone("UTC")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.OCTOBER, 12, 16, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Intra-day boundary at 17:00 -> same day 17:00:05
        val intraDay = KoWidgetManager.computeNextBoundaryTriggerAtMillis(
            nowCalendar = now,
            nextBoundaryMinuteToday = 17 * 60,
            hasAnyScheduledSessions = true,
        )
        assertNotNull(intraDay)
        val intraCal = Calendar.getInstance(tz).apply { timeInMillis = intraDay }
        assertEquals(12, intraCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(17, intraCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, intraCal.get(Calendar.MINUTE))
        assertEquals(5, intraCal.get(Calendar.SECOND))

        // After day's last class (nextBoundaryMinuteToday == null) with sessions -> next day 00:00:10 rollover
        val rollover = KoWidgetManager.computeNextBoundaryTriggerAtMillis(
            nowCalendar = now,
            nextBoundaryMinuteToday = null,
            hasAnyScheduledSessions = true,
        )
        assertNotNull(rollover)
        val rolloverCal = Calendar.getInstance(tz).apply { timeInMillis = rollover }
        assertEquals(13, rolloverCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, rolloverCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, rolloverCal.get(Calendar.MINUTE))
        assertEquals(10, rolloverCal.get(Calendar.SECOND))

        // No scheduled sessions -> null (cancel alarm)
        assertNull(
            KoWidgetManager.computeNextBoundaryTriggerAtMillis(
                nowCalendar = now,
                nextBoundaryMinuteToday = null,
                hasAnyScheduledSessions = false,
            ),
        )
    }
}

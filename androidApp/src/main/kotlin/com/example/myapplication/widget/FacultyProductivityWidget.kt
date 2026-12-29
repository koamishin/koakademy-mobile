package com.example.myapplication.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.ui.theme.KoWidgetPalette

private val KEY_FACULTY_TAB = stringPreferencesKey("faculty_prod_tab")
private val KEY_FACULTY_NEXT_DAY = booleanPreferencesKey("faculty_prod_next_day")
private val PARAM_FACULTY_TAB = ActionParameters.Key<String>("tab")

/**
 * Faculty-exclusive Material 3 Expressive Faculty Desk widget:
 * - Asymmetric Bento hero pairing live next teaching session with a Circular Grading Completion Ring (`90%`)
 * - Sleek Material 3 segmented pill bar (`Grading` | `Today` | `Alerts`)
 * - Inline Material 3 Expressive segmented progress bars inside every section grading card
 * - Google Calendar–style vertical accent rails + 6-day Weekly Teaching Load Sparkbars on Today tab
 */
class FacultyProductivityWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_MEDIUM = DpSize(250.dp, 130.dp)
        private val SIZE_LARGE = DpSize(250.dp, 220.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SIZE_MEDIUM, SIZE_LARGE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }
            val activeTab = FacultyProductivityTab.fromKey(prefs[KEY_FACULTY_TAB])
            val showNextDay = prefs[KEY_FACULTY_NEXT_DAY] ?: false
            val model = remember(bundle, activeTab, showNextDay) {
                WidgetSnapshotProjector.projectFacultyProductivity(
                    input = bundle.snapshot,
                    tab = activeTab,
                    showNextDay = showNextDay,
                )
            }
            val heroGaugeBmp: Bitmap? = if (!model.isUnavailableForRole && !model.isSyncPending) {
                WidgetVisuals.renderCircularGaugeBitmap(
                    fraction = model.overallGradedFraction,
                    centerValue = "${model.overallGradedPercent}%",
                    centerUnit = "GRADED",
                    activeColor = if (model.overallGradedPercent >= 100) palette.tertiary else palette.primary,
                    trackColor = palette.surface,
                    textColor = palette.onPrimaryContainer,
                    subTextColor = palette.primary,
                    sizePx = 128,
                )
            } else {
                null
            }
            val sparkbarBmp: Bitmap? = if (
                activeTab == FacultyProductivityTab.Today &&
                model.weeklyLoadCounts.any { it > 0 }
            ) {
                WidgetVisuals.renderWeeklyLoadSparkbars(
                    counts = model.weeklyLoadCounts,
                    todayIndex = model.todayDayIndex,
                    activeColor = palette.primary,
                    barColor = palette.primaryContainer,
                    emptyColor = palette.surfaceVariant,
                    labelColor = palette.onSurfaceVariant,
                    widthPx = 196,
                    heightPx = 56,
                )
            } else {
                null
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                FacultyProductivityContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    heroGaugeBmp = heroGaugeBmp,
                    sparkbarBmp = sparkbarBmp,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun FacultyProductivityContent(
    model: FacultyProductivityWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    heroGaugeBmp: Bitmap?,
    sparkbarBmp: Bitmap?,
    context: Context,
) {
    if (model.isUnavailableForRole || model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = model.heroTitle,
            subtitle = model.heroSubtitle,
            context = context,
        )
        return
    }

    val colors = GlanceTheme.colors
    val isTall = LocalSize.current.height >= 195.dp
    val badgeText = if (model.totalUngradedCount > 0) "${model.totalUngradedCount} ungraded" else "All graded"
    val badgeTone = if (model.totalUngradedCount > 0) WidgetTone.Warning else WidgetTone.Success
    val termWeekLabel = bundle.snapshot.facultyData?.let { fd ->
        if (fd.termWeek > 0 && fd.termWeeks > 0) "Wk ${fd.termWeek}/${fd.termWeeks}" else null
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(13.dp),
    ) {
        WidgetExpressiveHeaderBar(
            title = model.headerTitle,
            subtitle = model.headerSubtitle,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            secondaryPillLabel = termWeekLabel,
            secondaryPillTone = WidgetTone.Primary,
            badgeLabel = badgeText,
            badgeTone = badgeTone,
        )

        Spacer(GlanceModifier.height(9.dp))

        // Material 3 Expressive Bento Hero Card with Live Teaching Progress & Circular Grading Ring
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(24.dp)
                .background(colors.primaryContainer)
                .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.FacultyToday))
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                    Box(
                        modifier = GlanceModifier
                            .size(6.dp)
                            .cornerRadius(99.dp)
                            .background(colors.primary),
                    ) {}
                    Spacer(GlanceModifier.width(5.dp))
                    Text(
                        text = model.heroEyebrow,
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.height(3.dp))
                Text(
                    text = model.heroTitle,
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = model.heroSubtitle,
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
                val heroProgress = model.heroProgress
                if (heroProgress != null) {
                    Spacer(GlanceModifier.height(6.dp))
                    WidgetExpressiveProgressBar(
                        fraction = heroProgress,
                        palette = palette,
                        height = 6.dp,
                    )
                }
            }
            if (heroGaugeBmp != null) {
                Spacer(GlanceModifier.width(12.dp))
                Image(
                    provider = ImageProvider(heroGaugeBmp),
                    contentDescription = "${model.overallGradedPercent}% graded",
                    modifier = GlanceModifier.size(58.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        Spacer(GlanceModifier.height(9.dp))

        // Material 3 Expressive Segmented Pill Bar
        WidgetSegmentedTabBar(
            tabs = FacultyProductivityTab.entries.map { tab ->
                tab.label to actionRunCallback<SelectFacultyTabAction>(
                    actionParametersOf(PARAM_FACULTY_TAB to tab.key),
                )
            },
            selectedIndex = FacultyProductivityTab.entries.indexOf(model.activeTab).coerceAtLeast(0),
        )

        if (model.activeTab == FacultyProductivityTab.Today && isTall) {
            Spacer(GlanceModifier.height(7.dp))
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(16.dp)
                    .background(colors.surface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = model.scheduleDayLabel,
                        style = TextStyle(
                            color = colors.onSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    if (model.canToggleNextDay) {
                        Spacer(GlanceModifier.height(4.dp))
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(99.dp)
                                .background(colors.secondaryContainer)
                                .clickable(actionRunCallback<ToggleFacultyScheduleDayAction>())
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = if (model.showNextDaySchedule) "← Today" else "Next Day →",
                                style = TextStyle(
                                    color = colors.onSecondaryContainer,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
                if (sparkbarBmp != null) {
                    Spacer(GlanceModifier.width(8.dp))
                    Image(
                        provider = ImageProvider(sparkbarBmp),
                        contentDescription = "Weekly teaching load",
                        modifier = GlanceModifier.width(106.dp).height(32.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }

        Spacer(GlanceModifier.height(7.dp))

        if (model.rows.isEmpty()) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .cornerRadius(18.dp)
                    .background(colors.surface)
                    .padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            ) {
                Text(
                    text = model.emptyTitle,
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = model.emptySubtitle,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 2,
                )
            }
        } else {
            val isTodaySchedule = model.activeTab == FacultyProductivityTab.Today
            LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                items(model.rows) { row ->
                    Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
                        WidgetListRowCard(
                            row = row,
                            context = context,
                            palette = palette,
                            useCalendarRail = isTodaySchedule,
                        )
                    }
                }
            }
        }
    }
}

class SelectFacultyTabAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val tabKey = parameters[PARAM_FACULTY_TAB] ?: FacultyProductivityTab.Grading.key
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[KEY_FACULTY_TAB] = tabKey
        }
        FacultyProductivityWidget().update(context, glanceId)
    }
}

class ToggleFacultyScheduleDayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[KEY_FACULTY_NEXT_DAY] = !(prefs[KEY_FACULTY_NEXT_DAY] ?: false)
        }
        FacultyProductivityWidget().update(context, glanceId)
    }
}

class FacultyProductivityWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FacultyProductivityWidget()
}

package com.example.myapplication.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalGlanceId
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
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
import com.example.myapplication.ui.theme.KoWidgetPalette

private val KEY_STUDENT_WEEKLY_SCHEDULE_STYLE =
    stringPreferencesKey(PREF_KEY_STUDENT_WEEKLY_SCHEDULE_STYLE)

/**
 * Student-exclusive Weekly Schedule Glance widget styled after Material 3 Expressive & Pixel
 * Weather, supporting three configurable styles:
 * - [StudentWeeklyScheduleStyle.WeatherForecast]: Pixel Weather–inspired Bento hero, 7-day
 *   clickable weather strip, and Today & Incoming calendar-rail class cards.
 * - [StudentWeeklyScheduleStyle.CompactStrip]: Sleek 7-day strip + high-contrast Next/Incoming
 *   Class hero card + Schedule pill.
 * - [StudentWeeklyScheduleStyle.DetailedAgenda]: Compact 7-day strip, segmented day-progress bar,
 *   and scrollable `LazyColumn` separating active/incoming vs earlier/next-day classes.
 */
class StudentWeeklyScheduleWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_COMPACT = DpSize(140.dp, 110.dp)
        private val SIZE_WIDE = DpSize(250.dp, 125.dp)
        private val SIZE_TALL = DpSize(250.dp, 210.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SIZE_COMPACT, SIZE_WIDE, SIZE_TALL),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val glanceId = LocalGlanceId.current
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val style = StudentWeeklyScheduleStyle.fromKey(prefs[KEY_STUDENT_WEEKLY_SCHEDULE_STYLE])
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val appWidgetId = remember(glanceId) {
                runCatching { GlanceAppWidgetManager(context).getAppWidgetId(glanceId) }
                    .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
            }
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val model = remember(bundle, style) {
                ExpressiveWidgetProjector.projectStudentWeeklySchedule(bundle.snapshot, style)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }

            val dayProgressBitmap: Bitmap? = remember(model, palette) {
                if (
                    style == StudentWeeklyScheduleStyle.DetailedAgenda &&
                    !model.isUnavailableForRole &&
                    !model.isSyncPending &&
                    !model.isNotEnrolled &&
                    !model.isScheduleDisabled
                ) {
                    val doneCount = model.todayClasses.count { it.isDone }
                    val liveClass = model.currentClass
                    StudentWidgetVisuals.renderDayAgendaProgressBar(
                        totalClasses = model.todayClasses.size,
                        completedClasses = doneCount,
                        hasLiveClass = liveClass != null,
                        liveClassProgress = liveClass?.progressFraction,
                        doneColor = palette.tertiary,
                        liveColor = palette.primary,
                        upcomingTrackColor = palette.surfaceVariant,
                        widthPx = 360,
                        heightPx = 12,
                    )
                } else {
                    null
                }
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                StudentWeeklyScheduleContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    dayProgressBitmap = dayProgressBitmap,
                    appWidgetId = appWidgetId,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun StudentWeeklyScheduleContent(
    model: StudentWeeklyScheduleWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    dayProgressBitmap: Bitmap?,
    appWidgetId: Int,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = model.heroTitle,
            subtitle = model.heroSubtitle,
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = model.heroTitle,
            subtitle = model.heroSubtitle,
            context = context,
        )
        return
    }

    val isCompact = LocalSize.current.width < 200.dp
    if (isCompact) {
        CompactWeatherHeroCard(
            model = model,
            appWidgetId = appWidgetId,
            context = context,
        )
        return
    }

    when (model.style) {
        StudentWeeklyScheduleStyle.WeatherForecast -> WeatherForecastLayout(
            model = model,
            bundle = bundle,
            palette = palette,
            appWidgetId = appWidgetId,
            context = context,
        )
        StudentWeeklyScheduleStyle.CompactStrip -> CompactStripLayout(
            model = model,
            bundle = bundle,
            appWidgetId = appWidgetId,
            context = context,
        )
        StudentWeeklyScheduleStyle.DetailedAgenda -> DetailedAgendaLayout(
            model = model,
            bundle = bundle,
            palette = palette,
            dayProgressBitmap = dayProgressBitmap,
            appWidgetId = appWidgetId,
            context = context,
        )
    }
}

@Composable
private fun CompactWeatherHeroCard(
    model: StudentWeeklyScheduleWidgetModel,
    appWidgetId: Int,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .clickable(widgetDeepLinkAction(context, model.heroTarget))
            .padding(12.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(26.dp)
                    .cornerRadius(10.dp)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                StudentWidgetVectorIcon(
                    iconKey = model.heroWeatherKey,
                    tint = colors.onPrimaryContainer,
                    size = 16.dp,
                )
            }
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = model.weekStrip.firstOrNull { it.isToday }?.shortLabel ?: "Today",
                style = TextStyle(
                    color = colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                Box(
                    modifier = GlanceModifier
                        .size(24.dp)
                        .cornerRadius(99.dp)
                        .background(colors.surface)
                        .clickable(widgetStyleConfigureAction(context, appWidgetId)),
                    contentAlignment = Alignment.Center,
                ) {
                    StudentWidgetVectorIcon(
                        iconKey = "style_picker",
                        tint = colors.primary,
                        size = 13.dp,
                        contentDescription = "Choose widget style",
                    )
                }
            }
        }
        Spacer(GlanceModifier.defaultWeight())
        Text(
            text = model.heroEyebrow,
            style = TextStyle(
                color = colors.primary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(1.dp))
        Text(
            text = model.heroTitle,
            style = TextStyle(
                color = colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Text(
            text = model.heroSubtitle,
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 10.sp,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.defaultWeight())
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .cornerRadius(99.dp)
                    .background(colors.secondaryContainer)
                    .clickable(widgetDeepLinkAction(context, model.scheduleTarget))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "${model.todayClasses.size} today · Schedule",
                    style = TextStyle(
                        color = colors.onSecondaryContainer,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Style 1 (Default): WeatherForecast — Pixel Weather–inspired Bento hero + 7-day horizontal
 * clickable weather strip + Today & Incoming calendar-rail class cards.
 */
@Composable
private fun WeatherForecastLayout(
    model: StudentWeeklyScheduleWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    appWidgetId: Int,
    context: Context,
) {
    val isTall = LocalSize.current.height >= 190.dp
    val colors = GlanceTheme.colors
    val activeClasses = remember(model) {
        buildList {
            model.currentClass?.let { add(it) }
            addAll(model.incomingTodayClasses)
        }
    }
    val displayClasses = when {
        activeClasses.isNotEmpty() -> activeClasses
        model.todayClasses.isNotEmpty() -> model.todayClasses
        else -> model.nextDayClasses
    }
    val nextDayLabel = model.nextTeachingDayLabel
    val sectionLabel = when {
        activeClasses.isNotEmpty() -> "TODAY & INCOMING"
        model.todayClasses.isNotEmpty() -> "TODAY'S CLASSES"
        nextDayLabel != null -> "UP NEXT · ${nextDayLabel.uppercase()}"
        else -> "SCHEDULE"
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(13.dp),
    ) {
        StudentWidgetHeaderBar(
            title = model.headerTitle,
            subtitle = model.headerSubtitle,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = "${model.todayClasses.size} today",
            badgeTone = if (model.currentClass != null) WidgetTone.Primary else WidgetTone.Success,
            appWidgetId = appWidgetId,
            context = context,
            showStylePicker = true,
            showRefresh = true,
        )

        Spacer(GlanceModifier.height(8.dp))

        // Pixel Weather–inspired Bento Hero
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(20.dp)
                .background(colors.primaryContainer)
                .clickable(widgetDeepLinkAction(context, model.heroTarget))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .cornerRadius(12.dp)
                    .background(colors.surface),
                contentAlignment = Alignment.Center,
            ) {
                StudentWidgetVectorIcon(
                    iconKey = model.heroWeatherKey,
                    tint = colors.primary,
                    size = 20.dp,
                )
            }
            Spacer(GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = model.heroEyebrow,
                    style = TextStyle(
                        color = colors.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = model.heroTitle,
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = model.heroSubtitle,
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
            if (model.heroStatValue.isNotBlank()) {
                Spacer(GlanceModifier.width(8.dp))
                Column(
                    modifier = GlanceModifier
                        .cornerRadius(14.dp)
                        .background(colors.primary)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                ) {
                    Text(
                        text = model.heroStatValue,
                        style = TextStyle(
                            color = colors.onPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    if (model.heroStatUnit.isNotBlank()) {
                        Text(
                            text = model.heroStatUnit,
                            style = TextStyle(
                                color = colors.onPrimary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(GlanceModifier.height(7.dp))

        // 7-Day Horizontal Weather Strip (each day column individually clickable)
        SevenDayWeatherStrip(
            weekStrip = model.weekStrip,
            compact = !isTall,
            context = context,
        )

        if (isTall) {
            Spacer(GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Text(
                    text = sectionLabel,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(99.dp)
                        .background(colors.surface)
                        .clickable(widgetDeepLinkAction(context, model.scheduleTarget))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "Full week →",
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
            Spacer(GlanceModifier.height(5.dp))

            if (displayClasses.isEmpty()) {
                EmptyScheduleNoticeCard(
                    title = if (model.isNotEnrolled) "No active enrollment" else "Clear day ahead",
                    subtitle = model.heroSubtitle,
                    target = model.scheduleTarget,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                )
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    items(displayClasses.take(4)) { cls ->
                        Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 5.dp)) {
                            ScheduleClassRailCard(
                                cls = cls,
                                palette = palette,
                                showInstructor = false,
                                context = context,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Style 2: CompactStrip — Sleek 7-day strip on top + high-contrast Next/Incoming Class hero card
 * + quick "Schedule" pill (plus up to 2 incoming classes when resized tall).
 */
@Composable
private fun CompactStripLayout(
    model: StudentWeeklyScheduleWidgetModel,
    bundle: WidgetContextBundle,
    appWidgetId: Int,
    context: Context,
) {
    val isTall = LocalSize.current.height >= 190.dp
    val colors = GlanceTheme.colors

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(12.dp),
    ) {
        // 7-day load strip on top + inline tune icon
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = model.headerSubtitle,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                Box(
                    modifier = GlanceModifier
                        .size(24.dp)
                        .cornerRadius(99.dp)
                        .background(colors.surface)
                        .clickable(widgetStyleConfigureAction(context, appWidgetId)),
                    contentAlignment = Alignment.Center,
                ) {
                    StudentWidgetVectorIcon(
                        iconKey = "style_picker",
                        tint = colors.primary,
                        size = 13.dp,
                        contentDescription = "Choose widget style",
                    )
                }
            }
        }

        Spacer(GlanceModifier.height(6.dp))

        SevenDayWeatherStrip(
            weekStrip = model.weekStrip,
            compact = true,
            context = context,
        )

        Spacer(GlanceModifier.height(7.dp))

        // High-contrast Next / Incoming Class Hero Card
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(18.dp)
                .background(colors.primary)
                .clickable(widgetDeepLinkAction(context, model.heroTarget))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = model.heroEyebrow,
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = model.heroTitle,
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = model.heroSubtitle,
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(GlanceModifier.width(8.dp))
            Box(
                modifier = GlanceModifier
                    .cornerRadius(99.dp)
                    .background(colors.primaryContainer)
                    .clickable(widgetDeepLinkAction(context, model.scheduleTarget))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "Schedule",
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }

        if (isTall) {
            val extraClasses = (model.incomingTodayClasses.ifEmpty { model.nextDayClasses }).take(2)
            Spacer(GlanceModifier.height(7.dp))
            if (extraClasses.isEmpty()) {
                EmptyScheduleNoticeCard(
                    title = "${bundle.institution.shortCode} · ${model.footerLabel}",
                    subtitle = "Tap any day pill above to open your timetable.",
                    target = model.scheduleTarget,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                )
            } else {
                extraClasses.forEachIndexed { idx, cls ->
                    if (idx > 0) Spacer(GlanceModifier.height(5.dp))
                    ScheduleClassRailCard(
                        cls = cls,
                        palette = null,
                        showInstructor = false,
                        context = context,
                    )
                }
            }
        }
    }
}

/**
 * Style 3: DetailedAgenda — Compact 7-day strip header + segmented day-progress bar +
 * scrollable `LazyColumn` separating `"NOW / INCOMING TODAY"` and `"EARLIER TODAY"` /
 * `"NEXT TEACHING DAY"` with room, instructor, time range, and clickable class rows.
 */
@Composable
private fun DetailedAgendaLayout(
    model: StudentWeeklyScheduleWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    dayProgressBitmap: Bitmap?,
    appWidgetId: Int,
    context: Context,
) {
    val isTall = LocalSize.current.height >= 190.dp
    val colors = GlanceTheme.colors
    val activeNowOrIncoming = remember(model) {
        buildList {
            model.currentClass?.let { add(it) }
            addAll(model.incomingTodayClasses)
        }
    }
    val earlierToday = remember(model) {
        model.todayClasses.filter { it.isDone }
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(13.dp),
    ) {
        StudentWidgetHeaderBar(
            title = model.headerTitle,
            subtitle = model.headerSubtitle,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = if (model.currentClass != null) "Live" else "${model.todayClasses.size} today",
            badgeTone = if (model.currentClass != null) WidgetTone.Primary else WidgetTone.Neutral,
            appWidgetId = appWidgetId,
            context = context,
            showStylePicker = true,
            showRefresh = true,
        )

        Spacer(GlanceModifier.height(7.dp))

        SevenDayWeatherStrip(
            weekStrip = model.weekStrip,
            compact = true,
            context = context,
        )

        if (dayProgressBitmap != null) {
            Spacer(GlanceModifier.height(6.dp))
            Image(
                provider = ImageProvider(dayProgressBitmap),
                contentDescription = "Today's class progress",
                modifier = GlanceModifier.fillMaxWidth().height(8.dp),
                contentScale = ContentScale.FillBounds,
            )
        }

        Spacer(GlanceModifier.height(7.dp))

        if (!isTall) {
            val topCls = activeNowOrIncoming.firstOrNull()
                ?: model.todayClasses.firstOrNull()
                ?: model.nextDayClasses.firstOrNull()
            if (topCls != null) {
                ScheduleClassRailCard(
                    cls = topCls,
                    palette = palette,
                    showInstructor = true,
                    context = context,
                )
            } else {
                EmptyScheduleNoticeCard(
                    title = model.heroTitle,
                    subtitle = model.heroSubtitle,
                    target = model.scheduleTarget,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth(),
                )
            }
            return@Column
        }

        if (model.todayClasses.isEmpty() && model.nextDayClasses.isEmpty()) {
            EmptyScheduleNoticeCard(
                title = model.heroTitle,
                subtitle = model.heroSubtitle,
                target = model.scheduleTarget,
                context = context,
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            )
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                if (activeNowOrIncoming.isNotEmpty()) {
                    item {
                        AgendaSectionHeading(text = "NOW / INCOMING TODAY")
                    }
                    items(activeNowOrIncoming) { cls ->
                        Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 5.dp)) {
                            ScheduleClassRailCard(
                                cls = cls,
                                palette = palette,
                                showInstructor = true,
                                context = context,
                            )
                        }
                    }
                }
                if (earlierToday.isNotEmpty()) {
                    item {
                        AgendaSectionHeading(text = "EARLIER TODAY")
                    }
                    items(earlierToday) { cls ->
                        Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 5.dp)) {
                            ScheduleClassRailCard(
                                cls = cls,
                                palette = palette,
                                showInstructor = true,
                                context = context,
                            )
                        }
                    }
                }
                if (activeNowOrIncoming.isEmpty() && model.nextDayClasses.isNotEmpty()) {
                    item {
                        AgendaSectionHeading(
                            text = model.nextTeachingDayLabel?.let { "NEXT TEACHING DAY · ${it.uppercase()}" }
                                ?: "NEXT TEACHING DAY",
                        )
                    }
                    items(model.nextDayClasses) { cls ->
                        Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 5.dp)) {
                            ScheduleClassRailCard(
                                cls = cls,
                                palette = palette,
                                showInstructor = true,
                                context = context,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendaSectionHeading(text: String) {
    val colors = GlanceTheme.colors
    Text(
        text = text,
        style = TextStyle(
            color = colors.primary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
        ),
        maxLines = 1,
        modifier = GlanceModifier.padding(top = 2.dp, bottom = 4.dp),
    )
}

/**
 * Pixel Weather–inspired 7-day horizontal strip (`Mon..Sun`) with equal columns.
 * Every day column is individually clickable via [WeekDayWeatherSlot.deepLinkTarget].
 */
@Composable
private fun SevenDayWeatherStrip(
    weekStrip: List<WeekDayWeatherSlot>,
    compact: Boolean,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(16.dp)
            .background(colors.surface)
            .padding(horizontal = 3.dp, vertical = if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        weekStrip.forEach { slot ->
            val bg = if (slot.isToday) colors.primary else colors.surface
            val dayColor = if (slot.isToday) colors.onPrimary else colors.onSurfaceVariant
            val iconTint = when {
                slot.isToday -> colors.onPrimary
                slot.classCount >= 3 -> colors.primary
                slot.classCount in 1..2 -> colors.tertiary
                else -> colors.outline
            }
            val countColor = if (slot.isToday) colors.onPrimary else colors.onSurface

            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .padding(horizontal = 1.dp),
            ) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(12.dp)
                        .background(bg)
                        .clickable(widgetDeepLinkAction(context, slot.deepLinkTarget))
                        .padding(vertical = if (compact) 3.dp else 4.dp),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                ) {
                    Text(
                        text = if (compact) slot.letterLabel else slot.shortLabel.take(3),
                        style = TextStyle(
                            color = dayColor,
                            fontSize = 9.sp,
                            fontWeight = if (slot.isToday) FontWeight.Bold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                    if (!compact && slot.dateNumber.isNotBlank()) {
                        Text(
                            text = slot.dateNumber,
                            style = TextStyle(
                                color = dayColor,
                                fontSize = 8.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(GlanceModifier.height(2.dp))
                    StudentWidgetVectorIcon(
                        iconKey = slot.weatherConditionKey,
                        tint = iconTint,
                        size = if (compact) 13.dp else 15.dp,
                        contentDescription = "${slot.shortLabel}: ${slot.classCount} classes",
                    )
                    Spacer(GlanceModifier.height(1.dp))
                    Text(
                        text = if (slot.classCount > 0) "${slot.classCount}" else "—",
                        style = TextStyle(
                            color = countColor,
                            fontSize = 9.sp,
                            fontWeight = if (slot.isToday || slot.classCount > 0) FontWeight.Bold else FontWeight.Normal,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Elevated Material 3 Expressive calendar-rail class card individually clickable to open
 * the class page (`StudentClasswork` or `StudentScheduleDay` fallback).
 */
@Composable
private fun ScheduleClassRailCard(
    cls: ScheduleClassCardModel,
    palette: KoWidgetPalette?,
    showInstructor: Boolean,
    context: Context,
) {
    val colors = GlanceTheme.colors
    val railColor = when {
        cls.isCurrent -> colors.primary
        cls.isIncoming -> colors.tertiary
        cls.isDone -> colors.outline
        else -> colors.secondary
    }
    val subLine = buildString {
        append(cls.timeRangeLabel)
        if (cls.room.isNotBlank()) append(" · ${cls.room}")
        if (showInstructor && cls.instructor.isNotBlank()) append(" · ${cls.instructor}")
    }
    val progress = cls.progressFraction

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(16.dp)
            .background(colors.surface)
            .clickable(widgetDeepLinkAction(context, cls.deepLinkTarget))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Box(
            modifier = GlanceModifier
                .width(4.dp)
                .height(if (progress != null) 34.dp else 28.dp)
                .cornerRadius(99.dp)
                .background(railColor),
        ) {}
        Spacer(GlanceModifier.width(9.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = "${cls.courseCode} · ${cls.courseTitle}",
                style = TextStyle(
                    color = if (cls.isDone) colors.onSurfaceVariant else colors.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Text(
                text = subLine,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
            if (progress != null && palette != null) {
                Spacer(GlanceModifier.height(4.dp))
                WidgetExpressiveProgressBar(
                    fraction = progress,
                    palette = palette,
                    useTertiaryColor = false,
                    height = 5.dp,
                )
            }
        }
        Spacer(GlanceModifier.width(7.dp))
        WidgetTonePill(text = cls.statusLabel, tone = cls.tone)
    }
}

@Composable
private fun EmptyScheduleNoticeCard(
    title: String,
    subtitle: String,
    target: com.example.myapplication.portal.PushDeepLinkTarget,
    context: Context,
    modifier: GlanceModifier = GlanceModifier,
) {
    val colors = GlanceTheme.colors
    Column(
        modifier = modifier
            .cornerRadius(18.dp)
            .background(colors.surface)
            .clickable(widgetDeepLinkAction(context, target))
            .padding(12.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = TextStyle(
                color = colors.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = subtitle,
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 10.sp,
            ),
            maxLines = 2,
        )
    }
}

class StudentWeeklyScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudentWeeklyScheduleWidget()
}

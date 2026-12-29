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
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalGlanceId
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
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

private val KEY_FACULTY_SCHEDULE_STYLE = stringPreferencesKey(PREF_KEY_FACULTY_SCHEDULE_STYLE)

/**
 * Faculty-exclusive Material 3 Expressive Teaching Schedule & Class Queue widget:
 * - Supports 3 per-widget configurable styles: `TeachingWeek`, `ClassQueue`, `CompactFocus`
 * - Interactive 7-day teaching load strip (`FacultyToday` / `FacultyClasses()`)
 * - Prioritized section queue (`FacultyClasses(section.code)`) + quick `FacultyGrading` CTA
 */
class FacultyScheduleQueueWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_COMPACT = DpSize(140.dp, 110.dp)
        private val SIZE_WIDE = DpSize(250.dp, 110.dp)
        private val SIZE_TALL = DpSize(250.dp, 200.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SIZE_COMPACT, SIZE_WIDE, SIZE_TALL))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val style = FacultyScheduleQueueStyle.fromKey(prefs[KEY_FACULTY_SCHEDULE_STYLE])
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }
            val model = remember(bundle, style) {
                ExpressiveWidgetProjector.projectFacultyScheduleQueue(
                    input = bundle.snapshot,
                    style = style,
                )
            }
            val glanceId = LocalGlanceId.current
            val tuneAction = remember(glanceId) {
                widgetStyleConfigureAction(context, glanceId)
            }
            val heroGaugeBmp: Bitmap? = remember(model, palette) {
                if (!model.isUnavailableForRole && !model.isSyncPending) {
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
            }
            val heroScallopBmp: Bitmap? = remember(model, palette) {
                if (!model.isUnavailableForRole && !model.isSyncPending && model.heroStatValue.isNotBlank()) {
                    WidgetVisuals.renderExpressiveScallopBadge(
                        value = model.heroStatValue,
                        unit = model.heroStatUnit,
                        fillColor = palette.primary,
                        accentColor = palette.tertiary,
                        textColor = palette.onPrimary,
                        sizePx = 118,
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
                FacultyScheduleQueueContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    heroGaugeBmp = heroGaugeBmp,
                    heroScallopBmp = heroScallopBmp,
                    tuneAction = tuneAction,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun FacultyScheduleQueueContent(
    model: FacultyScheduleQueueWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    heroGaugeBmp: Bitmap?,
    heroScallopBmp: Bitmap?,
    tuneAction: Action,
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

    val size = LocalSize.current
    val isCompact = size.width < 200.dp
    val isTall = size.height >= 180.dp
    val colors = GlanceTheme.colors
    val statusBadgeText = if (model.totalUngradedCount > 0) "${model.totalUngradedCount} to grade" else "All graded"
    val statusBadgeTone = if (model.totalUngradedCount > 0) WidgetTone.Warning else WidgetTone.Success

    if (isCompact) {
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
                if (heroScallopBmp != null) {
                    Image(
                        provider = ImageProvider(heroScallopBmp),
                        contentDescription = model.heroStatValue,
                        modifier = GlanceModifier.size(44.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(GlanceModifier.width(7.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = model.termWeekLabel.ifBlank { "TEACHING" },
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = statusBadgeText,
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .size(26.dp)
                        .cornerRadius(99.dp)
                        .background(colors.secondaryContainer)
                        .clickable(tuneAction),
                    contentAlignment = Alignment.Center,
                ) {
                    WidgetVectorIcon(
                        iconKey = "tune",
                        tint = colors.onSecondaryContainer,
                        size = 14.dp,
                        contentDescription = "Customize widget style",
                    )
                }
            }
            Spacer(GlanceModifier.height(6.dp))
            Text(
                text = model.heroTitle,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 2,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = model.heroSubtitle,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
        return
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
            secondaryPillLabel = model.termWeekLabel.takeIf { it.isNotBlank() },
            secondaryPillTone = WidgetTone.Primary,
            badgeLabel = statusBadgeText,
            badgeTone = statusBadgeTone,
            tuneAction = tuneAction,
        )

        Spacer(GlanceModifier.height(8.dp))

        when (model.style) {
            FacultyScheduleQueueStyle.TeachingWeek -> {
                FacultyHeroCard(
                    model = model,
                    palette = palette,
                    heroGraphic = heroGaugeBmp,
                    context = context,
                )
                Spacer(GlanceModifier.height(8.dp))
                FacultyWeekLoadStrip(
                    slots = model.weekLoadStrip,
                    context = context,
                )
                if (isTall) {
                    Spacer(GlanceModifier.height(8.dp))
                    val rowsToShow = (model.todayClasses.ifEmpty { model.classQueue }).take(6)
                    FacultyQueueRowsList(
                        rows = rowsToShow,
                        palette = palette,
                        context = context,
                        useCalendarRail = model.todayClasses.isNotEmpty(),
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    FacultyQueueFooterRow(model = model, context = context)
                }
            }

            FacultyScheduleQueueStyle.ClassQueue -> {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(22.dp)
                        .background(colors.primaryContainer)
                        .clickable(widgetDeepLinkAction(context, model.gradingTarget))
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "GRADING & SECTION QUEUE",
                            style = TextStyle(
                                color = colors.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = if (model.totalUngradedCount > 0) {
                                "${model.totalUngradedCount} submissions waiting"
                            } else {
                                "All sections caught up"
                            },
                            style = TextStyle(
                                color = colors.onPrimaryContainer,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = "${model.classQueue.size} sections · ${model.totalStudentsCount} students",
                            style = TextStyle(
                                color = colors.onPrimaryContainer,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    if (heroGaugeBmp != null) {
                        Spacer(GlanceModifier.width(10.dp))
                        Image(
                            provider = ImageProvider(heroGaugeBmp),
                            contentDescription = "${model.overallGradedPercent}% graded",
                            modifier = GlanceModifier.size(52.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }

                if (isTall) {
                    Spacer(GlanceModifier.height(8.dp))
                    FacultyQueueRowsList(
                        rows = model.classQueue.take(8),
                        palette = palette,
                        context = context,
                        useCalendarRail = false,
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    FacultyQueueFooterRow(model = model, context = context)
                }
            }

            FacultyScheduleQueueStyle.CompactFocus -> {
                FacultyHeroCard(
                    model = model,
                    palette = palette,
                    heroGraphic = heroScallopBmp,
                    context = context,
                )
                if (isTall) {
                    Spacer(GlanceModifier.height(8.dp))
                    val focusRows = (model.incomingTodayClasses + model.classQueue)
                        .distinctBy { it.sectionCode }
                        .take(3)
                    FacultyQueueRowsList(
                        rows = focusRows,
                        palette = palette,
                        context = context,
                        useCalendarRail = true,
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    FacultyQueueFooterRow(model = model, context = context)
                }
            }
        }
    }
}

@Composable
private fun FacultyHeroCard(
    model: FacultyScheduleQueueWidgetModel,
    palette: KoWidgetPalette,
    heroGraphic: Bitmap?,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(22.dp)
            .background(colors.primaryContainer)
            .clickable(widgetDeepLinkAction(context, model.heroTarget))
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = model.heroEyebrow,
                style = TextStyle(
                    color = colors.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = model.heroTitle,
                style = TextStyle(
                    color = colors.onPrimaryContainer,
                    fontSize = 14.sp,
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
            val progress = model.heroProgress
            if (progress != null) {
                Spacer(GlanceModifier.height(5.dp))
                WidgetExpressiveProgressBar(
                    fraction = progress,
                    palette = palette,
                    height = 6.dp,
                )
            }
        }
        if (heroGraphic != null) {
            Spacer(GlanceModifier.width(10.dp))
            Image(
                provider = ImageProvider(heroGraphic),
                contentDescription = "${model.overallGradedPercent}% graded",
                modifier = GlanceModifier.size(52.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun FacultyWeekLoadStrip(
    slots: List<FacultyDayLoadSlot>,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(18.dp)
            .background(colors.surface)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        slots.forEach { slot ->
            val bg = when {
                slot.isToday -> colors.primary
                slot.classCount > 0 -> colors.primaryContainer
                else -> colors.surfaceVariant
            }
            val fg = when {
                slot.isToday -> colors.onPrimary
                slot.classCount > 0 -> colors.onPrimaryContainer
                else -> colors.onSurfaceVariant
            }
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .padding(horizontal = 1.5.dp),
            ) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(13.dp)
                        .background(bg)
                        .clickable(widgetDeepLinkAction(context, slot.deepLinkTarget))
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                ) {
                    Text(
                        text = slot.shortLabel.take(3),
                        style = TextStyle(
                            color = fg,
                            fontSize = 9.sp,
                            fontWeight = if (slot.isToday) FontWeight.Bold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = if (slot.classCount > 0) "${slot.classCount}" else "—",
                        style = TextStyle(
                            color = fg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun FacultyQueueRowsList(
    rows: List<FacultyClassQueueRow>,
    palette: KoWidgetPalette,
    context: Context,
    useCalendarRail: Boolean,
    modifier: GlanceModifier,
) {
    val colors = GlanceTheme.colors
    if (rows.isEmpty()) {
        Column(
            modifier = modifier
                .cornerRadius(18.dp)
                .background(colors.surface)
                .padding(14.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
            Text(
                text = "No scheduled classes",
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = "Open sections or grading queue in app.",
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
        return
    }

    LazyColumn(modifier = modifier) {
        itemsIndexed(rows) { idx, row ->
            val widgetRow = WidgetListRow(
                id = row.id,
                title = "${row.sectionCode} · ${row.sectionTitle}",
                subtitle = "${row.scheduleLabel} · ${row.room} · ${row.enrolledCount} students",
                trailingBadge = row.badgeText,
                tone = row.tone,
                target = row.deepLinkTarget,
                progressFraction = row.gradedFraction,
                accentIndex = idx,
                iconKey = if (row.isTeachingNow || row.isIncoming) "schedule" else "grading",
            )
            Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
                WidgetListRowCard(
                    row = widgetRow,
                    context = context,
                    palette = palette,
                    useCalendarRail = useCalendarRail,
                )
            }
        }
    }
}

@Composable
private fun FacultyQueueFooterRow(
    model: FacultyScheduleQueueWidgetModel,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = model.footerLabel,
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 10.sp,
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight(),
        )
        Spacer(GlanceModifier.width(6.dp))
        Box(
            modifier = GlanceModifier
                .cornerRadius(99.dp)
                .background(colors.tertiaryContainer)
                .clickable(widgetDeepLinkAction(context, model.gradingTarget))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Open Grading",
                style = TextStyle(
                    color = colors.onTertiaryContainer,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
    }
}

class FacultyScheduleQueueWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FacultyScheduleQueueWidget()
}

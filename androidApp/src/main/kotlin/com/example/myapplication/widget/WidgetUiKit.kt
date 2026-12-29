package com.example.myapplication.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.color.ColorProviders
import androidx.glance.color.DynamicThemeColorProviders
import androidx.glance.color.colorProviders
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.buildWidgetDeepLinkUri
import com.example.myapplication.ui.portal.encodeCode128B
import com.example.myapplication.ui.theme.KoWidgetPalette
import com.example.myapplication.ui.theme.resolveKoWidgetPalettes

internal val KEY_WIDGET_REFRESH_REV = longPreferencesKey("ko_widget_refresh_rev")

/**
 * Shared Material 3 Expressive Glance theme harmonized with Material You dynamic colors
 * (on Android 12+ when [AppTheme.Dynamic] + [ThemePreference.System] is chosen), institution
 * brand hex, and Light/Dark/System preference.
 */
@Composable
internal fun KoGlanceTheme(
    appTheme: AppTheme,
    themePreference: ThemePreference,
    schoolBrandHex: String?,
    content: @Composable () -> Unit,
) {
    val providers = if (
        appTheme == AppTheme.Dynamic &&
        themePreference == ThemePreference.System &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        DynamicThemeColorProviders
    } else {
        val (light, dark) = resolveKoWidgetPalettes(appTheme, schoolBrandHex)
        buildGlanceColorProviders(light, dark, themePreference)
    }
    GlanceTheme(colors = providers, content = content)
}

private fun buildGlanceColorProviders(
    light: KoWidgetPalette,
    dark: KoWidgetPalette,
    preference: ThemePreference,
): ColorProviders {
    fun pair(lArgb: Int, dArgb: Int) = when (preference) {
        ThemePreference.Light -> ColorProvider(day = Color(lArgb), night = Color(lArgb))
        ThemePreference.Dark -> ColorProvider(day = Color(dArgb), night = Color(dArgb))
        ThemePreference.System -> ColorProvider(day = Color(lArgb), night = Color(dArgb))
    }

    return colorProviders(
        primary = pair(light.primary, dark.primary),
        onPrimary = pair(light.onPrimary, dark.onPrimary),
        primaryContainer = pair(light.primaryContainer, dark.primaryContainer),
        onPrimaryContainer = pair(light.onPrimaryContainer, dark.onPrimaryContainer),
        secondary = pair(light.secondary, dark.secondary),
        onSecondary = pair(light.onSecondary, dark.onSecondary),
        secondaryContainer = pair(light.secondaryContainer, dark.secondaryContainer),
        onSecondaryContainer = pair(light.onSecondaryContainer, dark.onSecondaryContainer),
        tertiary = pair(light.tertiary, dark.tertiary),
        onTertiary = pair(light.onTertiary, dark.onTertiary),
        tertiaryContainer = pair(light.tertiaryContainer, dark.tertiaryContainer),
        onTertiaryContainer = pair(light.onTertiaryContainer, dark.onTertiaryContainer),
        error = pair(light.error, dark.error),
        errorContainer = pair(light.errorContainer, dark.errorContainer),
        onError = pair(light.onError, dark.onError),
        onErrorContainer = pair(light.onErrorContainer, dark.onErrorContainer),
        background = pair(light.background, dark.background),
        onBackground = pair(light.onBackground, dark.onBackground),
        surface = pair(light.surface, dark.surface),
        onSurface = pair(light.onSurface, dark.onSurface),
        surfaceVariant = pair(light.surfaceVariant, dark.surfaceVariant),
        onSurfaceVariant = pair(light.onSurfaceVariant, dark.onSurfaceVariant),
        outline = pair(light.outline, dark.outline),
        inverseOnSurface = pair(light.inverseOnSurface, dark.inverseOnSurface),
        inverseSurface = pair(light.inverseSurface, dark.inverseSurface),
        inversePrimary = pair(light.inversePrimary, dark.inversePrimary),
        widgetBackground = pair(light.widgetBackground, dark.widgetBackground),
    )
}

/** Creates a unique deep-link activity action so Android never collapses multiple PendingIntents. */
internal fun widgetDeepLinkAction(context: Context, target: PushDeepLinkTarget): Action {
    val intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse(buildWidgetDeepLinkUri(target)),
        context,
        MainActivity::class.java,
    ).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    return actionStartActivity(intent)
}

internal fun openAppAction(context: Context): Action {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    return actionStartActivity(intent)
}

/**
 * Launches the widget's per-instance style configuration activity using a unique `intent.identifier`
 * (`minSdk = 30`) so Android never collapses PendingIntents across multiple widget instances.
 */
internal fun widgetStyleConfigureAction(context: Context, glanceId: GlanceId): Action {
    val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(glanceId) }
        .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
    val intent = Intent(context, WidgetStyleConfigActivity::class.java).apply {
        action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        identifier = "ko_widget_cfg_$appWidgetId"
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return actionStartActivity(intent)
}

/** Manual refresh callback shared by all KoAkademy Glance widgets. */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        KoWidgetManager.installBridge(context)
        KoWidgetManager.syncFromPreferences(context)
        KoWidgetManager.refreshFromNetworkIfEligible(context)
        KoWidgetManager.updateAllActiveWidgets(context)
    }
}

/** Maps a semantic widget icon key to a crisp Material Rounded Android Vector Drawable. */
internal fun widgetIconRes(iconKey: String?): Int = when (iconKey?.lowercase()) {
    "refresh" -> R.drawable.ic_widget_refresh
    "schedule" -> R.drawable.ic_widget_schedule
    "assignment", "classwork" -> R.drawable.ic_widget_assignment
    "quiz" -> R.drawable.ic_widget_quiz
    "grading" -> R.drawable.ic_widget_grading
    "classes" -> R.drawable.ic_widget_classes
    "grades" -> R.drawable.ic_widget_grades
    "finance" -> R.drawable.ic_widget_finance
    "campus_id", "badge" -> R.drawable.ic_widget_badge
    "scanner" -> R.drawable.ic_widget_scanner
    "inbox" -> R.drawable.ic_widget_inbox
    "alerts" -> R.drawable.ic_widget_alerts
    "sysops" -> R.drawable.ic_widget_sysops
    "lock" -> R.drawable.ic_widget_lock
    "tune", "style", "configure" -> R.drawable.ic_widget_tune
    "campus_summary", "analytics", "summary" -> R.drawable.ic_widget_campus_summary
    else -> R.drawable.ic_widget_classes
}

@Composable
internal fun WidgetVectorIcon(
    iconKey: String?,
    tint: androidx.glance.unit.ColorProvider,
    size: Dp = 18.dp,
    contentDescription: String? = null,
) {
    Image(
        provider = ImageProvider(widgetIconRes(iconKey)),
        contentDescription = contentDescription,
        modifier = GlanceModifier.size(size),
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(tint),
    )
}

/**
 * Renders a crisp, bounded ISO-128B barcode bitmap (`<= 480x84` px) safe for RemoteViews IPC.
 */
internal fun renderCode128BarcodeBitmap(
    value: String,
    widthPx: Int = 480,
    heightPx: Int = 84,
): Bitmap? {
    val clean = value.trim()
    if (clean.isEmpty()) return null
    val modules = encodeCode128B(clean)
    if (modules.isEmpty()) return null

    val boundedW = widthPx.coerceIn(200, 480)
    val boundedH = heightPx.coerceIn(48, 96)
    val bitmap = Bitmap.createBitmap(boundedW, boundedH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val quietZonePx = (boundedW * 0.05f).coerceAtLeast(10f)
    val usableWidth = (boundedW - quietZonePx * 2f).coerceAtLeast(1f)
    val moduleWidth = usableWidth / modules.size.toFloat()
    val paint = Paint().apply {
        color = android.graphics.Color.BLACK
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    val topPad = (boundedH * 0.08f)
    val bottomPad = boundedH - topPad
    var idx = 0
    while (idx < modules.size) {
        if (modules[idx]) {
            val startIdx = idx
            while (idx < modules.size && modules[idx]) idx++
            val left = quietZonePx + startIdx * moduleWidth
            val right = quietZonePx + idx * moduleWidth
            canvas.drawRect(left, topPad, right, bottomPad, paint)
        } else {
            idx++
        }
    }
    return bitmap
}

/**
 * Material 3 Expressive widget header bar with brand crest or monogram pill, crisp title/subtitle,
 * expressive status pill, and a 30dp circular Material Rounded refresh button.
 */
@Composable
internal fun WidgetHeaderBar(
    title: String,
    subtitle: String? = null,
    logoBitmap: Bitmap? = null,
    shortCode: String = "K",
    badgeLabel: String? = null,
    badgeTone: WidgetTone = WidgetTone.Primary,
    showRefresh: Boolean = true,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        if (logoBitmap != null) {
            Image(
                provider = ImageProvider(logoBitmap),
                contentDescription = title,
                modifier = GlanceModifier.size(24.dp).cornerRadius(8.dp),
            )
        } else {
            Box(
                modifier = GlanceModifier
                    .size(24.dp)
                    .cornerRadius(8.dp)
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = shortCode.take(2).uppercase().ifEmpty { "K" },
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
        Spacer(GlanceModifier.width(8.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = title,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
        if (!badgeLabel.isNullOrBlank()) {
            Spacer(GlanceModifier.width(6.dp))
            WidgetTonePill(text = badgeLabel, tone = badgeTone)
        }
        if (showRefresh) {
            Spacer(GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier
                    .size(28.dp)
                    .cornerRadius(99.dp)
                    .background(colors.surface)
                    .clickable(actionRunCallback<RefreshWidgetAction>()),
                contentAlignment = Alignment.Center,
            ) {
                WidgetVectorIcon(
                    iconKey = "refresh",
                    tint = colors.onSurfaceVariant,
                    size = 15.dp,
                    contentDescription = "Refresh widget",
                )
            }
        }
    }
}

/**
 * Extended Material 3 Expressive header bar supporting a secondary term/pill indicator (such as
 * `Wk 12/18`) and an optional style-configure tune button alongside the standard refresh action.
 */
@Composable
internal fun WidgetExpressiveHeaderBar(
    title: String,
    subtitle: String? = null,
    logoBitmap: Bitmap? = null,
    shortCode: String = "K",
    badgeLabel: String? = null,
    badgeTone: WidgetTone = WidgetTone.Primary,
    secondaryPillLabel: String? = null,
    secondaryPillTone: WidgetTone = WidgetTone.Neutral,
    tuneAction: Action? = null,
    showRefresh: Boolean = true,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        if (logoBitmap != null) {
            Image(
                provider = ImageProvider(logoBitmap),
                contentDescription = title,
                modifier = GlanceModifier.size(24.dp).cornerRadius(8.dp),
            )
        } else {
            Box(
                modifier = GlanceModifier
                    .size(24.dp)
                    .cornerRadius(8.dp)
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = shortCode.take(2).uppercase().ifEmpty { "K" },
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
        Spacer(GlanceModifier.width(8.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = title,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
        val hasTrailing = !secondaryPillLabel.isNullOrBlank() ||
            !badgeLabel.isNullOrBlank() ||
            tuneAction != null ||
            showRefresh
        if (hasTrailing) {
            Row(
                modifier = GlanceModifier.padding(start = 5.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                var needsSpacer = false
                if (!secondaryPillLabel.isNullOrBlank()) {
                    WidgetTonePill(text = secondaryPillLabel, tone = secondaryPillTone)
                    needsSpacer = true
                }
                if (!badgeLabel.isNullOrBlank()) {
                    if (needsSpacer) Spacer(GlanceModifier.width(5.dp))
                    WidgetTonePill(text = badgeLabel, tone = badgeTone)
                    needsSpacer = true
                }
                if (tuneAction != null) {
                    if (needsSpacer) Spacer(GlanceModifier.width(5.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(28.dp)
                            .cornerRadius(99.dp)
                            .background(colors.secondaryContainer)
                            .clickable(tuneAction),
                        contentAlignment = Alignment.Center,
                    ) {
                        WidgetVectorIcon(
                            iconKey = "tune",
                            tint = colors.onSecondaryContainer,
                            size = 15.dp,
                            contentDescription = "Customize widget style",
                        )
                    }
                    needsSpacer = true
                }
                if (showRefresh) {
                    if (needsSpacer) Spacer(GlanceModifier.width(5.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(28.dp)
                            .cornerRadius(99.dp)
                            .background(colors.surface)
                            .clickable(actionRunCallback<RefreshWidgetAction>()),
                        contentAlignment = Alignment.Center,
                    ) {
                        WidgetVectorIcon(
                            iconKey = "refresh",
                            tint = colors.onSurfaceVariant,
                            size = 15.dp,
                            contentDescription = "Refresh widget",
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun WidgetMultiSegmentProgressBar(
    segments: List<Pair<Float, Int>>,
    trackColor: Int,
    height: Dp = 8.dp,
) {
    val bmp = WidgetVisuals.renderMultiSegmentBar(
        segments = segments,
        trackColor = trackColor,
        widthPx = 280,
        heightPx = 14,
    )
    Image(
        provider = ImageProvider(bmp),
        contentDescription = null,
        modifier = GlanceModifier.fillMaxWidth().height(height),
        contentScale = ContentScale.FillBounds,
    )
}

@Composable
internal fun WidgetTonePill(
    text: String,
    tone: WidgetTone,
) {
    val colors = GlanceTheme.colors
    val (bg, fg) = when (tone) {
        WidgetTone.Primary -> colors.primaryContainer to colors.onPrimaryContainer
        WidgetTone.Success -> colors.tertiaryContainer to colors.onTertiaryContainer
        WidgetTone.Warning -> colors.secondaryContainer to colors.onSecondaryContainer
        WidgetTone.Error -> colors.errorContainer to colors.onErrorContainer
        WidgetTone.Neutral -> colors.surfaceVariant to colors.onSurfaceVariant
    }
    Box(
        modifier = GlanceModifier
            .cornerRadius(99.dp)
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(
                color = fg,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

/**
 * Material 3 Expressive segmented progress bar rendered via bounded Canvas bitmap with gap & stop-dot.
 */
@Composable
internal fun WidgetExpressiveProgressBar(
    fraction: Float,
    palette: KoWidgetPalette,
    useTertiaryColor: Boolean = false,
    height: Dp = 7.dp,
) {
    val activeColor = if (useTertiaryColor) palette.tertiary else palette.primary
    val trackColor = palette.surfaceVariant
    val bmp = WidgetVisuals.renderExpressiveSegmentedBar(
        fraction = fraction,
        activeColor = activeColor,
        trackColor = trackColor,
        widthPx = 260,
        heightPx = 14,
    )
    Image(
        provider = ImageProvider(bmp),
        contentDescription = null,
        modifier = GlanceModifier.fillMaxWidth().height(height),
        contentScale = ContentScale.FillBounds,
    )
}

/**
 * Elevated Material 3 Expressive Bento KPI tile floating on the widget's tinted tonal canvas.
 */
@Composable
internal fun WidgetMetricTile(
    metric: WidgetMetric,
    context: Context,
    modifier: GlanceModifier = GlanceModifier,
) {
    val colors = GlanceTheme.colors
    val valueColor = when (metric.tone) {
        WidgetTone.Error -> colors.error
        WidgetTone.Primary -> colors.primary
        WidgetTone.Success -> colors.tertiary
        WidgetTone.Warning -> colors.secondary
        WidgetTone.Neutral -> colors.onSurface
    }
    val dotBg = when (metric.tone) {
        WidgetTone.Error -> colors.error
        WidgetTone.Primary -> colors.primary
        WidgetTone.Success -> colors.tertiary
        WidgetTone.Warning -> colors.secondary
        WidgetTone.Neutral -> colors.outline
    }
    val tileModifier = modifier
        .cornerRadius(18.dp)
        .background(colors.surface)
        .let { base ->
            metric.target?.let { base.clickable(widgetDeepLinkAction(context, it)) } ?: base
        }
        .padding(horizontal = 10.dp, vertical = 8.dp)

    Column(modifier = tileModifier) {
        Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
            Box(
                modifier = GlanceModifier
                    .size(6.dp)
                    .cornerRadius(99.dp)
                    .background(dotBg),
            ) {}
            Spacer(GlanceModifier.width(5.dp))
            Text(
                text = metric.label.uppercase(),
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
        Spacer(GlanceModifier.height(3.dp))
        Text(
            text = metric.value,
            style = TextStyle(
                color = valueColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

/**
 * Elevated Material 3 Expressive list row card:
 * - Crisp elevated `colors.surface` container (`18.dp` radius) floating on tinted widget background
 * - Google Calendar–style `4.dp` vertical colored accent rail (for schedule rows) or soft circular
 *   vector icon badge (for tasks, deadlines, grading, alerts)
 * - Optional inline Material 3 Expressive segmented progress bar when `row.progressFraction != null`
 */
@Composable
internal fun WidgetListRowCard(
    row: WidgetListRow,
    context: Context,
    palette: KoWidgetPalette? = null,
    useCalendarRail: Boolean = false,
) {
    val colors = GlanceTheme.colors
    val railColor = when {
        row.tone == WidgetTone.Error -> colors.error
        row.tone == WidgetTone.Primary -> colors.primary
        row.tone == WidgetTone.Success -> colors.tertiary
        row.accentIndex % 3 == 0 -> colors.primary
        row.accentIndex % 3 == 1 -> colors.tertiary
        else -> colors.secondary
    }
    val iconContainer = when (row.tone) {
        WidgetTone.Error -> colors.errorContainer to colors.onErrorContainer
        WidgetTone.Primary -> colors.primaryContainer to colors.onPrimaryContainer
        WidgetTone.Success -> colors.tertiaryContainer to colors.onTertiaryContainer
        WidgetTone.Warning -> colors.secondaryContainer to colors.onSecondaryContainer
        WidgetTone.Neutral -> colors.surfaceVariant to colors.onSurfaceVariant
    }

    val rowProgress = row.progressFraction
    val trailingBadge = row.trailingBadge

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(18.dp)
            .background(colors.surface)
            .clickable(widgetDeepLinkAction(context, row.target))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        if (useCalendarRail) {
            Box(
                modifier = GlanceModifier
                    .width(4.dp)
                    .height(32.dp)
                    .cornerRadius(99.dp)
                    .background(railColor),
            ) {}
            Spacer(GlanceModifier.width(10.dp))
        } else {
            val iconKey = row.iconKey
            if (!iconKey.isNullOrBlank()) {
                Box(
                    modifier = GlanceModifier
                        .size(30.dp)
                        .cornerRadius(11.dp)
                        .background(iconContainer.first),
                    contentAlignment = Alignment.Center,
                ) {
                    WidgetVectorIcon(
                        iconKey = iconKey,
                        tint = iconContainer.second,
                        size = 16.dp,
                    )
                }
                Spacer(GlanceModifier.width(9.dp))
            }
        }

        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = row.title,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (row.subtitle.isNotBlank()) {
                Spacer(GlanceModifier.height(1.dp))
                Text(
                    text = row.subtitle,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
            if (rowProgress != null && palette != null) {
                Spacer(GlanceModifier.height(5.dp))
                WidgetExpressiveProgressBar(
                    fraction = rowProgress,
                    palette = palette,
                    useTertiaryColor = rowProgress >= 0.99f,
                    height = 6.dp,
                )
            }
        }

        if (!trailingBadge.isNullOrBlank()) {
            Spacer(GlanceModifier.width(8.dp))
            WidgetTonePill(text = trailingBadge, tone = row.tone)
        }
    }
}

/**
 * Material 3 Expressive segmented pill tab bar floating inside an elevated rounded pill track.
 */
@Composable
internal fun WidgetSegmentedTabBar(
    tabs: List<Pair<String, Action>>,
    selectedIndex: Int,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(99.dp)
            .background(colors.surface)
            .padding(3.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        tabs.forEachIndexed { idx, (label, onClick) ->
            val selected = idx == selectedIndex
            if (idx > 0) Spacer(GlanceModifier.width(3.dp))
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .cornerRadius(99.dp)
                    .let { base ->
                        if (selected) base.background(colors.primary) else base
                    }
                    .clickable(onClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Multi-tonal Google Keep / Material 3 Expressive dock action tile with crisp vector icons
 * and floating pill counter badges.
 */
@Composable
internal fun WidgetActionTile(
    chip: WidgetActionChip,
    context: Context,
    tileIndex: Int = 0,
    modifier: GlanceModifier = GlanceModifier,
) {
    val colors = GlanceTheme.colors
    val (bg, iconTint, labelColor) = when (tileIndex % 4) {
        0 -> Triple(colors.primary, colors.onPrimary, colors.onPrimary)
        1 -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, colors.onTertiaryContainer)
        2 -> Triple(colors.secondaryContainer, colors.onSecondaryContainer, colors.onSecondaryContainer)
        else -> Triple(colors.surface, colors.primary, colors.onSurface)
    }
    val chipBadge = chip.badge

    Column(
        modifier = modifier
            .cornerRadius(18.dp)
            .background(bg)
            .clickable(widgetDeepLinkAction(context, chip.target))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
            WidgetVectorIcon(
                iconKey = chip.iconKey,
                tint = iconTint,
                size = 18.dp,
            )
            if (!chipBadge.isNullOrBlank()) {
                Spacer(GlanceModifier.width(4.dp))
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(99.dp)
                        .background(if (tileIndex % 4 == 0) colors.onPrimary else colors.error)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = chipBadge,
                        style = TextStyle(
                            color = if (tileIndex % 4 == 0) colors.primary else colors.onError,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = chip.label,
            style = TextStyle(
                color = labelColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

/**
 * Defense-in-depth card shown if a user previously pinned a role-exclusive widget and later
 * signed out or switched to another role (ensuring zero cross-role data leakage).
 */
@Composable
internal fun WidgetRoleGuardCard(
    institutionName: String,
    title: String,
    subtitle: String,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .clickable(openAppAction(context))
            .padding(16.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Box(
            modifier = GlanceModifier
                .size(42.dp)
                .cornerRadius(15.dp)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            WidgetVectorIcon(
                iconKey = "lock",
                tint = colors.onPrimaryContainer,
                size = 20.dp,
            )
        }
        Spacer(GlanceModifier.width(12.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = institutionName.uppercase(),
                style = TextStyle(
                    color = colors.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = title,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = subtitle,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 11.sp,
                ),
                maxLines = 2,
            )
        }
    }
}

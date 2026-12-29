package com.example.myapplication.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.myapplication.R

/**
 * Student-specific Canvas visualization and Material vector helpers for
 * [StudentTuitionWidget] and [StudentWeeklyScheduleWidget].
 *
 * All generated bitmaps are strictly bounded (`<= 480 px`, `ARGB_8888`) for IPC-safe Glance
 * RemoteViews delivery, and this file stays independent of Milestone 3's changes to
 * `WidgetVisuals.kt` and `WidgetUiKit.kt`.
 */
object StudentWidgetVisuals {

    /**
     * Renders an expressive Material 3 multi-segment proportional tuition breakdown bar
     * showing Paid (`paidShareFraction`), Discount/Credit (`discountShareFraction`), and
     * Remaining Due (`remainingShareFraction`) with rounded pill caps and crisp segment gaps.
     *
     * When [isEmptyOrLocked] is true or all fractions are zero, renders a clean empty-state track.
     */
    fun renderTuitionBreakdownBar(
        paidShareFraction: Float,
        discountShareFraction: Float,
        remainingShareFraction: Float,
        paidColor: Int,
        discountColor: Int,
        remainingColor: Int,
        emptyTrackColor: Int,
        isEmptyOrLocked: Boolean = false,
        widthPx: Int = 340,
        heightPx: Int = 18,
    ): Bitmap {
        val w = widthPx.coerceIn(140, 480)
        val h = heightPx.coerceIn(10, 28)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = h / 2f

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = emptyTrackColor
        }

        if (isEmptyOrLocked) {
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
            return bitmap
        }

        val rawSegments = listOf(
            paidShareFraction.coerceAtLeast(0f) to paidColor,
            discountShareFraction.coerceAtLeast(0f) to discountColor,
            remainingShareFraction.coerceAtLeast(0f) to remainingColor,
        ).filter { it.first > 0.005f }

        if (rawSegments.isEmpty()) {
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
            return bitmap
        }

        val gap = if (rawSegments.size > 1) (h * 0.34f).coerceIn(3f, 6f) else 0f
        val totalGap = gap * (rawSegments.size - 1)
        val usableWidth = (w - totalGap).coerceAtLeast(h.toFloat())
        val sumShares = rawSegments.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.0001f)
        val minSegWidth = h.toFloat().coerceAtMost(usableWidth / rawSegments.size)

        // Compute proportional widths while guaranteeing tiny non-zero segments stay pill-shaped
        val initialWidths = rawSegments.map { (share, _) ->
            (usableWidth * (share / sumShares))
        }
        val clampedWidths = initialWidths.map { it.coerceAtLeast(minSegWidth) }
        val clampedTotal = clampedWidths.sum().coerceAtLeast(1f)
        val finalWidths = clampedWidths.map { (it / clampedTotal) * usableWidth }

        val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        var cursorX = 0f
        finalWidths.forEachIndexed { idx, segWidth ->
            segPaint.color = rawSegments[idx].second
            val right = if (idx == finalWidths.lastIndex) w.toFloat() else (cursorX + segWidth).coerceAtMost(w.toFloat())
            if (right > cursorX) {
                canvas.drawRoundRect(RectF(cursorX, 0f, right, h.toFloat()), radius, radius, segPaint)
            }
            cursorX = right + gap
        }
        return bitmap
    }

    /**
     * Renders an expressive Material 3 segmented day-agenda progress strip where each class slot
     * today is drawn as its own rounded pill (`done` = tertiary/primary, `live` = active progress,
     * `incoming` = subtle surface track). Strictly bounded `<= 480 px`.
     */
    fun renderDayAgendaProgressBar(
        totalClasses: Int,
        completedClasses: Int,
        hasLiveClass: Boolean,
        liveClassProgress: Float?,
        doneColor: Int,
        liveColor: Int,
        upcomingTrackColor: Int,
        widthPx: Int = 340,
        heightPx: Int = 12,
    ): Bitmap {
        val w = widthPx.coerceIn(140, 480)
        val h = heightPx.coerceIn(8, 22)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = h / 2f

        val count = totalClasses.coerceIn(0, 12)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = upcomingTrackColor
        }

        if (count == 0) {
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
            return bitmap
        }

        val gap = if (count > 1) (h * 0.42f).coerceIn(3f, 6f) else 0f
        val totalGap = gap * (count - 1)
        val segW = ((w - totalGap) / count.toFloat()).coerceAtLeast(h.toFloat())

        val donePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = doneColor
        }
        val livePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = liveColor
        }

        var cursorX = 0f
        for (i in 0 until count) {
            val left = cursorX
            val right = if (i == count - 1) w.toFloat() else (left + segW).coerceAtMost(w.toFloat())
            when {
                i < completedClasses -> {
                    canvas.drawRoundRect(RectF(left, 0f, right, h.toFloat()), radius, radius, donePaint)
                }
                hasLiveClass && i == completedClasses -> {
                    canvas.drawRoundRect(RectF(left, 0f, right, h.toFloat()), radius, radius, trackPaint)
                    val frac = (liveClassProgress ?: 0.5f).coerceIn(0.15f, 1f)
                    val fillRight = (left + (right - left) * frac).coerceAtLeast(left + h).coerceAtMost(right)
                    canvas.drawRoundRect(RectF(left, 0f, fillRight, h.toFloat()), radius, radius, livePaint)
                }
                else -> {
                    canvas.drawRoundRect(RectF(left, 0f, right, h.toFloat()), radius, radius, trackPaint)
                }
            }
            cursorX = right + gap
        }
        return bitmap
    }
}

/** Maps weather-condition and Student widget icon keys to Material Rounded vector drawables. */
internal fun studentWidgetIconRes(iconKey: String?): Int = when (iconKey?.lowercase()) {
    "clear", "weather_clear" -> R.drawable.ic_widget_weather_clear
    "partly_cloudy", "weather_partly" -> R.drawable.ic_widget_weather_partly
    "busy", "weather_busy", "rain_heavy", "storm_focus" -> R.drawable.ic_widget_weather_busy
    "style_picker", "tune", "configure" -> R.drawable.ic_widget_style_picker
    else -> widgetIconRes(iconKey)
}

@Composable
internal fun StudentWidgetVectorIcon(
    iconKey: String?,
    tint: ColorProvider,
    size: Dp = 18.dp,
    contentDescription: String? = null,
) {
    Image(
        provider = ImageProvider(studentWidgetIconRes(iconKey)),
        contentDescription = contentDescription,
        modifier = GlanceModifier.size(size),
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(tint),
    )
}

/**
 * Launches the per-widget `APPWIDGET_CONFIGURE` activity with a unique Intent `identifier`
 * per `appWidgetId` so Android never collapses PendingIntents across multiple widget instances.
 */
internal fun widgetStyleConfigureAction(
    context: Context,
    appWidgetId: Int,
): Action {
    val intent = Intent(context, WidgetStyleConfigActivity::class.java).apply {
        action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        identifier = "ko_widget_cfg_$appWidgetId"
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return actionStartActivity(intent)
}

/**
 * Expressive Material 3 header bar for configurable Student widgets with brand crest/monogram,
 * title & subtitle, optional status pill, per-widget style picker button, and refresh button.
 */
@Composable
internal fun StudentWidgetHeaderBar(
    title: String,
    subtitle: String? = null,
    logoBitmap: Bitmap? = null,
    shortCode: String = "K",
    badgeLabel: String? = null,
    badgeTone: WidgetTone = WidgetTone.Primary,
    appWidgetId: Int,
    context: Context,
    showStylePicker: Boolean = true,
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
            Spacer(GlanceModifier.width(5.dp))
            WidgetTonePill(text = badgeLabel, tone = badgeTone)
        }
        if (showStylePicker && appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            Spacer(GlanceModifier.width(5.dp))
            Box(
                modifier = GlanceModifier
                    .size(28.dp)
                    .cornerRadius(99.dp)
                    .background(colors.surface)
                    .clickable(widgetStyleConfigureAction(context, appWidgetId)),
                contentAlignment = Alignment.Center,
            ) {
                StudentWidgetVectorIcon(
                    iconKey = "style_picker",
                    tint = colors.primary,
                    size = 15.dp,
                    contentDescription = "Choose widget style",
                )
            }
        }
        if (showRefresh) {
            Spacer(GlanceModifier.width(5.dp))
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

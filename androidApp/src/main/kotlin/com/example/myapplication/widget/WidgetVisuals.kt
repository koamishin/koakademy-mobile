package com.example.myapplication.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.ui.theme.KoWidgetPalette
import com.example.myapplication.ui.theme.resolveKoWidgetPalettes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive Canvas visualization engine for Android Glance Home Screen widgets.
 *
 * All generated bitmaps are strictly bounded in pixel dimensions so total RemoteViews IPC payloads
 * remain lightweight and crash-free while delivering Google-grade visual polish:
 * - 8-lobe Material 3 Expressive scalloped "cookie" stat badges (Pixel Clock / Weather style)
 * - Rounded-cap Material 3 Expressive circular progress gauges (Google Fit / Battery style)
 * - Material 3 Expressive segmented linear progress tracks with stop-dot indicator
 * - 6-day Mon–Sat weekly schedule load sparkbars (Google Calendar / Digital Wellbeing style)
 */
object WidgetVisuals {

    fun isDarkModeActive(context: Context, preference: ThemePreference): Boolean = when (preference) {
        ThemePreference.Dark -> true
        ThemePreference.Light -> false
        ThemePreference.System ->
            (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Resolves the active [KoWidgetPalette] matching Light/Dark mode and Material You wallpaper
     * colors (on Android 12+ when [AppTheme.Dynamic] is selected) so Canvas charts harmonize 100%
     * with Glance surfaces.
     */
    fun resolveEffectiveWidgetPalette(
        context: Context,
        bundle: WidgetContextBundle,
    ): KoWidgetPalette {
        val dark = isDarkModeActive(context, bundle.themePreference)
        val (light, darkFallback) = resolveKoWidgetPalettes(bundle.appTheme, bundle.institution.primaryColorHex)
        val base = if (dark) darkFallback else light

        if (bundle.appTheme == AppTheme.Dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return runCatching {
                fun c(resId: Int) = context.getColor(resId)
                if (dark) {
                    base.copy(
                        primary = c(android.R.color.system_accent1_200),
                        onPrimary = c(android.R.color.system_accent1_800),
                        primaryContainer = c(android.R.color.system_accent1_700),
                        onPrimaryContainer = c(android.R.color.system_accent1_100),
                        secondary = c(android.R.color.system_accent2_200),
                        secondaryContainer = c(android.R.color.system_accent2_700),
                        onSecondaryContainer = c(android.R.color.system_accent2_100),
                        tertiary = c(android.R.color.system_accent3_200),
                        tertiaryContainer = c(android.R.color.system_accent3_700),
                        onTertiaryContainer = c(android.R.color.system_accent3_100),
                        surface = c(android.R.color.system_neutral1_800),
                        onSurface = c(android.R.color.system_neutral1_100),
                        surfaceVariant = c(android.R.color.system_neutral2_700),
                        onSurfaceVariant = c(android.R.color.system_neutral2_200),
                        widgetBackground = c(android.R.color.system_neutral1_900),
                    )
                } else {
                    base.copy(
                        primary = c(android.R.color.system_accent1_600),
                        onPrimary = c(android.R.color.system_neutral1_0),
                        primaryContainer = c(android.R.color.system_accent1_100),
                        onPrimaryContainer = c(android.R.color.system_accent1_900),
                        secondary = c(android.R.color.system_accent2_600),
                        secondaryContainer = c(android.R.color.system_accent2_100),
                        onSecondaryContainer = c(android.R.color.system_accent2_900),
                        tertiary = c(android.R.color.system_accent3_600),
                        tertiaryContainer = c(android.R.color.system_accent3_100),
                        onTertiaryContainer = c(android.R.color.system_accent3_900),
                        surface = c(android.R.color.system_neutral1_0),
                        onSurface = c(android.R.color.system_neutral1_900),
                        surfaceVariant = c(android.R.color.system_neutral2_100),
                        onSurfaceVariant = c(android.R.color.system_neutral2_700),
                        widgetBackground = c(android.R.color.system_neutral1_50),
                    )
                }
            }.getOrDefault(base)
        }
        return base
    }

    /**
     * Renders a Material 3 Expressive 8-lobe soft scallop ("cookie") badge filled with a subtle
     * tonal gradient and centered bold display numeral + uppercase micro-unit.
     */
    fun renderExpressiveScallopBadge(
        value: String,
        unit: String,
        fillColor: Int,
        accentColor: Int,
        textColor: Int,
        sizePx: Int = 128,
    ): Bitmap {
        val size = sizePx.coerceIn(88, 160)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = size / 2f
        val cy = size / 2f
        val baseRadius = size * 0.42f
        val amplitude = size * 0.042f

        val path = Path()
        val steps = 96
        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val r = baseRadius + amplitude * cos(8.0 * angle).toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                0f,
                0f,
                size.toFloat(),
                size.toFloat(),
                fillColor,
                accentColor,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawPath(path, fillPaint)

        // Subtle inner highlight ring for tactile Material 3 Expressive polish
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = size * 0.018f
            color = android.graphics.Color.argb(38, 255, 255, 255)
        }
        canvas.drawCircle(cx, cy, baseRadius * 0.88f, sheenPaint)

        val cleanVal = value.trim().ifEmpty { "—" }
        val valFontSize = when {
            cleanVal.length <= 2 -> size * 0.30f
            cleanVal.length <= 4 -> size * 0.25f
            else -> size * 0.20f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textAlign = Paint.Align.CENTER
            textSize = valFontSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(
                215,
                android.graphics.Color.red(textColor),
                android.graphics.Color.green(textColor),
                android.graphics.Color.blue(textColor),
            )
            textAlign = Paint.Align.CENTER
            textSize = size * 0.105f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val hasUnit = unit.isNotBlank()
        val valBaseline = if (hasUnit) cy + valFontSize * 0.14f else cy + valFontSize * 0.35f
        canvas.drawText(cleanVal, cx, valBaseline, valuePaint)
        if (hasUnit) {
            canvas.drawText(unit.uppercase().take(7), cx, cy + valFontSize * 0.78f, unitPaint)
        }
        return bitmap
    }

    /**
     * Renders a Material 3 Expressive rounded-cap circular progress ring gauge with subtle
     * gap separation between active arc and remaining track, plus bold center stat & micro-label.
     */
    fun renderCircularGaugeBitmap(
        fraction: Float,
        centerValue: String,
        centerUnit: String,
        activeColor: Int,
        trackColor: Int,
        textColor: Int,
        subTextColor: Int,
        sizePx: Int = 128,
    ): Bitmap {
        val size = sizePx.coerceIn(88, 160)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val clamped = fraction.coerceIn(0f, 1f)

        val stroke = size * 0.098f
        val inset = stroke * 0.72f
        val oval = RectF(inset, inset, size - inset, size - inset)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = trackColor
        }
        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = activeColor
        }

        if (clamped <= 0.01f) {
            canvas.drawArc(oval, -90f, 360f, false, trackPaint)
        } else if (clamped >= 0.99f) {
            canvas.drawArc(oval, -90f, 360f, false, activePaint)
        } else {
            val activeSweep = (clamped * 360f).coerceIn(10f, 332f)
            val gapDeg = 14f
            val trackStart = -90f + activeSweep + gapDeg
            val trackSweep = (360f - activeSweep - gapDeg * 2f).coerceAtLeast(4f)
            canvas.drawArc(oval, trackStart, trackSweep, false, trackPaint)
            canvas.drawArc(oval, -90f, activeSweep, false, activePaint)
        }

        val cx = size / 2f
        val cy = size / 2f
        val cleanVal = centerValue.trim().ifEmpty { "${(clamped * 100).toInt()}%" }
        val valFontSize = when {
            cleanVal.length <= 3 -> size * 0.23f
            cleanVal.length <= 4 -> size * 0.20f
            else -> size * 0.17f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textAlign = Paint.Align.CENTER
            textSize = valFontSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textAlign = Paint.Align.CENTER
            textSize = size * 0.095f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val hasUnit = centerUnit.isNotBlank()
        val valBaseline = if (hasUnit) cy + valFontSize * 0.16f else cy + valFontSize * 0.35f
        canvas.drawText(cleanVal, cx, valBaseline, valuePaint)
        if (hasUnit) {
            canvas.drawText(centerUnit.uppercase().take(7), cx, cy + valFontSize * 0.80f, unitPaint)
        }
        return bitmap
    }

    /**
     * Renders a Material 3 Expressive segmented linear progress bar: rounded active pill, crisp
     * expressive gap, soft remaining track pill, and the signature Material 3 end stop-dot.
     */
    fun renderExpressiveSegmentedBar(
        fraction: Float,
        activeColor: Int,
        trackColor: Int,
        widthPx: Int = 260,
        heightPx: Int = 14,
    ): Bitmap {
        val w = widthPx.coerceIn(120, 440)
        val h = heightPx.coerceIn(10, 20)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val clamped = fraction.coerceIn(0f, 1f)
        val radius = h / 2f

        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = activeColor
        }
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = trackColor
        }

        val gap = (h * 0.48f).coerceAtLeast(5f)
        val activeEnd = (w * clamped).coerceIn(0f, w.toFloat())

        if (clamped >= 0.985f) {
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, activePaint)
        } else if (clamped <= 0.015f) {
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
            canvas.drawCircle(w - radius, radius, radius * 0.42f, activePaint)
        } else {
            val activeWidth = activeEnd.coerceAtLeast(h.toFloat())
            canvas.drawRoundRect(RectF(0f, 0f, activeWidth, h.toFloat()), radius, radius, activePaint)
            val trackStart = activeWidth + gap
            if (trackStart < w - h * 0.6f) {
                canvas.drawRoundRect(RectF(trackStart, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
                // Material 3 Expressive stop indicator dot at track end
                canvas.drawCircle(w - radius, radius, radius * 0.42f, activePaint)
            }
        }
        return bitmap
    }

    /**
     * Renders a 6-day (Mon–Sat) Material 3 Expressive pill sparkbar chart highlighting today's bar.
     */
    fun renderWeeklyLoadSparkbars(
        counts: List<Int>,
        todayIndex: Int,
        activeColor: Int,
        barColor: Int,
        emptyColor: Int,
        labelColor: Int,
        widthPx: Int = 216,
        heightPx: Int = 66,
    ): Bitmap {
        val w = widthPx.coerceIn(140, 320)
        val h = heightPx.coerceIn(48, 84)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val days = listOf("M", "T", "W", "T", "F", "S")
        val normalized = (0 until 6).map { idx -> counts.getOrElse(idx) { 0 }.coerceAtLeast(0) }
        val maxCount = (normalized.maxOrNull() ?: 1).coerceAtLeast(1)

        val slotWidth = w / 6f
        val barWidth = (slotWidth * 0.46f).coerceIn(10f, 20f)
        val labelHeight = h * 0.30f
        val topPad = 4f
        val barBottom = h - labelHeight - 4f
        val maxBarHeight = (barBottom - topPad).coerceAtLeast(12f)
        val minBarHeight = (maxBarHeight * 0.24f).coerceAtLeast(6f)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = (h * 0.22f).coerceIn(11f, 16f)
        }

        for (i in 0 until 6) {
            val count = normalized[i]
            val isToday = i == todayIndex
            val cx = slotWidth * i + slotWidth / 2f
            val barH = if (count == 0) {
                minBarHeight
            } else {
                minBarHeight + (maxBarHeight - minBarHeight) * (count.toFloat() / maxCount.toFloat())
            }
            paint.color = when {
                isToday -> activeColor
                count > 0 -> barColor
                else -> emptyColor
            }
            val rect = RectF(cx - barWidth / 2f, barBottom - barH, cx + barWidth / 2f, barBottom)
            canvas.drawRoundRect(rect, barWidth / 2f, barWidth / 2f, paint)

            textPaint.color = if (isToday) activeColor else labelColor
            textPaint.typeface = Typeface.create(
                Typeface.SANS_SERIF,
                if (isToday) Typeface.BOLD else Typeface.NORMAL,
            )
            canvas.drawText(days[i], cx, h - 3f, textPaint)
        }
        return bitmap
    }

    /**
     * Renders a Material 3 Expressive multi-segment proportional pill bar (e.g. Admin payment
     * health across Fully Paid / Partial / Unpaid) bounded safely for RemoteViews IPC.
     */
    fun renderMultiSegmentBar(
        segments: List<Pair<Float, Int>>,
        trackColor: Int,
        widthPx: Int = 280,
        heightPx: Int = 14,
    ): Bitmap {
        val w = widthPx.coerceIn(120, 440)
        val h = heightPx.coerceIn(10, 20)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = h / 2f

        val valid = segments.filter { it.first > 0.005f }
        if (valid.isEmpty()) {
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = trackColor
            }
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)
            return bitmap
        }

        val total = valid.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(0.01f)
        val gap = if (valid.size > 1) (h * 0.42f).coerceAtLeast(4f) else 0f
        val usableWidth = (w - gap * (valid.size - 1)).coerceAtLeast(h.toFloat())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        var cursor = 0f
        valid.forEachIndexed { idx, (rawWeight, color) ->
            val fraction = (rawWeight / total).coerceIn(0f, 1f)
            val remainingWidth = (w - cursor).coerceAtLeast(0f)
            val segWidth = if (idx == valid.lastIndex) {
                remainingWidth
            } else {
                (usableWidth * fraction).coerceIn(h * 0.7f, remainingWidth)
            }
            if (segWidth >= 2f) {
                paint.color = color
                canvas.drawRoundRect(
                    RectF(cursor, 0f, (cursor + segWidth).coerceAtMost(w.toFloat()), h.toFloat()),
                    radius,
                    radius,
                    paint,
                )
            }
            cursor += segWidth + gap
        }
        return bitmap
    }

    /**
     * Renders a Material 3 Expressive stepped progress pill track (e.g. term week `12/18`)
     * with filled leading steps and muted remaining steps.
     */
    fun renderSteppedProgressPills(
        completed: Int,
        total: Int,
        activeColor: Int,
        trackColor: Int,
        widthPx: Int = 240,
        heightPx: Int = 10,
    ): Bitmap {
        val w = widthPx.coerceIn(100, 440)
        val h = heightPx.coerceIn(8, 18)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val count = total.coerceIn(1, 18)
        val done = completed.coerceIn(0, count)
        val gap = (h * 0.40f).coerceAtLeast(3f)
        val pillW = ((w - gap * (count - 1)) / count.toFloat()).coerceAtLeast(4f)
        val radius = h / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        for (i in 0 until count) {
            val left = i * (pillW + gap)
            val right = (left + pillW).coerceAtMost(w.toFloat())
            paint.color = if (i < done) activeColor else trackColor
            canvas.drawRoundRect(RectF(left, 0f, right, h.toFloat()), radius, radius, paint)
        }
        return bitmap
    }
}

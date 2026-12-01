package com.example.myapplication.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Continuous-corner square used for the app's icons, avatars and large figures. Material 3
 * Expressive leans on shape as a communication tool; this is the shape that identifies KoAkademy.
 */
val SquircleShape: Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return Outline.Generic(path)

        val radius = min(width, height) * 0.26f
        val curve = radius * 0.72f

        path.moveTo(radius, 0f)
        path.lineTo(width - radius, 0f)
        path.cubicTo(width - radius + curve, 0f, width, radius - curve, width, radius)
        path.lineTo(width, height - radius)
        path.cubicTo(width, height - radius + curve, width - radius + curve, height, width - radius, height)
        path.lineTo(radius, height)
        path.cubicTo(radius - curve, height, 0f, height - radius + curve, 0f, height - radius)
        path.lineTo(0f, radius)
        path.cubicTo(0f, radius - curve, radius - curve, 0f, radius, 0f)
        path.close()

        return Outline.Generic(path)
    }
}

/** Arch silhouette: a full round top and a much tighter base. Used for hero moments. */
val ArchShape: Shape = RoundedCornerShape(
    topStart = CornerSize(50),
    topEnd = CornerSize(50),
    bottomEnd = CornerSize(24.dp),
    bottomStart = CornerSize(24.dp),
)

/** Three soft corners and one tight one, to create tension inside a group. */
val NotchShape: Shape = RoundedCornerShape(
    topStart = 12.dp,
    topEnd = 32.dp,
    bottomEnd = 32.dp,
    bottomStart = 32.dp,
)

/** Directional card shape whose tight top-start corner anchors to a timeline rail node. */
val TimelineCardShape: Shape = RoundedCornerShape(
    topStart = 8.dp,
    topEnd = 22.dp,
    bottomEnd = 22.dp,
    bottomStart = 22.dp,
)

/**
 * Custom perforated pass silhouette with smooth semicircular cutouts on both vertical edges
 * aligned with [cutoutFraction] of the card height.
 */
fun TicketCutoutShape(
    cutoutFraction: Float = 0.67f,
    cornerRadius: Dp = 26.dp,
    notchRadius: Dp = 9.dp,
): Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return Outline.Generic(path)

        val r = with(density) { cornerRadius.toPx() }.coerceAtMost(min(width, height) / 3f)
        val n = with(density) { notchRadius.toPx() }.coerceAtMost(height * 0.14f)
        val cy = (height * cutoutFraction).coerceIn(r + n + 4f, height - r - n - 4f)

        path.moveTo(r, 0f)
        path.lineTo(width - r, 0f)
        path.arcTo(Rect(width - 2f * r, 0f, width, 2f * r), 270f, 90f, false)
        path.lineTo(width, cy - n)
        path.arcTo(Rect(width - n, cy - n, width + n, cy + n), 270f, -180f, false)
        path.lineTo(width, height - r)
        path.arcTo(Rect(width - 2f * r, height - 2f * r, width, height), 0f, 90f, false)
        path.lineTo(r, height)
        path.arcTo(Rect(0f, height - 2f * r, 2f * r, height), 90f, 90f, false)
        path.lineTo(0f, cy + n)
        path.arcTo(Rect(-n, cy - n, n, cy + n), 90f, -180f, false)
        path.lineTo(0f, r)
        path.arcTo(Rect(0f, 0f, 2f * r, 2f * r), 180f, 90f, false)
        path.close()

        return Outline.Generic(path)
    }
}

/**
 * Polar scalloped starburst seal used for live academic standing & celebration badges.
 */
fun SoftStarburstShape(
    lobes: Int = 10,
    depthFraction: Float = 0.085f,
): Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return Outline.Generic(path)

        val cx = width / 2f
        val cy = height / 2f
        val baseR = min(width, height) / 2f
        val d = depthFraction.coerceIn(0f, 0.25f)
        val steps = 120

        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseR * (1f - d + d * cos(lobes * theta).toFloat())
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Sculpted calendar-pill silhouette with rounded crown and grounded base for schedule day ribbons.
 */
val CalendarBadgeShape: Shape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomStart = 14.dp,
    bottomEnd = 14.dp,
)

/**
 * Directional timetable block anchored cleanly to a colored time spine on its start edge.
 */
val ScheduleBlockShape: Shape = RoundedCornerShape(
    topStart = 8.dp,
    topEnd = 18.dp,
    bottomEnd = 18.dp,
    bottomStart = 8.dp,
)

/**
 * Material 3 Expressive 4-leaf clover badge with petals rotated 45° into the diagonals.
 */
fun CloverShape(depthFraction: Float = 0.14f): Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = Path()
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return Outline.Generic(path)

        val cx = width / 2f
        val cy = height / 2f
        val baseR = min(width, height) / 2f
        val d = depthFraction.coerceIn(0f, 0.28f)
        val steps = 96

        for (i in 0 until steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseR * (1f - d + d * cos(4.0 * theta + PI).toFloat())
            val x = cx + r * cos(theta).toFloat()
            val y = cy + r * sin(theta).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/** Motion physics from Material 3 Expressive: spatial springs move, effects springs fade. */
object KoMotion {
    val spatial = spring<Float>(dampingRatio = 0.72f, stiffness = 380f)
    val gentle = spring<Float>(dampingRatio = 0.86f, stiffness = 240f)
    val fast = spring<Float>(dampingRatio = 0.9f, stiffness = 900f)
    val color = spring<Color>(dampingRatio = 0.9f, stiffness = 500f)
    val offset = spring<IntOffset>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 260f)
}

/** Press feedback: the surface gives slightly under the finger, then springs back. */
@Composable
fun pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.97f): Float {
    val pressed = interactionSource.collectIsPressedAsState().value
    val scale = animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = KoMotion.fast,
        label = "pressScale",
    )
    return scale.value
}

/** True when the active Material color scheme renders dark surfaces. */
fun ColorScheme.isDarkSurface(): Boolean = surface.luminance() < 0.5f

/**
 * Adaptive hero wash: vibrant Playful Bento Studio cobalt-to-violet gradient in light mode,
 * rich tonal studio depth in dark mode.
 */
fun ColorScheme.heroGradient(): Brush = if (isDarkSurface()) {
    Brush.linearGradient(
        colors = listOf(primaryContainer, lerp(primaryContainer, tertiaryContainer, 0.32f)),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
} else {
    Brush.linearGradient(
        colors = listOf(primary, lerp(primary, Color(0xFF6741D9), 0.34f)),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
}

/** Matching foreground color for text and icons placed on [heroGradient]. */
fun ColorScheme.onHero(): Color = if (isDarkSurface()) onPrimaryContainer else onPrimary

/** Subtle hairline border for dark-mode hero cards to define elevation cleanly. */
fun ColorScheme.heroBorder(): BorderStroke? =
    if (isDarkSurface()) BorderStroke(1.dp, primary.copy(alpha = 0.24f)) else null

/** Clean background wash matching the top app bar for seamless scrolling. */
fun ColorScheme.pageGradient(): Brush = SolidColor(background)

/**
 * Decorative orbits drawn inside a hero card. They are built from the card's own content colour at
 * low alpha, so every palette — and both light and dark — gets a composition that belongs to it.
 */
@Composable
fun HeroOrbits(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onPrimary,
) {
    val stroke = with(LocalDensity.current) { 1.5.dp.toPx() }
    Canvas(modifier = modifier) {
        val short = size.minDimension
        drawCircle(
            color = color.copy(alpha = 0.10f),
            radius = short * 0.62f,
            center = Offset(size.width * 0.94f, size.height * 0.04f),
        )
        drawCircle(
            color = color.copy(alpha = 0.08f),
            radius = short * 0.40f,
            center = Offset(size.width * 0.82f, size.height * 0.92f),
        )
        drawCircle(
            color = color.copy(alpha = 0.22f),
            radius = short * 0.26f,
            center = Offset(size.width * 0.88f, size.height * 0.28f),
            style = Stroke(width = stroke),
        )
    }
}

/**
 * Subtle studio dot-matrix texture drawn behind playful bento illustrations and hero tiles.
 */
@Composable
fun BentoDotBackdrop(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    spacing: Dp = 18.dp,
    dotRadius: Dp = 1.6.dp,
) {
    Canvas(modifier = modifier) {
        val step = spacing.toPx().coerceAtLeast(8f)
        val radius = dotRadius.toPx()
        var y = step * 0.5f
        while (y < size.height) {
            var x = step * 0.5f
            while (x < size.width) {
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset(x, y),
                )
                x += step
            }
            y += step
        }
    }
}

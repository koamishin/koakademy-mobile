package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.server.parseHexColorToHsl
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.bricolage_grotesque_bold
import myapplication.sharedui.generated.resources.bricolage_grotesque_extrabold
import myapplication.sharedui.generated.resources.bricolage_grotesque_semibold
import myapplication.sharedui.generated.resources.plus_jakarta_sans_bold
import myapplication.sharedui.generated.resources.plus_jakarta_sans_medium
import myapplication.sharedui.generated.resources.plus_jakarta_sans_regular
import myapplication.sharedui.generated.resources.plus_jakarta_sans_semibold
import org.jetbrains.compose.resources.Font

/**
 * KoAkademy's Material 3 Expressive theme.
 *
 * Every [AppTheme] is a seed palette: its primary, secondary, tertiary and neutral hues are
 * rendered as tonal ramps and assigned to the full Material colour-role set. On top of the colour
 * scheme sit a two-family type scale (Bricolage Grotesque for display and titles, Plus Jakarta Sans
 * for text and labels) and a shape scale built around generous, continuous corners.
 */
private class TonalFamily(private val hue: Float, private val saturation: Float) {

    /** Material's tones run 0 (black) to 100 (white); HSL lightness matches closely for ramps. */
    fun at(tone: Int): Color = Color.hsl(
        hue = ((hue % 360f) + 360f) % 360f,
        saturation = saturation.coerceIn(0f, 1f),
        lightness = (tone / 100f).coerceIn(0f, 1f),
    )
}

private data class Seed(
    val primaryHue: Float,
    val primarySaturation: Float,
    val secondaryHue: Float,
    val secondarySaturation: Float,
    val tertiaryHue: Float,
    val tertiarySaturation: Float,
    val neutralHue: Float,
    val neutralSaturation: Float = 0.05f,
    val neutralVariantSaturation: Float = 0.12f,
)

private fun seedFor(theme: AppTheme): Seed = when (theme) {
    AppTheme.Material -> Seed(
        primaryHue = 262f,
        primarySaturation = 0.56f,
        secondaryHue = 286f,
        secondarySaturation = 0.30f,
        tertiaryHue = 190f,
        tertiarySaturation = 0.44f,
        neutralHue = 262f,
    )

    AppTheme.KoAkademy -> Seed(
        primaryHue = 16f,
        primarySaturation = 0.70f,
        secondaryHue = 30f,
        secondarySaturation = 0.38f,
        tertiaryHue = 88f,
        tertiarySaturation = 0.34f,
        neutralHue = 30f,
        neutralSaturation = 0.06f,
    )

    AppTheme.Ocean -> Seed(
        primaryHue = 208f,
        primarySaturation = 0.64f,
        secondaryHue = 184f,
        secondarySaturation = 0.34f,
        tertiaryHue = 268f,
        tertiarySaturation = 0.40f,
        neutralHue = 212f,
    )

    AppTheme.Forest -> Seed(
        primaryHue = 152f,
        primarySaturation = 0.52f,
        secondaryHue = 172f,
        secondarySaturation = 0.30f,
        tertiaryHue = 92f,
        tertiarySaturation = 0.38f,
        neutralHue = 150f,
    )

    AppTheme.Sunset -> Seed(
        primaryHue = 22f,
        primarySaturation = 0.70f,
        secondaryHue = 348f,
        secondarySaturation = 0.42f,
        tertiaryHue = 45f,
        tertiarySaturation = 0.52f,
        neutralHue = 24f,
    )

    AppTheme.Dynamic -> Seed(
        primaryHue = 262f,
        primarySaturation = 0.56f,
        secondaryHue = 286f,
        secondarySaturation = 0.30f,
        tertiaryHue = 190f,
        tertiarySaturation = 0.44f,
        neutralHue = 262f,
    )
}

private fun lightScheme(seed: Seed): ColorScheme {
    val primary = TonalFamily(seed.primaryHue, seed.primarySaturation)
    val secondary = TonalFamily(seed.secondaryHue, seed.secondarySaturation)
    val tertiary = TonalFamily(seed.tertiaryHue, seed.tertiarySaturation)
    val neutral = TonalFamily(seed.neutralHue, seed.neutralSaturation)
    val neutralVariant = TonalFamily(seed.neutralHue, seed.neutralVariantSaturation)
    val error = TonalFamily(8f, 0.68f)

    val primaryTone = if (seed.primaryHue in 60f..175f) 30 else 38
    val tertiaryTone = if (seed.tertiaryHue in 40f..175f) 30 else 36

    return lightColorScheme(
        primary = primary.at(primaryTone),
        onPrimary = primary.at(100),
        primaryContainer = primary.at(88),
        onPrimaryContainer = primary.at(12),
        inversePrimary = primary.at(80),
        secondary = secondary.at(38),
        onSecondary = secondary.at(100),
        secondaryContainer = secondary.at(90),
        onSecondaryContainer = secondary.at(12),
        tertiary = tertiary.at(tertiaryTone),
        onTertiary = tertiary.at(100),
        tertiaryContainer = tertiary.at(88),
        onTertiaryContainer = tertiary.at(12),
        background = neutral.at(98),
        onBackground = neutral.at(10),
        surface = neutral.at(98),
        onSurface = neutral.at(10),
        surfaceVariant = neutralVariant.at(90),
        onSurfaceVariant = neutralVariant.at(32),
        surfaceTint = primary.at(primaryTone),
        inverseSurface = neutral.at(20),
        inverseOnSurface = neutral.at(95),
        error = error.at(40),
        onError = error.at(100),
        errorContainer = error.at(90),
        onErrorContainer = error.at(10),
        outline = neutralVariant.at(52),
        outlineVariant = neutralVariant.at(82),
        scrim = Color.Black,
        surfaceBright = neutral.at(98),
        surfaceDim = neutral.at(86),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = neutral.at(96),
        surfaceContainer = neutral.at(94),
        surfaceContainerHigh = neutral.at(92),
        surfaceContainerHighest = neutral.at(89),
    )
}

private fun darkScheme(seed: Seed): ColorScheme {
    val primary = TonalFamily(seed.primaryHue, seed.primarySaturation)
    val secondary = TonalFamily(seed.secondaryHue, seed.secondarySaturation)
    val tertiary = TonalFamily(seed.tertiaryHue, seed.tertiarySaturation)
    val neutral = TonalFamily(seed.neutralHue, seed.neutralSaturation)
    val neutralVariant = TonalFamily(seed.neutralHue, seed.neutralVariantSaturation)
    val error = TonalFamily(8f, 0.68f)

    return darkColorScheme(
        primary = primary.at(80),
        onPrimary = primary.at(20),
        primaryContainer = primary.at(32),
        onPrimaryContainer = primary.at(92),
        inversePrimary = primary.at(40),
        secondary = secondary.at(82),
        onSecondary = secondary.at(20),
        secondaryContainer = secondary.at(32),
        onSecondaryContainer = secondary.at(92),
        tertiary = tertiary.at(82),
        onTertiary = tertiary.at(20),
        tertiaryContainer = tertiary.at(32),
        onTertiaryContainer = tertiary.at(92),
        background = neutral.at(6),
        onBackground = neutral.at(92),
        surface = neutral.at(6),
        onSurface = neutral.at(92),
        surfaceVariant = neutralVariant.at(30),
        onSurfaceVariant = neutralVariant.at(82),
        surfaceTint = primary.at(80),
        inverseSurface = neutral.at(90),
        inverseOnSurface = neutral.at(20),
        error = error.at(80),
        onError = error.at(20),
        errorContainer = error.at(32),
        onErrorContainer = error.at(92),
        outline = neutralVariant.at(60),
        outlineVariant = neutralVariant.at(30),
        scrim = Color.Black,
        surfaceBright = neutral.at(24),
        surfaceDim = neutral.at(6),
        surfaceContainerLowest = neutral.at(4),
        surfaceContainerLow = neutral.at(10),
        surfaceContainer = neutral.at(13),
        surfaceContainerHigh = neutral.at(17),
        surfaceContainerHighest = neutral.at(22),
    )
}

private fun dynamicSchoolSeed(brandHex: String?): Seed {
    val (hue, sat) = brandHex?.let(::parseHexColorToHsl) ?: return seedFor(AppTheme.KoAkademy)
    val clampedSat = sat.coerceIn(0.32f, 0.78f)
    return Seed(
        primaryHue = hue,
        primarySaturation = clampedSat,
        secondaryHue = (hue + 24f) % 360f,
        secondarySaturation = (clampedSat * 0.56f).coerceIn(0.20f, 0.45f),
        tertiaryHue = (hue + 72f) % 360f,
        tertiarySaturation = (clampedSat * 0.52f).coerceIn(0.24f, 0.48f),
        neutralHue = hue,
        neutralSaturation = 0.06f,
    )
}

/** Full colour roles of a theme, for the larger palette cards in appearance settings. */
fun themePalette(theme: AppTheme, schoolBrandHex: String? = null): List<Color> {
    val seed = if (theme == AppTheme.KoAkademy && schoolBrandHex != null) {
        dynamicSchoolSeed(schoolBrandHex)
    } else {
        seedFor(theme)
    }
    return listOf(
        TonalFamily(seed.primaryHue, seed.primarySaturation).at(40),
        TonalFamily(seed.primaryHue, seed.primarySaturation).at(88),
        TonalFamily(seed.secondaryHue, seed.secondarySaturation).at(40),
        TonalFamily(seed.tertiaryHue, seed.tertiarySaturation).at(40),
        TonalFamily(seed.neutralHue, seed.neutralSaturation).at(12),
    )
}

/** Display face for headlines, figures and titles. */
@Composable
private fun displayFamily(): FontFamily = FontFamily(
    Font(Res.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold),
    Font(Res.font.bricolage_grotesque_bold, FontWeight.Bold),
    Font(Res.font.bricolage_grotesque_semibold, FontWeight.SemiBold),
)

/** Text face for body copy, labels and controls. */
@Composable
private fun textFamily(): FontFamily = FontFamily(
    Font(Res.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(Res.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(Res.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(Res.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

/**
 * Expressive type scale: tighter, heavier display styles for editorial moments, and a calm text
 * scale for reading. Figures use the display face so key numbers can carry a screen.
 */
@Composable
private fun koakademyTypography(): Typography {
    val display = displayFamily()
    val text = textFamily()

    fun displayStyle(
        size: Int,
        lineHeight: Int,
        weight: FontWeight = FontWeight.Bold,
        tracking: Float = -0.5f,
    ) = TextStyle(
        fontFamily = display,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = tracking.sp,
    )

    fun textStyle(
        size: Int,
        lineHeight: Int,
        weight: FontWeight = FontWeight.Normal,
        tracking: Float = 0.1f,
    ) = TextStyle(
        fontFamily = text,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = tracking.sp,
    )

    return Typography(
        displayLarge = displayStyle(64, 66, FontWeight.ExtraBold, -2.2f),
        displayMedium = displayStyle(52, 56, FontWeight.ExtraBold, -1.6f),
        displaySmall = displayStyle(42, 46, FontWeight.Bold, -1.1f),
        headlineLarge = displayStyle(34, 38, FontWeight.Bold, -0.9f),
        headlineMedium = displayStyle(28, 33, FontWeight.Bold, -0.6f),
        headlineSmall = displayStyle(24, 29, FontWeight.SemiBold, -0.4f),
        titleLarge = displayStyle(20, 26, FontWeight.SemiBold, -0.2f),
        titleMedium = textStyle(16, 22, FontWeight.SemiBold, 0f),
        titleSmall = textStyle(14, 20, FontWeight.SemiBold, 0.1f),
        bodyLarge = textStyle(16, 24),
        bodyMedium = textStyle(14, 21),
        bodySmall = textStyle(12, 17),
        labelLarge = textStyle(14, 18, FontWeight.SemiBold, 0.2f),
        labelMedium = textStyle(12, 16, FontWeight.SemiBold, 0.4f),
        labelSmall = textStyle(11, 14, FontWeight.Medium, 0.5f),
    )
}

/** Generous corner scale; the expressive shapes themselves live in Expressive.kt. */
private val KoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun AppTheme(
    theme: AppTheme = AppTheme.KoAkademy,
    darkTheme: Boolean = isSystemInDarkTheme(),
    schoolBrandHex: String? = null,
    content: @Composable () -> Unit,
) {
    val dynamicScheme = if (theme == AppTheme.Dynamic) {
        platformDynamicColorScheme(darkTheme)
    } else {
        null
    }
    val colorScheme = dynamicScheme ?: remember(theme, darkTheme, schoolBrandHex) {
        val seed = if (theme == AppTheme.KoAkademy && schoolBrandHex != null) {
            dynamicSchoolSeed(schoolBrandHex)
        } else {
            seedFor(theme)
        }
        if (darkTheme) darkScheme(seed) else lightScheme(seed)
    }
    val typography = koakademyTypography()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = KoShapes,
        content = content,
    )
}

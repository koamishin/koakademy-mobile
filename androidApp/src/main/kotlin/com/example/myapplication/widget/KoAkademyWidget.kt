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
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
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

/**
 * Universal role-adaptive `${brandAppName} · Today` widget crafted in Material 3 Expressive style:
 * - `2×2` Compact: Iconic Pixel-style Scalloped Cookie Badge / Circular Gauge + next class
 * - `4×2` Wide: Asymmetric Bento hero card + live circular ring or scallop badge + 3 elevated KPI tiles
 * - `4×3` Tall: Adds crisp elevated preview cards (deadlines / ungraded sections / approvals)
 */
class KoAkademyWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_COMPACT = DpSize(120.dp, 110.dp)
        private val SIZE_WIDE = DpSize(250.dp, 110.dp)
        private val SIZE_TALL = DpSize(250.dp, 190.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SIZE_COMPACT, SIZE_WIDE, SIZE_TALL),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val model = remember(bundle) {
                WidgetSnapshotProjector.projectToday(bundle.snapshot)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }
            val heroBadgeBitmap: Bitmap? = remember(model, palette) {
                val heroProgress = model.progressFraction
                if (!model.isSignedOut && !model.isSyncPending && model.heroStatValue.isNotBlank()) {
                    if (heroProgress != null) {
                        WidgetVisuals.renderCircularGaugeBitmap(
                            fraction = heroProgress,
                            centerValue = model.heroStatValue,
                            centerUnit = model.heroStatUnit,
                            activeColor = palette.primary,
                            trackColor = palette.surface,
                            textColor = palette.onPrimaryContainer,
                            subTextColor = palette.primary,
                            sizePx = 128,
                        )
                    } else {
                        WidgetVisuals.renderExpressiveScallopBadge(
                            value = model.heroStatValue,
                            unit = model.heroStatUnit,
                            fillColor = palette.primary,
                            accentColor = palette.tertiary,
                            textColor = palette.onPrimary,
                            sizePx = 128,
                        )
                    }
                } else {
                    null
                }
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                TodayWidgetContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    heroBadgeBitmap = heroBadgeBitmap,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun TodayWidgetContent(
    model: TodayWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    heroBadgeBitmap: Bitmap?,
    context: Context,
) {
    val size = LocalSize.current
    val isCompact = size.width < 200.dp
    val isTall = size.height >= 175.dp
    val colors = GlanceTheme.colors
    val rootClick = model.primaryActionTarget?.let { widgetDeepLinkAction(context, it) }
        ?: openAppAction(context)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .clickable(rootClick)
            .padding(if (isCompact) 12.dp else 14.dp),
    ) {
        if (isCompact) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                if (heroBadgeBitmap != null) {
                    Image(
                        provider = ImageProvider(heroBadgeBitmap),
                        contentDescription = model.heroStatValue,
                        modifier = GlanceModifier.size(48.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(GlanceModifier.width(8.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = model.headerTitle,
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = model.badgeLabel,
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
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
            return@Column
        }

        WidgetHeaderBar(
            title = model.headerTitle,
            subtitle = model.headerSubtitle,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = model.badgeLabel,
            badgeTone = model.badgeTone,
            showRefresh = !model.isSignedOut,
        )

        Spacer(GlanceModifier.height(10.dp))

        // Asymmetric Material 3 Expressive Bento Hero Card
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(22.dp)
                .background(colors.primaryContainer)
                .clickable(rootClick)
                .padding(horizontal = 13.dp, vertical = 11.dp),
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
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                )
            }
            if (heroBadgeBitmap != null) {
                Spacer(GlanceModifier.width(10.dp))
                Image(
                    provider = ImageProvider(heroBadgeBitmap),
                    contentDescription = "${model.heroStatValue} ${model.heroStatUnit}",
                    modifier = GlanceModifier.size(56.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        if (model.metrics.isNotEmpty()) {
            Spacer(GlanceModifier.height(9.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                model.metrics.take(3).forEachIndexed { idx, metric ->
                    if (idx > 0) Spacer(GlanceModifier.width(7.dp))
                    WidgetMetricTile(
                        metric = metric,
                        context = context,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                }
            }
        }

        if (isTall && model.previewRows.isNotEmpty()) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(top = 9.dp),
            ) {
                model.previewRows.take(2).forEachIndexed { idx, row ->
                    if (idx > 0) Spacer(GlanceModifier.height(6.dp))
                    WidgetListRowCard(
                        row = row,
                        context = context,
                        palette = palette,
                    )
                }
            }
        }

        Spacer(GlanceModifier.defaultWeight())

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
            if (model.isPrivacyLocked) {
                WidgetVectorIcon(
                    iconKey = "lock",
                    tint = colors.primary,
                    size = 12.dp,
                )
                Spacer(GlanceModifier.width(4.dp))
                Text(
                    text = "Privacy lock",
                    style = TextStyle(
                        color = colors.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }
}

class KoAkademyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KoAkademyWidget()
}

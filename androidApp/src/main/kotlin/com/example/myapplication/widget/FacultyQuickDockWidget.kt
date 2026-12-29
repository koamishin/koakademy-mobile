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
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.ui.theme.KoWidgetPalette
import kotlin.math.roundToInt

/**
 * Faculty-exclusive Material 3 Expressive Teaching Dock & ID Pass widget:
 * - `4×1` compact dock: multi-tonal 4-tile Material vector dock (`Today`, `Grading`, `Classes`, `Faculty ID`)
 * - `4×2` expanded card: adds Faculty ID banner + Circular Grading Ring beside a segmented term progress bar
 */
class FacultyQuickDockWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_DOCK = DpSize(250.dp, 56.dp)
        private val SIZE_CARD = DpSize(250.dp, 130.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SIZE_DOCK, SIZE_CARD))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val model = remember(bundle) {
                WidgetSnapshotProjector.projectFacultyQuickDock(bundle.snapshot)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }
            val ringBitmap: Bitmap? = remember(model, palette) {
                val pct = (model.gradedProgressFraction * 100f).roundToInt().coerceIn(0, 100)
                if (!model.isUnavailableForRole && !model.isSyncPending) {
                    WidgetVisuals.renderCircularGaugeBitmap(
                        fraction = model.gradedProgressFraction,
                        centerValue = "$pct%",
                        centerUnit = "GRADED",
                        activeColor = if (pct >= 100) palette.tertiary else palette.primary,
                        trackColor = palette.surface,
                        textColor = palette.onPrimaryContainer,
                        subTextColor = palette.primary,
                        sizePx = 120,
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
                FacultyQuickDockContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    ringBitmap = ringBitmap,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun FacultyQuickDockContent(
    model: FacultyQuickDockModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    ringBitmap: Bitmap?,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Faculty account required",
            subtitle = "Sign in with a faculty account to use Teaching Dock.",
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Open app to sync sections",
            subtitle = "Your teaching shortcuts and grading progress will load after sync.",
            context = context,
        )
        return
    }

    val colors = GlanceTheme.colors
    val isExpanded = LocalSize.current.height >= 115.dp
    val facultyData = bundle.snapshot.facultyData
    val termProgressBmp: Bitmap? = remember(facultyData, palette) {
        val totalWeeks = facultyData?.termWeeks?.takeIf { it > 0 }
        val currentWeek = facultyData?.termWeek?.takeIf { it > 0 }
        if (totalWeeks != null && currentWeek != null) {
            WidgetVisuals.renderSteppedProgressPills(
                completed = currentWeek,
                total = totalWeeks,
                activeColor = palette.primary,
                trackColor = palette.surface,
                widthPx = 240,
                heightPx = 10,
            )
        } else {
            null
        }
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(if (isExpanded) 12.dp else 9.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        if (isExpanded) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(22.dp)
                    .background(colors.primaryContainer)
                    .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.FacultyGrading))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                if (ringBitmap != null) {
                    Image(
                        provider = ImageProvider(ringBitmap),
                        contentDescription = model.gradedProgressLabel,
                        modifier = GlanceModifier.size(52.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(GlanceModifier.width(10.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        Text(
                            text = model.idHolderName,
                            style = TextStyle(
                                color = colors.onPrimaryContainer,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight(),
                        )
                        Spacer(GlanceModifier.width(6.dp))
                        WidgetTonePill(
                            text = if (model.isPrivacyLocked) "ID Locked" else "Faculty ID",
                            tone = if (model.isPrivacyLocked) WidgetTone.Neutral else WidgetTone.Success,
                        )
                    }
                    Spacer(GlanceModifier.height(1.dp))
                    Text(
                        text = buildString {
                            append(model.idNumber)
                            if (model.departmentLabel.isNotBlank()) {
                                append(" · ")
                                append(model.departmentLabel)
                            }
                        },
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(model.gradedProgressLabel)
                            if (facultyData != null && facultyData.termWeeks > 0) {
                                append(" · Wk ${facultyData.termWeek}/${facultyData.termWeeks}")
                            }
                        },
                        style = TextStyle(
                            color = colors.onPrimaryContainer,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(5.dp))
                    if (termProgressBmp != null) {
                        Image(
                            provider = ImageProvider(termProgressBmp),
                            contentDescription = "Term progress",
                            modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                            contentScale = ContentScale.FillBounds,
                        )
                    } else {
                        WidgetExpressiveProgressBar(
                            fraction = model.gradedProgressFraction,
                            palette = palette,
                            useTertiaryColor = model.gradedProgressFraction >= 0.99f,
                            height = 6.dp,
                        )
                    }
                }
            }

            Spacer(GlanceModifier.height(8.dp))
        }

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            // Re-order visually so Grading (index 1 in model) gets vibrant hero styling when urgent, or preserve clean multi-tonal progression
            model.actions.forEachIndexed { idx, chip ->
                if (idx > 0) Spacer(GlanceModifier.width(7.dp))
                val visualSlot = when (chip.id) {
                    "fq_grading" -> 0
                    "fq_today" -> 1
                    "fq_classes" -> 2
                    else -> 3
                }
                WidgetActionTile(
                    chip = chip,
                    context = context,
                    tileIndex = visualSlot,
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
        }
    }
}

class FacultyQuickDockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FacultyQuickDockWidget()
}

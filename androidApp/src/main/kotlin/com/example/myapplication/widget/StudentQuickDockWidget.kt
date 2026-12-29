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
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.myapplication.portal.PushDeepLinkTarget

/**
 * Student-exclusive Material 3 Expressive Study Dock & Digital Campus ID widget:
 * - `4×1` compact dock: Google Keep–style multi-tonal 4-tile icon dock with real Material vectors
 * - `4×2` expanded pass: Google Wallet–inspired Digital Campus ID card with deep primary header,
 *   high-contrast scannable Code-128B barcode card, and expressive dock strip below
 */
class StudentQuickDockWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_DOCK = DpSize(250.dp, 56.dp)
        private val SIZE_PASS = DpSize(250.dp, 130.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SIZE_DOCK, SIZE_PASS))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val model = remember(bundle) {
                WidgetSnapshotProjector.projectStudentQuickDock(bundle.snapshot)
            }
            val barcodeBitmap: Bitmap? = remember(model.idNumber, model.isPrivacyLocked, model.isUnavailableForRole, model.isSyncPending) {
                if (!model.isPrivacyLocked && !model.isUnavailableForRole && !model.isSyncPending) {
                    renderCode128BarcodeBitmap(model.idNumber)
                } else {
                    null
                }
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                StudentQuickDockContent(
                    model = model,
                    barcodeBitmap = barcodeBitmap,
                    bundle = bundle,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun StudentQuickDockContent(
    model: StudentQuickDockModel,
    barcodeBitmap: Bitmap?,
    bundle: WidgetContextBundle,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Student account required",
            subtitle = "Sign in with a student account to use Study Dock & Campus ID.",
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Open app to sync ID",
            subtitle = "Your Digital Campus ID and quick study dock will load after sync.",
            context = context,
        )
        return
    }

    val colors = GlanceTheme.colors
    val isExpanded = LocalSize.current.height >= 115.dp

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
            // Google Wallet–inspired Campus ID Header Strip
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(18.dp)
                    .background(colors.primary)
                    .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.OpenCampusId))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                WidgetVectorIcon(
                    iconKey = "campus_id",
                    tint = colors.onPrimary,
                    size = 20.dp,
                )
                Spacer(GlanceModifier.width(9.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = model.idHolderName,
                        style = TextStyle(
                            color = colors.onPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = "${model.idNumber} · ${model.idMeta}",
                        style = TextStyle(
                            color = colors.onPrimary,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.width(6.dp))
                WidgetTonePill(text = model.idBadge, tone = WidgetTone.Success)
            }

            Spacer(GlanceModifier.height(7.dp))

            if (model.isPrivacyLocked || barcodeBitmap == null) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .cornerRadius(16.dp)
                        .background(colors.surface)
                        .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.OpenCampusId))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                ) {
                    WidgetVectorIcon(
                        iconKey = "lock",
                        tint = colors.primary,
                        size = 15.dp,
                    )
                    Spacer(GlanceModifier.width(6.dp))
                    Text(
                        text = "Barcode hidden · Tap to unlock Campus ID",
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                }
            } else {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .cornerRadius(16.dp)
                        .background(colors.surface)
                        .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.OpenCampusId))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(barcodeBitmap),
                        contentDescription = "Digital Campus ID Barcode",
                        modifier = GlanceModifier.fillMaxSize().cornerRadius(8.dp),
                        contentScale = ContentScale.FillBounds,
                    )
                }
            }

            Spacer(GlanceModifier.height(8.dp))
        }

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            model.actions.forEachIndexed { idx, chip ->
                if (idx > 0) Spacer(GlanceModifier.width(7.dp))
                WidgetActionTile(
                    chip = chip,
                    context = context,
                    tileIndex = idx,
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
        }
    }
}

class StudentQuickDockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudentQuickDockWidget()
}

package com.example.myapplication.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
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

/**
 * Admin/Staff-exclusive Material 3 Expressive Quick Dock & Gate Scanner Launchpad widget:
 * - `4×1` compact strip: multi-tonal permitted tool tiles with crisp Material vector icons
 * - `4×2` expanded card: adds Staff Identity banner + expressive Gate Scanner launch card
 */
class AdminQuickDockWidget : GlanceAppWidget() {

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
                WidgetSnapshotProjector.projectAdminQuickDock(bundle.snapshot)
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                AdminQuickDockContent(
                    model = model,
                    bundle = bundle,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun AdminQuickDockContent(
    model: AdminQuickDockModel,
    bundle: WidgetContextBundle,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Staff account required",
            subtitle = "Sign in with a campus staff account to use Staff Dock.",
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Open app to sync staff tools",
            subtitle = "Your permitted shortcuts and Gate Scanner will load after sync.",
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
            if (model.canUseGateScanner) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(22.dp)
                        .background(colors.primaryContainer)
                        .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.AdminTool("gate_scanner")))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(40.dp)
                            .cornerRadius(14.dp)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        WidgetVectorIcon(
                            iconKey = "scanner",
                            tint = colors.onPrimary,
                            size = 20.dp,
                        )
                    }
                    Spacer(GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Vertical.CenterVertically,
                        ) {
                            Text(
                                text = "Gate Scanner",
                                style = TextStyle(
                                    color = colors.onPrimaryContainer,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                            Spacer(GlanceModifier.width(6.dp))
                            WidgetTonePill(text = model.gateScansTodayLabel, tone = WidgetTone.Success)
                        }
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = "${model.staffName} · ${model.offlineRosterLabel}",
                            style = TextStyle(
                                color = colors.onPrimaryContainer,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            } else {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(22.dp)
                        .background(colors.secondaryContainer)
                        .clickable(widgetDeepLinkAction(context, PushDeepLinkTarget.OpenCampusId))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(38.dp)
                            .cornerRadius(13.dp)
                            .background(colors.secondary),
                        contentAlignment = Alignment.Center,
                    ) {
                        WidgetVectorIcon(
                            iconKey = "campus_id",
                            tint = colors.onSecondary,
                            size = 19.dp,
                        )
                    }
                    Spacer(GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = model.staffName,
                            style = TextStyle(
                                color = colors.onSecondaryContainer,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(1.dp))
                        Text(
                            text = "${model.staffId} · ${model.staffOffice}",
                            style = TextStyle(
                                color = colors.onSecondaryContainer,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(GlanceModifier.width(6.dp))
                    WidgetTonePill(
                        text = if (model.isPrivacyLocked) "ID Locked" else model.deskTitle,
                        tone = if (model.isPrivacyLocked) WidgetTone.Neutral else WidgetTone.Primary,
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

class AdminQuickDockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AdminQuickDockWidget()
}

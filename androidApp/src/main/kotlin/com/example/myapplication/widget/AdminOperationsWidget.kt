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
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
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

private val KEY_ADMIN_TAB = stringPreferencesKey("admin_ops_tab")
private val PARAM_ADMIN_TAB = ActionParameters.Key<String>("tab")

/**
 * Admin/Staff-exclusive Material 3 Expressive Operations widget:
 * permission-gated Circular Collection Rate Gauge or Scalloped Queue/Scan Badge, elevated Bento
 * KPI tiles, Material 3 Segmented Pill Bar (`Queue` | `Campus` | `Alerts`), and vector cards.
 */
class AdminOperationsWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_MEDIUM = DpSize(250.dp, 130.dp)
        private val SIZE_LARGE = DpSize(250.dp, 220.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SIZE_MEDIUM, SIZE_LARGE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }
            val activeTab = AdminOpsTab.fromKey(prefs[KEY_ADMIN_TAB])
            val model = remember(bundle, activeTab) {
                WidgetSnapshotProjector.projectAdminOperations(
                    input = bundle.snapshot,
                    tab = activeTab,
                )
            }
            val heroGauge = model.heroGaugeFraction
            val heroGraphic: Bitmap? = if (!model.isUnavailableForRole && !model.isSyncPending && model.heroStatValue.isNotBlank()) {
                if (heroGauge != null) {
                    WidgetVisuals.renderCircularGaugeBitmap(
                        fraction = heroGauge,
                        centerValue = model.heroStatValue,
                        centerUnit = model.heroStatUnit,
                        activeColor = palette.tertiary,
                        trackColor = palette.surface,
                        textColor = palette.onPrimaryContainer,
                        subTextColor = palette.primary,
                        sizePx = 124,
                    )
                } else {
                    WidgetVisuals.renderExpressiveScallopBadge(
                        value = model.heroStatValue,
                        unit = model.heroStatUnit,
                        fillColor = palette.primary,
                        accentColor = palette.tertiary,
                        textColor = palette.onPrimary,
                        sizePx = 124,
                    )
                }
            } else {
                null
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                AdminOperationsContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    heroGraphic = heroGraphic,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun AdminOperationsContent(
    model: AdminOperationsWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    heroGraphic: Bitmap?,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Staff account required",
            subtitle = "Sign in with an authorized campus staff account to view Staff Ops.",
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Open app to sync campus ops",
            subtitle = "Permitted queues and campus metrics will load after sync.",
            context = context,
        )
        return
    }

    val colors = GlanceTheme.colors
    val isTall = LocalSize.current.height >= 195.dp
    val termShort = bundle.snapshot.adminData?.termContext?.semesterLabel?.takeIf { it.isNotBlank() }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(13.dp),
    ) {
        WidgetExpressiveHeaderBar(
            title = model.deskTitle,
            subtitle = model.headerTitle,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            secondaryPillLabel = if (isTall) termShort else null,
            secondaryPillTone = WidgetTone.Neutral,
            badgeLabel = model.statusBadge,
            badgeTone = model.statusTone,
        )

        if (model.metrics.isNotEmpty() || heroGraphic != null) {
            Spacer(GlanceModifier.height(9.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                if (heroGraphic != null) {
                    Box(
                        modifier = GlanceModifier
                            .cornerRadius(22.dp)
                            .background(colors.primaryContainer)
                            .padding(7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            provider = ImageProvider(heroGraphic),
                            contentDescription = "${model.heroStatValue} ${model.heroStatUnit}",
                            modifier = GlanceModifier.size(54.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Spacer(GlanceModifier.width(8.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        model.metrics.take(2).forEachIndexed { idx, metric ->
                            if (idx > 0) Spacer(GlanceModifier.width(7.dp))
                            WidgetMetricTile(
                                metric = metric,
                                context = context,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                        }
                    }
                }
            }
        }

        Spacer(GlanceModifier.height(9.dp))

        WidgetSegmentedTabBar(
            tabs = AdminOpsTab.entries.map { tab ->
                tab.label to actionRunCallback<SelectAdminOpsTabAction>(
                    actionParametersOf(PARAM_ADMIN_TAB to tab.key),
                )
            },
            selectedIndex = AdminOpsTab.entries.indexOf(model.activeTab).coerceAtLeast(0),
        )

        Spacer(GlanceModifier.height(7.dp))

        if (model.rows.isEmpty()) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .cornerRadius(18.dp)
                    .background(colors.surface)
                    .padding(14.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            ) {
                Text(
                    text = model.emptyTitle,
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = model.emptySubtitle,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 2,
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                items(model.rows) { row ->
                    Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
                        WidgetListRowCard(
                            row = row,
                            context = context,
                            palette = palette,
                        )
                    }
                }
            }
        }
    }
}

class SelectAdminOpsTabAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val tabKey = parameters[PARAM_ADMIN_TAB] ?: AdminOpsTab.Queue.key
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[KEY_ADMIN_TAB] = tabKey
        }
        AdminOperationsWidget().update(context, glanceId)
    }
}

class AdminOperationsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AdminOperationsWidget()
}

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
import androidx.glance.LocalGlanceId
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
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
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.ui.theme.KoWidgetPalette

private val KEY_ADMIN_SUMMARY_STYLE = stringPreferencesKey(PREF_KEY_ADMIN_SUMMARY_STYLE)

/**
 * Admin/Staff-exclusive Material 3 Expressive Campus Summary widget:
 * - Supports 3 per-widget configurable styles: `ExecutivePulse`, `EnrollmentFocus`, `TuitionLedger`
 * - Strictly permission-gated (`canViewEnrollment`, `canViewFinance`, `canViewSysOps`,
 *   `canViewRooms`, `canGateScan`) and privacy-locked (`isPrivacyLocked`)
 */
class AdminCampusSummaryWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_COMPACT = DpSize(140.dp, 110.dp)
        private val SIZE_WIDE = DpSize(250.dp, 110.dp)
        private val SIZE_TALL = DpSize(250.dp, 200.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(SIZE_COMPACT, SIZE_WIDE, SIZE_TALL))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val style = AdminCampusSummaryStyle.fromKey(prefs[KEY_ADMIN_SUMMARY_STYLE])
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }
            val model = remember(bundle, style) {
                ExpressiveWidgetProjector.projectAdminCampusSummary(
                    input = bundle.snapshot,
                    style = style,
                )
            }
            val glanceId = LocalGlanceId.current
            val tuneAction = remember(glanceId) {
                widgetStyleConfigureAction(context, glanceId)
            }

            val heroGraphic: Bitmap? = remember(model, palette) {
                if (model.isUnavailableForRole || model.isSyncPending) {
                    null
                } else {
                    buildAdminHeroGraphic(model, palette)
                }
            }

            KoGlanceTheme(
                appTheme = bundle.appTheme,
                themePreference = bundle.themePreference,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                AdminCampusSummaryContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    heroGraphic = heroGraphic,
                    tuneAction = tuneAction,
                    context = context,
                )
            }
        }
    }
}

private fun buildAdminHeroGraphic(
    model: AdminCampusSummaryWidgetModel,
    palette: KoWidgetPalette,
): Bitmap {
    val pct = model.collectionRatePercent
    val enrolled = model.enrolledDisplay
    val gateScans = model.gateScansTodayDisplay
    val onlineUsers = model.onlineUsersDisplay
    return when {
        model.style == AdminCampusSummaryStyle.TuitionLedger && model.canViewFinance && model.isPrivacyLocked -> {
            WidgetVisuals.renderExpressiveScallopBadge(
                value = "LOCK",
                unit = "FINANCE",
                fillColor = palette.surfaceVariant,
                accentColor = palette.outline,
                textColor = palette.onSurfaceVariant,
                sizePx = 122,
            )
        }
        model.style != AdminCampusSummaryStyle.EnrollmentFocus && model.canViewFinance && !model.isPrivacyLocked && pct != null -> {
            WidgetVisuals.renderCircularGaugeBitmap(
                fraction = (pct / 100f).coerceIn(0f, 1f),
                centerValue = "$pct%",
                centerUnit = "PAID",
                activeColor = palette.tertiary,
                trackColor = palette.surface,
                textColor = palette.onPrimaryContainer,
                subTextColor = palette.primary,
                sizePx = 124,
            )
        }
        model.canViewEnrollment && enrolled != null -> {
            WidgetVisuals.renderExpressiveScallopBadge(
                value = compactHeroCount(enrolled),
                unit = "ENROLLED",
                fillColor = palette.primary,
                accentColor = palette.tertiary,
                textColor = palette.onPrimary,
                sizePx = 122,
            )
        }
        model.canGateScan && gateScans != null -> {
            WidgetVisuals.renderExpressiveScallopBadge(
                value = compactHeroCount(gateScans),
                unit = "SCANS",
                fillColor = palette.primary,
                accentColor = palette.secondary,
                textColor = palette.onPrimary,
                sizePx = 122,
            )
        }
        model.canViewSysOps && onlineUsers != null -> {
            WidgetVisuals.renderExpressiveScallopBadge(
                value = compactHeroCount(onlineUsers),
                unit = "ONLINE",
                fillColor = palette.primary,
                accentColor = palette.tertiary,
                textColor = palette.onPrimary,
                sizePx = 122,
            )
        }
        else -> {
            WidgetVisuals.renderExpressiveScallopBadge(
                value = "OK",
                unit = "CAMPUS",
                fillColor = palette.primary,
                accentColor = palette.secondary,
                textColor = palette.onPrimary,
                sizePx = 122,
            )
        }
    }
}

private fun compactHeroCount(value: Int): String = when {
    value >= 10_000 -> "${value / 1000}K"
    value >= 1_000 -> "${value / 1000}.${(value % 1000) / 100}K"
    else -> value.toString()
}

@Composable
private fun AdminCampusSummaryContent(
    model: AdminCampusSummaryWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    heroGraphic: Bitmap?,
    tuneAction: Action,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Staff account required",
            subtitle = "Sign in with an authorized campus staff account to view Campus Summary.",
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Open app to sync campus summary",
            subtitle = "Permitted enrollment, tuition, and campus pulse metrics will load after sync.",
            context = context,
        )
        return
    }

    val size = LocalSize.current
    val isCompact = size.width < 200.dp
    val isTall = size.height >= 180.dp
    val colors = GlanceTheme.colors

    if (isCompact) {
        val compactMetric = model.metrics.firstOrNull()
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(28.dp)
                .background(colors.widgetBackground)
                .clickable(widgetDeepLinkAction(context, model.primaryTarget))
                .padding(12.dp),
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                if (heroGraphic != null) {
                    Image(
                        provider = ImageProvider(heroGraphic),
                        contentDescription = model.statusLabel,
                        modifier = GlanceModifier.size(46.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(GlanceModifier.width(7.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = model.deskTitle,
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = model.statusLabel,
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .size(26.dp)
                        .cornerRadius(99.dp)
                        .background(colors.secondaryContainer)
                        .clickable(tuneAction),
                    contentAlignment = Alignment.Center,
                ) {
                    WidgetVectorIcon(
                        iconKey = "tune",
                        tint = colors.onSecondaryContainer,
                        size = 14.dp,
                        contentDescription = "Customize widget style",
                    )
                }
            }
            Spacer(GlanceModifier.height(6.dp))
            Text(
                text = compactMetric?.let { "${it.label}: ${it.value}" } ?: model.deskTitle,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = model.rows.firstOrNull()?.title ?: model.termLabel.ifBlank { model.headerTitle },
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
        return
    }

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
            secondaryPillLabel = if (isTall) model.termLabel.takeIf { it.isNotBlank() } else null,
            secondaryPillTone = WidgetTone.Neutral,
            badgeLabel = model.statusLabel,
            badgeTone = model.statusTone,
            tuneAction = tuneAction,
        )

        Spacer(GlanceModifier.height(9.dp))

        when (model.style) {
            AdminCampusSummaryStyle.ExecutivePulse -> {
                ExecutivePulseBody(
                    model = model,
                    palette = palette,
                    heroGraphic = heroGraphic,
                    isTall = isTall,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                )
            }

            AdminCampusSummaryStyle.EnrollmentFocus -> {
                EnrollmentFocusBody(
                    model = model,
                    palette = palette,
                    heroGraphic = heroGraphic,
                    isTall = isTall,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                )
            }

            AdminCampusSummaryStyle.TuitionLedger -> {
                TuitionLedgerBody(
                    model = model,
                    palette = palette,
                    heroGraphic = heroGraphic,
                    isTall = isTall,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                )
            }
        }
    }
}

@Composable
private fun ExecutivePulseBody(
    model: AdminCampusSummaryWidgetModel,
    palette: KoWidgetPalette,
    heroGraphic: Bitmap?,
    isTall: Boolean,
    context: Context,
    modifier: GlanceModifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            if (heroGraphic != null) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(22.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(widgetDeepLinkAction(context, model.primaryTarget))
                        .padding(7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(heroGraphic),
                        contentDescription = model.statusLabel,
                        modifier = GlanceModifier.size(54.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
                Spacer(GlanceModifier.width(8.dp))
            }
            val topMetrics = model.metrics.take(2)
            if (topMetrics.isNotEmpty()) {
                topMetrics.forEachIndexed { idx, metric ->
                    if (idx > 0) Spacer(GlanceModifier.width(7.dp))
                    WidgetMetricTile(
                        metric = metric,
                        context = context,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                }
            } else {
                AdminPermissionNoteCard(
                    title = model.deskTitle,
                    subtitle = "No executive summary metrics enabled for your role.",
                    target = model.primaryTarget,
                    context = context,
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
        }

        if (isTall) {
            val health = model.paymentHealth
            if (model.canViewFinance && !model.isPrivacyLocked && health != null) {
                Spacer(GlanceModifier.height(8.dp))
                PaymentHealthCard(health = health, palette = palette, context = context, target = model.primaryTarget)
            }
            Spacer(GlanceModifier.height(8.dp))
            SummaryRowsList(
                rows = model.rows,
                palette = palette,
                context = context,
                emptyTitle = "No campus summary items",
                emptySubtitle = "Only permitted metrics for your role are shown here.",
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = model.footerLabel,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EnrollmentFocusBody(
    model: AdminCampusSummaryWidgetModel,
    palette: KoWidgetPalette,
    heroGraphic: Bitmap?,
    isTall: Boolean,
    context: Context,
    modifier: GlanceModifier,
) {
    val colors = GlanceTheme.colors
    Column(modifier = modifier) {
        if (!model.canViewEnrollment) {
            AdminPermissionNoteCard(
                title = "Enrollment view restricted",
                subtitle = "Enrollment funnel requires student or approval permissions.",
                target = model.primaryTarget,
                context = context,
                modifier = GlanceModifier.fillMaxWidth(),
            )
        } else {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(22.dp)
                    .background(colors.primaryContainer)
                    .clickable(widgetDeepLinkAction(context, model.primaryTarget))
                    .padding(horizontal = 13.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "ENROLLMENT FUNNEL",
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = "${model.enrolledDisplay ?: 0} enrolled students",
                        style = TextStyle(
                            color = colors.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = "${model.activeClassesDisplay ?: 0} classes · ${model.activeFacultyDisplay ?: 0} faculty",
                        style = TextStyle(
                            color = colors.onPrimaryContainer,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                }
                if (heroGraphic != null) {
                    Spacer(GlanceModifier.width(10.dp))
                    Image(
                        provider = ImageProvider(heroGraphic),
                        contentDescription = "Enrolled count",
                        modifier = GlanceModifier.size(52.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }

            if (isTall) {
                Spacer(GlanceModifier.height(8.dp))
                val funnelMetrics = listOf(
                    WidgetMetric(
                        label = "Applicants",
                        value = "${model.pendingApplicantsDisplay ?: 0}",
                        tone = WidgetTone.Primary,
                        target = model.primaryTarget,
                    ),
                    WidgetMetric(
                        label = "Pending Docs",
                        value = "${model.pendingDocumentsDisplay ?: 0}",
                        tone = WidgetTone.Warning,
                        target = model.primaryTarget,
                    ),
                    WidgetMetric(
                        label = "Active Holds",
                        value = "${model.activeHoldsDisplay ?: 0}",
                        tone = if ((model.activeHoldsDisplay ?: 0) > 0) WidgetTone.Error else WidgetTone.Success,
                        target = model.primaryTarget,
                    ),
                )
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    funnelMetrics.forEachIndexed { idx, metric ->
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

        if (isTall) {
            Spacer(GlanceModifier.height(8.dp))
            SummaryRowsList(
                rows = model.rows,
                palette = palette,
                context = context,
                emptyTitle = "No permitted enrollment rows",
                emptySubtitle = "Open the app to inspect campus records.",
                modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = model.footerLabel,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TuitionLedgerBody(
    model: AdminCampusSummaryWidgetModel,
    palette: KoWidgetPalette,
    heroGraphic: Bitmap?,
    isTall: Boolean,
    context: Context,
    modifier: GlanceModifier,
) {
    val colors = GlanceTheme.colors
    Column(modifier = modifier) {
        when {
            !model.canViewFinance -> {
                AdminPermissionNoteCard(
                    title = "Finance view restricted",
                    subtitle = "Tuition ledger requires finance or tuition request permissions.",
                    target = model.primaryTarget,
                    context = context,
                    modifier = GlanceModifier.fillMaxWidth(),
                )
                if (isTall) {
                    Spacer(GlanceModifier.height(8.dp))
                    SummaryRowsList(
                        rows = model.rows,
                        palette = palette,
                        context = context,
                        emptyTitle = "No permitted tools",
                        emptySubtitle = "Only authorized modules are shown for your account.",
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    )
                }
            }

            model.isPrivacyLocked -> {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(22.dp)
                        .background(colors.surface)
                        .clickable(widgetDeepLinkAction(context, model.primaryTarget))
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    if (heroGraphic != null) {
                        Image(
                            provider = ImageProvider(heroGraphic),
                            contentDescription = "Privacy lock",
                            modifier = GlanceModifier.size(48.dp),
                            contentScale = ContentScale.Fit,
                        )
                        Spacer(GlanceModifier.width(10.dp))
                    }
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "Tuition ledger locked",
                            style = TextStyle(
                                color = colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = "Biometric privacy lock enabled · Tap to unlock in app",
                            style = TextStyle(
                                color = colors.onSurfaceVariant,
                                fontSize = 10.sp,
                            ),
                            maxLines = 2,
                        )
                    }
                }
                if (isTall) {
                    Spacer(GlanceModifier.height(8.dp))
                    SummaryRowsList(
                        rows = model.rows,
                        palette = palette,
                        context = context,
                        emptyTitle = "Unlock app to inspect figures",
                        emptySubtitle = "Financial amounts stay hidden while lock is active.",
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    )
                }
            }

            else -> {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(22.dp)
                        .background(colors.primaryContainer)
                        .clickable(widgetDeepLinkAction(context, model.primaryTarget))
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "TUITION COLLECTION",
                            style = TextStyle(
                                color = colors.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = "${model.collectedDisplay ?: "—"} collected",
                            style = TextStyle(
                                color = colors.onPrimaryContainer,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = "${model.outstandingDisplay ?: "—"} outstanding · ${model.assessedDisplay ?: "—"} assessed",
                            style = TextStyle(
                                color = colors.onPrimaryContainer,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    if (heroGraphic != null) {
                        Spacer(GlanceModifier.width(10.dp))
                        Image(
                            provider = ImageProvider(heroGraphic),
                            contentDescription = "${model.collectionRateDisplay ?: ""} collected",
                            modifier = GlanceModifier.size(54.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }

                if (isTall) {
                    Spacer(GlanceModifier.height(8.dp))
                    val financeMetrics = listOf(
                        WidgetMetric(
                            label = "Collected",
                            value = model.collectedDisplay ?: "—",
                            tone = WidgetTone.Success,
                            target = model.primaryTarget,
                        ),
                        WidgetMetric(
                            label = "Outstanding",
                            value = model.outstandingDisplay ?: "—",
                            tone = WidgetTone.Warning,
                            target = model.primaryTarget,
                        ),
                        WidgetMetric(
                            label = "Requests",
                            value = "${model.openTuitionRequestsDisplay ?: 0}",
                            tone = if ((model.openTuitionRequestsDisplay ?: 0) > 0) WidgetTone.Error else WidgetTone.Neutral,
                            target = PushDeepLinkTarget.AdminTuitionQueue(),
                        ),
                    )
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        financeMetrics.forEachIndexed { idx, metric ->
                            if (idx > 0) Spacer(GlanceModifier.width(7.dp))
                            WidgetMetricTile(
                                metric = metric,
                                context = context,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                        }
                    }
                    val health = model.paymentHealth
                    if (health != null) {
                        Spacer(GlanceModifier.height(8.dp))
                        PaymentHealthCard(health = health, palette = palette, context = context, target = model.primaryTarget)
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    Text(
                        text = model.footerLabel,
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 10.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentHealthCard(
    health: AdminPaymentHealthSnapshot,
    palette: KoWidgetPalette,
    context: Context,
    target: PushDeepLinkTarget,
) {
    val colors = GlanceTheme.colors
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(18.dp)
            .background(colors.surface)
            .clickable(widgetDeepLinkAction(context, target))
            .padding(horizontal = 11.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = "Payment Health",
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            Text(
                text = "${health.fullyPaid} paid · ${health.partial} partial · ${health.unpaid} due",
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 9.sp,
                ),
                maxLines = 1,
            )
        }
        Spacer(GlanceModifier.height(5.dp))
        WidgetMultiSegmentProgressBar(
            segments = listOf(
                health.fullyPaidFraction to palette.tertiary,
                health.partialFraction to palette.primary,
                health.unpaidFraction to palette.error,
            ),
            trackColor = palette.surfaceVariant,
            height = 8.dp,
        )
    }
}

@Composable
private fun SummaryRowsList(
    rows: List<WidgetListRow>,
    palette: KoWidgetPalette,
    context: Context,
    emptyTitle: String,
    emptySubtitle: String,
    modifier: GlanceModifier,
) {
    val colors = GlanceTheme.colors
    if (rows.isEmpty()) {
        Column(
            modifier = modifier
                .cornerRadius(18.dp)
                .background(colors.surface)
                .padding(14.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
            Text(
                text = emptyTitle,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = emptySubtitle,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 2,
            )
        }
        return
    }

    LazyColumn(modifier = modifier) {
        items(rows) { row ->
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

@Composable
private fun AdminPermissionNoteCard(
    title: String,
    subtitle: String,
    target: PushDeepLinkTarget,
    context: Context,
    modifier: GlanceModifier,
) {
    val colors = GlanceTheme.colors
    Column(
        modifier = modifier
            .cornerRadius(18.dp)
            .background(colors.surface)
            .clickable(widgetDeepLinkAction(context, target))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = title,
            style = TextStyle(
                color = colors.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = subtitle,
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 10.sp,
            ),
            maxLines = 2,
        )
    }
}

class AdminCampusSummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AdminCampusSummaryWidget()
}

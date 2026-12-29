package com.example.myapplication.widget

import android.appwidget.AppWidgetManager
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
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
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
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.ui.theme.KoWidgetPalette

private val KEY_STUDENT_TUITION_STYLE = stringPreferencesKey(PREF_KEY_STUDENT_TUITION_STYLE)

/**
 * Student-exclusive Current Semester Tuition Fee Glance widget in expressive Material 3 designs
 * supporting three per-widget configurable layout styles:
 * - [StudentTuitionWidgetStyle.Minimalism]: Calm typographic balance & due summary + Open Ledger pill
 * - [StudentTuitionWidgetStyle.Detailed]: Bento KPI row, next milestone, itemized fees & quick actions
 * - [StudentTuitionWidgetStyle.Visualizing]: Circular paid ring, multi-segment breakdown bar & milestone strip
 */
class StudentTuitionWidget : GlanceAppWidget() {

    companion object {
        private val SIZE_COMPACT = DpSize(140.dp, 110.dp)
        private val SIZE_WIDE = DpSize(250.dp, 110.dp)
        private val SIZE_TALL = DpSize(250.dp, 200.dp)
    }

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SIZE_COMPACT, SIZE_WIDE, SIZE_TALL),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val glanceId = LocalGlanceId.current
            val refreshRev = prefs[KEY_WIDGET_REFRESH_REV] ?: 0L
            val style = StudentTuitionWidgetStyle.fromKey(prefs[KEY_STUDENT_TUITION_STYLE])
            val uiNight = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val appWidgetId = remember(glanceId) {
                runCatching { GlanceAppWidgetManager(context).getAppWidgetId(glanceId) }
                    .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
            }
            val bundle = remember(refreshRev, uiNight) {
                KoWidgetManager.loadWidgetContextSnapshot(context)
            }
            val model = remember(bundle, style) {
                ExpressiveWidgetProjector.projectStudentTuition(bundle.snapshot, style)
            }
            val palette = remember(bundle, uiNight) {
                WidgetVisuals.resolveEffectiveWidgetPalette(context, bundle)
            }

            val gaugeBitmap: Bitmap? = remember(model, palette) {
                if (
                    style == StudentTuitionWidgetStyle.Visualizing &&
                    !model.isUnavailableForRole &&
                    !model.isSyncPending &&
                    !model.isFinanceDisabled
                ) {
                    val locked = model.isPrivacyLocked
                    val fraction = if (locked) 0f else (model.paidFraction ?: 0f)
                    val centerValue = if (locked) "LOCK" else model.gaugeCenterText
                    val centerUnit = if (locked) "HIDDEN" else if (model.isNoAssessment) "NONE" else "PAID"
                    WidgetVisuals.renderCircularGaugeBitmap(
                        fraction = fraction,
                        centerValue = centerValue,
                        centerUnit = centerUnit,
                        activeColor = if (model.isSettled) palette.tertiary else palette.primary,
                        trackColor = palette.surface,
                        textColor = palette.onPrimaryContainer,
                        subTextColor = if (model.isSettled) palette.tertiary else palette.primary,
                        sizePx = 128,
                    )
                } else {
                    null
                }
            }

            val breakdownBarBitmap: Bitmap? = remember(model, palette) {
                if (
                    style == StudentTuitionWidgetStyle.Visualizing &&
                    !model.isUnavailableForRole &&
                    !model.isSyncPending &&
                    !model.isFinanceDisabled
                ) {
                    StudentWidgetVisuals.renderTuitionBreakdownBar(
                        paidShareFraction = model.paidShareFraction,
                        discountShareFraction = model.discountShareFraction,
                        remainingShareFraction = model.remainingShareFraction,
                        paidColor = palette.primary,
                        discountColor = palette.tertiary,
                        remainingColor = if (model.statusTone == WidgetTone.Error) palette.error else palette.secondary,
                        emptyTrackColor = palette.surfaceVariant,
                        isEmptyOrLocked = model.isPrivacyLocked || model.isNoAssessment,
                        widthPx = 360,
                        heightPx = 16,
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
                StudentTuitionWidgetContent(
                    model = model,
                    bundle = bundle,
                    palette = palette,
                    gaugeBitmap = gaugeBitmap,
                    breakdownBarBitmap = breakdownBarBitmap,
                    appWidgetId = appWidgetId,
                    context = context,
                )
            }
        }
    }
}

@Composable
private fun StudentTuitionWidgetContent(
    model: StudentTuitionWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    gaugeBitmap: Bitmap?,
    breakdownBarBitmap: Bitmap?,
    appWidgetId: Int,
    context: Context,
) {
    if (model.isUnavailableForRole) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Student account required",
            subtitle = "Sign in with a student account to view semester tuition.",
            context = context,
        )
        return
    }
    if (model.isSyncPending) {
        WidgetRoleGuardCard(
            institutionName = bundle.institution.name,
            title = "Open app to sync tuition",
            subtitle = model.paidSummaryLine,
            context = context,
        )
        return
    }
    if (model.isFinanceDisabled) {
        FinanceDisabledCard(
            model = model,
            bundle = bundle,
            appWidgetId = appWidgetId,
            context = context,
        )
        return
    }

    when (model.style) {
        StudentTuitionWidgetStyle.Minimalism -> MinimalismTuitionLayout(
            model = model,
            bundle = bundle,
            appWidgetId = appWidgetId,
            context = context,
        )
        StudentTuitionWidgetStyle.Detailed -> DetailedTuitionLayout(
            model = model,
            bundle = bundle,
            appWidgetId = appWidgetId,
            context = context,
        )
        StudentTuitionWidgetStyle.Visualizing -> VisualizingTuitionLayout(
            model = model,
            bundle = bundle,
            palette = palette,
            gaugeBitmap = gaugeBitmap,
            breakdownBarBitmap = breakdownBarBitmap,
            appWidgetId = appWidgetId,
            context = context,
        )
    }
}

@Composable
private fun FinanceDisabledCard(
    model: StudentTuitionWidgetModel,
    bundle: WidgetContextBundle,
    appWidgetId: Int,
    context: Context,
) {
    val colors = GlanceTheme.colors
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .clickable(widgetDeepLinkAction(context, model.primaryTarget))
            .padding(14.dp),
    ) {
        StudentWidgetHeaderBar(
            title = model.headerTitle,
            subtitle = model.termLabel,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = model.statusLabel,
            badgeTone = WidgetTone.Neutral,
            appWidgetId = appWidgetId,
            context = context,
            showRefresh = true,
        )
        Spacer(GlanceModifier.defaultWeight())
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(20.dp)
                .background(colors.surface)
                .padding(12.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .cornerRadius(12.dp)
                    .background(colors.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                WidgetVectorIcon(
                    iconKey = "finance",
                    tint = colors.onSurfaceVariant,
                    size = 18.dp,
                )
            }
            Spacer(GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = model.balanceDisplay,
                    style = TextStyle(
                        color = colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = model.dueDisplay,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 2,
                )
            }
        }
        Spacer(GlanceModifier.defaultWeight())
    }
}

/**
 * Style 1: Minimalism — Calm typographic Material 3 Expressive canvas with generous whitespace,
 * term & status pill header, prominent balance figure, single calm summary line, and subtle
 * "Open Ledger" CTA pill.
 */
@Composable
private fun MinimalismTuitionLayout(
    model: StudentTuitionWidgetModel,
    bundle: WidgetContextBundle,
    appWidgetId: Int,
    context: Context,
) {
    val size = LocalSize.current
    val isCompact = size.width < 200.dp
    val isTall = size.height >= 175.dp
    val colors = GlanceTheme.colors
    val ledgerAction = widgetDeepLinkAction(context, PushDeepLinkTarget.StudentFinance(openRequestsTab = false))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .clickable(ledgerAction)
            .padding(if (isCompact) 13.dp else 16.dp),
    ) {
        if (isCompact) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Text(
                    text = model.termLabel,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                WidgetTonePill(text = model.statusLabel, tone = model.statusTone)
            }
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = if (model.isPrivacyLocked) "Locked" else model.balanceDisplay,
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = model.dueDisplay,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.defaultWeight())
            Box(
                modifier = GlanceModifier
                    .cornerRadius(99.dp)
                    .background(colors.primaryContainer)
                    .clickable(ledgerAction)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Open Ledger",
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
            return@Column
        }

        StudentWidgetHeaderBar(
            title = model.headerTitle,
            subtitle = if (isTall && model.termFull.isNotBlank()) model.termFull else model.termLabel,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = model.statusLabel,
            badgeTone = model.statusTone,
            appWidgetId = appWidgetId,
            context = context,
            showStylePicker = true,
            showRefresh = false,
        )

        Spacer(GlanceModifier.defaultWeight())

        Text(
            text = if (model.isPrivacyLocked) {
                "PRIVACY LOCK"
            } else if (model.isSettled) {
                "CURRENT BALANCE · SETTLED"
            } else {
                "BALANCE DUE"
            },
            style = TextStyle(
                color = colors.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = model.balanceDisplay,
            style = TextStyle(
                color = colors.onSurface,
                fontSize = if (isTall) 28.sp else 23.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(3.dp))
        Text(
            text = model.paidSummaryLine,
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 11.sp,
            ),
            maxLines = 1,
        )

        Spacer(GlanceModifier.defaultWeight())

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            if (isTall && model.footerLabel.isNotBlank()) {
                Text(
                    text = model.footerLabel,
                    style = TextStyle(
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                Spacer(GlanceModifier.width(8.dp))
            } else {
                Spacer(GlanceModifier.defaultWeight())
            }
            Box(
                modifier = GlanceModifier
                    .cornerRadius(99.dp)
                    .background(colors.primaryContainer)
                    .clickable(ledgerAction)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (model.isPrivacyLocked) "Unlock Ledger" else "Open Ledger",
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Style 2: Detailed — Header with style tune & refresh icons, Bento KPI row (`Total`, `Paid`,
 * `Balance`), next unpaid milestone banner, itemized fee rows (up to 3 rows), and quick action
 * pills (`View Ledger`, `Requests`).
 */
@Composable
private fun DetailedTuitionLayout(
    model: StudentTuitionWidgetModel,
    bundle: WidgetContextBundle,
    appWidgetId: Int,
    context: Context,
) {
    val size = LocalSize.current
    val isCompact = size.width < 200.dp
    val isTall = size.height >= 175.dp
    val colors = GlanceTheme.colors
    val ledgerAction = widgetDeepLinkAction(context, model.primaryTarget)
    val requestsAction = widgetDeepLinkAction(context, model.requestsTarget)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .padding(if (isCompact) 11.dp else 13.dp),
    ) {
        if (isCompact) {
            StudentWidgetHeaderBar(
                title = model.headerTitle,
                subtitle = model.termLabel,
                logoBitmap = null,
                shortCode = bundle.institution.shortCode,
                badgeLabel = null,
                appWidgetId = appWidgetId,
                context = context,
                showStylePicker = true,
                showRefresh = false,
            )
            Spacer(GlanceModifier.height(6.dp))
            TuitionKpiTile(
                label = "Balance",
                value = model.balanceDisplay,
                valueColor = if (model.statusTone == WidgetTone.Error) colors.error else colors.primary,
                modifier = GlanceModifier.fillMaxWidth().clickable(ledgerAction),
            )
            Spacer(GlanceModifier.height(5.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                TuitionKpiTile(
                    label = "Paid",
                    value = model.paidDisplay,
                    valueColor = colors.tertiary,
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
            return@Column
        }

        StudentWidgetHeaderBar(
            title = model.headerTitle,
            subtitle = model.termLabel,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = model.statusLabel,
            badgeTone = model.statusTone,
            appWidgetId = appWidgetId,
            context = context,
            showStylePicker = true,
            showRefresh = true,
        )

        Spacer(GlanceModifier.height(8.dp))

        // Bento KPI row: Total, Paid, Balance
        Row(
            modifier = GlanceModifier.fillMaxWidth().clickable(ledgerAction),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            TuitionKpiTile(
                label = "Total",
                value = model.totalDisplay,
                valueColor = colors.onSurface,
                modifier = GlanceModifier.defaultWeight(),
            )
            Spacer(GlanceModifier.width(6.dp))
            TuitionKpiTile(
                label = "Paid",
                value = model.paidDisplay,
                valueColor = colors.tertiary,
                modifier = GlanceModifier.defaultWeight(),
            )
            Spacer(GlanceModifier.width(6.dp))
            TuitionKpiTile(
                label = "Balance",
                value = model.balanceDisplay,
                valueColor = when (model.statusTone) {
                    WidgetTone.Error -> colors.error
                    WidgetTone.Success -> colors.tertiary
                    else -> colors.primary
                },
                modifier = GlanceModifier.defaultWeight(),
            )
        }

        if (isTall) {
            Spacer(GlanceModifier.height(7.dp))
            val bannerTitle = when {
                model.isPrivacyLocked -> "Assessment details hidden"
                model.isNoAssessment -> "No current semester assessment posted"
                model.nextMilestoneLabel != null && model.nextMilestoneAmount != null ->
                    "Next: ${model.nextMilestoneLabel} · ${model.nextMilestoneAmount}"
                model.isSettled -> "All semester milestones settled"
                else -> model.dueDisplay
            }
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(14.dp)
                    .background(colors.primaryContainer)
                    .clickable(ledgerAction)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                WidgetVectorIcon(
                    iconKey = if (model.isPrivacyLocked) "lock" else "finance",
                    tint = colors.onPrimaryContainer,
                    size = 14.dp,
                )
                Spacer(GlanceModifier.width(7.dp))
                Text(
                    text = bannerTitle,
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                if (!model.isNoAssessment && !model.isPrivacyLocked && model.dueDisplay.isNotBlank()) {
                    Spacer(GlanceModifier.width(6.dp))
                    Text(
                        text = model.dueDisplay,
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }

            if (model.feeRows.isNotEmpty()) {
                Spacer(GlanceModifier.height(6.dp))
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(16.dp)
                        .background(colors.surface)
                        .clickable(ledgerAction)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    model.feeRows.take(3).forEachIndexed { idx, row ->
                        if (idx > 0) Spacer(GlanceModifier.height(4.dp))
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Vertical.CenterVertically,
                        ) {
                            Text(
                                text = row.label,
                                style = TextStyle(
                                    color = colors.onSurfaceVariant,
                                    fontSize = 10.sp,
                                ),
                                maxLines = 1,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                            Spacer(GlanceModifier.width(8.dp))
                            Text(
                                text = row.amount,
                                style = TextStyle(
                                    color = colors.onSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        Spacer(GlanceModifier.defaultWeight())

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .cornerRadius(99.dp)
                    .background(colors.primary)
                    .clickable(ledgerAction)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "View Ledger",
                    style = TextStyle(
                        color = colors.onPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .cornerRadius(99.dp)
                    .background(colors.secondaryContainer)
                    .clickable(requestsAction)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Requests",
                    style = TextStyle(
                        color = colors.onSecondaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun TuitionKpiTile(
    label: String,
    value: String,
    valueColor: androidx.glance.unit.ColorProvider,
    modifier: GlanceModifier = GlanceModifier,
) {
    val colors = GlanceTheme.colors
    Column(
        modifier = modifier
            .cornerRadius(15.dp)
            .background(colors.surface)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

/**
 * Style 3: Visualizing — Asymmetric Bento hero pairing Circular Paid Gauge Bitmap with
 * balance due & status pill, plus multi-segment Canvas Tuition Breakdown Bar, legend chips,
 * and milestone progress strip.
 */
@Composable
private fun VisualizingTuitionLayout(
    model: StudentTuitionWidgetModel,
    bundle: WidgetContextBundle,
    palette: KoWidgetPalette,
    gaugeBitmap: Bitmap?,
    breakdownBarBitmap: Bitmap?,
    appWidgetId: Int,
    context: Context,
) {
    val size = LocalSize.current
    val isCompact = size.width < 200.dp
    val isTall = size.height >= 175.dp
    val colors = GlanceTheme.colors
    val ledgerAction = widgetDeepLinkAction(context, model.primaryTarget)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(28.dp)
            .background(colors.widgetBackground)
            .clickable(ledgerAction)
            .padding(if (isCompact) 11.dp else 13.dp),
    ) {
        if (isCompact) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                if (gaugeBitmap != null) {
                    Image(
                        provider = ImageProvider(gaugeBitmap),
                        contentDescription = model.gaugeCenterText,
                        modifier = GlanceModifier.size(46.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(GlanceModifier.width(7.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = model.termLabel,
                        style = TextStyle(
                            color = colors.primary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = model.balanceDisplay,
                        style = TextStyle(
                            color = colors.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = model.statusLabel,
                        style = TextStyle(
                            color = colors.onSurfaceVariant,
                            fontSize = 9.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
            if (breakdownBarBitmap != null) {
                Spacer(GlanceModifier.defaultWeight())
                Image(
                    provider = ImageProvider(breakdownBarBitmap),
                    contentDescription = "Tuition breakdown",
                    modifier = GlanceModifier.fillMaxWidth().height(9.dp),
                    contentScale = ContentScale.FillBounds,
                )
            }
            return@Column
        }

        StudentWidgetHeaderBar(
            title = model.headerTitle,
            subtitle = model.termLabel,
            logoBitmap = bundle.logoBitmap,
            shortCode = bundle.institution.shortCode,
            badgeLabel = model.statusLabel,
            badgeTone = model.statusTone,
            appWidgetId = appWidgetId,
            context = context,
            showStylePicker = true,
            showRefresh = true,
        )

        Spacer(GlanceModifier.height(6.dp))

        // Asymmetric Bento Hero with Circular Paid Gauge + Balance Due
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(20.dp)
                .background(colors.primaryContainer)
                .clickable(ledgerAction)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            if (gaugeBitmap != null) {
                Image(
                    provider = ImageProvider(gaugeBitmap),
                    contentDescription = model.gaugeCenterText,
                    modifier = GlanceModifier.size(50.dp),
                    contentScale = ContentScale.Fit,
                )
                Spacer(GlanceModifier.width(10.dp))
            }
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = if (model.isPrivacyLocked) {
                        "PRIVACY LOCKED"
                    } else if (model.isNoAssessment) {
                        "CURRENT TERM"
                    } else {
                        "REMAINING BALANCE"
                    },
                    style = TextStyle(
                        color = colors.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(1.dp))
                Text(
                    text = model.balanceDisplay,
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = if (model.isPrivacyLocked) model.dueDisplay else "${model.paidDisplay} paid · ${model.dueDisplay}",
                    style = TextStyle(
                        color = colors.onPrimaryContainer,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }
        }

        if (breakdownBarBitmap != null) {
            Spacer(GlanceModifier.height(6.dp))
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(16.dp)
                    .background(colors.surface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Image(
                    provider = ImageProvider(breakdownBarBitmap),
                    contentDescription = "Tuition breakdown bar",
                    modifier = GlanceModifier.fillMaxWidth().height(9.dp),
                    contentScale = ContentScale.FillBounds,
                )
                if (isTall) {
                    Spacer(GlanceModifier.height(5.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        if (model.isPrivacyLocked) {
                            LegendDotChip(
                                label = "Hidden",
                                dotColor = colors.outline,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                        } else if (model.isNoAssessment) {
                            LegendDotChip(
                                label = "No assessment",
                                dotColor = colors.outline,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                        } else {
                            LegendDotChip(
                                label = "Paid ${model.paidDisplay}",
                                dotColor = colors.primary,
                            )
                            if (model.discountShareFraction > 0.005f && model.discountDisplay != null) {
                                Spacer(GlanceModifier.width(8.dp))
                                LegendDotChip(
                                    label = "Disc ${model.discountDisplay}",
                                    dotColor = colors.tertiary,
                                )
                            }
                            if (model.remainingShareFraction > 0.005f) {
                                Spacer(GlanceModifier.width(8.dp))
                                LegendDotChip(
                                    label = "Due ${model.balanceDisplay}",
                                    dotColor = if (model.statusTone == WidgetTone.Error) colors.error else colors.secondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isTall) {
            Spacer(GlanceModifier.defaultWeight())
            val milestoneText = when {
                model.isPrivacyLocked -> "Tap to unlock ledger & milestones"
                model.isNoAssessment -> "No active installment milestones"
                model.milestonesTotalCount > 0 -> {
                    val base = "${model.milestonesCompletedCount} of ${model.milestonesTotalCount} milestones"
                    val next = model.nextMilestoneLabel?.let { " · Next: $it" }.orEmpty()
                    base + next
                }
                model.isSettled -> "Semester tuition settled"
                else -> model.dueDisplay
            }
            val milestoneFraction = when {
                model.isPrivacyLocked || model.isNoAssessment -> 0f
                model.milestonesTotalCount > 0 ->
                    (model.milestonesCompletedCount.toFloat() / model.milestonesTotalCount.toFloat()).coerceIn(0f, 1f)
                model.isSettled -> 1f
                else -> (model.paidFraction ?: 0f)
            }
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(14.dp)
                    .background(colors.surface)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Text(
                        text = milestoneText,
                        style = TextStyle(
                            color = colors.onSurface,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    if (!model.isPrivacyLocked && !model.isNoAssessment && model.creditDisplay != null) {
                        Spacer(GlanceModifier.width(6.dp))
                        Text(
                            text = "Cr ${model.creditDisplay}",
                            style = TextStyle(
                                color = colors.tertiary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
                Spacer(GlanceModifier.height(4.dp))
                WidgetExpressiveProgressBar(
                    fraction = milestoneFraction,
                    palette = palette,
                    useTertiaryColor = model.isSettled,
                    height = 6.dp,
                )
            }
        }
    }
}

@Composable
private fun LegendDotChip(
    label: String,
    dotColor: androidx.glance.unit.ColorProvider,
    modifier: GlanceModifier = GlanceModifier,
) {
    val colors = GlanceTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Box(
            modifier = GlanceModifier
                .size(7.dp)
                .cornerRadius(99.dp)
                .background(dotColor),
        ) {}
        Spacer(GlanceModifier.width(4.dp))
        Text(
            text = label,
            style = TextStyle(
                color = colors.onSurfaceVariant,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )
    }
}

class StudentTuitionWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudentTuitionWidget()
}

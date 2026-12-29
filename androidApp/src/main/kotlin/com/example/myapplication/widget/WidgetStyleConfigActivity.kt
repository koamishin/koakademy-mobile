package com.example.myapplication.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.myapplication.R
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ConfigurableWidgetType(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val prefKey: Preferences.Key<String>,
) {
    StudentTuition(
        title = "Tuition Fee Widget",
        subtitle = "Choose how your current semester tuition and balance appear on your home screen.",
        iconRes = R.drawable.ic_widget_finance,
        prefKey = stringPreferencesKey(PREF_KEY_STUDENT_TUITION_STYLE),
    ),
    StudentWeeklySchedule(
        title = "Weekly Schedule Widget",
        subtitle = "Pick a layout for your 7-day weather-style forecast and incoming classes.",
        iconRes = R.drawable.ic_widget_schedule,
        prefKey = stringPreferencesKey(PREF_KEY_STUDENT_WEEKLY_SCHEDULE_STYLE),
    ),
    FacultyScheduleQueue(
        title = "Teaching Schedule & Queue",
        subtitle = "Choose how your weekly teaching load and section queue are arranged.",
        iconRes = R.drawable.ic_widget_grading,
        prefKey = stringPreferencesKey(PREF_KEY_FACULTY_SCHEDULE_STYLE),
    ),
    AdminCampusSummary(
        title = "Campus Summary Widget",
        subtitle = "Select the executive focus for your permission-scoped campus metrics.",
        iconRes = R.drawable.ic_widget_campus_summary,
        prefKey = stringPreferencesKey(PREF_KEY_ADMIN_SUMMARY_STYLE),
    );

    fun createGlanceWidget(): GlanceAppWidget = when (this) {
        StudentTuition -> StudentTuitionWidget()
        StudentWeeklySchedule -> StudentWeeklyScheduleWidget()
        FacultyScheduleQueue -> FacultyScheduleQueueWidget()
        AdminCampusSummary -> AdminCampusSummaryWidget()
    }

    fun options(): List<WidgetStyleOption> = when (this) {
        StudentTuition -> StudentTuitionWidgetStyle.entries.map {
            WidgetStyleOption(key = it.key, label = it.label, subtitle = it.subtitle)
        }
        StudentWeeklySchedule -> StudentWeeklyScheduleStyle.entries.map {
            WidgetStyleOption(key = it.key, label = it.label, subtitle = it.subtitle)
        }
        FacultyScheduleQueue -> FacultyScheduleQueueStyle.entries.map {
            WidgetStyleOption(key = it.key, label = it.label, subtitle = it.subtitle)
        }
        AdminCampusSummary -> AdminCampusSummaryStyle.entries.map {
            WidgetStyleOption(key = it.key, label = it.label, subtitle = it.subtitle)
        }
    }

    fun normalizeKey(raw: String?): String = when (this) {
        StudentTuition -> StudentTuitionWidgetStyle.fromKey(raw).key
        StudentWeeklySchedule -> StudentWeeklyScheduleStyle.fromKey(raw).key
        FacultyScheduleQueue -> FacultyScheduleQueueStyle.fromKey(raw).key
        AdminCampusSummary -> AdminCampusSummaryStyle.fromKey(raw).key
    }

    companion object {
        fun fromProviderClassName(className: String?): ConfigurableWidgetType? {
            if (className.isNullOrBlank()) return null
            return when {
                className == StudentTuitionWidgetReceiver::class.java.name ||
                    className.endsWith(".${StudentTuitionWidgetReceiver::class.java.simpleName}") -> StudentTuition
                className == StudentWeeklyScheduleWidgetReceiver::class.java.name ||
                    className.endsWith(".${StudentWeeklyScheduleWidgetReceiver::class.java.simpleName}") -> StudentWeeklySchedule
                className == FacultyScheduleQueueWidgetReceiver::class.java.name ||
                    className.endsWith(".${FacultyScheduleQueueWidgetReceiver::class.java.simpleName}") -> FacultyScheduleQueue
                className == AdminCampusSummaryWidgetReceiver::class.java.name ||
                    className.endsWith(".${AdminCampusSummaryWidgetReceiver::class.java.simpleName}") -> AdminCampusSummary
                else -> null
            }
        }
    }
}

private data class WidgetStyleOption(
    val key: String,
    val label: String,
    val subtitle: String,
)

/**
 * Material 3 Expressive per-widget style configuration activity launched by the Android
 * launcher (`APPWIDGET_CONFIGURE`) or via a widget header's tune button (`reconfigurable`).
 */
class WidgetStyleConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(
            Activity.RESULT_CANCELED,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
        )

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val providerClassName = AppWidgetManager.getInstance(this)
            .getAppWidgetInfo(appWidgetId)
            ?.provider
            ?.className
        val widgetType = ConfigurableWidgetType.fromProviderClassName(providerClassName)
        if (widgetType == null) {
            finish()
            return
        }

        val bundle = KoWidgetManager.loadWidgetContextSnapshot(applicationContext)
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val darkTheme = when (bundle.themePreference) {
            ThemePreference.System -> systemDark
            ThemePreference.Light -> false
            ThemePreference.Dark -> true
        }
        val barStyle = if (darkTheme) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)

        setContent {
            val scope = rememberCoroutineScope()
            val options = remember(widgetType) { widgetType.options() }
            var selectedKey by remember(widgetType) { mutableStateOf(widgetType.normalizeKey(null)) }
            var isSaving by remember { mutableStateOf(false) }

            LaunchedEffect(appWidgetId, widgetType) {
                val loadedKey = withContext(Dispatchers.IO) {
                    runCatching {
                        val glanceId = GlanceAppWidgetManager(applicationContext).getGlanceIdBy(appWidgetId)
                        val prefs = getAppWidgetState(
                            context = applicationContext,
                            definition = PreferencesGlanceStateDefinition,
                            glanceId = glanceId,
                        )
                        widgetType.normalizeKey(prefs[widgetType.prefKey])
                    }.getOrNull()
                }
                if (loadedKey != null) {
                    selectedKey = loadedKey
                }
            }

            AppTheme(
                theme = bundle.appTheme,
                darkTheme = darkTheme,
                schoolBrandHex = bundle.institution.primaryColorHex,
            ) {
                WidgetStyleConfigScreen(
                    widgetType = widgetType,
                    bundle = bundle,
                    options = options,
                    selectedKey = selectedKey,
                    isSaving = isSaving,
                    onSelectKey = { selectedKey = it },
                    onCancel = { finish() },
                    onApply = {
                        if (!isSaving) {
                            isSaving = true
                            scope.launch {
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        val manager = GlanceAppWidgetManager(applicationContext)
                                        val glanceId = manager.getGlanceIdBy(appWidgetId)
                                        updateAppWidgetState(
                                            context = applicationContext,
                                            definition = PreferencesGlanceStateDefinition,
                                            glanceId = glanceId,
                                        ) { prefs ->
                                            prefs.toMutablePreferences().apply {
                                                this[widgetType.prefKey] = selectedKey
                                                this[KEY_WIDGET_REFRESH_REV] = System.currentTimeMillis()
                                            }
                                        }
                                        widgetType.createGlanceWidget().update(applicationContext, glanceId)
                                    }
                                }
                                setResult(
                                    Activity.RESULT_OK,
                                    Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                                )
                                finish()
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun WidgetStyleConfigScreen(
    widgetType: ConfigurableWidgetType,
    bundle: WidgetContextBundle,
    options: List<WidgetStyleOption>,
    selectedKey: String,
    isSaving: Boolean,
    onSelectKey: (String) -> Unit,
    onCancel: () -> Unit,
    onApply: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Scaffold(
        containerColor = colorScheme.surfaceContainerLow,
        bottomBar = {
            Surface(
                color = colorScheme.surfaceContainer,
                tonalElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 14.dp),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onApply,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1.4f),
                        contentPadding = PaddingValues(vertical = 14.dp),
                    ) {
                        Text(if (isSaving) "Applying…" else "Apply style")
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(widgetType.iconRes),
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bundle.institution.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = widgetType.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Text(
                text = widgetType.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )

            Text(
                text = "LIVE PREVIEW",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )

            ExpressiveStylePreviewCard(
                widgetType = widgetType,
                bundle = bundle,
                selectedKey = selectedKey,
            )

            Text(
                text = "LAYOUT STYLE",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { option ->
                    val selected = option.key == selectedKey
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) colorScheme.primary else colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectKey(option.key) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectKey(option.key) },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveStylePreviewCard(
    widgetType: ConfigurableWidgetType,
    bundle: WidgetContextBundle,
    selectedKey: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            when (widgetType) {
                ConfigurableWidgetType.StudentTuition -> {
                    val style = StudentTuitionWidgetStyle.fromKey(selectedKey)
                    val model = remember(bundle, style) {
                        ExpressiveWidgetProjector.projectStudentTuition(bundle.snapshot, style)
                    }
                    StudentTuitionPreviewBody(model = model)
                }
                ConfigurableWidgetType.StudentWeeklySchedule -> {
                    val style = StudentWeeklyScheduleStyle.fromKey(selectedKey)
                    val model = remember(bundle, style) {
                        ExpressiveWidgetProjector.projectStudentWeeklySchedule(bundle.snapshot, style)
                    }
                    StudentWeeklySchedulePreviewBody(model = model)
                }
                ConfigurableWidgetType.FacultyScheduleQueue -> {
                    val style = FacultyScheduleQueueStyle.fromKey(selectedKey)
                    val model = remember(bundle, style) {
                        ExpressiveWidgetProjector.projectFacultyScheduleQueue(bundle.snapshot, style)
                    }
                    FacultyScheduleQueuePreviewBody(model = model)
                }
                ConfigurableWidgetType.AdminCampusSummary -> {
                    val style = AdminCampusSummaryStyle.fromKey(selectedKey)
                    val model = remember(bundle, style) {
                        ExpressiveWidgetProjector.projectAdminCampusSummary(bundle.snapshot, style)
                    }
                    AdminCampusSummaryPreviewBody(model = model)
                }
            }
        }
    }
}

@Composable
private fun StudentTuitionPreviewBody(model: StudentTuitionWidgetModel) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewHeaderRow(
            title = model.headerTitle,
            subtitle = model.termLabel,
            badgeText = model.statusLabel,
        )
        if (model.isUnavailableForRole || model.isSyncPending || model.isFinanceDisabled) {
            PreviewGuardMessage(title = model.balanceDisplay, subtitle = model.dueDisplay)
            return
        }
        when (model.style) {
            StudentTuitionWidgetStyle.Minimalism -> {
                Text(
                    text = if (model.isPrivacyLocked) "PRIVACY LOCK" else if (model.isSettled) "SETTLED" else "BALANCE DUE",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = model.balanceDisplay,
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = model.paidSummaryLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    PreviewPill(text = if (model.isPrivacyLocked) "Unlock Ledger" else "Open Ledger", filled = true)
                }
            }
            StudentTuitionWidgetStyle.Detailed -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PreviewMetricBox("TOTAL", model.totalDisplay, Modifier.weight(1f))
                    PreviewMetricBox("PAID", model.paidDisplay, Modifier.weight(1f))
                    PreviewMetricBox("BALANCE", model.balanceDisplay, Modifier.weight(1f))
                }
                if (model.nextMilestoneLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cs.primaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Next: ${model.nextMilestoneLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = model.nextMilestoneAmount ?: model.dueDisplay,
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                model.feeRows.take(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(row.label, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        Text(row.amount, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = cs.onSurface)
                    }
                }
            }
            StudentTuitionWidgetStyle.Visualizing -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cs.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(cs.surface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (model.isPrivacyLocked) "LOCK" else model.gaugeCenterText,
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = model.balanceDisplay,
                                style = MaterialTheme.typography.titleLarge,
                                color = cs.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = model.paidSummaryLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onPrimaryContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { if (model.isPrivacyLocked) 0f else (model.paidFraction ?: 0f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${model.milestonesCompletedCount}/${model.milestonesTotalCount} milestones",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                    )
                    Text(
                        text = model.dueDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentWeeklySchedulePreviewBody(model: StudentWeeklyScheduleWidgetModel) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewHeaderRow(
            title = model.headerTitle,
            subtitle = model.headerSubtitle,
            badgeText = "${model.todayClasses.size} today",
        )
        if (model.isUnavailableForRole || model.isSyncPending) {
            PreviewGuardMessage(title = model.heroTitle, subtitle = model.heroSubtitle)
            return
        }
        val heroBlock: @Composable (Boolean) -> Unit = { highContrast ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (highContrast) cs.primary else cs.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = model.heroEyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (highContrast) cs.onPrimary.copy(alpha = 0.85f) else cs.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            text = model.heroTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (highContrast) cs.onPrimary else cs.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = model.heroSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (highContrast) cs.onPrimary.copy(alpha = 0.9f) else cs.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (model.heroStatValue.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        PreviewPill(
                            text = "${model.heroStatValue} ${model.heroStatUnit}".trim(),
                            filled = !highContrast,
                        )
                    }
                }
            }
        }
        val weekStripRow: @Composable () -> Unit = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surfaceContainerLowest)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                model.weekStrip.forEach { slot ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (slot.isToday) cs.primary else cs.surfaceContainerLow)
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = slot.shortLabel.take(3),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (slot.isToday) cs.onPrimary else cs.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (slot.classCount > 0) "${slot.classCount}" else "—",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (slot.isToday) cs.onPrimary else cs.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        when (model.style) {
            StudentWeeklyScheduleStyle.WeatherForecast -> {
                heroBlock(false)
                weekStripRow()
                (model.incomingTodayClasses.ifEmpty { model.todayClasses }).take(2).forEach { cls ->
                    PreviewRowCard(
                        title = "${cls.courseCode} · ${cls.courseTitle}",
                        subtitle = "${cls.timeRangeLabel} · ${cls.room}",
                        badge = cls.statusLabel,
                    )
                }
            }
            StudentWeeklyScheduleStyle.CompactStrip -> {
                weekStripRow()
                heroBlock(true)
            }
            StudentWeeklyScheduleStyle.DetailedAgenda -> {
                weekStripRow()
                LinearProgressIndicator(
                    progress = { model.heroProgress ?: 0.35f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
                (model.todayClasses.ifEmpty { model.nextDayClasses }).take(2).forEach { cls ->
                    PreviewRowCard(
                        title = "${cls.courseCode} · ${cls.courseTitle}",
                        subtitle = "${cls.timeRangeLabel} · ${cls.room} · ${cls.instructor}",
                        badge = cls.statusLabel,
                    )
                }
            }
        }
    }
}

@Composable
private fun FacultyScheduleQueuePreviewBody(model: FacultyScheduleQueueWidgetModel) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewHeaderRow(
            title = model.headerTitle,
            subtitle = model.headerSubtitle,
            badgeText = if (model.totalUngradedCount > 0) "${model.totalUngradedCount} to grade" else "All graded",
        )
        if (model.isUnavailableForRole || model.isSyncPending) {
            PreviewGuardMessage(title = model.heroTitle, subtitle = model.heroSubtitle)
            return
        }
        when (model.style) {
            FacultyScheduleQueueStyle.TeachingWeek -> {
                PreviewRowCard(
                    title = model.heroTitle,
                    subtitle = model.heroSubtitle,
                    badge = "${model.overallGradedPercent}% graded",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceContainerLowest)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    model.weekLoadStrip.forEach { slot ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (slot.isToday) cs.primary else cs.surfaceContainerLow)
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = slot.shortLabel.take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (slot.isToday) cs.onPrimary else cs.onSurfaceVariant,
                            )
                            Text(
                                text = if (slot.classCount > 0) "${slot.classCount}" else "—",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (slot.isToday) cs.onPrimary else cs.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            FacultyScheduleQueueStyle.ClassQueue -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cs.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "${model.totalUngradedCount} submissions waiting",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${model.classQueue.size} sections · ${model.totalStudentsCount} students",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onPrimaryContainer,
                            )
                        }
                        PreviewPill("${model.overallGradedPercent}%", filled = true)
                    }
                }
                model.classQueue.take(2).forEach { sec ->
                    PreviewRowCard(
                        title = "${sec.sectionCode} · ${sec.sectionTitle}",
                        subtitle = "${sec.scheduleLabel} · ${sec.room}",
                        badge = sec.badgeText,
                    )
                }
            }
            FacultyScheduleQueueStyle.CompactFocus -> {
                PreviewRowCard(
                    title = model.heroTitle,
                    subtitle = model.heroSubtitle,
                    badge = "${model.heroStatValue} ${model.heroStatUnit}".trim().ifEmpty { model.termWeekLabel },
                )
                model.classQueue.take(1).forEach { sec ->
                    PreviewRowCard(
                        title = "${sec.sectionCode} · ${sec.sectionTitle}",
                        subtitle = "${sec.enrolledCount} students · ${sec.room}",
                        badge = sec.badgeText,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminCampusSummaryPreviewBody(model: AdminCampusSummaryWidgetModel) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewHeaderRow(
            title = model.deskTitle,
            subtitle = model.headerTitle,
            badgeText = model.statusLabel,
        )
        if (model.isUnavailableForRole || model.isSyncPending) {
            PreviewGuardMessage(
                title = if (model.isSyncPending) "Open app to sync" else "Staff account required",
                subtitle = "Permitted campus metrics appear here after sign-in.",
            )
            return
        }
        when (model.style) {
            AdminCampusSummaryStyle.ExecutivePulse -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    model.metrics.take(2).forEach { metric ->
                        PreviewMetricBox(metric.label.uppercase(), metric.value, Modifier.weight(1f))
                    }
                    if (model.metrics.isEmpty()) {
                        PreviewGuardMessage(title = model.deskTitle, subtitle = "Scoped to your role permissions.")
                    }
                }
                model.rows.take(2).forEach { row ->
                    PreviewRowCard(title = row.title, subtitle = row.subtitle, badge = row.trailingBadge)
                }
            }
            AdminCampusSummaryStyle.EnrollmentFocus -> {
                if (!model.canViewEnrollment) {
                    PreviewGuardMessage("Enrollment view restricted", "Requires student or approval permissions.")
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PreviewMetricBox("ENROLLED", "${model.enrolledDisplay ?: 0}", Modifier.weight(1f))
                        PreviewMetricBox("APPLICANTS", "${model.pendingApplicantsDisplay ?: 0}", Modifier.weight(1f))
                        PreviewMetricBox("HOLDS", "${model.activeHoldsDisplay ?: 0}", Modifier.weight(1f))
                    }
                }
            }
            AdminCampusSummaryStyle.TuitionLedger -> {
                if (!model.canViewFinance) {
                    PreviewGuardMessage("Finance view restricted", "Requires finance or tuition request permissions.")
                } else if (model.isPrivacyLocked) {
                    PreviewGuardMessage("Tuition ledger locked", "Biometric privacy lock enabled.")
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PreviewMetricBox("COLLECTION", model.collectionRateDisplay ?: "—", Modifier.weight(1f))
                        PreviewMetricBox("COLLECTED", model.collectedDisplay ?: "—", Modifier.weight(1f))
                        PreviewMetricBox("OUTSTANDING", model.outstandingDisplay ?: "—", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewHeaderRow(title: String, subtitle: String, badgeText: String) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        PreviewPill(text = badgeText, filled = false)
    }
}

@Composable
private fun PreviewPill(text: String, filled: Boolean) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (filled) cs.primary else cs.primaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (filled) cs.onPrimary else cs.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun PreviewMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainerLowest,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = cs.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PreviewRowCard(title: String, subtitle: String, badge: String?) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!badge.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                PreviewPill(text = badge, filled = false)
            }
        }
    }
}

@Composable
private fun PreviewGuardMessage(title: String, subtitle: String) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}

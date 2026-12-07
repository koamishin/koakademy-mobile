package com.example.myapplication.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.StudentContinuingEnrollmentOptions
import com.example.myapplication.ui.StudentContinuingEnrollmentResult
import com.example.myapplication.ui.StudentEnrollmentSubjectOption
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.computeContinuingEnrollmentSummary
import com.example.myapplication.ui.fetchStudentEnrollmentOptions
import com.example.myapplication.ui.formatEnrollmentCurrency
import com.example.myapplication.ui.sampleStudentEnrollmentOptions
import com.example.myapplication.ui.submitStudentContinuingEnrollment
import kotlinx.coroutines.launch

private enum class EnrollmentSubjectFilter(val label: String) {
    Recommended("Recommended"),
    Eligible("Eligible"),
    All("All"),
}

/**
 * Minimalist Material 3 Expressive bottom sheet allowing returning/continuing
 * students to review eligible curriculum subjects, inspect prerequisite locks
 * and unit/tuition totals, and submit their pre-advising enrollment in-app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StudentContinuingEnrollmentSheet(
    data: StudentPortalData,
    serverUrl: String,
    bearerToken: String?,
    isDemo: Boolean,
    onOpenWebUrl: (String) -> Unit,
    onOpenHelpDesk: () -> Unit,
    onEnrolled: (StudentContinuingEnrollmentResult) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isLive = !isDemo && serverUrl.isNotBlank() && !bearerToken.isNullOrBlank()

    var loading by remember { mutableStateOf(true) }
    var unsupportedServer by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var options by remember { mutableStateOf<StudentContinuingEnrollmentOptions?>(null) }

    var filter by rememberSaveable { mutableStateOf(EnrollmentSubjectFilter.Recommended) }
    var selectedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var remarks by rememberSaveable { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }

    fun applyLoadedOptions(loaded: StudentContinuingEnrollmentOptions) {
        options = loaded
        val preselected = loaded.recommendedSubjectIds.ifEmpty {
            loaded.subjects
                .filter { it.prerequisitesMet && it.recommended }
                .map { it.id }
        }.toSet()
        selectedIds = preselected
        if (loaded.subjects.none { it.recommended }) {
            filter = EnrollmentSubjectFilter.Eligible
        }
    }

    LaunchedEffect(isLive, serverUrl, bearerToken) {
        loading = true
        loadError = null
        unsupportedServer = false
        if (!isLive) {
            applyLoadedOptions(sampleStudentEnrollmentOptions(data))
            loading = false
            return@LaunchedEffect
        }
        when (val res = fetchStudentEnrollmentOptions(serverUrl, bearerToken.orEmpty())) {
            is KoApiResult.Success -> {
                applyLoadedOptions(res.value)
            }
            is KoApiResult.Failure -> {
                unsupportedServer = res.unsupported
                loadError = res.message
            }
        }
        loading = false
    }

    KoBottomSheet(onDismissRequest = { if (!submitting) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Minimalist sheet header
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "CONTINUING ENROLLMENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = options?.termLabel ?: data.term,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
                val subtitle = listOfNotNull(
                    options?.courseCode ?: data.program.takeIf { it.isNotBlank() },
                    options?.studentAcademicYear?.let { "Year $it" } ?: data.yearLevel.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            when {
                loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                        Text(
                            text = "Checking eligibility & curriculum subjects…",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                unsupportedServer -> {
                    val webUrl = data.enrollmentStatus.period.webEnrollmentUrl
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "This campus server handles continuing enrollment through the web portal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                        if (!webUrl.isNullOrBlank()) {
                            KoButton(
                                text = "Continue on Web Portal",
                                onClick = {
                                    onDismiss()
                                    onOpenWebUrl(webUrl)
                                },
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Medium,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        KoButton(
                            text = "Contact Registrar",
                            onClick = {
                                onDismiss()
                                onOpenHelpDesk()
                            },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Small,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                loadError != null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = loadError ?: "Unable to load enrollment options right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.error,
                        )
                        KoButton(
                            text = "Contact Registrar",
                            onClick = {
                                onDismiss()
                                onOpenHelpDesk()
                            },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Small,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                options != null -> {
                    val opt = options!!
                    if (!opt.canSubmit) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = opt.enrollmentStatus.message.ifBlank {
                                    "Online subject selection is currently unavailable for your account. Please coordinate with your Department Head or Registrar."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                            KoButton(
                                text = "Message Registrar",
                                onClick = {
                                    onDismiss()
                                    onOpenHelpDesk()
                                },
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Medium,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        val summary = remember(opt.subjects, selectedIds, opt.miscellaneousFee) {
                            computeContinuingEnrollmentSummary(opt.subjects, selectedIds, opt.miscellaneousFee)
                        }
                        val exceedsUnitCap = summary.totalUnits > opt.maxUnits
                        val visibleSubjects = remember(opt.subjects, filter) {
                            when (filter) {
                                EnrollmentSubjectFilter.Recommended -> opt.subjects.filter { it.recommended }
                                EnrollmentSubjectFilter.Eligible -> opt.subjects.filter { it.prerequisitesMet }
                                EnrollmentSubjectFilter.All -> opt.subjects
                            }
                        }

                        // Minimalist hairline summary strip (tabular numbers)
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "SELECTED LOAD",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = "${summary.totalUnits} / ${opt.maxUnits} units · ${summary.selectedCount} subj",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (exceedsUnitCap) colors.error else colors.onSurface,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "EST. ASSESSMENT",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = formatEnrollmentCurrency(summary.estimatedTuition, opt.currency),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.onSurface,
                                )
                                if (opt.miscellaneousFee > 0.0) {
                                    Text(
                                        text = "incl. ${formatEnrollmentCurrency(opt.miscellaneousFee, opt.currency)} misc",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        // Minimalist underline filter tabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            EnrollmentSubjectFilter.entries.forEach { tab ->
                                val isSelected = filter == tab
                                val count = when (tab) {
                                    EnrollmentSubjectFilter.Recommended -> opt.subjects.count { it.recommended }
                                    EnrollmentSubjectFilter.Eligible -> opt.subjects.count { it.prerequisitesMet }
                                    EnrollmentSubjectFilter.All -> opt.subjects.size
                                }
                                Column(
                                    modifier = Modifier
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            filter = tab
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = "${tab.label} ($count)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(if (isSelected) 24.dp else 0.dp)
                                            .height(2.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) colors.primary else colors.surface),
                                    )
                                }
                            }
                        }

                        // Scrollable minimalist hairline subject checklist
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 290.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            if (visibleSubjects.isEmpty()) {
                                Text(
                                    text = "No subjects in this filter. Switch to Eligible or All to pick remaining curriculum subjects.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 16.dp),
                                )
                            } else {
                                visibleSubjects.forEachIndexed { idx, subject ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                                    }
                                    EnrollmentSubjectRow(
                                        subject = subject,
                                        selected = subject.id in selectedIds,
                                        currency = opt.currency,
                                        onToggle = {
                                            if (!subject.prerequisitesMet) return@EnrollmentSubjectRow
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedIds = if (subject.id in selectedIds) {
                                                selectedIds - subject.id
                                            } else {
                                                selectedIds + subject.id
                                            }
                                            submitError = null
                                        },
                                    )
                                }
                            }
                        }

                        // Optional advising remarks
                        KoTextField(
                            value = remarks,
                            onValueChange = { if (it.length <= 300) remarks = it },
                            placeholder = "Note for Dept Head (optional)",
                            singleLine = true,
                            cornerRadius = 14.dp,
                        )

                        if (exceedsUnitCap) {
                            Text(
                                text = "Selected load exceeds the ${opt.maxUnits}-unit cap. Deselect a subject or visit your Department Head for overload advising.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.error,
                            )
                        }

                        submitError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.error,
                            )
                        }

                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

                        val canTapSubmit = !submitting && selectedIds.isNotEmpty() && !exceedsUnitCap
                        KoButton(
                            text = if (submitting) {
                                "Submitting for Advising…"
                            } else {
                                "Submit ${summary.selectedCount} Subject${if (summary.selectedCount == 1) "" else "s"} for Advising"
                            },
                            onClick = {
                                if (!canTapSubmit) return@KoButton
                                scope.launch {
                                    submitting = true
                                    submitError = null
                                    if (!isLive) {
                                        val demoResult = StudentContinuingEnrollmentResult(
                                            enrollmentId = 999L,
                                            status = "Pending",
                                            subjectsCount = summary.selectedCount,
                                            totalUnits = summary.totalUnits,
                                            estimatedTuition = summary.estimatedTuition,
                                            estimatedTuitionFormatted = formatEnrollmentCurrency(summary.estimatedTuition, opt.currency),
                                            enrollmentStatus = opt.enrollmentStatus.copy(
                                                state = StudentEnrollmentState.InProgress,
                                                canSelfEnroll = false,
                                                headline = "Awaiting Dept Head Advising",
                                            ),
                                        )
                                        submitting = false
                                        onEnrolled(demoResult)
                                        return@launch
                                    }

                                    when (
                                        val res = submitStudentContinuingEnrollment(
                                            serverUrl = serverUrl,
                                            bearerToken = bearerToken.orEmpty(),
                                            subjectIds = selectedIds.toList(),
                                            academicYear = opt.studentAcademicYear,
                                            remarks = remarks.trim().takeIf { it.isNotEmpty() },
                                        )
                                    ) {
                                        is KoApiResult.Success -> {
                                            submitting = false
                                            onEnrolled(res.value)
                                        }
                                        is KoApiResult.Failure -> {
                                            submitting = false
                                            submitError = res.message
                                        }
                                    }
                                }
                            },
                            enabled = canTapSubmit,
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnrollmentSubjectRow(
    subject: StudentEnrollmentSubjectOption,
    selected: Boolean,
    currency: String,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val locked = !subject.prerequisitesMet
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (locked) 0.55f else 1f)
            .clickable(enabled = !locked, onClick = onToggle)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.size(22.dp),
            shape = CircleShape,
            color = when {
                locked -> colors.surfaceContainerHigh
                selected -> colors.primary
                else -> colors.surface
            },
            border = if (selected || locked) null else BorderStroke(1.5.dp, colors.outlineVariant),
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    locked -> Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Prerequisite required",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    selected -> Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = subject.code,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (locked) colors.onSurfaceVariant else colors.primary,
                )
                Text(
                    text = "${subject.units}u · Y${subject.academicYear} S${subject.semester}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
                if (subject.hasOpenClass && !locked) {
                    Text(
                        text = "· Open class",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.tertiary,
                    )
                }
            }
            Text(
                text = subject.title,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (locked && subject.missingPrerequisites.isNotEmpty()) {
                Text(
                    text = "Requires: ${subject.missingPrerequisites.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (subject.estimatedFee > 0.0) {
            Text(
                text = formatEnrollmentCurrency(subject.estimatedFee, currency),
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
            )
        }
    }
}

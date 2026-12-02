package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.ChecklistAttempt
import com.example.myapplication.portal.ChecklistSemesterGroup
import com.example.myapplication.portal.ChecklistSubject
import com.example.myapplication.portal.ChecklistSubjectStatus
import com.example.myapplication.portal.ChecklistYearGroup
import com.example.myapplication.portal.StudentChecklistData
import com.example.myapplication.ui.portal.BarMeter
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import kotlin.math.roundToInt

private enum class ChecklistStatusFilter(val label: String) {
    All("All"),
    Finished("Finished"),
    InProgress("In Progress"),
    Remaining("Remaining"),
}

internal fun matchesChecklistFilter(
    subject: ChecklistSubject,
    filter: String,
): Boolean = when (filter) {
    "Finished" -> subject.status == ChecklistSubjectStatus.Passed
    "In Progress" -> subject.status == ChecklistSubjectStatus.InProgress
    "Remaining" -> subject.status != ChecklistSubjectStatus.Passed &&
        subject.status != ChecklistSubjectStatus.InProgress
    else -> true
}

/**
 * Curriculum checklist section inside the Student Grades screen, mirroring the web
 * `students/show.tsx` checklist: overall/year/semester GWA summaries, year-level tabs,
 * status filter chips, subject grade & status badges, transferee equivalents, and
 * expandable retake history.
 */
@Composable
fun StudentChecklistView(
    checklist: StudentChecklistData,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    if (checklist.isEmpty) {
        InfoNote(
            "Your curriculum checklist isn't available yet. Pull to refresh once your program curriculum is assigned.",
        )
        return
    }

    var selectedYear by rememberSaveable { mutableStateOf<Int?>(null) }
    var statusFilter by rememberSaveable { mutableStateOf(ChecklistStatusFilter.All) }
    var expandedSubjectKey by rememberSaveable { mutableStateOf<String?>(null) }

    val summary = checklist.summary
    val remainingCount = summary.notCompletedSubjects + summary.failedSubjects + summary.droppedSubjects

    val visibleYears = remember(checklist.years, selectedYear, statusFilter) {
        val yearScoped = if (selectedYear == null) {
            checklist.years
        } else {
            checklist.years.filter { it.year == selectedYear }
        }
        yearScoped.mapNotNull { yearGroup ->
            val filteredSemesters = yearGroup.semesters.mapNotNull { semGroup ->
                val filteredSubjects = semGroup.subjects.filter {
                    matchesChecklistFilter(it, statusFilter.label)
                }
                if (filteredSubjects.isEmpty()) null else semGroup.copy(subjects = filteredSubjects)
            }
            if (filteredSemesters.isEmpty()) null else yearGroup.copy(semesters = filteredSemesters)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Overall GWA & curriculum progress summary card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OVERALL CHECKLIST GWA",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = summary.overallGwa ?: "—",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = checklist.grading.scaleLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                    }
                    StatusPill(
                        text = "${summary.progressPercentage.roundToInt()}% done",
                        tone = if (summary.completedSubjects > 0) StatusTone.Success else StatusTone.Neutral,
                        icon = Icons.Outlined.CheckCircle,
                    )
                }

                Spacer(Modifier.height(10.dp))
                BarMeter(progress = checklist.progressFraction, height = 7.dp)
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${summary.completedSubjects}/${summary.totalSubjects} subjects finished",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = "${summary.completedUnits}/${summary.totalUnits} units earned",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                }
            }
        }

        // Status filter chips (All / Finished / In Progress / Remaining)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val counts = mapOf(
                ChecklistStatusFilter.All to summary.totalSubjects,
                ChecklistStatusFilter.Finished to summary.completedSubjects,
                ChecklistStatusFilter.InProgress to summary.inProgressSubjects,
                ChecklistStatusFilter.Remaining to remainingCount,
            )
            ChecklistStatusFilter.entries.forEach { filter ->
                val count = counts[filter] ?: 0
                ChecklistFilterChip(
                    label = "${filter.label} ($count)",
                    selected = statusFilter == filter,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        statusFilter = filter
                    },
                )
            }
        }

        // Year-level tabs (All Years + 1st Year, 2nd Year, ...)
        if (checklist.years.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ChecklistYearChip(
                    label = "All Years",
                    selected = selectedYear == null,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedYear = null
                    },
                )
                checklist.years.forEach { yearGroup ->
                    ChecklistYearChip(
                        label = yearGroup.label,
                        selected = selectedYear == yearGroup.year,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedYear = yearGroup.year
                        },
                    )
                }
            }
        }

        if (visibleYears.isEmpty()) {
            InfoNote(
                when (statusFilter) {
                    ChecklistStatusFilter.Finished -> "No finished subjects match this filter yet."
                    ChecklistStatusFilter.InProgress -> "No subjects are currently in progress for this selection."
                    ChecklistStatusFilter.Remaining -> "All subjects in this selection are finished or in progress."
                    ChecklistStatusFilter.All -> "No curriculum subjects found for this selection."
                },
            )
        } else {
            visibleYears.forEach { yearGroup ->
                ChecklistYearSection(
                    yearGroup = yearGroup,
                    expandedSubjectKey = expandedSubjectKey,
                    onToggleSubject = { key ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        expandedSubjectKey = if (expandedSubjectKey == key) null else key
                    },
                )
            }
        }
    }
}

@Composable
private fun ChecklistFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = if (selected) CircleShape else RoundedCornerShape(14.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ChecklistYearChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        modifier = Modifier.defaultMinSize(minHeight = 36.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ChecklistYearSection(
    yearGroup: ChecklistYearGroup,
    expandedSubjectKey: String?,
    onToggleSubject: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Year header & Year GWA strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = yearGroup.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground,
                )
                Text(
                    text = "${yearGroup.completedSubjects}/${yearGroup.totalSubjects} passed · ${yearGroup.completedUnits}/${yearGroup.totalUnits} units",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (yearGroup.gwa != null) {
                StatusPill(
                    text = "GWA ${yearGroup.gwa}",
                    tone = StatusTone.Primary,
                )
            }
        }

        yearGroup.semesters.forEach { semesterGroup ->
            ChecklistSemesterCard(
                year = yearGroup.year,
                semesterGroup = semesterGroup,
                expandedSubjectKey = expandedSubjectKey,
                onToggleSubject = onToggleSubject,
            )
        }
    }
}

@Composable
private fun ChecklistSemesterCard(
    year: Int,
    semesterGroup: ChecklistSemesterGroup,
    expandedSubjectKey: String?,
    onToggleSubject: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    GroupedCard {
        // Semester header matching web CardHeader
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = semesterGroup.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    text = "${semesterGroup.gradedSubjects}/${semesterGroup.totalSubjects} graded · ${semesterGroup.gradedUnits}/${semesterGroup.totalUnits}u",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (semesterGroup.gwa != null) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface,
                ) {
                    Text(
                        text = "GWA ${semesterGroup.gwa}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        semesterGroup.subjects.forEachIndexed { index, subject ->
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            val subjectKey = "$year-${semesterGroup.semester}-${subject.id}-${subject.code}-$index"
            ChecklistSubjectRow(
                subject = subject,
                expanded = expandedSubjectKey == subjectKey,
                onToggle = { onToggleSubject(subjectKey) },
            )
        }
    }
}

@Composable
private fun ChecklistSubjectRow(
    subject: ChecklistSubject,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hasExtraDetails = subject.history.size > 1 ||
        !subject.remarks.isNullOrBlank() ||
        !subject.schoolName.isNullOrBlank() ||
        !subject.schoolYear.isNullOrBlank()

    val (badgeBg, badgeFg) = when (subject.status) {
        ChecklistSubjectStatus.Passed -> colors.tertiaryContainer to colors.onTertiaryContainer
        ChecklistSubjectStatus.Failed, ChecklistSubjectStatus.Dropped -> colors.errorContainer to colors.onErrorContainer
        ChecklistSubjectStatus.Incomplete -> colors.secondaryContainer to colors.onSecondaryContainer
        ChecklistSubjectStatus.InProgress -> colors.primaryContainer to colors.onPrimaryContainer
        ChecklistSubjectStatus.NotCompleted -> colors.surfaceContainerHigh to colors.onSurfaceVariant
    }

    val statusTone = when (subject.status) {
        ChecklistSubjectStatus.Passed -> StatusTone.Success
        ChecklistSubjectStatus.Failed, ChecklistSubjectStatus.Dropped -> StatusTone.Error
        ChecklistSubjectStatus.Incomplete -> StatusTone.Warning
        ChecklistSubjectStatus.InProgress -> StatusTone.Primary
        ChecklistSubjectStatus.NotCompleted -> StatusTone.Neutral
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = KoMotion.spatial,
        label = "checklistSubjectExpand",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (hasExtraDetails) Modifier.clickable(onClick = onToggle) else Modifier)
            .animateContentSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = SquircleShape,
                color = badgeBg,
                contentColor = badgeFg,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (!subject.grade.isNullOrBlank()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = subject.grade!!,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!subject.equivalentGrade.isNullOrBlank()) {
                                Text(
                                    text = subject.equivalentGrade!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg.copy(alpha = 0.8f),
                                    maxLines = 1,
                                )
                            }
                        }
                    } else if (subject.status == ChecklistSubjectStatus.InProgress) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "In progress",
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = subject.code,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                    Text(
                        text = "· ${subject.units}u",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (!subject.classification.equals("internal", ignoreCase = true)) {
                        Surface(
                            shape = CircleShape,
                            color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        ) {
                            Text(
                                text = formatClassificationLabel(subject.classification),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                            )
                        }
                    }
                    if (subject.retakeCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                        ) {
                            Text(
                                text = if (subject.retakeCount == 1) "1 retake" else "${subject.retakeCount} retakes",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = subject.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusPill(
                        text = subject.status.label,
                        tone = statusTone,
                    )
                    if (!subject.schoolYear.isNullOrBlank()) {
                        val semText = subject.semesterTaken?.let { " · Sem $it" }.orEmpty()
                        Text(
                            text = "SY ${subject.schoolYear}$semText",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (hasExtraDetails) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse subject details" else "Expand subject details",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation),
                )
            }
        }

        AnimatedVisibility(visible = expanded && hasExtraDetails) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!subject.remarks.isNullOrBlank()) {
                        Text(
                            text = "Remarks: ${subject.remarks}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface,
                        )
                    }

                    if (!subject.schoolName.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            val extInfo = listOfNotNull(
                                subject.externalSubjectCode,
                                subject.externalSubjectTitle,
                            ).joinToString(" — ")
                            Text(
                                text = if (extInfo.isNotBlank()) {
                                    "Credited from ${subject.schoolName} ($extInfo)"
                                } else {
                                    "Credited from ${subject.schoolName}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    if (subject.history.size > 1) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Attempt history",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        subject.history.forEach { attempt ->
                            ChecklistAttemptRow(attempt = attempt)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistAttemptRow(attempt: ChecklistAttempt) {
    val colors = MaterialTheme.colorScheme
    val gradeColor = when (attempt.status) {
        ChecklistSubjectStatus.Passed -> colors.tertiary
        ChecklistSubjectStatus.Failed, ChecklistSubjectStatus.Dropped -> colors.error
        else -> colors.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurfaceVariant,
        ) {
            Text(
                text = "Take ${attempt.takeNumber}",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            val termParts = listOfNotNull(
                attempt.schoolYear?.let { "SY $it" },
                attempt.semester?.let { "Sem $it" },
            ).joinToString(" · ")
            Text(
                text = termParts.ifEmpty { attempt.status.label },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!attempt.remarks.isNullOrBlank()) {
                Text(
                    text = attempt.remarks!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = attempt.grade ?: "—",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = gradeColor,
        )
    }
}

private fun formatClassificationLabel(raw: String): String =
    raw.replace('_', ' ')
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { ch -> ch.uppercaseChar() }
        }

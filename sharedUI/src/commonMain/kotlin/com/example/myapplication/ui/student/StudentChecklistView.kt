package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.ChecklistAttempt
import com.example.myapplication.portal.ChecklistSemesterGroup
import com.example.myapplication.portal.ChecklistSubject
import com.example.myapplication.portal.ChecklistSubjectStatus
import com.example.myapplication.portal.ChecklistYearGroup
import com.example.myapplication.portal.StudentChecklistData
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class ChecklistStatusFilter(
    val shortLabel: String,
    val matchKey: String,
) {
    All("All", "All"),
    Finished("Passed", "Finished"),
    InProgress("Ongoing", "In Progress"),
    Remaining("Pending", "Remaining"),
}

private data class ChecklistFilterState(
    val year: Int?,
    val status: ChecklistStatusFilter,
    val query: String,
)

internal fun matchesChecklistFilter(
    subject: ChecklistSubject,
    filter: String,
): Boolean = when (filter) {
    "Finished", "Done", "Passed" -> subject.status == ChecklistSubjectStatus.Passed
    "In Progress", "Ongoing", "Now" -> subject.status == ChecklistSubjectStatus.InProgress
    "Remaining", "Left", "Pending" -> subject.status != ChecklistSubjectStatus.Passed &&
        subject.status != ChecklistSubjectStatus.InProgress
    else -> true
}

internal fun hasMeaningfulChecklistDetails(subject: ChecklistSubject): Boolean {
    if (subject.history.size > 1) return true
    if (!subject.schoolName.isNullOrBlank()) return true
    if (!subject.externalSubjectCode.isNullOrBlank() || !subject.externalSubjectTitle.isNullOrBlank()) return true
    val cleanRemarks = subject.remarks?.trim().orEmpty()
    return cleanRemarks.isNotEmpty() && !cleanRemarks.equals(subject.status.label, ignoreCase = true)
}

/**
 * Compact Academic Ledger style for the Student Curriculum Checklist:
 * - Dense, high-scannability transcript rows (~54dp) with color-coded left status bars and
 *   right-aligned tabular grade pills so 6-8 subjects read at a single glance
 * - Single slim summary strip with M3 Expressive wavy progress track & morphing search toggle
 * - Edge-to-edge morphing 4-segment status bar (zero horizontal clipping) + compact year pills
 *   embedding per-year GWAs
 * - Spring-animated sequence transitions, morphing grade pills on expand, and timeline retake history
 */
@Composable
fun StudentChecklistView(
    checklist: StudentChecklistData,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current

    if (checklist.isEmpty) {
        InfoNote(
            "Your curriculum checklist isn't available yet. Pull to refresh once your program curriculum is assigned.",
        )
        return
    }

    var selectedYear by rememberSaveable { mutableStateOf<Int?>(null) }
    var statusFilter by rememberSaveable { mutableStateOf(ChecklistStatusFilter.All) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var expandedSubjectKey by rememberSaveable { mutableStateOf<String?>(null) }
    val initialCollapsedKeys = remember(checklist.years) {
        if (checklist.years.size <= 1) {
            emptyList()
        } else {
            val activeYear = checklist.years.firstOrNull { yg ->
                yg.semesters.any { sg ->
                    sg.subjects.any { it.status == ChecklistSubjectStatus.InProgress }
                }
            }?.year ?: checklist.years.maxOfOrNull { it.year }
            checklist.years
                .filter { it.year != activeYear }
                .flatMap { yg -> yg.semesters.map { sg -> "${yg.year}-${sg.semester}" } }
        }
    }
    var collapsedSemesterKeys by rememberSaveable(checklist.years.size) {
        mutableStateOf(initialCollapsedKeys)
    }

    val summary = checklist.summary
    val remainingCount = summary.notCompletedSubjects + summary.failedSubjects + summary.droppedSubjects

    val filterState = ChecklistFilterState(
        year = selectedYear,
        status = statusFilter,
        query = searchQuery.trim(),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Compact Ledger Summary Strip (GWA + completion % + units + wavy track + search)
        CompactChecklistSummaryStrip(
            checklist = checklist,
            showSearch = showSearch,
            onToggleSearch = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                showSearch = !showSearch
                if (!showSearch) searchQuery = ""
            },
        )

        // 2. Collapsible Search Input
        AnimatedVisibility(
            visible = showSearch,
            enter = fadeIn(tween(180)) + expandVertically(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f),
            ),
            exit = fadeOut(tween(120)) + shrinkVertically(
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
            ),
        ) {
            KoTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Filter by code or subject title…",
                leadingIcon = Icons.Outlined.Search,
                trailing = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                } else {
                    null
                },
            )
        }

        // 3. Full-width Morphing 4-Segment Status Strip (hidden when 100% of curriculum is already passed)
        val hasMultipleStatusBuckets = summary.inProgressSubjects > 0 || remainingCount > 0 || summary.completedSubjects == 0
        if (hasMultipleStatusBuckets) {
            CompactStatusSegmentedBar(
                selected = statusFilter,
                counts = mapOf(
                    ChecklistStatusFilter.All to summary.totalSubjects,
                    ChecklistStatusFilter.Finished to summary.completedSubjects,
                    ChecklistStatusFilter.InProgress to summary.inProgressSubjects,
                    ChecklistStatusFilter.Remaining to remainingCount,
                ),
                onSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    statusFilter = it
                },
            )
        }

        // 4. Compact Year Tabs with inline Year GWA badges
        if (checklist.years.size > 1) {
            CompactYearPillRow(
                years = checklist.years,
                selectedYear = selectedYear,
                onSelect = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedYear = it
                },
            )
        }

        // 5. Animated Sequence Ledger Cards
        AnimatedContent(
            targetState = filterState,
            transitionSpec = {
                (
                    fadeIn(tween(200)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 380f,
                            ),
                        ) { fullHeight -> (fullHeight / 20).coerceAtMost(40) }
                    ) togetherWith fadeOut(tween(110))
            },
            label = "compactChecklistContent",
        ) { activeState ->
            val visibleGroups = remember(checklist.years, activeState) {
                val yearScoped = if (activeState.year == null) {
                    checklist.years
                } else {
                    checklist.years.filter { it.year == activeState.year }
                }
                val q = activeState.query.lowercase()
                buildList<Pair<ChecklistYearGroup, ChecklistSemesterGroup>> {
                    yearScoped.forEach { yearGroup ->
                        yearGroup.semesters.forEach { semGroup ->
                            val filteredSubjects = semGroup.subjects.filter { subj ->
                                matchesChecklistFilter(subj, activeState.status.matchKey) &&
                                    (
                                        q.isEmpty() ||
                                            subj.code.lowercase().contains(q) ||
                                            subj.title.lowercase().contains(q)
                                        )
                            }
                            if (filteredSubjects.isNotEmpty()) {
                                add(yearGroup to semGroup.copy(subjects = filteredSubjects))
                            }
                        }
                    }
                }
            }

            if (visibleGroups.isEmpty()) {
                InfoNote(
                    when {
                        activeState.query.isNotEmpty() -> "No subjects match \"${activeState.query}\"."
                        activeState.status == ChecklistStatusFilter.Finished -> "No finished subjects in this selection yet."
                        activeState.status == ChecklistStatusFilter.InProgress -> "No subjects currently in progress here."
                        activeState.status == ChecklistStatusFilter.Remaining -> "All subjects in this selection are done or ongoing."
                        else -> "No curriculum subjects found."
                    },
                )
            } else {
                val forceExpanded = activeState.query.isNotEmpty() || activeState.status != ChecklistStatusFilter.All || activeState.year != null
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    visibleGroups.forEachIndexed { idx, (yearGroup, semGroup) ->
                        val semKey = "${yearGroup.year}-${semGroup.semester}"
                        CompactStaggerReveal(index = idx) {
                            CompactLedgerSemesterCard(
                                yearGroup = yearGroup,
                                semesterGroup = semGroup,
                                showYearPrefix = activeState.year == null && checklist.years.size > 1,
                                collapsed = !forceExpanded && (semKey in collapsedSemesterKeys),
                                onToggleCollapse = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    collapsedSemesterKeys = if (semKey in collapsedSemesterKeys) {
                                        collapsedSemesterKeys - semKey
                                    } else {
                                        collapsedSemesterKeys + semKey
                                    }
                                },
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
        }
    }
}

@Composable
private fun CompactChecklistSummaryStrip(
    checklist: StudentChecklistData,
    showSearch: Boolean,
    onToggleSearch: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val summary = checklist.summary
    val percentInt = summary.progressPercentage.roundToInt()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Overall GWA compact figure
                Column {
                    Text(
                        text = "OVERALL GWA",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = colors.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = summary.overallGwa ?: "—",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = checklist.grading.scaleLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))
                VerticalDivider(
                    color = colors.outlineVariant.copy(alpha = 0.55f),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                Spacer(Modifier.width(12.dp))

                // Progress figure + units
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$percentInt%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.primary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${summary.completedUnits}/${summary.totalUnits}u",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onSurface,
                        )
                    }
                    Text(
                        text = "${summary.completedSubjects}/${summary.totalSubjects} finished" +
                            if (summary.inProgressUnits > 0) " · +${summary.inProgressUnits}u now" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (summary.totalSubjects >= 4) {
                    val searchCorner by animateDpAsState(
                        targetValue = if (showSearch) 17.dp else 11.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                        label = "compactSearchCorner",
                    )
                    val searchBg by animateColorAsState(
                        targetValue = if (showSearch) colors.primaryContainer else colors.surfaceContainerHigh,
                        animationSpec = KoMotion.color,
                        label = "compactSearchBg",
                    )
                    val searchFg by animateColorAsState(
                        targetValue = if (showSearch) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        animationSpec = KoMotion.color,
                        label = "compactSearchFg",
                    )
                    Surface(
                        onClick = onToggleSearch,
                        shape = RoundedCornerShape(searchCorner),
                        color = searchBg,
                        contentColor = searchFg,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showSearch) Icons.Outlined.Close else Icons.Outlined.Search,
                                contentDescription = if (showSearch) "Hide search" else "Search subjects",
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }

            // Expressive wavy progress track (thin & clean)
            KoProgressTrack(
                progress = checklist.progressFraction,
                color = colors.primary,
                trackColor = colors.surfaceContainerHighest,
            )
        }
    }
}

@Composable
private fun CompactStatusSegmentedBar(
    selected: ChecklistStatusFilter,
    counts: Map<ChecklistStatusFilter, Int>,
    onSelect: (ChecklistStatusFilter) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerHigh.copy(alpha = 0.7f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            ChecklistStatusFilter.entries.forEach { item ->
                val isSelected = item == selected
                val count = counts[item] ?: 0
                val interactionSource = remember { MutableInteractionSource() }
                val scale = pressScale(interactionSource, pressedScale = 0.96f)
                val corner by animateDpAsState(
                    targetValue = if (isSelected) 16.dp else 10.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
                    label = "statusSegCorner",
                )
                val bg by animateColorAsState(
                    targetValue = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh.copy(alpha = 0f),
                    animationSpec = KoMotion.color,
                    label = "statusSegBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    animationSpec = KoMotion.color,
                    label = "statusSegFg",
                )

                Surface(
                    onClick = { onSelect(item) },
                    interactionSource = interactionSource,
                    shape = RoundedCornerShape(corner),
                    color = bg,
                    contentColor = fg,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 36.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.shortLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = fg.copy(alpha = if (isSelected) 0.9f else 0.7f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactYearPillRow(
    years: List<ChecklistYearGroup>,
    selectedYear: Int?,
    onSelect: (Int?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CompactYearChip(
            label = "All Years",
            gwa = null,
            selected = selectedYear == null,
            onClick = { onSelect(null) },
        )
        years.forEach { yearGroup ->
            CompactYearChip(
                label = yearGroup.label,
                gwa = yearGroup.gwa,
                selected = selectedYear == yearGroup.year,
                onClick = { onSelect(yearGroup.year) },
            )
        }
    }
}

@Composable
private fun CompactYearChip(
    label: String,
    gwa: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource, pressedScale = 0.96f)
    val corner by animateDpAsState(
        targetValue = if (selected) 18.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
        label = "yearPillCorner",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
        animationSpec = KoMotion.color,
        label = "yearPillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = KoMotion.color,
        label = "yearPillFg",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .defaultMinSize(minHeight = 32.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                maxLines = 1,
            )
            if (!gwa.isNullOrBlank()) {
                Text(
                    text = "· $gwa",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = fg.copy(alpha = 0.8f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CompactStaggerReveal(
    index: Int,
    content: @Composable () -> Unit,
) {
    var visible by remember(index) { mutableStateOf(false) }
    LaunchedEffect(index) {
        delay((index.coerceAtMost(5) * 35L))
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 190),
        label = "compactStaggerAlpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 14f,
        animationSpec = KoMotion.spatial,
        label = "compactStaggerOffset",
    )
    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetY
        },
    ) {
        content()
    }
}

@Composable
private fun CompactLedgerSemesterCard(
    yearGroup: ChecklistYearGroup,
    semesterGroup: ChecklistSemesterGroup,
    showYearPrefix: Boolean,
    collapsed: Boolean,
    onToggleCollapse: () -> Unit,
    expandedSubjectKey: String?,
    onToggleSubject: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (collapsed) -90f else 0f,
        animationSpec = KoMotion.spatial,
        label = "compactSemChevron",
    )
    val passedInSem = remember(semesterGroup.subjects) {
        semesterGroup.subjects.count { it.status == ChecklistSubjectStatus.Passed }
    }
    val headerTitle = if (showYearPrefix) {
        "${yearGroup.label} · ${semesterGroup.label}"
    } else {
        semesterGroup.label
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.animateContentSize(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f),
            ),
        ) {
            // Compact tinted ledger header band
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerHigh.copy(alpha = 0.55f))
                    .clickable(onClick = onToggleCollapse)
                    .padding(horizontal = 13.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$passedInSem/${semesterGroup.subjects.size} · ${semesterGroup.totalUnits}u",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.onSurfaceVariant,
                )
                if (!semesterGroup.gwa.isNullOrBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                    ) {
                        Text(
                            text = semesterGroup.gwa!!,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = if (collapsed) "Expand semester" else "Collapse semester",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier
                        .size(17.dp)
                        .rotate(chevronRotation),
                )
            }

            AnimatedVisibility(
                visible = !collapsed,
                enter = fadeIn(tween(160)) + expandVertically(
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 400f),
                ),
                exit = fadeOut(tween(110)) + shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
                ),
            ) {
                Column {
                    semesterGroup.subjects.forEachIndexed { index, subject ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(horizontal = 13.dp),
                            )
                        }
                        val subjectKey = "${yearGroup.year}-${semesterGroup.semester}-${subject.id}-${subject.code}-$index"
                        CompactLedgerSubjectRow(
                            subject = subject,
                            expanded = expandedSubjectKey == subjectKey,
                            onToggle = { onToggleSubject(subjectKey) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactLedgerSubjectRow(
    subject: ChecklistSubject,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val hasExtraDetails = remember(subject) { hasMeaningfulChecklistDetails(subject) }
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (hasExtraDetails) pressScale(interactionSource, pressedScale = 0.988f) else 1f

    val accentColor = when (subject.status) {
        ChecklistSubjectStatus.Passed -> colors.tertiary
        ChecklistSubjectStatus.Failed, ChecklistSubjectStatus.Dropped -> colors.error
        ChecklistSubjectStatus.Incomplete -> colors.secondary
        ChecklistSubjectStatus.InProgress -> colors.primary
        ChecklistSubjectStatus.NotCompleted -> colors.outlineVariant
    }

    val (gradeBg, gradeFg) = when (subject.status) {
        ChecklistSubjectStatus.Passed -> colors.tertiaryContainer to colors.onTertiaryContainer
        ChecklistSubjectStatus.Failed, ChecklistSubjectStatus.Dropped -> colors.errorContainer to colors.onErrorContainer
        ChecklistSubjectStatus.Incomplete -> colors.secondaryContainer to colors.onSecondaryContainer
        ChecklistSubjectStatus.InProgress -> colors.primaryContainer to colors.onPrimaryContainer
        ChecklistSubjectStatus.NotCompleted -> colors.surfaceContainerHigh to colors.onSurfaceVariant
    }

    val pillCorner by animateDpAsState(
        targetValue = if (expanded) 16.dp else 9.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
        label = "ledgerGradeMorph",
    )
    val barWidth by animateDpAsState(
        targetValue = if (expanded) 4.5.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "ledgerBarMorph",
    )
    val rowBg by animateColorAsState(
        targetValue = if (expanded) colors.surfaceContainerHigh.copy(alpha = 0.42f) else colors.surfaceContainerLow.copy(alpha = 0f),
        animationSpec = KoMotion.color,
        label = "ledgerRowTint",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = KoMotion.spatial,
        label = "ledgerRowChevron",
    )

    val gradeLabel = when {
        !subject.grade.isNullOrBlank() -> subject.grade!!
        subject.status == ChecklistSubjectStatus.InProgress -> "Now"
        else -> "—"
    }

    val subStatusHint = when {
        !subject.equivalentGrade.isNullOrBlank() -> "Eq ${subject.equivalentGrade}"
        subject.status == ChecklistSubjectStatus.Failed -> "Failed"
        subject.status == ChecklistSubjectStatus.Dropped -> "Dropped"
        subject.status == ChecklistSubjectStatus.Incomplete -> "INC"
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (hasExtraDetails) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onToggle,
                    )
                } else {
                    Modifier
                },
            )
            .animateContentSize(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f),
            )
            .padding(horizontal = 13.dp, vertical = 9.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Left color-coded status accent bar
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(28.dp)
                    .clip(CircleShape)
                    .background(accentColor),
            )

            Spacer(Modifier.width(10.dp))

            // Compact 2-line subject info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = subject.code,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.primary,
                        maxLines = 1,
                    )
                    Text(
                        text = "· ${subject.units}u",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                    if (!subject.classification.equals("internal", ignoreCase = true)) {
                        CompactInlineTag(
                            text = formatClassificationLabel(subject.classification),
                            containerColor = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        )
                    }
                    if (subject.retakeCount > 0) {
                        CompactInlineTag(
                            text = if (subject.retakeCount == 1) "1 retake" else "${subject.retakeCount} retakes",
                            containerColor = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subject.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.onSurface,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            // Right-aligned tabular grade pill (+ subtle micro-hint if failed/INC/eq)
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(pillCorner),
                    color = gradeBg,
                    contentColor = gradeFg,
                    modifier = Modifier.defaultMinSize(minWidth = 52.dp),
                ) {
                    Text(
                        text = gradeLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                if (subStatusHint != null) {
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = subStatusHint,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = accentColor,
                        maxLines = 1,
                    )
                }
            }

            if (hasExtraDetails) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse subject details" else "Expand subject details",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronRotation),
                )
            }
        }

        AnimatedVisibility(
            visible = expanded && hasExtraDetails,
            enter = fadeIn(tween(180)) + expandVertically(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
            ),
            exit = fadeOut(tween(110)) + shrinkVertically(
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
            ),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 13.dp),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainer,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val metaLine = buildList {
                        if (!subject.schoolYear.isNullOrBlank()) {
                            val semText = subject.semesterTaken?.let { " · Sem $it" }.orEmpty()
                            add("SY ${subject.schoolYear}$semText")
                        }
                        val cleanRemarks = subject.remarks?.trim().orEmpty()
                        if (cleanRemarks.isNotEmpty() && !cleanRemarks.equals(subject.status.label, ignoreCase = true)) {
                            add(cleanRemarks)
                        }
                    }.joinToString(" · ")

                    if (metaLine.isNotEmpty()) {
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.onSurfaceVariant,
                        )
                    }

                    if (!subject.schoolName.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            val extInfo = listOfNotNull(
                                subject.externalSubjectCode,
                                subject.externalSubjectTitle,
                            ).joinToString(" — ")
                            Text(
                                text = if (extInfo.isNotBlank()) {
                                    "${subject.schoolName} ($extInfo)"
                                } else {
                                    "Credited from ${subject.schoolName}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurface,
                            )
                        }
                    }

                    if (subject.history.size > 1) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "ATTEMPTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.7.sp,
                                    fontSize = 10.sp,
                                ),
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Column {
                            subject.history.forEachIndexed { idx, attempt ->
                                CompactAttemptTimelineRow(
                                    attempt = attempt,
                                    isFirst = idx == 0,
                                    isLast = idx == subject.history.lastIndex,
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
private fun CompactInlineTag(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
        )
    }
}

@Composable
private fun CompactAttemptTimelineRow(
    attempt: ChecklistAttempt,
    isFirst: Boolean,
    isLast: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val nodeColor = when (attempt.status) {
        ChecklistSubjectStatus.Passed -> colors.tertiary
        ChecklistSubjectStatus.Failed, ChecklistSubjectStatus.Dropped -> colors.error
        ChecklistSubjectStatus.InProgress -> colors.primary
        else -> colors.outline
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .width(14.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .weight(1f)
                    .background(if (isFirst) colors.surfaceContainer.copy(alpha = 0f) else colors.outlineVariant.copy(alpha = 0.6f)),
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(nodeColor),
            )
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .weight(1f)
                    .background(if (isLast) colors.surfaceContainer.copy(alpha = 0f) else colors.outlineVariant.copy(alpha = 0.6f)),
            )
        }

        Spacer(Modifier.width(6.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Take ${attempt.takeNumber}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (attempt.isPrimary) colors.primary else colors.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            val termParts = listOfNotNull(
                attempt.schoolYear?.let { "SY $it" },
                attempt.semester?.let { "S$it" },
                attempt.remarks?.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            Text(
                text = termParts.ifEmpty { attempt.status.label },
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = attempt.grade ?: "—",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = nodeColor,
            )
        }
    }
}

private fun formatClassificationLabel(raw: String): String =
    raw.replace('_', ' ')
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { ch -> ch.uppercaseChar() }
        }

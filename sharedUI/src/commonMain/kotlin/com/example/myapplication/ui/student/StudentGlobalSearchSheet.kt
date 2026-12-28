package com.example.myapplication.ui.student

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape

/** Unified result categories mirroring `student/search/results.tsx` on the KoAkademy Web Portal. */
enum class StudentSearchCategory(val label: String) {
    All("All"),
    Classes("Classes"),
    Classwork("Classwork"),
    Schedule("Schedule"),
    Announcements("Announcements"),
    Documents("Documents"),
}

data class StudentSearchHit(
    val category: StudentSearchCategory,
    val title: String,
    val subtitle: String,
    val meta: String = "",
    val classId: Long? = null,
    val postId: Long? = null,
)

private val DefaultDocumentEntries = listOf(
    "PSA Birth Certificate" to "Required registrar identity document",
    "Form 137 / SF10" to "Permanent academic record",
    "Form 138 / Report Card" to "Latest senior high / previous term report card",
    "Certificate of Good Moral" to "Student conduct clearance document",
    "Transcript of Records (TOR)" to "Transfer / college academic transcript",
    "2x2 ID Photo" to "Student portal & campus ID photo",
)

/** Pure search engine across enrolled courses, weekly sessions, checklist, announcements, and documents. */
internal fun searchStudentPortal(
    data: StudentPortalData,
    query: String,
    category: StudentSearchCategory = StudentSearchCategory.All,
    maskSensitiveGrades: Boolean = false,
): List<StudentSearchHit> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    val hits = mutableListOf<StudentSearchHit>()

    if (category == StudentSearchCategory.All || category == StudentSearchCategory.Classes) {
        val searchableCourses = if (data.courses.isNotEmpty()) data.courses else data.previousTermCourses
        val isArchiveSearch = data.courses.isEmpty() && data.previousTermCourses.isNotEmpty()
        searchableCourses.forEach { course ->
            val hay = if (maskSensitiveGrades) {
                "${course.code} ${course.title} ${course.instructor}".lowercase()
            } else {
                "${course.code} ${course.title} ${course.instructor} ${course.finalGrade}".lowercase()
            }
            if (q in hay) {
                hits += StudentSearchHit(
                    category = StudentSearchCategory.Classes,
                    title = "${course.code} · ${course.title}",
                    subtitle = course.instructor,
                    meta = when {
                        isArchiveSearch -> "Past · ${course.units}u"
                        maskSensitiveGrades -> "${course.units}u"
                        else -> "${course.units}u · ${course.finalGrade}"
                    },
                    classId = course.id,
                )
            }
        }
        data.checklist.years.forEach { yr ->
            yr.semesters.forEach { sem ->
                sem.subjects.forEach { subj ->
                    val hay = "${subj.code} ${subj.title} ${subj.status.label}".lowercase()
                    if (q in hay && hits.none { it.category == StudentSearchCategory.Classes && it.title.startsWith(subj.code) }) {
                        hits += StudentSearchHit(
                            category = StudentSearchCategory.Classes,
                            title = "${subj.code} · ${subj.title}",
                            subtitle = "${yr.label} · ${sem.label}",
                            meta = subj.status.label,
                        )
                    }
                }
            }
        }
    }

    if (category == StudentSearchCategory.All || category == StudentSearchCategory.Classwork) {
        data.dueSoon.forEach { item ->
            val hay = "${item.title} ${item.subjectCode} ${item.section} ${item.type.label} ${item.dueDate.orEmpty()} ${item.dueAt.orEmpty()} due deadline assignment".lowercase()
            if (q in hay) {
                hits += StudentSearchHit(
                    category = StudentSearchCategory.Classwork,
                    title = item.title,
                    subtitle = "${item.subjectCode} · ${formatClassworkDueLabel(item.dueAt, item.dueDate, item.isOverdue)}",
                    meta = item.totalPoints?.let { "$it pts" } ?: item.type.label,
                    classId = item.classId,
                    postId = item.postId,
                )
            }
        }
    }

    if (category == StudentSearchCategory.All || category == StudentSearchCategory.Schedule) {
        data.courses.forEach { course ->
            course.sessions.forEach { session ->
                val hay = "${session.day.long} ${session.day.short} ${session.start} ${session.end} ${session.room} ${course.code} ${course.title}".lowercase()
                if (q in hay) {
                    hits += StudentSearchHit(
                        category = StudentSearchCategory.Schedule,
                        title = "${course.code} · ${session.day.short} ${session.start}–${session.end}",
                        subtitle = "${course.title} · ${session.room}",
                        meta = session.day.short,
                    )
                }
            }
        }
    }

    if (category == StudentSearchCategory.All || category == StudentSearchCategory.Announcements) {
        data.announcements.forEach { ann ->
            val hay = "${ann.source} ${ann.title} ${ann.body} ${ann.date}".lowercase()
            if (q in hay) {
                hits += StudentSearchHit(
                    category = StudentSearchCategory.Announcements,
                    title = ann.title,
                    subtitle = "${ann.source} · ${ann.body}",
                    meta = ann.date,
                )
            }
        }
    }

    if (category == StudentSearchCategory.All || category == StudentSearchCategory.Documents) {
        DefaultDocumentEntries.forEach { (docTitle, docDesc) ->
            val hay = "$docTitle $docDesc documents vault upload".lowercase()
            if (q in hay) {
                hits += StudentSearchHit(
                    category = StudentSearchCategory.Documents,
                    title = docTitle,
                    subtitle = docDesc,
                    meta = "Vault",
                )
            }
        }
    }

    return hits.take(30)
}

/**
 * Compact Material 3 Expressive search bar trigger placed at the top of Student Home.
 */
@Composable
internal fun StudentGlobalSearchTrigger(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
        shape = CircleShape,
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurfaceVariant,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(20.dp), tint = colors.primary)
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Search subjects, notices, docs…",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Material 3 Expressive Student Global Search sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StudentGlobalSearchSheet(
    data: StudentPortalData,
    onOpenTab: (PortalTab) -> Unit,
    onOpenDocuments: (() -> Unit)?,
    onDismiss: () -> Unit,
    maskSensitiveGrades: Boolean = false,
    onOpenClasswork: ((classId: Long, postId: Long?) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(StudentSearchCategory.All) }

    val hits = remember(data, query, category, maskSensitiveGrades) {
        searchStudentPortal(data, query, category, maskSensitiveGrades = maskSensitiveGrades)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = SquircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GLOBAL SEARCH",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = colors.primary,
                    )
                    Text(
                        text = "Find anything in your portal",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                placeholder = { Text("Course code, assignment, room, PSA…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear")
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
            )

            val visibleCategories = remember(data.isGraduated) {
                if (data.isGraduated) {
                    StudentSearchCategory.entries.filter {
                        it != StudentSearchCategory.Schedule && it != StudentSearchCategory.Classwork
                    }
                } else {
                    StudentSearchCategory.entries
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleCategories.forEach { cat ->
                    val selected = cat == category
                    val corner by animateDpAsState(
                        targetValue = if (selected) 20.dp else 12.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                        label = "searchCatCorner",
                    )
                    val bg by animateColorAsState(
                        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                        animationSpec = KoMotion.color,
                        label = "searchCatBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        animationSpec = KoMotion.color,
                        label = "searchCatFg",
                    )
                    Surface(
                        onClick = { category = cat },
                        shape = RoundedCornerShape(corner),
                        color = bg,
                        contentColor = fg,
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(cat.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when {
                    query.isBlank() -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainerHigh,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = SoftStarburstShape(),
                                    color = colors.secondaryContainer,
                                    contentColor = colors.onSecondaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Try searching for a subject, room, or document",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "Searches your enrolled classes, weekly timetable, curriculum checklist, announcements, and Documents Vault.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    hits.isEmpty() -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainerHigh,
                        ) {
                            Text(
                                text = "No matches for \"${query.trim()}\" in ${category.label}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }

                    else -> {
                        hits.forEach { hit ->
                            val icon: ImageVector = when (hit.category) {
                                StudentSearchCategory.Classes -> Icons.Outlined.MenuBook
                                StudentSearchCategory.Classwork -> Icons.AutoMirrored.Outlined.Assignment
                                StudentSearchCategory.Schedule -> Icons.Outlined.Event
                                StudentSearchCategory.Announcements -> Icons.Outlined.Campaign
                                StudentSearchCategory.Documents -> Icons.Outlined.FolderShared
                                StudentSearchCategory.All -> Icons.Outlined.Search
                            }
                            Surface(
                                onClick = {
                                    onDismiss()
                                    when (hit.category) {
                                        StudentSearchCategory.Classwork -> {
                                            val cid = hit.classId
                                            if (cid != null && onOpenClasswork != null) {
                                                onOpenClasswork(cid, hit.postId)
                                            } else {
                                                onOpenTab(PortalTab.StudentHome)
                                            }
                                        }
                                        StudentSearchCategory.Classes -> {
                                            val cid = hit.classId
                                            if (cid != null && onOpenClasswork != null && !data.isGraduated) {
                                                onOpenClasswork(cid, null)
                                            } else {
                                                onOpenTab(
                                                    if (data.isGraduated) PortalTab.StudentRecords else PortalTab.StudentGrades,
                                                )
                                            }
                                        }
                                        StudentSearchCategory.Schedule -> onOpenTab(
                                            if (data.isGraduated) PortalTab.StudentRecords else PortalTab.StudentSchedule,
                                        )
                                        StudentSearchCategory.Documents -> onOpenDocuments?.invoke()
                                        StudentSearchCategory.Announcements,
                                        StudentSearchCategory.All,
                                        -> Unit
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerHigh,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = SquircleShape,
                                        color = colors.primaryContainer,
                                        contentColor = colors.onPrimaryContainer,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = hit.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = hit.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (hit.meta.isNotBlank()) {
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = hit.meta,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary,
                                        )
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

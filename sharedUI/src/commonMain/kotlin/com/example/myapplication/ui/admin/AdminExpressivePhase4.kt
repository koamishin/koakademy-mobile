package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.AdminClassSnapshot
import com.example.myapplication.portal.AdminRosterLookup
import com.example.myapplication.portal.AdminStudentDossier
import com.example.myapplication.portal.AdminStudentHoldBadge
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.HapticPattern
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.placeAdminStudentHold
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.searchAdminClasses
import com.example.myapplication.ui.searchAdminStudents
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.ScheduleBlockShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

/**
 * Pure Material 3 Expressive Students Dossier & Live Classes Directory:
 * - Animated [AdminSegmentedCapsule] + spring [AnimatedContent] switcher
 * - Students: [NotchShape] cards with [SquircleShape] monogram, [SoftStarburstShape]/[CloverShape]
 *   clearance seals, and inline spring-expanded "Place Hold" drawer
 * - Classes: [ScheduleBlockShape] cards with animated capacity color spine & spring progress bar
 */
@Composable
fun AdminStudentsAndClassesSection(
    offlineRoster: List<AdminRosterLookup>,
    institution: InstitutionBrandConfig,
    authToken: String?,
    initialStudentQuery: String = "",
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var activeTab by remember { mutableStateOf("Students") }
    var studentQuery by remember(initialStudentQuery) { mutableStateOf(initialStudentQuery) }
    var classQuery by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val fallbackStudents = remember(offlineRoster) {
        offlineRoster.mapIndexed { idx, r ->
            AdminStudentDossier(
                id = "${idx + 1}",
                studentId = r.studentId,
                fullName = r.fullName,
                email = r.email,
                program = r.program,
                status = if (r.status == GateScanStatus.FinancialHold) "Hold" else "Enrolled",
                overallTuition = 28_500.0,
                balance = if (r.status == GateScanStatus.FinancialHold) 4_500.0 else 0.0,
                isCleared = r.status != GateScanStatus.FinancialHold,
                activeHolds = if (r.status == GateScanStatus.FinancialHold) {
                    listOf(AdminStudentHoldBadge("HOLD-1", "Pending Bursar Balance", "Accounting", "blocking"))
                } else {
                    emptyList()
                },
            )
        }
    }

    val fallbackClasses = remember {
        listOf(
            AdminClassSnapshot("1", "CS 204", "Data Structures & Algorithms", "BSCS-2A", "Prof. Marisol Cruz", "CS Lab 301", "Mon/Wed 9:00 AM–10:30 AM", 36, 40),
            AdminClassSnapshot("2", "IT 310", "Enterprise Network Security", "BSIT-3B", "Engr. Paolo Bautista", "Eng Hall 204", "Tue/Thu 1:00 PM–2:30 PM", 42, 42),
            AdminClassSnapshot("3", "ACT 401", "Auditing & Assurance", "BSA-4A", "Prof. Lorna Perez", "Room 208", "Mon/Wed/Fri 11:00 AM–12:00 PM", 28, 40),
        )
    }

    var students by remember { mutableStateOf(fallbackStudents) }
    var classes by remember { mutableStateOf(fallbackClasses) }
    var expandedHoldStudentId by remember { mutableStateOf<String?>(null) }
    var holdOffice by remember { mutableStateOf("registrar") }
    var holdTitle by remember { mutableStateOf("") }
    var holdReason by remember { mutableStateOf("") }

    fun runStudentSearch(query: String, prefixMessage: String? = null) {
        if (!isLive) {
            if (!prefixMessage.isNullOrBlank()) feedback = prefixMessage
            return
        }
        loading = true
        scope.launch {
            searchAdminStudents(institution.serverUrl, authToken.orEmpty(), query)
                .onSuccess {
                    students = it
                    feedback = prefixMessage?.let { p -> "$p · Found ${it.size} student(s)." }
                        ?: "Found ${it.size} student(s)."
                }
                .onFailure { err -> feedback = "Search failed: ${err.message}" }
            loading = false
        }
    }

    LaunchedEffect(isLive, initialStudentQuery) {
        if (isLive) {
            searchAdminStudents(institution.serverUrl, authToken.orEmpty(), initialStudentQuery)
                .onSuccess { if (it.isNotEmpty() || initialStudentQuery.isNotBlank()) students = it }
            searchAdminClasses(institution.serverUrl, authToken.orEmpty(), "")
                .onSuccess { if (it.isNotEmpty()) classes = it }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AdminSegmentedCapsule(
            options = listOf(
                "Students" to students.size,
                "Classes" to classes.size,
            ),
            selectedKey = activeTab,
            onSelect = { activeTab = it },
        )

        AnimatedVisibility(
            visible = feedback != null,
            enter = fadeIn() + expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)),
            exit = fadeOut() + shrinkVertically(),
        ) {
            feedback?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer,
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                (fadeIn(spring(stiffness = 420f)) + slideInVertically(spring(dampingRatio = 0.8f, stiffness = 360f)) { it / 10 }) togetherWith
                    (fadeOut(spring(stiffness = 500f)) + slideOutVertically(spring(stiffness = 460f)) { -it / 10 })
            },
            label = "directoryTab",
        ) { tab ->
            if (tab == "Students") {
                val displayedStudents = if (isLive || studentQuery.isBlank()) {
                    students
                } else {
                    students.filter {
                        it.fullName.contains(studentQuery, true) ||
                            it.studentId.contains(studentQuery, true) ||
                            it.email.contains(studentQuery, true) ||
                            it.program.contains(studentQuery, true)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            KoTextField(
                                value = studentQuery,
                                onValueChange = { studentQuery = it },
                                leadingIcon = Icons.Outlined.Search,
                                placeholder = "Search or scan student ID…",
                                singleLine = true,
                                cornerRadius = 999.dp,
                            )
                        }
                        AdminScanIconButton(
                            contentDescription = "Scan student QR or barcode to lookup dossier",
                            onClick = {
                                platformActions.scanStudentCode(
                                    title = "Scan Student Dossier",
                                    subtitle = "Scan student QR or barcode to view balance, clearance & holds",
                                    onScanned = { result ->
                                        scope.launch {
                                            val resolved = resolveScannedStudent(
                                                rawValue = result.rawValue,
                                                formatLabel = result.formatLabel,
                                                offlineRoster = offlineRoster,
                                                institution = institution,
                                                authToken = authToken,
                                            )
                                            val q = resolved?.dossierQuery ?: result.rawValue.trim()
                                            studentQuery = q
                                            platformActions.performHapticFeedback(HapticPattern.Success)
                                            val note = resolved?.let { "Scanned ${it.badgeTitle} (${result.formatLabel})" }
                                                ?: "Scanned $q (${result.formatLabel})"
                                            runStudentSearch(q, prefixMessage = note)
                                        }
                                    },
                                    onInfo = { feedback = it },
                                )
                            },
                        )
                        if (isLive) {
                            FilledTonalButton(
                                onClick = { runStudentSearch(studentQuery) },
                                enabled = !loading,
                            ) { Text(if (loading) "…" else "Find") }
                        }
                    }

                    displayedStudents.forEach { st ->
                        val hasHolds = st.activeHolds.isNotEmpty()
                        val isHoldOpen = expandedHoldStudentId == st.id
                        val initials = st.fullName.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "S" }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring(dampingRatio = 0.78f, stiffness = 360f)),
                            shape = NotchShape,
                            color = colors.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = SquircleShape,
                                        color = if (hasHolds) colors.errorContainer else colors.primaryContainer,
                                        modifier = Modifier.size(44.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = initials,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hasHolds) colors.onErrorContainer else colors.onPrimaryContainer,
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${st.studentId} · ${st.program}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Surface(
                                        shape = if (hasHolds) CloverShape(0.14f) else SoftStarburstShape(10),
                                        color = if (hasHolds) colors.errorContainer else colors.primaryContainer,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (hasHolds) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = if (hasHolds) colors.onErrorContainer else colors.onPrimaryContainer,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.surfaceContainerHigh,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                            Text("Balance", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                            Text(
                                                text = "₱${st.balance.roundToLong()}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (hasHolds) colors.errorContainer.copy(alpha = 0.7f) else colors.surfaceContainerHigh,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                            Text("Clearance", style = MaterialTheme.typography.labelSmall, color = if (hasHolds) colors.onErrorContainer else colors.onSurfaceVariant)
                                            Text(
                                                text = if (hasHolds) "${st.activeHolds.size} active hold(s)" else if (st.isCleared) "Cleared" else "Pending",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (hasHolds) colors.onErrorContainer else colors.onSurface,
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        expandedHoldStudentId = if (isHoldOpen) null else st.id
                                        holdTitle = ""
                                        holdReason = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Outlined.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHoldOpen) "Close Hold Form" else "Place Hold")
                                }

                                AnimatedVisibility(
                                    visible = isHoldOpen,
                                    enter = fadeIn() + expandVertically(spring(dampingRatio = 0.8f, stiffness = 360f)),
                                    exit = fadeOut() + shrinkVertically(),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val offices = listOf("registrar", "accounting", "library", "dean")
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(offices) { off ->
                                                FilterChip(
                                                    selected = holdOffice == off,
                                                    onClick = { holdOffice = off },
                                                    label = { Text(off.replaceFirstChar { it.uppercaseChar() }) },
                                                    shape = RoundedCornerShape(if (holdOffice == off) 999.dp else 12.dp),
                                                )
                                            }
                                        }
                                        KoTextField(
                                            value = holdTitle,
                                            onValueChange = { holdTitle = it },
                                            placeholder = "Hold title (e.g. Unpaid lab fee)",
                                            singleLine = true,
                                            cornerRadius = 16.dp,
                                        )
                                        KoTextField(
                                            value = holdReason,
                                            onValueChange = { holdReason = it },
                                            placeholder = "Reason / instructions",
                                            singleLine = true,
                                            cornerRadius = 16.dp,
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                val cleanTitle = holdTitle.trim()
                                                if (cleanTitle.isEmpty()) return@FilledTonalButton
                                                platformActions.performHapticFeedback(HapticPattern.Warning)
                                                if (isLive) {
                                                    scope.launch {
                                                        placeAdminStudentHold(
                                                            serverUrl = institution.serverUrl,
                                                            token = authToken.orEmpty(),
                                                            studentDbId = st.id,
                                                            office = holdOffice,
                                                            title = cleanTitle,
                                                            reason = holdReason.trim(),
                                                        ).onSuccess { badge ->
                                                            students = students.map {
                                                                if (it.id == st.id) it.copy(activeHolds = listOf(badge) + it.activeHolds) else it
                                                            }
                                                            feedback = "Placed hold on ${st.fullName}."
                                                            expandedHoldStudentId = null
                                                        }.onFailure { err ->
                                                            feedback = "Hold failed: ${err.message}"
                                                        }
                                                    }
                                                } else {
                                                    val localBadge = AdminStudentHoldBadge("HOLD-LOCAL", cleanTitle, holdOffice.replaceFirstChar { it.uppercaseChar() }, "blocking")
                                                    students = students.map {
                                                        if (it.id == st.id) it.copy(activeHolds = listOf(localBadge) + it.activeHolds) else it
                                                    }
                                                    feedback = "Placed hold on ${st.fullName}."
                                                    expandedHoldStudentId = null
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                        ) { Text("Confirm Blocking Hold") }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val displayedClasses = if (isLive || classQuery.isBlank()) {
                    classes
                } else {
                    classes.filter {
                        it.subjectCode.contains(classQuery, true) ||
                            it.subjectTitle.contains(classQuery, true) ||
                            it.section.contains(classQuery, true)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            KoTextField(
                                value = classQuery,
                                onValueChange = { classQuery = it },
                                leadingIcon = Icons.Outlined.Search,
                                placeholder = "Search subject code or section…",
                                singleLine = true,
                                cornerRadius = 999.dp,
                            )
                        }
                        if (isLive) {
                            FilledTonalButton(
                                onClick = {
                                    loading = true
                                    scope.launch {
                                        searchAdminClasses(institution.serverUrl, authToken.orEmpty(), classQuery)
                                            .onSuccess {
                                                classes = it
                                                feedback = "Found ${it.size} class(es)."
                                            }
                                            .onFailure { err -> feedback = "Search failed: ${err.message}" }
                                        loading = false
                                    }
                                },
                                enabled = !loading,
                            ) { Text(if (loading) "…" else "Find") }
                        }
                    }

                    displayedClasses.forEach { cls ->
                        val ratio = if (cls.capacity > 0) (cls.enrolledCount.toFloat() / cls.capacity.toFloat()).coerceIn(0f, 1f) else 0f
                        val animatedRatio by animateFloatAsState(targetValue = ratio, animationSpec = KoMotion.gentle, label = "clsCap${cls.id}")
                        val spineColor by animateColorAsState(
                            targetValue = when {
                                ratio >= 1f -> colors.error
                                ratio >= 0.85f -> Color(0xFFD97706)
                                else -> Color(0xFF1B8A5A)
                            },
                            animationSpec = KoMotion.color,
                            label = "clsSpine${cls.id}",
                        )
                        val interaction = remember { MutableInteractionSource() }
                        val press = pressScale(interaction, 0.985f)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    scaleX = press
                                    scaleY = press
                                }
                                .clip(ScheduleBlockShape)
                                .clickable(interactionSource = interaction, indication = null) { },
                            shape = ScheduleBlockShape,
                            color = colors.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(spineColor),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("${cls.subjectCode} · ${cls.section}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${cls.enrolledCount}/${cls.capacity}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = spineColor,
                                        )
                                    }
                                    Text(cls.subjectTitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = colors.primary)
                                        Text("${cls.facultyName} · ${cls.roomName}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(13.dp), tint = colors.primary)
                                        Text(cls.scheduleSummary, style = MaterialTheme.typography.labelSmall, color = colors.primary)
                                    }
                                    LinearProgressIndicator(
                                        progress = { animatedRatio },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                        color = spineColor,
                                        trackColor = colors.surfaceContainerHighest,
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

package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminClassDetail
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.formatTuitionAmount
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.ScheduleBlockShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape

/**
 * Rich Material 3 Expressive Student Detail Bottom Sheet launched from Admin Records search.
 * Shows identity, clearance seal, tuition wavy gauge, holds (+ inline Place Hold), enrolled classes & schedule,
 * recent payments, and document verification states.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AdminStudentDetailSheet(
    detail: AdminStudentDetail,
    loading: Boolean,
    onDismiss: () -> Unit,
    onOpenClass: (String) -> Unit,
    onQuickPay: (String) -> Unit,
    onPlaceHold: (office: String, title: String, reason: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val hasHolds = detail.activeHolds.isNotEmpty()
    val initials = detail.fullName.split(' ').filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "S" }
    val tuitionProgress by animateFloatAsState(
        targetValue = (detail.collectionPercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 240f),
        label = "studentTuitionWave",
    )

    var showHoldComposer by remember { mutableStateOf(false) }
    var holdOffice by remember { mutableStateOf("registrar") }
    var holdTitle by remember { mutableStateOf("") }
    var holdReason by remember { mutableStateOf("") }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .animateContentSize(spring(dampingRatio = 0.8f, stiffness = 340f)),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Identity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = SquircleShape,
                    color = if (hasHolds) colors.errorContainer else colors.primaryContainer,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hasHolds) colors.onErrorContainer else colors.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = detail.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = listOf(detail.studentId, detail.program, detail.yearLevel).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = if (hasHolds) CloverShape(0.14f) else SoftStarburstShape(10),
                    color = if (hasHolds) colors.errorContainer else colors.tertiaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasHolds) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (hasHolds) colors.onErrorContainer else colors.onTertiaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Refreshing live student record…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            // Quick Actions Strip (M3 Expressive Morphing Buttons & Pills)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KoButton(
                    text = "Quick Pay",
                    leadingIcon = Icons.Outlined.Payments,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Small,
                    modifier = Modifier.weight(1f),
                    onClick = { onQuickPay(detail.studentId) },
                )
                KoButton(
                    text = if (showHoldComposer) "Cancel Hold" else "Place Hold",
                    leadingIcon = Icons.Outlined.Block,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                    modifier = Modifier.weight(1f),
                    onClick = { showHoldComposer = !showHoldComposer },
                )
            }

            if (detail.email.isNotBlank() || detail.phone.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (detail.email.isNotBlank()) {
                        KoMorphChip(
                            label = detail.email,
                            icon = Icons.Outlined.Email,
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = { platformActions.openEmail(detail.email, subject = "KoAkademy Student Notice") },
                        )
                    }
                    if (detail.phone.isNotBlank()) {
                        KoMorphChip(
                            label = "Call",
                            icon = Icons.Outlined.Phone,
                            selected = false,
                            onClick = { platformActions.openDialer(detail.phone) },
                        )
                    }
                }
            }

            // Inline Place Hold Composer
            AnimatedVisibility(
                visible = showHoldComposer,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.errorContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("PLACE STUDENT HOLD", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.error, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("registrar" to "Registrar", "accounting" to "Bursar", "library" to "Library").forEach { (key, label) ->
                                KoMorphChip(label = label, selected = holdOffice == key, onClick = { holdOffice = key })
                            }
                        }
                        KoTextField(value = holdTitle, onValueChange = { holdTitle = it }, label = "Hold title *", placeholder = "e.g., Missing Form 137", singleLine = true)
                        KoTextField(value = holdReason, onValueChange = { holdReason = it }, label = "Notes", placeholder = "Optional details for student", singleLine = true)
                        KoButton(
                            text = "Confirm Hold",
                            variant = KoButtonVariant.Danger,
                            size = KoButtonSize.Small,
                            enabled = holdTitle.trim().length >= 2,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onPlaceHold(holdOffice, holdTitle.trim(), holdReason.trim())
                                holdTitle = ""
                                holdReason = ""
                                showHoldComposer = false
                            },
                        )
                    }
                }
            }

            // Tuition & Settlement Wavy Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = colors.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("TUITION & CLEARANCE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                        StatusPill(
                            text = if (detail.isCleared && !hasHolds) "Cleared" else "${detail.activeHolds.size.coerceAtLeast(1)} Hold(s)",
                            tone = if (detail.isCleared && !hasHolds) StatusTone.Success else StatusTone.Error,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column {
                            Text("Remaining Balance", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(
                                text = formatTuitionAmount(detail.balance),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum"),
                                color = if (detail.balance > 0.0) colors.error else colors.primary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Paid / Overall", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(
                                text = "${formatTuitionAmount(detail.totalPaid)} / ${formatTuitionAmount(detail.overallTuition)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    LinearWavyProgressIndicator(
                        progress = { tuitionProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
            }

            // Active Holds
            if (detail.activeHolds.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ACTIVE HOLDS (${detail.activeHolds.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.error, fontWeight = FontWeight.Bold)
                    detail.activeHolds.forEach { h ->
                        Surface(shape = RoundedCornerShape(16.dp), color = colors.errorContainer.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(h.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onErrorContainer)
                                    Text(h.office, style = MaterialTheme.typography.labelSmall, color = colors.onErrorContainer.copy(alpha = 0.85f))
                                }
                                StatusPill(text = h.severity.replaceFirstChar { it.uppercase() }, tone = StatusTone.Error)
                            }
                        }
                    }
                }
            }

            // Enrolled Classes & Schedule
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ENROLLED CLASSES & SCHEDULE (${detail.enrolledClasses.size})",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                )
                if (detail.enrolledClasses.isEmpty()) {
                    Text("No enrolled classes recorded for the current term.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    detail.enrolledClasses.forEach { cls ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(ScheduleBlockShape)
                                .clickable { if (cls.classId.isNotBlank()) onOpenClass(cls.classId) },
                            shape = ScheduleBlockShape,
                            color = colors.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.Class, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${cls.subjectCode} · ${cls.section}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(cls.subjectTitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${cls.scheduleSummary} · ${cls.roomName}", style = MaterialTheme.typography.labelSmall, color = colors.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(Icons.Outlined.ChevronRight, contentDescription = "View class", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Recent Payments
            if (detail.recentPayments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("RECENT PAYMENTS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    detail.recentPayments.take(4).forEach { p ->
                        Surface(shape = RoundedCornerShape(14.dp), color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.receiptNumber, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text("${p.paymentMethod} · ${p.paidAt}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                                Text(
                                    text = formatTuitionAmount(p.amount),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum"),
                                    color = colors.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Documents Status
            if (detail.documents.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("DOCUMENTS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    detail.documents.take(4).forEach { doc ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(doc.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            StatusPill(
                                text = when (doc.status) {
                                    "verified" -> "Verified"
                                    "rejected" -> "Returned"
                                    else -> "Pending"
                                },
                                tone = when (doc.status) {
                                    "verified" -> StatusTone.Success
                                    "rejected" -> StatusTone.Error
                                    else -> StatusTone.Warning
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Rich Material 3 Expressive Class & Schedule Detail Bottom Sheet launched from Classes or Schedules search.
 * Shows subject, section, instructor, room, delivery mode, seat capacity wavy progress, full weekly schedule slots,
 * and tappable enrolled student roster.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AdminClassDetailSheet(
    detail: AdminClassDetail,
    loading: Boolean,
    onDismiss: () -> Unit,
    onOpenStudent: (studentRecordId: String, fallbackName: String, fallbackStudentId: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fillAnim by animateFloatAsState(
        targetValue = (detail.fillPercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 240f),
        label = "classCapacityWave",
    )

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Class Header
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                        Text(
                            text = "${detail.subjectCode} · ${detail.section}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    StatusPill(
                        text = detail.deliveryMode,
                        tone = if (detail.deliveryMode.contains("Online", true)) StatusTone.Primary else StatusTone.Neutral,
                    )
                }
                Text(
                    text = detail.subjectTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (detail.schoolYear.isNotBlank()) {
                    Text(
                        text = "SY ${detail.schoolYear} · Semester ${detail.semester}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Loading class roster & slots…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            // Instructor + Room Quick Tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(modifier = Modifier.weight(1f), shape = SquircleShape, color = colors.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Instructor", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(detail.facultyName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Surface(modifier = Modifier.weight(1f), shape = SquircleShape, color = colors.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.MeetingRoom, contentDescription = null, tint = colors.tertiary, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Room", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(
                                text = listOf(detail.roomName, detail.building).filter { it.isNotBlank() }.joinToString(" · "),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Capacity Wavy Progress Card
            Surface(modifier = Modifier.fillMaxWidth(), shape = NotchShape, color = colors.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("ENROLLMENT CAPACITY", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${detail.enrolledCount} / ${detail.capacity} seats (${detail.fillPercent}%)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum"),
                            color = if (detail.fillPercent >= 95) colors.error else colors.primary,
                        )
                    }
                    LinearWavyProgressIndicator(
                        progress = { fillAnim },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (detail.fillPercent >= 95) colors.error else colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
            }

            // Weekly Schedule Slots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("WEEKLY SCHEDULE (${detail.schedules.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                if (detail.schedules.isEmpty()) {
                    Text(detail.scheduleSummary, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    detail.schedules.forEach { slot ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = ScheduleBlockShape, color = colors.surfaceContainerLow) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(shape = SquircleShape, color = colors.secondaryContainer, modifier = Modifier.width(52.dp).height(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(slot.day.take(3).uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = colors.onSecondaryContainer)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(slot.timeRange, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
                                    Text(
                                        text = listOf(slot.roomName, slot.building, slot.deliveryMode).filter { it.isNotBlank() }.joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Enrolled Roster
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ENROLLED ROSTER (${detail.roster.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                if (detail.roster.isEmpty()) {
                    Text("No enrolled students found in this section.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
                        Column {
                            detail.roster.forEachIndexed { idx, st ->
                                val stInit = st.fullName.split(' ').filter { it.isNotBlank() }.take(2)
                                    .joinToString("") { it.first().uppercase() }.ifEmpty { "S" }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenStudent(st.id, st.fullName, st.studentId) }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(34.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(stInit, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${st.studentId} · ${st.program}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    }
                                    Icon(Icons.Outlined.ChevronRight, contentDescription = "View student", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                                if (idx < detail.roster.lastIndex) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

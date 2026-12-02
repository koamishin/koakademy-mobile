package com.example.myapplication.ui.admin

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminApprovalItem
import com.example.myapplication.portal.AdminHelpTicket
import com.example.myapplication.portal.AdminPortalData
import com.example.myapplication.portal.AdminRosterLookup
import com.example.myapplication.portal.AdminScanTransactionType
import com.example.myapplication.portal.GateScanStatus
import com.example.myapplication.portal.parseStudentScanPayload
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.verifyStudentOnServer

/**
 * Resolved student identity obtained from scanning any student QR code or 1D/2D barcode.
 * Bridges student IDs (e.g., Code 128B barcodes) with email & display name so every admin
 * transaction (Gate, Approvals, Tickets, Dossier/Holds, Users, Incidents, AI) works seamlessly.
 */
data class ResolvedScannedStudent(
    val studentId: String,
    val fullName: String,
    val email: String,
    val program: String,
    val status: GateScanStatus,
    val note: String,
    val formatLabel: String = "QR / Barcode",
    val syncedToServer: Boolean = false,
) {
    /** Best search query for Students Dossier (`searchAdminStudents` matches student_id, email, name). */
    val dossierQuery: String
        get() = studentId.takeIf { it.isNotBlank() && it != "—" }
            ?: email.takeIf { it.isNotBlank() }
            ?: fullName

    /** Best search query for Portal Users (`searchAdminUsers` matches email and name). */
    val userSearchQuery: String
        get() = email.takeIf { it.isNotBlank() }
            ?: fullName.takeIf { it.isNotBlank() && it != "Unregistered ID" }
            ?: studentId

    /** Human-readable badge text e.g. "Ada Santos · 2024-00123". */
    val badgeTitle: String
        get() = listOfNotNull(
            fullName.takeIf { it.isNotBlank() && it != "Unregistered ID" },
            studentId.takeIf { it.isNotBlank() },
        ).joinToString(" · ").ifEmpty { email.ifBlank { "Scanned Student" } }

    fun matchesApproval(item: AdminApprovalItem): Boolean {
        val sid = studentId.trim()
        val name = fullName.trim()
        return (sid.isNotEmpty() && item.studentId.equals(sid, ignoreCase = true)) ||
            (name.isNotEmpty() && name != "Unregistered ID" && item.studentName.equals(name, ignoreCase = true))
    }

    fun matchesTicket(ticket: AdminHelpTicket): Boolean {
        val mail = email.trim()
        val name = fullName.trim()
        val sid = studentId.trim()
        return (mail.isNotEmpty() && ticket.reporterEmail.equals(mail, ignoreCase = true)) ||
            (name.isNotEmpty() && name != "Unregistered ID" && ticket.reporterName.equals(name, ignoreCase = true)) ||
            (sid.isNotEmpty() && (ticket.subject.contains(sid, ignoreCase = true) || ticket.message.contains(sid, ignoreCase = true)))
    }
}

/**
 * Resolves any scanned QR code or 1D/2D barcode payload into a [ResolvedScannedStudent] by
 * checking the live server when connected and falling back to offline roster / portal records.
 */
suspend fun resolveScannedStudent(
    rawValue: String,
    formatLabel: String = "QR / Barcode",
    explicitEmail: String = "",
    data: AdminPortalData? = null,
    offlineRoster: List<AdminRosterLookup> = data?.offlineRoster.orEmpty(),
    institution: InstitutionBrandConfig,
    authToken: String?,
): ResolvedScannedStudent? {
    val parsed = parseStudentScanPayload(rawValue, formatLabel)
    val sid = parsed.studentId.orEmpty().trim()
    val email = explicitEmail.trim().ifEmpty { parsed.email.orEmpty().trim() }
    if (sid.isEmpty() && email.isEmpty()) return null

    val isLive = !institution.isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()
    val live = if (isLive) {
        verifyStudentOnServer(institution.serverUrl, authToken.orEmpty(), sid, email)
    } else {
        null
    }

    if (live != null) {
        return ResolvedScannedStudent(
            studentId = live.studentId.ifBlank { sid },
            fullName = live.fullName,
            email = live.email.ifBlank { email },
            program = live.email.ifBlank { "Live Server" },
            status = live.status,
            note = live.note,
            formatLabel = formatLabel,
            syncedToServer = true,
        )
    }

    val rosterMatch = offlineRoster.firstOrNull {
        (sid.isNotEmpty() && it.studentId.equals(sid, ignoreCase = true)) ||
            (email.isNotEmpty() && it.email.equals(email, ignoreCase = true))
    }
    if (rosterMatch != null) {
        return ResolvedScannedStudent(
            studentId = rosterMatch.studentId,
            fullName = rosterMatch.fullName,
            email = rosterMatch.email,
            program = rosterMatch.program,
            status = rosterMatch.status,
            note = rosterMatch.note,
            formatLabel = formatLabel,
            syncedToServer = false,
        )
    }

    val approvalMatch = data?.approvals?.firstOrNull {
        (sid.isNotEmpty() && it.studentId.equals(sid, ignoreCase = true)) ||
            (!parsed.displayName.isNullOrBlank() && it.studentName.equals(parsed.displayName, ignoreCase = true))
    }
    val userMatch = data?.managedUsers?.firstOrNull {
        (email.isNotEmpty() && it.email.equals(email, ignoreCase = true)) ||
            (approvalMatch != null && it.name.equals(approvalMatch.studentName, ignoreCase = true)) ||
            (!parsed.displayName.isNullOrBlank() && it.name.equals(parsed.displayName, ignoreCase = true))
    }
    if (approvalMatch != null || userMatch != null) {
        return ResolvedScannedStudent(
            studentId = approvalMatch?.studentId ?: sid,
            fullName = approvalMatch?.studentName ?: userMatch?.name ?: parsed.displayName ?: "Verified Student",
            email = userMatch?.email ?: email,
            program = approvalMatch?.program ?: userMatch?.roleLabel ?: "Student",
            status = GateScanStatus.Verified,
            note = "Matched in active campus directory",
            formatLabel = formatLabel,
            syncedToServer = false,
        )
    }

    return ResolvedScannedStudent(
        studentId = sid.ifEmpty { email },
        fullName = parsed.displayName?.takeIf { it.isNotBlank() } ?: "Unregistered ID",
        email = email,
        program = "Not in roster",
        status = GateScanStatus.NotFound,
        note = "No matching student record found",
        formatLabel = formatLabel,
        syncedToServer = false,
    )
}

/**
 * Reusable Material 3 Expressive Squircle camera scan button for search fields & transaction forms.
 */
@Composable
fun AdminScanIconButton(
    contentDescription: String = "Scan student QR or barcode with camera",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = SquircleShape,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = modifier.size(46.dp),
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Outlined.QrCodeScanner,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Universal Admin Transaction Router sheet shown after scanning any student QR or barcode:
 * lets the admin verify & log a checkpoint scan OR jump directly into Approvals, Dossier & Holds,
 * Portal Account management, Incident Report, or Campus AI pre-loaded with the scanned student.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUniversalScanHubSheet(
    scanned: ResolvedScannedStudent,
    selectedCheckpoint: AdminScanTransactionType,
    pendingInboxMatches: Int,
    onSelectCheckpoint: (AdminScanTransactionType) -> Unit,
    onLogCheckpointScan: (AdminScanTransactionType) -> Unit,
    onOpenInbox: () -> Unit,
    onOpenDossier: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenIncident: (() -> Unit)? = null,
    onOpenAi: (() -> Unit)? = null,
    onScanNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var loggedCheckpoint by remember(scanned) { mutableStateOf<AdminScanTransactionType?>(null) }

    val (bg, fg, statusIcon) = when (scanned.status) {
        GateScanStatus.Verified -> Triple(colors.primaryContainer, colors.onPrimaryContainer, Icons.Outlined.VerifiedUser)
        GateScanStatus.FinancialHold -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, Icons.Outlined.WarningAmber)
        GateScanStatus.NotFound -> Triple(colors.errorContainer, colors.onErrorContainer, Icons.Outlined.ErrorOutline)
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Scanned Student",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.secondaryContainer,
                ) {
                    Text(
                        text = scanned.formatLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            // Perforated Student Verification Pass
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TicketCutoutShape(cutoutFraction = 0.66f, cornerRadius = 26.dp, notchRadius = 9.dp),
                color = bg,
                contentColor = fg,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scanned.status.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = scanned.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = listOf(scanned.studentId, scanned.program)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = SoftStarburstShape(10),
                            color = fg.copy(alpha = 0.14f),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(statusIcon, contentDescription = null, tint = fg)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                        drawLine(
                            color = fg.copy(alpha = 0.25f),
                            start = Offset.Zero,
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = scanned.note,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            // Transaction Checkpoint Logging
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "LOG CAMPUS CHECKPOINT",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AdminScanTransactionType.entries) { checkpoint ->
                        KoMorphChip(
                            label = checkpoint.shortLabel,
                            selected = selectedCheckpoint == checkpoint,
                            onClick = { onSelectCheckpoint(checkpoint) },
                        )
                    }
                }
                KoButton(
                    text = if (loggedCheckpoint == selectedCheckpoint) {
                        "Logged at ${selectedCheckpoint.gateLabel}"
                    } else {
                        "Record ${selectedCheckpoint.gateLabel} Check-In"
                    },
                    onClick = {
                        onLogCheckpointScan(selectedCheckpoint)
                        loggedCheckpoint = selectedCheckpoint
                    },
                    variant = if (loggedCheckpoint == selectedCheckpoint) KoButtonVariant.Tonal else KoButtonVariant.Primary,
                    size = KoButtonSize.Medium,
                    leadingIcon = Icons.Outlined.CheckCircle,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Open Any Admin Transaction Pre-Filtered to This Student
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CONTINUE TO TRANSACTION",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TransactionRouteTile(
                        title = "Approvals & Tickets",
                        subtitle = if (pendingInboxMatches > 0) "$pendingInboxMatches pending" else "Check inbox",
                        icon = Icons.Outlined.FactCheck,
                        highlighted = pendingInboxMatches > 0,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenInbox,
                    )
                    TransactionRouteTile(
                        title = "Dossier & Holds",
                        subtitle = "Balance & place hold",
                        icon = Icons.Outlined.School,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenDossier,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TransactionRouteTile(
                        title = "Portal Account",
                        subtitle = "Sessions & reset pass",
                        icon = Icons.Outlined.People,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenAccount,
                    )
                    if (onOpenIncident != null) {
                        TransactionRouteTile(
                            title = "Report Issue",
                            subtitle = "Attach ID to report",
                            icon = Icons.Outlined.PhotoCamera,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenIncident,
                        )
                    } else if (onOpenAi != null) {
                        TransactionRouteTile(
                            title = "Ask Campus AI",
                            subtitle = "Briefing on student",
                            icon = Icons.Outlined.AutoAwesome,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenAi,
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            KoButton(
                text = "Scan Next Student",
                onClick = onScanNext,
                variant = KoButtonVariant.Subtle,
                size = KoButtonSize.Medium,
                leadingIcon = Icons.Outlined.QrCodeScanner,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TransactionRouteTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (highlighted) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (highlighted) colors.onPrimaryContainer else colors.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = SquircleShape,
                color = if (highlighted) colors.primary.copy(alpha = 0.16f) else colors.surfaceContainerHigh,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (highlighted) colors.onPrimaryContainer else colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlighted) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

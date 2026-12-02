package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminUserDetail
import com.example.myapplication.portal.AdminUserManagementOptions
import com.example.myapplication.portal.AdminUserSavePayload
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SquircleShape

/**
 * Full User Management Detail Sheet: view account profile, role, department, active tokens/devices,
 * linked student record, edit account & role, suspend/reactivate, verify email, send reset link,
 * reset 2FA, revoke sessions, and archive/restore account.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminUserDetailSheet(
    detail: AdminUserDetail,
    loading: Boolean,
    actionBusy: Boolean,
    statusMessage: String?,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggleSuspend: () -> Unit,
    onRevokeSessions: () -> Unit,
    onSendPasswordReset: () -> Unit,
    onVerifyEmail: () -> Unit,
    onResetTwoFactor: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    onOpenLinkedStudent: ((studentDbId: String, fullName: String, studentId: String) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val initials = detail.name.split(' ').filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "U" }

    var confirmArchive by remember(detail.id) { mutableStateOf(false) }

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
                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        modifier = Modifier
                            .size(54.dp)
                            .then(
                                if (detail.isOnline && !detail.isDeleted) {
                                    Modifier.border(2.dp, Color(0xFF1B8A5A), SquircleShape)
                                } else {
                                    Modifier
                                },
                            ),
                        shape = SquircleShape,
                        color = when {
                            detail.isDeleted || detail.isSuspended -> colors.errorContainer
                            else -> colors.primaryContainer
                        },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (detail.isDeleted || detail.isSuspended) colors.onErrorContainer else colors.onPrimaryContainer,
                            )
                        }
                    }
                    if (detail.isOnline || detail.isSuspended || detail.isDeleted) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    if (detail.isSuspended || detail.isDeleted) colors.error else Color(0xFF1B8A5A),
                                ),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = detail.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = detail.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(text = detail.roleLabel, tone = StatusTone.Primary)
                        when {
                            detail.isDeleted -> StatusPill(text = "Archived", tone = StatusTone.Error)
                            detail.isSuspended -> StatusPill(text = "Suspended", tone = StatusTone.Error)
                            detail.isOnline -> StatusPill(text = "Online", tone = StatusTone.Success)
                            else -> StatusPill(text = "Active", tone = StatusTone.Neutral)
                        }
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
                    Text("Loading full account details…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Primary Actions Strip
            if (detail.isDeleted) {
                if (detail.canDelete) {
                    KoButton(
                        text = "Restore User Account",
                        leadingIcon = Icons.Outlined.RestoreFromTrash,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Large,
                        loading = actionBusy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRestore,
                    )
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (detail.canEdit) {
                        KoButton(
                            text = "Edit Account",
                            leadingIcon = Icons.Outlined.Edit,
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Small,
                            enabled = !actionBusy,
                            modifier = Modifier.weight(1f),
                            onClick = onEdit,
                        )
                    }
                    if (detail.canManageAccess) {
                        KoButton(
                            text = if (detail.isSuspended) "Reactivate" else "Suspend",
                            leadingIcon = if (detail.isSuspended) Icons.Outlined.CheckCircle else Icons.Outlined.Block,
                            variant = if (detail.isSuspended) KoButtonVariant.Tonal else KoButtonVariant.Danger,
                            size = KoButtonSize.Small,
                            enabled = !actionBusy,
                            modifier = Modifier.weight(1f),
                            onClick = onToggleSuspend,
                        )
                    }
                }
            }

            // Contact Quick Chips
            if (detail.email.isNotBlank() || detail.phone.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (detail.email.isNotBlank()) {
                        KoMorphChip(
                            label = "Email",
                            icon = Icons.Outlined.Email,
                            selected = false,
                            onClick = { platformActions.openEmail(detail.email, subject = "KoAkademy Account Notice") },
                        )
                    }
                    if (detail.phone.isNotBlank()) {
                        KoMorphChip(
                            label = detail.phone,
                            icon = Icons.Outlined.Phone,
                            selected = false,
                            onClick = { platformActions.openDialer(detail.phone) },
                        )
                    }
                }
            }

            // Account Details Bento Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = colors.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                        Text("ACCOUNT PROFILE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    }
                    val profileRows = buildList {
                        add("Role" to detail.roleLabel)
                        if (detail.department.isNotBlank()) add("Department" to detail.department)
                        if (detail.position.isNotBlank()) add("Position / Title" to detail.position)
                        if (detail.phone.isNotBlank()) add("Phone" to detail.phone)
                        if (detail.address.isNotBlank()) add("Address" to detail.address)
                        if (detail.bio.isNotBlank()) add("Bio" to detail.bio)
                        add("Email Verification" to if (detail.emailVerified) "Verified" else "Pending verification")
                        add(
                            "Two-Factor Security" to when {
                                detail.mfaConfigured -> "Authenticator / MFA configured"
                                detail.twoFactorEnabled -> "Enabled"
                                else -> "Not enabled"
                            },
                        )
                        if (detail.createdAt.isNotBlank()) add("Member Since" to detail.createdAt)
                        add("Last Active" to detail.lastActiveAt)
                    }
                    profileRows.forEachIndexed { idx, (label, value) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        if (idx < profileRows.lastIndex) {
                            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.3f))
                        }
                    }
                }
            }

            // Linked Student Record Card (tappable directly into Student Records!)
            detail.linkedStudent?.let { st ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .then(
                            if (onOpenLinkedStudent != null) {
                                Modifier.clickable { onOpenLinkedStudent(st.id, st.fullName, st.studentId) }
                            } else {
                                Modifier
                            },
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.55f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(shape = SquircleShape, color = colors.secondaryContainer, modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.School, contentDescription = null, tint = colors.onSecondaryContainer, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("LINKED STUDENT RECORD", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                            Text(st.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${st.studentId} · ${st.program}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        }
                        if (onOpenLinkedStudent != null) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Open student record", tint = colors.primary)
                        }
                    }
                }
            }

            // Active Devices & Security Controls
            if (!detail.isDeleted) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Devices, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                Text("SECURITY & SESSIONS (${detail.activeTokens})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (detail.tokens.isEmpty()) {
                            Text("No active mobile/API device tokens.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        } else {
                            detail.tokens.take(4).forEach { tok ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(tok.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(tok.lastUsedAt, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KoButton(
                                text = "Sign Out All",
                                leadingIcon = Icons.AutoMirrored.Outlined.Logout,
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Small,
                                enabled = !actionBusy,
                                modifier = Modifier.weight(1f),
                                onClick = onRevokeSessions,
                            )
                            KoButton(
                                text = "Reset Pass",
                                leadingIcon = Icons.Outlined.Key,
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Small,
                                enabled = !actionBusy,
                                modifier = Modifier.weight(1f),
                                onClick = onSendPasswordReset,
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!detail.emailVerified) {
                                KoButton(
                                    text = "Verify Email",
                                    leadingIcon = Icons.Outlined.MarkEmailRead,
                                    variant = KoButtonVariant.Tonal,
                                    size = KoButtonSize.Small,
                                    enabled = !actionBusy,
                                    modifier = Modifier.weight(1f),
                                    onClick = onVerifyEmail,
                                )
                            }
                            if (detail.canManageAccess && (detail.twoFactorEnabled || detail.mfaConfigured)) {
                                KoButton(
                                    text = "Reset 2FA",
                                    leadingIcon = Icons.Outlined.Security,
                                    variant = KoButtonVariant.Tonal,
                                    size = KoButtonSize.Small,
                                    enabled = !actionBusy,
                                    modifier = Modifier.weight(1f),
                                    onClick = onResetTwoFactor,
                                )
                            }
                        }
                    }
                }

                // Archive User (Soft Delete with 2-step confirmation)
                if (detail.canDelete) {
                    AnimatedVisibility(
                        visible = !confirmArchive,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        KoButton(
                            text = "Archive User Account",
                            leadingIcon = Icons.Outlined.Archive,
                            variant = KoButtonVariant.Subtle,
                            size = KoButtonSize.Small,
                            enabled = !actionBusy,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { confirmArchive = true },
                        )
                    }
                    AnimatedVisibility(
                        visible = confirmArchive,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.errorContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Archive ${detail.name}?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onErrorContainer,
                                )
                                Text(
                                    text = "All active sessions will be revoked immediately. You can restore archived users anytime from the Archived filter.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onErrorContainer,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    KoButton(
                                        text = "Cancel",
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                        modifier = Modifier.weight(1f),
                                        onClick = { confirmArchive = false },
                                    )
                                    KoButton(
                                        text = "Confirm Archive",
                                        variant = KoButtonVariant.Danger,
                                        size = KoButtonSize.Small,
                                        loading = actionBusy,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            confirmArchive = false
                                            onArchive()
                                        },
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

/**
 * Create / Edit Campus User Modal Sheet with hierarchy-scoped Role Picker, Department selector,
 * contact details, optional password reset, and verification / 2FA controls.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun AdminUserFormSheet(
    existing: AdminUserDetail?,
    options: AdminUserManagementOptions,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (AdminUserSavePayload) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isEdit = existing != null
    val canChangeRole = existing?.canChangeRole ?: true

    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var email by remember(existing?.id) { mutableStateOf(existing?.email.orEmpty()) }
    var password by remember(existing?.id) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var selectedRole by remember(existing?.id, options.roles) {
        mutableStateOf(
            existing?.role?.takeIf { it.isNotBlank() }
                ?: options.roles.firstOrNull { it.value == "student" }?.value
                ?: options.roles.firstOrNull()?.value
                ?: "student",
        )
    }
    var roleGroupFilter by remember { mutableStateOf("All") }
    var selectedDepartmentId by remember(existing?.id) { mutableStateOf(existing?.departmentId.orEmpty()) }
    var departmentText by remember(existing?.id) { mutableStateOf(existing?.department.orEmpty()) }
    var position by remember(existing?.id) { mutableStateOf(existing?.position.orEmpty()) }
    var phone by remember(existing?.id) { mutableStateOf(existing?.phone.orEmpty()) }
    var address by remember(existing?.id) { mutableStateOf(existing?.address.orEmpty()) }
    var bio by remember(existing?.id) { mutableStateOf(existing?.bio.orEmpty()) }
    var emailVerified by remember(existing?.id) { mutableStateOf(existing?.emailVerified ?: true) }
    var twoFactorEnabled by remember(existing?.id) { mutableStateOf(existing?.twoFactorEnabled ?: false) }

    val roleGroups = remember(options.roles) {
        listOf("All") + options.roles.map { it.group }.distinct()
    }
    val visibleRoles = remember(options.roles, roleGroupFilter) {
        if (roleGroupFilter == "All") options.roles else options.roles.filter { it.group == roleGroupFilter }
    }

    val passwordValid = if (isEdit) (password.isBlank() || password.length >= 8) else password.length >= 8
    val canSubmit = name.trim().length >= 2 && email.trim().contains('@') && selectedRole.isNotBlank() && passwordValid && !saving

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isEdit) "EDIT CAMPUS USER" else "CREATE CAMPUS USER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = existing?.name ?: "New user account",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (!error.isNullOrBlank()) {
                Surface(shape = RoundedCornerShape(14.dp), color = colors.errorContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(error, style = MaterialTheme.typography.bodySmall, color = colors.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }

            KoTextField(value = name, onValueChange = { name = it }, label = "Full name *", placeholder = "e.g., Prof. Elena Cruz", singleLine = true)
            KoTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email address *",
                placeholder = "user@school.edu.ph",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            KoTextField(
                value = password,
                onValueChange = { password = it },
                label = if (isEdit) "New password (leave blank to keep)" else "Initial password (min 8 chars) *",
                placeholder = if (isEdit) "Optional reset password" else "At least 8 characters",
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailing = {
                    IconButton(onClick = { showPassword = !showPassword }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
            )

            // Role Selector (hierarchy-filtered)
            if (canChangeRole && options.roles.isNotEmpty()) {
                Text("SYSTEM ROLE *", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                if (roleGroups.size > 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        roleGroups.forEach { grp ->
                            KoMorphChip(label = grp, selected = roleGroupFilter == grp, onClick = { roleGroupFilter = grp })
                        }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    visibleRoles.forEach { roleOpt ->
                        KoMorphChip(
                            label = roleOpt.label,
                            selected = selectedRole.equals(roleOpt.value, ignoreCase = true),
                            onClick = { selectedRole = roleOpt.value },
                        )
                    }
                }
            } else if (existing != null) {
                Surface(shape = RoundedCornerShape(14.dp), color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Role: ${existing.roleLabel} (locked for self-edit)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Department Selector
            if (options.departments.isNotEmpty()) {
                Text("DEPARTMENT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KoMorphChip(
                        label = "None",
                        selected = selectedDepartmentId.isBlank(),
                        onClick = {
                            selectedDepartmentId = ""
                            departmentText = ""
                        },
                    )
                    options.departments.forEach { dept ->
                        KoMorphChip(
                            label = dept.code.ifBlank { dept.name },
                            selected = selectedDepartmentId == dept.id,
                            onClick = {
                                selectedDepartmentId = dept.id
                                departmentText = dept.name
                            },
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KoTextField(value = position, onValueChange = { position = it }, label = "Position / Title", placeholder = "Instructor, Registrar…", singleLine = true, modifier = Modifier.weight(1f))
                KoTextField(value = phone, onValueChange = { phone = it }, label = "Phone", singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f))
            }
            KoTextField(value = address, onValueChange = { address = it }, label = "Address", singleLine = true)
            KoTextField(value = bio, onValueChange = { bio = it }, label = "Notes / Bio")

            // Account Switches
            Surface(shape = RoundedCornerShape(18.dp), color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Email verified", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Allow immediate portal sign-in", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        }
                        KoSwitch(checked = emailVerified, onCheckedChange = { emailVerified = it })
                    }
                    if (isEdit) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Two-factor login challenges", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Require 2FA verification on sign-in", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            }
                            KoSwitch(checked = twoFactorEnabled, onCheckedChange = { twoFactorEnabled = it })
                        }
                    }
                }
            }

            KoButton(
                text = if (isEdit) "Save User Changes" else "Create User Account",
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Large,
                enabled = canSubmit,
                loading = saving,
                loadingText = if (isEdit) "Saving changes…" else "Creating account…",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSubmit(
                        AdminUserSavePayload(
                            name = name.trim(),
                            email = email.trim(),
                            role = selectedRole,
                            password = password.takeIf { it.isNotBlank() },
                            phone = phone.trim(),
                            departmentId = selectedDepartmentId.takeIf { it.isNotBlank() },
                            department = departmentText.trim(),
                            position = position.trim(),
                            address = address.trim(),
                            bio = bio.trim(),
                            emailVerified = emailVerified,
                            twoFactorEnabled = if (isEdit) twoFactorEnabled else null,
                        ),
                    )
                },
            )
        }
    }
}

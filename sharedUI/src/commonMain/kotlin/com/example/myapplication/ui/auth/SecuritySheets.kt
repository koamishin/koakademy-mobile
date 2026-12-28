package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.buildAssetLinksSnippet
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoDeviceSession
import com.example.myapplication.ui.KoPasskeyItem
import com.example.myapplication.ui.NativeCredentialResult
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoModalSheet
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.deletePasskey
import com.example.myapplication.ui.fetchActiveSessions
import com.example.myapplication.ui.fetchPasskeys
import com.example.myapplication.ui.registerPasskey
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.requestPasskeyRegistrationOptions
import com.example.myapplication.ui.revokeAllDeviceSessions
import com.example.myapplication.ui.revokeDeviceSession
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.updateAccountPassword
import kotlinx.coroutines.launch

/**
 * Passkey management sheet opened from Profile → Security → Passkeys.
 * Built with [KoBottomSheet], [KoTextField], [KoButton], and [KoModalSheet] for deletion confirmation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasskeyManagementSheet(
    serverUrl: String,
    bearerToken: String,
    institutionName: String,
    passkeysSupported: Boolean = true,
    passkeyAppVerified: Boolean? = null,
    passkeyRpId: String? = null,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val appPackage = remember(platformActions) { platformActions.currentAppPackageName() }
    val appSha256 = remember(platformActions) { platformActions.currentAppSigningSha256() }
    val defaultDeviceLabel = remember(platformActions, institutionName) {
        val model = platformActions.currentDeviceModel().trim()
        val appTitle = institutionName.trim().ifBlank { "KoAkademy" }
        if (model.isNotBlank() && !model.equals("Android", ignoreCase = true)) {
            "$model · $appTitle"
        } else {
            "$appTitle Android"
        }
    }

    var passkeys by remember { mutableStateOf<List<KoPasskeyItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var deviceLabel by remember(defaultDeviceLabel) { mutableStateOf(defaultDeviceLabel) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var showAppDiagnostics by remember(passkeysSupported, passkeyAppVerified) {
        mutableStateOf(!passkeysSupported || passkeyAppVerified == false)
    }
    var pendingDelete by remember { mutableStateOf<KoPasskeyItem?>(null) }
    var deletePassword by remember { mutableStateOf("") }

    suspend fun reload() {
        loading = true
        when (val res = fetchPasskeys(serverUrl, bearerToken)) {
            is KoApiResult.Success -> {
                passkeys = res.value
            }

            is KoApiResult.Failure -> {
                statusMessage = if (res.unsupported) {
                    "This campus server doesn't expose mobile passkey management yet. You can still manage passkeys from the web portal."
                } else {
                    res.message
                }
                isError = true
            }
        }
        loading = false
    }

    LaunchedEffect(serverUrl, bearerToken) {
        reload()
    }

    fun addDevicePasskey() {
        if (busy) return
        busy = true
        statusMessage = null
        scope.launch {
            when (val optRes = requestPasskeyRegistrationOptions(serverUrl, bearerToken)) {
                is KoApiResult.Failure -> {
                    statusMessage = if (optRes.unsupported) {
                        "This campus server doesn't expose mobile passkey registration yet."
                    } else {
                        optRes.message
                    }
                    isError = true
                }

                is KoApiResult.Success -> {
                    when (val created = platformActions.createPasskey(optRes.value.creationOptionsJson)) {
                        is NativeCredentialResult.Success -> {
                            when (
                                val saved = registerPasskey(
                                    serverUrl = serverUrl,
                                    bearerToken = bearerToken,
                                    challengeId = optRes.value.challengeId,
                                    name = deviceLabel.ifBlank { defaultDeviceLabel },
                                    credentialJson = created.payload,
                                )
                            ) {
                                is KoApiResult.Success -> {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    statusMessage = saved.value
                                    isError = false
                                    reload()
                                }

                                is KoApiResult.Failure -> {
                                    statusMessage = saved.message
                                    isError = true
                                }
                            }
                        }

                        NativeCredentialResult.Cancelled -> Unit
                        is NativeCredentialResult.Unavailable -> {
                            statusMessage = created.message
                            isError = true
                        }

                        is NativeCredentialResult.Failure -> {
                            statusMessage = created.message
                            isError = true
                            showAppDiagnostics = true
                        }
                    }
                }
            }
            busy = false
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeader(
                eyebrow = "Passwordless security",
                title = "Passkeys",
                body = "Sign in to $institutionName with your fingerprint, face, or screen lock — synced through your device's passkey manager.",
                icon = Icons.Outlined.Key,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = NotchShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.22f)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Add this device",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onPrimaryContainer,
                    )
                    KoTextField(
                        value = deviceLabel,
                        onValueChange = { deviceLabel = it },
                        label = "Passkey label",
                        placeholder = defaultDeviceLabel,
                        singleLine = true,
                    )
                    KoButton(
                        text = "Create passkey",
                        onClick = ::addDevicePasskey,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                        loading = busy,
                        loadingText = "Creating…",
                        leadingIcon = Icons.Outlined.Add,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (appPackage.isNotBlank() || appSha256.isNotBlank()) {
                val needsSetup = !passkeysSupported || passkeyAppVerified == false
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = if (needsSetup) colors.secondaryContainer.copy(alpha = 0.72f) else colors.surfaceContainerLow,
                    contentColor = if (needsSetup) colors.onSecondaryContainer else colors.onSurface,
                    border = BorderStroke(
                        1.dp,
                        if (needsSetup) colors.secondary.copy(alpha = 0.28f) else colors.outlineVariant.copy(alpha = 0.4f),
                    ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (needsSetup) {
                                    "Campus app passkey setup needed"
                                } else {
                                    "App signing info (for IT & white-label)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { showAppDiagnostics = !showAppDiagnostics }) {
                                Text(if (showAppDiagnostics) "Hide" else "Details")
                            }
                        }

                        if (showAppDiagnostics) {
                            Text(
                                text = if (needsSetup) {
                                    "Register this app's Package ID and SHA-256 fingerprint under Admin → System Management → API & Integrations → Mobile & Passkeys so Android can verify passkeys over HTTPS."
                                } else {
                                    "This app's Android Digital Asset Links identity for ${passkeyRpId ?: serverUrl}."
                                },
                                style = MaterialTheme.typography.bodySmall,
                            )
                            if (appPackage.isNotBlank()) {
                                Text(
                                    text = "Package ID: $appPackage",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            if (!passkeyRpId.isNullOrBlank()) {
                                Text(
                                    text = "Server RP ID: $passkeyRpId",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            if (appSha256.isNotBlank()) {
                                Text(
                                    text = "SHA-256: $appSha256",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (appSha256.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = {
                                            platformActions.copyToClipboard("Android SHA-256", appSha256)
                                            statusMessage = "Copied app signing SHA-256 to clipboard."
                                            isError = false
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Copy SHA-256")
                                    }
                                }
                                if (appPackage.isNotBlank() && appSha256.isNotBlank()) {
                                    FilledTonalButton(
                                        onClick = {
                                            platformActions.copyToClipboard(
                                                "AssetLinks JSON",
                                                buildAssetLinksSnippet(appPackage, appSha256),
                                            )
                                            statusMessage = "Copied AssetLinks JSON snippet to clipboard."
                                            isError = false
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("AssetLinks")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ExpressiveStatusBanner(statusMessage, isError)

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Loading saved passkeys…",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            } else if (passkeys.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = colors.surfaceContainerHigh,
                ) {
                    Text(
                        text = "No passkeys registered yet. Create one above to sign in without typing your password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    passkeys.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainerHigh,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = SquircleShape,
                                    color = colors.secondaryContainer,
                                    contentColor = colors.onSecondaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Outlined.Key,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val meta = item.lastUsedAt?.let { "Last used $it" }
                                        ?: item.createdAt?.let { "Added $it" }
                                        ?: "Active passkey"
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        deletePassword = ""
                                        pendingDelete = item
                                    },
                                    enabled = !busy,
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove passkey",
                                        tint = colors.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        KoModalSheet(
            onDismissRequest = { pendingDelete = null },
            eyebrow = "Remove passkey",
            title = "Remove \"${target.name}\"?",
            body = "Confirm your account password to remove this passkey from your account.",
            icon = Icons.Outlined.DeleteOutline,
            iconContainerColor = colors.errorContainer,
            iconContentColor = colors.onErrorContainer,
            dismissText = "Cancel",
            onDismissClick = { pendingDelete = null },
            confirmText = "Remove",
            confirmVariant = KoButtonVariant.Danger,
            confirmEnabled = deletePassword.isNotBlank() && !busy,
            onConfirm = {
                if (deletePassword.isBlank() || busy) return@KoModalSheet
                val pwd = deletePassword
                pendingDelete = null
                busy = true
                scope.launch {
                    when (val res = deletePasskey(serverUrl, bearerToken, target.id, pwd)) {
                        is KoApiResult.Success -> {
                            statusMessage = res.value
                            isError = false
                            reload()
                        }

                        is KoApiResult.Failure -> {
                            statusMessage = res.message
                            isError = true
                        }
                    }
                    busy = false
                }
            },
        ) {
            KoTextField(
                value = deletePassword,
                onValueChange = { deletePassword = it },
                label = "Current password",
                placeholder = "••••••••",
                leadingIcon = Icons.Outlined.Lock,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )
        }
    }
}

/**
 * Change Password sheet wired to KoAkademy's built-in `PUT /api/v1/auth/password`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordSheet(
    serverUrl: String,
    bearerToken: String,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AnimatedContent(
                targetState = done,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 12 }) togetherWith fadeOut(tween(140))
                },
                label = "changePasswordStep",
            ) { isDone ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (isDone) {
                        ExpressiveSheetHeader(
                            eyebrow = "Security updated",
                            title = "Password changed",
                            body = message ?: "Your password has been updated and other active sessions were signed out.",
                            icon = Icons.Outlined.Check,
                            badgeShape = SoftStarburstShape(),
                            badgeContainerColor = colors.tertiaryContainer,
                            badgeContentColor = colors.onTertiaryContainer,
                        )
                        KoButton(
                            text = "Done",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        ExpressiveSheetHeader(
                            eyebrow = "Account security",
                            title = "Change password",
                            body = "Updating your password will sign out other mobile devices automatically.",
                            icon = Icons.Outlined.Lock,
                        )
                        val visual = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation()
                        KoTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it; message = null },
                            label = "Current password",
                            placeholder = "••••••••",
                            leadingIcon = Icons.Outlined.Lock,
                            trailing = {
                                IconButton(
                                    onClick = { showPasswords = !showPasswords },
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(
                                        if (showPasswords) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (showPasswords) "Hide passwords" else "Show passwords",
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        KoTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it; message = null },
                            label = "New password",
                            placeholder = "At least 8 characters",
                            leadingIcon = Icons.Outlined.Lock,
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        KoTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; message = null },
                            label = "Confirm new password",
                            placeholder = "Re-enter new password",
                            leadingIcon = Icons.Outlined.Lock,
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        ExpressiveStatusBanner(message, isError)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KoButton(
                                text = "Cancel",
                                onClick = onDismiss,
                                variant = KoButtonVariant.Subtle,
                                size = KoButtonSize.Medium,
                                enabled = !busy,
                                modifier = Modifier.weight(1f),
                            )
                            KoButton(
                                text = "Update",
                                onClick = {
                                    val problem = when {
                                        currentPassword.isEmpty() -> "Enter your current password"
                                        else -> validateNewPassword(newPassword, confirmPassword)
                                    }
                                    if (problem != null) {
                                        message = problem
                                        isError = true
                                    } else if (!busy) {
                                        busy = true
                                        scope.launch {
                                            when (
                                                val res = updateAccountPassword(
                                                    serverUrl = serverUrl,
                                                    bearerToken = bearerToken,
                                                    currentPassword = currentPassword,
                                                    newPassword = newPassword,
                                                )
                                            ) {
                                                is KoApiResult.Success -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    message = res.value
                                                    isError = false
                                                    done = true
                                                }

                                                is KoApiResult.Failure -> {
                                                    message = res.message
                                                    isError = true
                                                }
                                            }
                                            busy = false
                                        }
                                    }
                                },
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Medium,
                                loading = busy,
                                loadingText = "Saving…",
                                modifier = Modifier.weight(1.35f),
                            )
                        }
                    }
                }
            }
        }
    }
}


/**
 * Material 3 Expressive Active Device Sessions sheet wired to KoAkademy's built-in
 * `GET /api/v1/auth/tokens`, `DELETE /api/v1/auth/tokens/{id}`, and `POST /api/v1/auth/logout-all`.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveSessionsSheet(
    serverUrl: String,
    bearerToken: String,
    onSignedOutAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var sessions by remember { mutableStateOf<List<KoDeviceSession>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var confirmSignOutAll by remember { mutableStateOf(false) }

    suspend fun reload() {
        loading = true
        when (val res = fetchActiveSessions(serverUrl, bearerToken)) {
            is KoApiResult.Success -> sessions = res.value
            is KoApiResult.Failure -> {
                statusMessage = res.message
                isError = true
            }
        }
        loading = false
    }

    LaunchedEffect(serverUrl, bearerToken) {
        reload()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeader(
                eyebrow = "Device security",
                title = "Active sessions",
                body = "Manage every mobile device signed in to your KoAkademy account. Revoking a session signs that device out immediately.",
                icon = Icons.Outlined.Devices,
            )

            ExpressiveStatusBanner(statusMessage, isError)

            if (loading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ContainedLoadingIndicator(
                        modifier = Modifier.size(56.dp),
                        containerColor = colors.primaryContainer,
                        indicatorColor = colors.onPrimaryContainer,
                    )
                }
            } else if (sessions.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = colors.surfaceContainerHigh,
                ) {
                    Text(
                        text = "Only this device is currently signed in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sessions.forEach { session ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainerHigh,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = SquircleShape,
                                    color = colors.secondaryContainer,
                                    contentColor = colors.onSecondaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.Smartphone, contentDescription = null, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val meta = session.lastUsedAt?.let { "Last active ${it.take(10)}" }
                                        ?: session.createdAt?.let { "Signed in ${it.take(10)}" }
                                        ?: "Active mobile token"
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (busy) return@IconButton
                                        busy = true
                                        statusMessage = null
                                        scope.launch {
                                            when (val res = revokeDeviceSession(serverUrl, bearerToken, session.id)) {
                                                is KoApiResult.Success -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    statusMessage = res.value
                                                    isError = false
                                                    reload()
                                                }

                                                is KoApiResult.Failure -> {
                                                    statusMessage = res.message
                                                    isError = true
                                                }
                                            }
                                            busy = false
                                        }
                                    },
                                    enabled = !busy,
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Revoke device",
                                        tint = colors.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onDismiss,
                    enabled = !busy,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = CircleShape,
                ) { Text("Close") }
                Button(
                    onClick = { confirmSignOutAll = true },
                    enabled = !busy && !loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ),
                    modifier = Modifier.weight(1.45f).height(52.dp),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign out all")
                }
            }
        }
    }

    if (confirmSignOutAll) {
        AlertDialog(
            onDismissRequest = { confirmSignOutAll = false },
            title = { Text("Sign out all devices?") },
            text = {
                Text(
                    "This revokes every active mobile token on your account, including this phone. You will need to sign in again.",
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmSignOutAll = false
                        busy = true
                        scope.launch {
                            when (val res = revokeAllDeviceSessions(serverUrl, bearerToken)) {
                                is KoApiResult.Success -> {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDismiss()
                                    onSignedOutAll()
                                }

                                is KoApiResult.Failure -> {
                                    statusMessage = res.message
                                    isError = true
                                    busy = false
                                }
                            }
                        }
                    },
                    shape = CircleShape,
                ) { Text("Sign out all") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOutAll = false }) { Text("Cancel") }
            },
        )
    }
}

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoPasskeyItem
import com.example.myapplication.ui.NativeCredentialResult
import com.example.myapplication.ui.deletePasskey
import com.example.myapplication.ui.fetchPasskeys
import com.example.myapplication.ui.registerPasskey
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.requestPasskeyRegistrationOptions
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.updateAccountPassword
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive Passkey management sheet opened from Profile → Security → Passkeys.
 * Lets signed-in users list passkeys, register a new native passkey via Android Credential
 * Manager (`CreatePublicKeyCredentialRequest`), or remove existing passkeys.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasskeyManagementSheet(
    serverUrl: String,
    bearerToken: String,
    institutionName: String,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var passkeys by remember { mutableStateOf<List<KoPasskeyItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var deviceLabel by remember { mutableStateOf("KoAkademy Android") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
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
                                    name = deviceLabel.ifBlank { "KoAkademy Android" },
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
                        }
                    }
                }
            }
            busy = false
        }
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
                    OutlinedTextField(
                        value = deviceLabel,
                        onValueChange = { deviceLabel = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        label = { Text("Passkey label") },
                        singleLine = true,
                    )
                    Button(
                        onClick = ::addDevicePasskey,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = CircleShape,
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = colors.onPrimary,
                            )
                        } else {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Create passkey", style = MaterialTheme.typography.titleSmall)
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
                    Text("Loading saved passkeys…", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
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
                                        Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(20.dp))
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
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove \"${target.name}\"?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Confirm your account password to remove this passkey.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = deletePassword,
                        onValueChange = { deletePassword = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        label = { Text("Current password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (deletePassword.isBlank() || busy) return@Button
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
                    shape = CircleShape,
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

/**
 * Material 3 Expressive Change Password sheet wired to KoAkademy's built-in `PUT /api/v1/auth/password`.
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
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
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = CircleShape,
                        ) { Text("Done", style = MaterialTheme.typography.titleSmall) }
                    } else {
                        ExpressiveSheetHeader(
                            eyebrow = "Account security",
                            title = "Change password",
                            body = "Updating your password will sign out other mobile devices automatically.",
                            icon = Icons.Outlined.Lock,
                        )
                        val visual = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation()
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it; message = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            label = { Text("Current password") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPasswords = !showPasswords }) {
                                    Icon(
                                        if (showPasswords) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (showPasswords) "Hide passwords" else "Show passwords",
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it; message = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            label = { Text("New password") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; message = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            label = { Text("Confirm new password") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        )
                        ExpressiveStatusBanner(message, isError)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = onDismiss,
                                enabled = !busy,
                                modifier = Modifier.weight(1f).height(52.dp),
                                shape = CircleShape,
                            ) { Text("Cancel") }
                            Button(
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
                                enabled = !busy,
                                modifier = Modifier.weight(1.4f).height(52.dp),
                                shape = CircleShape,
                            ) { ExpressiveBusyLabel(busy, "Update") }
                        }
                    }
                }
            }
        }
    }
}

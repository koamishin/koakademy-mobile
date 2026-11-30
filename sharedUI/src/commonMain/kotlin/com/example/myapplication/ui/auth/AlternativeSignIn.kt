package com.example.myapplication.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.isValidEmail
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.NativeCredentialResult
import com.example.myapplication.ui.confirmPasswordReset
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.requestEmailSignIn
import com.example.myapplication.ui.requestPasskeyChallenge
import com.example.myapplication.ui.requestPasswordReset
import com.example.myapplication.ui.signInWithGoogleIdToken
import com.example.myapplication.ui.verifyEmailCode
import com.example.myapplication.ui.verifyPasskeyAssertion
import kotlinx.coroutines.launch

/**
 * "Or continue with" block: system passkey sheet, emailed magic link / code, and Google account
 * chooser. Each button only appears when the connected school's server enabled that method.
 */
@Composable
internal fun AlternativeSignInSection(
    methods: AuthMethods,
    serverUrl: String,
    accountInput: String,
    busy: Boolean,
    onBusyChange: (Boolean) -> Unit,
    onLoginResult: (KoLoginResult) -> Unit,
    onError: (String) -> Unit,
    onOpenEmailSheet: () -> Unit,
) {
    if (!methods.hasAlternatives) return
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    fun signInWithPasskey() {
        onError("")
        scope.launch {
            onBusyChange(true)
            val email = accountInput.trim().takeIf { '@' in it }
            when (val challenge = requestPasskeyChallenge(serverUrl, email)) {
                is KoApiResult.Failure -> onError(
                    if (challenge.unsupported) "This campus hasn't enabled passkeys for the app yet." else challenge.message,
                )

                is KoApiResult.Success -> {
                    val assertion = platformActions.getPasskeyAssertion(challenge.value.requestOptionsJson)
                    when (assertion) {
                        is NativeCredentialResult.Success -> onLoginResult(
                            verifyPasskeyAssertion(serverUrl, challenge.value.challengeId, assertion.payload),
                        )

                        NativeCredentialResult.Cancelled -> Unit
                        is NativeCredentialResult.Unavailable -> onError(assertion.message)
                        is NativeCredentialResult.Failure -> onError(assertion.message)
                    }
                }
            }
            onBusyChange(false)
        }
    }

    fun signInWithGoogle() {
        val clientId = methods.googleClientId ?: return
        onError("")
        scope.launch {
            onBusyChange(true)
            when (val token = platformActions.getGoogleIdToken(clientId)) {
                is NativeCredentialResult.Success -> onLoginResult(signInWithGoogleIdToken(serverUrl, token.payload))
                NativeCredentialResult.Cancelled -> Unit
                is NativeCredentialResult.Unavailable -> onError(token.message)
                is NativeCredentialResult.Failure -> onError(token.message)
            }
            onBusyChange(false)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outlineVariant)
            Text(
                text = "or continue with",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outlineVariant)
        }
        if (methods.passkeys) {
            AlternativeButton(
                label = "Passkey",
                icon = Icons.Outlined.Key,
                enabled = !busy,
                onClick = ::signInWithPasskey,
            )
        }
        if (methods.google) {
            AlternativeButton(
                label = "Google",
                icon = Icons.Outlined.AccountCircle,
                enabled = !busy,
                onClick = ::signInWithGoogle,
            )
        }
        if (methods.hasPasswordlessEmail) {
            AlternativeButton(
                label = if (methods.magicLink) "Email link" else "Email code",
                icon = Icons.Outlined.MailOutline,
                enabled = !busy,
                onClick = onOpenEmailSheet,
            )
        }
    }
}

@Composable
private fun AlternativeButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = CircleShape,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun SheetHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon = icon, size = 46.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
        }
    }
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun StatusMessage(message: String?, isError: Boolean) {
    if (message.isNullOrBlank()) return
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isError) colors.errorContainer else colors.secondaryContainer,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) colors.onErrorContainer else colors.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun BusyLabel(busy: Boolean, idle: String) {
    if (busy) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    } else {
        Text(idle, style = MaterialTheme.typography.titleSmall)
    }
}

private enum class ResetStep { Email, Code, Done, RegistrarFallback }

/**
 * Self-service password reset against the school's server (email → emailed code → new password).
 * Servers that don't expose the endpoint (and the offline preview campus) fall back to the
 * original "contact your registrar" guidance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ForgotPasswordSheet(
    serverUrl: String?,
    initialEmail: String,
    institutionName: String,
    supportEmail: String,
    onEmailSupport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(if (serverUrl == null) ResetStep.RegistrarFallback else ResetStep.Email) }
    var email by remember { mutableStateOf(initialEmail.takeIf { '@' in it }.orEmpty()) }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (step) {
                ResetStep.Email -> {
                    SheetHeader(
                        Icons.Outlined.Lock,
                        "Reset your password",
                        "Enter the email on your $institutionName account and we'll send you a reset code.",
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; message = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    )
                    StatusMessage(message, isError)
                    Button(
                        onClick = {
                            if (!isValidEmail(email)) {
                                message = "Enter the full email address on your account"
                                isError = true
                            } else if (!busy && serverUrl != null) {
                                busy = true
                                scope.launch {
                                    when (val r = requestPasswordReset(serverUrl, email)) {
                                        is KoApiResult.Success -> {
                                            message = r.value
                                            isError = false
                                            step = ResetStep.Code
                                        }

                                        is KoApiResult.Failure -> if (r.unsupported) {
                                            step = ResetStep.RegistrarFallback
                                        } else {
                                            message = r.message
                                            isError = true
                                        }
                                    }
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = CircleShape,
                    ) { BusyLabel(busy, "Send reset code") }
                }

                ResetStep.Code -> {
                    SheetHeader(
                        Icons.Outlined.Pin,
                        "Enter your code",
                        "We emailed a reset code to ${email.trim()}. Enter it with your new password.",
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.trim(); message = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Reset code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; message = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("New password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    )
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it; message = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Confirm new password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    )
                    StatusMessage(message, isError)
                    Button(
                        onClick = {
                            val problem = when {
                                code.isBlank() -> "Enter the code from your email"
                                else -> validateNewPassword(password, confirm)
                            }
                            if (problem != null) {
                                message = problem
                                isError = true
                            } else if (!busy && serverUrl != null) {
                                busy = true
                                scope.launch {
                                    when (val r = confirmPasswordReset(serverUrl, email, code, password)) {
                                        is KoApiResult.Success -> {
                                            message = r.value
                                            isError = false
                                            step = ResetStep.Done
                                        }

                                        is KoApiResult.Failure -> {
                                            message = r.message
                                            isError = true
                                        }
                                    }
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = CircleShape,
                    ) { BusyLabel(busy, "Update password") }
                    TextButton(onClick = { step = ResetStep.Email; message = null }) {
                        Text("Use a different email")
                    }
                }

                ResetStep.Done -> {
                    SheetHeader(
                        Icons.Outlined.MarkEmailRead,
                        "Password updated",
                        message ?: "You can sign in with your new password now.",
                    )
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = CircleShape,
                    ) { Text("Back to sign in") }
                }

                ResetStep.RegistrarFallback -> {
                    SheetHeader(
                        Icons.Outlined.Lock,
                        "Reset your password",
                        "Resets are handled by your registrar or IT office. Bring a valid school ID, or email the IT helpdesk directly below.",
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onEmailSupport,
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(Icons.Outlined.MailOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Email IT", maxLines = 1)
                        }
                        Button(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("Got it")
                        }
                    }
                    if (supportEmail.isNotBlank()) {
                        Text(
                            text = supportEmail,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Passwordless email sign-in: request an email containing a one-tap magic link and a 6-digit
 * code, then either tap the link (handled by the app's deep link) or type the code here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmailSignInSheet(
    methods: AuthMethods,
    serverUrl: String,
    initialEmail: String,
    onLoginResult: (KoLoginResult) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf(initialEmail.takeIf { '@' in it }.orEmpty()) }
    var sent by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetHeader(
                Icons.Outlined.MarkEmailRead,
                if (sent) "Check your inbox" else "Sign in with email",
                when {
                    sent && methods.magicLink && methods.emailOtp ->
                        "Tap the link in the email on this device, or enter the code below."

                    sent && methods.magicLink -> "Tap the link in the email on this device to finish signing in."
                    sent -> "Enter the code we emailed to ${email.trim()}."
                    else -> "No password needed — we'll email you a secure one-time sign-in."
                },
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; message = null },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                label = { Text("Institutional email") },
                singleLine = true,
                enabled = !sent,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            if (sent && methods.emailOtp) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.trim(); message = null },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    label = { Text("6-digit code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            StatusMessage(message, isError)
            if (!sent) {
                Button(
                    onClick = {
                        if (!isValidEmail(email)) {
                            message = "Enter the full email address on your account"
                            isError = true
                        } else if (!busy) {
                            busy = true
                            scope.launch {
                                when (val r = requestEmailSignIn(serverUrl, email)) {
                                    is KoApiResult.Success -> {
                                        sent = true
                                        message = r.value
                                        isError = false
                                    }

                                    is KoApiResult.Failure -> {
                                        message = if (r.unsupported) {
                                            "This campus hasn't enabled email sign-in for the app yet."
                                        } else {
                                            r.message
                                        }
                                        isError = true
                                    }
                                }
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = CircleShape,
                ) { BusyLabel(busy, if (methods.magicLink) "Email me a link" else "Email me a code") }
            } else {
                if (methods.emailOtp) {
                    Button(
                        onClick = {
                            if (code.length < 4) {
                                message = "Enter the code from your email"
                                isError = true
                            } else if (!busy) {
                                busy = true
                                scope.launch {
                                    val result = verifyEmailCode(serverUrl, email, code)
                                    busy = false
                                    when (result) {
                                        is KoLoginResult.Success -> {
                                            onLoginResult(result)
                                            onDismiss()
                                        }

                                        is KoLoginResult.Failure -> {
                                            message = result.message
                                            isError = true
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = CircleShape,
                    ) { BusyLabel(busy, "Verify code") }
                }
                TextButton(onClick = { sent = false; code = ""; message = null }) {
                    Text("Use a different email")
                }
            }
        }
    }
}

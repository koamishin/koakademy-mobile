package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.isValidEmail
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.completeAccountSignup
import com.example.myapplication.ui.lookupSignupEmail
import com.example.myapplication.ui.sendSignupOtp
import kotlinx.coroutines.launch

private enum class SignupStep { Email, VerifyRecord, Complete }

/**
 * Material 3 Expressive self-service Student & Faculty account activation sheet wired directly to
 * KoAkademy's built-in `/api/v1/auth/signup/email-lookup`, `/signup/send-otp`, and `/signup`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountSignupSheet(
    serverUrl: String,
    institutionName: String,
    initialEmail: String,
    onSignedUp: (KoLoginResult.Success) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(SignupStep.Email) }
    var email by remember { mutableStateOf(initialEmail.takeIf { '@' in it }.orEmpty()) }
    var userType by remember { mutableStateOf("student") }
    var identifier by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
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
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Expressive step pills
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SignupStep.entries.forEachIndexed { idx, s ->
                    val active = s == step
                    val done = idx < step.ordinal
                    Surface(
                        modifier = Modifier.width(if (active) 28.dp else 10.dp).height(6.dp),
                        shape = CircleShape,
                        color = when {
                            active -> colors.primary
                            done -> colors.primary.copy(alpha = 0.5f)
                            else -> colors.surfaceContainerHighest
                        },
                    ) {}
                }
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 12 }) togetherWith fadeOut(tween(140))
                },
                label = "signupStep",
            ) { current ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (current) {
                        SignupStep.Email -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Account activation · 1 of 3",
                                title = "Activate your account",
                                body = "Enter the school email registered with $institutionName. We'll verify your student or faculty record.",
                                icon = Icons.Outlined.PersonAdd,
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("Registered school email") },
                                leadingIcon = { Icon(Icons.Outlined.MailOutline, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            )
                            ExpressiveStatusBanner(message, isError)
                            Button(
                                onClick = {
                                    if (!isValidEmail(email)) {
                                        message = "Enter a valid school email address"
                                        isError = true
                                    } else if (!busy) {
                                        busy = true
                                        message = null
                                        scope.launch {
                                            when (val res = lookupSignupEmail(serverUrl, email)) {
                                                is KoApiResult.Success -> {
                                                    val info = res.value
                                                    if (info.found) {
                                                        userType = info.userType.ifBlank { "student" }
                                                        message = null
                                                        isError = false
                                                        step = SignupStep.VerifyRecord
                                                    } else {
                                                        message = info.message.ifBlank {
                                                            "Email not found in registrar records."
                                                        }
                                                        isError = true
                                                    }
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
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = CircleShape,
                            ) { ExpressiveBusyLabel(busy, "Continue") }
                        }

                        SignupStep.VerifyRecord -> {
                            val isFaculty = userType.equals("faculty", ignoreCase = true)
                            ExpressiveSheetHeader(
                                eyebrow = "Account activation · 2 of 3",
                                title = if (isFaculty) "Verify faculty record" else "Verify student record",
                                body = if (isFaculty) {
                                    "Enter your Faculty ID (if issued) to send a 6-digit verification code to ${email.trim()}."
                                } else {
                                    "Enter your Student ID or LRN so we can match your record and email a 6-digit verification code to ${email.trim()}."
                                },
                                icon = Icons.Outlined.Badge,
                            )
                            OutlinedTextField(
                                value = identifier,
                                onValueChange = { identifier = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text(if (isFaculty) "Faculty ID (optional)" else "Student ID or LRN") },
                                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                                singleLine = true,
                            )
                            ExpressiveStatusBanner(message, isError)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { step = SignupStep.Email; message = null },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = CircleShape,
                                ) { Text("Back") }
                                Button(
                                    onClick = {
                                        if (!isFaculty && identifier.trim().isEmpty()) {
                                            message = "Enter your Student ID or LRN"
                                            isError = true
                                        } else if (!busy) {
                                            busy = true
                                            message = null
                                            scope.launch {
                                                when (val res = sendSignupOtp(serverUrl, email, userType, identifier)) {
                                                    is KoApiResult.Success -> {
                                                        message = res.value
                                                        isError = false
                                                        step = SignupStep.Complete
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
                                    modifier = Modifier.weight(1.45f).height(52.dp),
                                    shape = CircleShape,
                                ) { ExpressiveBusyLabel(busy, "Send code") }
                            }
                        }

                        SignupStep.Complete -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Account activation · 3 of 3",
                                title = "Set up your account",
                                body = "Enter the 6-digit code emailed to ${email.trim()}, your display name, and choose a password.",
                                icon = Icons.Outlined.Pin,
                            )
                            OutlinedTextField(
                                value = otp,
                                onValueChange = { otp = it.trim(); message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("6-digit verification code") },
                                leadingIcon = { Icon(Icons.Outlined.Pin, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            )
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("Full name") },
                                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                                singleLine = true,
                            )
                            val visual = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (showPassword) "Hide password" else "Show password",
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = visual,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("Confirm password") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                singleLine = true,
                                visualTransformation = visual,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            )
                            ExpressiveStatusBanner(message, isError)
                            Button(
                                onClick = {
                                    val problem = when {
                                        otp.length < 4 -> "Enter the 6-digit verification code from your email"
                                        fullName.trim().length < 2 -> "Enter your full name"
                                        else -> validateNewPassword(password, confirmPassword)
                                    }
                                    if (problem != null) {
                                        message = problem
                                        isError = true
                                    } else if (!busy) {
                                        busy = true
                                        message = null
                                        scope.launch {
                                            val result = completeAccountSignup(
                                                serverUrl = serverUrl,
                                                email = email,
                                                userType = userType,
                                                name = fullName,
                                                identifier = identifier,
                                                otp = otp,
                                                password = password,
                                            )
                                            busy = false
                                            when (result) {
                                                is KoLoginResult.Success -> {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onSignedUp(result)
                                                    onDismiss()
                                                }

                                                is KoLoginResult.Failure -> {
                                                    message = result.message
                                                    isError = true
                                                }

                                                is KoLoginResult.TwoFactorRequired -> {
                                                    message = result.message
                                                    isError = false
                                                }
                                            }
                                        }
                                    }
                                },
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = CircleShape,
                            ) { ExpressiveBusyLabel(busy, "Activate & sign in") }
                            TextButton(onClick = { step = SignupStep.VerifyRecord; message = null }) {
                                Text("Resend code or change ID")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveBusyLabel(busy: Boolean, idle: String) {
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

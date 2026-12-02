package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.example.myapplication.auth.isValidEmail
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.completeAccountSignup
import com.example.myapplication.ui.lookupSignupEmail
import com.example.myapplication.ui.sendSignupOtp
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SoftStarburstShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Mirrors the KoAkademy web portal's 4-step `SignupStepper`:
 * 1. Find roster record (email lookup)
 * 2. Create full name & personal password (live policy checks)
 * 3. Confirm campus ID (Student ID/LRN or optional Faculty ID) & send 6-digit OTP
 * 4. Confirm 6-digit email code (with 60s resend cooldown) → instant portal access
 */
private enum class SignupStep { Email, Credentials, CampusId, VerifyOtp }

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
    var accountAlreadyExists by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    var identifier by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpCooldown by remember { mutableIntStateOf(0) }

    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    LaunchedEffect(otpCooldown) {
        if (otpCooldown > 0) {
            delay(1_000L)
            otpCooldown -= 1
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
            // 4-step expressive progress pills matching the web portal's 4-step roadmap
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SignupStep.entries.forEachIndexed { idx, s ->
                    val active = s == step
                    val done = idx < step.ordinal
                    val width by animateDpAsState(
                        targetValue = if (active) 28.dp else 10.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                        label = "signupStepWidth",
                    )
                    val tint by animateColorAsState(
                        targetValue = when {
                            active -> colors.primary
                            done -> colors.primary.copy(alpha = 0.50f)
                            else -> colors.surfaceContainerHighest
                        },
                        animationSpec = KoMotion.color,
                        label = "signupStepTint",
                    )
                    Surface(
                        modifier = Modifier.width(width).height(6.dp),
                        shape = CircleShape,
                        color = tint,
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
                                eyebrow = "Step 1 of 4 · Find your record",
                                title = "Activate your account",
                                body = "Enter the email registered with $institutionName admissions, registrar, or HR.",
                                icon = Icons.Outlined.PersonAdd,
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    message = null
                                    accountAlreadyExists = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("Registered school email") },
                                leadingIcon = { Icon(Icons.Outlined.MailOutline, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            )
                            ExpressiveStatusBanner(message, isError)
                            if (accountAlreadyExists) {
                                FilledTonalButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = CircleShape,
                                ) { Text("Back to sign in") }
                            } else {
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
                                                            step = SignupStep.Credentials
                                                        } else {
                                                            accountAlreadyExists = info.accountExists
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
                                ) { ExpressiveBusyLabel(busy, "Find my record") }
                            }
                        }

                        SignupStep.Credentials -> {
                            val roleTrack = if (userType.equals("faculty", ignoreCase = true)) "Faculty" else "Student"
                            ExpressiveSheetHeader(
                                eyebrow = "Step 2 of 4 · $roleTrack account",
                                title = "Create your password",
                                body = "We found your $roleTrack record for ${email.trim()}. Set your display name and a personal password.",
                                icon = Icons.Outlined.Key,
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
                                visualTransformation = if (showPassword) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("Confirm password") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                        Icon(
                                            if (showConfirmPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (showConfirmPassword) "Hide password" else "Show password",
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (showConfirmPassword) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            )

                            // Live password policy requirements (mirrors PasswordRequirements on web)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    PasswordCheckRow(
                                        met = password.length >= 8,
                                        label = "At least 8 characters",
                                    )
                                    PasswordCheckRow(
                                        met = password.isNotEmpty() && password == confirmPassword,
                                        label = "Passwords match",
                                    )
                                }
                            }

                            ExpressiveStatusBanner(message, isError)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { step = SignupStep.Email; message = null },
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = CircleShape,
                                ) { Text("Back") }
                                Button(
                                    onClick = {
                                        val problem = when {
                                            fullName.trim().length < 2 -> "Enter your full name"
                                            else -> validateNewPassword(password, confirmPassword)
                                        }
                                        if (problem != null) {
                                            message = problem
                                            isError = true
                                        } else {
                                            message = null
                                            isError = false
                                            step = SignupStep.CampusId
                                        }
                                    },
                                    modifier = Modifier.weight(1.45f).height(52.dp),
                                    shape = CircleShape,
                                ) { Text("Continue", style = MaterialTheme.typography.titleSmall) }
                            }
                        }

                        SignupStep.CampusId -> {
                            val isFaculty = userType.equals("faculty", ignoreCase = true)
                            ExpressiveSheetHeader(
                                eyebrow = "Step 3 of 4 · Confirm campus ID",
                                title = if (isFaculty) "Verify faculty ID" else "Confirm Student ID",
                                body = if (isFaculty) {
                                    "Enter the Faculty ID assigned by HR or your institution (optional if not issued)."
                                } else {
                                    "Found on your admission notice, registration slip, or campus ID card."
                                },
                                icon = Icons.Outlined.Badge,
                            )
                            OutlinedTextField(
                                value = identifier,
                                onValueChange = { identifier = it; message = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text(if (isFaculty) "Faculty ID (optional)" else "Student ID or LRN") },
                                placeholder = { Text(if (isFaculty) "e.g. FAC-2026-001" else "e.g. 2026-0001") },
                                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                                singleLine = true,
                            )
                            ExpressiveStatusBanner(message, isError)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { step = SignupStep.Credentials; message = null },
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
                                                        otpCooldown = 60
                                                        step = SignupStep.VerifyOtp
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
                                    modifier = Modifier.weight(1.55f).height(52.dp),
                                    shape = CircleShape,
                                ) { ExpressiveBusyLabel(busy, "Send 6-digit code") }
                            }
                        }

                        SignupStep.VerifyOtp -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Step 4 of 4 · Verify email",
                                title = "Enter your 6-digit code",
                                body = "Enter the one-time verification code sent to ${email.trim()} for instant portal access.",
                                icon = Icons.Outlined.MarkEmailRead,
                                badgeShape = SoftStarburstShape(),
                                badgeContainerColor = colors.tertiaryContainer,
                                badgeContentColor = colors.onTertiaryContainer,
                            )
                            OutlinedTextField(
                                value = otp,
                                onValueChange = { next ->
                                    otp = next.filter { it.isDigit() }.take(6)
                                    message = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                label = { Text("6-digit verification code") },
                                leadingIcon = { Icon(Icons.Outlined.Pin, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            )
                            ExpressiveStatusBanner(message, isError)
                            Button(
                                onClick = {
                                    if (otp.length < 6) {
                                        message = "Enter the full 6-digit verification code"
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = { step = SignupStep.CampusId; message = null },
                                    enabled = !busy,
                                ) { Text("Change ID") }

                                TextButton(
                                    onClick = {
                                        if (busy || otpCooldown > 0) return@TextButton
                                        busy = true
                                        message = null
                                        scope.launch {
                                            when (val res = sendSignupOtp(serverUrl, email, userType, identifier)) {
                                                is KoApiResult.Success -> {
                                                    message = res.value
                                                    isError = false
                                                    otpCooldown = 60
                                                }

                                                is KoApiResult.Failure -> {
                                                    message = res.message
                                                    isError = true
                                                }
                                            }
                                            busy = false
                                        }
                                    },
                                    enabled = !busy && otpCooldown == 0,
                                ) {
                                    Text(if (otpCooldown > 0) "Resend in ${otpCooldown}s" else "Resend code")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordCheckRow(met: Boolean, label: String) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (met) colors.primary else colors.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (met) colors.onSurface else colors.onSurfaceVariant,
        )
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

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Pin
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.SocialProvider
import com.example.myapplication.auth.isValidEmail
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.NativeCredentialResult
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoOtpField
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.confirmPasswordReset
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.requestEmailSignIn
import com.example.myapplication.ui.requestPasskeyChallenge
import com.example.myapplication.ui.requestPasswordReset
import com.example.myapplication.ui.sendTwoFactorEmailCode
import com.example.myapplication.ui.signInWithGoogleIdToken
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.verifyEmailCode
import com.example.myapplication.ui.verifyPasskeyAssertion
import com.example.myapplication.ui.verifyTwoFactorChallenge
import kotlinx.coroutines.launch

/**
 * Quiet bottom tonal pills rendered beneath the Perforated Credential Card on [LoginScreen]:
 * Passkey, Email code / Magic link, Google Credential Manager, and school-enabled Socialite providers.
 */
@OptIn(ExperimentalLayoutApi::class)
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
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    fun signInWithPasskey() {
        onError("")
        scope.launch {
            onBusyChange(true)
            val email = accountInput.trim().takeIf { '@' in it }
            when (val challenge = requestPasskeyChallenge(serverUrl, email)) {
                is KoApiResult.Failure -> onError(
                    if (challenge.unsupported) {
                        "This campus hasn't enabled mobile passkeys yet."
                    } else {
                        challenge.message
                    },
                )

                is KoApiResult.Success -> {
                    when (val assertion = platformActions.getPasskeyAssertion(challenge.value.requestOptionsJson)) {
                        is NativeCredentialResult.Success -> {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLoginResult(
                                verifyPasskeyAssertion(serverUrl, challenge.value.challengeId, assertion.payload),
                            )
                        }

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
                is NativeCredentialResult.Success -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLoginResult(signInWithGoogleIdToken(serverUrl, token.payload))
                }

                NativeCredentialResult.Cancelled -> Unit
                is NativeCredentialResult.Unavailable -> onError(token.message)
                is NativeCredentialResult.Failure -> onError(token.message)
            }
            onBusyChange(false)
        }
    }

    fun launchWebSocial(provider: SocialProvider) {
        onError("")
        val cleanBase = serverUrl.trim().trimEnd('/')
        val baseUrl = provider.redirectUrl?.takeIf { it.isNotBlank() }
            ?: "$cleanBase/api/v1/auth/social/${provider.key}/redirect?mobile=1"
        platformActions.openExternalAuthUrl(baseUrl)
    }

    val pills = buildList<Triple<String, ImageVector, () -> Unit>> {
        if (methods.passkeys) {
            add(Triple("Passkey", Icons.Outlined.Key, ::signInWithPasskey))
        }
        if (methods.hasPasswordlessEmail) {
            add(
                Triple(
                    if (methods.magicLink && !methods.emailOtp) "Magic link" else "Email code",
                    Icons.Outlined.MailOutline,
                    onOpenEmailSheet,
                ),
            )
        }
        if (methods.google) {
            add(Triple("Google", Icons.Outlined.AccountCircle, ::signInWithGoogle))
        }
        methods.webSocialProviders.forEach { provider ->
            add(Triple(provider.label, Icons.Outlined.Public) { launchWebSocial(provider) })
        }
    }

    if (pills.isNotEmpty()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            maxItemsInEachRow = 2,
        ) {
            pills.forEach { (label, icon, onClick) ->
                QuietTonalAuthPill(
                    label = label,
                    icon = icon,
                    emphasized = icon == Icons.Outlined.Key,
                    enabled = !busy,
                    onClick = onClick,
                )
            }
        }
    }
}

@Composable
private fun QuietTonalAuthPill(
    label: String,
    icon: ImageVector,
    emphasized: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (enabled) pressScale(interactionSource) else 1f

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = Modifier
            .defaultMinSize(minHeight = 46.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        color = if (emphasized) colors.primaryContainer else colors.surfaceContainerHigh,
        contentColor = if (emphasized) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (emphasized) {
                colors.primary.copy(alpha = 0.25f)
            } else {
                colors.outlineVariant.copy(alpha = 0.50f)
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun ExpressiveSheetHeader(
    eyebrow: String,
    title: String,
    body: String,
    icon: ImageVector,
    badgeShape: Shape = SquircleShape,
    badgeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    badgeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(50.dp),
            shape = badgeShape,
            color = badgeContainerColor,
            contentColor = badgeContentColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(23.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = colors.primary,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
            )
        }
    }
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
    )
}

@Composable
internal fun ExpressiveStatusBanner(message: String?, isError: Boolean) {
    if (message.isNullOrBlank()) return
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (isError) colors.errorContainer else colors.tertiaryContainer,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) colors.onErrorContainer else colors.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun StepProgressPills(totalSteps: Int, currentStep: Int) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 0 until totalSteps) {
            val active = i == currentStep
            val completed = i < currentStep
            val width by animateDpAsState(
                targetValue = if (active) 28.dp else 10.dp,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                label = "stepWidth",
            )
            val tint by animateColorAsState(
                targetValue = when {
                    active -> colors.primary
                    completed -> colors.primary.copy(alpha = 0.50f)
                    else -> colors.surfaceContainerHighest
                },
                animationSpec = KoMotion.color,
                label = "stepTint",
            )
            Surface(
                modifier = Modifier.width(width).height(6.dp),
                shape = CircleShape,
                color = tint,
            ) {}
        }
    }
}

/**
 * Two-Factor Challenge sheet with 6-cell tactile [KoOtpField] (or [KoTextField] for recovery codes),
 * [KoMorphChip] method selectors, and [KoButton]s.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TwoFactorChallengeSheet(
    challenge: KoLoginResult.TwoFactorRequired,
    serverUrl: String,
    onSuccess: (KoLoginResult.Success) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val availableMethods = remember(challenge.methods) {
        challenge.methods.ifEmpty { listOf("authenticator") }
    }
    var activeMethod by remember(challenge.challengeId) { mutableStateOf(availableMethods.first()) }
    var code by remember(challenge.challengeId) { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var sendingEmail by remember { mutableStateOf(false) }
    var statusMessage by remember(challenge.challengeId) {
        mutableStateOf(
            if (challenge.emailCodeSent) "A 6-digit verification code was sent to your email." else null,
        )
    }
    var isError by remember { mutableStateOf(false) }

    fun submitCode(submittedValue: String = code) {
        val trimmed = submittedValue.trim()
        if (trimmed.isEmpty()) {
            statusMessage = if (activeMethod == "recovery_code") {
                "Enter one of your backup recovery codes"
            } else {
                "Enter the 6-digit verification code"
            }
            isError = true
            return
        }
        if (busy) return
        busy = true
        statusMessage = null
        scope.launch {
            val result = if (activeMethod == "recovery_code") {
                verifyTwoFactorChallenge(serverUrl, challenge.challengeId, recoveryCode = trimmed)
            } else {
                verifyTwoFactorChallenge(serverUrl, challenge.challengeId, code = trimmed)
            }
            busy = false
            when (result) {
                is KoLoginResult.Success -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSuccess(result)
                }

                is KoLoginResult.Failure -> {
                    statusMessage = result.message
                    isError = true
                }

                is KoLoginResult.TwoFactorRequired -> {
                    statusMessage = result.message
                    isError = true
                }
            }
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveSheetHeader(
                eyebrow = "Two-factor security",
                title = "Verify it's you",
                body = when (activeMethod) {
                    "email" -> "Request a 6-digit code to your institutional email, then enter it below."
                    "recovery_code" -> "Enter one of the single-use recovery codes from your account security setup."
                    else -> "Enter the 6-digit code from your authenticator app to finish signing in."
                },
                icon = Icons.Outlined.Security,
            )

            if (availableMethods.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    availableMethods.forEach { method ->
                        val (label, icon) = when (method) {
                            "email" -> "Email" to Icons.Outlined.MailOutline
                            "recovery_code" -> "Recovery" to Icons.Outlined.VpnKey
                            else -> "Authenticator" to Icons.Outlined.Smartphone
                        }
                        KoMorphChip(
                            label = label,
                            icon = icon,
                            selected = activeMethod == method,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                activeMethod = method
                                code = ""
                                statusMessage = null
                            },
                        )
                    }
                }
            }

            if (activeMethod == "email") {
                KoButton(
                    text = "Email me a 6-digit code",
                    onClick = {
                        if (sendingEmail) return@KoButton
                        sendingEmail = true
                        statusMessage = null
                        scope.launch {
                            when (val r = sendTwoFactorEmailCode(serverUrl, challenge.challengeId)) {
                                is KoApiResult.Success -> {
                                    statusMessage = r.value
                                    isError = false
                                }

                                is KoApiResult.Failure -> {
                                    statusMessage = r.message
                                    isError = true
                                }
                            }
                            sendingEmail = false
                        }
                    },
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    enabled = !busy,
                    loading = sendingEmail,
                    loadingText = "Sending code…",
                    leadingIcon = Icons.Outlined.MailOutline,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (activeMethod == "recovery_code") {
                KoTextField(
                    value = code,
                    onValueChange = { code = it; statusMessage = null },
                    label = "Recovery code",
                    placeholder = "XXXX-XXXX",
                    leadingIcon = Icons.Outlined.VpnKey,
                    isError = isError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                )
            } else {
                KoOtpField(
                    value = code,
                    onValueChange = {
                        code = it
                        statusMessage = null
                        isError = false
                    },
                    label = "6-digit verification code",
                    isError = isError,
                    enabled = !busy,
                    onComplete = { completed -> submitCode(completed) },
                )
            }

            ExpressiveStatusBanner(statusMessage, isError)

            KoButton(
                text = "Verify & sign in",
                onClick = { submitCode() },
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Large,
                loading = busy,
                loadingText = "Verifying…",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private enum class ResetStep { Email, Code, Done, RegistrarFallback }

/**
 * Self-service password reset sheet wired to KoAkademy's built-in
 * `POST /api/v1/auth/forgot-password` and `POST /api/v1/auth/reset-password`.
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
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(if (serverUrl == null) ResetStep.RegistrarFallback else ResetStep.Email) }
    var email by remember { mutableStateOf(initialEmail.takeIf { '@' in it }.orEmpty()) }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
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
            if (step != ResetStep.RegistrarFallback) {
                StepProgressPills(
                    totalSteps = 3,
                    currentStep = when (step) {
                        ResetStep.Email -> 0
                        ResetStep.Code -> 1
                        ResetStep.Done -> 2
                        ResetStep.RegistrarFallback -> 0
                    },
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 12 }) togetherWith fadeOut(tween(140))
                },
                label = "resetStep",
            ) { activeStep ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (activeStep) {
                        ResetStep.Email -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Account recovery",
                                title = "Reset your password",
                                body = "Enter the email on your $institutionName account and we'll send a reset token.",
                                icon = Icons.Outlined.Lock,
                            )
                            KoTextField(
                                value = email,
                                onValueChange = { email = it; message = null },
                                label = "Institutional email",
                                placeholder = "name@school.edu.ph",
                                leadingIcon = Icons.Outlined.MailOutline,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            )
                            ExpressiveStatusBanner(message, isError)
                            KoButton(
                                text = "Send reset email",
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
                                loading = busy,
                                loadingText = "Sending…",
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        ResetStep.Code -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Step 2 of 3",
                                title = "Set a new password",
                                body = "Paste the reset token emailed to ${email.trim()} and choose a new password.",
                                icon = Icons.Outlined.Pin,
                            )
                            KoTextField(
                                value = code,
                                onValueChange = { code = it.trim(); message = null },
                                label = "Reset token / code",
                                placeholder = "Paste token",
                                leadingIcon = Icons.Outlined.Pin,
                                singleLine = true,
                            )
                            KoTextField(
                                value = password,
                                onValueChange = { password = it; message = null },
                                label = "New password",
                                placeholder = "At least 8 characters",
                                leadingIcon = Icons.Outlined.Lock,
                                trailing = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            )
                            KoTextField(
                                value = confirm,
                                onValueChange = { confirm = it; message = null },
                                label = "Confirm new password",
                                placeholder = "Re-enter new password",
                                leadingIcon = Icons.Outlined.Lock,
                                singleLine = true,
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            )
                            ExpressiveStatusBanner(message, isError)
                            KoButton(
                                text = "Update password",
                                onClick = {
                                    val problem = when {
                                        code.isBlank() -> "Enter the reset token from your email"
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
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                                loading = busy,
                                loadingText = "Updating…",
                                modifier = Modifier.fillMaxWidth(),
                            )
                            KoButton(
                                text = "Use a different email",
                                onClick = { step = ResetStep.Email; message = null },
                                variant = KoButtonVariant.Subtle,
                                size = KoButtonSize.Medium,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        ResetStep.Done -> {
                            ExpressiveSheetHeader(
                                eyebrow = "All set",
                                title = "Password updated",
                                body = message ?: "You can sign in with your new password now.",
                                icon = Icons.Outlined.Check,
                                badgeShape = SoftStarburstShape(),
                                badgeContainerColor = colors.tertiaryContainer,
                                badgeContentColor = colors.onTertiaryContainer,
                            )
                            KoButton(
                                text = "Back to sign in",
                                onClick = onDismiss,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        ResetStep.RegistrarFallback -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Campus helpdesk",
                                title = "Reset your password",
                                body = "Resets are handled by your registrar or IT office. Bring a valid school ID, or email the IT helpdesk directly below.",
                                icon = Icons.Outlined.Lock,
                            )
                            if (supportEmail.isNotBlank()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = NotchShape,
                                    color = colors.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = supportEmail,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoButton(
                                    text = "Email IT",
                                    onClick = onEmailSupport,
                                    variant = KoButtonVariant.Tonal,
                                    size = KoButtonSize.Medium,
                                    leadingIcon = Icons.Outlined.MailOutline,
                                    modifier = Modifier.weight(1f),
                                )
                                KoButton(
                                    text = "Got it",
                                    onClick = onDismiss,
                                    variant = KoButtonVariant.Primary,
                                    size = KoButtonSize.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Passwordless email sign-in sheet featuring [KoBottomSheet], [KoTextField], and 6-cell tactile
 * [KoOtpField] with tabular numerals and automatic submit on 6th digit.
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
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf(initialEmail.takeIf { '@' in it }.orEmpty()) }
    var sent by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    fun submitEmailOtp(submittedCode: String = code) {
        if (submittedCode.length < 4) {
            message = "Enter the 6-digit code from your email"
            isError = true
            return
        }
        if (busy) return
        busy = true
        scope.launch {
            val result = verifyEmailCode(serverUrl, email, submittedCode)
            busy = false
            when (result) {
                is KoLoginResult.Success -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLoginResult(result)
                    onDismiss()
                }

                is KoLoginResult.TwoFactorRequired -> {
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

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            StepProgressPills(totalSteps = 2, currentStep = if (sent) 1 else 0)

            AnimatedContent(
                targetState = sent,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 12 }) togetherWith fadeOut(tween(140))
                },
                label = "emailSignInStep",
            ) { isSent ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ExpressiveSheetHeader(
                        eyebrow = "Passwordless sign-in",
                        title = if (isSent) "Check your inbox" else "Sign in with email",
                        body = when {
                            isSent && methods.magicLink && methods.emailOtp ->
                                "Tap the magic link we emailed to ${email.trim()} on this device, or type the 6-digit code below."

                            isSent && methods.magicLink ->
                                "Tap the magic link we emailed to ${email.trim()} on this device to finish signing in."

                            isSent -> "Enter the 6-digit code we emailed to ${email.trim()}."
                            else -> "No password needed — we'll email you a secure, single-use sign-in."
                        },
                        icon = if (isSent) Icons.Outlined.MarkEmailRead else Icons.Outlined.MailOutline,
                        badgeShape = if (isSent) SoftStarburstShape() else SquircleShape,
                        badgeContainerColor = if (isSent) colors.tertiaryContainer else colors.primaryContainer,
                        badgeContentColor = if (isSent) colors.onTertiaryContainer else colors.onPrimaryContainer,
                    )

                    KoTextField(
                        value = email,
                        onValueChange = { email = it; message = null },
                        label = "Institutional email",
                        placeholder = "name@school.edu.ph",
                        leadingIcon = Icons.Outlined.MailOutline,
                        singleLine = true,
                        enabled = !isSent,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    )

                    if (isSent && methods.emailOtp) {
                        KoOtpField(
                            value = code,
                            onValueChange = {
                                code = it
                                message = null
                                isError = false
                            },
                            label = "6-digit email code",
                            isError = isError,
                            enabled = !busy,
                            onComplete = { completed -> submitEmailOtp(completed) },
                        )
                    }

                    ExpressiveStatusBanner(message, isError)

                    if (!isSent) {
                        KoButton(
                            text = if (methods.magicLink) "Email me a magic link" else "Email me a code",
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
                                                    "This campus hasn't enabled mobile magic links yet."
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
                            loading = busy,
                            loadingText = "Sending…",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        if (methods.emailOtp) {
                            KoButton(
                                text = "Verify code",
                                onClick = { submitEmailOtp() },
                                loading = busy,
                                loadingText = "Verifying…",
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        KoButton(
                            text = "Use a different email",
                            onClick = { sent = false; code = ""; message = null },
                            variant = KoButtonVariant.Subtle,
                            size = KoButtonSize.Medium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

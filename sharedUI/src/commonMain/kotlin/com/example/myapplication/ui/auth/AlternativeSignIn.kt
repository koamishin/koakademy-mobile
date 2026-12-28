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
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Fingerprint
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.SocialProvider
import com.example.myapplication.auth.classifyPasskeyError
import com.example.myapplication.auth.isValidEmail
import com.example.myapplication.auth.validateNewPassword
import com.example.myapplication.server.isSecureOrLocalUrl
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.NativeCredentialResult
import com.example.myapplication.ui.PendingSocialPkceStore
import com.example.myapplication.ui.generateAuthNonce
import com.example.myapplication.ui.generatePkcePair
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
import com.example.myapplication.ui.requestTwoFactorPasskeyOptions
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
import com.example.myapplication.ui.verifyTwoFactorPasskeyChallenge
import kotlinx.coroutines.launch

private data class AuthPillSpec(
    val label: String,
    val providerKey: String? = null,
    val icon: ImageVector = Icons.Outlined.Public,
    val emphasized: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Quiet bottom tonal pills rendered beneath the Perforated Credential Card on [LoginScreen]:
 * Passkey, Email code / Magic link, Google Credential Manager, and school-enabled Socialite providers.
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
    val colors = MaterialTheme.colorScheme
    val toolbarColorArgb = colors.surfaceContainer.toArgb()
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    fun launchWebSocial(provider: SocialProvider) {
        onError("")
        val cleanBase = serverUrl.trim().trimEnd('/')
        if (!isSecureOrLocalUrl(cleanBase)) {
            onError("Refusing insecure HTTP social sign-in. Connect over HTTPS.")
            return
        }
        val baseUrl = provider.redirectUrl
            ?.takeIf { it.isNotBlank() }
            ?.let { raw ->
                val authIdx = raw.indexOf("/auth/")
                val apiIdx = raw.indexOf("/api/")
                when {
                    authIdx >= 0 -> "$cleanBase${raw.substring(authIdx)}"
                    apiIdx >= 0 -> "$cleanBase${raw.substring(apiIdx)}"
                    else -> raw
                }
            }
            ?: "$cleanBase/auth/${provider.key}/redirect?mobile=1"
        if (!isSecureOrLocalUrl(baseUrl)) {
            onError("Refusing insecure OAuth redirect URL.")
            return
        }
        val pkce = generatePkcePair()
        PendingSocialPkceStore.store(cleanBase, pkce.codeVerifier)
        val sep = if ('?' in baseUrl) "&" else "?"
        val authUrl = "$baseUrl${sep}code_challenge=${pkce.codeChallenge}&code_challenge_method=S256"
        platformActions.openExternalAuthUrl(authUrl, toolbarColorArgb = toolbarColorArgb)
    }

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
                        is NativeCredentialResult.Failure -> {
                            val msg = if (methods.passkeyAppVerified == false) {
                                classifyPasskeyError(
                                    rawMessage = assertion.message,
                                    isCreate = false,
                                    appPackage = platformActions.currentAppPackageName(),
                                    appSha256 = platformActions.currentAppSigningSha256(),
                                    appVerified = false,
                                )
                            } else {
                                assertion.message
                            }
                            onError(msg)
                        }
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
            val rawNonce = generateAuthNonce()
            when (val token = platformActions.getGoogleIdToken(clientId, nonce = rawNonce)) {
                is NativeCredentialResult.Success -> {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val loginResult = signInWithGoogleIdToken(serverUrl, token.payload, nonce = rawNonce)
                    val apiErr = (loginResult as? KoLoginResult.Failure)?.error
                    val isTokenRejected = apiErr != null &&
                        apiErr.httpStatus == 401 &&
                        apiErr.rawSnippet?.contains("INVALID_GOOGLE_TOKEN") == true
                    val fallbackProvider = methods.googleProvider
                    if (isTokenRejected && fallbackProvider != null) {
                        launchWebSocial(fallbackProvider)
                    } else {
                        onLoginResult(loginResult)
                    }
                }

                NativeCredentialResult.Cancelled -> Unit
                is NativeCredentialResult.Unavailable,
                is NativeCredentialResult.Failure,
                -> {
                    // On Tier 1 multi-institution servers (where a self-hosted school's GCP project
                    // may not register com.koamishin.koakademy) or devices without Play Services,
                    // fall back seamlessly to the themed Chrome Custom Tab OAuth flow.
                    val fallbackProvider = methods.googleProvider
                    if (fallbackProvider != null) {
                        launchWebSocial(fallbackProvider)
                    } else {
                        val message = when (token) {
                            is NativeCredentialResult.Unavailable -> token.message
                            is NativeCredentialResult.Failure -> token.message
                        }
                        onError(message)
                    }
                }
            }
            onBusyChange(false)
        }
    }

    val secondaryPills = buildList {
        if (methods.google) {
            add(AuthPillSpec(label = "Google", providerKey = "google", icon = Icons.Outlined.AccountCircle, onClick = ::signInWithGoogle))
        }
        if (methods.hasPasswordlessEmail) {
            add(
                AuthPillSpec(
                    label = if (methods.magicLink && !methods.emailOtp) "Magic link" else "Email code",
                    icon = Icons.Outlined.MailOutline,
                    onClick = onOpenEmailSheet,
                ),
            )
        }
        methods.webSocialProviders.forEach { provider ->
            add(
                AuthPillSpec(
                    label = provider.label,
                    providerKey = provider.key,
                    icon = Icons.Outlined.Public,
                    onClick = { launchWebSocial(provider) },
                ),
            )
        }
    }

    if (methods.passkeys || secondaryPills.isNotEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "OR CONTINUE WITH",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 0.75.dp,
                    color = colors.outlineVariant.copy(alpha = 0.42f),
                )
            }

            // First-class formal Material 3 Expressive Passkey button (supports web-synced passkeys)
            if (methods.passkeys) {
                KoButton(
                    text = "Continue with Passkey",
                    onClick = ::signInWithPasskey,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Medium,
                    enabled = !busy,
                    leadingIcon = Icons.Outlined.Fingerprint,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Symmetric full-width rows for remaining providers (1 or 2 equal-width buttons per row)
            if (secondaryPills.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    secondaryPills.chunked(2).forEach { rowSpecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowSpecs.forEach { spec ->
                                val displayLabel = if (secondaryPills.size == 1) {
                                    "Continue with ${spec.label}"
                                } else {
                                    spec.label
                                }
                                QuietTonalAuthPill(
                                    label = displayLabel,
                                    icon = spec.icon,
                                    providerKey = spec.providerKey,
                                    emphasized = spec.emphasized,
                                    enabled = !busy,
                                    onClick = spec.onClick,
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

@Composable
private fun QuietTonalAuthPill(
    label: String,
    icon: ImageVector,
    providerKey: String?,
    emphasized: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (enabled) pressScale(interactionSource, pressedScale = 0.98f) else 1f

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(16.dp),
        color = if (emphasized) colors.primaryContainer.copy(alpha = 0.72f) else colors.surfaceContainerLow,
        contentColor = if (emphasized) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(
            width = 0.75.dp,
            color = if (emphasized) {
                colors.primary.copy(alpha = 0.24f)
            } else {
                colors.outlineVariant.copy(alpha = 0.55f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            if (providerKey != null) {
                SocialProviderMark(providerKey = providerKey, fallbackIcon = icon)
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SocialProviderMark(
    providerKey: String,
    fallbackIcon: ImageVector,
) {
    val colors = MaterialTheme.colorScheme
    when (providerKey.lowercase()) {
        "google" -> {
            Canvas(modifier = Modifier.size(18.dp)) {
                val strokeWidth = size.minDimension * 0.19f
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(inset, inset)
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                // Red top-left arc
                drawArc(Color(0xFFEA4335), startAngle = 205f, sweepAngle = 115f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                // Yellow left arc
                drawArc(Color(0xFFFBBC05), startAngle = 140f, sweepAngle = 68f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                // Green bottom arc
                drawArc(Color(0xFF34A853), startAngle = 42f, sweepAngle = 102f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                // Blue right-bottom arc + horizontal G crossbar
                drawArc(Color(0xFF4285F4), startAngle = -10f, sweepAngle = 56f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                drawLine(
                    color = Color(0xFF4285F4),
                    start = Offset(size.width * 0.52f, size.height * 0.50f),
                    end = Offset(size.width - inset, size.height * 0.50f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Butt,
                )
            }
        }

        "facebook" -> {
            Surface(
                modifier = Modifier.size(19.dp),
                shape = CircleShape,
                color = Color(0xFF1877F2),
                contentColor = Color.White,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "f",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                        ),
                    )
                }
            }
        }

        "linkedin" -> {
            Surface(
                modifier = Modifier.size(19.dp),
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFF0A66C2),
                contentColor = Color.White,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "in",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = (-0.4).sp,
                        ),
                    )
                }
            }
        }

        "twitter", "x" -> {
            Surface(
                modifier = Modifier.size(19.dp),
                shape = CircleShape,
                color = colors.onSurface,
                contentColor = colors.surface,
            ) {
                Canvas(modifier = Modifier.padding(5.dp).size(9.dp)) {
                    val stroke = size.minDimension * 0.18f
                    drawLine(
                        color = colors.surface,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = colors.surface,
                        start = Offset(size.width, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        "github" -> {
            Surface(
                modifier = Modifier.size(19.dp),
                shape = CircleShape,
                color = colors.onSurface,
                contentColor = colors.surface,
            ) {
                Canvas(modifier = Modifier.padding(4.dp).size(11.dp)) {
                    val stroke = size.minDimension * 0.15f
                    val nodeR = size.minDimension * 0.14f
                    val fg = colors.surface
                    // Clean git-branch mark (left trunk + right branch joining bottom node)
                    val leftX = size.width * 0.28f
                    val rightX = size.width * 0.74f
                    val topY = size.height * 0.22f
                    val botY = size.height * 0.78f
                    drawLine(fg, Offset(leftX, topY), Offset(leftX, botY), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(fg, Offset(rightX, topY), Offset(leftX, botY), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(fg, radius = nodeR, center = Offset(leftX, topY))
                    drawCircle(fg, radius = nodeR, center = Offset(rightX, topY))
                    drawCircle(fg, radius = nodeR, center = Offset(leftX, botY))
                }
            }
        }

        else -> {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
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
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun TwoFactorChallengeSheet(
    challenge: KoLoginResult.TwoFactorRequired,
    serverUrl: String,
    onSuccess: (KoLoginResult.Success) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()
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

    fun submitPasskeyChallenge() {
        if (busy) return
        busy = true
        statusMessage = null
        isError = false
        scope.launch {
            when (val optRes = requestTwoFactorPasskeyOptions(serverUrl, challenge.challengeId)) {
                is KoApiResult.Failure -> {
                    statusMessage = optRes.message
                    isError = true
                }

                is KoApiResult.Success -> {
                    when (val assertion = platformActions.getPasskeyAssertion(optRes.value.requestOptionsJson)) {
                        is NativeCredentialResult.Success -> {
                            when (
                                val result = verifyTwoFactorPasskeyChallenge(
                                    serverUrl = serverUrl,
                                    challengeId = challenge.challengeId,
                                    credentialJson = assertion.payload,
                                )
                            ) {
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

                        NativeCredentialResult.Cancelled -> Unit
                        is NativeCredentialResult.Unavailable -> {
                            statusMessage = assertion.message
                            isError = true
                        }

                        is NativeCredentialResult.Failure -> {
                            statusMessage = assertion.message
                            isError = true
                        }
                    }
                }
            }
            busy = false
        }
    }

    fun submitCode(submittedValue: String = code) {
        if (activeMethod == "passkey") {
            submitPasskeyChallenge()
            return
        }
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
                verifyTwoFactorChallenge(
                    serverUrl = serverUrl,
                    challengeId = challenge.challengeId,
                    recoveryCode = trimmed,
                    method = "recovery_code",
                )
            } else {
                verifyTwoFactorChallenge(
                    serverUrl = serverUrl,
                    challengeId = challenge.challengeId,
                    code = trimmed,
                    method = activeMethod,
                )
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
                    "passkey" -> "Confirm with your fingerprint, face, or saved passkey to finish signing in."
                    "email" -> "Request a 6-digit code to your institutional email, then enter it below."
                    "recovery_code" -> "Enter one of the single-use recovery codes from your account security setup."
                    else -> "Enter the 6-digit code from your authenticator app to finish signing in."
                },
                icon = if (activeMethod == "passkey") Icons.Outlined.Fingerprint else Icons.Outlined.Security,
            )

            if (availableMethods.size > 1) {
                if (availableMethods.size <= 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        availableMethods.forEach { method ->
                            val (label, icon) = when (method) {
                                "passkey" -> "Passkey" to Icons.Outlined.Fingerprint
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
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        availableMethods.forEach { method ->
                            val (label, icon) = when (method) {
                                "passkey" -> "Passkey" to Icons.Outlined.Fingerprint
                                "email" -> "Email" to Icons.Outlined.MailOutline
                                "recovery_code" -> "Recovery" to Icons.Outlined.VpnKey
                                else -> "Authenticator" to Icons.Outlined.Smartphone
                            }
                            KoMorphChip(
                                label = label,
                                icon = icon,
                                selected = activeMethod == method,
                                onClick = {
                                    activeMethod = method
                                    code = ""
                                    statusMessage = null
                                },
                            )
                        }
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

            when (activeMethod) {
                "passkey" -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NotchShape,
                        color = colors.primaryContainer.copy(alpha = 0.55f),
                        contentColor = colors.onPrimaryContainer,
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.2f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(42.dp),
                                shape = SquircleShape,
                                color = colors.primary,
                                contentColor = colors.onPrimary,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Fingerprint,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Ready for passkey verification",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Works with passkeys synced from the web portal or registered on this device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                                )
                            }
                        }
                    }
                }

                "recovery_code" -> {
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
                }

                else -> {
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
            }

            ExpressiveStatusBanner(statusMessage, isError)

            KoButton(
                text = if (activeMethod == "passkey") "Verify with Passkey" else "Verify & sign in",
                onClick = { submitCode() },
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Large,
                loading = busy,
                loadingText = if (activeMethod == "passkey") "Waiting for passkey…" else "Verifying…",
                leadingIcon = if (activeMethod == "passkey") Icons.Outlined.Fingerprint else null,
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

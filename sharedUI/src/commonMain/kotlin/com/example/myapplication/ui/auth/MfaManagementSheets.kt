package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhonelinkLock
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoMfaAppSetup
import com.example.myapplication.ui.KoMfaStatus
import com.example.myapplication.ui.beginMfaAppSetup
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoModalSheet
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.confirmMfaAppSetup
import com.example.myapplication.ui.disableMfaApp
import com.example.myapplication.ui.regenerateMfaRecoveryCodes
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.launch

private enum class AuthenticatorStep {
    Overview,
    Setup,
    RecoveryCodes,
}

private enum class AppPasswordAction {
    RegenerateCodes,
    RemoveApp,
}

/**
 * Full-featured Authenticator App (TOTP) setup, verification, recovery-codes vault, and removal
 * sheet launched from Profile → Security → Multi-factor authentication.
 * Supports live KoAkademy API calls and interactive Preview Mode simulation.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AuthenticatorAppSheet(
    serverUrl: String,
    bearerToken: String?,
    institutionName: String,
    accountEmail: String,
    status: KoMfaStatus,
    onStatusUpdated: (KoMfaStatus, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var currentStatus by remember(status) { mutableStateOf(status) }
    var step by remember { mutableStateOf(AuthenticatorStep.Overview) }
    var pendingSetup by remember { mutableStateOf<KoMfaAppSetup?>(null) }
    var verificationCode by remember { mutableStateOf("") }
    var visibleRecoveryCodes by remember { mutableStateOf<List<String>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }
    var copiedSecret by remember { mutableStateOf(false) }
    var copiedRecoveryCodes by remember { mutableStateOf(false) }
    var pendingPasswordAction by remember { mutableStateOf<AppPasswordAction?>(null) }

    fun startSetup() {
        if (busy) return
        feedback = null
        feedbackIsError = false
        copiedSecret = false
        verificationCode = ""
        val token = bearerToken?.takeIf { it.isNotBlank() }
        if (token == null || serverUrl.isBlank()) {
            val previewSecret = "KOAK2026AUTH7X9M"
            pendingSetup = KoMfaAppSetup(
                setupId = "preview-setup",
                secret = previewSecret,
                otpauthUri = "otpauth://totp/$institutionName:$accountEmail?secret=$previewSecret&issuer=$institutionName",
                qrCodeDataUri = null,
            )
            step = AuthenticatorStep.Setup
            return
        }
        busy = true
        scope.launch {
            when (val res = beginMfaAppSetup(serverUrl, token)) {
                is KoApiResult.Success -> {
                    pendingSetup = res.value
                    step = AuthenticatorStep.Setup
                }

                is KoApiResult.Failure -> {
                    feedback = if (res.unsupported) {
                        "This campus server needs a quick update before mobile authenticator setup is available. You can still configure it on the web portal."
                    } else {
                        res.message
                    }
                    feedbackIsError = true
                }
            }
            busy = false
        }
    }

    fun confirmSetup() {
        val setup = pendingSetup ?: return
        val cleanCode = verificationCode.filter { it.isDigit() }
        if (cleanCode.length < 6) {
            feedback = "Enter the 6-digit code shown in your authenticator app."
            feedbackIsError = true
            return
        }
        if (busy) return
        feedback = null
        feedbackIsError = false

        val token = bearerToken?.takeIf { it.isNotBlank() }
        if (token == null || serverUrl.isBlank()) {
            val sampleCodes = listOf(
                "KOA4-92MX", "T7PL-38VN", "Q5WR-61DJ", "H8ZC-40BK",
                "M2YF-74GS", "N9XE-15RT", "P3KL-86QW", "V6JD-29CH",
            )
            val updated = currentStatus.copy(
                authenticatorAppEnabled = true,
                recoveryCodesCount = sampleCodes.size,
                configuredMethodsCount = (if (currentStatus.emailAuthEnabled) 1 else 0) +
                    (if (currentStatus.passkeysCount > 0) 1 else 0) + 1,
                requiresTwoFactorChallenge = currentStatus.securityTwoFactorEnabled,
            )
            currentStatus = updated
            visibleRecoveryCodes = sampleCodes
            pendingSetup = null
            verificationCode = ""
            copiedRecoveryCodes = false
            step = AuthenticatorStep.RecoveryCodes
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onStatusUpdated(updated, "Preview: Authenticator app enabled.")
            return
        }

        busy = true
        scope.launch {
            when (val res = confirmMfaAppSetup(serverUrl, token, setup.setupId, cleanCode)) {
                is KoApiResult.Success -> {
                    val outcome = res.value
                    currentStatus = outcome.status
                    pendingSetup = null
                    verificationCode = ""
                    copiedRecoveryCodes = false
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStatusUpdated(outcome.status, outcome.message)
                    if (outcome.recoveryCodes.isNotEmpty()) {
                        visibleRecoveryCodes = outcome.recoveryCodes
                        step = AuthenticatorStep.RecoveryCodes
                    } else {
                        feedback = outcome.message
                        feedbackIsError = false
                        step = AuthenticatorStep.Overview
                    }
                }

                is KoApiResult.Failure -> {
                    feedback = res.message
                    feedbackIsError = true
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 14 }) togetherWith
                        fadeOut(tween(130))
                },
                label = "authenticatorAppStep",
            ) { activeStep ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    when (activeStep) {
                        AuthenticatorStep.Overview -> {
                            if (currentStatus.authenticatorAppEnabled) {
                                ExpressiveSheetHeader(
                                    eyebrow = "Multi-factor authentication",
                                    title = "Authenticator app active",
                                    body = "Your $institutionName account is protected with time-based one-time codes (TOTP).",
                                    icon = Icons.Outlined.VerifiedUser,
                                    badgeShape = MaterialShapes.SoftBurst.toShape(),
                                    badgeContainerColor = colors.tertiaryContainer,
                                    badgeContentColor = colors.onTertiaryContainer,
                                )

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = NotchShape,
                                    color = colors.surfaceContainerHigh,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Recovery codes",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = if (currentStatus.recoveryCodesCount <= 2) {
                                                    colors.errorContainer
                                                } else {
                                                    colors.primaryContainer
                                                },
                                            ) {
                                                Text(
                                                    text = "${currentStatus.recoveryCodesCount} remaining",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFeatureSettings = "tnum",
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = if (currentStatus.recoveryCodesCount <= 2) {
                                                        colors.onErrorContainer
                                                    } else {
                                                        colors.onPrimaryContainer
                                                    },
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (currentStatus.recoveryCodesCount <= 2) {
                                                "You are running low on backup codes. Regenerate a fresh set so you never lose access."
                                            } else {
                                                "Each recovery code can be used once if you ever lose access to your authenticator app."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }

                                if (!currentStatus.securityTwoFactorEnabled) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.secondaryContainer.copy(alpha = 0.6f),
                                    ) {
                                        Text(
                                            text = "Login protection is currently paused. Your authenticator app stays saved and will resume when you turn login protection back on.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSecondaryContainer,
                                            modifier = Modifier.padding(14.dp),
                                        )
                                    }
                                }

                                ExpressiveStatusBanner(feedback, feedbackIsError)

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    KoButton(
                                        text = "Regenerate recovery codes",
                                        onClick = {
                                            feedback = null
                                            pendingPasswordAction = AppPasswordAction.RegenerateCodes
                                        },
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Medium,
                                        leadingIcon = Icons.Outlined.Refresh,
                                        enabled = !busy,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    KoButton(
                                        text = "Remove authenticator app",
                                        onClick = {
                                            feedback = null
                                            pendingPasswordAction = AppPasswordAction.RemoveApp
                                        },
                                        variant = KoButtonVariant.Danger,
                                        size = KoButtonSize.Medium,
                                        leadingIcon = Icons.Outlined.DeleteOutline,
                                        enabled = !busy,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            } else {
                                ExpressiveSheetHeader(
                                    eyebrow = "Multi-factor authentication",
                                    title = "Authenticator app",
                                    body = "Generate 6-digit verification codes offline using Google Authenticator, Authy, 1Password, or Bitwarden.",
                                    icon = Icons.Outlined.PhonelinkLock,
                                    badgeShape = MaterialShapes.Arch.toShape(),
                                )

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = NotchShape,
                                    color = colors.surfaceContainerHigh,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        SetupBenefitRow("1", "Tap once to open directly in your authenticator app or scan the QR code.")
                                        SetupBenefitRow("2", "Confirm with a 6-digit code to activate across web and mobile.")
                                        SetupBenefitRow("3", "Save your single-use recovery codes for emergency access.")
                                    }
                                }

                                ExpressiveStatusBanner(feedback, feedbackIsError)

                                KoButton(
                                    text = "Set up authenticator app",
                                    onClick = ::startSetup,
                                    variant = KoButtonVariant.Primary,
                                    size = KoButtonSize.Medium,
                                    loading = busy,
                                    loadingText = "Preparing key…",
                                    leadingIcon = Icons.Outlined.QrCode2,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        AuthenticatorStep.Setup -> {
                            val setup = pendingSetup
                            ExpressiveSheetHeader(
                                eyebrow = "Step 1 of 2 · Link app",
                                title = "Connect authenticator",
                                body = "Add $institutionName to your authenticator app, then enter the 6-digit code below.",
                                icon = Icons.Outlined.QrCode2,
                                badgeShape = MaterialShapes.Cookie12Sided.toShape(),
                            )

                            if (setup != null) {
                                // 1-tap same-device deep link into installed authenticator app
                                KoButton(
                                    text = "Open in Authenticator App",
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val launched = platformActions.openExternalUri(setup.otpauthUri)
                                        if (!launched) {
                                            platformActions.copyToClipboard("KoAkademy Setup Key", setup.secret)
                                            copiedSecret = true
                                            feedback = "No authenticator app caught the link — setup key copied to your clipboard."
                                            feedbackIsError = false
                                        }
                                    },
                                    variant = KoButtonVariant.Tonal,
                                    size = KoButtonSize.Medium,
                                    leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                // Scannable QR Code for second-device enrollment
                                val qrBitmap = remember(setup.qrCodeDataUri) {
                                    setup.qrCodeDataUri?.let { platformActions.decodeBase64Image(it) }
                                }
                                if (qrBitmap != null) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
                                        ) {
                                            Image(
                                                bitmap = qrBitmap,
                                                contentDescription = "Authenticator setup QR code",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .padding(14.dp)
                                                    .size(184.dp),
                                            )
                                        }
                                    }
                                }

                                // Grouped manual setup key with 1-tap Copy
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = colors.surfaceContainerHigh,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = "MANUAL SETUP KEY",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 1.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = colors.onSurfaceVariant,
                                            )
                                            Text(
                                                text = setup.secret.chunked(4).joinToString(" "),
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = colors.onSurface,
                                            )
                                        }
                                        Surface(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                platformActions.copyToClipboard("KoAkademy Setup Key", setup.secret)
                                                copiedSecret = true
                                            },
                                            shape = CircleShape,
                                            color = if (copiedSecret) colors.tertiaryContainer else colors.primaryContainer,
                                            contentColor = if (copiedSecret) colors.onTertiaryContainer else colors.onPrimaryContainer,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (copiedSecret) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                                    contentDescription = "Copy setup key",
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Text(
                                                    text = if (copiedSecret) "Copied" else "Copy",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "STEP 2 · ENTER 6-DIGIT CODE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.1.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = colors.primary,
                                    )
                                    KoTextField(
                                        value = verificationCode,
                                        onValueChange = { raw ->
                                            verificationCode = raw.filter { it.isDigit() || it == ' ' }.take(7)
                                            if (feedbackIsError) feedback = null
                                        },
                                        label = "Verification code",
                                        placeholder = "123 456",
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    )
                                }

                                ExpressiveStatusBanner(feedback, feedbackIsError)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    KoButton(
                                        text = "Cancel",
                                        onClick = {
                                            pendingSetup = null
                                            verificationCode = ""
                                            feedback = null
                                            step = AuthenticatorStep.Overview
                                        },
                                        variant = KoButtonVariant.Subtle,
                                        size = KoButtonSize.Medium,
                                        enabled = !busy,
                                        modifier = Modifier.weight(1f),
                                    )
                                    KoButton(
                                        text = "Confirm",
                                        onClick = ::confirmSetup,
                                        variant = KoButtonVariant.Primary,
                                        size = KoButtonSize.Medium,
                                        loading = busy,
                                        loadingText = "Verifying…",
                                        enabled = verificationCode.count { it.isDigit() } >= 6,
                                        modifier = Modifier.weight(1.4f),
                                    )
                                }
                            }
                        }

                        AuthenticatorStep.RecoveryCodes -> {
                            ExpressiveSheetHeader(
                                eyebrow = "Backup access",
                                title = "Save your recovery codes",
                                body = "Store these single-use codes in a secure place now. For your security, they won't be shown again after you leave.",
                                icon = Icons.Outlined.VerifiedUser,
                                badgeShape = MaterialShapes.SoftBurst.toShape(),
                                badgeContainerColor = colors.tertiaryContainer,
                                badgeContentColor = colors.onTertiaryContainer,
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = NotchShape,
                                color = colors.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.22f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    visibleRecoveryCodes.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            pair.forEach { code ->
                                                Surface(
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = colors.surface,
                                                ) {
                                                    Text(
                                                        text = code,
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontFamily = FontFamily.Monospace,
                                                            fontWeight = FontWeight.Bold,
                                                            letterSpacing = 0.6.sp,
                                                        ),
                                                        color = colors.onSurface,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                                                    )
                                                }
                                            }
                                            if (pair.size == 1) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            val formattedExport = remember(visibleRecoveryCodes, institutionName, accountEmail) {
                                buildString {
                                    appendLine("$institutionName Recovery Codes ($accountEmail)")
                                    appendLine("Each code can be used once to sign in if you lose your authenticator app:")
                                    appendLine()
                                    visibleRecoveryCodes.forEach { appendLine(it) }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoButton(
                                    text = if (copiedRecoveryCodes) "Copied" else "Copy all",
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        platformActions.copyToClipboard("$institutionName Recovery Codes", formattedExport)
                                        copiedRecoveryCodes = true
                                    },
                                    variant = KoButtonVariant.Tonal,
                                    size = KoButtonSize.Medium,
                                    leadingIcon = if (copiedRecoveryCodes) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                    modifier = Modifier.weight(1f),
                                )
                                KoButton(
                                    text = "Share / Save",
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        platformActions.shareText("$institutionName Recovery Codes", formattedExport)
                                    },
                                    variant = KoButtonVariant.Subtle,
                                    size = KoButtonSize.Medium,
                                    leadingIcon = Icons.Outlined.Share,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            KoButton(
                                text = "I have saved these codes",
                                onClick = {
                                    visibleRecoveryCodes = emptyList()
                                    step = AuthenticatorStep.Overview
                                },
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Medium,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    pendingPasswordAction?.let { action ->
        val isRemove = action == AppPasswordAction.RemoveApp
        MfaPasswordConfirmModal(
            eyebrow = if (isRemove) "Remove authenticator app" else "Regenerate recovery codes",
            title = if (isRemove) "Remove authenticator app?" else "Generate new recovery codes?",
            body = if (isRemove) {
                "Your authenticator app and existing recovery codes will stop working immediately."
            } else {
                "All previously saved recovery codes will be invalidated and replaced with a fresh set."
            },
            confirmText = if (isRemove) "Remove" else "Regenerate",
            isDanger = isRemove,
            requirePassword = currentStatus.hasPassword,
            icon = if (isRemove) Icons.Outlined.DeleteOutline else Icons.Outlined.Refresh,
            onDismiss = { pendingPasswordAction = null },
            onConfirm = { password ->
                val token = bearerToken?.takeIf { it.isNotBlank() }
                if (token == null || serverUrl.isBlank()) {
                    if (isRemove) {
                        val updated = currentStatus.copy(
                            authenticatorAppEnabled = false,
                            recoveryCodesCount = 0,
                            configuredMethodsCount = (if (currentStatus.emailAuthEnabled) 1 else 0) +
                                (if (currentStatus.passkeysCount > 0) 1 else 0),
                            requiresTwoFactorChallenge = currentStatus.securityTwoFactorEnabled &&
                                (currentStatus.emailAuthEnabled || currentStatus.passkeysCount > 0),
                        )
                        currentStatus = updated
                        pendingPasswordAction = null
                        feedback = "Preview: Authenticator app removed."
                        feedbackIsError = false
                        onStatusUpdated(updated, "Preview: Authenticator app removed.")
                    } else {
                        val freshCodes = listOf(
                            "NEW1-44KP", "NEW2-87QZ", "NEW3-19MT", "NEW4-63LX",
                            "NEW5-52BV", "NEW6-90HR", "NEW7-38CN", "NEW8-71WD",
                        )
                        val updated = currentStatus.copy(recoveryCodesCount = freshCodes.size)
                        currentStatus = updated
                        visibleRecoveryCodes = freshCodes
                        copiedRecoveryCodes = false
                        pendingPasswordAction = null
                        step = AuthenticatorStep.RecoveryCodes
                        onStatusUpdated(updated, "Preview: Recovery codes regenerated.")
                    }
                    null
                } else {
                    val result = if (isRemove) {
                        disableMfaApp(serverUrl, token, password)
                    } else {
                        regenerateMfaRecoveryCodes(serverUrl, token, password)
                    }
                    when (result) {
                        is KoApiResult.Success -> {
                            val outcome = result.value
                            currentStatus = outcome.status
                            pendingPasswordAction = null
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStatusUpdated(outcome.status, outcome.message)
                            if (!isRemove && outcome.recoveryCodes.isNotEmpty()) {
                                visibleRecoveryCodes = outcome.recoveryCodes
                                copiedRecoveryCodes = false
                                step = AuthenticatorStep.RecoveryCodes
                            } else {
                                feedback = outcome.message
                                feedbackIsError = false
                            }
                            null
                        }

                        is KoApiResult.Failure -> result.message
                    }
                }
            },
        )
    }
}

/**
 * Reusable password-confirmation modal for sensitive MFA actions (pausing login protection,
 * disabling email codes, regenerating recovery codes, or removing the authenticator app).
 * Keeps the modal open with an inline error when password verification fails.
 */
@Composable
fun MfaPasswordConfirmModal(
    eyebrow: String,
    title: String,
    body: String,
    confirmText: String,
    requirePassword: Boolean,
    onDismiss: () -> Unit,
    onConfirm: suspend (password: String?) -> String?,
    isDanger: Boolean = false,
    icon: ImageVector = Icons.Outlined.Shield,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    KoModalSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        eyebrow = eyebrow,
        title = title,
        body = if (requirePassword) "$body Confirm your current password to continue." else body,
        icon = icon,
        iconContainerColor = if (isDanger) colors.errorContainer else colors.primaryContainer,
        iconContentColor = if (isDanger) colors.onErrorContainer else colors.onPrimaryContainer,
        dismissText = "Cancel",
        onDismissClick = { if (!busy) onDismiss() },
        confirmText = if (busy) "Working…" else confirmText,
        confirmVariant = if (isDanger) KoButtonVariant.Danger else KoButtonVariant.Primary,
        confirmEnabled = !busy && (!requirePassword || password.isNotBlank()),
        onConfirm = {
            if (busy) return@KoModalSheet
            if (requirePassword && password.isBlank()) {
                errorMessage = "Enter your current password."
                return@KoModalSheet
            }
            busy = true
            errorMessage = null
            scope.launch {
                val err = onConfirm(if (requirePassword) password else null)
                busy = false
                if (err != null) {
                    errorMessage = err
                }
            }
        },
    ) {
        if (requirePassword) {
            KoTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                label = "Current password",
                placeholder = "••••••••",
                leadingIcon = Icons.Outlined.Lock,
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailing = {
                    IconButton(
                        onClick = { showPassword = !showPassword },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password",
                            modifier = Modifier.size(19.dp),
                        )
                    }
                },
            )
        }
        errorMessage?.let { msg ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
            )
        }
    }
}

@Composable
private fun SetupBenefitRow(number: String, text: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(SquircleShape)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

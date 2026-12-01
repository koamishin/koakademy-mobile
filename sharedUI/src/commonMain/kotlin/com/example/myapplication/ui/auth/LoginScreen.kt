package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.MagicLinkTarget
import com.example.myapplication.auth.SocialCallbackTarget
import com.example.myapplication.auth.advertisedAuthMethods
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.exchangeSocialAuthCode
import com.example.myapplication.ui.fetchAuthMethods
import com.example.myapplication.ui.loginToKoAkademy
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.pressScale
import com.example.myapplication.ui.verifyMagicLink
import kotlinx.coroutines.launch

private enum class CredentialKind { Default, StudentId, Faculty, Admin, Email }

private fun senseCredentialKind(input: String): CredentialKind {
    val trimmed = input.trim()
    return when {
        trimmed.isEmpty() -> CredentialKind.Default
        '@' in trimmed -> CredentialKind.Email
        trimmed.startsWith("F-", ignoreCase = true) -> CredentialKind.Faculty
        trimmed.startsWith("A-", ignoreCase = true) -> CredentialKind.Admin
        trimmed.first().isDigit() -> CredentialKind.StudentId
        else -> CredentialKind.Default
    }
}

private fun compactCampusHost(institution: InstitutionBrandConfig): String {
    if (institution.isDemo || institution.serverUrl.isBlank()) return "Preview"
    return institution.serverUrl
        .removePrefix("https://")
        .removePrefix("http://")
        .substringBefore('/')
        .substringBefore(':')
        .ifBlank { institution.subtitle }
}

/**
 * Minimalist Expressive Authentication ("Matriculation Pass"):
 * - Interactive Campus Pill header (1-tap server switch + Live/Preview indicator)
 * - Clean typographic hero directly on the canvas so fields stay 100% visible above the keyboard
 * - Perforated [TicketCutoutShape] credential card with concentric [KoTextField]s, dynamic
 *   credential-sensing squircle badge (Student ID / Faculty / Admin / Email), and shape-morphing
 *   [KoButton] below the dashed tear line
 * - Quiet bottom tonal pills for Passkey / Email code / Social auth (or 1-row Preview Role chips)
 */
@Composable
fun LoginScreen(
    onSignIn: (String) -> Unit,
    institution: InstitutionBrandConfig = InstitutionDirectory.defaultPreview(),
    canChangeServer: Boolean = true,
    onChangeServer: () -> Unit = {},
    onLiveSignIn: (KoLoginResult.Success) -> Unit = { onSignIn(it.account.id) },
    pendingMagicLink: MagicLinkTarget? = null,
    onConsumeMagicLink: () -> Unit = {},
    pendingSocialCallback: SocialCallbackTarget? = null,
    onConsumeSocialCallback: () -> Unit = {},
) {
    var account by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var accountError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var authError by remember { mutableStateOf<String?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showEmailSheet by remember { mutableStateOf(false) }
    var pendingTwoFactor by remember { mutableStateOf<KoLoginResult.TwoFactorRequired?>(null) }

    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val haptics = LocalHapticFeedback.current
    val passwordFocus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val useLiveAuth = !institution.isDemo && institution.serverUrl.isNotBlank()
    var authMethods by remember(institution.serverUrl, institution.capabilities) {
        mutableStateOf(institution.advertisedAuthMethods())
    }
    val credentialKind = remember(account) { senseCredentialKind(account) }

    LaunchedEffect(institution.serverUrl, useLiveAuth) {
        if (!useLiveAuth) return@LaunchedEffect
        fetchAuthMethods(institution.serverUrl)?.let { fetched ->
            val advertised = institution.advertisedAuthMethods()
            authMethods = AuthMethods(
                passwordReset = fetched.passwordReset || advertised.passwordReset,
                magicLink = fetched.magicLink || advertised.magicLink,
                emailOtp = fetched.emailOtp || advertised.emailOtp,
                passkeys = fetched.passkeys || advertised.passkeys,
                googleClientId = fetched.googleClientId,
                socialProviders = fetched.socialProviders,
            )
        }
    }

    fun handleLoginResult(result: KoLoginResult) {
        when (result) {
            is KoLoginResult.Success -> {
                pendingTwoFactor = null
                onLiveSignIn(result)
            }

            is KoLoginResult.TwoFactorRequired -> {
                authError = null
                pendingTwoFactor = result
            }

            is KoLoginResult.Failure -> authError = result.message
        }
    }

    LaunchedEffect(pendingMagicLink) {
        val target = pendingMagicLink ?: return@LaunchedEffect
        onConsumeMagicLink()
        val linkServer = target.serverUrl
        when {
            !useLiveAuth -> authError = "Connect to your campus server before opening a sign-in link."
            linkServer != null && !linkServer.equals(institution.serverUrl.trimEnd('/'), ignoreCase = true) ->
                authError = "That sign-in link is for $linkServer. Switch to that campus first."

            else -> {
                isAuthenticating = true
                authError = null
                val result = verifyMagicLink(institution.serverUrl, target.token)
                isAuthenticating = false
                handleLoginResult(result)
            }
        }
    }

    LaunchedEffect(pendingSocialCallback) {
        val target = pendingSocialCallback ?: return@LaunchedEffect
        onConsumeSocialCallback()
        val linkServer = target.serverUrl
        when {
            !useLiveAuth -> authError = "Connect to your campus server before finishing social sign-in."
            linkServer != null && !linkServer.equals(institution.serverUrl.trimEnd('/'), ignoreCase = true) ->
                authError = "That sign-in callback is for $linkServer. Switch to that campus first."

            else -> {
                isAuthenticating = true
                authError = null
                val result = exchangeSocialAuthCode(institution.serverUrl, target.code)
                isAuthenticating = false
                handleLoginResult(result)
            }
        }
    }

    fun submit() {
        val accountProblem = validateAccount(account)
        val passwordProblem = validatePassword(password)
        accountError = accountProblem
        passwordError = passwordProblem
        authError = null
        if (accountProblem == null && passwordProblem == null && !isAuthenticating) {
            focusManager.clearFocus()
            if (!useLiveAuth) {
                onSignIn(account.trim())
            } else {
                isAuthenticating = true
                val trimmedEmail = account.trim()
                scope.launch {
                    val result = loginToKoAkademy(
                        serverUrl = institution.serverUrl,
                        email = trimmedEmail,
                        password = password,
                    )
                    isAuthenticating = false
                    handleLoginResult(result)
                }
            }
        }
    }

    Scaffold(containerColor = colors.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Interactive Campus Pill + Live/Preview badge
            CampusSwitcherRow(
                institution = institution,
                useLiveAuth = useLiveAuth,
                canChangeServer = canChangeServer,
                onChangeServer = onChangeServer,
            )

            // 2. Calm editorial headline directly on the background canvas
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "MATRICULATION & STAFF ACCESS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Step into\nyour term.",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onBackground,
                )
            }

            // 3. Perforated Credential Card (TicketCutoutShape: 28.dp outer, 14.dp inner fields)
            PerforatedCredentialCard(
                account = account,
                onAccountChange = {
                    account = it
                    accountError = null
                    authError = null
                },
                accountError = accountError,
                credentialKind = credentialKind,
                password = password,
                onPasswordChange = {
                    password = it
                    passwordError = null
                    authError = null
                },
                passwordVisible = passwordVisible,
                onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                passwordError = passwordError,
                passwordFocus = passwordFocus,
                authError = authError,
                isAuthenticating = isAuthenticating,
                onForgotPassword = { showResetDialog = true },
                onSubmit = ::submit,
            )

            // 4. Quiet bottom tonal pills (Live auth alternatives OR compact 1-row Preview Role chips)
            if (useLiveAuth) {
                AlternativeSignInSection(
                    methods = authMethods,
                    serverUrl = institution.serverUrl,
                    accountInput = account,
                    busy = isAuthenticating,
                    onBusyChange = { isAuthenticating = it },
                    onLoginResult = ::handleLoginResult,
                    onError = { authError = it.ifBlank { null } },
                    onOpenEmailSheet = { showEmailSheet = true },
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "QUICK PREVIEW ROLES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.3.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KoMorphChip(
                            label = "Student",
                            selected = account == "2024-00123",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                account = "2024-00123"
                                password = previewPassword
                                accountError = null
                                passwordError = null
                                authError = null
                            },
                            icon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                        )
                        KoMorphChip(
                            label = "Faculty",
                            selected = account == "F-2019-004",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                account = "F-2019-004"
                                password = previewPassword
                                accountError = null
                                passwordError = null
                                authError = null
                            },
                            icon = Icons.Outlined.School,
                            modifier = Modifier.weight(1f),
                        )
                        KoMorphChip(
                            label = "Admin",
                            selected = account == "A-2024-001",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                account = "A-2024-001"
                                password = previewPassword
                                accountError = null
                                passwordError = null
                                authError = null
                            },
                            icon = Icons.Outlined.AdminPanelSettings,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = "Tap a role to fill demo credentials ($previewPassword)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.80f),
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        val platformActions = rememberPlatformActions()
        ForgotPasswordSheet(
            serverUrl = if (useLiveAuth) institution.serverUrl else null,
            initialEmail = account,
            institutionName = institution.name,
            supportEmail = institution.supportEmail,
            onEmailSupport = {
                platformActions.openEmail(
                    email = institution.supportEmail,
                    subject = "${institution.name} Password Reset Request",
                )
            },
            onDismiss = { showResetDialog = false },
        )
    }

    if (showEmailSheet) {
        EmailSignInSheet(
            methods = authMethods,
            serverUrl = institution.serverUrl,
            initialEmail = account,
            onLoginResult = ::handleLoginResult,
            onDismiss = { showEmailSheet = false },
        )
    }

    pendingTwoFactor?.let { challenge ->
        TwoFactorChallengeSheet(
            challenge = challenge,
            serverUrl = institution.serverUrl,
            onSuccess = { success ->
                pendingTwoFactor = null
                onLiveSignIn(success)
            },
            onDismiss = { pendingTwoFactor = null },
        )
    }
}

@Composable
private fun CampusSwitcherRow(
    institution: InstitutionBrandConfig,
    useLiveAuth: Boolean,
    canChangeServer: Boolean,
    onChangeServer: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (canChangeServer) pressScale(interactionSource) else 1f
    val hostLabel = remember(institution) { compactCampusHost(institution) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            onClick = {
                if (canChangeServer) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onChangeServer()
                }
            },
            enabled = canChangeServer,
            interactionSource = interactionSource,
            modifier = Modifier
                .weight(1f, fill = false)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.50f)),
        ) {
            Row(
                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InstitutionLogoBadge(
                    institution = institution,
                    size = 28.dp,
                )
                Text(
                    text = "${institution.name} · $hostLabel",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (canChangeServer) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Switch campus",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        // Live / Preview status indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (useLiveAuth) colors.primary else colors.tertiary),
            )
            Text(
                text = if (useLiveAuth) "Live" else "Preview",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PerforatedCredentialCard(
    account: String,
    onAccountChange: (String) -> Unit,
    accountError: String?,
    credentialKind: CredentialKind,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    passwordError: String?,
    passwordFocus: FocusRequester,
    authError: String?,
    isAuthenticating: Boolean,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var topHeightPx by remember { mutableIntStateOf(0) }
    var totalHeightPx by remember { mutableIntStateOf(0) }
    val cutoutFraction = if (totalHeightPx > 0 && topHeightPx > 0) {
        (topHeightPx.toFloat() / totalHeightPx).coerceIn(0.48f, 0.86f)
    } else {
        0.72f
    }
    val cardShape = TicketCutoutShape(
        cutoutFraction = cutoutFraction,
        cornerRadius = 28.dp,
        notchRadius = 9.dp,
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { totalHeightPx = it.height },
        shape = cardShape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top credential compartment
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { topHeightPx = it.height }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KoTextField(
                    value = account,
                    onValueChange = onAccountChange,
                    label = "ID or institutional email",
                    placeholder = "2024-00123, F-2019-004, or email",
                    leading = { CredentialSenseBadge(kind = credentialKind) },
                    supportingText = accountError,
                    isError = accountError != null,
                    singleLine = true,
                    cornerRadius = 14.dp,
                    tabularFigures = credentialKind == CredentialKind.StudentId,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocus.requestFocus() },
                    ),
                )

                KoTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    labelTrailing = {
                        Text(
                            text = "Forgot?",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onForgotPassword)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    },
                    placeholder = "••••••••",
                    leading = {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = SquircleShape,
                            color = colors.surfaceContainerHighest,
                            contentColor = colors.onSurfaceVariant,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    },
                    trailing = {
                        IconButton(
                            onClick = onTogglePasswordVisibility,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Hide password"
                                } else {
                                    "Show password"
                                },
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    },
                    supportingText = passwordError,
                    isError = passwordError != null,
                    singleLine = true,
                    cornerRadius = 14.dp,
                    focusRequester = passwordFocus,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                )

                AnimatedVisibility(
                    visible = authError != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.errorContainer,
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Perforation dashed tear line aligned with TicketCutoutShape notches
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(1.dp),
            ) {
                drawLine(
                    color = colors.outlineVariant.copy(alpha = 0.85f),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
                )
            }

            // Bottom action compartment
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                KoButton(
                    text = "Sign in to Campus",
                    onClick = onSubmit,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    loading = isAuthenticating,
                    loadingText = "Signing in…",
                    trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CredentialSenseBadge(kind: CredentialKind) {
    val colors = MaterialTheme.colorScheme
    val targetBg = when (kind) {
        CredentialKind.StudentId -> colors.primaryContainer
        CredentialKind.Faculty -> colors.tertiaryContainer
        CredentialKind.Admin -> colors.primaryContainer
        CredentialKind.Email -> colors.secondaryContainer
        CredentialKind.Default -> colors.surfaceContainerHighest
    }
    val targetFg = when (kind) {
        CredentialKind.StudentId -> colors.onPrimaryContainer
        CredentialKind.Faculty -> colors.onTertiaryContainer
        CredentialKind.Admin -> colors.onPrimaryContainer
        CredentialKind.Email -> colors.onSecondaryContainer
        CredentialKind.Default -> colors.onSurfaceVariant
    }
    val bg by animateColorAsState(targetValue = targetBg, animationSpec = KoMotion.color, label = "credBg")
    val fg by animateColorAsState(targetValue = targetFg, animationSpec = KoMotion.color, label = "credFg")

    Surface(
        modifier = Modifier.size(34.dp),
        shape = SquircleShape,
        color = bg,
        contentColor = fg,
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = kind,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.78f)) togetherWith
                        (fadeOut() + scaleOut(targetScale = 0.78f))
                },
                label = "credIconMorph",
            ) { detected ->
                val icon = when (detected) {
                    CredentialKind.StudentId -> Icons.Outlined.Badge
                    CredentialKind.Faculty -> Icons.Outlined.School
                    CredentialKind.Admin -> Icons.Outlined.AdminPanelSettings
                    CredentialKind.Email -> Icons.Outlined.AlternateEmail
                    CredentialKind.Default -> Icons.Outlined.Badge
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private const val previewPassword = "preview1234"

private val EmailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")
private val StudentIdPattern = Regex("^[A-Za-z0-9][A-Za-z0-9_-]{4,}$")

private fun validateAccount(value: String): String? {
    val trimmed = value.trim()
    return when {
        trimmed.isEmpty() -> "Enter your institutional ID or email"
        trimmed.contains('@') && !EmailPattern.matches(trimmed) ->
            "That email address doesn't look right"

        !trimmed.contains('@') && !StudentIdPattern.matches(trimmed) ->
            "Use your institutional ID or full email address"

        else -> null
    }
}

private fun validatePassword(value: String): String? = when {
    value.isEmpty() -> "Enter your password"
    value.length < 8 -> "Institutional passwords have at least 8 characters"
    else -> null
}

@Preview(name = "Matriculation Pass Login")
@Composable
private fun LoginPreview() {
    AppTheme {
        LoginScreen(onSignIn = {})
    }
}

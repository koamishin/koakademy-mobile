package com.example.myapplication.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.MagicLinkTarget
import com.example.myapplication.auth.SocialCallbackTarget
import com.example.myapplication.auth.advertisedAuthMethods
import com.example.myapplication.auth.serverUrlsMatchCampus
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.PendingSocialPkceStore
import com.example.myapplication.ui.exchangeSocialAuthCode
import com.example.myapplication.ui.fetchAuthMethods
import com.example.myapplication.ui.loginToKoAkademy
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.isDarkSurface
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
 * Cardless, Asymmetric Editorial Material 3 Expressive Sign-In:
 * - Full-bleed sculpted tonal top stage (`bottomStart = 40.dp, bottomEnd = 14.dp`) with subtle
 *   architectural contour lines, inline morphing [MaterialShapes] role mark, and left-aligned
 *   Bricolage Grotesque display typography
 * - Open-canvas credential fields directly on `surface` with smooth animated hairline bottom rules
 *   and whisper-soft focus wash — zero enclosing login card
 * - Morphing M3 Expressive [KoButton] CTA + left-aligned [AlternativeSignInSection] / connected
 *   [TonalToggleButton] preview selector
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    var authApiError by remember { mutableStateOf<KoApiError?>(null) }
    var inspectedAuthError by remember { mutableStateOf<KoApiError?>(null) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showEmailSheet by remember { mutableStateOf(false) }
    var showSignupSheet by remember { mutableStateOf(false) }
    var pendingTwoFactor by remember { mutableStateOf<KoLoginResult.TwoFactorRequired?>(null) }
    var entered by remember { mutableStateOf(false) }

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

    LaunchedEffect(Unit) {
        entered = true
    }

    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = KoMotion.gentle,
        label = "editorialEntrance",
    )

    LaunchedEffect(institution.serverUrl, useLiveAuth) {
        if (!useLiveAuth) return@LaunchedEffect
        fetchAuthMethods(institution.serverUrl)?.let { fetched ->
            val advertised = institution.advertisedAuthMethods()
            authMethods = AuthMethods(
                passwordReset = fetched.passwordReset || advertised.passwordReset,
                magicLink = fetched.magicLink || advertised.magicLink,
                emailOtp = fetched.emailOtp || advertised.emailOtp,
                passkeys = fetched.passkeys || advertised.passkeys,
                passkeyAppVerified = fetched.passkeyAppVerified,
                passkeyRpId = fetched.passkeyRpId,
                googleClientId = fetched.googleClientId,
                googleNativeEnabled = fetched.googleNativeEnabled,
                socialProviders = fetched.socialProviders,
            )
        }
    }

    fun handleLoginResult(result: KoLoginResult) {
        when (result) {
            is KoLoginResult.Success -> {
                pendingTwoFactor = null
                authError = null
                authApiError = null
                onLiveSignIn(result)
            }

            is KoLoginResult.TwoFactorRequired -> {
                authError = null
                authApiError = null
                pendingTwoFactor = result
            }

            is KoLoginResult.Failure -> {
                authError = result.message
                authApiError = result.error
            }
        }
    }

    // Launch deep-link verification in `scope` (not directly inside LaunchedEffect's coroutine) so calling
    // `onConsumeMagicLink()` / `onConsumeSocialCallback()` immediately does NOT cancel the in-flight HTTP call
    // when the LaunchedEffect key flips back to null on the next frame.
    LaunchedEffect(pendingMagicLink) {
        val target = pendingMagicLink ?: return@LaunchedEffect
        onConsumeMagicLink()
        val linkServer = target.serverUrl
        when {
            !useLiveAuth -> authError = "Connect to your campus server before opening a sign-in link."
            !serverUrlsMatchCampus(linkServer, institution.serverUrl) ->
                authError = "That sign-in link is for $linkServer. Switch to that campus first."

            else -> {
                scope.launch {
                    isAuthenticating = true
                    authError = null
                    authApiError = null
                    try {
                        val result = verifyMagicLink(institution.serverUrl, target.token)
                        handleLoginResult(result)
                    } finally {
                        isAuthenticating = false
                    }
                }
            }
        }
    }

    LaunchedEffect(pendingSocialCallback) {
        val target = pendingSocialCallback ?: return@LaunchedEffect
        onConsumeSocialCallback()
        val linkServer = target.serverUrl
        when {
            !useLiveAuth -> authError = "Connect to your campus server before finishing social sign-in."
            !serverUrlsMatchCampus(linkServer, institution.serverUrl) ->
                authError = "That sign-in callback is for $linkServer. Switch to that campus first."

            !target.error.isNullOrBlank() -> {
                authError = target.error
                authApiError = null
            }

            target.code.isBlank() -> {
                authError = "Social sign-in did not return an authorization code. Please try again."
                authApiError = null
            }

            else -> {
                val pkceVerifier = PendingSocialPkceStore.consume(institution.serverUrl)
                if (pkceVerifier.isNullOrBlank()) {
                    authError = "This sign-in callback expired or wasn't started from this device. Please tap Continue with provider again."
                    authApiError = null
                } else {
                    scope.launch {
                        isAuthenticating = true
                        authError = null
                        authApiError = null
                        try {
                            val result = exchangeSocialAuthCode(
                                serverUrl = institution.serverUrl,
                                code = target.code,
                                codeVerifier = pkceVerifier,
                            )
                            handleLoginResult(result)
                        } finally {
                            isAuthenticating = false
                        }
                    }
                }
            }
        }
    }

    fun submit() {
        val accountProblem = validateAccount(account)
        val passwordProblem = validatePassword(password)
        accountError = accountProblem
        passwordError = passwordProblem
        authError = null
        authApiError = null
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

    Scaffold(containerColor = colors.surface) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 1. Full-Bleed Sculpted Architectural Header Stage (Zero Card!)
            EditorialTopStage(
                institution = institution,
                useLiveAuth = useLiveAuth,
                canChangeServer = canChangeServer,
                onChangeServer = onChangeServer,
                kind = credentialKind,
                entranceProgress = entrance,
            )

            // 2. Open-Canvas Form & Actions Directly on Surface
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 24.dp)
                    .padding(top = 30.dp, bottom = 28.dp)
                    .animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                    .graphicsLayer {
                        alpha = entrance
                        translationY = (1f - entrance) * 18f
                    },
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                // Cardless Editorial Account Field
                EditorialOpenField(
                    value = account,
                    onValueChange = {
                        account = it
                        accountError = null
                        authError = null
                        authApiError = null
                    },
                    label = "Account",
                    placeholder = "Institutional ID or email",
                    leadingIcon = when (credentialKind) {
                        CredentialKind.StudentId -> Icons.Outlined.Badge
                        CredentialKind.Faculty -> Icons.Outlined.School
                        CredentialKind.Admin -> Icons.Outlined.AdminPanelSettings
                        CredentialKind.Email -> Icons.Outlined.AlternateEmail
                        CredentialKind.Default -> Icons.Outlined.Person
                    },
                    supportingText = accountError,
                    isError = accountError != null,
                    tabularFigures = credentialKind == CredentialKind.StudentId,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocus.requestFocus() },
                    ),
                )

                // Cardless Editorial Password Field
                EditorialOpenField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        authError = null
                        authApiError = null
                    },
                    label = "Password",
                    labelTrailing = {
                        Text(
                            text = "Forgot password?",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = colors.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = { showResetDialog = true })
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    },
                    placeholder = "Enter your password",
                    leadingIcon = Icons.Outlined.Lock,
                    trailing = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    },
                    supportingText = passwordError,
                    isError = passwordError != null,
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
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                )

                AnimatedVisibility(
                    visible = authError != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    KoErrorBanner(
                        message = authError.orEmpty(),
                        apiError = authApiError,
                        onInspectDetails = authApiError?.let { err -> { inspectedAuthError = err } },
                    )
                }

                // Primary M3 Expressive Morphing Action Button
                KoButton(
                    text = "Sign in",
                    onClick = ::submit,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    loading = isAuthenticating,
                    loadingText = "Signing in…",
                    trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )

                // Alternative Sign-In OR Preview Role Switcher (Open Canvas)
                if (useLiveAuth) {
                    Spacer(Modifier.height(2.dp))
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
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = { showSignupSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("First time here? Activate your student or faculty account")
                    }
                } else {
                    Spacer(Modifier.height(2.dp))
                    EditorialPreviewRoleStrip(
                        currentAccount = account,
                        onSelectDemo = { demoId ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            account = demoId
                            password = previewPassword
                            accountError = null
                            passwordError = null
                            authError = null
                        },
                    )
                }

                // Quiet Left-Aligned Security Footnote
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant.copy(alpha = 0.62f),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (useLiveAuth) {
                            "Secured by institutional sign-in & two-factor verification"
                        } else {
                            "Offline campus preview · No data leaves this device"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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

    if (showSignupSheet && useLiveAuth) {
        AccountSignupSheet(
            serverUrl = institution.serverUrl,
            institutionName = institution.name,
            initialEmail = account,
            onSignedUp = { success ->
                showSignupSheet = false
                onLiveSignIn(success)
            },
            onDismiss = { showSignupSheet = false },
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

    inspectedAuthError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = { inspectedAuthError = null },
            onRetry = if (!isAuthenticating) {
                { submit() }
            } else {
                null
            },
        )
    }
}

/**
 * Full-bleed asymmetric Material 3 Expressive header stage:
 * Uses a sculpted bottom contour (`bottomStart = 40.dp, bottomEnd = 14.dp`), delicate top-right
 * architectural rings, quiet institution bar, and bold left-aligned editorial display typography.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialTopStage(
    institution: InstitutionBrandConfig,
    useLiveAuth: Boolean,
    canChangeServer: Boolean,
    onChangeServer: () -> Unit,
    kind: CredentialKind,
    entranceProgress: Float,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val hostLabel = remember(institution) { compactCampusHost(institution) }
    val switchInteraction = remember { MutableInteractionSource() }
    val switchScale = if (canChangeServer) pressScale(switchInteraction, 0.95f) else 1f

    val (roleLabel, targetChipBg, targetChipFg) = when (kind) {
        CredentialKind.StudentId -> Triple("STUDENT PORTAL", colors.primaryContainer, colors.onPrimaryContainer)
        CredentialKind.Faculty -> Triple("FACULTY PORTAL", colors.tertiaryContainer, colors.onTertiaryContainer)
        CredentialKind.Admin -> Triple("ADMINISTRATION", colors.secondaryContainer, colors.onSecondaryContainer)
        CredentialKind.Email -> Triple("CAMPUS EMAIL", colors.primaryContainer, colors.onPrimaryContainer)
        CredentialKind.Default -> Triple("ACADEMIC PORTAL", colors.primaryContainer, colors.onPrimaryContainer)
    }
    val chipBg by animateColorAsState(targetValue = targetChipBg, animationSpec = KoMotion.color, label = "stageChipBg")
    val chipFg by animateColorAsState(targetValue = targetChipFg, animationSpec = KoMotion.color, label = "stageChipFg")

    val stageShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 40.dp,
        bottomEnd = 14.dp,
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = stageShape,
        color = colors.surfaceContainerLow,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle architectural contour geometry anchored to the upper-right corner
            Canvas(modifier = Modifier.matchParentSize()) {
                val ringColor = colors.outlineVariant.copy(alpha = if (colors.isDarkSurface()) 0.16f else 0.34f)
                val accentColor = colors.primary.copy(alpha = if (colors.isDarkSurface()) 0.08f else 0.055f)
                val anchor = Offset(size.width * 0.94f, size.height * 0.22f)
                drawCircle(
                    color = accentColor,
                    radius = size.width * 0.36f,
                    center = anchor,
                )
                drawCircle(
                    color = ringColor,
                    radius = size.width * 0.44f,
                    center = anchor,
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = ringColor.copy(alpha = ringColor.alpha * 0.65f),
                    radius = size.width * 0.24f,
                    center = anchor,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 14.dp, bottom = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(26.dp),
                ) {
                    // Top Institution Identity & Minimal Campus Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            InstitutionLogoBadge(
                                institution = institution,
                                size = 30.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = institution.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (useLiveAuth) colors.tertiary else colors.secondary),
                                    )
                                    Text(
                                        text = hostLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (canChangeServer) {
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onChangeServer()
                                },
                                interactionSource = switchInteraction,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = switchScale
                                    scaleY = switchScale
                                },
                                shape = CircleShape,
                                color = colors.surfaceContainerHigh,
                                contentColor = colors.onSurfaceVariant,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = "Switch campus",
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "Campus",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }

                    // Left-Aligned Editorial Title Block with Inline Morphing M3 Expressive Token
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = entranceProgress
                                translationY = (1f - entranceProgress) * 10f
                            },
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AnimatedContent(
                                targetState = kind,
                                transitionSpec = {
                                    (fadeIn() + scaleIn(initialScale = 0.78f)) togetherWith
                                        (fadeOut() + scaleOut(targetScale = 0.78f))
                                },
                                label = "inlineRoleToken",
                            ) { activeKind ->
                                val shape = when (activeKind) {
                                    CredentialKind.StudentId -> SquircleShape
                                    CredentialKind.Faculty -> MaterialShapes.Clover4Leaf.toShape()
                                    CredentialKind.Admin -> MaterialShapes.SoftBurst.toShape()
                                    CredentialKind.Email -> MaterialShapes.Pill.toShape()
                                    CredentialKind.Default -> MaterialShapes.Arch.toShape()
                                }
                                val icon = when (activeKind) {
                                    CredentialKind.StudentId -> Icons.Outlined.Badge
                                    CredentialKind.Faculty -> Icons.Outlined.School
                                    CredentialKind.Admin -> Icons.Outlined.AdminPanelSettings
                                    CredentialKind.Email -> Icons.Outlined.AlternateEmail
                                    CredentialKind.Default -> Icons.Outlined.Key
                                }
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = shape,
                                    color = chipBg,
                                    contentColor = chipFg,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = roleLabel,
                                transitionSpec = {
                                    (fadeIn() + slideInVertically { it / 3 }) togetherWith
                                        (fadeOut() + slideOutVertically { -it / 3 })
                                },
                                label = "inlineRoleText",
                            ) { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        letterSpacing = 1.6.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = colors.primary,
                                )
                            }
                        }

                        Text(
                            text = buildAnnotatedString {
                                append("Sign in")
                                withStyle(SpanStyle(color = colors.primary)) {
                                    append(".")
                                }
                            },
                            style = MaterialTheme.typography.displayMedium,
                            color = colors.onSurface,
                        )

                        Text(
                            text = "Enter your institutional ID or campus email to access your portal.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Minimal, Cardless Open-Canvas Material 3 Expressive Text Field:
 * Sits directly on the screen canvas with a crisp animated bottom rule that expands smoothly
 * on focus, whisper-soft top-rounded tonal wash, and animated leading icon tint.
 */
@Composable
private fun EditorialOpenField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    labelTrailing: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    tabularFigures: Boolean = false,
    focusRequester: FocusRequester? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = MaterialTheme.colorScheme
    var isFocused by remember { mutableStateOf(false) }

    val washColor by animateColorAsState(
        targetValue = when {
            isError -> colors.errorContainer.copy(alpha = 0.24f)
            isFocused -> colors.surfaceContainerLow
            else -> Color.Transparent
        },
        animationSpec = KoMotion.color,
        label = "openFieldWash",
    )
    val ruleColor by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFocused -> colors.primary
            else -> colors.outlineVariant.copy(alpha = 0.75f)
        },
        animationSpec = KoMotion.color,
        label = "openFieldRule",
    )
    val ruleThickness by animateDpAsState(
        targetValue = if (isFocused || isError) 2.dp else 1.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 520f),
        label = "openFieldRuleWidth",
    )
    val activeAccentFrac by animateFloatAsState(
        targetValue = if (isFocused || isError) 1f else 0f,
        animationSpec = KoMotion.spatial,
        label = "openFieldAccentFrac",
    )
    val labelTint by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFocused -> colors.primary
            else -> colors.onSurfaceVariant
        },
        animationSpec = KoMotion.color,
        label = "openFieldLabel",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.3.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = labelTint,
            )
            labelTrailing?.invoke()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                .background(washColor),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isFocused || isError) 10.dp else 2.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = labelTint,
                    modifier = Modifier.size(20.dp),
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant.copy(alpha = 0.56f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = colors.onSurface,
                            fontFeatureSettings = if (tabularFigures) "tnum" else null,
                        ),
                        cursorBrush = SolidColor(if (isError) colors.error else colors.primary),
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                            .onFocusChanged { isFocused = it.isFocused },
                    )
                }

                trailing?.invoke()
            }

            // Animated M3 Expressive precision bottom rule
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            ) {
                val baseY = size.height / 2f
                drawLine(
                    color = colors.outlineVariant.copy(alpha = 0.55f),
                    start = Offset(0f, baseY),
                    end = Offset(size.width, baseY),
                    strokeWidth = 1.dp.toPx(),
                )
                if (activeAccentFrac > 0.01f) {
                    val half = (size.width / 2f) * activeAccentFrac
                    drawLine(
                        color = ruleColor,
                        start = Offset(size.width / 2f - half, baseY),
                        end = Offset(size.width / 2f + half, baseY),
                        strokeWidth = ruleThickness.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !supportingText.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Text(
                text = supportingText.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) colors.error else colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, start = 2.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialPreviewRoleStrip(
    currentAccount: String,
    onSelectDemo: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "QUICK PREVIEW",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant.copy(alpha = 0.8f),
            )
            Text(
                text = previewPassword,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant.copy(alpha = 0.6f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            val roles = listOf(
                Triple("Student", Icons.Outlined.Person, "2024-00123"),
                Triple("Faculty", Icons.Outlined.School, "F-2019-004"),
                Triple("Admin", Icons.Outlined.AdminPanelSettings, "A-2024-001"),
            )
            roles.forEachIndexed { index, (label, icon, demoId) ->
                val selected = currentAccount == demoId
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    roles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                TonalToggleButton(
                    checked = selected,
                    onCheckedChange = { onSelectDemo(demoId) },
                    shapes = shapes,
                    colors = ToggleButtonDefaults.tonalToggleButtonColors(
                        containerColor = colors.surfaceContainerLow,
                        contentColor = colors.onSurfaceVariant,
                        checkedContainerColor = colors.primaryContainer,
                        checkedContentColor = colors.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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

@Preview(name = "Cardless Editorial M3 Expressive Login (Light)")
@Composable
private fun LoginPreviewLight() {
    AppTheme(darkTheme = false) {
        LoginScreen(onSignIn = {})
    }
}

@Preview(name = "Cardless Editorial M3 Expressive Login (Dark)")
@Composable
private fun LoginPreviewDark() {
    AppTheme(darkTheme = true) {
        LoginScreen(onSignIn = {})
    }
}

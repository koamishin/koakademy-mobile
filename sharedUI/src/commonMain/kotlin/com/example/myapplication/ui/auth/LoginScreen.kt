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
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.exchangeSocialAuthCode
import com.example.myapplication.ui.fetchAuthMethods
import com.example.myapplication.ui.loginToKoAkademy
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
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
 * Pure Material 3 Expressive Portal Access Login:
 * - Clean tonal surface hierarchy with zero decorative clutter
 * - Dynamic visual Portal Access Seal using official [MaterialShapes] that morphs shape and
 *   tonal color live as the user types or chooses a role
 * - Single clean tonal credential surface with M3 Expressive morphing [KoButton]
 * - Connected M3 Expressive [TonalToggleButton] role group (Preview) or [AlternativeSignInSection]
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
                scope.launch {
                    isAuthenticating = true
                    authError = null
                    authApiError = null
                    try {
                        val result = exchangeSocialAuthCode(institution.serverUrl, target.code)
                        handleLoginResult(result)
                    } finally {
                        isAuthenticating = false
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
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // 1. Minimal M3 Tonal Campus Switcher Pill
            CampusSwitcherRow(
                institution = institution,
                useLiveAuth = useLiveAuth,
                canChangeServer = canChangeServer,
                onChangeServer = onChangeServer,
            )

            // 2. Minimal, Vividly Visual Portal Access Pass Header (morphs live with role!)
            PortalAccessHeroHeader(
                kind = credentialKind,
                institutionName = institution.name,
            )

            // 3. Clean Single M3 Tonal Credential Card
            PortalCredentialSurface(
                account = account,
                onAccountChange = {
                    account = it
                    accountError = null
                    authError = null
                    authApiError = null
                },
                accountError = accountError,
                credentialKind = credentialKind,
                password = password,
                onPasswordChange = {
                    password = it
                    passwordError = null
                    authError = null
                    authApiError = null
                },
                passwordVisible = passwordVisible,
                onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                passwordError = passwordError,
                passwordFocus = passwordFocus,
                authError = authError,
                authApiError = authApiError,
                onInspectAuthError = authApiError?.let { err -> { inspectedAuthError = err } },
                isAuthenticating = isAuthenticating,
                onForgotPassword = { showResetDialog = true },
                onSubmit = ::submit,
            )

            // 4. Live Auth Alternatives OR Connected M3 Expressive Role Toggle Group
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
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "PREVIEW PORTAL PASS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.onSurfaceVariant,
                    )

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
                            val selected = account == demoId
                            val shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                roles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            }
                            TonalToggleButton(
                                checked = selected,
                                onCheckedChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    account = demoId
                                    password = previewPassword
                                    accountError = null
                                    passwordError = null
                                    authError = null
                                },
                                shapes = shapes,
                                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                                    containerColor = colors.surfaceContainerHigh,
                                    contentColor = colors.onSurfaceVariant,
                                    checkedContainerColor = colors.primaryContainer,
                                    checkedContentColor = colors.onPrimaryContainer,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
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

                    Text(
                        text = "Prefills demo credentials ($previewPassword)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.78f),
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PortalAccessHeroHeader(
    kind: CredentialKind,
    institutionName: String,
) {
    val colors = MaterialTheme.colorScheme
    val (eyebrow, targetBg, targetFg) = when (kind) {
        CredentialKind.StudentId -> Triple("STUDENT PASS", colors.primaryContainer, colors.onPrimaryContainer)
        CredentialKind.Faculty -> Triple("FACULTY PASS", colors.tertiaryContainer, colors.onTertiaryContainer)
        CredentialKind.Admin -> Triple("ADMIN PASS", colors.secondaryContainer, colors.onSecondaryContainer)
        CredentialKind.Email -> Triple("CAMPUS EMAIL", colors.primaryContainer, colors.onPrimaryContainer)
        CredentialKind.Default -> Triple("PORTAL ACCESS", colors.primaryContainer, colors.onPrimaryContainer)
    }
    val sealBg by animateColorAsState(targetValue = targetBg, animationSpec = KoMotion.color, label = "sealBg")
    val sealFg by animateColorAsState(targetValue = targetFg, animationSpec = KoMotion.color, label = "sealFg")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Sculptural M3 Expressive Morphing Portal Seal
        AnimatedContent(
            targetState = kind,
            transitionSpec = {
                (fadeIn() + scaleIn(initialScale = 0.78f)) togetherWith
                    (fadeOut() + scaleOut(targetScale = 0.78f))
            },
            label = "portalSealMorph",
        ) { activeKind ->
            val shape = when (activeKind) {
                CredentialKind.StudentId -> MaterialShapes.Cookie9Sided.toShape()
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
                modifier = Modifier.size(76.dp),
                shape = shape,
                color = sealBg,
                contentColor = sealFg,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.primary,
            )
            Text(
                text = "Welcome back.",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
            )
            Text(
                text = institutionName,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
        ) {
            Row(
                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InstitutionLogoBadge(
                    institution = institution,
                    size = 26.dp,
                )
                Text(
                    text = "${institution.shortCode} · $hostLabel",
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

        Surface(
            shape = CircleShape,
            color = if (useLiveAuth) colors.tertiaryContainer else colors.secondaryContainer,
            contentColor = if (useLiveAuth) colors.onTertiaryContainer else colors.onSecondaryContainer,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (useLiveAuth) colors.tertiary else colors.secondary),
                )
                Text(
                    text = if (useLiveAuth) "Live" else "Preview",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@Composable
private fun PortalCredentialSurface(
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
    authApiError: KoApiError?,
    onInspectAuthError: (() -> Unit)?,
    isAuthenticating: Boolean,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KoTextField(
                value = account,
                onValueChange = onAccountChange,
                label = "ID or institutional email",
                placeholder = "2024-00123 or campus email",
                leadingIcon = when (credentialKind) {
                    CredentialKind.StudentId -> Icons.Outlined.Badge
                    CredentialKind.Faculty -> Icons.Outlined.School
                    CredentialKind.Admin -> Icons.Outlined.AdminPanelSettings
                    CredentialKind.Email -> Icons.Outlined.AlternateEmail
                    CredentialKind.Default -> Icons.Outlined.Person
                },
                supportingText = accountError,
                isError = accountError != null,
                singleLine = true,
                cornerRadius = 18.dp,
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
                leadingIcon = Icons.Outlined.Lock,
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
                cornerRadius = 18.dp,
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
                KoErrorBanner(
                    message = authError.orEmpty(),
                    apiError = authApiError,
                    onInspectDetails = onInspectAuthError,
                )
            }

            Spacer(Modifier.height(2.dp))

            KoButton(
                text = "Enter Portal",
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

@Preview(name = "Material 3 Expressive Portal Access Login")
@Composable
private fun LoginPreview() {
    AppTheme(darkTheme = false) {
        LoginScreen(onSignIn = {})
    }
}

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.exchangeSocialAuthCode
import com.example.myapplication.ui.fetchAuthMethods
import com.example.myapplication.ui.loginToKoAkademy
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.AuroraMeshBackdrop
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.bento
import com.example.myapplication.ui.theme.glassBorder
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
 * Obsidian Aurora & Architectural Glass Authentication ("Access Vault"):
 * - Full-bleed atmospheric [AuroraMeshBackdrop] behind frosted smoked-glass surfaces
 * - Sleek glass Campus Switcher Pill + live telemetry indicator
 * - Calm editorial typography with generous negative space (100% keyboard-friendly)
 * - Specular-rimmed Glass Credential Vault with recessed [KoTextField]s, dynamic
 *   credential-sensing squircle badge, hairline divider, and luminous [KoButton]
 * - Quiet hairline glass Preview Role pills (or live [AlternativeSignInSection])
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
    val dark = colors.isDarkSurface()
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AuroraMeshBackdrop(
            modifier = Modifier.fillMaxSize(),
            primaryGlow = colors.primary,
            secondaryGlow = colors.secondary,
            intensity = if (dark) 0.95f else 0.65f,
        )

        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                // 1. Sleek Frosted-Glass Campus Switcher Row
                CampusSwitcherRow(
                    institution = institution,
                    useLiveAuth = useLiveAuth,
                    canChangeServer = canChangeServer,
                    onChangeServer = onChangeServer,
                )

                // 2. Calm Editorial Display Header
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "CAMPUS ACCESS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.8.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = "Step into\nyour term.",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.onBackground,
                    )
                    Text(
                        text = "Sign in with your institutional ID or campus email to sync your portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }

                // 3. Midnight Glass Access Vault Card
                GlassCredentialVault(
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

                // 4. Live Auth Alternatives OR Quiet Hairline Glass Preview Role Pills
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
                            text = "PREVIEW PORTAL ROLES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PreviewRoleGlassPill(
                                label = "Student",
                                icon = Icons.Outlined.Person,
                                accent = colors.primary,
                                selected = account == "2024-00123",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    account = "2024-00123"
                                    password = previewPassword
                                    accountError = null
                                    passwordError = null
                                    authError = null
                                },
                            )
                            PreviewRoleGlassPill(
                                label = "Faculty",
                                icon = Icons.Outlined.School,
                                accent = colors.tertiary,
                                selected = account == "F-2019-004",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    account = "F-2019-004"
                                    password = previewPassword
                                    accountError = null
                                    passwordError = null
                                    authError = null
                                },
                            )
                            PreviewRoleGlassPill(
                                label = "Admin",
                                icon = Icons.Outlined.AdminPanelSettings,
                                accent = colors.secondary,
                                selected = account == "A-2024-001",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    account = "A-2024-001"
                                    password = previewPassword
                                    accountError = null
                                    passwordError = null
                                    authError = null
                                },
                            )
                        }
                        Text(
                            text = "Tap a role to prefill preview access ($previewPassword)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                        )
                    }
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
private fun PreviewRoleGlassPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource, pressedScale = 0.97f)

    val bg by animateColorAsState(
        targetValue = if (selected) {
            accent.copy(alpha = if (dark) 0.18f else 0.12f)
        } else {
            if (dark) colors.surfaceContainerLow.copy(alpha = 0.72f) else colors.surfaceContainerLowest.copy(alpha = 0.90f)
        },
        animationSpec = KoMotion.color,
        label = "previewRoleBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) accent else colors.onSurfaceVariant,
        animationSpec = KoMotion.color,
        label = "previewRoleFg",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = RoundedCornerShape(18.dp),
        color = bg,
        contentColor = fg,
        border = colors.glassBorder(tint = if (selected) accent else null),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) colors.onSurface else colors.onSurfaceVariant,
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
    val dark = colors.isDarkSurface()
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
            color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.78f) else colors.surfaceContainerLowest.copy(alpha = 0.92f),
            contentColor = colors.onSurface,
            border = colors.glassBorder(),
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
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        val badgeAccent = if (useLiveAuth) colors.tertiary else colors.primary
        Surface(
            shape = CircleShape,
            color = badgeAccent.copy(alpha = if (dark) 0.14f else 0.10f),
            contentColor = badgeAccent,
            border = BorderStroke(1.dp, badgeAccent.copy(alpha = 0.30f)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(badgeAccent),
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
private fun GlassCredentialVault(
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
    val dark = colors.isDarkSurface()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.78f) else colors.surfaceContainerLowest.copy(alpha = 0.92f),
        border = colors.glassBorder(tint = colors.primary),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.primary.copy(alpha = if (dark) 0.06f else 0.03f),
                            Color.Transparent,
                        ),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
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
                            color = colors.surfaceContainerHigh,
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
                        color = colors.error.copy(alpha = if (dark) 0.16f else 0.10f),
                        border = BorderStroke(1.dp, colors.error.copy(alpha = 0.34f)),
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (dark) colors.error else colors.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Hairline specular divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                if (dark) Color.White.copy(alpha = 0.14f) else colors.outlineVariant.copy(alpha = 0.65f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )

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
    val dark = colors.isDarkSurface()
    val bento = MaterialTheme.bento
    val targetFg = when (kind) {
        CredentialKind.StudentId -> colors.primary
        CredentialKind.Faculty -> colors.tertiary
        CredentialKind.Admin -> bento.coralAccent
        CredentialKind.Email -> colors.secondary
        CredentialKind.Default -> colors.onSurfaceVariant
    }
    val targetBg = when (kind) {
        CredentialKind.Default -> colors.surfaceContainerHigh
        else -> targetFg.copy(alpha = if (dark) 0.18f else 0.12f)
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

@Preview(name = "Obsidian Aurora Login")
@Composable
private fun LoginPreview() {
    AppTheme(darkTheme = true) {
        LoginScreen(onSignIn = {})
    }
}

package com.example.myapplication.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.myapplication.auth.AuthMethods
import com.example.myapplication.auth.MagicLinkTarget
import com.example.myapplication.auth.SocialCallbackTarget
import com.example.myapplication.auth.advertisedAuthMethods
import com.example.myapplication.ui.exchangeSocialAuthCode
import com.example.myapplication.ui.fetchAuthMethods
import com.example.myapplication.ui.verifyMagicLink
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoLoginResult
import com.example.myapplication.ui.loginToKoAkademy
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import kotlinx.coroutines.launch

/**
 * Institutional sign-in behind an expressive brand moment. The form accepts either the student ID
 * or the institutional email, and the preview accounts fill it in for reviewer convenience.
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    val passwordFocus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val useLiveAuth = !institution.isDemo && institution.serverUrl.isNotBlank()
    var authMethods by remember(institution.serverUrl, institution.capabilities) {
        mutableStateOf(institution.advertisedAuthMethods())
    }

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
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            BrandHero(
                institution = institution,
                canChangeServer = canChangeServer,
                onChangeServer = onChangeServer,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 28.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = colors.surfaceContainerLow,
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                        Text(
                            text = "Welcome back",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Sign in with the account issued by your registrar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )

                        Spacer(Modifier.height(20.dp))
                        val accountProblem = accountError
                        OutlinedTextField(
                            value = account,
                            onValueChange = {
                                account = it
                                accountError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Institutional ID or email") },
                            placeholder = { Text("2024-00123, F-2019-004, or email") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                )
                            },
                            supportingText = if (accountProblem != null) {
                                { Text(accountProblem) }
                            } else {
                                null
                            },
                            isError = accountProblem != null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { passwordFocus.requestFocus() },
                            ),
                        )

                        Spacer(Modifier.height(12.dp))
                        val passwordProblem = passwordError
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(passwordFocus),
                            shape = RoundedCornerShape(18.dp),
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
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
                                    )
                                }
                            },
                            supportingText = if (passwordProblem != null) {
                                { Text(passwordProblem) }
                            } else {
                                null
                            },
                            isError = passwordProblem != null,
                            singleLine = true,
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = { showResetDialog = true }) {
                                Text("Forgot password?")
                            }
                        }

                        if (authError != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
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

                        Button(
                            onClick = ::submit,
                            enabled = !isAuthenticating,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = CircleShape,
                        ) {
                            if (isAuthenticating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.onPrimary,
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Signing in…", style = MaterialTheme.typography.titleSmall)
                            } else {
                                Text("Sign in", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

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
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                if (useLiveAuth) {
                    Text(
                        text = "LIVE SERVER CONNECTION",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = colors.surfaceContainerLow,
                    ) {
                        Text(
                            text = "Authenticating against ${institution.subtitle}. Use the KoAkademy student, faculty, or admin email and password provisioned by your registrar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                } else {
                    Text(
                        text = "PREVIEW ACCOUNTS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PreviewAccountCard(
                            role = "Student",
                            account = "2024-00123",
                            icon = Icons.Outlined.Person,
                            modifier = Modifier.weight(1f),
                            onPick = {
                                account = "2024-00123"
                                password = previewPassword
                                accountError = null
                                passwordError = null
                            },
                        )
                        PreviewAccountCard(
                            role = "Faculty",
                            account = "F-2019-004",
                            icon = Icons.Outlined.School,
                            modifier = Modifier.weight(1f),
                            onPick = {
                                account = "F-2019-004"
                                password = previewPassword
                                accountError = null
                                passwordError = null
                            },
                        )
                        PreviewAccountCard(
                            role = "Admin",
                            account = "A-2024-001",
                            icon = Icons.Outlined.AdminPanelSettings,
                            modifier = Modifier.weight(1f),
                            onPick = {
                                account = "A-2024-001"
                                password = previewPassword
                                accountError = null
                                passwordError = null
                            },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Preview password for all accounts: $previewPassword",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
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
private fun BrandHero(
    institution: InstitutionBrandConfig,
    canChangeServer: Boolean,
    onChangeServer: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    val shape = RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 256.dp),
        shape = shape,
        color = Color.Transparent,
        contentColor = onHero,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 256.dp)
                .background(colors.heroGradient()),
        ) {
            HeroOrbits(
                modifier = Modifier.matchParentSize(),
                color = onHero,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 256.dp)
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InstitutionLogoBadge(
                        institution = institution,
                        size = 42.dp,
                        containerColor = onHero.copy(alpha = 0.18f),
                        contentColor = onHero,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = institution.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = institution.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = onHero.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (canChangeServer) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = onHero.copy(alpha = 0.18f),
                            contentColor = onHero,
                            onClick = onChangeServer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Dns,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Server",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Column {
                    Text(
                        text = "Your term,\nin one place.",
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Schedule, grades, rosters and tuition on one account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onHero.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(0.86f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewAccountCard(
    role: String,
    account: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onPick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        onClick = onPick,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            IconBadge(
                icon = icon,
                size = 38.dp,
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = role,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = account,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Use account",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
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

@Preview(name = "Login")
@Composable
private fun LoginPreview() {
    AppTheme {
        LoginScreen(onSignIn = {})
    }
}

package com.example.myapplication

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.auth.AppPreferences
import com.example.myapplication.auth.AppTheme
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.portal.PortalDirectory
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.loadInstitutionConfig
import com.example.myapplication.server.saveInstitutionConfig
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.auth.LoginScreen
import com.example.myapplication.ui.onboarding.FindSchoolScreen
import com.example.myapplication.ui.onboarding.OnboardingScreen
import com.example.myapplication.ui.portal.PortalScreen
import com.example.myapplication.ui.portal.PortalSessionState
import com.example.myapplication.ui.portal.ServerConnectSheet
import com.example.myapplication.ui.profile.ProfileScreen
import com.example.myapplication.ui.theme.AppTheme

private sealed interface Destination {
    data object Onboarding : Destination
    data object FindSchool : Destination
    data object Login : Destination
    data class Home(val account: String) : Destination
    data class Profile(val account: String) : Destination
}

/**
 * Holds the current screen and mirrors session changes into [AppPreferences] so the
 * onboarding tour only appears on the first start and the signed-in account survives restarts.
 */
private class AppSession(
    private val preferences: AppPreferences,
    private val brand: WhiteLabelBrand,
) {

    var destination by mutableStateOf(initialDestination(preferences))
        private set

    fun completeOnboarding() {
        preferences.hasCompletedOnboarding = true
        destination = if (!brand.isLocked && preferences.serverUrl == null && preferences.institutionName == null) {
            Destination.FindSchool
        } else {
            Destination.Login
        }
    }

    fun completeSchoolDiscovery() {
        destination = Destination.Login
    }

    fun signIn(account: String) {
        preferences.signedInAccount = account
        destination = Destination.Home(account)
    }

    fun signOut() {
        preferences.signedInAccount = null
        destination = Destination.Login
    }

    fun openProfile(account: String) {
        destination = Destination.Profile(account)
    }

    fun closeProfile(account: String) {
        destination = Destination.Home(account)
    }
}

private fun initialDestination(preferences: AppPreferences): Destination {
    val account = preferences.signedInAccount
    return when {
        account != null -> Destination.Home(account)
        !preferences.hasCompletedOnboarding -> Destination.Onboarding
        else -> Destination.Login
    }
}

@Composable
fun App(
    preferences: AppPreferences,
    brand: WhiteLabelBrand = WhiteLabelBrand(),
    pendingConnectUrl: String? = null,
    onConsumeConnectUrl: () -> Unit = {},
    onDarkThemeChange: (Boolean) -> Unit = {},
    onInstitutionChanged: (InstitutionBrandConfig) -> Unit = {},
) {
    val platformActions = rememberPlatformActions()
    var themePreference by remember { mutableStateOf(preferences.themePreference) }
    var appTheme by remember { mutableStateOf(preferences.appTheme) }
    var biometricLockEnabled by remember { mutableStateOf(preferences.biometricLockEnabled) }
    var defaultInstitution by remember(preferences, brand) {
        mutableStateOf(preferences.loadInstitutionConfig(brand))
    }
    var institution by remember(preferences, brand) {
        mutableStateOf(defaultInstitution)
    }
    var showServerConnect by remember { mutableStateOf(false) }
    val darkTheme = when (themePreference) {
        ThemePreference.System -> isSystemInDarkTheme()
        ThemePreference.Light -> false
        ThemePreference.Dark -> true
    }

    LaunchedEffect(institution) {
        platformActions.applyInstitutionAppIdentity(institution, updateLauncherIcon = false)
    }

    LaunchedEffect(pendingConnectUrl) {
        if (pendingConnectUrl != null && !brand.isLocked) {
            showServerConnect = true
        }
    }

    fun applyInstitution(
        selected: InstitutionBrandConfig,
        setAsDefault: Boolean,
        onStatus: (String) -> Unit = {},
    ) {
        institution = selected
        if (appTheme != AppTheme.KoAkademy) {
            preferences.appTheme = AppTheme.KoAkademy
            appTheme = AppTheme.KoAkademy
        }
        if (setAsDefault && !brand.isLocked) {
            preferences.saveInstitutionConfig(selected)
            defaultInstitution = selected
            platformActions.applyInstitutionAppIdentity(
                config = selected,
                updateLauncherIcon = true,
                onStatus = onStatus,
            )
            onInstitutionChanged(selected)
        } else {
            platformActions.applyInstitutionAppIdentity(
                config = selected,
                updateLauncherIcon = false,
            )
            onStatus("Previewing \"${selected.name}\" for this session")
        }
    }

    SideEffect {
        onDarkThemeChange(darkTheme)
    }

    AppTheme(
        theme = appTheme,
        darkTheme = darkTheme,
        schoolBrandHex = institution.primaryColorHex,
    ) {
        val session = remember(preferences, brand) { AppSession(preferences, brand) }
        val activeAccountId = when (val d = session.destination) {
            is Destination.Home -> d.account
            is Destination.Profile -> d.account
            else -> null
        }
        val portalState = remember(activeAccountId) { PortalSessionState() }

        AnimatedContent(
            targetState = session.destination,
            transitionSpec = {
                if (targetState is Destination.Profile) {
                    (slideInHorizontally(tween(260)) { width -> width / 8 } + fadeIn(tween(200)))
                        .togetherWith(fadeOut(tween(140)))
                } else {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                }
            },
            label = "appScreen",
        ) { destination ->
            when (destination) {
                Destination.Onboarding -> OnboardingScreen(onFinished = session::completeOnboarding)
                Destination.FindSchool -> FindSchoolScreen(
                    fallbackBrand = brand,
                    onPrepareInstitution = { platformActions.prepareInstitutionBranding(it) },
                    onSelectInstitution = { chosen ->
                        applyInstitution(chosen, setAsDefault = true)
                        session.completeSchoolDiscovery()
                    },
                )
                Destination.Login -> LoginScreen(
                    institution = institution,
                    canChangeServer = !brand.isLocked,
                    onChangeServer = { showServerConnect = true },
                    onSignIn = session::signIn,
                )

                is Destination.Home -> PortalScreen(
                    account = remember(destination.account) { PortalDirectory.resolve(destination.account) },
                    portalState = portalState,
                    institution = institution,
                    biometricLockEnabled = biometricLockEnabled,
                    onBiometricLockChange = { enabled ->
                        preferences.biometricLockEnabled = enabled
                        biometricLockEnabled = enabled
                        if (!enabled) portalState.sensitiveAreaUnlocked = false
                    },
                    onOpenProfile = { session.openProfile(destination.account) },
                )

                is Destination.Profile -> ProfileScreen(
                    account = remember(destination.account) { PortalDirectory.resolve(destination.account) },
                    preferences = preferences,
                    institution = institution,
                    canChangeServer = !brand.isLocked,
                    onOpenServerConnect = { showServerConnect = true },
                    themePreference = themePreference,
                    onThemePreferenceChange = { chosen ->
                        preferences.themePreference = chosen
                        themePreference = chosen
                    },
                    appTheme = appTheme,
                    onAppThemeChange = { chosen ->
                        preferences.appTheme = chosen
                        appTheme = chosen
                    },
                    biometricLockEnabled = biometricLockEnabled,
                    onBiometricLockChange = { enabled ->
                        preferences.biometricLockEnabled = enabled
                        biometricLockEnabled = enabled
                        if (!enabled) portalState.sensitiveAreaUnlocked = false
                    },
                    onBack = { session.closeProfile(destination.account) },
                    onSignOut = session::signOut,
                )
            }
        }

        val activeConnectPrompt = showServerConnect || (pendingConnectUrl != null && !brand.isLocked)
        if (activeConnectPrompt && !brand.isLocked) {
            ServerConnectSheet(
                currentInstitution = institution,
                defaultInstitution = defaultInstitution,
                fallbackBrand = brand,
                initialServerInput = pendingConnectUrl ?: institution.serverUrl,
                onPrepareInstitution = { platformActions.prepareInstitutionBranding(it) },
                onSelectInstitution = { chosen, setAsDefault, onStatus ->
                    applyInstitution(chosen, setAsDefault, onStatus)
                    onConsumeConnectUrl()
                },
                onPinInstitutionIcon = { chosen, onStatus ->
                    platformActions.pinInstitutionShortcut(chosen, onStatus)
                },
                onDismiss = {
                    showServerConnect = false
                    onConsumeConnectUrl()
                },
            )
        }
    }
}

@Preview(name = "First start")
@Composable
private fun OnboardingPreview() {
    val preferences = remember { InMemoryAppPreferences() }
    App(preferences)
}

@Preview(name = "Login")
@Composable
private fun LoginPreview() {
    val preferences = remember { InMemoryAppPreferences(hasCompletedOnboarding = true) }
    App(preferences)
}

@Preview(name = "Student portal")
@Composable
private fun StudentPortalPreview() {
    val preferences = remember {
        InMemoryAppPreferences(
            hasCompletedOnboarding = true,
            signedInAccount = "2024-00123",
        )
    }
    App(preferences)
}

@Preview(name = "Faculty portal")
@Composable
private fun FacultyPortalPreview() {
    val preferences = remember {
        InMemoryAppPreferences(
            hasCompletedOnboarding = true,
            signedInAccount = "F-2019-004",
        )
    }
    App(preferences)
}

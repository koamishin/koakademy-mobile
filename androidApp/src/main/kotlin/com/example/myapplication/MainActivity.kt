package com.example.myapplication

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.auth.MagicLinkTarget
import com.example.myapplication.auth.SocialCallbackTarget
import com.example.myapplication.auth.ThemePreference
import com.example.myapplication.auth.parseMagicLinkDeepLink
import com.example.myapplication.auth.parseSocialCallbackDeepLink
import com.example.myapplication.portal.PushDeepLinkTarget
import com.example.myapplication.portal.parsePushDeepLink
import com.example.myapplication.portal.parseWidgetDeepLink
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.parseConnectDeepLink
import com.example.myapplication.ui.configureKoClientIdentity
import com.example.myapplication.ui.ensureKoNotificationChannels
import com.example.myapplication.widget.KoWidgetManager

class MainActivity : ComponentActivity() {
    private var pendingConnectServer by mutableStateOf<String?>(null)
    private var pendingMagicLink by mutableStateOf<MagicLinkTarget?>(null)
    private var pendingSocialCallback by mutableStateOf<SocialCallbackTarget?>(null)
    private var pendingPushTarget by mutableStateOf<PushDeepLinkTarget?>(null)

    private fun routeDeepLink(intent: Intent?) {
        val link = intent?.dataString
        if (!link.isNullOrBlank()) {
            parseWidgetDeepLink(link)?.let { pendingPushTarget = it; return }
            parseMagicLinkDeepLink(link)?.let { pendingMagicLink = it; return }
            parseSocialCallbackDeepLink(link)?.let { pendingSocialCallback = it; return }
            parseConnectDeepLink(link)?.let { pendingConnectServer = it; return }
        }
        val bundle = intent?.extras ?: return
        val pushExtras = buildMap<String, String> {
            for (key in bundle.keySet()) {
                @Suppress("DEPRECATION")
                val raw = bundle.get(key)
                val value = when (raw) {
                    is String -> raw
                    is CharSequence -> raw.toString()
                    is Number -> raw.toString()
                    else -> null
                }
                if (!value.isNullOrBlank()) {
                    put(key, value)
                }
            }
        }
        parsePushDeepLink(pushExtras)?.let { pendingPushTarget = it }
    }

    override fun onResume() {
        super.onResume()
        KoWidgetManager.syncFromPreferences(applicationContext)
        KoWidgetManager.updateAllActiveWidgetsAsync(applicationContext)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeDeepLink(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        ensureKoNotificationChannels(applicationContext)
        KoFirebaseBootstrap.installPushBridge(applicationContext)
        KoWidgetManager.installBridge(applicationContext)
        KoWidgetManager.syncFromPreferences(applicationContext)
        routeDeepLink(intent)

        val brand = buildConfigWhiteLabelBrand()
        configureKoClientIdentity(
            appVersion = brand.appVersionName,
            isWhitelabel = brand.isLocked,
        )
        val preferences = SharedPreferencesAppPreferences(applicationContext)
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        setContent {
            val initialDark = when (preferences.themePreference) {
                ThemePreference.System -> systemDark
                ThemePreference.Light -> false
                ThemePreference.Dark -> true
            }
            var currentDark by remember { mutableStateOf(initialDark) }

            LaunchedEffect(currentDark) {
                val barStyle = if (currentDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            App(
                preferences = preferences,
                brand = brand,
                pendingConnectUrl = pendingConnectServer,
                onConsumeConnectUrl = { pendingConnectServer = null },
                pendingMagicLink = pendingMagicLink,
                onConsumeMagicLink = { pendingMagicLink = null },
                pendingSocialCallback = pendingSocialCallback,
                onConsumeSocialCallback = { pendingSocialCallback = null },
                pendingPushTarget = pendingPushTarget,
                onConsumePushTarget = { pendingPushTarget = null },
                onDarkThemeChange = { currentDark = it },
                onInstitutionChanged = {
                    KoWidgetManager.syncFromPreferences(applicationContext)
                    KoWidgetManager.updateAllActiveWidgetsAsync(applicationContext)
                },
            )
        }
    }
}

internal fun buildConfigWhiteLabelBrand(): WhiteLabelBrand = WhiteLabelBrand(
    appName = BuildConfig.BRAND_APP_NAME,
    shortCode = BuildConfig.BRAND_SHORT_CODE,
    lockedServerUrl = BuildConfig.BRAND_LOCKED_SERVER_URL.takeIf { it.isNotBlank() },
    defaultPrimaryHex = BuildConfig.BRAND_PRIMARY_HEX,
    supportEmail = BuildConfig.BRAND_SUPPORT_EMAIL,
    supportPhone = BuildConfig.BRAND_SUPPORT_PHONE,
    updateRepo = BuildConfig.BRAND_UPDATE_REPO,
    appVersionName = BuildConfig.VERSION_NAME,
    allowSelfUpdate = BuildConfig.ENABLE_IN_APP_SELF_UPDATE,
)

@Preview
@Composable
fun AppAndroidPreview() {
    val preferences = remember { InMemoryAppPreferences(hasCompletedOnboarding = true) }
    App(preferences)
}

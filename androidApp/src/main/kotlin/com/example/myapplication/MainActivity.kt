package com.example.myapplication

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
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
import com.example.myapplication.ui.PickedMediaFile
import com.example.myapplication.ui.configureKoClientIdentity
import com.example.myapplication.ui.ensureKoNotificationChannels
import com.example.myapplication.ui.portal.IncomingSharePayload
import com.example.myapplication.widget.KoWidgetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {
    private var pendingConnectServer by mutableStateOf<String?>(null)
    private var pendingMagicLink by mutableStateOf<MagicLinkTarget?>(null)
    private var pendingSocialCallback by mutableStateOf<SocialCallbackTarget?>(null)
    private var pendingPushTarget by mutableStateOf<PushDeepLinkTarget?>(null)
    private var pendingIncomingShare by mutableStateOf<IncomingSharePayload?>(null)

    private fun readSharedUriToMediaFile(uri: Uri): PickedMediaFile? {
        val maxBytes = 15 * 1024 * 1024
        val mime = contentResolver.getType(uri)?.takeIf { it.isNotBlank() } ?: "application/octet-stream"
        var fileName = "shared_file"
        runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        cursor.getString(idx)?.trim()?.takeIf { it.isNotEmpty() }?.let { fileName = it }
                    }
                }
            }
        }
        val bytes = runCatching {
            contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    total += n
                    if (total > maxBytes) return@use null
                    out.write(buf, 0, n)
                }
                out.toByteArray()
            }
        }.getOrNull() ?: return null
        return PickedMediaFile(fileName = fileName, mimeType = mime, bytes = bytes)
    }

    private fun handleIncomingShareIntent(intent: Intent?): Boolean {
        val action = intent?.action ?: return false
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return false
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        val uris = buildList<Uri> {
            if (action == Intent.ACTION_SEND) {
                val single = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
                }
                if (single != null) add(single)
            } else {
                val multi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                }
                multi?.take(5)?.let { addAll(it) }
            }
        }
        if (sharedText.isEmpty() && uris.isEmpty()) return false
        // Mark consumed so configuration changes do not re-trigger the share sheet.
        intent.action = null
        lifecycleScope.launch {
            val files = withContext(Dispatchers.IO) {
                uris.mapNotNull(::readSharedUriToMediaFile)
            }
            if (sharedText.isNotEmpty() || files.isNotEmpty()) {
                pendingIncomingShare = IncomingSharePayload(sharedText = sharedText, files = files)
            }
        }
        return true
    }

    private fun routeDeepLink(intent: Intent?) {
        if (handleIncomingShareIntent(intent)) return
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
        if (savedInstanceState == null) {
            routeDeepLink(intent)
        }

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
                pendingIncomingShare = pendingIncomingShare,
                onConsumeIncomingShare = { pendingIncomingShare = null },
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

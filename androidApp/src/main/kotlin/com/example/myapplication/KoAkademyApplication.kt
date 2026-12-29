package com.example.myapplication

import android.app.Application
import com.example.myapplication.ui.configureKoClientIdentity
import com.example.myapplication.widget.KoWidgetManager

/**
 * Process-level initializer so cold-started background components (FCM push service, class
 * reminder alarms, periodic sync job service, boot receivers, and Glance widgets) always have
 * [KoWidgetManager]'s bridge and HTTP client identity installed even when [MainActivity] has
 * not launched yet.
 */
class KoAkademyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val brand = buildConfigWhiteLabelBrand()
        configureKoClientIdentity(
            appVersion = brand.appVersionName,
            isWhitelabel = brand.isLocked,
        )
        KoWidgetManager.installBridge(this)
    }
}

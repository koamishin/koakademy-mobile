package com.example.myapplication

import android.content.Context
import com.example.myapplication.ui.KoPushBridge

/** F-Droid uses the existing local reminders and self-hosted sync, without FCM. */
object KoFirebaseBootstrap {
    fun installPushBridge(context: Context) {
        KoPushBridge.appPackageIdProvider = { context.applicationContext.packageName }
        KoPushBridge.fcmTokenProvider = null
        KoPushBridge.lastKnownFcmToken = null
    }
}

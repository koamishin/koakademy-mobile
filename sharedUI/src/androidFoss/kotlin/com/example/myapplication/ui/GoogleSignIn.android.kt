package com.example.myapplication.ui

import android.app.Activity

@Suppress("UNUSED_PARAMETER")
internal suspend fun requestGoogleIdToken(
    act: Activity,
    serverClientId: String,
    nonce: String?,
): NativeCredentialResult = NativeCredentialResult.Unavailable(
    "Native Google sign-in is not included in the F-Droid build. Use your institution's browser sign-in or password.",
)

// Android 14+ provides Credential Manager for installed passkey providers without GMS.
internal fun supportsNativePasskeys(): Boolean = android.os.Build.VERSION.SDK_INT >= 34

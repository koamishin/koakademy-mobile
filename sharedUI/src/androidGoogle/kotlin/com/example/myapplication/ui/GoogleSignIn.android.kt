package com.example.myapplication.ui

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

internal suspend fun requestGoogleIdToken(
    act: Activity,
    serverClientId: String,
    nonce: String?,
): NativeCredentialResult {
    return runCredentialRequest {
        val builder = GetSignInWithGoogleOption.Builder(serverClientId)
        nonce?.trim()?.takeIf { it.isNotEmpty() }?.let { rawNonce ->
            val hashed = java.security.MessageDigest.getInstance("SHA-256")
                .digest(rawNonce.toByteArray(Charsets.UTF_8))
                .joinToString("") { b -> "%02x".format(b) }
            builder.setNonce(hashed)
        }
        val request = GetCredentialRequest(listOf(builder.build()))
        val credential = CredentialManager.create(act).getCredential(act, request).credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            NativeCredentialResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
        } else {
            NativeCredentialResult.Failure("Unexpected credential type returned.")
        }
    }
}

private suspend fun runCredentialRequest(
    block: suspend () -> NativeCredentialResult,
): NativeCredentialResult = try {
    block()
} catch (e: GetCredentialCancellationException) {
    val msg = e.message.orEmpty()
    val looksLikeSetupError = msg.contains("28444") ||
        msg.contains("developer", ignoreCase = true) ||
        msg.contains("console", ignoreCase = true) ||
        msg.contains("not set up", ignoreCase = true) ||
        msg.contains("reauth", ignoreCase = true) ||
        msg.contains("[16]") ||
        msg.contains("[10]")
    if (looksLikeSetupError) {
        NativeCredentialResult.Failure(msg.ifBlank { "Google Credential Manager is not configured for this app." })
    } else {
        NativeCredentialResult.Cancelled
    }
} catch (_: NoCredentialException) {
    NativeCredentialResult.Unavailable(
        "No saved credential was found on this device. Add one from your account settings on the web portal first.",
    )
} catch (e: GetCredentialException) {
    NativeCredentialResult.Failure(e.message?.takeIf { it.isNotBlank() } ?: "Credential request failed.")
} catch (e: GoogleIdTokenParsingException) {
    NativeCredentialResult.Failure(e.message ?: "Couldn't read the Google credential.")
}


internal fun supportsNativePasskeys(): Boolean = true

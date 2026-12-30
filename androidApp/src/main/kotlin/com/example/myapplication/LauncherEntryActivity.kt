package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * A launcher alias is a replaceable entry point, not the portal's task identity.
 *
 * Android may remove an Activity started through an alias when that component
 * is disabled, even if PackageManager.DONT_KILL_APP preserves the process.
 * Start the stable MainActivity in its own task before finishing this entry.
 * Its separate manifest task affinity keeps alias changes away from MainActivity.
 */
class LauncherEntryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            // A drawer launch only opens the portal. Deep links and notifications
            // retain their existing direct MainActivity entry points.
            startActivity(
                Intent(this, MainActivity::class.java).apply {
                    action = Intent.ACTION_MAIN
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                },
            )
        } finally {
            finish()
        }
    }
}

package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.ui.AndroidUpdateInspector
import com.example.myapplication.ui.UpdateApkInspection
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * On-device Android instrumentation tests verifying real PackageManager APK inspection,
 * direct-flavor install/delete permissions, MediaStore.Downloads APK export, and
 * optional end-to-end migration fixtures pushed to external app files.
 */
@RunWith(AndroidJUnit4::class)
class UpdaterMigrationInstrumentationTest {

    @Test
    fun directFlavorDeclaresInstallAndDeletePermissions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val flags = PackageManager.GET_PERMISSIONS
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(flags.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, flags)
        }
        val permissions = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue(
            "Direct flavor must request REQUEST_INSTALL_PACKAGES",
            Manifest.permission.REQUEST_INSTALL_PACKAGES in permissions,
        )
        assertTrue(
            "Direct flavor must request REQUEST_DELETE_PACKAGES for 1-tap clean reinstall",
            Manifest.permission.REQUEST_DELETE_PACKAGES in permissions,
        )
    }

    @Test
    fun inspectsOwnInstalledApkAsCompatibleAndRejectsMissingOrCorruptFiles() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val ownApkPath = context.applicationInfo.sourceDir
        assertTrue("Installed APK path must exist", File(ownApkPath).exists())

        val compatible = AndroidUpdateInspector.inspectApkFile(context, ownApkPath)
        assertTrue("Expected Compatible but got $compatible", compatible is UpdateApkInspection.Compatible)
        compatible as UpdateApkInspection.Compatible
        assertEquals(context.packageName, compatible.packageName)
        assertTrue("Expected positive versionCode", compatible.versionCode > 0L)

        val missing = AndroidUpdateInspector.inspectApkFile(
            context,
            File(context.cacheDir, "does-not-exist-update.apk").absolutePath,
        )
        assertTrue("Expected Invalid for missing file but got $missing", missing is UpdateApkInspection.Invalid)

        val corruptFile = File(context.cacheDir, "corrupt-test-update.apk").apply {
            writeText("not-a-valid-android-apk-archive")
        }
        try {
            val corrupt = AndroidUpdateInspector.inspectApkFile(context, corruptFile.absolutePath)
            assertTrue("Expected Invalid for corrupt file but got $corrupt", corrupt is UpdateApkInspection.Invalid)
        } finally {
            corruptFile.delete()
        }
    }

    @Test
    fun exportsApkToPublicDownloadsViaMediaStoreWithMatchingByteCount() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val sourceApk = File(context.applicationInfo.sourceDir)
            val expectedLength = sourceApk.length()
            val testName = "KoAkademy-DeviceTest-${System.currentTimeMillis()}.apk"

            val savedLocation = AndroidUpdateInspector.exportApkToDownloads(
                context = context,
                path = sourceApk.absolutePath,
                suggestedFileName = testName,
            )
            assertNotNull("Expected MediaStore Downloads export to succeed", savedLocation)
            assertTrue("Location should begin with Downloads/", savedLocation!!.startsWith("Downloads/"))
            val actualFileName = savedLocation.removePrefix("Downloads/")

            val resolver = context.contentResolver
            val projection = arrayOf(
                MediaStore.Downloads._ID,
                MediaStore.Downloads.DISPLAY_NAME,
                MediaStore.Downloads.SIZE,
                MediaStore.Downloads.IS_PENDING,
            )
            var foundId: Long? = null
            var foundSize = -1L
            var foundPending = -1
            resolver.query(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Downloads.DISPLAY_NAME} = ?",
                arrayOf(actualFileName),
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    foundId = cursor.getLong(0)
                    foundSize = cursor.getLong(2)
                    foundPending = cursor.getInt(3)
                }
            }

            try {
                assertNotNull("Exported APK row must exist in MediaStore.Downloads", foundId)
                assertEquals("Exported APK must be finalized (IS_PENDING=0)", 0, foundPending)
                assertEquals("Exported APK byte count must match source APK", expectedLength, foundSize)
            } finally {
                if (foundId != null) {
                    resolver.delete(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        "${MediaStore.Downloads._ID} = ?",
                        arrayOf(foundId.toString()),
                    )
                }
            }
        }
    }

    @Test
    fun detectsOwnAndMissingPackagesAndVerifiesE2eMigrationFixturesWhenPresent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(AndroidUpdateInspector.isPackageInstalled(context, context.packageName))
        assertFalse(AndroidUpdateInspector.isPackageInstalled(context, "com.koamishin.definitely.not.installed"))

        val fixturesDir = File(context.getExternalFilesDir(null), "updater_e2e")
        if (!fixturesDir.exists()) return

        // 1. Different applicationId signed with the SAME key
        val migratedApk = File(fixturesDir, "migrated_pkg.apk")
        if (migratedApk.exists()) {
            val result = AndroidUpdateInspector.inspectApkFile(context, migratedApk.absolutePath)
            assertTrue("Expected PackageIdChanged but got $result", result is UpdateApkInspection.PackageIdChanged)
            result as UpdateApkInspection.PackageIdChanged
            assertEquals(context.packageName, result.currentPackageName)
            assertEquals("com.koamishin.koakademy.migrated", result.newPackageName)
            assertTrue("Expected sameSigningKey=true for debug-signed migrated APK", result.sameSigningKey)
            assertTrue("Expected non-blank newAppLabel", result.newAppLabel.isNotBlank())

            val expectInstalledMarker = File(fixturesDir, "expect_migrated_installed.flag")
            if (expectInstalledMarker.exists()) {
                assertTrue(
                    "Direct <queries> must detect newly installed sibling package com.koamishin.koakademy.migrated",
                    AndroidUpdateInspector.isPackageInstalled(context, result.newPackageName),
                )
                assertNotNull(
                    "Direct <queries> must resolve launch intent for sibling package",
                    context.packageManager.getLaunchIntentForPackage(result.newPackageName),
                )
            } else {
                assertFalse(
                    "Migrated sibling package should not be detected before installation",
                    AndroidUpdateInspector.isPackageInstalled(context, result.newPackageName),
                )
            }
        }

        // 2. Same applicationId signed with a DIFFERENT signing key
        val wrongKeyApk = File(fixturesDir, "wrong_key.apk")
        if (wrongKeyApk.exists()) {
            val result = AndroidUpdateInspector.inspectApkFile(context, wrongKeyApk.absolutePath)
            assertTrue("Expected SigningKeyMismatch but got $result", result is UpdateApkInspection.SigningKeyMismatch)
            result as UpdateApkInspection.SigningKeyMismatch
            assertEquals(context.packageName, result.packageName)
        }

        // 3. Same applicationId & signing key, LOWER versionCode
        val downgradeApk = File(fixturesDir, "downgrade.apk")
        if (downgradeApk.exists()) {
            val result = AndroidUpdateInspector.inspectApkFile(context, downgradeApk.absolutePath)
            assertTrue("Expected VersionDowngrade but got $result", result is UpdateApkInspection.VersionDowngrade)
            result as UpdateApkInspection.VersionDowngrade
            assertEquals(context.packageName, result.packageName)
            assertTrue(
                "Expected newVersionCode (${result.newVersionCode}) < currentVersionCode (${result.currentVersionCode})",
                result.newVersionCode < result.currentVersionCode,
            )
        }
    }
}

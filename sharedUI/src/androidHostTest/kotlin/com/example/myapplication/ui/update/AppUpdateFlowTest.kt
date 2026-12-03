package com.example.myapplication.ui.update

import com.example.myapplication.ui.CalendarEventSpec
import com.example.myapplication.ui.DeviceAuthCapability
import com.example.myapplication.ui.NotificationSyncConfig
import com.example.myapplication.ui.PdfDocumentSpec
import com.example.myapplication.ui.PlatformActions
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppUpdateFlowTest {

    private class FakeUpdaterPlatformActions(
        private val responses: Map<String, String?>,
        private val packageName: String = "com.koamishin.koakademy",
    ) : PlatformActions {
        override fun shareText(title: String, body: String) = Unit
        override fun copyToClipboard(label: String, text: String) = Unit
        override fun openEmail(email: String, subject: String, body: String) = Unit
        override fun openDialer(phone: String) = Unit
        override fun addCalendarEvent(event: CalendarEventSpec) = Unit
        override fun exportIcsCalendar(fileName: String, icsContent: String, shareTitle: String) = Unit
        override fun exportCsv(fileName: String, csvContent: String, shareTitle: String) = Unit
        override fun exportAndSharePdf(spec: PdfDocumentSpec) = Unit
        override fun setSecureWindow(enabled: Boolean) = Unit
        override fun setMaxBrightness(enabled: Boolean) = Unit
        override fun deviceAuthCapability(): DeviceAuthCapability = DeviceAuthCapability.NotEnrolled
        override fun openDeviceLockSetup() = Unit
        override fun authenticateBiometric(
            title: String,
            subtitle: String,
            onSuccess: () -> Unit,
            onError: (String) -> Unit,
        ) = Unit
        override fun syncNotifications(
            config: NotificationSyncConfig,
            requestPermissionIfNeeded: Boolean,
            onStatus: (String) -> Unit,
        ) = Unit
        override fun sendSampleReminder(
            title: String,
            body: String,
            channelId: String,
            onStatus: (String) -> Unit,
        ) = Unit

        override suspend fun httpGetText(url: String): String? = responses[url]
        override fun currentAppPackageName(): String = packageName
    }

    @Test
    fun checkForAppUpdateDetectsNewerReleaseWithMigrationHintAndApkFileName() {
        runBlocking {
            val repo = "dccp-developers/DCCPHub"
            val latestUrl = updateReleaseApiUrl(repo)
            val actions = FakeUpdaterPlatformActions(
                responses = mapOf(
                    latestUrl to """
                        {
                          "tag_name": "v0.6.0",
                          "draft": false,
                          "prerelease": false,
                          "html_url": "https://github.com/dccp-developers/DCCPHub/releases/tag/v0.6.0",
                          "body": "<!-- koakademy-migration: package_id new=ph.edu.dccp.mobile -->\n## What's New\n- Official institutional app ID",
                          "assets": [
                            {"name": "DCCPHub-v0.6.0-direct-release.apk", "browser_download_url": "https://github.com/dccp-developers/DCCPHub/releases/download/v0.6.0/DCCPHub-v0.6.0-direct-release.apk", "size": 24576000}
                          ]
                        }
                    """.trimIndent(),
                ),
                packageName = "ph.edu.dccp.hub",
            )

            val result = checkForAppUpdate(actions, repo, currentVersion = "0.5.16")
            val available = assertIs<AppUpdateCheckResult.UpdateAvailable>(result)
            assertEquals("0.6.0", available.info.versionName)
            assertEquals("DCCPHub-v0.6.0-direct-release.apk", available.info.apkFileName)
            assertEquals("DCCPHub-v0.6.0-direct-release.apk", suggestedDownloadFileName(available.info))

            val hint = assertNotNull(detectReleaseMigrationHint(available.info.notes, actions.currentAppPackageName()))
            assertEquals(UpdateMigrationKind.PackageIdChange, hint.kind)
            assertEquals("ph.edu.dccp.mobile", hint.newPackageId)

            // Already-migrated installs receive no warning.
            assertNull(detectReleaseMigrationHint(available.info.notes, "ph.edu.dccp.mobile"))
        }
    }

    @Test
    fun checkForAppUpdateFallsBackToReleaseListWhenLatestHasNoApkYet() {
        runBlocking {
            val repo = "koamishin/koakademy-mobile"
            val latestUrl = updateReleaseApiUrl(repo)
            val listUrl = updateReleasesListApiUrl(repo)
            val actions = FakeUpdaterPlatformActions(
                responses = mapOf(
                    latestUrl to """{"tag_name":"v0.5.18","draft":false,"prerelease":false,"assets":[]}""",
                    listUrl to """[
                        {"tag_name":"v0.5.18","draft":false,"prerelease":false,"assets":[]},
                        {"tag_name":"v0.5.17","draft":false,"prerelease":false,"html_url":"https://github.com/koamishin/koakademy-mobile/releases/tag/v0.5.17","body":"- Guided updater","assets":[{"name":"KoAkademy-v0.5.17.apk","browser_download_url":"https://github.com/koamishin/koakademy-mobile/releases/download/v0.5.17/KoAkademy-v0.5.17.apk","size":12345678}]}
                    ]""",
                ),
            )

            val result = checkForAppUpdate(actions, repo, currentVersion = "0.5.16")
            val available = assertIs<AppUpdateCheckResult.UpdateAvailable>(result)
            assertEquals("0.5.17", available.info.versionName)
            assertEquals("KoAkademy-v0.5.17.apk", available.info.apkFileName)

            val upToDate = checkForAppUpdate(actions, repo, currentVersion = "0.5.17")
            assertIs<AppUpdateCheckResult.UpToDate>(upToDate)
        }
    }

    @Test
    fun checkForAppUpdateReturnsErrorWhenNetworkFailsOrRepoInvalid() {
        runBlocking {
            val actions = FakeUpdaterPlatformActions(responses = emptyMap())
            val invalidRepo = checkForAppUpdate(actions, "not a valid repo", "0.5.16")
            assertIs<AppUpdateCheckResult.Error>(invalidRepo)

            val offline = checkForAppUpdate(actions, "koamishin/koakademy-mobile", "0.5.16")
            val err = assertIs<AppUpdateCheckResult.Error>(offline)
            assertTrue(err.message.contains("koamishin/koakademy-mobile"))
        }
    }
}

# KoAkademy Mobile — Distribution, Self-Hosted Setup & White-Label Guide

KoAkademy Mobile uses a **Two-Tier Self-Hosted Distribution Model** so every institution using your open-source Laravel platform (`koakademy`) can customize branding and stay automatically up to date with upstream releases without maintaining code forks.

---

## 1. Two-Tier Model at a Glance

| Capability | Tier 1: Official Multi-Institution App | Tier 2: White-Label Build (Zero-Fork Overlay) |
|---|---|---|
| **Recommended for** | Most schools & colleges self-hosting KoAkademy | Large institutions requiring their own Play Store / MDM listing |
| **Distribution** | Your official Google Play / App Store / GitHub Release binary | Institution signs and publishes using `-PbrandFile=...` |
| **Server selection** | Enter URL, scan `koakademy://connect?server=...` QR, or choose preset; toggle **Set as default** | Compiled into binary via `brand.lockedServerUrl`; server switching UI hidden |
| **In-app theme & copy** | Dynamically seeded Material 3 palette + school name, email, phone & modules | Custom defaults in `brand.properties` + live overrides from server |
| **App icon & name** | Hue-matched adaptive drawer icon alias (`Terracotta` / `Emerald` / `Cobalt` / `Plum` / `Amber`), dynamic Recents title + monogram icon, Widget header, plus 1-tap **Pin to Home screen** with exact server name & color | Compiled Play Store package ID (`brand.applicationId`), custom app drawer label (`brand.appName`), and custom `res/mipmap` artwork |
| **Upstream updates** | Automatic via Play Store / App Store / APK release | Bump git tag / run GitHub Actions release workflow — zero merge conflicts |

---

## 2. Backend Setup in KoAkademy (Laravel)

All Tier 1 and Tier 2 builds talk to your self-hosted KoAkademy server (`C:\Users\MIS\koakademy`).

### 2.1 Public Mobile Bootstrap Endpoint (`GET /api/v1/public/mobile-config`)

On connect, KoAkademy Mobile probes `GET /api/v1/public/mobile-config` first and falls back automatically to KoAkademy's existing `GET /api/v1/public/settings`. Adding the dedicated `/mobile-config` route lets you advertise `min_mobile_version`, `short_name`, and fine-grained `capabilities` flags.

In `routes/api.php`:

```php
use App\Http\Controllers\Api\V1\PublicMobileConfigController;
use Illuminate\Support\Facades\Route;

Route::prefix('v1/public')->group(function () {
    Route::get('/mobile-config', PublicMobileConfigController::class);
});
```

Example controller (`app/Http/Controllers/Api/V1/PublicMobileConfigController.php`):

```php
<?php

namespace App\Http\Controllers\Api\V1;

use Illuminate\Http\JsonResponse;
use Illuminate\Routing\Controller;
use Joaopaulolndev\FilamentGeneralSettings\Models\GeneralSetting;

class PublicMobileConfigController extends Controller
{
    public function __invoke(): JsonResponse
    {
        $settings = GeneralSetting::query()->first();

        return response()->json([
            'api_version' => 1,
            'server_version' => config('app.version', '1.0.0'),
            'min_mobile_version' => '1.0.0',
            'institution' => [
                'name' => $settings?->site_name ?? config('app.name', 'KoAkademy'),
                'short_name' => $settings?->more_configs['short_name'] ?? null,
                'primary_color' => $settings?->theme_color ?? '#9C4128',
                'icon_url' => $settings?->school_portal_logo,
                'support_email' => $settings?->support_email ?? 'registrar@school.edu',
                'support_phone' => $settings?->support_phone ?? '',
                'currency' => $settings?->more_configs['currency'] ?? 'PHP',
            ],
            'capabilities' => array_values(array_filter([
                'auth.sanctum',
                class_exists(\Marcelweidum\FilamentPasskeys\FilamentPasskeysPlugin::class) ? 'auth.passkeys' : null,
                'student.schedule',
                'student.grades',
                'student.finance',
                'faculty.attendance',
                'faculty.grading',
                'module.announcements',
                ($settings?->more_configs['library_module_enabled'] ?? false) ? 'module.library' : null,
                ($settings?->more_configs['enable_clearance_check'] ?? false) ? 'module.clearance' : null,
                ($settings?->more_configs['online_enrollment_enabled'] ?? false) ? 'module.enrollment' : null,
            ])),
        ]);
    }
}
```

> **Automatic Compatibility & Icon Discovery:** Even if an older KoAkademy deployment does not add `/api/v1/public/mobile-config` yet, `ServerDiscovery.android.kt` falls back to `/api/v1/public/settings` and automatically discovers your school's logo from `icon_url` / `logo_url` / `school_portal_logo`, your homepage HTML `<link rel="apple-touch-icon">` / `<link rel="icon">` / `og:image`, or `/apple-touch-icon.png`. If `theme_color` is omitted/`null`, Android also extracts a dominant Material 3 seed color directly from the downloaded school crest!

### 2.2 Generating a One-Scan Student & Faculty QR Code (`endroid/qr-code`)

KoAkademy already includes `endroid/qr-code`. Render this deep-link URI in the web dashboard or registrar welcome email so users connect in one tap:

```text
koakademy://connect?server=https%3A%2F%2Fportal.myschool.edu.ph
```

PHP snippet (Laravel):

```php
use Endroid\QrCode\Builder\Builder;

$connectUri = 'koakademy://connect?server=' . urlencode(config('app.url'));

$result = Builder::create()
    ->data($connectUri)
    ->size(320)
    ->margin(12)
    ->build();

$dataUri = $result->getDataUri(); // Render directly in <img src="{{ $dataUri }}">
```

Test deep-linking directly on a connected Android emulator or device:

```powershell
adb shell am start -a android.intent.action.VIEW `
  -d "koakademy://connect?server=https://portal.stjude.edu.ph"
```

### 2.3 Local Development (`composer dev` on `10.0.2.2:8000`)

HTTPS is enforced globally in `androidApp/src/main/res/xml/network_security_config.xml`. Cleartext HTTP is **only** permitted for emulator/local hosts (`10.0.2.2`, `127.0.0.1`, `localhost`):

1. Start KoAkademy locally in `C:\Users\MIS\koakademy`:
   ```powershell
   php artisan serve --host=0.0.0.0 --port=8000
   ```
2. Open KoAkademy Mobile on the Android emulator, tap **Connect to server** (from Login or **Profile → Connected server**), and select **Local Laravel Dev (`10.0.2.2:8000`)**.

### 2.4 Optional HTTPS App Links & Passkeys (`assetlinks.json`)

If you also serve `https://portal.myschool.edu.ph/.well-known/assetlinks.json`, Android verifies domain ownership for HTTPS App Links and WebAuthn/Passkeys:

```json
[
  {
    "relation": ["delegate_permission/common.handle_all_urls", "delegate_permission/common.get_login_creds"],
    "target": {
      "namespace": "android_app",
      "package_name": "com.koamishin.koakademy",
      "sha256_cert_fingerprints": ["YOUR:RELEASE:SIGNING:CERT:SHA256"]
    }
  }
]
```

---

## 3. Tier 1 Walkthrough: Setting a Default Server & Dynamic App Icon / Name

Users can switch campuses at any time from **Login → Change server**, **Profile → Connected server**, or via a `koakademy://connect` link.

1. Enter a KoAkademy URL or tap a campus preset inside **Connect to your school**.
2. Keep **Set as default & update app icon** switched **ON** (or tap **Set as default** on the active campus card).
3. Tap **Connect & set as default** (or tap a preset).
4. Optionally tap **Pin "<School Name>" to Home** on the top campus card to add a dedicated Home Screen icon labeled with that server's exact name and monogram badge.

### What Dynamically Updates on Android (and Why)

Android enforces strict security rules on compiled launcher manifests, so KoAkademy Mobile uses **four native Android mechanisms together**:

| Surface | Dynamic Runtime Update Behavior | Implementation |
|---|---|---|
| **In-app Branding & Material 3 Palette** | **Exact school name**, short code, support contact, capability pills, and full Material 3 color scheme generated from `primary_color`. | `InstitutionConfig.kt` + `Theme.kt` (`dynamicSchoolSeed`) |
| **Android Recents Task Switcher** | Updates the app switcher title to the **exact arbitrary `institution.name`** (e.g., `St. Jude College`) and renders a school-colored monogram bitmap icon. | `Activity.setTaskDescription(...)` in `PlatformActions.android.kt` |
| **App Drawer Launcher Icon** | Automatically switches the installed app drawer icon to the closest hue-matched adaptive crest (**Terracotta**, **Emerald**, **Cobalt**, **Plum**, or **Amber**) without closing the portal task. | 5 `<activity-alias>` entries targeting a separate no-display `LauncherEntryActivity`; the stable `MainActivity` owns the portal task, while `PackageManager.setComponentEnabledSetting` switches the drawer icon. |
| **Pinned Home Screen App Icon** | Places a real Home Screen shortcut using a dynamically rendered adaptive icon (exact `primary_color` + `short_name` monogram) and the **exact arbitrary `institution.name`** as its label. | `ShortcutManager.requestPinShortcut(...)` |
| **Home Screen Glance Widget** | Header dynamically displays `<INSTITUTION NAME> · UP NEXT` or `<INSTITUTION NAME> · TEACHING` and refreshes on default server changes. | `KoAkademyWidget.kt` + `KoAkademyWidgetReceiver` |

> **Important Android OS Rule on App-Drawer Labels:** Android reads the primary app drawer label (`android:label`) from the compiled APK manifest resource table at install time; no third-party app can synthesize an arbitrary server string onto its compiled `<activity-alias>` label at runtime. That is why Tier 1 uses `TaskDescription` + `ShortcutManager.requestPinShortcut` for **arbitrary runtime names**, while Tier 2 (`brand.properties`) compiles an institution's exact name into the APK manifest for its own store listing.

---

## 4. Tier 2 Walkthrough: White-Label Builds & Merge-Free Updates

Use Tier 2 when an institution wants its **own package ID**, **permanent compiled app-drawer name**, **custom icon artwork**, and a **locked server URL** — without forking `:sharedLogic` or `:sharedUI`.

### 4.1 Create `school-brand.properties`

Place this file outside core source directories (for example in a separate CI config repo or `brands/stjude.properties`):

```properties
brand.applicationId=ph.edu.stjude.portal
brand.appName=St. Jude Portal
brand.shortCode=SJC
brand.lockedServerUrl=https://portal.stjude.edu.ph
brand.defaultPrimaryHex=#1B6B4A
brand.supportEmail=registrar@stjude.edu.ph
brand.supportPhone=+63284440100
```

Property reference (`androidApp/build.gradle.kts`):

- `brand.applicationId`: Unique Android `applicationId` so the school's app installs cleanly alongside official KoAkademy builds.
- `brand.appName`: Compiled `android:label` (`${brandAppName}`) shown under the app icon in the launcher and Play Store.
- `brand.shortCode`: 1–3 character fallback monogram before the first sync.
- `brand.lockedServerUrl`: When non-blank, locks the binary to this server URL and hides server-switching controls (`WhiteLabelBrand.isLocked`).
- `brand.defaultPrimaryHex`: Initial Material 3 seed hex before the server response overrides or confirms it.
- `brand.supportEmail` / `brand.supportPhone`: Initial registrar contact details.

### 4.2 Custom Launcher Artwork (Optional)

To replace the default academic crest foreground/backgrounds for a Tier 2 build:
- Override `androidApp/src/main/res/drawable/ic_koakademy_launcher_fg.xml` and `ic_launcher_bg_*.xml` (or supply a custom `res` overlay in a CI build step) without modifying Kotlin files in `:sharedLogic` or `:sharedUI`.
- Because `androidApp/src/main/AndroidManifest.xml` declares launcher aliases with explicit class names (`com.example.myapplication.LauncherTerracotta`, etc.) targeting `.LauncherEntryActivity`, which forwards to `.MainActivity` in its own task, Gradle builds cleanly for any custom `applicationId`.

### 4.3 Build Signed White-Label APKs / App Bundles

Pass `-PbrandFile=...` to Gradle from any release tag:

```powershell
# Universal APK (sideloading / MDM / GitHub Releases — `direct` flavor with in-app self-updater)
./gradlew :androidApp:assembleDirectRelease -PbrandFile=path/to/school-brand.properties

# Android App Bundle (Google Play Console — `play` flavor; omits REQUEST_INSTALL_PACKAGES & sideloading)
./gradlew :androidApp:bundlePlayRelease -PbrandFile=path/to/school-brand.properties
```

### 4.4 Automated Upstream Updates (GitHub Actions Example)

For deeper architectural details on school directories, capability manifests, staged push delivery (`JobScheduler` + `ntfy` + encrypted relay), Passkeys `assetlinks.json`, and Laravel companion files, see:
- [`docs/SELF_HOSTED_ARCHITECTURE.md`](./SELF_HOSTED_ARCHITECTURE.md)
- [`docs/laravel-companion/`](./laravel-companion/) (drop-in controllers, routes, and QR Blade partial)
- [`docs/white-label-template/`](./white-label-template/) (starter Tier 2 repository config)
- [`.github/workflows/build-branded.yml`](../.github/workflows/build-branded.yml) (reusable GitHub Actions release workflow)

Institutions never edit app source code. When you tag a new KoAkademy Mobile release (e.g. `v1.4.0`), their 5-file config repo references the upstream reusable workflow directly:

```yaml
name: Release School Branded App
on:
  workflow_dispatch:
jobs:
  android:
    uses: koamishin/koakademy-mobile/.github/workflows/build-branded.yml@main
    with:
      brand_file: school-brand.properties
      upstream_ref: v1.4.0
      build_format: both
    secrets:
      KEYSTORE_BASE64: ${{ secrets.ANDROID_KEYSTORE_BASE64 }}
      KEYSTORE_PASSWORD: ${{ secrets.ANDROID_KEYSTORE_PASSWORD }}
      KEY_ALIAS: ${{ secrets.ANDROID_KEY_ALIAS }}
      KEY_PASSWORD: ${{ secrets.ANDROID_KEY_PASSWORD }}
```

---

## 5. Compatibility & Release Checklist

1. **Bump `CURRENT_MOBILE_VERSION`** in `InstitutionConfig.kt` and `versionCode`/`versionName` before cutting a release tag.
2. **Respect `api_version` & `min_mobile_version`:** Self-hosted servers only raise `min_mobile_version` when introducing breaking API changes.
3. **Run verification before tagging:**
   ```powershell
   ./gradlew :sharedLogic:testAndroidHostTest :sharedUI:testAndroidHostTest :androidApp:assembleDirectDebug :androidApp:assemblePlayDebug
   ```
4. **Verify Tier 2 manifest & BuildConfig:** Confirm `./gradlew :androidApp:assemblePlayDebug -PbrandFile=path/to/school-brand.properties` succeeds with the target `applicationId` (never `com.example.*`), `${brandAppName}`, and no `REQUEST_INSTALL_PACKAGES` permission in the merged `play` manifest.


---

## 6. White-Label Firebase Cloud Messaging (FCM) & Automatic Class Reminders

KoAkademy Mobile supports **realtime background push notifications via Firebase Cloud Messaging (FCM HTTP v1)** alongside **on-device weekly class reminders** (7:00 AM "Classes Today" briefing + 15-minute pre-class countdowns) and **Pusher realtime in-app alerts**.

### 6.1 Android White-Label Setup (`brand.properties`)

1. In [Firebase Console](https://console.firebase.google.com/), open your Firebase project → **Project Settings** → **Your apps** → **Add app (Android)**.
2. Set **Android package name** to the **exact** `brand.applicationId` from your white-label `brand.properties` (e.g., `ph.edu.mycampus.portal`).
3. Download `google-services.json` — **keep it out of public git repos** (`androidApp/google-services.json` is gitignored):
   - **Recommended for GitHub Actions (public or private white-label repos):**
     1. In your white-label repo → **Settings → Secrets and variables → Actions → New repository secret**.
     2. Name: **`GOOGLE_SERVICES_JSON`**, Value: paste the full contents of `google-services.json` (raw JSON or base64 both work).
     3. Forward `GOOGLE_SERVICES_JSON: ${{ secrets.GOOGLE_SERVICES_JSON }}` in `.github/workflows/release.yml`. `sync-release.yml` / `build-branded.yml` automatically validates that `package_name` matches `brand.applicationId` and injects it at build time.
   - **For local builds:** Save `google-services.json` outside git and point to it in `brand.properties`:
     ```properties
     brand.applicationId=ph.edu.mycampus.portal
     brand.googleServicesJson=google-services.json
     ```
     *(Or pass `-PbrandGoogleServicesJson=path/to/google-services.json`, or set `brand.firebaseAppId`, `brand.firebaseApiKey`, `brand.firebaseProjectId`, and `brand.firebaseSenderId` inline in `brand.properties`.)*
4. Build normally:
   ```bash
   ./gradlew :androidApp:assembleDirectRelease -PbrandFile=mycampus/brand.properties
   ```
   Gradle automatically copies your white-label `google-services.json` into `androidApp/` and activates the `com.google.gms.google-services` plugin only for builds that provide it.

### 6.2 KoAkademy Laravel Server Setup (`.env` + Scheduler)

1. In Firebase Console → **Project Settings** → **Service accounts** → **Generate new private key** (downloads a `.json` file).
2. Store that JSON file outside your web root (e.g., `storage/app/private/firebase-service-account.json`) or base64-encode it for Docker/PaaS secrets.
3. Add to your server's `.env`:
   ```env
   FCM_ENABLED=true
   FCM_PROJECT_ID=your-firebase-project-id
   FCM_SERVICE_ACCOUNT_PATH=/absolute/path/to/storage/app/private/firebase-service-account.json
   # Or for Docker/PaaS without mounting a file:
   # FCM_SERVICE_ACCOUNT_JSON=<raw-or-base64-service-account-json>

   # Optional tuning for automatic student class reminders:
   MOBILE_CLASS_REMINDER_MORNING_HOUR=7
   MOBILE_CLASS_REMINDER_LEAD_MINUTES=15
   ```
4. Run migrations (`php artisan migrate`) and ensure Laravel's scheduler cron is running (`* * * * * php artisan schedule:run`). `students:send-class-reminders` runs every 5 minutes automatically.

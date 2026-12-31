# KoAkademy Mobile

First-party mobile companion for **[KoAkademy](https://github.com/yukazakiri/koakademy)** — the open-source self-hosted academic management platform for enrollment, schedules, grading, attendance, and finance. Built with Kotlin Multiplatform and **Material 3 Expressive** targeting Android (`minSdk` 30) and iOS.

[Download for Android](https://github.com/koamishin/koakademy-mobile/releases/latest) · [Project website](https://koakademy.koamishin.com/) · [Server](https://github.com/yukazakiri/koakademy) · [Windows desktop](https://github.com/koamishin/koakademy-desktop) · [Report an issue](https://github.com/koamishin/koakademy-mobile/issues)

## Try it without a school account

1. Download the official `KoAkademy-<version>.apk` from [GitHub Releases](https://github.com/koamishin/koakademy-mobile/releases/latest) on Android 11 or newer.
2. Open the app and choose **Continue with built-in preview campus**.
3. Use a [preview student or faculty account](#preview-demo-accounts-when-not-connected-to-a-live-server) to explore schedules, grades, tuition information and classes using fictional campus data.

<div align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Student home in the built-in preview campus" width="205" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Student schedule in the built-in preview campus" width="205" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Faculty home in the built-in preview campus" width="205" />
</div>

*Actual Android screenshots with synthetic data. The normal Android APK is available on GitHub; inclusion in the main F-Droid repository has not been approved.*

For a real institution, connect only to the compatible KoAkademy server provided by your school. Schools evaluating the beta should start with isolated, fictional data.

---

## Features at a Glance

- **Role-Aware Student & Faculty Portals** — Dynamic **Kinetic Campus** student home (term horizon ruler, next-class pass, standing gauge, tuition ring, timeline with breaks) and **Teaching Desk** faculty home (roll call CTA, triage tiles, grading queue, roster search, CSV attendance export, inbox reply sheet).
- **Native Android Experiences** — Digital Campus ID pass with Code-128 barcode & scanner brightness boost, Privacy Gate (`BiometricPrompt` + device screen-lock fallback + `FLAG_SECURE`), Google Calendar / `.ics` export, A4 `PdfDocument` grade slips & receipts, Jetpack Glance Home Screen widget, 1-tap `mailto:`/`tel:` shortcuts, and `AlarmManager` class/due reminders.
- **Self-Hosted Multi-Institution Architecture (Two-Tier Model)** — Connect directly via QR code (`koakademy://connect?server=...`), verified HTTPS App Link (`/mobile/connect`), or portal URL (no public school directory search needed), with live logo & color sync, runtime capability gating (`KoCapabilities`), Stage 1/2 Play-Services-free background sync & `ntfy` push, and zero-fork Tier 2 white-label builds.

---

## How to Use the App (Students & Faculty)

### 1. Connecting to Your Institution
1. Launch KoAkademy Mobile. After onboarding, tap the **QR** button (or paste a `koakademy://connect?server=...` / `https://portal.myschool.edu/mobile/connect` link from your web portal) or type your school's KoAkademy URL and tap **Connect & continue**.
   - Developers testing a local backend on an Android emulator can tap **Local Laravel Dev (`10.0.2.2:8000`)**.
   - Without a server, tap **Continue with built-in preview campus**.
2. To switch servers later or set one as default: open **Login → Server** or **Profile → Institution server → Switch**.
3. Keep **Set as default & update app icon** turned **ON**. When saved as default:
   - Your school's **name, support contacts, logo crest PNG, and Material 3 color palette** update live across the app.
   - Android **Recents** displays your school's exact name and monogram/crest icon (`TaskDescription`).
   - Your **app drawer icon** automatically switches to the closest hue-matched adaptive icon (`Terracotta`, `Emerald`, `Cobalt`, `Plum`, or `Amber`).
   - Your **Glance Home Screen widget** updates its header and crest icon.
   - Tap **Pin "<School Name>" to Home** on the top card to place a dedicated Home Screen shortcut with your school's exact name and logo crest.

### 2. Notifications, Self-Hosted Push & Security
- **Class & Due Reminders:** Toggle reminders under **Profile → Notifications** and use **Send test reminder** to grant Android notification permission and verify delivery.
- **Self-Hosted Push & Sync:** Open **Profile → Notifications → Self-hosted push & sync** to turn on **30-minute `JobScheduler` background polling** (Stage 1, works with zero Google Play dependency) and optionally point **Stage 2** to your institution's self-hosted **`ntfy`** server + personal topic URL.
- **Privacy Lock:** Toggle **Profile → Security → Biometric & device lock** to protect Grades, Finance, and Faculty Grading behind fingerprint/face unlock or your device's built-in PIN/pattern (`FLAG_SECURE` also hides balances and grades in Recents).

### Preview Demo Accounts (When Not Connected to a Live Server)
| Role | Account ID | Password | Portal Highlights |
| --- | --- | --- | --- |
| Student | `2024-00123` (Ada Santos) | `preview1234` | Schedule, What-If GWA simulator, Tuition installment split |
| Faculty | `F-2019-004` (Marisol Cruz) | `preview1234` | Live roll call, CSV export, Grading queue, Inbox replies |

---

## Institutional Setup Guide (Self-Hosted Admins)

KoAkademy supports a **Two-Tier Distribution Model** so every campus gets automatic upstream app updates while customizing branding and backend features.

### Option A — Tier 1: Use the Official KoAkademy App (Recommended)
Schools self-hosting [KoAkademy Server](https://github.com/yukazakiri/koakademy) **do not fork mobile code or manage app-store accounts**:

1. **Public Bootstrap Endpoint (`/api/v1/public/mobile-config`):**
   - Copy [`docs/laravel-companion/PublicMobileConfigController.php`](./docs/laravel-companion/PublicMobileConfigController.php) into your Laravel app and register the route from [`docs/laravel-companion/mobile-routes.php`](./docs/laravel-companion/mobile-routes.php).
   - Return your `institution` metadata (`name`, `short_name`, `logo_url`, `primary_color`, `support_email`, `support_phone`, `currency`), `min_mobile_version`, and active `capabilities` array (`auth.sanctum`, `auth.passkeys`, `auth.email_otp`, `student.schedule`, `student.grades`, `student.finance`, `faculty.attendance`, `faculty.grading`, `module.announcements`, etc.).
   - *Backward compatibility:* Older KoAkademy deployments that only expose `/api/v1/public/settings` work automatically—KoAkademy Mobile falls back cleanly, auto-discovers the campus logo from `<link rel="apple-touch-icon">` / `<link rel="icon">` / `og:image`, and extracts a dominant brand seed color from the crest if `theme_color` is null.
2. **One-Scan Connect QR Code:**
   - Include [`docs/laravel-companion/mobile-connect-qr.blade.php`](./docs/laravel-companion/mobile-connect-qr.blade.php) in your Admin Settings or portal header (uses KoAkademy's existing `endroid/qr-code` package) encoding `koakademy://connect?server=https://portal.myschool.edu.ph`.
3. **Passkeys & Android App Links (`/.well-known/assetlinks.json`):**
   - Copy [`docs/laravel-companion/AssetLinksController.php`](./docs/laravel-companion/AssetLinksController.php) and register `GET /.well-known/assetlinks.json` + `GET /mobile/connect` so `marcelweidum/filament-passkeys` WebAuthn credentials and HTTPS App Links verify automatically on your school's domain.
4. **Push Notifications (Zero Central Relay Required):**
   - Works out of the box with **Stage 1** (`AlarmManager` + `JobScheduler` polling) or **Stage 2** by pointing students to your own Docker `ntfy` instance. See [`docs/SELF_HOSTED_ARCHITECTURE.md`](./docs/SELF_HOSTED_ARCHITECTURE.md) for the Stage 3 encrypted relay specification.

### Option B — Tier 2: Custom White-Label App (Zero-Fork Overlay CI)
Institutions that want their **own Google Play package ID, permanent app drawer label, custom icon artwork, and locked server URL** never fork `:sharedLogic` or `:sharedUI`:

1. Create your school's config repo by forking or clicking **Use this template** on **[koamishin/koakademy-mobile-whitelabel](https://github.com/koamishin/koakademy-mobile-whitelabel)** (matching [`docs/white-label-template/`](./docs/white-label-template/)).
2. Configure your institution via **GitHub Actions Secrets** (so you do not need to hardcode school metadata in a public fork; CI layers `school-brand.properties` -> `BRAND_PROPERTIES` -> individual `BRAND_*` secrets -> manual workflow inputs):
   - Individual secrets: `BRAND_APPLICATION_ID`, `BRAND_APP_NAME`, `BRAND_SHORT_CODE`, `BRAND_LOCKED_SERVER_URL`, `BRAND_PRIMARY_HEX`, optional `BRAND_SUPPORT_EMAIL`, `BRAND_SUPPORT_PHONE`, `BRAND_VERSION_CODE`, `BRAND_VERSION_NAME`, `BRAND_APP_LINK_HOST` — **or** one multiline `BRAND_PROPERTIES` secret in `.properties` format.
   - Android signing keystore secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.
   - Set `MOBILE_WHITE_LABEL_PACKAGE` / `MOBILE_WHITE_LABEL_SHA256` in your KoAkademy `.env` for Passkeys.
   - Optionally place custom app icons/colors in `res-overlay/` and keep defaults or overrides in `school-brand.properties`.
3. Build locally at any time with:
   ```powershell
   # Direct APK (GitHub Releases / MDM — includes in-app self-updater)
   ./gradlew :androidApp:assembleDirectRelease -PbrandFile=path/to/school-brand.properties
   # Google Play App Bundle (`play` flavor — strips REQUEST_INSTALL_PACKAGES & sideloading)
   ./gradlew :androidApp:bundlePlayRelease -PbrandFile=path/to/school-brand.properties
   ```
4. Automatic & manual upstream updates:
   - Templates created from `koamishin/koakademy-mobile-whitelabel` include a built-in sync check (`schedule` every 6 hours + `repository_dispatch` `upstream-release`) that detects new upstream releases (e.g. `v0.1`, `v1.4.0`), builds your branded direct APK (`<slug>-<ver>.apk`) + Google Play AAB (`<slug>-<ver>-play.aab`) against that release tag with **zero merge conflicts**, and publishes a matching GitHub Release automatically.
   - Or run **Actions → Release School Branded App → Run workflow** anytime with a custom `upstream_ref`.

### Distribution Flavors (`direct` vs `play`) & In-App Auto-Update
Android builds split cleanly into two Gradle `distribution` flavors for both Tier 1 (`com.koamishin.koakademy`) and Tier 2 white-label apps:
- **`play` flavor (`*-play.aab`):** Built for **Google Play Console**. Omits `android.permission.REQUEST_INSTALL_PACKAGES` and disables in-app APK sideloading (`ENABLE_IN_APP_SELF_UPDATE = false`) to comply with Google Play policy, while still displaying GitHub release changelogs in **Settings → About**.
- **`direct` flavor (`*.apk`):** Built for **GitHub Releases / MDM sideloading**. Includes `REQUEST_INSTALL_PACKAGES` and checks the latest GitHub Release of its **own** update source on launch, downloads the APK with progress, and launches the system installer:
  - **Tier 1 (generic app):** `koamishin/koakademy-mobile` (`com.koamishin.koakademy`).
  - **Tier 2 (white-label):** the school's own repository. CI sets `brand.updateRepo` to the building repo (`GITHUB_REPOSITORY`) automatically; override it with `brand.updateRepo=owner/repo` in `school-brand.properties` / `BRAND_PROPERTIES`.
  - The repo's releases must be public and include an `.apk` asset (the sync workflow already publishes one). Downloads are only accepted if the APK's package name matches the installed app, and users must allow *Install unknown apps* for the app once.
  - A newer release is detected by comparing the release tag (e.g. `v0.2`) with the installed `versionName`; users can choose *Later* or *Skip this version*.

---

## Development, Architecture & Further Docs

- **Detailed Guides:**
  - [`docs/DISTRIBUTION.md`](./docs/DISTRIBUTION.md) — Tier 1 vs. Tier 2 walkthrough, Gradle properties, Android launcher alias & shortcut behavior, and CI/Play release checklist.
  - [`docs/SELF_HOSTED_ARCHITECTURE.md`](./docs/SELF_HOSTED_ARCHITECTURE.md) — Deep dive into QR/App Links, runtime capability gating, staged push (`JobScheduler` / `ntfy` / encrypted relay), and `assetlinks.json`.
  - [`DESIGN.md`](./DESIGN.md) — Material 3 Expressive type, shape, palette, and component specifications.
  - [`docs/laravel-companion/`](./docs/laravel-companion/) — Drop-in Laravel controllers, routes, and Blade QR view.
- **Repository Layout:**
  - [`sharedLogic/`](./sharedLogic/src/commonMain/kotlin) — Pure KMP preferences, portal models, institutional bootstrap parser, capability flags, and `PushDeliveryConfig`.
  - [`sharedUI/`](./sharedUI/src/commonMain/kotlin) — Compose Multiplatform Material 3 Expressive screens, themes, and Android/platform bridges (`PlatformActions`, `InstitutionIconStore`, `KoAkademySyncJobService`).
  - [`androidApp/`](./androidApp/src) — Android entry point, adaptive launcher icon aliases, `-PbrandFile` / `-PbrandResDir` Gradle overlay, and Jetpack Glance widget.
  - [`iosApp/`](./iosApp/iosApp) — iOS Xcode host application.
- **Local Development Commands:**
  - Android unit tests: `./gradlew :sharedLogic:testAndroidHostTest :sharedUI:testAndroidHostTest`
  - Android debug build / install: `./gradlew :androidApp:installDirectDebug` (or `:androidApp:installPlayDebug`)
  - Connect emulator to local KoAkademy Laravel server (`php artisan serve --host=0.0.0.0 --port=8000`): use `http://10.0.2.2:8000`.
  - iOS build/tests: open [`iosApp/`](./iosApp) in Xcode or run `./gradlew :sharedLogic:iosSimulatorArm64Test` on macOS.

## License

KoAkademy Mobile source code is licensed under the [GNU Affero General Public License, version 3 or later (AGPL-3.0-or-later)](LICENSE). Third-party dependencies and bundled fonts retain their respective licenses; see [FONT-LICENSES.md](FONT-LICENSES.md).

## F-Droid distribution

The free-software Android build uses the same multi-institution package ID, `com.koamishin.koakademy`, and supports the standard student/faculty workflows. Use:
```sh
./gradlew -Pfdroid=true :androidApp:assembleFdroidRelease
```
It omits the proprietary Google services SDKs and the direct APK self-updater. See [F-Droid build and submission notes](docs/FDROID.md) for requirements, differences, signing and verification. Inclusion in F-Droid is not yet confirmed.

# KoAkademy Mobile — Self-Hosted Architecture Guide

Self-hosted open-source mobile apps face **four structural problems** that centralized SaaS apps do not. This document explains how **KoAkademy Mobile** solves each one end to end, alongside the backend companion files in [`docs/laravel-companion/`](./laravel-companion/).

---

## 1. Zero-Friction School Connection (No Typing URLs)

### How it works
1. **First-Launch "Find your school" Screen (`FindSchoolScreen.kt`):** Immediately after onboarding on unlocked Tier 1 builds, students and faculty can:
   - Search institutions by name, short code, city, or domain via an opt-in remote directory (`docs/directory.json`, defaulting to `DEFAULT_DIRECTORY_URL`, with offline fallback to `BundledSchoolDirectory`).
   - Tap the QR button (`openQrConnect`) to launch an external QR scanner or read a copied `koakademy://connect?server=...` / `https://portal.school.edu/mobile/connect` link straight from the clipboard.
   - Enter any URL or paste a full `koakademy://connect?...` string — `normalizeServerUrl()` automatically unwraps it.
2. **QR Generation in KoAkademy Web (`endroid/qr-code`):**
   - Drop [`docs/laravel-companion/mobile-connect-qr.blade.php`](./laravel-companion/mobile-connect-qr.blade.php) into Admin Settings and Student/Faculty web headers.
   - Scanning or tapping the encoded URI opens `ServerConnectSheet`, probes `/api/v1/public/mobile-config` (falling back to `/api/v1/public/settings`), auto-discovers the school crest PNG (`icon_url`, `<link rel="apple-touch-icon">`, `<link rel="icon">`, or `og:image`), extracts a dominant brand color if `theme_color` is omitted, updates Recents + drawer icon variant + home widget, and lands straight on Login.

### Adding a Campus to the Opt-In Directory
Submit a PR adding an entry to [`docs/directory.json`](./directory.json):
```json
{
  "name": "St. Jude College",
  "short_name": "SJC",
  "server_url": "https://portal.stjude.edu.ph",
  "location": "Manila, PH",
  "primary_color": "#1B6B4A",
  "icon_url": "https://portal.stjude.edu.ph/storage/logo.png"
}
```

---

## 2. Version Skew & Runtime Capability Manifest

Because self-hosted servers upgrade on their own schedules while mobile clients auto-update via app stores, KoAkademy servers advertise their active module flags at `GET /api/v1/public/mobile-config` (implemented in [`docs/laravel-companion/PublicMobileConfigController.php`](./laravel-companion/PublicMobileConfigController.php)):

```json
{
  "api_version": 1,
  "server_version": "1.3.0",
  "min_mobile_version": "1.0.0",
  "institution": {
    "name": "St. Jude College",
    "short_name": "SJC",
    "logo_url": "https://portal.sjc.edu.ph/storage/logo.png",
    "primary_color": "#9C4128",
    "support_email": "registrar@sjc.edu.ph",
    "support_phone": "+63285550142"
  },
  "capabilities": [
    "auth.sanctum",
    "auth.email_otp",
    "auth.passkeys",
    "student.schedule",
    "student.grades",
    "student.finance",
    "faculty.attendance",
    "faculty.grading",
    "module.announcements"
  ]
}
```

### How the App Handles Skew
- **Minimum app version guard:** `isMobileVersionCompatible(CURRENT_MOBILE_VERSION, minMobileVersion)` stops outdated mobile apps cleanly if a campus introduces a breaking server change.
- **UI & Navigation Gating (`KoCapabilities` + `InstitutionBrandConfig.supports(...)`):**
  - `tabsFor(role, institution)` in `PortalScreen.kt` omits tabs (`Schedule`, `Grades`, `Finance`, `Grading`) if the connected server does not advertise those capabilities.
  - `StudentHomeScreen` and `FacultyHomeScreen` conditionally hide GWA standing, Tuition balance, Roll Call CTA, Pending Grading cards, and Notices when disabled on the server.
  - `LoginScreen` surfaces `Passkeys` / `Email OTP` badges only when supported.
  - Older servers missing `/api/v1/public/mobile-config` automatically fall back to `/api/v1/public/settings`, synthesizing capabilities from existing flags (`library_module_enabled`, `enable_clearance_check`, `online_enrollment_enabled`).

---

## 3. Staged Push Notifications (Zero Vendor Lock-In)

Push provider credentials (FCM / APNs) belong to the compiled `applicationId`, not each self-hosted Laravel database. KoAkademy Mobile supports three progressive stages configured in **Profile → Notifications → Self-hosted push & sync**:

| Stage | Infrastructure Needed | How It Works | Store Compatibility |
|---|---|---|---|
| **Stage 1 · Local & Background Polling** *(Implemented)* | None | `AlarmManager` 15-min class/due reminders + `KoAkademySyncJobService` (`JobScheduler` every 30 min, zero Google Play Services). | Google Play, direct APK, F-Droid |
| **Stage 2 · Self-Hosted `ntfy` / UnifiedPush** *(Implemented)* | School's own `ntfy` container | `KoAkademySyncJobService` & **Test ntfy** poll `<ntfy_url>/<topic>/json?poll=1&since=30m` and deliver instant academic alerts to `CHANNEL_ACADEMIC`. | Google Play, direct APK, F-Droid |
| **Stage 3 · Stateless Encrypted Relay** *(Planned)* | Shared `push.koakademy.org` relay holding official FCM/APNs keys | Laravel encrypts notification payloads with the student device's public key and posts an opaque ciphertext blob to the relay; relay forwards over FCM/APNs without ever seeing grades, balances, or names. | Official Play Store / App Store builds |

---

## 4. Google Passkeys & Android App Links on Self-Hosted Domains

Since KoAkademy uses `marcelweidum/filament-passkeys`, both WebAuthn Passkeys and verified Android App Links (`https://portal.school.edu/mobile/connect`) require the institution's domain to serve `/.well-known/assetlinks.json`.

### Built-In Laravel Endpoint
Drop [`docs/laravel-companion/AssetLinksController.php`](./laravel-companion/AssetLinksController.php) and [`docs/laravel-companion/mobile-routes.php`](./laravel-companion/mobile-routes.php) into KoAkademy:
- Serves `/.well-known/assetlinks.json` for official Tier 1 package `com.example.myapplication` (`KOAKADEMY_OFFICIAL_ANDROID_SHA256`).
- Automatically appends a school's Tier 2 white-label package (`MOBILE_WHITE_LABEL_PACKAGE`, `MOBILE_WHITE_LABEL_SHA256` from `.env`).
- Android manifest (`androidApp/src/main/AndroidManifest.xml`) pre-registers `<intent-filter android:autoVerify="true">` for `https://${brandAppLinkHost}/mobile/connect`, automatically derived from `brand.lockedServerUrl` on Tier 2 builds.

---

## 5. Reusable White-Label GitHub Actions Workflow (Tier 2)

Instead of forking application source code, Tier 2 institutions keep a 3-file config repo (template in [`docs/white-label-template/`](./white-label-template/)) calling:

```yaml
uses: koamishin/koakademy-mobile/.github/workflows/build-branded.yml@main
```

Full workflow definition: [`.github/workflows/build-branded.yml`](../.github/workflows/build-branded.yml). Bumping `upstream_ref` in a single YAML file rebuilds signed APKs and Play Store AABs cleanly with zero merge conflicts. *(Note: macOS iOS `.ipa` runner support can be added alongside `build-android` in the same reusable workflow using an `macos-latest` Xcode job.)*

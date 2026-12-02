# White-Label Institution Template (Tier 2)

Use the turnkey GitHub Template repository **[koamishin/koakademy-mobile-whitelabel](https://github.com/koamishin/koakademy-mobile-whitelabel)** (click **Use this template**) or copy these starter files into your own tiny config repo — **you never fork KoAkademy Mobile**:

```text
my-school-mobile-config/
├── .github/workflows/release.yml   <- copy release-mobile.yml here
├── school-brand.properties         <- edit your school name, package ID, server URL & color
└── res-overlay/                    <- optional custom ic_koakademy_launcher_fg.xml / mipmaps
```

---

## 1. Set Up a Persistent Signing Keystore (Required for In-App Updates)

Android only allows an app to update in place (including via KoAkademy Mobile's built-in auto-updater) when every release APK/AAB is signed with the **same signing certificate**.

If you skip this step, GitHub Actions falls back to a random throwaway key on every run and Android will reject updates with **"App not installed as package conflicts with an existing package."**

### Option A — One-command setup (macOS / Linux / Git Bash)

Requires `keytool` (JDK 17+) and the [GitHub CLI (`gh`)](https://cli.github.com/) signed in with access to your school's repo:

```bash
curl -fsSL https://raw.githubusercontent.com/koamishin/koakademy-mobile/main/scripts/ci/bootstrap_keystore.sh \
  | bash -s -- your-org/your-school-mobile
```

This generates a 2048-bit PKCS12 keystore, uploads all four GitHub Actions Secrets to your repository, deletes the temporary file, and prints your **SHA-256 certificate fingerprint**.

### Option B — Manual setup (GitHub Web UI)

1. Generate a persistent keystore locally (**never commit `release.jks` to Git**):

   ```bash
   keytool -genkeypair -keystore release.jks -storetype PKCS12 \
     -alias school-release -keyalg RSA -keysize 2048 -validity 10000 \
     -dname "CN=Your School Mobile, O=Your School"
   ```

2. Base64-encode it on a single line:
   - **macOS / Linux:** `base64 -w 0 release.jks` (or `base64 < release.jks | tr -d '\n'`)
   - **Windows PowerShell:** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.jks")) | Set-Clipboard`

3. In your school's GitHub repo, open **Settings → Secrets and variables → Actions → New repository secret** and add:

   | Secret name | Value |
   |---|---|
   | `ANDROID_KEYSTORE_BASE64` | Single-line base64 output of `release.jks` |
   | `ANDROID_KEYSTORE_PASSWORD` | Store password you chose in step 1 |
   | `ANDROID_KEY_ALIAS` | Alias you chose (e.g. `school-release`) |
   | `ANDROID_KEY_PASSWORD` | Key password (same as store password for PKCS12) |

4. Store a backup copy of `release.jks` and its passwords in your institution's password manager.

> **Upgrading from an earlier throwaway-signed build?**
> If you previously installed an APK built before adding these secrets, uninstall it **once** and install the first release built after adding the secrets. Every update after that will install in place seamlessly.

---

## 2. Enable Passkeys & HTTPS App Links (`assetlinks.json`)

Every CI build prints your signing certificate fingerprint in the **Prepare signing keystore** step:

```text
Signing certificate SHA-256: AA:BB:CC:...
```

Add these two lines to your KoAkademy Laravel server's `.env` so Passkeys, Magic Links, and Social OAuth callbacks verify your school's app automatically:

```dotenv
MOBILE_WHITE_LABEL_PACKAGE=edu.yourschool.koakademy
MOBILE_WHITE_LABEL_SHA256=AA:BB:CC:...
```

---

## 3. Releasing & Automatic Upstream Sync

- **Automatic sync:** `release.yml` calls `koamishin/koakademy-mobile/.github/workflows/sync-release.yml@main` every 6 hours (and immediately if `WHITELABEL_DISPATCH_TOKEN` is configured). Whenever a new KoAkademy Mobile release ships, your repo automatically builds a freshly signed direct APK (`<slug>-<ver>.apk`) and Google Play App Bundle (`<slug>-<ver>-play.aab`) and publishes a matching GitHub Release.
- **Google Play upload (`-play.aab`):** Always upload the **`*-play.aab`** bundle to Google Play Console. It is built from the `play` product flavor, which strips `REQUEST_INSTALL_PACKAGES` and disables in-app APK sideloading to comply with Google Play policy, while keeping Play Store updates managed by Google Play. Ensure your `brand.applicationId` is your institution's real reverse-DNS ID (CI rejects `com.example.*`). If you enroll in **Play App Signing**, also add the Play App Signing SHA-256 certificate fingerprint (comma-separated alongside your upload key SHA-256) to `MOBILE_WHITE_LABEL_SHA256` on your KoAkademy server.
- **Manual rebuild:** Go to **Actions → Release School Branded App → Run workflow**, pick `upstream_ref` (e.g. `latest` or `v0.1.4`), check `publish_release: true` (and `force_rebuild: true` if replacing an existing release's assets), and click **Run workflow**.
- **In-app auto-updates (direct APK flavor):** Because `build-branded.yml` sets `brand.updateRepo` to your school's own GitHub repository, direct-sideloaded `.apk` builds automatically check your repo's Releases and prompt students/faculty to update in place. Play Store `.aab` builds disable sideloading and still show release notes in **Settings → About**.

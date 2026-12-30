# F-Droid distribution

KoAkademy Mobile can connect to a compatible, self-hosted institution without a central account or Google Play Services. The F-Droid variant is a packaging target; inclusion in the main F-Droid repository has not yet been approved.

## Build from source

Use the committed Gradle wrapper, an OpenJDK 17 (or compatible) toolchain, and the Android SDK version pinned in `gradle/libs.versions.toml`. Install the SDK/platform and its build tools. No Android keystore, Firebase project, API key or brand secrets are required for the unsigned build:

```sh
./gradlew -Pfdroid=true :sharedLogic:testAndroidHostTest :sharedUI:testAndroidHostTest :androidApp:assembleFdroidRelease
```

The unsigned APK is in `androidApp/build/outputs/apk/fdroid/release/`.
Use `assembleFdroidDebug` for local device testing. The `fdroid` property selects the free-software Android sources in both the app and KMP library; it makes only the `fdroid` distribution available in that invocation, preventing accidentally building a Play/direct variant against the wrong library. Without it the existing `direct` and `play` variants work as before.

## What's different

| Capability | F-Droid |
|---|---|
| Student and faculty portals, manual server selection, school branding, preview campus | Same shared code |
| QR and campus ID barcode scanning | CameraX + free-software ZXing decoder; offline |
| Reminders and notifications | Local reminders; optional self-hosted polling/ntfy; no FCM service or registration token |
| Native passkeys | Android 14+ with a compatible installed credential provider and correct server package/signing-certificate association |
| Sign-in | Password and any server-configured alternate methods; existing external browser OAuth flow where enabled; no native Google ID token SDK. Do not weaken server MFA. |
| Updates | F-Droid handles app updates; no in-app APK installation permission or direct updater |

Native passkey-only accounts need a compatible provider; do not infer that a password fallback can bypass a required second factor. If the device or institution does not support the native ceremony, use the web portal or another institution-approved authentication method. Test authentication and scanning on a real device without GMS before proposing inclusion.

## Verify the candidate

CI builds both standard variants and an unsigned F-Droid release, runs FOSS-specific barcode tests and checks the resolved Android runtime dependencies and resulting APK/manifest. A source-level dependency list alone is not enough: use the official F-Droid scanner and build process on the exact release tag.

```sh
./gradlew -Pfdroid=true :androidApp:dependencies --configuration fdroidReleaseRuntimeClasspath
fdroid lint com.koamishin.koakademy
fdroid scanner com.koamishin.koakademy
fdroid build --test --scan-binary --stop com.koamishin.koakademy
```

Run the last three commands in a checkout of fdroiddata containing the candidate metadata, not this app checkout. F-Droid's environment must support the pinned SDK/Gradle/Kotlin versions. A CI success is not an F-Droid acceptance or proof of reproducibility.

### Android device smoke test and listing screenshots

On 2026-12-30, [the AOSP device smoke workflow](https://github.com/koamishin/koakademy-mobile/actions/runs/52687794733) passed at source revision `a1fc1c5f7e1adb57252d65af1a81b58a7f6f7c5b`. It installed the release F-Droid APK with a disposable test-only signature on Android 15 (API 35), verified the absence of Google Play Services, Google Services Framework and Play Store, and ran with Wi-Fi and mobile data disabled. Both student and faculty preview sign-ins, first-login notification permission, the Terracotta-to-Cobalt launcher icon change, stable portal activity, relaunch without clearing app data, student schedule and grades, and faculty classes navigation passed.

Seven original 1080 × 2400 PNG captures from that run are included in `fastlane/metadata/android/en-US/images/phoneScreenshots/` in listing order: student home, schedule, grades, faculty home, classes, onboarding and campus connection. They contain bundled synthetic preview data, not live institution records. The full eight-screen evidence and test result remain in the workflow artifact. No real school login, biometric passkey ceremony, physical camera or push-delivery test was performed. The F-Droid 2.4.6 scanner separately passed the unsigned APK from [final CI](https://github.com/koamishin/koakademy-mobile/actions/runs/52691737209) (checkout `80d4956a3558b53ae5f5c5089351d40399555d5e`, version 0.5.34/code 534), and the source scanner and metadata lint passed with the recipe cleanup. Independent recipe build and reproducibility remain required.

## Signing and publication

Prefer a reproducible developer-signed release. The package is `com.koamishin.koakademy`; the developer signing key must be the **generic KoAkademy** release key, not any school's white-label key. Never export a private key into fdroiddata. F-Droid can verify reproducible upstream APKs and apply their existing signature; otherwise F-Droid signs with its own key. A different signing certificate requires a fresh install or a separate app ID and updated server Digital Asset Links; it cannot transparently update an existing APK signed by a different key.

Do not publish a F-Droid APK alongside GitHub direct APKs under an ambiguous name: the direct updater must never select the F-Droid artifact. Establish reproducibility and a precise download URL/name first.

## Metadata handoff

The Fastlane English listing in `fastlane/metadata/android/en-US` includes seven original emulator captures. The [prospective 0.5.35 recipe](../fdroid/metadata/com.koamishin.koakademy.yml) is pinned to the intended `v0.5.35` tag. Until that tag exists, override its `commit` field with the exact candidate commit only in a local test copy, then run metadata lint, the official source scanner and the independent build. Verify the final tag again before proposing the fdroiddata merge request.

The recipe runs `scripts/fdroid/prepare_source.py` in the disposable build checkout to remove the unused Google-only sign-in/ML Kit declarations and the non-allowlisted Maven Central mirror while retaining the free-software build flavor and standard Maven Central. It checks exact expected source blocks and fails if the source changes. The disposable build also uses the build server's installed OpenJDK 21 rather than Gradle's vendor-specific downloadable daemon JDK. Use OpenJDK 21 for an independent build; do not pass `--force` or skip scans. It neither ignores scanner findings nor changes the direct or Play builds.

This is a prospective recipe, not an F-Droid acceptance or published release. Confirm the F-Droid build server can resolve only permitted dependencies; do not skip or suppress scanner findings to make a build pass. If signed reproducible APKs are used, add the verified `Binaries` URL pattern and `AllowedAPKSigningKeys` per the F-Droid documentation before enabling updates. Verify that public-development/real-user eligibility is met and document distribution differences honestly.

References: [Inclusion Policy](https://f-droid.org/docs/Inclusion_Policy/), [Submitting Quick Start](https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide/), [Reproducible Builds](https://f-droid.org/docs/Reproducible_Builds/).

KoAkademy Mobile — a companion app for [KoAkademy](https://github.com/koamishin/koakademy), the
open-source academic management platform for enrollment, academics and finance. This is a Kotlin
Multiplatform project targeting Android and iOS.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/sharedLogic](./sharedLogic/src) is for the code that will be shared between app targets in the project.
  The most important subfolder is [commonMain](./sharedLogic/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/sharedUI](./sharedUI/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./sharedUI/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./sharedUI/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./sharedUI/src/jvmMain/kotlin)
    folder is the appropriate location.

### Design system

The app is built on **Material 3 Expressive**, not stock Material 3: Material components and colour
roles underneath, with the expressive update's shape language, emphasis and spring motion on top.
[DESIGN.md](./DESIGN.md) records the direction, references and component map.

- **Type** — two bundled Open Font License families. *Bricolage Grotesque* sets display styles,
  headlines, titles and every key figure; *Plus Jakarta Sans* sets body copy, labels and controls. The
  scale is custom (64sp display through 11sp labels) with tight tracking on display sizes.
- **Shape** — a continuous-corner squircle for icons, avatars and the brand mark, an arch for
  onboarding panels, a notched shape for the grading hero, and a 10–36dp corner scale. Selected chips
  morph between rounded and pill; the navigation dock's selection is a filled pill.
- **Colour** — five seeds (*KoAkademy* terracotta by default, *Material*, *Ocean*, *Forest*, *Sunset*),
  each rendered into the full Material role set in light and dark. Hero cards use a primary→tertiary
  wash with orbit decoration drawn from the card's own content colour.
- **Motion** — Material's spring physics: press feedback on cards, spring-driven rings and meters,
  morphing chips and dock selection, and a fade-and-rise transition between portal sections.
- **Hero moments** — one saturated hero per screen (the teaching day, the term average, the tuition
  balance, the grading stack) with the rest of the content on quiet tonal surfaces.

**Appearance** (`Profile → Appearance`) chooses the mode (System / Light / Dark) and the colour theme
from palette cards that preview each scheme. Both choices persist through
[AppPreferences](./sharedLogic/src/commonMain/kotlin/com/example/myapplication/auth/AppPreferences.kt).

Themes and the type scale live in
[Theme.kt](./sharedUI/src/commonMain/kotlin/com/example/myapplication/ui/theme/Theme.kt); shapes,
motion and decoration live in
[Expressive.kt](./sharedUI/src/commonMain/kotlin/com/example/myapplication/ui/theme/Expressive.kt);
the shared building blocks — page body, hero card, stat tile, meters, rings, dock — are in
[PortalComponents.kt](./sharedUI/src/commonMain/kotlin/com/example/myapplication/ui/portal/PortalComponents.kt).
Fonts are bundled under [composeResources/font](./sharedUI/src/commonMain/composeResources/font) and
licensed under the SIL Open Font License ([FONT-LICENSES.md](./FONT-LICENSES.md)).

- **Find your school & multi-institution branding** – Searchable directory (`docs/directory.json`), `koakademy://connect` QR & HTTPS App Links, live server logo discovery, dominant-color Material 3 theming, dynamic Recents / Home shortcut icons, runtime capability gating (`KoCapabilities`), and Stage 1/2 self-hosted push (`JobScheduler` + `ntfy`). See [docs/SELF_HOSTED_ARCHITECTURE.md](./docs/SELF_HOSTED_ARCHITECTURE.md), [docs/DISTRIBUTION.md](./docs/DISTRIBUTION.md), and [docs/white-label-template/](./docs/white-label-template/).

### App flow

The UI is built with Jetpack Compose (Compose Multiplatform) and lives in [sharedUI](./sharedUI/src/commonMain/kotlin):

- **Onboarding** – three pages built around the platform's pillars: academics (schedule and attendance),
  enrollment with the registrar, and finance (grades and tuition). It is shown once, on the first start,
  and remembered through [AppPreferences](./sharedLogic/src/commonMain/kotlin/com/example/myapplication/auth/AppPreferences.kt).
- **Login** – institutional sign-in with either an institutional ID or the institution-issued email,
  password visibility toggle, inline validation and registrar-focused password-reset guidance. Two
  preview-account cards at the foot of the page fill in a student or faculty demo account, since there
  is no server behind this build yet.
- **Role-aware portal** – the account decides which portal opens; both share the app bar with the
  KoAkademy mark, a floating navigation dock and the avatar shortcut to settings. Sections cross-fade
  and rise when you switch tabs. Role resolution lives in
  [PortalAccount.kt](./sharedLogic/src/commonMain/kotlin/com/example/myapplication/portal/PortalAccount.kt).
  - **Student portal** – *Home* (a hero for the teaching day, morphing day picker over the timetable,
    term tiles, a tuition ring and registrar notices), *Schedule* (dated week cards, the day's
    timetable and the class list), *Grades* (hero average with a units ring, midterm/final meters and
    attendance), and *Finance* (hero balance with a paid ring, assessed/paid tiles, the assessment
    breakdown and payment history).
  - **Faculty portal** – *Home* (teaching-day hero and session cards, load tiles, a term meter, queue
    counts, deadlines and the latest letter), *Classes* (section cards with grading rings, tapping
    through to a roster with attendance and standing), *Grading* (morphing filters above a notched
    hero submission you page through, then the whole queue), and *Inbox* (unread-tinted rows and a
    reading dialog).
- **Profile & settings** – opened from the avatar: an account hero, appearance (segmented theme mode
  and palette cards), notification switches, security, support and sign out. The colour theme, mode
  and notification choices are stored through
  [AppPreferences](./sharedLogic/src/commonMain/kotlin/com/example/myapplication/auth/AppPreferences.kt)
  and survive app restarts; the system back gesture returns from profile and class rosters instead of
  closing the app.

### Demo accounts

| Role | Account | Name |
| --- | --- | --- |
| Student | `2024-00123` | Ada Santos |
| Faculty | `F-2019-004` | Marisol Cruz |

Any email address also signs in; an employee ID starting with `F` opens the faculty portal, everything
else opens the student portal. The role is derived from the stored account, so it survives a restart.

Portal content is sample data for First Semester, A.Y. 2026–2027: the app is not connected to an
institution's KoAkademy server yet. Sign-in validates locally (any valid ID/email plus a password of at
least 8 characters), and the signed-in account is stored on the device (SharedPreferences via
[SharedPreferencesAppPreferences](./androidApp/src/main/kotlin/com/example/myapplication/SharedPreferencesAppPreferences.kt)),
so relaunching the app returns you to the portal; signing out clears it.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug` (set `sdk.dir` in `local.properties` to your Android SDK first)
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :sharedUI:testAndroidHostTest :sharedLogic:testAndroidHostTest`
- iOS tests: `./gradlew :sharedLogic:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
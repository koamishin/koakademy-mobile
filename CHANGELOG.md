# Changelog

All notable changes to **KoAkademy Mobile** are documented in this file.

This changelog follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).
Release notes on GitHub Releases are automatically generated from the matching section in this file (or directly from Conventional Commits since the previous tag when no manual entry is present).

## [Unreleased]

## [v0.5.35] - 2026-12-30

### Bug Fixes
- Keep the signed-in Android portal task open when changing the launcher icon; relaunch via the new icon retains the session.

### Build & CI
- Verify both offline student and faculty preview roles on Android 15 without Google services, including real schedule, grades and classes screens.
- Include seven genuine Fastlane screenshots and prepare F-Droid's independent build recipe with narrowly scoped source cleanup.

## [v0.5.34] - 2026-12-30

### What's New
- **expressive-widgets**: Added **Material 3 Expressive Role-Exclusive Android Home Screen Widgets** (`ce3512b`)
  - **Dynamic Role-Scoped Widget Picker**: Automatically enables only the widgets matching the signed-in account's role (Student, Faculty, or Admin) alongside the universal role-adaptive Today widget, with interactive per-instance style selection via `WidgetStyleConfigActivity`
  - **Student Tuition (3 Expressive Styles) & Weekly Schedule**: Introduces **Minimalism**, **Detailed**, and **Visualizing** tuition layouts plus a weather-style **Weekly Schedule** widget showing weekdays and today's classes with direct deep-linking to each class workspace or the Schedule tab
  - **Faculty & Admin Productivity Widgets**: Adds Faculty Desk, Schedule & Queue, and Quick Dock widgets plus Admin Campus Summary, Operations, and Quick Dock widgets with midnight rollover updates, cold-start process initialization (`KoAkademyApplication`), and full Biometric Privacy Lock masking
- **productivity-platform**: Added **Tier 0–2 Student, Faculty, and Admin Productivity Workflows** and **Material 3 Expressive Visual Polish** (`4d34463`)
  - **Faculty & Student Workflows**: Wires live Faculty Attendance roll-call (6-digit QR check-in codes and excuse attachment viewer), Student/Faculty **AI Copilot**, Student self-service **Add/Drop Load Changes & Waitlists**, **Guardian Companion** share links, Android Share-Target (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`) direct assignment submission, and receipt metadata parsing
  - **Admin Operations**: Adds Role Desks, Enrollment Pipeline, Waitlists, Load Changes, Export Jobs, Duplicate Student Merge, Batch Approvals, and Global Search integrations
  - **Realtime, Hardening & Expressive Polish**: Adds notification shade `RemoteInput` public/private replies, per-category push preferences & quiet-hours gating, offline mutation queue concurrency & email-change reauth hardening, Summer Term & Sunday schedule fixes, and Material 3 Expressive sheet upgrades (`KoBentoTile`, organic `MaterialShapes` medallions, `LinearWavyProgressIndicator`) while maintaining full F-Droid FOSS flavor compatibility

## [v0.5.33] - 2026-12-28

### What's New
- **passkeys & white-label**: Added full **Mobile Passkey 2FA Challenge**, live signing-key diagnostics, and **White-Label Digital Asset Links** support (`7004867`)
  - **First-Class Passkey 2FA Challenge**: Wires `POST /api/v1/auth/challenge/passkey/options` and `POST /api/v1/auth/challenge/verify` (`method: "passkey"`) into `TwoFactorChallengeSheet` so accounts with web-registered passkeys verify with biometrics/screen lock instead of falling back to a 6-digit TOTP input
  - **Actionable Credential Manager Diagnostics & Live Signing Identity**: Classifies Android Credential Manager `DOMException` / AssetLinks / HTTPS errors clearly, replaces hardcoded `"KoAkademy Android"` labels with dynamic `<Device Model> · <Brand Name>`, verifies per-app trust (`android_package` + `android_sha256`), and surfaces 1-tap copyable **Package ID**, **Signing SHA-256**, and **AssetLinks JSON** in **Profile → Security → Passkeys** and **About**
  - **White-Label `asset_statements` & CI Summaries**: Automatically generates Android `asset_statements` metadata from `brand.lockedServerUrl` in white-label builds and publishes copy-ready Passkeys & App Links SHA-256 tables in GitHub Actions build summaries

## [v0.5.32] - 2026-12-28

### What's New
- **dynamic-grading & faculty-lms**: Added full **Dynamic School-Scale Grading**, live **Faculty Grade Persistence**, and a native **Faculty Class Workspace** (`f19808e`, `3bb041b`, `eea526f`)
  - **Policy-Driven Grading Scales**: Replaces hardcoded Philippine `1.00–5.00` chips across Student and Faculty screens with dynamic `0–100%`, `1.00–5.00`, `0.00–4.00` GPA, and symbolic scale support, preserving 3–4 decimal precision and optional-component weight re-normalization
  - **Live Faculty Grade Sync & Offline Queue**: Wires official term grade entry directly to the KoAkademy server API with offline mutation replay, finalized/registrar-verified lock enforcement, and SHS LIS protection
  - **Faculty Class Workspace (`FacultyClassWorkspaceScreen`)**: Adds Stream, Classwork & Topics management, Draft/Scheduled/Published post composer, Submission Review (Next/Prev student, Missing tab, Rubric click-to-score, Excuse, Feedback, Class & Private comments), Per-Class Grading Setup (DepEd SHS / College / Custom presets, Raw Points / Percentage / School Scale modes, Transmutation), Classwork Gradebook Matrix, and teacher-reviewed Official Grade Sync Preview
  - **Student Phase 2 LMS Upgrades**: Organizes classwork into Topic folders, adds Unsubmit / Resubmit attempt history, Class & Private comments, Classwork score breakdown in Grades, global search indexing for classwork, and assignment deadline sync in `ScheduleCalendarSyncSheet`
- **android**: Added **Android 17 (`ACCESS_LOCAL_NETWORK`)** manifest and runtime permission support (`7411e4e`) so local/LAN campus servers connect reliably without `adb reverse`

## [v0.5.31] - 2026-12-28

### What's New
- **student-lms**: Added native **Student Classwork & Assignment Submission** LMS workspace gated by the `lms.classroom` server capability (`b009883`, `99cf3f2`, `2120dd0`)
  - **Calm 4-Tab Integration**: Preserved the 4-tab student bottom bar (`Home · Schedule · Grades · Finance`), adding **Due soon** and **My classes** cards on enrolled Student Home plus **"Open Classwork"** directly from Schedule's `CourseDetailSheet`
  - **Student Class Workspace (`StudentClassWorkspaceScreen`)**: Connects to `/api/v1/student/classes/*` (`KoStudentClassworkApi`) with class stream & classwork filters, normalized deadline (`due_at`) and `late_policy` indicators, same-origin Bearer attachment downloads, and `StudentClasswork` domain models
  - **Assignment Turn-In & Feedback (`AssignmentDetailSheet`)**: Supports text responses and multipart photo/file attachments via `KoMediaBridge`, displays late-submission status, and renders graded points (including ungraded/null `total_points`) alongside instructor feedback

## [v0.5.30] - 2026-12-07

### What's New
- **alumni-mode & registrar-services**: Added dedicated **Alumni Mode**, first-class **Registrar Document & Credential Requests**, **Graduate Career Tracer**, and **Alumni Events RSVP** (`8ca5594`)
  - **Dedicated 4-Tab Alumni Experience**: Automatically switches graduated accounts into a tailored 4-tab layout (`Home · Records · Services · Ledger`) with a celebratory Alumni Home header (`Class of YYYY`, honors, degree, GWA, and Digital Alumni ID), graduation-aware Records & Ledger views, and zero noisy active-term class/enrollment chrome
  - **First-Class Registrar Credential Requests (`StudentAlumniServicesScreen` & `KoStudentAlumniApi`)**: Connects directly to `/api/v1/student/credential-requests` (with graceful legacy fallback) so graduates and students can request Official TOR, Diploma Replacement, Honorable Dismissal, Good Moral, Graduation Certificate, Enrollment Certification, or CHED CAV; prioritizes active `MY CREDENTIAL REQUESTS` at the top of Services; and opens a rich Detail Sheet with reference number, Registrar status, fee & Official Receipt #, estimated release date, pickup instructions, Registrar remarks, and self-service cancellation for pending requests
  - **Career Tracer, Events RSVP & Deep-Linked Notifications**: Adds live Graduate Career & Employment Tracer updates, Alumni & Campus Events browsing with 1-tap Going/Cancel RSVP toggles and seat counts, and deep-linked in-app notification routing (`/student/services`) straight to the Services tab when the Registrar updates a request

## [v0.5.29] - 2026-12-07

### What's New
- **student-enrollment**: Added honest non-enrolled returning student states and an in-app **Continuing Student Re-Enrollment / Pre-Advising** workflow (`7e51073`, `34803ba`, `ac06484`)
  - **Authoritative Current-Term Enrollment States**: Surfaces dedicated minimalist Material 3 Expressive status cards on Student Home for `eligible` (with closing-window countdown), `in_progress` (4-step `Submitted → Advising → Cashier → Enrolled` stepper + downpayment CTA), `blocked` (actionable hold/balance/document checklist), `closed`, `on_leave`, and `former` (`Graduated` / alumni archive) instead of silently showing finished past-term classes as active
  - **In-App Continuing Student Pre-Advising (`StudentContinuingEnrollmentSheet`)**: Fetches eligible curriculum subjects with prerequisite locks, open-class flags, `Y·S` tags, pre-selected recommended load, live unit-cap & estimated assessment totals (including miscellaneous fee transparency), advising notes, graceful web-portal fallback on older servers, and immediate portal sync into the 4-step stepper upon submission
  - **Archive, Safety & Digital ID Polish**: Automatically suppresses weekly class reminder alarms when not enrolled this term; aligns Digital Campus ID with compact inactive status badges (`Not Enrolled`, `In Progress`, `On Leave`, `Graduated`) and Registrar/Cashier counter guidance; defaults unenrolled Grades to **Checklist** with **Overall GWA** fallback and archived **PDF Grade Slip** export; adds **Current Term | Past Term** schedule archiving with clean `Archived` course detail sheets; indexes past-term courses in Global Search; and wires Finance's **Enrollment Downpayment Due** banner directly to the receipt upload composer

## [v0.5.28] - 2026-12-06

### Security & Performance
- **transport-security**: Hardened HTTP uploads, PDF/document downloads, remote image fetching, and background sync jobs against cleartext downgrade and cross-origin `Authorization: Bearer` token leaks; added bounded HTTP stream readers (`4 MB` JSON, `15 MB` images, `25 MB` binary downloads), redacted API diagnostic log paths, and preserved Android's TLS keep-alive socket pool
- **privacy-lock & storage**: Hardened Biometric Privacy Lock with session-wide `FLAG_SECURE` Recents protection, 15-second background auto-relock, masked GWA/Balance/Grades/Documents across Student Home, Global Search, Documents Vault, and the Android Home Screen Widget; added thread-safe in-memory Keystore caching with zero plaintext disk fallback and automatic sensitive file cache wiping on sign-out or campus switch
- **oauth & cold-start**: Required an active in-app PKCE verifier before exchanging social OAuth deep-link callbacks, hardened campus origin validation against scheme and userinfo spoofing, reused `student.avatar_url` directly from `/api/v1/student/portal`, delayed initial presence heartbeats by 2 minutes, and moved active-role portal cache hydration off the main UI thread

## [v0.5.27] - 2026-12-06

### What's New
- **student-schedule & calendar-sync**: Added native Google / default device calendar sync and upgraded the Student Schedule UX
  - **Device Calendar Sync (`ScheduleCalendarSyncSheet`)**: Syncs the current semester's recurring classes directly into Google Calendar, the device's default calendar, or an automatic local `"KoAkademy Schedule"` fallback via Android `CalendarContract` with just-in-time permissions, `None / 10m / 15m / 30m` reminder chips, optional automatic updates when rooms/times change, 1-tap unsync, and `.ics` share fallback
  - **Accurate Lecture & Lab Recurrence**: Splits multi-room or multi-time courses (e.g. Mon/Wed Lecture + Fri Lab) into separate recurring series bounded by real semester end dates (`UNTIL=...`), with idempotent zero-duplicate upserts
  - **Live-Aware Schedule UI**: Added real-time `Live · Xm left`, `Next`, and dimmed `Done` class states on Day Timeline, real weekday detection for live accounts, horizontal day-swipe navigation, dynamic Saturday & early/evening hour support (`6 AM – 10 PM`) plus a live **"Now"** line on Week Matrix, and a cleaner `CourseDetailSheet` with 1-tap course code & room copy

## [v0.5.26] - 2026-12-06

### What's New
- **student-finance**: Upgraded Student Tuition & Finance UX with actionable payment guidance, reconciled milestones, and richer receipt details
  - **How to Pay Guide (`HowToPaySheet`)**: Added a dedicated payment guide sheet for unpaid balances with 1-tap Student Reference ID & suggested amount copy, official Cashier / Bank Transfer / Proof channels, support contact details, and a direct `"I've already paid — Submit proof"` handoff
  - **Reconciled Vertical Milestone Timeline**: Replaced the cramped horizontal installment strip with a clean vertical timeline including **Enrollment downpayment** + Prelim/Midterm/Finals, `"Next"` due highlight, and partial installment progress (`Paid X · Y left`)
  - **Hero & Arrears Upgrades**: Surfaced `"Next due · <milestone>: <remaining>"`, **Grades cleared** status badge, and inline `SOA PDF` / `Assessment PDF` pills inside the Balance Hero, plus a 1-tap **Prior-Term Unpaid Arrears** switch banner
  - **Actionable Holds & Review State**: Upgraded active campus/finance holds with office name, blocked scopes (`Blocks enrollment`, `Blocks grade release`), and a 1-tap **Report payment** CTA for Finance holds, plus a `"Re-assessment pending Finance review"` indicator on Assessment
  - **Receipts & Proof Composer**: Added `"Applied to"` payment allocation breakdown and 1-tap **Share** on receipts, plus 1-tap quick-fill amount chips in the Tuition Update composer

## [v0.5.25] - 2026-12-06

### What's New
- **student-portal**: Streamlined and decluttered all student screens so primary content is visible immediately above the fold
  - **Top Header**: Added a global **Search (`🔍`)** icon button for students across all tabs, hid the healthy `"Live"` pill unless syncing/offline/error, and kept the bar clean with Search, Notifications, and Avatar
  - **Home**: Trimmed from 9 stacked blocks to 4 focused sections — compact greeting + week indicator, **Up Next** hero pass, balanced **Term GWA + Balance** tiles with slim **Campus ID** / **Documents** pills, **Later today** (no duplicate hero class), and **Notices** capped to the latest 2 with a **See all** sheet
  - **Schedule**: Focused into a pure timetable (`Day` / `Week` + `.ics` Export) without redundant enrolled-course lists or horizon bars
  - **Grades & Checklist**: Moved **This Term | Checklist** right below the header, replaced stacked metric cards with a single slim GWA strip, collapsed course rows by default so all term subjects appear above the fold, and collapsed past curriculum years by default
  - **Finance**: Merged the **Official Assessment Form PDF** shortcut into the main action bar and removed the duplicate past-terms card
- **profile & settings**: Separated **Student Profile** (`Personal` | `Documents` + top-right **`⚙️ Settings`** button) from a dedicated full-screen **Settings** hub with focused subpages (**Security & sign-in**, **Appearance**, **Notifications**, **Campus & offline sync**), **Support & about**, and **Sign out**

## [v0.5.24] - 2026-12-06

### What's New
- **presence**: Fix real-time Mobile & Web active version tracking and revamp Admin **Active Users** analytics with a minimalist interactive line chart (`47f114f`)
  - Show currently online users' active **Mobile** and **Web** versions (never stale historical versions), wired to the new live `GET /api/v1/admin/presence` refresh action and 45s silent foreground sync
  - Replace the bar chart with a cardless smooth dual-series cubic Bezier **line chart** supporting tap and horizontal drag scrubbing across all 7D and 30D daily points
  - Add a minimalist **Online Right Now** inspector sheet with `All` / `Mobile` / `Web` / `Both` / `Outdated` filters, search, version drill-down, and amber highlighting for older Mobile & pending-reload Web sessions
  - Configure `X-KoAkademy-App-Version` synchronously at Android startup and across media/sync clients so cold-start and image requests never report the fallback `"1.0.0"` version

## [v0.5.23] - 2026-12-04

### What's New
- **admin**: Add dedicated Material 3 Expressive **Transactions, Provenance & Analytics Hub** (`AdminTransactionsScreen`) with live origin/channel attribution (`Cashier Desk`, `Mobile Cashier`, `Enrollment Counter`, `Tuition Request`, `Campus Store`, `Batch Import`), multi-facet filtering (period, origin, method, status, cashier, program, search), interactive revenue trend & source/method/cashier analytics charts, paginated ledger, perforated transaction receipt inspection with itemized settlements & eReceipt status, and `AdminPermission.VIEW_FINANCE` / `RECORD_PAYMENTS` role guards (`edb7aa2`)
- **student-finance**: Upgrade **Student Finance** with official server-signed document downloads and enriched ledger transparency (`db78ae2`)
  - Add 1-tap **Generate Official Signed PDF** inside the Statement of Account viewer (rendering the server-stamped A4 SOA with document number and verification QR code natively in-app, plus external open & share)
  - Add **Official Assessment Form PDF** download action per term when published by Registrar/Finance, and **Official eReceipt PDF** download on posted payment receipts (with graceful fallback to local PDFs on older servers)
  - Display real percentage scholarship/discount badges and deduction totals, overpayment credit pills in the Balance Hero, active campus/finance hold banners (`holdNote`), multi-currency formatting (`$` / `₱`), payment search filtering, and enriched payment particulars, verification status, recording channel, cashier, and eReceipt reference
  - Respect server-side `student-tuition` feature toggle state (`financeEnabled`) cleanly in `StudentFinanceScreen`

## [v0.5.22] - 2026-12-03

### What's New
- **admin**: Add dedicated **Tuition Update Requests Queue** (`AdminTuitionQueueScreen`) with server-side status filtering, search, pagination, live balance-deduction preview, and a full-screen pinch-to-zoom / pan / PDF proof-of-payment receipt viewer (`f25ac3f`)
- **admin**: Enforce **permission-driven navigation & guards** (`AdminPermission`) across Admin tabs, Pulse quick actions, Records categories, and Tools & System rows based on the signed-in staff role
- **sync**: Add a persisted **offline mutation queue** (`OfflineMutationQueueController`) with automatic FIFO replay on reconnect for Gate Scans, Field Issue Reports, Approval Decisions, Tuition Approvals/Returns, and Faculty Attendance, plus silent post-mutation portal cache refresh (`LocalSilentPortalRefresh`)
- **push**: Wire **push notification deep linking** (`PushDeepLinkTarget`) from FCM and realtime notifications directly into Notification Center, Student Finance (Requests tab), Student Grades/Schedule, Admin Inbox items, and the Admin Tuition Queue
- **records**: Add "Load more" pagination and debounced server-side search across Records, Users, Students, Classes, and Tuition Queue
- **ui**: Promote heavy multi-field editors (Create/Edit User, Student Dossier Detail/Edit, Class Detail, Tuition Review) to full-screen `TopAppBar` pages (`KoFullScreenPageDialog`), add consistent destructive confirmation dialogs with optional biometrics (`KoDestructiveConfirmDialog`) for Maintenance Mode, Archive/Suspend User, and Delete Schedule, deduplicate **Tools → Key Offices & Audit Logs** from **Records**, add M3 shimmer skeletons & empty states (`KoRecordSkeletonList`, `KoEmptyStateCard`), improve accessibility semantics on custom switches/chips/rows, and add adaptive tablet/landscape `NavigationRail` + two-pane layouts for Tools & System, Inbox, and Timetable

## [v0.5.21] - 2026-12-03

### Bug Fixes
- **notifications**: Fix in-app notification management actions, add clear/unread/pagination, and harden state sync (`09cd91f`)

## [v0.5.20] - 2026-12-03

### Bug Fixes
- **grades**: Align Term GWA (`Sum(Grade × Units) / Sum(Graded Units)`) with KoAkademy server grading policy exemptions and add full 0–100 percentage scale support (`1fcd1d8`)
  - Consume server-computed `term_gwa`, `term_graded_units`, and per-course `excluded_from_gwa` from `/api/v1/student/portal`, stop fabricating 3 units for unlinked subjects, skip excluded/zero-unit courses in local & simulated GWA, and display an `Excl. GWA` badge on exempted term subjects
  - Make academic standing, GWA gauge fill, midterm-to-final trend/delta badges, best mark, course grade badge tones, and simulator stepping scale-aware for both 0–100 (`higher_is_better`) and 1.00–5.00 (`lower_is_better`) grading systems

## [v0.5.19] - 2026-12-03

### Fixed
- **admin**: Hoist Portal Maintenance Mode and failed-job count overrides into `PortalSessionState` so toggling Maintenance Mode or retrying failed jobs inside **System Operations** persists across navigation and immediately updates the **Tools & System** hub header and status badge (`3a7f295`)
- **admin**: Switch the **Offices & Directory** segment chip strip to a horizontally scrollable `LazyRow` with concise labels (`Offices`, `Students & Classes`, `Accounts`) to prevent label truncation on phone widths

## [v0.5.18] - 2026-12-03

### What's New
- **admin**: Revamp the Admin **Tools** tab into a minimal, cardless Material 3 Expressive **Tools & System** Settings hub (`AdminToolsSettingsHubScreen`) with organic `MaterialShapes` icon glyphs, hairline inset dividers, live portal status indicator, and a connected split quick-action dock (**Scan ID** + **Push Studio**) (`35d95fe`)
- **admin**: Organize institution-wide **System Settings** separately from personal Account Settings, with every menu item opening its own dedicated full-screen management page (`AdminToolDetailPageHost`) with Back navigation: **Push Notifications & Templates**, **Reports & Campus Sharing**, **Gate & ID Verification**, **Grade Release Publishing**, **Field Issue Reporter**, **Campus AI Assistant**, **System Operations** (Maintenance Mode, campus feature toggles, and server/queue health), and **Offices, People & Directory**

## [v0.5.17] - 2026-12-03

### What's New
- **updater**: Add guided credential-migration prompts in the Material 3 Expressive in-app updater (`AppUpdateHost`, `AndroidUpdateInspector`) for App ID changes, signing-key changes, and version-code mismatches (`f68c606`)
  - **App ID (`applicationId`) changes**: Install the new app side-by-side without deleting the APK, auto-detect installation on `ON_RESUME` via direct-flavor `<queries>`, and provide 1-tap **Open New App** and **Uninstall Old App** actions
  - **Signing key & version-code mismatches**: Automatically export the downloaded APK to public `Downloads/` via `MediaStore.Downloads` so the installer survives uninstall, paired with a 3-step clean reinstall checklist, 1-tap **Uninstall This App**, and **Downloads** / **Release Page** shortcuts
  - **Pre-download warnings & cleaner notes**: Support hidden release-note migration markers (`<!-- koakademy-migration: package_id new=... -->`, `signing_key`, `clean_reinstall`) that auto-suppress for already-migrated installs, and render structured What's New bullets while keeping `REQUEST_DELETE_PACKAGES` and `<queries>` strictly scoped to the `direct` flavor

## [v0.5.16] - 2026-12-03

### Fixed
- **push**: Register high-importance `ko_announcements` Android notification channel (`ensureKoNotificationChannels`) on app launch in `MainActivity` and in `KoFirebaseMessagingService`, fixing Android 8+ silently dropping campus broadcast notifications
- **push**: Request Android 13+ `POST_NOTIFICATIONS` permission on live sign-in for Admin and Faculty roles as well as Students, and raise `/api/v1/admin/push-notifications/send` read timeout to 45s

## [v0.5.15] - 2026-12-03

### What's New
- **admin**: Add prominent **Push Notifications & Broadcasts** launcher card with 1-tap category shortcuts (Suspension, Announcement, Event, Reminder) inside **Admin → Tools**, opening a dedicated full-screen Material 3 Expressive **Push Notification Studio** page (`AdminPushNotificationsScreen`) with Broadcast composer, Templates CRUD, live FCM reach KPIs, lock-screen preview, and Campaign History

## [v0.5.14] - 2026-12-03

### What's New
- **admin**: Add Material 3 Expressive **Push Notification Studio** (`AdminPushStudioSheet`) in the Admin Portal with 1-tap quick templates (Class Suspension, School-Wide Announcement, Campus Event, Reminders, Emergency), live FCM device reach counts, lock-screen preview, template CRUD synced with the web admin panel, and delivery history with 1-tap reuse (`KoAdminPushApi`)

## [v0.5.13] - 2026-12-03

### What's New
- **notifications**: Add Firebase Cloud Messaging (FCM) push notifications (`KoFirebasePush`) with device token registration/revocation, notification tap routing, and Profile push-notification controls (`6e6a74f`)
- **reminders**: Add scheduled local class reminders with boot/reschedule recovery (`KoAkademyReminderReceiver`) and unit tests (`ClassReminderSchedulerTest`)
- **ci**: Support optional `GOOGLE_SERVICES_JSON` / `GOOGLE_SERVICES_JSON_BASE64` secrets in white-label workflows (`build-branded.yml`, `sync-release.yml`, and the white-label release template) with package-name validation, conditional `com.google.gms.google-services` plugin activation, and UTF-8 BOM handling when loading `brand.properties`

## [v0.5.12] - 2026-12-03

### Security
- **storage**: Encrypt stored Sanctum bearer tokens and cached portal JSON at rest using hardware-backed Android Keystore AES-256-GCM (`SecureTokenCipher`) with transparent legacy migration, and disable Android Auto Backup / device transfer of preferences (`android:allowBackup="false"`, `backup_rules.xml`, `data_extraction_rules.xml`)
- **auth**: Add RFC 7636 PKCE (`S256`) binding for mobile Custom Tab OAuth code exchange and SHA-256 cryptographic `nonce` replay protection for native Google Credential Manager sign-in
- **transport**: Enforce HTTPS for non-local hosts across URL normalization, API requests, self-updater redirect hops, and Pusher WebSockets; replace automatic `HttpURLConnection` redirect following with same-origin GET-only redirect handling that strips `Authorization: Bearer` off `/api/`; add TLS hostname verification (`endpointIdentificationAlgorithm = "HTTPS"` + `HostnameVerifier`) and same-origin `auth_endpoint` checks on the Pusher realtime socket

## [v0.5.8] - 2026-12-02

### What's New
- **security**: Add full multi-factor authentication management to Profile Security tab (`3f24905`)
  - Add unified Multi-Factor Authentication hub at the top of Profile → Security mirroring KoAkademy web & Filament MFA (login protection master switch, Authenticator App, Email verification codes, and Passkeys)
  - Add AuthenticatorAppSheet with 1-tap Open in Authenticator App (`otpauth://`), native QR code rendering, grouped copyable setup key, 6-digit TOTP confirmation, one-time Recovery Codes Vault (copy & share), regeneration, and removal
  - Add reusable MfaPasswordConfirmModal keeping password verification errors inline for pausing login protection, disabling email codes, regenerating codes, or removing authenticator apps
  - Implement `/api/v1/auth/mfa/*` client calls, `KoMfaStatus` / `KoMfaAppSetup` / `KoMfaActionOutcome` models, `PlatformActions.openExternalUri` & `decodeBase64Image` helpers, and unit tests

## [v0.5.7] - 2026-12-02

### What's New
- **presence**: Mobile client headers, foreground heartbeat & Material 3 Expressive Mobile vs. Web platform adoption analytics (`62ec836`)

## [v0.5.6] - 2026-12-02

### What's New
- **admin**: Redesign Admin Pulse with cardless editorial Material 3 Expressive layout (`8c43711`)
  - Replace floating gradient Pulse hero card with full-bleed sculpted tonal EditorialPulseStage (asymmetric 40dp/14dp bottom sweep, upper-right architectural contour rings, and live-morphing MaterialShapes status token)
  - Convert hero tuition progress and KPI chips into an open LinearWavyProgressIndicator row and hairline-ruled 3-column KPI ledger
  - Add backwards-compatible edge-to-edge padding options to PortalPage so the quick workflow KoMorphChip ribbon scrolls cleanly across the viewport and includes Rooms access
  - Redesign AdminPulseAnalyticsDeck (Finance, Programs, Campus, Traffic) into cardless open-canvas views with baseline-ruled capsule charts and hairline-divided metric ledgers
  - Replace the boxed Latest Campus Alert card with a hairline-separated left-accent EditorialLatestAlertStrip

## [v0.5.5] - 2026-12-02

### What's New
- **auth**: Redesign login screen with cardless editorial Material 3 Expressive layout (`890590f`)
  - Replace card-wrapped login layout with a full-bleed sculpted tonal top stage (asymmetric 40dp/14dp bottom sweep and subtle contour rings) over an open-canvas surface
  - Add inline live-morphing MaterialShapes role token, AnimatedContent role eyebrow, and displayMedium headline
  - Introduce cardless EditorialOpenField inputs with animated focus/error bottom rules, soft focus wash, and role-aware leading icons
  - Update AlternativeSignIn with an editorial left-aligned divider rule and balanced full-width 2-column OAuth pill grid beneath Passkey
  - Add Light and Dark @Preview composables for LoginScreen

## [v0.5.4] - 2026-12-02

### Bug Fixes
- **auth**: Fix silent Google sign-in failure and deep-link coroutine cancellation (`6a3a01c`)
  - Fix LaunchedEffect(pendingSocialCallback/pendingMagicLink) self-cancellation bug in LoginScreen so exchangeSocialAuthCode is never aborted when consuming the deep link
  - Default Google sign-in to themed Chrome Custom Tab OAuth unless the campus explicitly opts into Android Credential Manager (native_enabled), avoiding Play Services error 28444 on self-hosted servers
  - Treat Credential Manager setup/developer errors (28444/reauth/16/10) as Failure for automatic Custom Tab fallback instead of silent Cancelled
  - Match callback server host case-insensitively across http/https proxy schemes and rewrite redirect URLs onto the verified campus origin
  - Add unit tests for Google native opt-in deduplication and proxy-tolerant campus host matching

## [v0.5.3] - 2026-12-02

### Build & CI
- **release**: Add CHANGELOG.md, automated GitHub release notes, and bump helper (`c2c9c94`)
  - Add full Keep-a-Changelog CHANGELOG.md covering every release from v0.1 through v0.5.2
  - Add scripts/ci/generate_release_notes.py to generate categorized release notes from CHANGELOG.md or Conventional Commits since previous tag
  - Add scripts/bump_release.py to bump versionCode/versionName and automatically prepend release sections to CHANGELOG.md
  - Add .github/release.yml and update release.yml & sync-release.yml (fetch-depth: 0, auto-generated notes file, upstream notes sync for white-label builds)
  - Fix in-app About changelog fallback when a GitHub release only contains a compare URL, and add unit tests

## [v0.5.2] - 2026-12-02

### What's New
- **Student Information & Direct Editor**: Redesigned Admin Student Records (detail sheet, record cards, and Quick Directory) to showcase full academic, personal, family/emergency, education, enrolled classes, and document records with a 4-section direct editor instead of tuition balances.
- **Full Admin User Management**: Added complete user lifecycle controls — create accounts, inspect details and active device tokens, edit profile/role/department/password/email verification/2FA, suspend or reactivate, revoke all sessions, send password resets, archive/restore accounts, and jump directly to linked student records.
- **Native Social Login**: Added Android Credential Manager Google Sign-In and themed Chrome Custom Tab OAuth flows for all school-configured Socialite providers (Google, GitHub, Facebook, LinkedIn, X/Twitter) with single-use deep-link code exchange and automatic multi-institution fallback.
- **Visual Room Timetable Planner**: Added a dedicated Admin Timetable tab with weekly visual grid and compact list views (**By Room** and **By Subject**), plus creating, editing, status-toggling (`Active`, `Rescheduled`, `Cancelled`), and removing schedule slots with live physical room and instructor conflict detection.

### Improvements
- Wired direct schedule editing onto schedule cards inside **Admin Records -> Schedules**.
- Added `sharedLogic` unit tests for social auth deep-link parsing/provider deduplication and room/faculty schedule conflict logic.

## [v0.5.1] - 2026-12-02

### What's New
- **Admin Pulse Analytics**: Redesigned Admin Pulse with Material 3 Expressive telemetry charts, room utilization, payment health, enrollment funnel, and live operational cards.
- **Admin Records Hub**: Added a unified searchable Records hub with dedicated drill-down sheets for Students, Classes, Schedules, Faculty, Departments, Courses, Enrollments, Documents, Holds, and Payments.

## [v0.5.0] - 2026-12-02

### What's New
- **Google Play Distribution Readiness**: Switched default Android application ID to `com.koamishin.koakademy` and split distribution into `direct` (GitHub self-updating APK) and `play` (Google Play AAB without `REQUEST_INSTALL_PACKAGES`) product flavors.

### Build & CI
- Added automated Play release manifest compliance checks and dual APK + AAB artifact publishing in the GitHub release workflow.

## [v0.4.4] - 2026-12-02

### What's New
- **Redesigned Student Finance & Tuition Deduction Workflow**: Streamlined Student Finance layout and added a receipt-based tuition update/deduction workflow synced between student submissions and admin approval queues.

## [v0.4.3] - 2026-12-02

### What's New
- **Upgraded About Screen**: Added live app version telemetry, connected campus server version & API probing, 1-tap version diagnostics copy, and release changelog viewer.

## [v0.4.2] - 2026-12-02

### What's New
- **Native Camera QR & Barcode Scanner**: Added an in-app camera QR/barcode scanner across Admin Gate Verify, Student Lookup, Quick Cashier, and Campus Connect workflows.

## [v0.4.1] - 2026-12-02

### What's New
- **M3 Expressive Student Finance & A4 SOA PDF**: Revamped Student Finance with past billing history, breakdown cards, and a native A4 Statement of Account PDF preview & export flow.

## [v0.4.0] - 2026-12-02

### What's New
- **Profile Photo Studio**: Added Material 3 Expressive avatar capture/upload with live preview synced across headers, profile cards, and the Digital Campus ID.
- **Student Document Vault**: Added camera/file upload for required student documents (PSA, Form 138, IDs) with live registrar verification status tracking.

## [v0.3.5] - 2026-12-02

### What's New
- **Compact Curriculum Checklist Ledger**: Redesigned the student curriculum checklist into a compact Material 3 Expressive ledger layout for faster scanning across semesters.

## [v0.3.4] - 2026-12-02

### What's New
- **Student Curriculum Checklist**: Added full curriculum tracking showing subject grades, completion status, units, and retake history.

## [v0.3.3] - 2026-12-02

### Bug Fixes
- Ignored boolean `error` flags when parsing KoAkademy API error payloads so human-readable server messages display reliably.

### Build & CI
- Added Google Maven Central mirror and automatic retry handling for transient Gradle network errors in CI.

## [v0.3.2] - 2026-12-02

### What's New
- **Structured API Diagnostics**: Added categorized API error banners, detailed diagnostic inspector sheets, and a session error log for rapid campus troubleshooting.

## [v0.3.1] - 2026-12-01

### What's New
- **Universal Profile & Account Editing**: Built a Material 3 Expressive universal Profile screen backed by live KoAkademy APIs with full account and personal information editing.

## [v0.3.0] - 2026-12-01

### What's New
- **Full Admin Command Center**: Added Material 3 Expressive role desk, finance pulse, term switcher, rooms/events sheets, student dossiers, hold placement, class capacity lookup, persisted incident reports, Campus AI Assistant, and Grade Release Publishing.
- **Auto-Dispatched MFA Feedback**: Improved 2FA email OTP delivery feedback during mobile sign-in.

## [v0.2.3] - 2026-12-01

### What's New
- **Live Mobile Admin Wiring**: Wired live admin approvals, campus broadcasts, user search and account actions, gate ID verification, audit logs, and Glance home-screen widget.

### Bug Fixes
- Added fallback to existing KoAkademy student API endpoints when `/api/v1/student/portal` returns `404`.
- Replaced standard modal sheets with `KoBottomSheet` and resolved merge conflict markers.

## [v0.2.2] - 2026-12-01

### What's New
- **M3 Expressive In-App Updater**: Upgraded app updates with `ContainedLoadingIndicator`, `WavyProgressIndicator`, APK signature checks, releases list fallback, and manual update checks.

### Build & CI
- Stripped UTF-8 BOM and CRLF from keystore password/alias secrets during CI signing.

## [v0.2.1] - 2026-12-01

### What's New
- **Material 3 Expressive Design System**: Rolled out `KoDesignSystem` primitives, Living Campus Pass 3-beat onboarding with QR Campus Link, Matriculation Pass login (`KoOtpField`, `KoModalSheet`), offline-first ETag caching, and pull-to-refresh sync across Student, Faculty, and Admin portals.

## [v0.2.0] - 2026-12-01

### What's New
- **Admin Portal**: Introduced the 3-tab Material 3 Expressive Admin portal (Pulse, Unified Inbox, and Tools).

## [v0.1.4] - 2026-12-01

### Build & CI
- Hardened persistent release signing keystore decoding, logged SHA-256 certificate fingerprints, and added keystore bootstrap tooling for seamless in-place updates across white-label repos.

## [v0.1.3] - 2026-12-01

### What's New
- **Native Authentication Suite**: Added Material 3 Expressive 2FA verification, passkey management, forgot/change password, magic link, email OTP, and Google sign-in support.

## [v0.1.2] - 2026-11-30

### What's New
- **In-App Auto-Update**: Added self-update check, APK download, and install flow sourced directly from the app's configured GitHub Releases repository.

### Build & CI
- Added reusable white-label sync/release workflows, dynamic server-logo launcher icon generation, and automated APK/AAB signing.

## [v0.1] - 2026-11-30

### What's New
- Initial release of **KoAkademy Mobile** — Compose Multiplatform Android companion for KoAkademy with Student & Faculty live sync, offline cache, Find Your School discovery, capability gating, and two-tier white-label branding.

[Unreleased]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.35...HEAD
[v0.5.35]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.34...v0.5.35
[v0.5.27]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.26...v0.5.27
[v0.5.26]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.25...v0.5.26
[v0.5.25]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.24...v0.5.25
[v0.5.24]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.23...v0.5.24
[v0.5.23]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.22...v0.5.23
[v0.5.22]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.21...v0.5.22
[v0.5.21]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.20...v0.5.21
[v0.5.20]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.19...v0.5.20
[v0.5.17]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.16...v0.5.17
[v0.5.8]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.7...v0.5.8
[v0.5.7]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.6...v0.5.7
[v0.5.6]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.5...v0.5.6
[v0.5.5]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.4...v0.5.5
[v0.5.4]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.3...v0.5.4
[v0.5.3]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.2...v0.5.3
[v0.5.2]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.1...v0.5.2
[v0.5.1]: https://github.com/koamishin/koakademy-mobile/compare/v0.5.0...v0.5.1
[v0.5.0]: https://github.com/koamishin/koakademy-mobile/compare/v0.4.4...v0.5.0
[v0.4.4]: https://github.com/koamishin/koakademy-mobile/compare/v0.4.3...v0.4.4
[v0.4.3]: https://github.com/koamishin/koakademy-mobile/compare/v0.4.2...v0.4.3
[v0.4.2]: https://github.com/koamishin/koakademy-mobile/compare/v0.4.1...v0.4.2
[v0.4.1]: https://github.com/koamishin/koakademy-mobile/compare/v0.4.0...v0.4.1
[v0.4.0]: https://github.com/koamishin/koakademy-mobile/compare/v0.3.5...v0.4.0
[v0.3.5]: https://github.com/koamishin/koakademy-mobile/compare/v0.3.4...v0.3.5
[v0.3.4]: https://github.com/koamishin/koakademy-mobile/compare/v0.3.3...v0.3.4
[v0.3.3]: https://github.com/koamishin/koakademy-mobile/compare/v0.3.2...v0.3.3
[v0.3.2]: https://github.com/koamishin/koakademy-mobile/compare/v0.3.1...v0.3.2
[v0.3.1]: https://github.com/koamishin/koakademy-mobile/compare/v0.3.0...v0.3.1
[v0.3.0]: https://github.com/koamishin/koakademy-mobile/compare/v0.2.3...v0.3.0
[v0.2.3]: https://github.com/koamishin/koakademy-mobile/compare/v0.2.2...v0.2.3
[v0.2.2]: https://github.com/koamishin/koakademy-mobile/compare/v0.2.1...v0.2.2
[v0.2.1]: https://github.com/koamishin/koakademy-mobile/compare/v0.2.0...v0.2.1
[v0.2.0]: https://github.com/koamishin/koakademy-mobile/compare/v0.1.4...v0.2.0
[v0.1.4]: https://github.com/koamishin/koakademy-mobile/compare/v0.1.3...v0.1.4
[v0.1.3]: https://github.com/koamishin/koakademy-mobile/compare/v0.1.2...v0.1.3
[v0.1.2]: https://github.com/koamishin/koakademy-mobile/compare/v0.1...v0.1.2
[v0.1]: https://github.com/koamishin/koakademy-mobile/releases/tag/v0.1

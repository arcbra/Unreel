# CLAUDE.md — Unreel

Context for Claude Code. Read it before touching anything.

## What it is

Unreel is a free and open-source (GPL-3.0-or-later) **Android** app that blocks Instagram Reels and YouTube Shorts
**inside the official apps**, using Android's accessibility service. It is a "clean-room" functional clone of the
commercial app SocialLite.

- Author: Marc (GitHub `arcbra`).
- **Language:** all code, comments, commit messages, documentation and UI texts are in **English**. UI texts live in
  `res/values/strings.xml` with a Spanish translation in `res/values-es/strings.xml`: add every new string to both.
  **Talk to Marc in Spanish** in the chat.
- Marc is **learning Kotlin with this project**. Explain the why of each change, not just the what, and prefer simple,
  readable code over clever abstractions.
- He works on Windows. His daily phone is an iPhone; he tests on a **real Android phone** (no emulator).

## Project rules (non-negotiable)

1. **Clean room:** don't use SocialLite's code, assets, texts or design. Features are inferred from public sources
   (see `docs/research.md`). Don't decompile their APK or IPA.
2. **Privacy:** no analytics, tracking, ads, accounts or network requests. No `INTERNET` permission unless Marc
   explicitly decides so (e.g. to download rules in the future).
3. **GPL-3.0 license:** every code file starts with `// SPDX-License-Identifier: GPL-3.0-or-later`. Code from projects
   with a compatible license (e.g. Scrolless, GPL-3.0) may be reused **crediting the source** in the file and in the
   README.
4. **Minimal accessibility scope:** the service only listens to the packages listed in
   `res/xml/unreel_accessibility_service.xml`. Don't store or log on-screen content (text, messages); diagnostic mode
   only records **view IDs** and class names.

## Architecture

```
app/src/main/
├── AndroidManifest.xml                       Main activity + service declaration
├── res/xml/unreel_accessibility_service.xml  Which events and apps the service listens to
├── res/values/strings.xml                    UI texts (English); values-es/ has the Spanish translation
└── java/com/unreel/app/
    ├── service/UnreelAccessibilityService.kt The core: detects and presses "back"
    ├── service/ButtonCover.kt                Overlay that hides and swallows taps on the Reels/Shorts tab
    ├── rules/BlockRule.kt                    List of rules (package + view IDs)
    ├── data/UnreelPrefs.kt                   Settings in SharedPreferences
    ├── data/DiagnosticLog.kt                 Diagnostic mode log (in memory)
    └── ui/MainActivity.kt                    Single Jetpack Compose screen (status, switches, diagnostics)
```

**How blocking works:** on every Instagram/YouTube event, the service looks for the views in `BlockRule.viewIds`. If
one is visible and covers ≥ 60 % of the screen height (so a small row of Shorts on the home page isn't mistaken for the
viewer), it calls `performGlobalAction(GLOBAL_ACTION_BACK)`. It also covers the button that opens Reels/Shorts
(`BlockRule.entryButtonIds`/`entryButtonLabels`, bottom quarter of the screen only) with a `TYPE_ACCESSIBILITY_OVERLAY`
rectangle; tapping it shows "Reels/Shorts are blocked". While a cover is shown, a 500 ms timer removes it when another
app comes to the front (the service gets no events from other apps). There's a 1.5 s cooldown between blocks and content-change
events are checked at most every 300 ms.

**Diagnostic mode:** when the switch is on, on every screen change the view IDs are stored in `DiagnosticLog` (shown
on the Unreel screen, with a "Copy all" button) and written to Logcat (tag `UnreelDiag`). Each block is logged too.
Marc copies the log and pastes it in the chat to adjust the rules.

## Current status (18/12/2026)

- Marc now also has Android Studio and tests in its emulator; the phone still gets the GitHub Actions APK.
- YouTube Shorts blocking verified in the emulator (current YouTube). Instagram not tested yet.

- v0.1 builds on GitHub Actions (first green build on 14/12/2026) but has **not been tested on a phone yet**. Next
  job: Marc installs it and sends the diagnostic log.
- The view IDs in `BlockRule.kt` come from other projects and are **not verified** against the current Instagram and
  YouTube versions (marked `TODO`).
- There's no `gradlew`/`gradle-wrapper.jar`. CI uses a Gradle installed by `gradle/actions/setup-gradle`; if the
  wrapper is needed, generate it with `gradle wrapper`.
- **Chosen way to test: GitHub Actions** (`.github/workflows/build.yml`). Every push to `main` builds the APK and
  publishes it to the `dev` release; Marc downloads and installs it from the phone. His PC is short on disk space, so
  don't count on Android Studio or an emulator.
- Signing: Actions APKs are signed with a fixed key (secrets `UNREEL_KEYSTORE_BASE64`, `UNREEL_KEYSTORE_PASSWORD`,
  `UNREEL_KEY_ALIAS`, `UNREEL_KEY_PASSWORD`). The key and passwords are in `secrets/` (git-ignored): **never commit or
  print its contents**.

## Building

- Stack: Gradle 8.11.1, AGP 8.7.3, Kotlin 2.1.0, Compose BOM 2024.12.01, JDK 17, `compileSdk`/`targetSdk` 35,
  `minSdk` 26. Versions in `gradle/libs.versions.toml`; they can be updated.
- **Usual flow:** push to `main` → Actions tab → APK in the `dev` release.
- Android Studio: File → Open → this folder → Run with the phone connected over USB (USB debugging on).
- Command line: `gradle assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
- On Android 13+, to enable accessibility for an app installed outside Play: Settings → Apps → Unreel → ⋮ →
  "Allow restricted settings".

## Roadmap

In `ROADMAP.md`: phases with tasks, "done when" criteria and a table of SocialLite features. When you finish a task,
tick it there (`[x]`) in the same commit. Start with Phase 0 (build, diagnostics, icon).

## Context and decisions

- `docs/research.md`: how SocialLite works, why iPhone was ruled out (no Screen Time/Family Controls without a Mac and
  a paid developer account) and why Android was chosen.
- `applicationId` = `com.unreel.app`. Changing it after a release breaks updates; if it changes, do it before the first
  public release.
- Planned distribution: APK on GitHub Releases, later F-Droid. Google Play is optional.

# Unreel

**Use Instagram and YouTube without Reels or Shorts.** A free and open-source (GPL-3.0) Android app, with no ads,
no accounts and no data sent anywhere.

Unreel doesn't replace Instagram or YouTube: it works **inside the official apps**. When you open the Reels or Shorts
viewer, Unreel takes you out of it. Everything else (messages, stories, posting, search, notifications) keeps working
as usual.

> Independent project, inspired by the features of SocialLite. It is not affiliated with SocialLite, Meta or Google
> and uses no code from any of them.

## Status

🚧 **v0.1 in development.** First version: blocks Reels (Instagram) and Shorts (YouTube).

Available in English and Spanish.

## How it works

Unreel uses Android's **accessibility service**, which lets an app read what's on screen and press buttons on the
user's behalf. We only use it for this:

1. Android notifies Unreel when the **Instagram or YouTube** screen changes. Unreel receives nothing from other apps
   (see `app/src/main/res/xml/unreel_accessibility_service.xml`).
2. If the current screen is the Reels or Shorts viewer (recognised by the internal IDs of those views), Unreel presses
   **back**.
3. Nothing is stored or sent. The only settings are stored on the phone itself.

Main code: `app/src/main/java/com/unreel/app/service/UnreelAccessibilityService.kt`.
Blocking rules: `app/src/main/java/com/unreel/app/rules/BlockRule.kt`.

## Install the development build (no computer needed)

Every change on `main` is built automatically on GitHub. From your Android phone:

1. Open the [`dev` release](../../releases/tag/dev) page and download `unreel-dev.apk`.
2. Open it and allow your browser to install apps from unknown sources if asked.
3. Open Unreel and turn on the service (see step 4 in the next section).

Later builds install over the previous one, without uninstalling.

## Build with Android Studio

Requirements: [Android Studio](https://developer.android.com/studio) (free, Windows/macOS/Linux) and an Android 8.0+
phone with a USB cable. No emulator needed.

1. In Android Studio: **File → Open** and choose this folder. Wait for "Gradle sync" to finish (the first time it
   downloads several GB).
2. On the phone, enable **Developer options** (Settings → About phone → tap "Build number" 7 times) and turn on
   **USB debugging** inside them.
3. Connect the phone, accept the debugging prompt and press ▶ **Run** in Android Studio.
4. On the phone, open Unreel → "Open accessibility settings" → Unreel → turn on.
   - On Android 13 or later the option may be **greyed out** ("restricted setting") because the app doesn't come from
     Google Play. Fix: Settings → Apps → Unreel → ⋮ menu → **Allow restricted settings**, then turn it on again.

## If blocking stops working: diagnostic mode

Instagram and YouTube change their internal IDs with some updates. To find the new ones:

1. In Unreel, turn on **Diagnostic mode**.
2. Open a Reel or a Short and come back to Unreel. You'll see the list of view IDs for that screen (they're also in
   Logcat with the filter `tag:UnreelDiag` if you use Android Studio), for example
   `com.instagram.android:id/clips_viewer_view_pager (androidx.viewpager.widget.ViewPager)`.
3. Find the one for the full-screen viewer, add it to `viewIds` in `BlockRule.kt` and open a *pull request*, or tap
   **Copy all** and paste it into an issue.

## Roadmap

Summary: block Reels and Shorts → Explore and videos received in messages → timer, Post Mode and Sleep Mode → hide the
feed, messages-only mode and Hard Mode → statistics → **filtered browser** like SocialLite → more networks.

Full details, with "done when" criteria and the comparison with SocialLite: [ROADMAP.md](ROADMAP.md).

## Contributing

Any help is welcome, especially updated view IDs for the rules and new translations (`app/src/main/res/values-<language>/strings.xml`).
Open an *issue* or a *pull request*.

## License

[GPL-3.0-or-later](LICENSE). You can use, study, modify and share Unreel. If you distribute a modified version, it
must also be free software under the same license.

# Unreel roadmap

Goal: bring SocialLite's features to Android, for free and as open source, and improve on them by working with the
native apps instead of the websites.

Each version has a task list and a **"Done when"**: what to check on a real phone before calling it finished. Versions
are ordered by priority, but the order can change.

Legend: `[ ]` to do · `[~]` in progress · `[x]` done

---

## Phase 0 — Infrastructure

Before adding features: the project must build, be easy to test and be published.

- [~] Project skeleton (Gradle, manifest, accessibility service, settings screen)
- [x] First successful build (GitHub Actions)
- [x] Add `LICENSE` with the official GPL-3.0 text
- [x] Create the public `Unreel` repository on GitHub and push the code
- [x] GitHub Actions: build the APK on every push and publish it to a development release downloadable from the phone
- [~] Fixed signing key for development builds, stored as a GitHub secret, so the app can be updated without
      uninstalling
- [~] Diagnostic mode visible **inside the app** (list of view IDs with a copy button), in addition to Logcat
- [x] English as the main language, with a Spanish translation
- [ ] App icon

**Done when:** the APK is downloaded from GitHub on the Android phone, installs over the previous version and the
diagnostic log can be read without a computer.

## v0.1 — Basic blocking

- [x] Block the Reels viewer on Instagram (goes back) — verified on a real phone 19/12/2026
- [x] Block the Shorts player on YouTube (goes back) — verified 18/12/2026
- [x] Cover the Reels and Shorts tabs so they can't be seen or tapped; tapping shows "Reels/Shorts are blocked"
- [ ] Verify and fix the view IDs with diagnostic mode (currently marked `TODO`)
- [ ] Check there are **no** false positives: YouTube home page with the Shorts row, Instagram feed with regular
      videos, stories, messages, profile

**Done when:** opening Reels or Shorts from the tab, a link or the home page always kicks you out, and the rest of the
apps work normally for a whole day.

## v0.2 — Cleaner Instagram

- [ ] Block **Explore** (the grid in the Search tab): opening the Search tab goes straight to "search for someone"
      (as if you had tapped the search bar), so no loose Reels are shown
- [ ] **Search results without Reels:** only accounts, places and other static results
- [ ] Two extra switches under each rule: "Block Reels/Shorts in search" and "Block Reels/Shorts in chats"
      (Instagram DMs and YouTube's chats)
- [ ] **Reel received in a message:** allow watching that Reel, but block swiping to the next one. Idea: remember that
      the previous screen was a chat and only block when the video changes.
- [ ] The same for a Short received on YouTube
- [ ] Unreel's own message when blocking (a short screen instead of the toast)
- [ ] Cover the Shorts row on the YouTube home page the same way

**Done when:** you can search for a person without seeing Explore, and watch a Reel sent by a friend without being
able to keep swiping.

## v0.3 — Time and breaks

- [ ] **Session timer:** visible counter while using Instagram or YouTube (floating layer from the accessibility
      service, `TYPE_ACCESSIBILITY_OVERLAY`)
- [ ] **Daily limit** per app, with a warning when reached
- [ ] **Post Mode:** pause all blocking for 10 minutes to post, with a countdown in a notification
- [ ] **Sleep Mode:** fully block the chosen apps between two times (e.g. 23:30–7:00)

**Done when:** you can post your own Reel using Post Mode and, at the set time, Instagram stays blocked until morning.

## v0.4 — Advanced controls

- [ ] **Hide the feed or suggestions** by covering them with a layer on top (other apps can't be modified, but we can
      draw over them)
- [ ] **Messages-only mode:** opening Instagram goes straight to messages and blocks everything else
- [ ] **Hard Mode:** make turning off Unreel or its blocks take effort (waiting, typing a sentence…)
- [ ] Optional greyscale while using those apps

**Done when:** with messages-only mode on, you can chat normally but can't see any other screen.

## v0.5 — Local statistics

- [ ] Time per app and per day, Reels/Shorts blocked, weekly trend
- [ ] Everything stored only on the phone (Room or DataStore), with an option to delete it

**Done when:** the statistics screen shows real data from a week of use.

## v0.6 — Filtered browser (like SocialLite)

For people who prefer not to have the native apps, or for networks whose app can't be controlled well.

- [ ] Instagram and YouTube tabs in a `WebView` inside Unreel
- [ ] CSS/JS rules to hide Reels, Shorts, Explore, suggestions and ads, plus URL redirects (`/reels/` → home,
      `/shorts/` → normal player)
- [ ] Separate sessions per account
- [ ] "Open in Unreel" option when the native app is opened

**Done when:** you can use all of Instagram inside Unreel (feed, messages, profile) without seeing a single Reel.

## Later

- [ ] More networks: TikTok (full block), Facebook, Snapchat (Spotlight), X and Reddit
- [ ] **Updatable rules** without releasing a new version (download from GitHub; needs the `INTERNET` permission,
      decision pending)
- [ ] More translations
- [ ] Publish on **F-Droid**
- [ ] Desktop browser extension with the same rules
- [ ] Parental controls (manage another phone's blocks)

## SocialLite features and where they land

| SocialLite | Unreel |
|---|---|
| No Reels or Shorts | v0.1 |
| No Explore | v0.2 |
| Watch a video someone sent you, without swiping on | v0.2 |
| Timer, limits | v0.3 |
| Post Mode (10 min) | v0.3 |
| Sleep Mode | v0.3 |
| Hide feed, suggestions, stories or comments | v0.4 |
| DMs-only mode | v0.4 |
| Hard Mode | v0.4 |
| Greyscale | v0.4 |
| Usage statistics | v0.5 |
| Browser with filtered websites | v0.6 |
| Multiple Instagram accounts | Already handled by the native app (in the filtered browser, v0.6) |
| YouTube background audio and PiP | Not planned (a YouTube Premium feature) |
| Instagram and Snapchat notifications | Already provided by the native app |
| AI post filtering | Not planned for now |
| More networks | Later |
| Parental controls | Later |

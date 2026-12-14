# Unreel: research and plan

_Free (GPL-3.0) clone of SocialLite. Last updated: 14/12/2026_

## 0. Chosen plan: an Android app (14/12/2026)

Decision: Unreel is an **Android app written in Kotlin** that blocks Reels and Shorts **inside the native apps** using
the accessibility service. It is developed on Windows and tested on a real Android phone. No Mac or paid account needed.

- **Advantage over SocialLite:** by using the native app, features the website lacks (uploading videos to stories,
  music, notifications) keep working, with no slowness or forced logouts.
- **Filtered browser (like SocialLite): planned for later** (see `ROADMAP.md`, v0.6).
- **Scrolless** (GPL-3.0, compatible with our license) is used only as a reference. It blocks short-video viewers and
  has timers, but lacks the rest of SocialLite's features. Any reused fragment must be credited.
- **Distribution:** APK on GitHub Releases and later F-Droid. Google Play is optional (one-time $25) and scrutinises
  apps that use accessibility closely.
- **Note for users:** on Android 13+, apps installed outside Google Play need "Allow restricted settings" before
  accessibility can be enabled.

## 0b. Ruled out: iPhone without a Mac

A native iOS app needs macOS and Xcode. Blocking with Screen Time (Family Controls) is only available with a paid
Apple Developer account: free accounts ("Personal Team") don't have that capability. The only no-Mac, no-cost option
on iPhone would be three pieces that don't require building an app:

| SocialLite feature | iPhone alternative without an app |
|---|---|
| Instagram/YouTube without Reels, Shorts, Explore or suggestions | A **userscript** (JS + CSS) run in Safari through the free, open-source *Userscripts* app (quoid/userscripts) |
| Block the native app and redirect | A **Shortcuts automation**: "When Instagram opens → open https://www.instagram.com in Safari" (or simply uninstall the native app) |
| Post Mode (10 minutes to post) | The shortcut asks "Post or browse?" and saves the time to a file; within 10 minutes it doesn't redirect (untested) |
| Time limits and Sleep Mode | iOS's built-in Screen Time (App Limits, Downtime) |
| YouTube background audio / PiP | Safari already supports PiP for web videos |
| Updatable rules | The userscript updates from GitHub (`@updateURL` / `@downloadURL`) |

This only works in Safari, not inside the native apps, which is why Android was chosen instead. The same userscript
idea could still become Unreel's desktop browser extension later.

## 1. Approach: "clean-room" clone

We don't use SocialLite's code, assets, texts or design. We reproduce **features** based on public information (App
Store, website, FAQ, reviews) and on our own inspection of Instagram and YouTube.

- The iOS app downloaded from the App Store is encrypted with Apple's DRM (FairPlay). Reading its binary would require
  decrypting it on a jailbroken iPhone, and circumventing that protection is illegal in the EU (Directive 2001/29/EC,
  art. 6) even for study purposes.
- Even if it could be read, copying its code into a GPL-3.0 project would infringe copyright and could take down the
  whole repository.
- The part that really matters (what to detect, hide and redirect) we can work out ourselves by inspecting the apps
  and websites.

## 2. What SocialLite does (inferred from public sources)

### Architecture on iPhone

| Piece | How it does it (inferred) | Apple technology |
|---|---|---|
| "Clean" Instagram/YouTube | Loads each network's **website** inside the app and hides parts with CSS/JS. A review noticed iOS offered the website's saved passwords at login, a sign it's a web view. | `WKWebView`, `WKUserScript`, `WKContentRuleList` |
| Blocking the native apps | Opening the real app shows a custom screen with an "Open in SocialLite" button. | Screen Time: `FamilyControls`, `ManagedSettings`, `ShieldConfiguration` and `ShieldAction` extensions |
| Choosing apps to block | The user picks them again in Apple's picker, because iOS doesn't let apps see what's installed. | `FamilyActivityPicker` |
| Sleep Mode, routines, Post Mode (10 min) | Scheduled blocks and temporary unlocks. | `DeviceActivity` (`DeviceActivityMonitor` extension) |
| Dynamic Island timer | Post Mode countdown. | `ActivityKit` (Live Activities) |
| Forced English | Version 1.2.1 fixed blocking on phones set to other languages by forcing English: its filters relied on UI text. | `Accept-Language` header / `hl=en` parameter |
| Multiple Instagram accounts | Up to 10 accounts. | One `WKWebsiteDataStore(forIdentifier:)` per account (iOS 17+) |
| YouTube in the background and PiP | Option to keep the audio, use PiP or stop when leaving. | `AVAudioSession` (.playback), `WKWebView` PiP |
| Instagram/Snapchat notifications (beta) | Require **logging in again** to enable them; probably a server of theirs checks your account. | Push (APNs) + server |
| Hard Mode | Turning it off requires challenges: typing a passage without mistakes, drawing, multiplying and waiting 60 s. | Custom logic |

### What it looks like inside the app

**Instagram:** bottom bar with Home, Search, Messages and Profile, no Reels. Search has no Explore grid. Regular feed
videos play. A Reel received in a DM can be watched, but swiping to the next shows a blank one and returns to the chat.
Known gap: Reels posted on big accounts' profiles play as regular posts.

**YouTube:** bottom bar with Home and You, no Shorts. The home page is empty until you search. Search and channels work.

### Settings

- Always on (can't be turned off): block Reels and block Shorts.
- Free: hide ads and suggestions, greyscale, scroll reminders, session timer, no autoplay, search-only mode, hide
  recommended videos and comments on YouTube, remove adult content.
- Paid (Pro): hide comments, stories or the whole feed, DMs-only mode, account switching, dark mode, YouTube ad
  blocker, scheduled downtime, widgets and favourites.
- Price: $9.99/month or $29.99/year according to their website; the App Store lists more plans, including family ones.

### Weak points according to reviews (our opportunities)

- Slowness, logouts and broken features, because Instagram runs as a website.
- No uploading videos to posts or stories, no Close Friends, photo editing or music.
- Some users stopped getting DM notifications while the native app was blocked.
- Privacy: the App Store label lists identifiers used for tracking, and their policy says they collect which platforms
  you open. Unreel: zero analytics and zero servers.

## 3. Reference: native iOS architecture (would need a Mac + paid account)

Kept in case iOS is ever revisited.

```
App (SwiftUI)
├── Tabs: Instagram | YouTube | Settings
├── WebContainer (WKWebView, one data store per account)
│   ├── Rules engine: loads rules/*.json
│   │   ├── CSS that hides elements       → WKUserScript (at document start)
│   │   ├── JS: MutationObserver + pushState watcher for URL changes without reload
│   │   ├── URL redirects                 → WKNavigationDelegate (/reels/ → /, /shorts/ → /watch)
│   │   └── Request blocking (ads)        → WKContentRuleList
│   └── Forced English so selectors stay stable
├── Screen Time extensions
│   ├── ShieldConfiguration: custom screen over the native app
│   ├── ShieldAction: "Open in <our app>" button
│   └── DeviceActivityMonitor: schedules, Sleep Mode, Post Mode
└── (later) Live Activity, widgets
```

**Why rules should live apart from the code:** Instagram and YouTube change often. If rules are downloaded from GitHub,
a filter can be fixed with a commit, without waiting for a new app release, and anyone can propose fixes. The same idea
applies to Unreel on Android ("updatable rules" in the roadmap).

## 4. iOS requirements and obstacles (for reference)

1. **A Mac is required.** Xcode only runs on macOS, and Screen Time extensions must be native (Swift).
2. **Apple Developer account ($99/year)**, needed for Screen Time and for publishing.
3. **Family Controls (Distribution) entitlement.** Apple approves it manually, for the app and for every extension.
   Many developers on Apple's forums report waiting weeks without a reply.
4. **Known limitation:** according to Apple's forums there is no official way to open your own app directly from the
   shield screen's button.
5. **App Store review.** Apple may reject apps that only wrap third-party websites.
6. **Networks' terms of use.** Meta and Google may consider modifying their websites a breach of their terms. YouTube
   background audio is a YouTube Premium feature: the riskiest part.
7. **Free distribution outside the App Store.** EU alternative marketplaces (e.g. AltStore PAL) also require a
   developer account and Apple's notarisation.

## Sources

- SocialLite on the App Store: https://apps.apple.com/app/id6757661674
- Website, pricing and FAQ: https://sociallite.app/ · https://sociallite.app/pricing/ · https://sociallite.app/faq/
- Detailed review (HabitDoom): https://habitdoom.com/blog/sociallite-review
- Apple forums on Family Controls: https://developer.apple.com/forums/tags/family-controls
- Open-source references: Scrolless (https://github.com/DuarteBarbosaDev/Scrolless), AntiReels
  (https://github.com/mxmxmarexmxm/AntiReels)

<p align="center">
  <img src="docs/assets/logo.svg" width="104" alt="Photidy logo">
</p>

<h1 align="center">Photidy</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
A quiet, privacy-first photo organizer for Android.</p>

<p align="center">
  <b>English</b> ·
  <a href="docs/README.zh-CN.md">简体中文</a> ·
  <a href="docs/README.zh-TW.md">繁體中文</a> ·
  <a href="docs/README.de.md">Deutsch</a> ·
  <a href="docs/README.ja.md">日本語</a> ·
  <a href="docs/README.ko.md">한국어</a> ·
  <a href="docs/README.es.md">Español</a> ·
  <a href="docs/README.fr.md">Français</a> ·
  <a href="docs/README.it.md">Italiano</a>
</p>

<p align="center">
  <a href="https://github.com/Foldable-Time/Photidy/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Foldable-Time/Photidy?label=release&color=6b8f7a"></a>
  <a href="https://github.com/Foldable-Time/Photidy/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/Foldable-Time/Photidy?color=6b8f7a"></a>
  <a href="LICENSE"><img alt="License: MIT + NO CLAUDE (MITNC-1.0)" src="https://img.shields.io/badge/license-MIT%20%2B%20NO%20CLAUDE%20(MITNC--1.0)-6b8f7a"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-6b8f7a">
  <img alt="Kotlin + Compose" src="https://img.shields.io/badge/Kotlin-Compose-6b8f7a">
  <img alt="On-device" src="https://img.shields.io/badge/privacy-on--device-6b8f7a">
  <img alt="Languages" src="https://img.shields.io/badge/languages-9-6b8f7a">
</p>

<p align="center">
  <a href="#-download">📥 Download</a> ·
  <a href="#-what-it-does">✨ Features</a> ·
  <a href="#-privacy-and-permissions">🔒 Privacy</a> ·
  <a href="#-faq">❓ FAQ</a> ·
  <a href="#-for-developers">🧑‍💻 Developers</a>
</p>

---

Photidy never nags you to empty your camera roll ☕️ It turns “keep or let go?” into a comfortable swipe, hides the boring parts — duplicates, screenshots, burst shots — in the background, and leaves deletion and album moves to Android's own confirmation dialogs. No account, no ads, no subscription. Your photos stay on your device.

<p align="center">
  <img src="docs/assets/screenshots/organizer.png" width="190" alt="Phone: swipe to tidy">
  <img src="docs/assets/screenshots/foldable-home.png" width="320" alt="Foldable: home">
  <img src="docs/assets/screenshots/tablet-timeline.png" width="390" alt="Tablet: timeline">
</p>

<p align="center"><sub>📱 Phone · 📖 Foldable · 💻 Tablet — one calm layout that adapts to every screen</sub></p>

<p align="center">
  <img src="docs/assets/screenshots/timeline.png" width="180" alt="Timeline">
  <img src="docs/assets/screenshots/review.png" width="180" alt="Deletion list">
  <img src="docs/assets/screenshots/insights.png" width="180" alt="Insights">
  <img src="docs/assets/screenshots/settings.png" width="180" alt="Settings">
</p>

<p align="center"><sub>🗓️ Timeline · 🗑️ Deletion list · 📊 Insights · 🎨 Seven visual styles</sub></p>

<p align="center">
  ⭐ <b>Enjoying Photidy?</b> Give the project a star — it helps more people find a quiet photo organizer, and <a href="#-contributing">new contributors are always welcome</a>.
</p>

## 📥 Download

Grab the latest `Photidy-x.y.z.apk` from **[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)**.

| Item | Details |
| --- | --- |
| 📱 Android | Android 10 (API 29) and above |
| 📦 Package | One universal APK for arm64-v8a / armeabi-v7a / x86 / x86_64 |
| 🚀 First launch | Grant photo access to tidy your own photos |
| 💚 Price | Free forever. No account, ads or in-app purchases |

Installing:

1. Download the APK on your phone.
2. If Android asks, allow your browser or file manager to install apps from unknown sources.
3. Launch Photidy and allow photo access when prompted. Your photos stay entirely on your device.

> Official builds are signed with the project key. If a build has no signing secrets configured, its file name ends with `-debug-signed` and is meant for testing only.

## ✨ What it does

### 👆 Tidy

- ⬅️ **Four-way swipes**: left for the delete list, right to keep, up to favourite, down to pick an album. Actions and thresholds are configurable.
- 🍃 **Only unorganized photos by default**: opening the same album again does not start from scratch; switch back to all photos in Filters.
- 🗂️ **Batch selection**: skip the swiping and keep or flag many photos at once in a grid.
- 🕘 **Recent filters**: the last three starting filters are remembered and can be reused with one tap.
- 🧭 **Leave and re-pick anytime**: go back to Filters from the organizer to change albums or sort order, including random order.
- ↩️ **Undo**: take back a swipe immediately; anything in the delete list can be restored before deletion.

### 🖼️ Browse and search

- 🗓️ **Timeline**: switch between month and day grouping, with a scrubber on the right edge that jumps straight to any month or day (drag to browse, release to land). Undated photos get their own group.
- 🔍 **Search**: search by file name, album name, date (such as `2026-11`) or picture content. With the optional local AI on, words like “cat”, “beach” or “car” find matching photos, with synonyms in 9 languages.
- ❤️ **Favourites**: browse what you loved, or tidy only favourites.
- 🔎 **Photo detail**: open any photo full screen with pinch-to-zoom, double-tap zoom and panning.
- 🔁 **Choose your albums**: pick which device albums Photidy tidies in Settings; your selection survives restarts.
- 💫 **Swipe feel**: each direction shows a clear coloured border and a matching action icon on the photo (delete, keep, favourite, album), then the card slides away cleanly — no gimmicks, with one short vibration per swipe that can be turned off in Settings.

### 🧠 Smart tidying

- 🏷️ **Metadata filters**: screenshots, bursts, long videos, large files and likely duplicates. Everything reads only file name, size, resolution and capture time — no network (only near-duplicate detection decodes a tiny local thumbnail for its hash).
- 👯 **Duplicate comparison**: groups exact copies by size and resolution, and computes a 64-bit perceptual hash on device to catch resized or recompressed near duplicates. Favourites win, then the newest shot; the rest can be flagged in one tap, with in-place undo.
- 🤖 **Optional on-device AI**: three model tiers (about 4 / 6 / 8 MB, Balanced by default) label photos with 36 friendly categories. The first run scans the whole library in the background; later runs only handle new photos, and switching tiers re-labels everything with the new model. Inference stays on the device, and the model can be deleted at any time.
- 📊 **Insights**: composition ring, monthly distribution, storage usage, largest albums, and space reclaimable from the delete list and duplicates.

### 🎨 Look and language

- 🌗 **Seven visual styles**: Swiss Minimal, Liquid Glass (soft translucent material with gentle highlights), Fluid Cloud, Editorial, Neo-Brutalist, Doraemon and Detective Conan. Every style has its own palette and switches instantly, with no decorative motion.
- 🌙 **Dark mode**: follow system, light or dark.
- 🫧 **Calm by default**: no animated buttons, tabs or decorative effects — only short bar and card transitions that respect the system “reduce motion” setting.
- 🌍 **9 languages**: Simplified Chinese, Traditional Chinese, English, Deutsch, 日本語, 한국어, Español, Français, Italiano. The app language can differ from the system language.

## 🔒 Privacy and permissions

> **No sign-up, no uploads, no ads, no analytics or crash-reporting SDKs.** The only network request downloads the optional local AI model.

| Permission | Why |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Read photos and videos on Android 13+ |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Support “select photos only” on Android 14+ |
| `READ_EXTERNAL_STORAGE` | Read photos on Android 10–12 |
| `INTERNET` | Download the optional AI model only |
| `VIBRATE` | Optional swipe haptics only; can be turned off in Settings |

If permission is denied or only some photos are shared, the app says so explicitly instead of showing an empty library or a wrong count.

Photidy never edits files directly. Deletions and album moves are queued in the UI, then confirmed through Android's system dialog one at a time; the app updates its state and rescans only after the system reports success. Photos in the system trash can still be restored within Android's window, and the delete-list screen shows how many are restorable and for how many days.

Smart filters use metadata only; near-duplicate detection decodes a tiny (9×8) local thumbnail to compute the perceptual hash, and the result never leaves the device. Local AI inference happens entirely on the device, and the model lives in the app's private storage — uninstalling the app removes it.

## ❓ FAQ

**Are my photos uploaded anywhere?** 🌐
No. There is no upload code path. The only network request fetches the optional AI model file.

**Can a deleted photo be restored?** 🗑️
Deletion goes through the Android system trash. Whether it can be restored depends on the OS version and the remaining time; Photidy shows the days left in the delete list, and the system gallery's trash works too.

**Why does Photidy need photo permission?** 🔐
Reading a library requires it. You may grant access to only some photos; the app works within what it can see and explains the state.

**Does it work on Android 10?** 📱
Yes. Tidying, browsing, search, favourites and insights all work. System-confirmed deletion and album moves require Android 11+; on older versions the app records the plan without touching files.

**Can I skip the AI feature?** 🤖
Yes, it is off by default. Nothing is downloaded until you enable it, and every other smart filter relies on metadata only.

**Why “unknown source” when installing?** ⚠️
The APK comes straight from GitHub Releases, not an app store, so Android asks for a one-time confirmation.

## ⚠️ Known limitations

- On Android 14+ with “select photos only”, Photidy can only see and tidy the photos you shared; the rest stay hidden from every screen.
- Deletion goes through Android's system trash. Restoring within the system window depends on the Android version and system settings.
- A library scan covers up to 20,000 photos and 200 albums; anything beyond that is not loaded.
- Album moves need Android 11+ and a writable system album; on Android 10 the move is recorded as a plan only.

## 🧑‍💻 For developers

Build instructions, module boundaries, design tokens and the release pipeline are documented in **[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)** (Chinese):

- 🛠️ Requirements, build and test commands
- 🧱 Module layout and dependency direction
- 🎨 Design system and motion rules
- 🔐 Signing, `dev → main` release flow and GitHub Actions

## 🤝 Contributing

**New contributors are welcome!** Whether it is code, a new language, a visual style, documentation or a thoughtful bug report, you can help make Photidy better 🎉

If Photidy is useful to you, please consider giving it a [⭐ star on GitHub](https://github.com/Foldable-Time/Photidy/stargazers) — stars help others discover the project and keep it moving.

Please read [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) and [.trae/rules/project_rules.md](.trae/rules/project_rules.md) first — module boundaries, privacy rules and tests are mandatory.

- 🌿 Land features and fixes on `dev`, never push straight to `main`
- 🧪 Session engine, filters, stats, duplicates and timeline changes need unit tests
- 🚫 No analytics SDK, no photo uploads, no unnecessary permissions

## 📄 License & organization

Photidy is released under the **[MIT + NO CLAUDE License (MITNC-1.0)](LICENSE)** © 2026 Foldable Time.

It grants MIT-style permissions to everyone except **Anthropic, PBC** and its affiliates — including Claude, Claude Code and related crawlers, training and evaluation pipelines. See [LICENSE](LICENSE) for the full text.

Photidy is maintained by [Foldable Time](https://github.com/Foldable-Time), an open-source organization that believes good tools should be quiet, free and privacy-respecting: no tracking, no subscriptions, and your photos never leave your device. Visit our organization page for more projects, or help improve Photidy through issues and pull requests.

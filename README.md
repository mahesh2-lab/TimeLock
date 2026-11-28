<p align="center">
  <img src="docs/assets/banner.jpg" alt="TimeLock — On-device daily app limits for Android" width="100%" />
</p>

<p align="center">
  <strong>Reclaim your attention. Zero cloud, zero ads, zero distractions.</strong>
</p>

<p align="center">
  <a href="#overview">Overview</a> &middot;
  <a href="#screens">Screens</a> &middot;
  <a href="#features">Features</a> &middot;
  <a href="#privacy--permissions">Privacy</a> &middot;
  <a href="#quick-start">Quick Start</a>
</p>

---

## Overview

Most screen-time apps are easy to bypass, harvest telemetry, or push paid subscriptions. **TimeLock** is built differently: a clean, no-nonsense Android app that puts strict daily limits on distracting apps and enforces them directly on your device.

- **100% Offline** &mdash; No `INTERNET` permission requested. Your usage data never leaves your phone.
- **Accurate Tracking** &mdash; Tracks foreground screen time to the second.
- **Tough to Cheat** &mdash; Strict Mode and PIN protection keep you honest when willpower fades.
- **Calm Interface** &mdash; Material 3 design crafted to help you put your phone down, not keep you browsing.

---

## Screens

<p align="center">
  <img src="docs/assets/showcase.png" alt="TimeLock on Android: Home, Set Limit, Usage Stats, Settings" width="100%" />
</p>

<details>
<summary><strong>View individual screen captures</strong></summary>

| Home Dashboard | Choose App | Set Daily Limit | Usage Stats | Settings |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/assets/screen_home.png" width="170" alt="Home" /> | <img src="docs/assets/screen_choose_app.png" width="170" alt="Choose App" /> | <img src="docs/assets/screen_set_limit.png" width="170" alt="Set Limit" /> | <img src="docs/assets/screen_stats.png" width="170" alt="Stats" /> | <img src="docs/assets/screen_settings.png" width="170" alt="Settings" /> |

</details>

---

## Features

### Custom Daily Budgets
Pick any app and assign a daily limit in minutes or hours with one-tap presets (`5m`, `15m`, `30m`, `1h`, `2h`). Choose active days (e.g. weekdays only) so your limits fit your routine.

### Heads-Up Warnings
Gentle, configurable notifications alert you at **5 minutes** and **1 minute** remaining so you aren't abruptly cut off in the middle of something important.

### Full-Screen Lockout
When your daily budget runs out, TimeLock instantly takes over the foreground with a calm countdown showing exactly when the limit resets.

### Strict Mode & PIN Lock
Need accountability? Lock limit edits and settings behind a salted SHA-256 PIN. Enable Strict Mode to prevent raising, pausing, or removing limits once exhausted.

### Meaningful Stats & Streaks
See where your time went with clean daily, weekly, and monthly insights&mdash;plus streak milestones that celebrate the hours you took back.

---

## Privacy & Permissions

TimeLock has **no network access**. Permissions are used strictly for local device control:

| Permission | Why It's Needed |
| :--- | :--- |
| **Accessibility Service** | Detects when a limited app comes to the foreground to run the timer. |
| **Display over other apps** | Overlays the block screen the moment your limit runs out. |
| **Notifications** | Sends the 5-minute and 1-minute reminder alerts. |
| **Ignore Battery Optimizations** | Ensures the timer doesn't get killed while tracking in the background. |

---

## Quick Start

### Download & Install
Grab the latest release APK directly:

```bash
adb install -r TimeLock.apk
```

### Build from Source
Requires Android Studio or the Android SDK (API 35+), JDK 11+:

```bash
# Clone the repository
git clone https://github.com/mahesh2-lab/TimeLock.git
cd TimeLock

# Build debug APK
./gradlew assembleDebug
```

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

### 📸 Real Device Screen Captures

#### Core Dashboard & Budget Management
| Home Dashboard | Choose App | Set Daily Limit | Usage Stats | Settings |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/assets/screen_home.png" width="170" alt="Home Dashboard" /> | <img src="docs/assets/screen_choose_app.png" width="170" alt="Choose App" /> | <img src="docs/assets/screen_set_limit.png" width="170" alt="Set Limit" /> | <img src="docs/assets/screen_stats.png" width="170" alt="Usage Stats" /> | <img src="docs/assets/screen_settings.png" width="170" alt="Settings" /> |

#### Setup, Security & Enforced Lockout
| Onboarding | Permissions Setup | Full Lockout Overlay | Partner / Friend | PIN Keyguard | Notifications |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="docs/assets/screen_onboarding.png" width="160" alt="Onboarding" /> | <img src="docs/assets/screen_permissions.png" width="160" alt="Permissions Setup" /> | <img src="docs/assets/screen_block.png" width="160" alt="Lockout Overlay" /> | <img src="docs/assets/screen_add_friend.png" width="160" alt="Accountability Partner" /> | <img src="docs/assets/screen_pin.png" width="160" alt="PIN Keyguard" /> | <img src="docs/assets/screen_notifications.png" width="160" alt="Notifications" /> |

---

### Detailed Screen Catalog

TimeLock features 12 dedicated screens designed to deliver a complete, seamless, and distraction-free app limit & accountability experience:

### 1. App Onboarding & Setup

- **Splash Screen** (`SplashScreen.kt`)
  - Smooth animated startup branding that evaluates initial setup state and automatically routes users to Onboarding, Permissions setup, or the Home Dashboard.
- **Onboarding Screen** (`OnboardingScreen.kt`)
  - Guided first-time onboarding walkthrough introducing core value propositions: 100% offline privacy, friction-based daily budgets, strict mode, and accountability partners.
- **Permissions Setup Screen** (`PermissionsScreen.kt`)
  - Interactive permissions hub with live status indicators and direct Android system settings shortcuts for Accessibility Service, Display Over Other Apps (Overlay), Usage Stats, Notifications, and Battery Optimization exemption.

### 2. Main Navigation & Dashboard

- **Home Dashboard Screen** (`HomeScreen.kt`)
  - Central hub displaying daily screen time progress, active app limits list with quick pause/resume toggles, streak counter, total time saved, and notification bell shortcut.
- **Usage Stats & Analytics Screen** (`StatsScreen.kt`)
  - In-depth screen time analytics featuring daily, weekly, and monthly usage charts, top used restricted apps, streak milestones, and habit insights.
- **Settings Screen** (`SettingsScreen.kt`)
  - Master configuration screen for Strict Mode toggles, Security PIN management, Accountability Partner pairing, dark/light theme preferences, permissions status link, and update checks.

### 3. Budget & Limit Management

- **Choose App Screen** (`ChooseAppScreen.kt`)
  - Searchable directory of all installed applications on the device with search filtering, system apps toggle, high-performance icon caching, and current limit status badges.
- **Set Daily Limit Screen** (`SetLimitScreen.kt`)
  - Fine-tuned daily budget editor featuring a time duration slider, one-tap preset buttons (`5m`, `15m`, `30m`, `1h`, `2h`), active schedule selector (weekdays, weekends, custom days), and strict mode rules.

### 4. Security & Accountability

- **PIN Security Screen** (`PinScreen.kt`)
  - Keyguard screen for setting, verifying, and entering a salted SHA-256 security PIN to lock settings, limit modifications, or app uninstalls when Strict Mode is enabled.
- **Add Friend / Accountability Partner Screen** (`AddFriendScreen.kt`)
  - Peer accountability hub allowing users to pair with an accountability partner via QR code scanner/generator, manage friends list, and exchange cryptographically signed time extension requests.
- **Notification & Request Center Screen** (`NotificationScreen.kt`)
  - Centralized alert history logging limit warning notifications, time extension requests sent/received from accountability partners, and partner approval responses.

### 5. Enforced Lockout

- **Full-Screen Lockout Overlay (Block Screen)** (`BlockScreen.kt` / `BlockActivity.kt`)
  - Full-screen takeover screen presented the instant an app limit is exhausted. Features a breathing circular countdown timer to the midnight reset, randomized motivational quote pool, close app action button, and accountability partner "Need extra time?" request dialog.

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

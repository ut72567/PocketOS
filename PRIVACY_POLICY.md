# PocketOS Privacy Policy

**Last updated:** December 2026  
**Developer:** Shivansh Ranjan Tripathi  
**Associated Organisation:** XNEON Technologies ([https://xneon.store](https://xneon.store))

## 1. Overview

PocketOS is a free, open-source, offline-first personal productivity workspace for Android. Your privacy and local data ownership are fundamental to the application.

## 2. Data Collection & Storage

- **No Personal Data Collection:** PocketOS does not collect, sell, rent, or transmit your personal notes, tasks, saved items, or reminders to any external server.
- **Local Storage Only:** All workspace records are stored exclusively on your device inside a local Room (SQLite) database and Jetpack DataStore preferences.
- **No Accounts Required:** PocketOS does not require registration, login, or cloud synchronization.
- **No Ads or Analytics:** PocketOS contains no advertising networks, tracking SDKs, crash telemetry uploaders, or behavioural analytics.

## 3. Backups (`.pocketbackup`)

- Backups are initiated manually by you using Android's Storage Access Framework.
- PocketOS writes `.pocketbackup` files only to the destination you select.
- You may optionally protect backups with a password using AES-256-GCM encryption; PocketOS does not store or recover backup passwords.

## 4. Permissions Used

PocketOS requests only the permissions required for user-facing features:

- **`POST_NOTIFICATIONS` (Android 13+):** Used solely to display notifications for reminders you explicitly schedule.
- **`SCHEDULE_EXACT_ALARM` (Android 12+):** Used optionally to trigger scheduled reminders at the exact chosen time. If not granted, PocketOS falls back to standard battery-aware scheduling.
- **`RECEIVE_BOOT_COMPLETED`:** Used to re-register your active reminders with Android's `AlarmManager` after a device restart.
- **`INTERNET` & `ACCESS_NETWORK_STATE`:** Used strictly to load the optional Buy Me a Coffee button image on the About screen and to check network connectivity before opening external GitHub issue forms in your browser. All core features work 100% offline.

## 5. External Links

When you tap links in Saved Items or the About screen (such as LinkedIn, Instagram, X, XNEON Technologies, Buy Me a Coffee, or GitHub issue forms), PocketOS hands off the URL to your device's external browser via standard Android intents. Any interaction on those external websites is governed by their respective privacy policies.

## 6. Contact & Source Code

PocketOS is open-source under the MIT License, allowing anyone to inspect how data and permissions are handled. You can raise questions or issues via the repository's issue tracker once configured, or reach the developer via the links in the About section.

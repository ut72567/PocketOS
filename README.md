# PocketOS

**Your digital life. One place.**

PocketOS is a free, open-source, privacy-first personal digital workspace for Android. It brings together everyday productivity tools—notes, tasks, saved links and snippets, reminders, global search, and portable local backups—without mandatory accounts, advertisements, subscriptions, or tracking.

---

## Core Principles

- **Free & Open-Source** under the MIT License
- **Offline-First & Local Data Ownership** — your data stays on your device
- **Zero Ads & Zero Tracking** — no analytics SDKs or telemetry
- **No Mandatory Accounts** — start using immediately after installation
- **Transparent Permissions** — every permission has a clear, documented purpose

---

## Main Features

- **Home Dashboard**: Personalised greeting, current date, quick access workspace cards, upcoming reminders, recently modified items, and shortcuts.
- **Notes**: Create, edit, and delete notes with automatic saving, pinning, folder organisation, tags, search, and creation/modification timestamps.
- **Tasks & To-Do Lists**: Manage tasks with completion tracking, priority levels (`Low`, `Medium`, `High`, `Urgent`), due dates, categories, filtering (`All` / `Pending` / `Completed`), and search.
- **Reminders**: Real local notifications powered by `AlarmManager` and Android notification channels, with one-time/daily/weekly repeat schedules, boot-completed rescheduling, notification action support, and clear permission handling.
- **Saved Items**: Store website URLs, text snippets, and references with categories, search, clipboard copying, and external browser intent launching.
- **Global Search**: Unified search across notes, tasks, saved items, and reminders with type filtering.
- **Backup & Restore (`.pocketbackup`)**: Export all workspace data using Android's Storage Access Framework with optional AES-256-GCM password encryption, SHA-256 integrity validation, preview summaries, and confirmation before destructive restore.
- **Themes**: Light, Dark, and System default Material 3 themes.
- **About & Issue Reporting**: Developer profile links, associated organisation (`XNEON Technologies`), voluntary Buy Me a Coffee support, and structured Bug Report / Feature Request forms with GitHub issue integration.

---

## Technology Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose & Material 3
- **Architecture**: MVVM + Clean Architecture (`core`, `domain`, `data`, `feature`, `ui`)
- **Database**: Room (`PocketDatabase`)
- **Preferences**: Jetpack DataStore Preferences
- **Dependency Injection**: Hilt
- **Async & Concurrency**: Kotlin Coroutines & Flow
- **Scheduling**: `AlarmManager`, `BroadcastReceiver`, Android Notification Channels
- **Navigation**: Navigation Compose
- **Image Loading**: Coil
- **Serialization**: `kotlinx.serialization`
- **Testing**: JUnit 4, Kotlinx Coroutines Test, Compose UI Testing
- **Minimum SDK**: Android 8.0 (API 26)

---

## Installation & Build Instructions

### Prerequisites

- Android Studio Hedgehog / Koala or newer (with JDK 17)
- Android SDK Platform 36 and Build Tools 35.0.0

### Building with Android Studio

1. Clone or open the project directory in Android Studio.
2. Allow Gradle to sync dependencies.
3. Select the `debug` build variant and run on an emulator or physical Android device (Android 8.0+).

### Building from the Command Line

**Debug APK:**

```bash
gradle assembleDebug
# Or generate a wrapper first with `gradle wrapper`:
./gradlew assembleDebug
```

The generated debug APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

### Building with GitHub Actions (Recommended CI)

This repository includes pre-configured GitHub Actions workflows under `.github/workflows/`:

- **`.github/workflows/android-ci.yml`**: Runs `testDebugUnitTest`, `lintDebug`, and `assembleDebug` on pushes/PRs to `main` or `master` (or manually via **Actions → Android CI → Run workflow**) and uploads `PocketOS-debug-apk` (`app-debug.apk`).
- **`.github/workflows/android-release.yml`**: Builds the release APK on version tags (`v*`) or manual dispatch.

**Unit Tests:**

```bash
gradle testDebugUnitTest
```

**Release APK / App Bundle:**

1. Configure your release signing keystore in `app/build.gradle.kts` (or via environment properties—never commit keystores or secrets).
2. Run:

```bash
gradle assembleRelease
# or
gradle bundleRelease
```

---

## GitHub Repository Configuration

To enable direct browser pre-filling for Bug Reports and Feature Requests from the in-app About screen, set your verified repository URL in:

[`app/src/main/java/com/pocketos/app/core/config/AppConfig.kt`](app/src/main/java/com/pocketos/app/core/config/AppConfig.kt)

```kotlin
const val GITHUB_REPOSITORY_URL: String = "https://github.com/<owner>/<repo>"
```

---

## Screenshots

*Add screenshots of the Dashboard, Notes, Tasks, Reminders, Saved Items, and About screens in `docs/screenshots/` once captured from a device or emulator.*

---

## Contributing

Contributions, bug reports, and feature ideas are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request or issue.

---

## Privacy

PocketOS stores all workspace data locally on your device. Read [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for complete details on data ownership and permissions.

---

## License

PocketOS is licensed under the **MIT License**. See [LICENSE](LICENSE) for the full text.

---

## Developer

**Shivansh Ranjan Tripathi**

- [LinkedIn](https://www.linkedin.com/in/shivansh-ranjan-tripathi-b4211439a?utm_source=share_via&utm_content=profile&utm_medium=member_android)
- [Instagram](https://www.instagram.com/shivanshranjantripathi?avpt=dmZqZHZ5bnlyMTRw)
- [X (Formerly Twitter)](https://x.com/ShivanshRanjanT)

### Other Organisations

- **XNEON Technologies** — [https://xneon.store](https://xneon.store)

---

## Support PocketOS Development

PocketOS is built with the aim of providing a useful, privacy-friendly and accessible digital workspace. If you appreciate the project and want to support its continued development, you can optionally buy the developer a coffee. Your support is voluntary and helps motivate future improvements.

<a href="https://www.buymeacoffee.com/shivanshrt" target="_blank"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" style="height: 60px !important;width: 217px !important;" ></a>

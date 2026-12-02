PocketOS

Your digital life. One place.

PocketOS is a free, open-source, privacy-first personal digital workspace for Android. It brings your everyday productivity essentials together in one application — notes, tasks, saved links and snippets, reminders, global search, and portable backups.

Designed around simplicity, privacy, and local data ownership, PocketOS works without mandatory accounts, advertisements, subscriptions, or tracking.

---

✨ Core Principles

PocketOS is built around five fundamental principles:

- Free & Open-Source — Released under the MIT License.
- Privacy First — No analytics SDKs, advertising libraries, or telemetry.
- Offline-First — Core workspace functionality operates locally on your device.
- Data Ownership — Your workspace data belongs to you and can be exported through portable backups.
- No Mandatory Accounts — Start using PocketOS immediately without registration or cloud accounts.

---

🚀 Features

🏠 Home Dashboard

A central workspace providing:

- Personalised greetings and current date.
- Overview of notes, tasks, saved items, and reminders.
- Quick-access shortcuts.
- Upcoming reminders.
- Recently modified content.

📝 Notes

A simple yet organised note-taking experience.

- Create, edit, and delete notes.
- Automatic saving.
- Pin important notes.
- Organise notes using folders and tags.
- Search through your notes.
- View creation and modification timestamps.

☑️ Tasks & To-Do Lists

Manage everyday activities and stay organised.

- Create, edit, and delete tasks.
- Track task completion.
- Four priority levels: "Low", "Medium", "High", and "Urgent".
- Set due dates and categories.
- Filter tasks by "All", "Pending", and "Completed".
- Search existing tasks.

⏰ Reminders

A local reminder system designed to keep you informed.

- Schedule one-time reminders.
- Configure daily and weekly repeating reminders.
- Local notifications using Android "AlarmManager".
- Notification channels.
- Reschedule reminders after device reboot.
- Notification action support.
- Dedicated notification permission handling.

🔖 Saved Items

Keep useful information in one accessible library.

Supported item types:

- Website URLs.
- Text snippets.
- References.

Additional capabilities:

- Categorisation and filtering.
- Search saved content.
- Copy text to clipboard.
- Open website links using external browser intents.

🔍 Global Search

Find information across your entire workspace.

Search through:

- Notes.
- Tasks.
- Saved items.
- Reminders.

Includes type-based filtering for more focused results.

🔐 Backup & Restore

Your data should never be locked inside an application.

PocketOS provides a portable backup system using the ".pocketbackup" format.

Features include:

- Export notes, folders, tags, tasks, saved items, and reminders.
- Import previously created backups.
- Optional AES-256-GCM password encryption.
- SHA-256 integrity validation.
- Backup preview summaries.
- Confirmation before destructive restore operations.
- Android Storage Access Framework integration.

🎨 Appearance & Personalisation

Choose an appearance that suits your device.

Available themes:

- Light Mode.
- Dark Mode.
- System Default.

Built with Material 3 design principles.

ℹ️ About & Support

The About section provides:

- Developer information.
- Social profile links.
- Associated organisation information.
- MIT License information.
- Voluntary Buy Me a Coffee support.
- Bug reporting and feature request forms.
- GitHub issue integration.

---

🛠️ Technology Stack

PocketOS is developed using modern Android development technologies.

Component| Technology
Programming Language| Kotlin
UI Framework| Jetpack Compose
Design System| Material 3
Architecture| MVVM + Clean Architecture
Database| Room ("PocketDatabase")
Preferences| Jetpack DataStore
Dependency Injection| Hilt
Asynchronous Operations| Kotlin Coroutines & Flow
Navigation| Navigation Compose
Scheduling| Android AlarmManager
Background Events| BroadcastReceiver
Notifications| Android Notification Channels
Image Loading| Coil
Serialization| kotlinx.serialization
Unit Testing| JUnit 4
Coroutine Testing| Kotlinx Coroutines Test
UI Testing| Compose UI Testing

Project Architecture

The application follows a modular, layered architecture designed to maintain separation of concerns and improve maintainability.

Main architectural areas:

- "core" — Shared utilities and application-level components.
- "domain" — Business logic and domain models.
- "data" — Data sources, persistence, and repository implementations.
- "feature" — Application feature modules.
- "ui" — Shared UI components and presentation resources.

Platform Requirements

- Platform: Android
- Minimum Android Version: Android 8.0 (Oreo)
- Minimum SDK: API 26
- Development Language: Kotlin

---

📥 Installation & Build Instructions

Prerequisites

Before building PocketOS, ensure you have:

- Android Studio (a recent version).
- JDK 17.
- Android SDK Platform 36.
- Android Build Tools 35.0.0.
- Gradle and required project dependencies.

Option 1: Android Studio

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronise dependencies.
4. Select the "debug" build variant.
5. Connect an Android device or start an emulator.
6. Click Run to build and install PocketOS.

Option 2: Command Line

Navigate to the project directory.

Build Debug APK:

If the Gradle wrapper is available:

./gradlew assembleDebug

Alternatively, use an installed Gradle distribution:

gradle assembleDebug

The generated APK will be available at:

app/build/outputs/apk/debug/app-debug.apk

Option 3: GitHub Actions

PocketOS includes automated GitHub Actions workflows for building and testing the application.

Workflow files are located in:

.github/workflows/

Android CI — "android-ci.yml"

Automatically performs:

- Debug unit tests.
- Debug lint checks.
- Debug APK compilation.
- APK artifact upload.

The workflow supports pushes and pull requests to "main" or "master", along with manual execution through GitHub Actions.

The generated artifact is named:

PocketOS-debug-apk

Android Release — "android-release.yml"

Handles release APK builds through:

- Version tags matching "v*".
- Manual workflow dispatch.

Running Tests

Execute the debug unit tests using:

./gradlew testDebugUnitTest

Building a Release

To generate a release APK:

./gradlew assembleRelease

To generate an Android App Bundle:

./gradlew bundleRelease

Release Signing Notice: Configure your release signing credentials before producing a distributable signed release. Never commit private keystores, passwords, or signing credentials to the repository.

---

📸 Screenshots

PocketOS features a clean, modern interface built around a dark-first visual experience and Material 3 design principles.

Screenshots of the following sections will be maintained in "docs/screenshots/":

Screen| Description
Home| Main productivity dashboard
Notes| Personal note management
Tasks| Task and to-do management
Saved Items| Links, snippets, and references
Reminders| Local reminder management
Settings| Personalisation and application settings
About| Developer information and application details

Screenshots will be added as the project documentation evolves.

---

🐛 Bug Reports & Feature Requests

Found a bug or have an idea that could make PocketOS better?

You are welcome to contribute feedback.

You can submit:

- Bug reports.
- Feature requests.
- UI/UX suggestions.
- Performance improvements.
- General development feedback.

In-app issue reporting is configured for this repository through:

""AppConfig.kt"" (app/src/main/java/com/pocketos/app/core/config/AppConfig.kt)

Official repository:

"github.com/ut72567/PocketOS" (https://github.com/ut72567/PocketOS)

---

🤝 Contributing

PocketOS is an open-source project, and contributions are welcome.

Whether you're interested in fixing bugs, improving the interface, suggesting features, or contributing code, your involvement is appreciated.

Before submitting a contribution:

1. Read ""CONTRIBUTING.md"" (CONTRIBUTING.md).
2. Check existing issues before opening a new one.
3. Follow the project's existing coding conventions.
4. Test your changes before submitting a pull request.
5. Provide a clear explanation of your contribution.

Let's make PocketOS better together.

---

🔒 Privacy & Data Ownership

Privacy is a fundamental part of PocketOS, not an optional feature.

PocketOS is designed to keep personal workspace information on the user's device.

Our Privacy Approach

- No mandatory account creation.
- No cloud-based workspace storage.
- No advertising libraries.
- No analytics SDKs.
- No telemetry.
- Local database storage.
- Portable data backups.
- Optional encrypted backups.

Network access is limited to optional external functionality, such as displaying the Buy Me a Coffee button image and checking connectivity before opening external GitHub issue forms.

PocketOS does not require an internet connection for its core workspace functionality.

For complete information about permissions, data handling, and privacy practices, read:

""PRIVACY_POLICY.md"" (PRIVACY_POLICY.md)

---

📄 License

PocketOS is free and open-source software distributed under the MIT License.

You are free to use, study, modify, and distribute the software in accordance with the license terms.

See ""LICENSE"" (LICENSE) for the complete license text.

---

👨‍💻 Developer

Shivansh Ranjan Tripathi

Android Developer | Founder of XNEON Technologies

Connect with the developer:

- "LinkedIn" (https://www.linkedin.com/in/shivansh-ranjan-tripathi-b4211439a/)
- "Instagram" (https://www.instagram.com/shivanshranjantripathi/)
- "X (Formerly Twitter)" (https://x.com/ShivanshRanjanT)

Associated Organisation

XNEON Technologies

"https://xneon.store" (https://xneon.store)

---

☕ Support PocketOS Development

PocketOS is built with the aim of providing a useful, privacy-friendly, and accessible digital workspace.

If you appreciate the application and would like to support its continued development, you can optionally buy the developer a coffee.

Your support is entirely voluntary and helps motivate future improvements.

<p align="center">
  <a href="https://www.buymeacoffee.com/shivanshrt" target="_blank">
    <img
      src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png"
      alt="Buy Me a Coffee"
      height="60"
    />
  </a>
</p>---

<p align="center">
  <strong>PocketOS</strong><br>
  Your digital life. One place.
  <br><br>
  Free. Open-Source. Privacy-First.
  <br><br>
  Developed with dedication by <strong>Shivansh Ranjan Tripathi</strong>.
</p>
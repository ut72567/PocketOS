# Contributing to PocketOS

Thank you for your interest in contributing to **PocketOS**!

## Guiding Principles

All contributions should preserve PocketOS's core values:

1. **Privacy-first and offline-first**: Never add tracking SDKs, ads, telemetry, or mandatory cloud accounts.
2. **User data safety**: Any Room database schema changes must include tested `Migration` paths—never silently destroy user data.
3. **Clean architecture**: Keep UI (Compose), domain models/interfaces, and data access (Room/DataStore) cleanly separated.
4. **No secrets**: Never commit API keys, signing keystores, or personal access tokens.

## Reporting Bugs

1. Check existing issues first to avoid duplicates.
2. Use the **Bug Report** template (`.github/ISSUE_TEMPLATE/bug_report.yml`) or report directly from **About → Feedback & Issue Reporting → Report a Bug** inside the app.
3. Include steps to reproduce, expected behaviour, actual behaviour, app version, and Android version.

## Requesting Features

1. Use the **Feature Request** template (`.github/ISSUE_TEMPLATE/feature_request.yml`) or the in-app **Request a Feature** form.
2. Explain what problem the feature solves and how it fits PocketOS's minimal, reliable workspace focus.

## Submitting Pull Requests

1. Fork the repository and create a branch from `main` (e.g., `fix/note-search` or `feat/tag-filter`).
2. Follow standard Kotlin coding conventions (`kotlin.code.style=official`).
3. Add or update unit tests and Compose UI tests for your changes.
4. Ensure `assembleDebug` and `testDebugUnitTest` pass cleanly before submitting.
5. Describe your changes clearly in the pull request description.

## License

By contributing, you agree that your contributions will be licensed under the [MIT License](LICENSE).

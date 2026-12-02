package com.pocketos.app.core.config

/**
 * Central configuration for PocketOS identity, external profile URLs,
 * support links, and GitHub issue integration.
 *
 * Update [GITHUB_REPOSITORY_URL] once the official public GitHub repository
 * has been created and verified. Do NOT store tokens or secrets here.
 */
object AppConfig {
    const val APP_NAME = "PocketOS"
    const val APP_TAGLINE = "Your digital life. One place."
    const val APP_DESCRIPTION =
        "A free, open-source, privacy-first personal digital workspace for notes, tasks, saved items, and reminders—stored locally on your device."

    const val DEVELOPER_NAME = "Shivansh Ranjan Tripathi"
    const val ORGANISATION_NAME = "XNEON Technologies"
    const val ORGANISATION_URL = "https://xneon.store"

    const val LINKEDIN_LABEL = "LinkedIn"
    const val LINKEDIN_URL =
        "https://www.linkedin.com/in/shivansh-ranjan-tripathi-b4211439a?utm_source=share_via&utm_content=profile&utm_medium=member_android"

    const val INSTAGRAM_LABEL = "Instagram"
    const val INSTAGRAM_URL =
        "https://www.instagram.com/shivanshranjantripathi?avpt=dmZqZHZ5bnlyMTRw"

    const val X_LABEL = "X (Formerly Twitter)"
    const val X_URL = "https://x.com/ShivanshRanjanT"

    const val SUPPORT_HEADING = "Support PocketOS Development"
    const val SUPPORT_DESCRIPTION =
        "PocketOS is built with the aim of providing a useful, privacy-friendly and accessible digital workspace. If you appreciate the project and want to support its continued development, you can optionally buy the developer a coffee. Your support is voluntary and helps motivate future improvements."
    const val BUY_ME_A_COFFEE_IMAGE_URL =
        "https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png"
    const val BUY_ME_A_COFFEE_URL = "https://www.buymeacoffee.com/shivanshrt"

    const val LICENSE_NAME = "MIT License"
    const val COPYRIGHT_NOTICE = "Copyright (c) 2026 Shivansh Ranjan Tripathi"

    /**
     * Set this to the verified GitHub repository URL once published,
     * e.g. "https://github.com/owner/PocketOS".
     * Left blank intentionally until verified so no placeholder URL is invented.
     */
    const val GITHUB_REPOSITORY_URL: String = ""

    const val BUG_REPORT_TEMPLATE = "bug_report.yml"
    const val FEATURE_REQUEST_TEMPLATE = "feature_request.yml"

    val isGitHubConfigured: Boolean
        get() = GITHUB_REPOSITORY_URL.isNotBlank() &&
            GITHUB_REPOSITORY_URL.startsWith("https://github.com/")
}

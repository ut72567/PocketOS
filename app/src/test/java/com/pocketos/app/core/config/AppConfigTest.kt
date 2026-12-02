package com.pocketos.app.core.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppConfigTest {

    @Test
    fun identityAndExternalUrls_matchExactSpecifications() {
        assertEquals("PocketOS", AppConfig.APP_NAME)
        assertEquals("Your digital life. One place.", AppConfig.APP_TAGLINE)
        assertEquals("Shivansh Ranjan Tripathi", AppConfig.DEVELOPER_NAME)
        assertEquals("XNEON Technologies", AppConfig.ORGANISATION_NAME)
        assertEquals("https://xneon.store", AppConfig.ORGANISATION_URL)
        assertEquals(
            "https://www.linkedin.com/in/shivansh-ranjan-tripathi-b4211439a?utm_source=share_via&utm_content=profile&utm_medium=member_android",
            AppConfig.LINKEDIN_URL
        )
        assertEquals(
            "https://www.instagram.com/shivanshranjantripathi?avpt=dmZqZHZ5bnlyMTRw",
            AppConfig.INSTAGRAM_URL
        )
        assertEquals("https://x.com/ShivanshRanjanT", AppConfig.X_URL)
        assertEquals(
            "https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png",
            AppConfig.BUY_ME_A_COFFEE_IMAGE_URL
        )
        assertEquals("https://www.buymeacoffee.com/shivanshrt", AppConfig.BUY_ME_A_COFFEE_URL)
        assertEquals("https://github.com/ut72567/PocketOS", AppConfig.GITHUB_REPOSITORY_URL)
        assertTrue(AppConfig.isGitHubConfigured)
    }
}

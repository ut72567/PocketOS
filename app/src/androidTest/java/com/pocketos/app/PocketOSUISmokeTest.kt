package com.pocketos.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.pocketos.app.core.config.AppConfig
import com.pocketos.app.core.designsystem.PocketOSTheme
import com.pocketos.app.feature.about.AboutScreen
import com.pocketos.app.feature.feedback.BugReportScreen
import com.pocketos.app.feature.feedback.FeatureRequestScreen
import org.junit.Rule
import org.junit.Test

class PocketOSUISmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutScreen_displaysRequiredIdentityLinksAndSupportSections() {
        composeRule.setContent {
            PocketOSTheme {
                AboutScreen(
                    onNavigateBack = {},
                    onReportBug = {},
                    onRequestFeature = {}
                )
            }
        }

        composeRule.onNodeWithText(AppConfig.APP_NAME).assertIsDisplayed()
        composeRule.onNodeWithText(AppConfig.DEVELOPER_NAME).assertIsDisplayed()
        composeRule.onNodeWithText(AppConfig.LINKEDIN_LABEL).assertIsDisplayed()
        composeRule.onNodeWithText(AppConfig.INSTAGRAM_LABEL).assertIsDisplayed()
        composeRule.onNodeWithText(AppConfig.X_LABEL).assertIsDisplayed()
        composeRule.onNodeWithText("Other Organisations").assertIsDisplayed()
        composeRule.onNodeWithText(AppConfig.ORGANISATION_NAME).assertIsDisplayed()
        composeRule.onNodeWithText(AppConfig.SUPPORT_HEADING).assertIsDisplayed()
        composeRule.onNodeWithText("Report a Bug").assertIsDisplayed()
        composeRule.onNodeWithText("Request a Feature").assertIsDisplayed()
    }

    @Test
    fun bugReportScreen_displaysFormFields() {
        composeRule.setContent {
            PocketOSTheme {
                BugReportScreen(onNavigateBack = {})
            }
        }

        composeRule.onNodeWithText("Report a Bug").assertIsDisplayed()
        composeRule.onNodeWithText("Issue title *").assertIsDisplayed()
        composeRule.onNodeWithText("Open GitHub Issue Form").assertIsDisplayed()
    }

    @Test
    fun featureRequestScreen_displaysFormFields() {
        composeRule.setContent {
            PocketOSTheme {
                FeatureRequestScreen(onNavigateBack = {})
            }
        }

        composeRule.onNodeWithText("Request a Feature").assertIsDisplayed()
        composeRule.onNodeWithText("Feature title *").assertIsDisplayed()
        composeRule.onNodeWithText("Open GitHub Issue Form").assertIsDisplayed()
    }
}

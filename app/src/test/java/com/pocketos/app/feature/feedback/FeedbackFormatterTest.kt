package com.pocketos.app.feature.feedback

import com.pocketos.app.core.config.AppConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackFormatterTest {

    @Test
    fun unconfiguredRepository_returnsNullGitHubUrl() {
        val bug = BugReportData(
            title = "Crash on launch",
            description = "Details",
            stepsToReproduce = "1. Open app",
            expectedBehaviour = "Loads",
            actualBehaviour = "Crashes",
            appVersion = "1.0.0 (Build 1)",
            androidVersion = "Android 14 (API 34)",
            deviceInfo = "Pixel 8"
        )
        assertNull(FeedbackFormatter.buildBugReportGitHubUrl(bug, repositoryUrl = ""))
        assertFalse(AppConfig.isGitHubConfigured)
    }

    @Test
    fun configuredRepository_buildsEncodedBugAndFeatureUrls() {
        val repo = "https://github.com/example/pocketos"
        val bug = BugReportData(
            title = "Search bug",
            description = "Query fails",
            stepsToReproduce = "Type hello",
            expectedBehaviour = "Shows results",
            actualBehaviour = "Empty",
            appVersion = "1.0.0 (Build 1)",
            androidVersion = "Android 14 (API 34)",
            deviceInfo = null
        )
        val bugUrl = FeedbackFormatter.buildBugReportGitHubUrl(bug, repositoryUrl = repo)
        assertNotNull(bugUrl)
        assertTrue(bugUrl!!.startsWith("$repo/issues/new?template=bug_report.yml"))
        assertTrue(bugUrl.contains("Search%20bug"))
        assertTrue(bugUrl.contains("Android%2014"))

        val feature = FeatureRequestData(
            title = "Markdown preview",
            description = "Render markdown in notes",
            usefulness = "Better readability",
            additionalInfo = ""
        )
        val featureUrl = FeedbackFormatter.buildFeatureRequestGitHubUrl(feature, "1.0.0", repositoryUrl = repo)
        assertNotNull(featureUrl)
        assertTrue(featureUrl!!.startsWith("$repo/issues/new?template=feature_request.yml"))
        assertTrue(featureUrl.contains("Markdown%20preview"))
    }
}

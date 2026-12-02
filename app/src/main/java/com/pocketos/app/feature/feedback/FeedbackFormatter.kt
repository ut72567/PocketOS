package com.pocketos.app.feature.feedback

import com.pocketos.app.core.config.AppConfig
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class BugReportData(
    val title: String,
    val description: String,
    val stepsToReproduce: String,
    val expectedBehaviour: String,
    val actualBehaviour: String,
    val appVersion: String,
    val androidVersion: String,
    val deviceInfo: String?
)

data class FeatureRequestData(
    val title: String,
    val description: String,
    val usefulness: String,
    val additionalInfo: String
)

object FeedbackFormatter {

    fun formatBugMarkdown(data: BugReportData): String = buildString {
        appendLine("## Bug Description")
        appendLine(data.description.trim())
        appendLine()
        if (data.stepsToReproduce.isNotBlank()) {
            appendLine("## Steps to Reproduce")
            appendLine(data.stepsToReproduce.trim())
            appendLine()
        }
        if (data.expectedBehaviour.isNotBlank()) {
            appendLine("## Expected Behaviour")
            appendLine(data.expectedBehaviour.trim())
            appendLine()
        }
        if (data.actualBehaviour.isNotBlank()) {
            appendLine("## Actual Behaviour")
            appendLine(data.actualBehaviour.trim())
            appendLine()
        }
        appendLine("## Environment")
        appendLine("- **App Version**: ${data.appVersion}")
        appendLine("- **Android Version**: ${data.androidVersion}")
        if (!data.deviceInfo.isNullOrBlank()) {
            appendLine("- **Device**: ${data.deviceInfo.trim()}")
        }
    }.trim()

    fun formatFeatureMarkdown(data: FeatureRequestData, appVersion: String): String = buildString {
        appendLine("## Feature Description")
        appendLine(data.description.trim())
        appendLine()
        appendLine("## Why This Feature Would Be Useful")
        appendLine(data.usefulness.trim())
        appendLine()
        if (data.additionalInfo.isNotBlank()) {
            appendLine("## Additional Information")
            appendLine(data.additionalInfo.trim())
            appendLine()
        }
        appendLine("## App Version")
        appendLine("- **PocketOS**: $appVersion")
    }.trim()

    fun buildGitHubIssueUrl(
        repositoryUrl: String,
        template: String,
        title: String,
        body: String
    ): String? {
        val base = repositoryUrl.trim().trimEnd('/')
        if (base.isEmpty() || !base.startsWith("https://github.com/")) return null

        val encodedTemplate = encode(template)
        val encodedTitle = encode(title.trim())
        val encodedBody = encode(body.take(4000))
        return "$base/issues/new?template=$encodedTemplate&title=$encodedTitle&body=$encodedBody"
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.toString()).replace("+", "%20")

    fun buildBugReportGitHubUrl(data: BugReportData, repositoryUrl: String = AppConfig.GITHUB_REPOSITORY_URL): String? =
        buildGitHubIssueUrl(
            repositoryUrl = repositoryUrl,
            template = AppConfig.BUG_REPORT_TEMPLATE,
            title = "[Bug] ${data.title.trim()}",
            body = formatBugMarkdown(data)
        )

    fun buildFeatureRequestGitHubUrl(
        data: FeatureRequestData,
        appVersion: String,
        repositoryUrl: String = AppConfig.GITHUB_REPOSITORY_URL
    ): String? = buildGitHubIssueUrl(
        repositoryUrl = repositoryUrl,
        template = AppConfig.FEATURE_REQUEST_TEMPLATE,
        title = "[Feature] ${data.title.trim()}",
        body = formatFeatureMarkdown(data, appVersion)
    )
}

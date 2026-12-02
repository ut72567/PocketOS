package com.pocketos.app.feature.feedback

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pocketos.app.BuildConfig
import com.pocketos.app.core.common.ExternalIntentHelper
import com.pocketos.app.core.common.ExternalOpenResult
import com.pocketos.app.core.config.AppConfig
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugReportScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val appVersion = "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
    val androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    val defaultDevice = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var expected by remember { mutableStateOf("") }
    var actual by remember { mutableStateOf("") }
    var includeDeviceInfo by remember { mutableStateOf(true) }
    var deviceInfo by remember { mutableStateOf(defaultDevice) }

    var showBrowserOpenedDialog by remember { mutableStateOf(false) }
    var feedbackError by remember { mutableStateOf<String?>(null) }

    val isFormValid = title.isNotBlank() && description.isNotBlank()

    fun currentData() = BugReportData(
        title = title,
        description = description,
        stepsToReproduce = steps,
        expectedBehaviour = expected,
        actualBehaviour = actual,
        appVersion = appVersion,
        androidVersion = androidVersion,
        deviceInfo = if (includeDeviceInfo) deviceInfo else null
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report a Bug") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GitHubIntegrationNoticeCard()

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; feedbackError = null },
                label = { Text("Issue title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it; feedbackError = null },
                label = { Text("Detailed description *") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = steps,
                onValueChange = { steps = it },
                label = { Text("Steps to reproduce") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = expected,
                onValueChange = { expected = it },
                label = { Text("Expected behaviour") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = actual,
                onValueChange = { actual = it },
                label = { Text("Actual behaviour") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Environment Details",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "App Version: $appVersion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Android Version: $androidVersion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = includeDeviceInfo,
                            onCheckedChange = { includeDeviceInfo = it }
                        )
                        Text(
                            text = "Include device model (optional)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (includeDeviceInfo) {
                        OutlinedTextField(
                            value = deviceInfo,
                            onValueChange = { deviceInfo = it },
                            label = { Text("Device information") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            feedbackError?.let { error ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val data = currentData()
                    val url = FeedbackFormatter.buildBugReportGitHubUrl(data)
                    when {
                        url == null -> {
                            feedbackError = "GitHub repository URL is not configured in this build yet. You can copy or share your formatted bug report below."
                        }
                        !ExternalIntentHelper.isNetworkAvailable(context) -> {
                            feedbackError = "No internet connection detected. Connect to the internet to open the GitHub issue form, or copy/share your report below."
                        }
                        else -> {
                            when (val res = ExternalIntentHelper.openUrl(context, url)) {
                                is ExternalOpenResult.Opened -> {
                                    feedbackError = null
                                    showBrowserOpenedDialog = true
                                }
                                is ExternalOpenResult.Failed -> {
                                    feedbackError = res.message
                                }
                            }
                        }
                    }
                },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open GitHub Issue Form")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val markdown = FeedbackFormatter.formatBugMarkdown(currentData())
                        ExternalIntentHelper.copyToClipboard(context, "PocketOS Bug Report", markdown)
                        scope.launch {
                            snackbarHostState.showSnackbar("Bug report Markdown copied to clipboard")
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Report")
                }
                OutlinedButton(
                    onClick = {
                        val markdown = FeedbackFormatter.formatBugMarkdown(currentData())
                        val res = ExternalIntentHelper.shareText(
                            context,
                            "[PocketOS Bug] ${title.trim()}",
                            markdown
                        )
                        if (res is ExternalOpenResult.Failed) {
                            scope.launch { snackbarHostState.showSnackbar(res.message) }
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showBrowserOpenedDialog) {
        GitHubFormOpenedDialog(onDismiss = { showBrowserOpenedDialog = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureRequestScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val appVersion = "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var usefulness by remember { mutableStateOf("") }
    var additionalInfo by remember { mutableStateOf("") }

    var showBrowserOpenedDialog by remember { mutableStateOf(false) }
    var feedbackError by remember { mutableStateOf<String?>(null) }

    val isFormValid = title.isNotBlank() && description.isNotBlank() && usefulness.isNotBlank()

    fun currentData() = FeatureRequestData(
        title = title,
        description = description,
        usefulness = usefulness,
        additionalInfo = additionalInfo
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request a Feature") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GitHubIntegrationNoticeCard()

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; feedbackError = null },
                label = { Text("Feature title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it; feedbackError = null },
                label = { Text("Description *") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = usefulness,
                onValueChange = { usefulness = it; feedbackError = null },
                label = { Text("Why this feature would be useful *") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = additionalInfo,
                onValueChange = { additionalInfo = it },
                label = { Text("Additional information (optional)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            feedbackError?.let { error ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val data = currentData()
                    val url = FeedbackFormatter.buildFeatureRequestGitHubUrl(data, appVersion)
                    when {
                        url == null -> {
                            feedbackError = "GitHub repository URL is not configured in this build yet. You can copy or share your formatted feature request below."
                        }
                        !ExternalIntentHelper.isNetworkAvailable(context) -> {
                            feedbackError = "No internet connection detected. Connect to the internet to open the GitHub issue form, or copy/share your request below."
                        }
                        else -> {
                            when (val res = ExternalIntentHelper.openUrl(context, url)) {
                                is ExternalOpenResult.Opened -> {
                                    feedbackError = null
                                    showBrowserOpenedDialog = true
                                }
                                is ExternalOpenResult.Failed -> {
                                    feedbackError = res.message
                                }
                            }
                        }
                    }
                },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open GitHub Issue Form")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val markdown = FeedbackFormatter.formatFeatureMarkdown(currentData(), appVersion)
                        ExternalIntentHelper.copyToClipboard(context, "PocketOS Feature Request", markdown)
                        scope.launch {
                            snackbarHostState.showSnackbar("Feature request Markdown copied to clipboard")
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Request")
                }
                OutlinedButton(
                    onClick = {
                        val markdown = FeedbackFormatter.formatFeatureMarkdown(currentData(), appVersion)
                        val res = ExternalIntentHelper.shareText(
                            context,
                            "[PocketOS Feature] ${title.trim()}",
                            markdown
                        )
                        if (res is ExternalOpenResult.Failed) {
                            scope.launch { snackbarHostState.showSnackbar(res.message) }
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showBrowserOpenedDialog) {
        GitHubFormOpenedDialog(onDismiss = { showBrowserOpenedDialog = false })
    }
}

@Composable
private fun GitHubIntegrationNoticeCard() {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (AppConfig.isGitHubConfigured) {
                    "Tapping 'Open GitHub Issue Form' opens a pre-filled issue page in your browser. No data is transmitted automatically."
                } else {
                    "The official GitHub repository URL is not yet configured in this build. You can still compose, copy, or share your formatted report."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun GitHubFormOpenedDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("GitHub Form Opened") },
        text = {
            Text(
                text = "Your browser has been opened with a pre-filled GitHub issue form. Please review the details and tap \"Submit new issue\" on GitHub to finish submitting."
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

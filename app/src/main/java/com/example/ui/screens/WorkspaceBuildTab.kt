package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.GitHubArtifactInfo
import com.example.data.model.GitHubBuildRunState
import com.example.data.model.GitHubConfig
import com.example.data.model.ProjectConfig
import com.example.engine.ApkExportHelper
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MrvnAmber
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnRose
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkspaceBuildTab(
    project: ProjectConfig,
    gitHubConfig: GitHubConfig,
    runState: GitHubBuildRunState,
    onSaveGitHubConfig: (GitHubConfig) -> Unit,
    onPushAndBuild: () -> Unit,
    onRefreshStatus: () -> Unit,
    onDownloadArtifact: (GitHubArtifactInfo) -> Unit,
    onExportGradleZip: suspend () -> File,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }

    var ownerInput by remember(gitHubConfig.owner) { mutableStateOf(gitHubConfig.owner) }
    var repoInput by remember(gitHubConfig.repo) { mutableStateOf(gitHubConfig.repo) }
    var branchInput by remember(gitHubConfig.branch) { mutableStateOf(gitHubConfig.branch) }
    var workflowInput by remember(gitHubConfig.workflowFile) { mutableStateOf(gitHubConfig.workflowFile) }
    var patInput by remember(gitHubConfig.personalAccessToken) { mutableStateOf(gitHubConfig.personalAccessToken) }
    var showRepoEditor by remember(gitHubConfig.isConfigured) { mutableStateOf(!gitHubConfig.isConfigured) }

    val saveSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { destUri: Uri? ->
        val src = pendingSaveFile
        if (destUri != null && src != null) {
            val ok = ApkExportHelper.copyFileToSafUri(context, src, destUri)
            onFeedback(if (ok) "Saved ${src.name}" else "Failed to export file")
        }
        pendingSaveFile = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. GitHub Actions Connection Card
        MrvnSurfaceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("GitHub Actions Cloud Compiler", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (gitHubConfig.isConfigured) {
                            "${gitHubConfig.owner}/${gitHubConfig.repo} @ ${gitHubConfig.branch} (${gitHubConfig.workflowFile})"
                        } else {
                            "Connect your GitHub repo & PAT to compile real release APKs via ./gradlew assembleRelease"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (gitHubConfig.isConfigured) MrvnCyan else MrvnAmber
                    )
                }
                FilledTonalButton(onClick = { showRepoEditor = !showRepoEditor }) {
                    Text(if (showRepoEditor) "Hide" else "Configure")
                }
            }

            if (showRepoEditor) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ownerInput,
                    onValueChange = { ownerInput = it },
                    label = { Text("GitHub Username / Owner") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("gh_owner_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    label = { Text("Repository Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("gh_repo_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = branchInput,
                        onValueChange = { branchInput = it },
                        label = { Text("Branch") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workflowInput,
                        onValueChange = { workflowInput = it },
                        label = { Text("Workflow File") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = patInput,
                    onValueChange = { patInput = it },
                    label = { Text("GitHub Personal Access Token (repo + workflow)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("gh_pat_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveGitHubConfig(
                            GitHubConfig(
                                owner = ownerInput.trim(),
                                repo = repoInput.trim(),
                                branch = branchInput.trim().ifBlank { "main" },
                                workflowFile = workflowInput.trim().ifBlank { "build-apk.yml" },
                                personalAccessToken = patInput.trim()
                            )
                        )
                        showRepoEditor = false
                    },
                    modifier = Modifier.fillMaxWidth().testTag("gh_save_config_btn")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save & Verify GitHub Connection")
                }
            }
        }

        // 2. Real Build Actions
        MrvnSurfaceCard {
            Text("Real Android Gradle Build", style = MaterialTheme.typography.titleMedium)
            Text(
                "${project.appName} • ${project.packageName} • v${project.versionName} (${project.versionCode})",
                style = MaterialTheme.typography.labelSmall,
                color = MrvnCyan
            )
            Spacer(Modifier.height(12.dp))

            MrvnGradientButton(
                text = if (runState.isWorking) "Communicating with GitHub..." else "Push Gradle Project & Build APK",
                icon = Icons.Filled.CloudUpload,
                enabled = !runState.isWorking && gitHubConfig.isConfigured,
                onClick = onPushAndBuild,
                modifier = Modifier.fillMaxWidth(),
                testTag = "push_and_build_github_btn"
            )

            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onRefreshStatus,
                    enabled = !runState.isWorking && gitHubConfig.isConfigured,
                    modifier = Modifier.testTag("refresh_github_status_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Refresh GitHub Run Status")
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val zipFile = onExportGradleZip()
                            pendingSaveFile = zipFile
                            saveSafLauncher.launch(zipFile.name)
                        }
                    },
                    modifier = Modifier.testTag("export_gradle_zip_btn")
                ) {
                    Icon(Icons.Filled.FolderZip, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Export Real Gradle Project ZIP")
                }
            }
        }

        // 3. Real GitHub Actions Status & Steps
        MrvnSurfaceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("GitHub Actions Status", style = MaterialTheme.typography.titleMedium)
                val badgeColor = when {
                    runState.status == "completed" && runState.conclusion == "success" -> MrvnEmerald
                    runState.status == "completed" && runState.conclusion != null -> MrvnRose
                    runState.status in setOf("queued", "in_progress", "dispatching") -> MrvnCyan
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = buildString {
                            append(runState.status.uppercase())
                            if (runState.conclusion != null) append(" • ${runState.conclusion.uppercase()}")
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor
                    )
                }
            }

            if (runState.isWorking || runState.status in setOf("queued", "in_progress", "dispatching")) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = MrvnCyan)
            }

            if (runState.actionMessage.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(runState.actionMessage, style = MaterialTheme.typography.bodySmall)
            }

            if (runState.runId != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Run #${runState.runId} • Commit ${runState.headSha.take(7)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MrvnCyan
                )
            }

            if (runState.htmlUrl.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(runState.htmlUrl)))
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Open Run in GitHub")
                }
            }

            if (runState.steps.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Real Job Steps", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    runState.steps.forEach { step ->
                        val stepColor = when {
                            step.conclusion == "success" -> MrvnEmerald
                            step.conclusion == "failure" -> MrvnRose
                            step.status == "in_progress" -> MrvnCyan
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${step.number}. ${step.name}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                step.conclusion ?: step.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = stepColor
                            )
                        }
                    }
                }
            }

            // Real Gradle / GitHub Failure Logs
            if (runState.errorLogs.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MrvnRose.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MrvnRose.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Error, contentDescription = null, tint = MrvnRose, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Real Build Error Log", style = MaterialTheme.typography.titleSmall, color = MrvnRose)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF070511))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = runState.errorLogs,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFCA5A5)
                            )
                        }
                    }
                }
            }
        }

        // 4. Real Artifacts & Verified APK Actions
        if (runState.artifacts.isNotEmpty() || runState.downloadedApkPath.isNotBlank()) {
            MrvnSurfaceCard {
                Text("GitHub Build Artifacts", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                runState.artifacts.forEach { artifact ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(artifact.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Artifact size: ${ApkExportHelper.formatBytes(artifact.sizeInBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MrvnCyan
                            )
                        }
                        Button(
                            onClick = { onDownloadArtifact(artifact) },
                            enabled = !runState.isWorking,
                            modifier = Modifier.testTag("download_artifact_${artifact.id}")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Fetch & Verify")
                        }
                    }
                }

                if (runState.downloadedApkPath.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MrvnEmerald, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verified Real APK Ready", style = MaterialTheme.typography.titleSmall, color = MrvnEmerald)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("APK Size: ${ApkExportHelper.formatBytes(runState.downloadedApkSizeBytes)}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Verified Entries: classes.dex=${runState.hasClassesDex}, AndroidManifest.xml=${runState.hasAndroidManifest}, resources.arsc=${runState.hasResourcesArsc}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MrvnCyan
                    )
                    Text(
                        "SHA-256: ${runState.downloadedApkSha256.take(32)}...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    val apkFile = File(runState.downloadedApkPath)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = {
                            pendingSaveFile = apkFile
                            saveSafLauncher.launch(apkFile.name)
                        }) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save APK")
                        }
                        FilledTonalButton(onClick = {
                            val ok = ApkExportHelper.shareFile(
                                context,
                                apkFile,
                                "application/vnd.android.package-archive",
                                "Share ${project.appName} APK"
                            )
                            if (!ok) onFeedback("Unable to share APK")
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share APK")
                        }
                        OutlinedButton(onClick = {
                            val res = ApkExportHelper.openApkInstaller(context, apkFile)
                            if (res.isFailure) {
                                onFeedback("Could not open Android installer; use Save APK.")
                            }
                        }) {
                            Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Install APK")
                        }
                    }
                }
            }
        }
    }
}

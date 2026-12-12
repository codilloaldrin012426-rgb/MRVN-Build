package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BuildLogEntry
import com.example.data.model.BuildResultSummary
import com.example.data.model.BuildStage
import com.example.data.model.LogLevel
import com.example.data.model.ProjectConfig
import com.example.engine.ApkExportHelper
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkspaceBuildTab(
    project: ProjectConfig,
    buildStage: BuildStage,
    buildLogs: List<BuildLogEntry>,
    buildResult: BuildResultSummary?,
    onStartBuild: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }

    val saveSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { destUri: Uri? ->
        val src = pendingSaveFile
        if (destUri != null && src != null) {
            val ok = ApkExportHelper.copyFileToSafUri(context, src, destUri)
            onFeedback(if (ok) "Saved ${src.name} to device storage" else "Could not save file")
        }
        pendingSaveFile = null
    }

    val isBuilding = buildStage in setOf(
        BuildStage.INITIALIZING,
        BuildStage.COMPILING,
        BuildStage.PACKAGING,
        BuildStage.SIGNING
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // One-Click Build Hero Card
        MrvnSurfaceCard {
            Text("MRVN Build Engine v2.4", style = MaterialTheme.typography.titleMedium)
            Text(
                "${project.appName} • ${project.packageName} • v${project.versionName} (${project.versionCode})",
                style = MaterialTheme.typography.labelSmall,
                color = MrvnCyan
            )
            Spacer(Modifier.height(12.dp))

            MrvnGradientButton(
                text = if (isBuilding) "Building (${buildStage.label})..." else "One-Click BUILD APK",
                icon = Icons.Filled.Build,
                enabled = !isBuilding,
                onClick = onStartBuild,
                modifier = Modifier.fillMaxWidth(),
                testTag = "one_click_build_apk_btn"
            )

            Spacer(Modifier.height(14.dp))

            // 5-Stage Stepper
            val stages = listOf(
                BuildStage.INITIALIZING,
                BuildStage.COMPILING,
                BuildStage.PACKAGING,
                BuildStage.SIGNING,
                BuildStage.DONE
            )
            val progress = when (buildStage) {
                BuildStage.IDLE -> 0f
                BuildStage.INITIALIZING -> 0.2f
                BuildStage.COMPILING -> 0.45f
                BuildStage.PACKAGING -> 0.7f
                BuildStage.SIGNING -> 0.9f
                BuildStage.DONE -> 1f
                BuildStage.FAILED -> 0f
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = if (buildStage == BuildStage.DONE) MrvnEmerald else MrvnCyan
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                stages.forEach { st ->
                    val reached = buildStage.stepIndex >= st.stepIndex && buildStage != BuildStage.FAILED
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        buildStage == st && isBuilding -> MrvnCyan
                                        reached -> MrvnEmerald
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                )
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            st.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Real-Time Terminal Build Logs
        MrvnSurfaceCard {
            Text("Real-Time Build Logs", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF070511))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                if (buildLogs.isEmpty()) {
                    Text(
                        "> Ready. Tap 'One-Click BUILD APK' to initialize keystore, compile Java/Manifest/Gradle, package assets, and sign APK.",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8D85B8)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        buildLogs.forEach { log ->
                            val logColor = when (log.level) {
                                LogLevel.STEP -> MrvnCyan
                                LogLevel.SUCCESS -> MrvnEmerald
                                LogLevel.ERROR -> Color(0xFFF43F5E)
                                LogLevel.WARN -> Color(0xFFF59E0B)
                                LogLevel.INFO -> Color(0xFFE2DDF8)
                            }
                            Text(
                                "[${log.timestamp}] ${log.message}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = logColor
                            )
                        }
                    }
                }
            }
        }

        // Build Output & Export Actions
        if (buildResult != null) {
            MrvnSurfaceCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MrvnEmerald, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Signed & Unsigned APKs Ready", style = MaterialTheme.typography.titleMedium, color = MrvnEmerald)
                }
                Spacer(Modifier.height(8.dp))
                Text("APK Size: ${ApkExportHelper.formatBytes(buildResult.apkSizeBytes)}", style = MaterialTheme.typography.bodyMedium)
                Text("Build Time: ${buildResult.buildDurationMs} ms", style = MaterialTheme.typography.bodyMedium)
                Text("Package: ${buildResult.packageName} • v${buildResult.versionName}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "SHA-256: ${buildResult.sha256Checksum.take(36)}...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MrvnCyan
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val file = File(buildResult.signedApkPath)
                            pendingSaveFile = file
                            saveSafLauncher.launch(file.name)
                        },
                        modifier = Modifier.testTag("download_signed_apk_btn")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Download Signed APK")
                    }
                    FilledTonalButton(
                        onClick = {
                            val file = File(buildResult.unsignedApkPath)
                            pendingSaveFile = file
                            saveSafLauncher.launch(file.name)
                        },
                        modifier = Modifier.testTag("download_unsigned_apk_btn")
                    ) {
                        Text("Download Unsigned APK")
                    }
                    OutlinedButton(
                        onClick = {
                            val file = File(buildResult.studioZipPath)
                            pendingSaveFile = file
                            saveSafLauncher.launch(file.name)
                        },
                        modifier = Modifier.testTag("export_studio_zip_btn")
                    ) {
                        Icon(Icons.Filled.FolderZip, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Export Studio ZIP")
                    }
                    FilledTonalButton(
                        onClick = {
                            val ok = ApkExportHelper.shareFile(
                                context,
                                File(buildResult.signedApkPath),
                                "application/vnd.android.package-archive",
                                "Share ${buildResult.appName} APK"
                            )
                            if (!ok) onFeedback("Could not share APK")
                        },
                        modifier = Modifier.testTag("share_apk_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Share APK")
                    }
                    OutlinedButton(
                        onClick = {
                            val res = ApkExportHelper.openApkInstaller(context, File(buildResult.signedApkPath))
                            if (res.isFailure) {
                                onFeedback("Android installer blocked or unavailable; use Download APK or Export Studio ZIP.")
                            }
                        },
                        modifier = Modifier.testTag("install_apk_btn")
                    ) {
                        Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Install APK")
                    }
                }
            }
        }
    }
}

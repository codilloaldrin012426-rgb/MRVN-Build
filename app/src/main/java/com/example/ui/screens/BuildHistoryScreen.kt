package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.BuildRecordEntity
import com.example.engine.ApkExportHelper
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnRose
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildHistoryScreen(
    builds: List<BuildRecordEntity>,
    onDeleteBuild: (BuildRecordEntity) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.US) }
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }

    val saveSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { destUri: Uri? ->
        val src = pendingSaveFile
        if (destUri != null && src != null) {
            val ok = ApkExportHelper.copyFileToSafUri(context, src, destUri)
            onFeedback(if (ok) "Exported ${src.name}" else "Failed to export file")
        }
        pendingSaveFile = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Build History (${builds.size})", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Download signed or unsigned APKs, export Studio ZIPs, share, or launch installer.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        if (builds.isEmpty()) {
            MrvnSurfaceCard(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("No APKs built yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Open any project in Studio and tap One-Click BUILD APK to generate signed and unsigned APKs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(builds, key = { it.id }) { record ->
                    MrvnSurfaceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.appName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${record.packageName} • v${record.versionName} (${record.versionCode})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MrvnCyan
                                )
                            }
                            IconButton(onClick = { onDeleteBuild(record) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove build record", tint = MrvnRose)
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = MrvnEmerald.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MrvnEmerald, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("RSA Signed", style = MaterialTheme.typography.labelSmall, color = MrvnEmerald)
                                }
                            }
                            Surface(
                                color = MrvnPurple.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    ApkExportHelper.formatBytes(record.apkSizeBytes),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MrvnCyan
                                )
                            }
                            Text(
                                "${record.buildDurationMs} ms • ${dateFormat.format(Date(record.builtAt))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val file = File(record.signedApkPath)
                                    pendingSaveFile = file
                                    saveSafLauncher.launch(file.name)
                                }
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Download APK")
                            }
                            FilledTonalButton(
                                onClick = {
                                    val file = File(record.unsignedApkPath)
                                    pendingSaveFile = file
                                    saveSafLauncher.launch(file.name)
                                }
                            ) {
                                Text("Unsigned APK")
                            }
                            OutlinedButton(
                                onClick = {
                                    val file = File(record.studioZipPath)
                                    pendingSaveFile = file
                                    saveSafLauncher.launch(file.name)
                                }
                            ) {
                                Icon(Icons.Filled.FolderZip, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Studio ZIP")
                            }
                            FilledTonalButton(
                                onClick = {
                                    val ok = ApkExportHelper.shareFile(
                                        context,
                                        File(record.signedApkPath),
                                        "application/vnd.android.package-archive",
                                        "Share ${record.appName} APK"
                                    )
                                    if (!ok) onFeedback("APK file unavailable to share")
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share")
                            }
                            OutlinedButton(
                                onClick = {
                                    val result = ApkExportHelper.openApkInstaller(context, File(record.signedApkPath))
                                    if (result.isFailure) {
                                        onFeedback("Package installer blocked or unavailable; use Download APK or Studio ZIP.")
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Install")
                            }
                        }
                    }
                }
            }
        }
    }
}

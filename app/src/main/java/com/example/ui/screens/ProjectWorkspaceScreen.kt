package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GitHubArtifactInfo
import com.example.data.model.GitHubBuildRunState
import com.example.data.model.GitHubConfig
import com.example.data.model.ProjectCodeFile
import com.example.data.model.ProjectConfig
import com.example.ui.components.CodeEditorPanel
import com.example.ui.components.LiveAppPreviewFrame
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnPurple
import com.example.viewmodel.WorkspaceTab
import java.io.File

@Composable
fun ProjectWorkspaceScreen(
    project: ProjectConfig?,
    activeTab: WorkspaceTab,
    localEntryUrl: String,
    previewReloadNonce: Int,
    assetFiles: List<String>,
    editableFiles: List<ProjectCodeFile>,
    selectedCodeFile: ProjectCodeFile?,
    editorContent: String,
    canUndo: Boolean,
    canRedo: Boolean,
    editorDirty: Boolean,
    autoSaveEnabled: Boolean,
    gitHubConfig: GitHubConfig,
    gitHubBuildState: GitHubBuildRunState,
    onSelectTab: (WorkspaceTab) -> Unit,
    onUpdateProject: ((ProjectConfig) -> ProjectConfig) -> Unit,
    onImportHtmlOrZip: (Uri) -> Unit,
    onSelectCodeFile: (ProjectCodeFile) -> Unit,
    onEditorTextChanged: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveCode: () -> Unit,
    onResetCode: () -> Unit,
    onFindReplaceAll: (String, String) -> Unit,
    onSaveGitHubConfig: (GitHubConfig) -> Unit,
    onPushAndBuild: () -> Unit,
    onRefreshRunStatus: () -> Unit,
    onDownloadArtifact: (GitHubArtifactInfo) -> Unit,
    onExportGradleZip: suspend () -> File,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (project == null) {
        Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No project selected", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text("Create a project or select one from My Projects.")
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProjectIconBadge(
                        appName = project.appName,
                        iconUri = project.iconUri,
                        primaryHex = project.primaryColorHex,
                        accentHex = project.themeColorHex,
                        size = 42.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            project.appName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${project.packageName} • v${project.versionName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MrvnCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onSelectTab(WorkspaceTab.BUILD_APK) },
                        modifier = Modifier.testTag("workspace_quick_build_btn")
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("CI Build")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabIcons = mapOf(
                        WorkspaceTab.PREVIEW to Icons.Filled.PhoneAndroid,
                        WorkspaceTab.WEBVIEW to Icons.Filled.Language,
                        WorkspaceTab.CUSTOMIZE to Icons.Filled.Palette,
                        WorkspaceTab.MONETIZE to Icons.Filled.MonetizationOn,
                        WorkspaceTab.CODE_EDITOR to Icons.Filled.Code,
                        WorkspaceTab.BUILD_APK to Icons.Filled.Build
                    )
                    WorkspaceTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTab(tab) },
                            leadingIcon = {
                                Icon(
                                    tabIcons[tab] ?: Icons.Filled.Code,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(tab.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MrvnPurple.copy(alpha = 0.28f),
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = MrvnCyan
                            ),
                            modifier = Modifier.testTag("workspace_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                when (activeTab) {
                    WorkspaceTab.PREVIEW -> {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            LiveAppPreviewFrame(
                                project = project,
                                localEntryUrl = localEntryUrl,
                                reloadNonce = previewReloadNonce
                            )
                            MrvnSurfaceCard {
                                Text("Gradle Project Summary", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(6.dp))
                                Text("Type: ${project.appType.label} • Orientation: ${project.orientation.label}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "WebView JS: ${if (project.jsEnabled) "ON" else "OFF"} • Offline Cache: ${if (project.offlineCacheEnabled) "ON" else "OFF"} • AdMob: ${if (project.adMobEnabled) "READY" else "OFF"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MrvnCyan
                                )
                            }
                        }
                    }

                    WorkspaceTab.WEBVIEW -> {
                        WebViewAndZipTab(
                            project = project,
                            assetFiles = assetFiles,
                            onUpdateProject = onUpdateProject,
                            onImportHtmlOrZip = onImportHtmlOrZip
                        )
                    }

                    WorkspaceTab.CUSTOMIZE -> {
                        CustomizeStudioTab(
                            project = project,
                            onUpdateProject = onUpdateProject
                        )
                    }

                    WorkspaceTab.MONETIZE -> {
                        MonetizeTab(
                            project = project,
                            onUpdateProject = onUpdateProject
                        )
                    }

                    WorkspaceTab.CODE_EDITOR -> {
                        CodeEditorPanel(
                            files = editableFiles,
                            selectedFile = selectedCodeFile,
                            content = editorContent,
                            canUndo = canUndo,
                            canRedo = canRedo,
                            isDirty = editorDirty,
                            autoSaveEnabled = autoSaveEnabled,
                            onSelectFile = onSelectCodeFile,
                            onTextChanged = onEditorTextChanged,
                            onUndo = onUndo,
                            onRedo = onRedo,
                            onSave = onSaveCode,
                            onResetToGenerated = onResetCode,
                            onFindReplaceAll = onFindReplaceAll,
                            onCopied = { onFeedback("Code copied to clipboard") }
                        )
                    }

                    WorkspaceTab.BUILD_APK -> {
                        WorkspaceBuildTab(
                            project = project,
                            gitHubConfig = gitHubConfig,
                            runState = gitHubBuildState,
                            onSaveGitHubConfig = onSaveGitHubConfig,
                            onPushAndBuild = onPushAndBuild,
                            onRefreshStatus = onRefreshRunStatus,
                            onDownloadArtifact = onDownloadArtifact,
                            onExportGradleZip = onExportGradleZip,
                            onFeedback = onFeedback
                        )
                    }
                }
            }
        }
    }
}

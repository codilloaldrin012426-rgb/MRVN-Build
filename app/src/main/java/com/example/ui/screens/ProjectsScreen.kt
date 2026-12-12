package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppType
import com.example.data.model.ProjectConfig
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnRose
import com.example.viewmodel.WorkspaceTab

@Composable
fun ProjectsScreen(
    projects: List<ProjectConfig>,
    onCreateNew: () -> Unit,
    onOpenProject: (Long, WorkspaceTab) -> Unit,
    onDeleteProject: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<AppType?>(null) }
    var pendingDelete by remember { mutableStateOf<ProjectConfig?>(null) }

    val filtered = remember(projects, query, selectedType) {
        projects.filter { p ->
            val matchesQuery = query.isBlank() ||
                p.appName.contains(query, ignoreCase = true) ||
                p.packageName.contains(query, ignoreCase = true)
            val matchesType = selectedType == null || p.appType == selectedType
            matchesQuery && matchesType
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("My APK Projects", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${filtered.size} project(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            MrvnGradientButton(
                text = "New Project",
                icon = Icons.Filled.Add,
                onClick = onCreateNew,
                testTag = "projects_new_btn"
            )
        }

        if (projects.isEmpty()) {
            Spacer(Modifier.height(24.dp))
            MrvnSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(40.dp))
                    Text("No projects yet. Create one.", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Create a real Android WebView or HTML/ZIP project to generate MainActivity.kt, AndroidManifest.xml, build.gradle.kts, and build on GitHub Actions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    MrvnGradientButton(
                        text = "Create First Project",
                        icon = Icons.Filled.AddCircle,
                        onClick = onCreateNew
                    )
                }
            }
        } else {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search app name or package ID...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text("All") }
                )
                AppType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text(type.label) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                MrvnSurfaceCard(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Text("No matching projects", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Try clearing your search filter or create a new project.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { it.id }) { project ->
                        MrvnSurfaceCard(
                            onClick = { onOpenProject(project.id, WorkspaceTab.PREVIEW) },
                            modifier = Modifier.testTag("project_card_${project.id}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProjectIconBadge(
                                    appName = project.appName,
                                    iconUri = project.iconUri,
                                    primaryHex = project.primaryColorHex,
                                    accentHex = project.themeColorHex,
                                    size = 50.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        project.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${project.packageName} • v${project.versionName} (${project.versionCode})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { pendingDelete = project }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete project", tint = MrvnRose)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MrvnPurple.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        project.appType.label,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MrvnCyan
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = { onOpenProject(project.id, WorkspaceTab.PREVIEW) }
                                    ) {
                                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Studio")
                                    }
                                    Button(
                                        onClick = { onOpenProject(project.id, WorkspaceTab.BUILD_APK) }
                                    ) {
                                        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Build")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete '${target.appName}'?") },
            text = { Text("This removes the project, generated Gradle directory, and extracted assets.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = MrvnRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

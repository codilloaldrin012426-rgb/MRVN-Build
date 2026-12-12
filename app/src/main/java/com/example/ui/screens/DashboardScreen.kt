package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BuildRecordEntity
import com.example.data.model.GitHubConfig
import com.example.data.model.ProjectConfig
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnAmber
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnPurpleBright
import com.example.viewmodel.AppDestination

@Composable
fun DashboardScreen(
    projects: List<ProjectConfig>,
    builds: List<BuildRecordEntity>,
    gitHubConfig: GitHubConfig,
    onNavigate: (AppDestination) -> Unit,
    onOpenProject: (Long) -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MrvnPurple.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_banner),
                    contentDescription = "MRVN APK Builder Studio Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xBB090714), Color(0xE6120B2E))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MrvnPurple.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            "MRVN APK BUILDER PRO • GITHUB ACTIONS CI",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MrvnCyan
                        )
                    }
                    Text(
                        "Real Android Gradle\n& GitHub Actions Builder",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        "Generate real Android Kotlin/Gradle projects, push to GitHub, run ./gradlew assembleRelease, and download verified signed APKs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD8D0F5)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MrvnGradientButton(
                            text = "New APK Project",
                            icon = Icons.Filled.AddCircle,
                            onClick = { onNavigate(AppDestination.CREATE_PROJECT) },
                            modifier = Modifier.weight(1f),
                            testTag = "dash_create_project_btn"
                        )
                        FilledTonalButton(
                            onClick = { onNavigate(AppDestination.TEMPLATES) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dash_templates_btn")
                        ) {
                            Icon(Icons.Filled.Apps, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Starter")
                        }
                    }
                }
            }
        }

        // Real Metrics Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChipCard("Projects", "${projects.size}", Icons.Filled.Code, MrvnPurpleBright)
                StatChipCard("Verified APKs", "${builds.size}", Icons.Filled.Build, MrvnCyan)
                StatChipCard(
                    label = "GitHub CI",
                    value = if (gitHubConfig.isConfigured) "${gitHubConfig.owner}/${gitHubConfig.repo}" else "Not Connected",
                    icon = if (gitHubConfig.isConfigured) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                    tint = if (gitHubConfig.isConfigured) MrvnEmerald else MrvnAmber
                )
            }
        }

        // GitHub Connection Quick Status
        if (!gitHubConfig.isConfigured) {
            item {
                MrvnSurfaceCard(onClick = { onNavigate(AppDestination.SETTINGS) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MrvnAmber, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Connect GitHub Actions to Build Real APKs", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Set your GitHub Owner, Repo, and PAT in Settings to compile real signed APKs via ./gradlew assembleRelease.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Projects Section (Real Empty State or Real User Projects)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Projects", style = MaterialTheme.typography.titleLarge)
                if (projects.isNotEmpty()) {
                    TextButton(onClick = { onNavigate(AppDestination.MY_PROJECTS) }) {
                        Text("View All (${projects.size})")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))

            if (projects.isEmpty()) {
                MrvnSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(32.dp))
                        Text("No projects yet. Create one.", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Create a WebView or HTML/ZIP project to generate real Gradle source files.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MrvnGradientButton(
                            text = "Create Project",
                            icon = Icons.Filled.AddCircle,
                            onClick = { onNavigate(AppDestination.CREATE_PROJECT) }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    projects.take(6).forEach { project ->
                        MrvnSurfaceCard(
                            onClick = { onOpenProject(project.id) },
                            modifier = Modifier
                                .width(220.dp)
                                .testTag("recent_project_${project.id}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProjectIconBadge(
                                    appName = project.appName,
                                    iconUri = project.iconUri,
                                    primaryHex = project.primaryColorHex,
                                    accentHex = project.themeColorHex,
                                    size = 44.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        project.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        project.packageName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = MrvnPurple.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        project.appType.label,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MrvnCyan
                                    )
                                }
                                Text(
                                    "v${project.versionName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Developer Footer Card
        item {
            MrvnSurfaceCard(onClick = onAboutClick) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("About MRVN AI", style = MaterialTheme.typography.titleSmall, color = MrvnCyan)
                        Text("Developer: Marvin Codillo", style = MaterialTheme.typography.bodyMedium)
                        Text("marvincodillo207@gmail.com", style = MaterialTheme.typography.labelSmall, color = MrvnPurpleBright)
                    }
                    Surface(
                        color = MrvnPurple.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            "PRO",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MrvnCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChipCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

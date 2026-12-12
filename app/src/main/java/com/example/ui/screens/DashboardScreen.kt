package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.GuideArticle
import com.example.data.model.ProjectConfig
import com.example.data.templates.TemplatesRepository
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnBlue
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnEmerald
import com.example.ui.theme.MrvnPurple
import com.example.ui.theme.MrvnPurpleBright
import com.example.viewmodel.AppDestination

@Composable
fun DashboardScreen(
    projects: List<ProjectConfig>,
    builds: List<BuildRecordEntity>,
    onNavigate: (AppDestination) -> Unit,
    onOpenProject: (Long) -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeArticle by remember { mutableStateOf<GuideArticle?>(null) }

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
                                listOf(
                                    Color(0xBB090714),
                                    Color(0xE6120B2E)
                                )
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
                            "MRVN AI • APK BUILD ENGINE v2.4",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MrvnCyan
                        )
                    }
                    Text(
                        "Build Android APKs\nFrom Web, HTML & Code",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        "Convert websites or ZIP bundles into signed APK archives & Android Studio projects with live preview and AdMob.",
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
                            Text("22 Templates")
                        }
                    }
                }
            }
        }

        // Studio Metrics Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChipCard("Projects", "${projects.size}", Icons.Filled.Code, MrvnPurpleBright)
                StatChipCard("Built APKs", "${builds.size}", Icons.Filled.Build, MrvnCyan)
                StatChipCard("Templates", "${TemplatesRepository.allTemplates.size}", Icons.Filled.Apps, MrvnBlue)
                StatChipCard("Keystore", "RSA-2048", Icons.Filled.Security, MrvnEmerald)
            }
        }

        // Quick Tools Row
        item {
            Text("Quick Builder Actions", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    title = "WebView Converter",
                    subtitle = "URL to APK",
                    icon = Icons.Filled.Language,
                    tint = MrvnCyan,
                    onClick = { onNavigate(AppDestination.CREATE_PROJECT) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "My Projects",
                    subtitle = "${projects.size} ready",
                    icon = Icons.Filled.Code,
                    tint = MrvnPurpleBright,
                    onClick = { onNavigate(AppDestination.MY_PROJECTS) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    title = "Build History",
                    subtitle = "${builds.size} exports",
                    icon = Icons.Filled.Build,
                    tint = MrvnEmerald,
                    onClick = { onNavigate(AppDestination.BUILD_HISTORY) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recent Projects
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Projects", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onNavigate(AppDestination.MY_PROJECTS) }) {
                    Text("View All (${projects.size})")
                }
            }
            Spacer(Modifier.height(6.dp))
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

        // Developer Knowledge Base Articles (Original Content)
        item {
            Text("Builder Guides & Architecture", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TemplatesRepository.guideArticles.forEach { article ->
                    MrvnSurfaceCard(onClick = { activeArticle = article }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.AutoMirrored.Filled.Article,
                                contentDescription = null,
                                tint = MrvnCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(article.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${article.category} • ${article.readMinutes} min read",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MrvnPurpleBright
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            article.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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

    activeArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { activeArticle = null },
            title = { Text(article.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${article.category} • ${article.readMinutes} min read",
                        style = MaterialTheme.typography.labelSmall,
                        color = MrvnCyan
                    )
                    Text(article.body, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { activeArticle = null }) {
                    Text("Got it")
                }
            }
        )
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

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MrvnSurfaceCard(onClick = onClick, modifier = modifier) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

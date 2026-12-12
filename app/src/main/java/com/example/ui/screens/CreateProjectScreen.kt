package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppType
import com.example.data.model.ProjectConfig
import com.example.data.model.WebSourceMode
import com.example.ui.components.ColorSwatchPicker
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateProjectScreen(
    onCreateProject: (ProjectConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var appName by remember { mutableStateOf("My MRVN App") }
    var packageName by remember { mutableStateOf("com.mrvn.myapp") }
    var versionName by remember { mutableStateOf("1.0.0") }
    var versionCodeText by remember { mutableStateOf("1") }
    var appType by remember { mutableStateOf(AppType.WEBVIEW_APP) }
    var webSourceMode by remember { mutableStateOf(WebSourceMode.WEBSITE_URL) }
    var websiteUrl by remember { mutableStateOf("https://example.com") }
    var iconUri by remember { mutableStateOf("") }
    var splashEnabled by remember { mutableStateOf(true) }
    var splashTitle by remember { mutableStateOf("My MRVN App") }
    var primaryColorHex by remember { mutableStateOf("#8B5CF6") }

    val iconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            iconUri = uri.toString()
        }
    }

    val isPackageValid = remember(packageName) {
        packageName.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$"))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Project Creator", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Configure app identity, choose an app type, upload an icon, and launch the live studio.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Identity + Icon Upload
        item {
            MrvnSurfaceCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProjectIconBadge(
                        appName = appName,
                        iconUri = iconUri,
                        primaryHex = primaryColorHex,
                        accentHex = "#3B82F6",
                        size = 64.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("App Icon & Splash", style = MaterialTheme.typography.titleMedium)
                        FilledTonalButton(
                            onClick = {
                                iconPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("pick_icon_button")
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (iconUri.isBlank()) "Upload Icon" else "Change Icon")
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = appName,
                    onValueChange = {
                        appName = it
                        splashTitle = it
                        val slug = it.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "app" }
                        packageName = "com.mrvn.$slug"
                    },
                    label = { Text("App Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_app_name_input")
                )

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it.lowercase() },
                    label = { Text("Package Name (ex: com.mrvn.myapp)") },
                    isError = !isPackageValid,
                    supportingText = {
                        if (!isPackageValid) {
                            Text("Use reverse-domain format like com.mrvn.myapp")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_package_name_input")
                )

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { versionName = it },
                        label = { Text("Version Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = versionCodeText,
                        onValueChange = { versionCodeText = it.filter(Char::isDigit) },
                        label = { Text("Version Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // App Type Selector
        item {
            MrvnSurfaceCard {
                Text("App Type Selector", style = MaterialTheme.typography.titleMedium)
                Text(
                    appType.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MrvnCyan
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppType.entries.forEach { type ->
                        FilterChip(
                            selected = appType == type,
                            onClick = {
                                appType = type
                                webSourceMode = if (type == AppType.HTML_TO_APK || type == AppType.BLANK_APP) {
                                    WebSourceMode.LOCAL_HTML_ZIP
                                } else {
                                    webSourceMode
                                }
                            },
                            label = { Text(type.label) },
                            modifier = Modifier.testTag("apptype_${type.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Source URL or Local HTML/ZIP
        item {
            MrvnSurfaceCard {
                Text("App Content Source", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WebSourceMode.entries.forEach { mode ->
                        FilterChip(
                            selected = webSourceMode == mode,
                            onClick = { webSourceMode = mode },
                            label = { Text(mode.label) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (webSourceMode == WebSourceMode.WEBSITE_URL) {
                    OutlinedTextField(
                        value = websiteUrl,
                        onValueChange = { websiteUrl = it },
                        label = { Text("Website URL") },
                        placeholder = { Text("https://yourwebsite.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_website_url_input")
                    )
                } else {
                    Text(
                        "You can upload .html, .css, .js, or .zip files inside the Studio Workspace right after creating the project.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Splash & Brand Color
        item {
            MrvnSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Splash Screen", style = MaterialTheme.typography.titleMedium)
                        Text("Show animated logo before app loads", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = splashEnabled, onCheckedChange = { splashEnabled = it })
                }
                if (splashEnabled) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = splashTitle,
                        onValueChange = { splashTitle = it },
                        label = { Text("Splash Screen Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(12.dp))
                ColorSwatchPicker(
                    label = "Primary Brand Color",
                    selectedHex = primaryColorHex,
                    onHexSelected = { primaryColorHex = it }
                )
            }
        }

        // Submit Button
        item {
            MrvnGradientButton(
                text = "Create & Open Live Preview",
                icon = Icons.Filled.RocketLaunch,
                enabled = appName.isNotBlank() && isPackageValid,
                onClick = {
                    val config = ProjectConfig(
                        appName = appName.trim(),
                        packageName = packageName.trim(),
                        versionName = versionName.ifBlank { "1.0.0" },
                        versionCode = versionCodeText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                        appType = appType,
                        webSourceMode = webSourceMode,
                        websiteUrl = websiteUrl.trim(),
                        iconUri = iconUri,
                        splashLogoUri = iconUri,
                        splashEnabled = splashEnabled,
                        splashTitle = splashTitle.ifBlank { appName.trim() },
                        primaryColorHex = primaryColorHex,
                        fullscreenEnabled = appType == AppType.GAME_WEB_APP
                    )
                    onCreateProject(config)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "create_project_submit_btn"
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppFontChoice
import com.example.data.model.ProjectConfig
import com.example.data.model.ScreenOrientation
import com.example.data.model.WebSourceMode
import com.example.ui.components.ColorSwatchPicker
import com.example.ui.components.MrvnGradientButton
import com.example.ui.components.MrvnSurfaceCard
import com.example.ui.components.ProjectIconBadge
import com.example.ui.theme.MrvnCyan
import com.example.ui.theme.MrvnPurple

@Composable
fun WebViewAndZipTab(
    project: ProjectConfig,
    assetFiles: List<String>,
    onUpdateProject: ((ProjectConfig) -> ProjectConfig) -> Unit,
    onImportHtmlOrZip: (android.net.Uri) -> Unit
) {
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportHtmlOrZip(uri)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Source Switcher: URL vs HTML/ZIP
        MrvnSurfaceCard {
            Text("WebView / HTML / ZIP Source", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WebSourceMode.entries.forEach { mode ->
                    FilterChip(
                        selected = project.webSourceMode == mode,
                        onClick = { onUpdateProject { it.copy(webSourceMode = mode) } },
                        label = { Text(mode.label) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            if (project.webSourceMode == WebSourceMode.WEBSITE_URL) {
                OutlinedTextField(
                    value = project.websiteUrl,
                    onValueChange = { url -> onUpdateProject { it.copy(websiteUrl = url) } },
                    label = { Text("Website URL (WebView Entry)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("webview_url_input")
                )
            } else {
                Text(
                    "Import .html, .css, .js, or .zip bundles. ZIP files are auto-extracted into /assets and immediately previewable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                MrvnGradientButton(
                    text = "Upload HTML / CSS / JS / ZIP",
                    icon = Icons.Filled.UploadFile,
                    onClick = {
                        filePicker.launch(
                            arrayOf(
                                "text/html",
                                "text/css",
                                "application/javascript",
                                "text/javascript",
                                "application/zip",
                                "application/x-zip-compressed",
                                "*/*"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "upload_html_zip_btn"
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Extracted /assets (${assetFiles.size} file(s)):",
                    style = MaterialTheme.typography.labelLarge,
                    color = MrvnCyan
                )
                Spacer(Modifier.height(4.dp))
                assetFiles.forEach { path ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("assets/$path", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // All 12 WebView Pro Features
        MrvnSurfaceCard {
            Text("WebView Pro Features", style = MaterialTheme.typography.titleMedium)
            Text(
                "All switches automatically update MainActivity.java, AndroidManifest.xml & build.gradle.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            FeatureToggle("Enable JavaScript", "Required for modern interactive web apps", project.jsEnabled) { v ->
                onUpdateProject { it.copy(jsEnabled = v) }
            }
            FeatureToggle("DOM Storage", "Enable HTML5 localStorage & sessionStorage", project.domStorageEnabled) { v ->
                onUpdateProject { it.copy(domStorageEnabled = v) }
            }
            FeatureToggle("File Upload Support", "Handle <input type='file'> via WebChromeClient", project.fileUploadEnabled) { v ->
                onUpdateProject { it.copy(fileUploadEnabled = v) }
            }
            FeatureToggle("Download Manager", "Route file downloads via system DownloadManager", project.downloadManagerEnabled) { v ->
                onUpdateProject { it.copy(downloadManagerEnabled = v) }
            }
            FeatureToggle("Pull to Refresh", "Wrap WebView in SwipeRefreshLayout", project.pullToRefreshEnabled) { v ->
                onUpdateProject { it.copy(pullToRefreshEnabled = v) }
            }
            FeatureToggle("Offline Cache Mode", "Use LOAD_CACHE_ELSE_NETWORK when offline", project.offlineCacheEnabled) { v ->
                onUpdateProject { it.copy(offlineCacheEnabled = v) }
            }
            FeatureToggle("Fullscreen Immersive", "Hide system bars for games & media", project.fullscreenEnabled) { v ->
                onUpdateProject { it.copy(fullscreenEnabled = v) }
            }
            FeatureToggle("External Links in Browser", "Open third-party domains in external browser", project.externalLinksInBrowser) { v ->
                onUpdateProject { it.copy(externalLinksInBrowser = v) }
            }
            FeatureToggle("Deep Link Support", "Register intent-filter scheme & host in Manifest", project.deepLinkEnabled) { v ->
                onUpdateProject { it.copy(deepLinkEnabled = v) }
            }

            if (project.deepLinkEnabled) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = project.deepLinkScheme,
                        onValueChange = { s -> onUpdateProject { it.copy(deepLinkScheme = s) } },
                        label = { Text("Scheme") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = project.deepLinkHost,
                        onValueChange = { h -> onUpdateProject { it.copy(deepLinkHost = h) } },
                        label = { Text("Host") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = project.customUserAgent,
                onValueChange = { ua -> onUpdateProject { it.copy(customUserAgent = ua) } },
                label = { Text("Custom User Agent") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = {
                    onUpdateProject {
                        it.copy(customUserAgent = "Mozilla/5.0 (Linux; Android 14; MRVN-WebView) AppleWebKit/537.36 Chrome/128.0 Mobile Safari/537.36")
                    }
                }) { Text("Android") }
                FilledTonalButton(onClick = {
                    onUpdateProject {
                        it.copy(customUserAgent = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/128.0 Safari/537.36")
                    }
                }) { Text("Desktop") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeStudioTab(
    project: ProjectConfig,
    onUpdateProject: ((ProjectConfig) -> ProjectConfig) -> Unit
) {
    val iconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateProject { it.copy(iconUri = uri.toString(), splashLogoUri = uri.toString()) }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Identity & Icon
        MrvnSurfaceCard {
            Text("APK Customization Studio", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProjectIconBadge(
                    appName = project.appName,
                    iconUri = project.iconUri,
                    primaryHex = project.primaryColorHex,
                    accentHex = project.themeColorHex,
                    size = 58.dp
                )
                FilledTonalButton(onClick = {
                    iconPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Change App Icon")
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = project.appName,
                onValueChange = { v -> onUpdateProject { it.copy(appName = v) } },
                label = { Text("App Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = project.packageName,
                onValueChange = { v -> onUpdateProject { it.copy(packageName = v.lowercase()) } },
                label = { Text("Package Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            FeatureToggle("Generated App Dark Mode", "Apply dark surface theme in output APK", project.appDarkMode) { v ->
                onUpdateProject { it.copy(appDarkMode = v) }
            }
        }

        // Colors
        MrvnSurfaceCard {
            Text("Theme & System Bar Colors", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            ColorSwatchPicker("Primary Color", project.primaryColorHex) { hex ->
                onUpdateProject { it.copy(primaryColorHex = hex) }
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            ColorSwatchPicker("Theme Accent Color", project.themeColorHex) { hex ->
                onUpdateProject { it.copy(themeColorHex = hex) }
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            ColorSwatchPicker("Status Bar Color", project.statusBarColorHex) { hex ->
                onUpdateProject { it.copy(statusBarColorHex = hex) }
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            ColorSwatchPicker("Navigation Bar Color", project.navigationBarColorHex) { hex ->
                onUpdateProject { it.copy(navigationBarColorHex = hex) }
            }
        }

        // Fonts, Splash Duration & Orientation
        MrvnSurfaceCard {
            Text("Typography, Splash & Orientation", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))

            Text("App Font", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                AppFontChoice.entries.forEach { font ->
                    FilterChip(
                        selected = project.fontChoice == font,
                        onClick = { onUpdateProject { it.copy(fontChoice = font) } },
                        label = { Text(font.label) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            FeatureToggle("Splash Screen with Logo", "Display branded splash before WebView", project.splashEnabled) { v ->
                onUpdateProject { it.copy(splashEnabled = v) }
            }
            if (project.splashEnabled) {
                Text("Splash Duration: ${project.splashDurationMs} ms", style = MaterialTheme.typography.labelMedium, color = MrvnCyan)
                Slider(
                    value = project.splashDurationMs.toFloat(),
                    onValueChange = { ms -> onUpdateProject { it.copy(splashDurationMs = ms.toInt()) } },
                    valueRange = 500f..5000f,
                    steps = 8
                )
            }

            Spacer(Modifier.height(8.dp))
            Text("Screen Orientation", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                ScreenOrientation.entries.forEach { ori ->
                    FilterChip(
                        selected = project.orientation == ori,
                        onClick = { onUpdateProject { it.copy(orientation = ori) } },
                        label = { Text(ori.label) }
                    )
                }
            }
        }

        // Permissions Manager
        MrvnSurfaceCard {
            Text("Permissions Manager", style = MaterialTheme.typography.titleMedium)
            Text(
                "Select permissions to declare in AndroidManifest.xml.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            PermissionCheckRow("Internet (INTERNET)", project.permInternet) { v ->
                onUpdateProject { it.copy(permInternet = v) }
            }
            PermissionCheckRow("Storage (Legacy Media Compatibility)", project.permStorage) { v ->
                onUpdateProject { it.copy(permStorage = v) }
            }
            PermissionCheckRow("Camera (CAMERA)", project.permCamera) { v ->
                onUpdateProject { it.copy(permCamera = v) }
            }
            PermissionCheckRow("Location (COARSE / FINE)", project.permLocation) { v ->
                onUpdateProject { it.copy(permLocation = v) }
            }
            PermissionCheckRow("Microphone (RECORD_AUDIO)", project.permMicrophone) { v ->
                onUpdateProject { it.copy(permMicrophone = v) }
            }
            PermissionCheckRow("Notifications (POST_NOTIFICATIONS)", project.permNotifications) { v ->
                onUpdateProject { it.copy(permNotifications = v) }
            }
        }
    }
}

@Composable
fun MonetizeTab(
    project: ProjectConfig,
    onUpdateProject: ((ProjectConfig) -> ProjectConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        MrvnSurfaceCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = MrvnCyan, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("AdMob Monetization", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            FeatureToggle("Enable Google AdMob SDK", "Injects Banner, Interstitial & Rewarded ad code", project.adMobEnabled) { v ->
                onUpdateProject { it.copy(adMobEnabled = v) }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = project.adMobAppId,
                onValueChange = { v -> onUpdateProject { it.copy(adMobAppId = v) } },
                label = { Text("AdMob App ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = project.adMobBannerId,
                onValueChange = { v -> onUpdateProject { it.copy(adMobBannerId = v) } },
                label = { Text("Banner Ad Unit ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = project.adMobInterstitialId,
                onValueChange = { v -> onUpdateProject { it.copy(adMobInterstitialId = v) } },
                label = { Text("Interstitial Ad Unit ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = project.adMobRewardedId,
                onValueChange = { v -> onUpdateProject { it.copy(adMobRewardedId = v) } },
                label = { Text("Rewarded Ad Unit ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            FilledTonalButton(onClick = {
                onUpdateProject {
                    it.copy(
                        adMobEnabled = true,
                        adMobAppId = "ca-app-pub-3940256099942544~3347511713",
                        adMobBannerId = "ca-app-pub-3940256099942544/6300978111",
                        adMobInterstitialId = "ca-app-pub-3940256099942544/1033173712",
                        adMobRewardedId = "ca-app-pub-3940256099942544/5224354917"
                    )
                }
            }) {
                Text("Fill Google Official Test Ad Unit IDs")
            }
        }

        MrvnSurfaceCard {
            Text("In-App Purchase (Play Billing v7)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            FeatureToggle("Enable Play Billing Placeholder", "Adds BillingClient setup in MainActivity & build.gradle", project.iapEnabled) { v ->
                onUpdateProject { it.copy(iapEnabled = v) }
            }
            if (project.iapEnabled) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = project.iapProductIds,
                    onValueChange = { v -> onUpdateProject { it.copy(iapProductIds = v) } },
                    label = { Text("Product SKU IDs (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                color = MrvnPurple.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    "Policy Note: Ensure all monetized apps comply with Google AdSense & Play policies with original content.",
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MrvnCyan
                )
            }
        }
    }
}

@Composable
private fun FeatureToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PermissionCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

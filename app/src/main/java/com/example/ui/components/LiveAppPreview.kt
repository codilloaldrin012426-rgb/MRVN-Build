package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.ProjectConfig
import com.example.data.model.WebSourceMode
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveAppPreviewFrame(
    project: ProjectConfig,
    localEntryUrl: String,
    reloadNonce: Int,
    modifier: Modifier = Modifier
) {
    var showSplash by remember(project.id) { mutableStateOf(false) }
    var splashTrigger by remember { mutableIntStateOf(0) }
    var pageProgress by remember { mutableIntStateOf(100) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val targetUrl = remember(project.webSourceMode, project.websiteUrl, localEntryUrl) {
        if (project.webSourceMode == WebSourceMode.LOCAL_HTML_ZIP && localEntryUrl.isNotBlank()) {
            localEntryUrl
        } else {
            val raw = project.websiteUrl.trim()
            if (raw.startsWith("http://") || raw.startsWith("https://") || raw.startsWith("file://")) {
                raw
            } else if (raw.isNotEmpty()) {
                "https://$raw"
            } else {
                localEntryUrl
            }
        }
    }

    LaunchedEffect(splashTrigger) {
        if (splashTrigger > 0 && project.splashEnabled) {
            showSplash = true
            delay(project.splashDurationMs.toLong().coerceIn(500L, 4500L))
            showSplash = false
        }
    }

    LaunchedEffect(reloadNonce, targetUrl) {
        if (targetUrl.isNotBlank()) {
            webViewRef?.loadUrl(targetUrl)
        }
    }

    val statusBarColor = parseHexColor(project.statusBarColorHex, Color(0xFF120B2E))
    val navBarColor = parseHexColor(project.navigationBarColorHex, Color(0xFF090714))
    val primaryColor = parseHexColor(project.primaryColorHex, Color(0xFF8B5CF6))

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Preview Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Live App Preview", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (project.webSourceMode == WebSourceMode.LOCAL_HTML_ZIP) "Local /assets/index.html" else targetUrl,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (project.splashEnabled) {
                    FilledTonalButton(
                        onClick = { splashTrigger += 1 },
                        modifier = Modifier.testTag("replay_splash_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Splash")
                    }
                }
                IconButton(
                    onClick = { webViewRef?.reload() },
                    modifier = Modifier.testTag("reload_preview_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reload preview")
                }
            }
        }

        // Phone Mockup Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(470.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFF06040D))
                .border(3.dp, primaryColor.copy(alpha = 0.65f), RoundedCornerShape(30.dp))
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (project.appDarkMode) Color(0xFF0B0818) else Color.White)
            ) {
                // Status bar (hidden in Fullscreen mode)
                if (!project.fullscreenEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(statusBarColor)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            project.appName.take(18),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Icon(Icons.Filled.SignalCellularAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                        }
                    }
                }

                if (pageProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { pageProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = primaryColor
                    )
                }

                // WebView + Splash Overlay
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = project.jsEnabled
                                settings.domStorageEnabled = project.domStorageEnabled
                                settings.allowFileAccess = true
                                @Suppress("DEPRECATION")
                                settings.allowFileAccessFromFileURLs = true
                                settings.cacheMode = if (project.offlineCacheEnabled) {
                                    WebSettings.LOAD_DEFAULT
                                } else {
                                    WebSettings.LOAD_NO_CACHE
                                }
                                if (project.customUserAgent.isNotBlank()) {
                                    settings.userAgentString = project.customUserAgent
                                }
                                webViewClient = WebViewClient()
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        pageProgress = newProgress
                                    }
                                }
                                if (targetUrl.isNotBlank()) {
                                    loadUrl(targetUrl)
                                }
                                webViewRef = this
                            }
                        },
                        update = { wv ->
                            wv.settings.javaScriptEnabled = project.jsEnabled
                            wv.settings.domStorageEnabled = project.domStorageEnabled
                            webViewRef = wv
                        }
                    )

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(parseHexColor(project.splashBackgroundHex, Color(0xFF120B2E))),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProjectIconBadge(
                                    appName = project.appName,
                                    iconUri = project.splashLogoUri.ifBlank { project.iconUri },
                                    primaryHex = project.primaryColorHex,
                                    accentHex = project.themeColorHex,
                                    size = 76.dp
                                )
                                Text(
                                    text = project.splashTitle.ifBlank { project.appName },
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "${project.splashDurationMs} ms splash",
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                // AdMob Banner slot preview
                if (project.adMobEnabled) {
                    Surface(
                        color = Color(0xFF1D1836),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "AdMob Banner Ready",
                                color = Color(0xFF22D3EE),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                project.adMobBannerId.takeLast(14),
                                color = Color(0xFFB8B0D8),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                // Navigation bar preview
                if (!project.fullscreenEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .background(navBarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.45f))
                        )
                    }
                }
            }
        }
    }
}

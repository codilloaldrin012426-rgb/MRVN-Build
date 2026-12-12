package com.example.data.model

enum class AppType(val label: String, val subtitle: String) {
    WEBVIEW_APP("WebView App", "Wrap a live website URL in a Kotlin WebView shell"),
    HTML_TO_APK("HTML / ZIP App", "Bundle local HTML, CSS, JS, or ZIP into /assets"),
    WEB_APP_TO_APK("PWA / Web App", "Responsive web app with DOM storage & offline cache"),
    GAME_WEB_APP("HTML5 Game App", "Fullscreen landscape/portrait WebView game container"),
    BLANK_APP("Blank Starter", "Minimal Gradle + MainActivity.kt starter project")
}

enum class WebSourceMode(val label: String) {
    WEBSITE_URL("Website URL"),
    LOCAL_HTML_ZIP("HTML / CSS / JS / ZIP")
}

enum class ScreenOrientation(val label: String, val manifestValue: String) {
    PORTRAIT("Portrait", "portrait"),
    LANDSCAPE("Landscape", "landscape"),
    BOTH("Both (Auto)", "unspecified")
}

enum class AppFontChoice(val label: String, val cssFamily: String) {
    PLUS_JAKARTA_SANS("Plus Jakarta Sans", "'Plus Jakarta Sans', sans-serif"),
    SPACE_GROTESK("Space Grotesk", "'Space Grotesk', sans-serif"),
    ROBOTO("Roboto", "'Roboto', sans-serif"),
    JETBRAINS_MONO("JetBrains Mono", "'JetBrains Mono', monospace"),
    SERIF("Classic Serif", "Georgia, serif"),
    SANS_SERIF("Clean Sans", "system-ui, sans-serif")
}

enum class CodeLanguage(val label: String, val extension: String) {
    KOTLIN("Kotlin", "kt"),
    XML("XML", "xml"),
    GRADLE("Gradle KTS", "kts"),
    YAML("YAML", "yml"),
    HTML("HTML", "html"),
    CSS("CSS", "css"),
    JS("JavaScript", "js")
}

data class ProjectCodeFile(
    val relativePath: String,
    val displayName: String,
    val language: CodeLanguage,
    val isAsset: Boolean = false
)

data class TemplateItem(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val appType: AppType,
    val defaultPackageSuffix: String,
    val accentColorHex: String,
    val secondaryColorHex: String,
    val tags: List<String>,
    val htmlContent: String,
    val cssContent: String,
    val jsContent: String
)

data class KeystoreInfo(
    val debugAlias: String,
    val releaseAlias: String,
    val algorithm: String,
    val sha256Fingerprint: String,
    val sha1Fingerprint: String,
    val subjectDn: String,
    val createdAt: Long,
    val keystorePath: String
)

data class GitHubConfig(
    val owner: String = "",
    val repo: String = "",
    val branch: String = "main",
    val workflowFile: String = "build-apk.yml",
    val personalAccessToken: String = ""
) {
    val isConfigured: Boolean
        get() = owner.isNotBlank() && repo.isNotBlank() && personalAccessToken.isNotBlank()
}

data class GitHubJobStep(
    val number: Int,
    val name: String,
    val status: String,
    val conclusion: String?
)

data class GitHubArtifactInfo(
    val id: Long,
    val name: String,
    val sizeInBytes: Long,
    val archiveDownloadUrl: String
)

data class GitHubBuildRunState(
    val isWorking: Boolean = false,
    val actionMessage: String = "",
    val runId: Long? = null,
    val status: String = "idle", // idle, dispatching, queued, in_progress, completed
    val conclusion: String? = null, // success, failure, cancelled, etc.
    val htmlUrl: String = "",
    val headSha: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
    val steps: List<GitHubJobStep> = emptyList(),
    val artifacts: List<GitHubArtifactInfo> = emptyList(),
    val errorLogs: String = "",
    val downloadedApkPath: String = "",
    val downloadedApkSizeBytes: Long = 0L,
    val downloadedApkSha256: String = "",
    val hasClassesDex: Boolean = false,
    val hasAndroidManifest: Boolean = false,
    val hasResourcesArsc: Boolean = false
)

data class ProjectConfig(
    val id: Long = 0,
    val appName: String = "My WebView App",
    val packageName: String = "com.mrvn.webviewapp",
    val versionName: String = "1.0.0",
    val versionCode: Int = 1,
    val appType: AppType = AppType.WEBVIEW_APP,
    val webSourceMode: WebSourceMode = WebSourceMode.WEBSITE_URL,
    val websiteUrl: String = "https://example.com",
    val iconUri: String = "",
    val splashLogoUri: String = "",
    val splashEnabled: Boolean = true,
    val splashDurationMs: Int = 1500,
    val splashBackgroundHex: String = "#120B2E",
    val splashTitle: String = "My WebView App",
    // WebView Pro flags
    val jsEnabled: Boolean = true,
    val domStorageEnabled: Boolean = true,
    val fileUploadEnabled: Boolean = true,
    val downloadManagerEnabled: Boolean = true,
    val pullToRefreshEnabled: Boolean = true,
    val offlineCacheEnabled: Boolean = true,
    val fullscreenEnabled: Boolean = false,
    val customUserAgent: String = "Mozilla/5.0 (Linux; Android 14; MRVN-WebView) AppleWebKit/537.36 Chrome/128.0 Mobile Safari/537.36",
    val externalLinksInBrowser: Boolean = true,
    val deepLinkEnabled: Boolean = true,
    val deepLinkScheme: String = "mrvnapp",
    val deepLinkHost: String = "open",
    // Customization Studio
    val primaryColorHex: String = "#8B5CF6",
    val themeColorHex: String = "#3B82F6",
    val statusBarColorHex: String = "#120B2E",
    val navigationBarColorHex: String = "#090714",
    val appDarkMode: Boolean = true,
    val fontChoice: AppFontChoice = AppFontChoice.PLUS_JAKARTA_SANS,
    val orientation: ScreenOrientation = ScreenOrientation.PORTRAIT,
    // Permissions Manager
    val permInternet: Boolean = true,
    val permStorage: Boolean = false,
    val permCamera: Boolean = false,
    val permLocation: Boolean = false,
    val permMicrophone: Boolean = false,
    val permNotifications: Boolean = true,
    // Monetization
    val adMobEnabled: Boolean = false,
    val adMobAppId: String = "ca-app-pub-3940256099942544~3347511713",
    val adMobBannerId: String = "ca-app-pub-3940256099942544/6300978111",
    val adMobInterstitialId: String = "ca-app-pub-3940256099942544/1033173712",
    val adMobRewardedId: String = "ca-app-pub-3940256099942544/5224354917",
    val iapEnabled: Boolean = false,
    val iapProductIds: String = "pro_unlock,remove_ads",
    // Metadata
    val templateId: String = "",
    val assetFileCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

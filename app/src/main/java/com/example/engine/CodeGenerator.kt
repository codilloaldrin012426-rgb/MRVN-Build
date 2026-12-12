package com.example.engine

import com.example.data.model.CodeLanguage
import com.example.data.model.ProjectCodeFile
import com.example.data.model.ProjectConfig
import com.example.data.model.WebSourceMode

object CodeGenerator {

    fun listCoreSourceFiles(): List<ProjectCodeFile> = listOf(
        ProjectCodeFile("app/src/main/java/MainActivity.kt", "MainActivity.kt", CodeLanguage.KOTLIN),
        ProjectCodeFile("app/src/main/AndroidManifest.xml", "AndroidManifest.xml", CodeLanguage.XML),
        ProjectCodeFile("app/build.gradle.kts", "app/build.gradle.kts", CodeLanguage.GRADLE),
        ProjectCodeFile("build.gradle.kts", "build.gradle.kts", CodeLanguage.GRADLE),
        ProjectCodeFile("settings.gradle.kts", "settings.gradle.kts", CodeLanguage.GRADLE),
        ProjectCodeFile("gradle.properties", "gradle.properties", CodeLanguage.GRADLE),
        ProjectCodeFile(".github/workflows/build-apk.yml", "build-apk.yml", CodeLanguage.YAML),
        ProjectCodeFile("app/src/main/res/layout/activity_main.xml", "activity_main.xml", CodeLanguage.XML),
        ProjectCodeFile("app/src/main/res/values/strings.xml", "strings.xml", CodeLanguage.XML),
        ProjectCodeFile("app/src/main/res/values/colors.xml", "colors.xml", CodeLanguage.XML),
        ProjectCodeFile("app/src/main/res/values/themes.xml", "themes.xml", CodeLanguage.XML)
    )

    fun generateFileContent(config: ProjectConfig, relativePath: String): String {
        return when (relativePath) {
            "app/src/main/java/MainActivity.kt" -> generateMainActivityKt(config)
            "app/src/main/AndroidManifest.xml" -> generateAndroidManifest(config)
            "app/build.gradle.kts" -> generateAppBuildGradleKts(config)
            "build.gradle.kts" -> generateRootBuildGradleKts()
            "settings.gradle.kts" -> generateSettingsGradleKts(config)
            "gradle.properties" -> generateGradleProperties()
            ".github/workflows/build-apk.yml" -> generateGitHubWorkflowYml()
            "app/src/main/res/layout/activity_main.xml" -> generateActivityMainXml(config)
            "app/src/main/res/values/strings.xml" -> generateStringsXml(config)
            "app/src/main/res/values/colors.xml" -> generateColorsXml(config)
            "app/src/main/res/values/themes.xml" -> generateThemesXml(config)
            else -> ""
        }
    }

    fun generateRootBuildGradleKts(): String = """plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}
"""

    fun generateSettingsGradleKts(c: ProjectConfig): String {
        val safeRoot = c.appName.replace("\"", "").replace("'", "").ifBlank { "MrvnWebApp" }
        return """pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "$safeRoot"
include(":app")
"""
    }

    fun generateGradleProperties(): String = """org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
"""

    fun generateGitHubWorkflowYml(): String = """name: Build Signed APK
on:
  workflow_dispatch:
    inputs:
      project_name:
        description: 'Project name'
        required: true
        default: 'MRVN App'
      package_name:
        description: 'Package name'
        required: true
        default: 'com.mrvn.webviewstarter'
      version_name:
        description: 'Version name'
        required: true
        default: '1.0.0'
      version_code:
        description: 'Version code'
        required: true
        default: '1'
      app_name:
        description: 'App display name'
        required: true
        default: 'MRVN App'
      web_url:
        description: 'Website URL to wrap'
        required: true
        default: 'https://example.com'
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Decode Keystore
        run: |
          echo "${'$'}{{ secrets.KEYSTORE_BASE64 }}" | base64 --decode > release.keystore
          ls -lh release.keystore
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'
      - name: Setup Gradle Wrapper
        uses: gradle/actions/setup-gradle@v3
      - name: Build Signed Release APK
        env:
          KEYSTORE_PASSWORD: ${'$'}{{ secrets.KEYSTORE_PASSWORD }}
          KEY_ALIAS: ${'$'}{{ secrets.KEY_ALIAS }}
          KEY_PASSWORD: ${'$'}{{ secrets.KEY_PASSWORD }}
        run: |
          chmod +x gradlew
          ./gradlew assembleRelease \
            -Pandroid.injected.signing.store.file=${'$'}PWD/release.keystore \
            -Pandroid.injected.signing.store.password=${'$'}KEYSTORE_PASSWORD \
            -Pandroid.injected.signing.key.alias=${'$'}KEY_ALIAS \
            -Pandroid.injected.signing.key.password=${'$'}KEY_PASSWORD \
            --stacktrace
      - name: Upload APK Artifact
        uses: actions/upload-artifact@v4
        with:
          name: ${'$'}{{ inputs.project_name }}-v${'$'}{{ inputs.version_name }}-release
          path: app/build/outputs/apk/release/*.apk
          if-no-files-found: error
"""

    fun generateAppBuildGradleKts(c: ProjectConfig): String {
        val adMobDep = if (c.adMobEnabled) {
            "\n    implementation(\"com.google.android.gms:play-services-ads:23.3.0\")"
        } else ""
        val iapDep = if (c.iapEnabled) {
            "\n    implementation(\"com.android.billingclient:billing:7.1.1\")"
        } else ""

        return """plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "${c.packageName}"
    compileSdk = 35

    defaultConfig {
        applicationId = "${c.packageName}"
        minSdk = 24
        targetSdk = 35
        versionCode = ${c.versionCode}
        versionName = "${c.versionName}"
    }

    signingConfigs {
        val injectedStore = findProperty("android.injected.signing.store.file")?.toString()
        val envStore = System.getenv("KEYSTORE_PATH")
        val resolvedStore = injectedStore ?: envStore
        if (!resolvedStore.isNullOrBlank()) {
            create("release") {
                storeFile = file(resolvedStore)
                storePassword = findProperty("android.injected.signing.store.password")?.toString()
                    ?: System.getenv("KEYSTORE_PASSWORD")
                    ?: System.getenv("STORE_PASSWORD")
                    ?: ""
                keyAlias = findProperty("android.injected.signing.key.alias")?.toString()
                    ?: System.getenv("KEY_ALIAS")
                    ?: "upload"
                keyPassword = findProperty("android.injected.signing.key.password")?.toString()
                    ?: System.getenv("KEY_PASSWORD")
                    ?: ""
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.webkit:webkit:1.11.0")$adMobDep$iapDep
}
"""
    }

    fun generateMainActivityKt(c: ProjectConfig): String {
        val entryUrl = if (c.webSourceMode == WebSourceMode.LOCAL_HTML_ZIP) {
            "file:///android_asset/index.html"
        } else {
            c.websiteUrl.ifBlank { "https://example.com" }
        }
        val safeUrl = entryUrl.replace("\"", "\\\"")
        val safeUa = c.customUserAgent.replace("\"", "\\\"")

        val adMobImports = if (c.adMobEnabled) {
            """
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback"""
        } else ""

        val adMobProps = if (c.adMobEnabled) {
            """
    private var adBannerView: AdView? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null"""
        } else ""

        val adMobInit = if (c.adMobEnabled) {
            """
        MobileAds.initialize(this) {}
        adBannerView = findViewById(R.id.adView)
        adBannerView?.loadAd(AdRequest.Builder().build())
        InterstitialAd.load(this, "${c.adMobInterstitialId}", AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
            }
        )
        RewardedAd.load(this, "${c.adMobRewardedId}", AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
            }
        )"""
        } else ""

        val splashBlock = if (c.splashEnabled) {
            """
        val splashOverlay = findViewById<View>(R.id.splashOverlay)
        splashOverlay.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({
            splashOverlay.animate().alpha(0f).setDuration(250L).withEndAction {
                splashOverlay.visibility = View.GONE
            }.start()
        }, ${c.splashDurationMs}L)"""
        } else ""

        val downloadBlock = if (c.downloadManagerEnabled) {
            """
        webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setMimeType(mimetype)
                addRequestHeader("User-Agent", userAgent)
                val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
                setTitle(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dm = getSystemService(DOWNLOAD_SERVICE) as? DownloadManager
            dm?.enqueue(request)
            Toast.makeText(this, "Downloading file...", Toast.LENGTH_SHORT).show()
        }"""
        } else ""

        return """package ${c.packageName}

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout$adMobImports

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    private var filePathCallback: ValueCallback<Array<Uri>>? = null$adMobProps

    private val entryUrl = "$safeUrl"

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val results = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        filePathCallback?.onReceiveValue(results)
        filePathCallback = null
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemUiAndColors()
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        progressBar = findViewById(R.id.progressBar)

        swipeRefresh.isEnabled = ${c.pullToRefreshEnabled}
        swipeRefresh.setColorSchemeColors(Color.parseColor("${c.primaryColorHex}"))
        swipeRefresh.setOnRefreshListener { webView.reload() }
$splashBlock
$adMobInit

        configureWebView()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        val deepLinkUri = intent?.data
        if (${c.deepLinkEnabled} && deepLinkUri != null) {
            webView.loadUrl(deepLinkUri.toString())
        } else {
            webView.loadUrl(entryUrl)
        }
    }

    private fun applySystemUiAndColors() {
        window.statusBarColor = Color.parseColor("${c.statusBarColorHex}")
        window.navigationBarColor = Color.parseColor("${c.navigationBarColorHex}")
        if (${c.fullscreenEnabled}) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false)
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        webView.settings.apply {
            javaScriptEnabled = ${c.jsEnabled}
            domStorageEnabled = ${c.domStorageEnabled}
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            userAgentString = "$safeUa"
            cacheMode = if (${c.offlineCacheEnabled} && !isNetworkOnline()) {
                WebSettings.LOAD_CACHE_ELSE_NETWORK
            } else if (${c.offlineCacheEnabled}) {
                WebSettings.LOAD_DEFAULT
            } else {
                WebSettings.LOAD_NO_CACHE
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
                swipeRefresh.isRefreshing = false
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val targetUrl = request?.url?.toString() ?: return false
                val entryHost = Uri.parse(entryUrl).host
                if (${c.externalLinksInBrowser} && !targetUrl.startsWith("file://") &&
                    (entryHost == null || !targetUrl.contains(entryHost))
                ) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                    return true
                }
                return false
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
            }

            override fun onShowFileChooser(
                webView: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {
                if (!${c.fileUploadEnabled}) return false
                filePathCallback?.onReceiveValue(null)
                filePathCallback = callback
                val intent = params?.createIntent() ?: return false
                fileChooserLauncher.launch(intent)
                return true
            }
        }
$downloadBlock
    }

    private fun isNetworkOnline(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
"""
    }

    fun generateAndroidManifest(c: ProjectConfig): String {
        val permissions = buildList {
            if (c.permInternet) {
                add("""    <uses-permission android:name="android.permission.INTERNET" />""")
                add("""    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />""")
            }
            if (c.permStorage) {
                add("""    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />""")
            }
            if (c.permCamera) {
                add("""    <uses-permission android:name="android.permission.CAMERA" />""")
            }
            if (c.permLocation) {
                add("""    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />""")
                add("""    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />""")
            }
            if (c.permMicrophone) {
                add("""    <uses-permission android:name="android.permission.RECORD_AUDIO" />""")
            }
            if (c.permNotifications) {
                add("""    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />""")
            }
        }.joinToString("\n")

        val adMobMeta = if (c.adMobEnabled) {
            """
        <meta-data
            android:name="com.google.android.gms.ads.APPLICATION_ID"
            android:value="${c.adMobAppId}" />"""
        } else ""

        val deepLinkFilter = if (c.deepLinkEnabled) {
            """
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="${c.deepLinkScheme}" android:host="${c.deepLinkHost}" />
            </intent-filter>"""
        } else ""

        return """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

$permissions

    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:usesCleartextTraffic="true"
        android:theme="@style/Theme.MrvnGeneratedApp">$adMobMeta
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="${c.orientation.manifestValue}"
            android:configChanges="orientation|screenSize|keyboardHidden">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>$deepLinkFilter
        </activity>
    </application>

</manifest>
"""
    }

    fun generateActivityMainXml(c: ProjectConfig): String {
        val adBannerXml = if (c.adMobEnabled) {
            """
    <com.google.android.gms.ads.AdView
        xmlns:ads="http://schemas.android.com/apk/res-auto"
        android:id="@+id/adView"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_alignParentBottom="true"
        ads:adSize="BANNER"
        ads:adUnitId="${c.adMobBannerId}" />"""
        } else ""

        val swipeAbove = if (c.adMobEnabled) "\n        android:layout_above=\"@id/adView\"" else ""

        return """<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/app_surface">

    <androidx.swiperefreshlayout.widget.SwipeRefreshLayout
        android:id="@+id/swipeRefresh"
        android:layout_width="match_parent"
        android:layout_height="match_parent"$swipeAbove>

        <WebView
            android:id="@+id/webView"
            android:layout_width="match_parent"
            android:layout_height="match_parent" />

    </androidx.swiperefreshlayout.widget.SwipeRefreshLayout>

    <ProgressBar
        android:id="@+id/progressBar"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="3dp"
        android:progressTint="@color/colorPrimary"
        android:visibility="gone" />$adBannerXml

    <LinearLayout
        android:id="@+id/splashOverlay"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="${c.splashBackgroundHex}"
        android:gravity="center"
        android:orientation="vertical"
        android:visibility="${if (c.splashEnabled) "visible" else "gone"}">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/splash_title"
            android:textColor="#FFFFFF"
            android:textSize="22sp"
            android:textStyle="bold" />
    </LinearLayout>

</RelativeLayout>
"""
    }

    fun generateStringsXml(c: ProjectConfig): String {
        val escapedName = c.appName.replace("&", "&amp;").replace("<", "&lt;")
        val escapedSplash = c.splashTitle.replace("&", "&amp;").replace("<", "&lt;")
        return """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">$escapedName</string>
    <string name="splash_title">$escapedSplash</string>
</resources>
"""
    }

    fun generateColorsXml(c: ProjectConfig): String {
        val surface = if (c.appDarkMode) "#0E0B1D" else "#FFFFFF"
        return """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="colorPrimary">${c.primaryColorHex}</color>
    <color name="colorTheme">${c.themeColorHex}</color>
    <color name="statusBarColor">${c.statusBarColorHex}</color>
    <color name="navigationBarColor">${c.navigationBarColorHex}</color>
    <color name="app_surface">$surface</color>
</resources>
"""
    }

    fun generateThemesXml(c: ProjectConfig): String {
        val parent = if (c.appDarkMode) "Theme.Material3.Dark.NoActionBar" else "Theme.Material3.Light.NoActionBar"
        return """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.MrvnGeneratedApp" parent="$parent">
        <item name="colorPrimary">@color/colorPrimary</item>
        <item name="android:statusBarColor">@color/statusBarColor</item>
        <item name="android:navigationBarColor">@color/navigationBarColor</item>
    </style>
</resources>
"""
    }

    fun generateDefaultHtml(c: ProjectConfig): String {
        val bg = if (c.appDarkMode) "#0B0818" else "#F7F6FC"
        val card = if (c.appDarkMode) "#17122E" else "#FFFFFF"
        val fg = if (c.appDarkMode) "#F5F3FF" else "#15102E"
        val sub = if (c.appDarkMode) "#B7AFD9" else "#5A5280"
        return """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${c.appName}</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body style="--primary:${c.primaryColorHex};--accent:${c.themeColorHex};--bg:$bg;--card:$card;--fg:$fg;--sub:$sub;--font:${c.fontChoice.cssFamily};">
  <header class="hero">
    <span class="badge">${c.appType.label}</span>
    <h1>${c.appName}</h1>
    <p>${c.packageName} &bull; v${c.versionName}</p>
  </header>
  <main class="card">
    <h2>Android WebView Project</h2>
    <p>Edit assets/index.html, MainActivity.kt, or configure a Website URL, then compile via GitHub Actions.</p>
    <button id="pingBtn" type="button">Test JavaScript</button>
    <p id="pingOut" class="status"></p>
  </main>
  <script src="app.js"></script>
</body>
</html>
"""
    }

    fun generateDefaultCss(): String = """* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  font-family: var(--font, sans-serif);
  background: var(--bg, #0B0818);
  color: var(--fg, #F5F3FF);
  padding: 20px;
  line-height: 1.5;
}
.hero {
  background: linear-gradient(135deg, var(--primary, #8B5CF6), var(--accent, #3B82F6));
  border-radius: 18px;
  padding: 20px;
  color: #fff;
  margin-bottom: 16px;
}
.badge {
  display: inline-block;
  font-size: 11px;
  font-weight: 700;
  background: rgba(255,255,255,0.2);
  padding: 4px 10px;
  border-radius: 999px;
  margin-bottom: 8px;
}
.card {
  background: var(--card, #17122E);
  border-radius: 16px;
  padding: 18px;
  border: 1px solid rgba(139,92,246,0.25);
}
.card p { color: var(--sub, #B7AFD9); margin: 8px 0 14px; font-size: 14px; }
button {
  background: var(--primary, #8B5CF6);
  color: #fff;
  border: none;
  padding: 12px 18px;
  border-radius: 10px;
  font-weight: 600;
}
.status { margin-top: 10px; color: #22D3EE; font-size: 13px; }
"""

    fun generateDefaultJs(): String = """document.addEventListener('DOMContentLoaded', () => {
  const btn = document.getElementById('pingBtn');
  const out = document.getElementById('pingOut');
  if (btn && out) {
    let taps = 0;
    btn.addEventListener('click', () => {
      taps += 1;
      out.textContent = 'JavaScript active (' + taps + ')';
    });
  }
});
"""
}

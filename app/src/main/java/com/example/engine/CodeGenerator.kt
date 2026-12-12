package com.example.engine

import com.example.data.model.CodeLanguage
import com.example.data.model.ProjectCodeFile
import com.example.data.model.ProjectConfig
import com.example.data.model.WebSourceMode

object CodeGenerator {

    fun listCoreSourceFiles(): List<ProjectCodeFile> = listOf(
        ProjectCodeFile("app/src/main/java/MainActivity.java", "MainActivity.java", CodeLanguage.JAVA),
        ProjectCodeFile("app/src/main/AndroidManifest.xml", "AndroidManifest.xml", CodeLanguage.XML),
        ProjectCodeFile("app/build.gradle", "build.gradle", CodeLanguage.GRADLE),
        ProjectCodeFile("app/src/main/res/layout/activity_main.xml", "activity_main.xml", CodeLanguage.XML),
        ProjectCodeFile("app/src/main/res/values/strings.xml", "strings.xml", CodeLanguage.XML),
        ProjectCodeFile("app/src/main/res/values/colors.xml", "colors.xml", CodeLanguage.XML),
        ProjectCodeFile("app/src/main/res/values/themes.xml", "themes.xml", CodeLanguage.XML)
    )

    fun generateFileContent(config: ProjectConfig, relativePath: String): String {
        return when (relativePath) {
            "app/src/main/java/MainActivity.java" -> generateMainActivityJava(config)
            "app/src/main/AndroidManifest.xml" -> generateAndroidManifest(config)
            "app/build.gradle" -> generateAppBuildGradle(config)
            "app/src/main/res/layout/activity_main.xml" -> generateActivityMainXml(config)
            "app/src/main/res/values/strings.xml" -> generateStringsXml(config)
            "app/src/main/res/values/colors.xml" -> generateColorsXml(config)
            "app/src/main/res/values/themes.xml" -> generateThemesXml(config)
            else -> ""
        }
    }

    fun generateMainActivityJava(c: ProjectConfig): String {
        val entryUrl = if (c.webSourceMode == WebSourceMode.LOCAL_HTML_ZIP) {
            "file:///android_asset/index.html"
        } else {
            c.websiteUrl.ifBlank { "https://example.com" }
        }
        val safeUrl = entryUrl.replace("\"", "\\\"")
        val safeUa = c.customUserAgent.replace("\"", "\\\"")
        val adMobImports = if (c.adMobEnabled) {
            """
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
            """.trimIndent()
        } else ""

        val iapImports = if (c.iapEnabled) {
            """
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingResult;
            """.trimIndent()
        } else ""

        val adMobFields = if (c.adMobEnabled) {
            """
    private AdView adBannerView;
    private InterstitialAd mInterstitialAd;
    private RewardedAd mRewardedAd;
            """.trimIndent()
        } else ""

        val adMobInit = if (c.adMobEnabled) {
            """
        // Initialize Google Mobile Ads SDK (MRVN Monetization Engine)
        MobileAds.initialize(this, initializationStatus -> {});
        adBannerView = findViewById(R.id.adView);
        if (adBannerView != null) {
            adBannerView.loadAd(new AdRequest.Builder().build());
        }
        loadInterstitialAd();
        loadRewardedAd();
            """.trimIndent()
        } else ""

        val adMobMethods = if (c.adMobEnabled) {
            """
    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, "${c.adMobInterstitialId}", adRequest,
            new InterstitialAdLoadCallback() {
                @Override
                public void onAdLoaded(InterstitialAd interstitialAd) {
                    mInterstitialAd = interstitialAd;
                }
            });
    }

    private void loadRewardedAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, "${c.adMobRewardedId}", adRequest,
            new RewardedAdLoadCallback() {
                @Override
                public void onAdLoaded(RewardedAd rewardedAd) {
                    mRewardedAd = rewardedAd;
                }
            });
    }

    public void showInterstitialIfReady() {
        if (mInterstitialAd != null) {
            mInterstitialAd.show(this);
        }
    }
            """.trimIndent()
        } else ""

        val iapMethod = if (c.iapEnabled) {
            """
    private void setupPlayBilling() {
        BillingClient billingClient = BillingClient.newBuilder(this)
            .enablePendingPurchases()
            .setListener((billingResult, purchases) -> { /* Handle purchases: ${c.iapProductIds} */ })
            .build();
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult result) {
                // Ready for SKU queries: ${c.iapProductIds}
            }
            @Override
            public void onBillingServiceDisconnected() {}
        });
    }
            """.trimIndent()
        } else ""

        val splashBlock = if (c.splashEnabled) {
            """
        View splashOverlay = findViewById(R.id.splashOverlay);
        if (splashOverlay != null) {
            splashOverlay.setVisibility(View.VISIBLE);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                splashOverlay.animate().alpha(0f).setDuration(280).withEndAction(() ->
                    splashOverlay.setVisibility(View.GONE)
                ).start();
            }, ${c.splashDurationMs});
        }
            """.trimIndent()
        } else ""

        val pullRefreshSetup = if (c.pullToRefreshEnabled) {
            """
        swipeRefreshLayout = findViewById(R.id.swipeRefresh);
        swipeRefreshLayout.setColorSchemeColors(Color.parseColor("${c.primaryColorHex}"));
        swipeRefreshLayout.setOnRefreshListener(() -> webView.reload());
            """.trimIndent()
        } else {
            """
        swipeRefreshLayout = findViewById(R.id.swipeRefresh);
        swipeRefreshLayout.setEnabled(false);
            """.trimIndent()
        }

        val downloadBlock = if (c.downloadManagerEnabled) {
            """
        webView.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setMimeType(mimetype);
            request.addRequestHeader("User-Agent", userAgent);
            request.setDescription("Downloading file...");
            request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimetype));
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                URLUtil.guessFileName(url, contentDisposition, mimetype));
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            if (dm != null) dm.enqueue(request);
            Toast.makeText(this, "Downloading via DownloadManager...", Toast.LENGTH_SHORT).show();
        });
            """.trimIndent()
        } else ""

        val fileUploadBlock = if (c.fileUploadEnabled) {
            """
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> filePathCallback,
                                             FileChooserParams fileChooserParams) {
                if (uploadMessage != null) uploadMessage.onReceiveValue(null);
                uploadMessage = filePathCallback;
                Intent intent = fileChooserParams.createIntent();
                fileChooserLauncher.launch(intent);
                return true;
            }
            """.trimIndent()
        } else ""

        return """package ${c.packageName};

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
$adMobImports
$iapImports

/**
 * Generated by MRVN APK Builder Pro
 * App: ${c.appName} (${c.appType.label})
 * Developer: Marvin Codillo Engine v2.4
 */
public class MainActivity extends AppCompatActivity {

    private static final String ENTRY_URL = "$safeUrl";
    private WebView webView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private ValueCallback<Uri[]> uploadMessage;
$adMobFields

    private final ActivityResultLauncher<Intent> fileChooserLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (uploadMessage == null) return;
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(result.getResultCode(), result.getData());
            uploadMessage.onReceiveValue(results);
            uploadMessage = null;
        });

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applySystemColorsAndFullscreen();
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);

$pullRefreshSetup
$splashBlock
$adMobInit
${if (c.iapEnabled) "        setupPlayBilling();" else ""}

        configureWebView();

        // Deep link handling
        Uri deepLinkData = getIntent() != null ? getIntent().getData() : null;
        if (${c.deepLinkEnabled} && deepLinkData != null) {
            webView.loadUrl(deepLinkData.toString());
        } else {
            webView.loadUrl(ENTRY_URL);
        }
    }

    private void applySystemColorsAndFullscreen() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("${c.statusBarColorHex}"));
        window.setNavigationBarColor(Color.parseColor("${c.navigationBarColorHex}"));
        if (${c.fullscreenEnabled}) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false);
            } else {
                window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                );
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(${c.jsEnabled});
        settings.setDomStorageEnabled(${c.domStorageEnabled});
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUserAgentString("$safeUa");

        if (${c.offlineCacheEnabled}) {
            settings.setCacheMode(isNetworkAvailable() ? WebSettings.LOAD_DEFAULT : WebSettings.LOAD_CACHE_ELSE_NETWORK);
        } else {
            settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String targetUrl = request.getUrl().toString();
                if (${c.externalLinksInBrowser} && !targetUrl.startsWith("file://") && !targetUrl.contains(Uri.parse(ENTRY_URL).getHost() + "")) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)));
                    return true;
                }
                return false;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (progressBar != null) progressBar.setProgress(newProgress);
            }
$fileUploadBlock
        });

$downloadBlock
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo active = cm != null ? cm.getActiveNetworkInfo() : null;
        return active != null && active.isConnected();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
$adMobMethods
$iapMethod
}
""".trimStart()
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
            android:value="${c.adMobAppId}" />
            """.trimEnd()
        } else ""

        val deepLinkFilter = if (c.deepLinkEnabled) {
            """
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="${c.deepLinkScheme}" android:host="${c.deepLinkHost}" />
            </intent-filter>
            """.trimEnd()
        } else ""

        return """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="${c.packageName}">

$permissions

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:usesCleartextTraffic="true"
        android:theme="@style/Theme.MrvnGeneratedApp">
$adMobMeta
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="${c.orientation.manifestValue}"
            android:configChanges="orientation|screenSize|keyboardHidden">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
$deepLinkFilter
        </activity>
    </application>

</manifest>
"""
    }

    fun generateAppBuildGradle(c: ProjectConfig): String {
        val adMobDep = if (c.adMobEnabled) {
            "\n    implementation 'com.google.android.gms:play-services-ads:23.3.0'"
        } else ""
        val iapDep = if (c.iapEnabled) {
            "\n    implementation 'com.android.billingclient:billing:7.1.1'"
        } else ""

        return """plugins {
    id 'com.android.application'
}

android {
    namespace '${c.packageName}'
    compileSdk 35

    defaultConfig {
        applicationId "${c.packageName}"
        minSdk 24
        targetSdk 35
        versionCode ${c.versionCode}
        versionName "${c.versionName}"
    }

    buildTypes {
        release {
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    implementation 'androidx.webkit:webkit:1.11.0'$adMobDep$iapDep
}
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
        ads:adUnitId="${c.adMobBannerId}" />
            """.trimEnd()
        } else ""

        val swipeAbove = if (c.adMobEnabled) """        android:layout_above="@id/adView"""" else ""

        return """<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/app_surface">

    <androidx.swiperefreshlayout.widget.SwipeRefreshLayout
        android:id="@+id/swipeRefresh"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
$swipeAbove>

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
        android:visibility="gone" />
$adBannerXml
    <LinearLayout
        android:id="@+id/splashOverlay"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="${c.splashBackgroundHex}"
        android:gravity="center"
        android:orientation="vertical"
        android:visibility="${if (c.splashEnabled) "visible" else "gone"}">

        <ImageView
            android:layout_width="96dp"
            android:layout_height="96dp"
            android:src="@mipmap/ic_launcher"
            android:contentDescription="@string/app_name" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="@string/splash_title"
            android:textColor="#FFFFFF"
            android:textSize="18sp"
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
  <main class="grid">
    <section class="card">
      <h2>Ready for Packaging</h2>
      <p>Generated with MRVN APK Builder Pro. Edit HTML, CSS, or JavaScript in the Code Editor or upload a ZIP bundle.</p>
      <button id="pingBtn">Test Interactive JS</button>
      <p id="pingOut" class="status"></p>
    </section>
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
  border-radius: 20px;
  padding: 22px;
  color: #fff;
  margin-bottom: 16px;
}
.badge {
  display: inline-block;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  background: rgba(255,255,255,0.2);
  padding: 4px 10px;
  border-radius: 999px;
  margin-bottom: 8px;
}
.card {
  background: var(--card, #17122E);
  border-radius: 18px;
  padding: 18px;
  border: 1px solid rgba(139,92,246,0.25);
}
.card p { color: var(--sub, #B7AFD9); margin: 8px 0 14px; font-size: 14px; }
button {
  background: var(--primary, #8B5CF6);
  color: #fff;
  border: none;
  padding: 12px 18px;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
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
      out.textContent = 'WebView JS Bridge Active — Tap #' + taps;
    });
  }
});
"""
}

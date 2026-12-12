package com.example.data.templates

import com.example.data.model.AppType
import com.example.data.model.TemplateItem

object TemplatesRepository {

    val starterTemplate = TemplateItem(
        id = "tpl_real_webview_starter",
        name = "Real WebView Starter",
        category = "Android Gradle + Kotlin",
        description = "Generates a real, buildable Android Gradle project (MainActivity.kt, AndroidManifest.xml, build.gradle.kts, settings.gradle.kts, res/, assets/index.html, and GitHub Actions build-apk.yml).",
        appType = AppType.WEBVIEW_APP,
        defaultPackageSuffix = "webviewstarter",
        accentColorHex = "#8B5CF6",
        secondaryColorHex = "#3B82F6",
        tags = listOf("MainActivity.kt", "Gradle KTS", "WebView", "GitHub Actions"),
        htmlContent = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>WebView Starter</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body>
  <main class="shell">
    <h1>WebView Starter App</h1>
    <p>Edit <code>assets/index.html</code>, <code>MainActivity.kt</code>, or point to your live Website URL, then push and build via GitHub Actions.</p>
    <button id="checkBtn" type="button">Check WebView JS</button>
    <p id="statusText"></p>
  </main>
  <script src="app.js"></script>
</body>
</html>
""",
        cssContent = """* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  font-family: system-ui, -apple-system, sans-serif;
  background: #0B0818;
  color: #F5F3FF;
  padding: 24px;
}
.shell {
  background: #16112C;
  border: 1px solid #362C63;
  border-radius: 16px;
  padding: 20px;
}
h1 { font-size: 20px; margin-bottom: 10px; }
p { font-size: 14px; color: #C4B5FD; line-height: 1.5; margin-bottom: 14px; }
button {
  background: #8B5CF6;
  color: #FFFFFF;
  border: none;
  border-radius: 10px;
  padding: 12px 16px;
  font-weight: 600;
}
#statusText { margin-top: 12px; color: #22D3EE; font-size: 13px; }
""",
        jsContent = """document.addEventListener('DOMContentLoaded', () => {
  const btn = document.getElementById('checkBtn');
  const out = document.getElementById('statusText');
  if (btn && out) {
    btn.addEventListener('click', () => {
      out.textContent = 'WebView JavaScript runtime active.';
    });
  }
});
"""
    )

    val allTemplates: List<TemplateItem> = listOf(starterTemplate)
}

package com.example

import com.example.data.model.AppType
import com.example.data.model.CodeLanguage
import com.example.data.model.ProjectConfig
import com.example.data.model.WebSourceMode
import com.example.data.templates.TemplatesRepository
import com.example.engine.CodeGenerator
import com.example.engine.SyntaxHighlighter
import org.junit.Assert.assertTrue
import org.junit.Test

class BuilderEngineTest {

    @Test
    fun templatesAndSamplesMeetRequirements() {
        assertTrue(TemplatesRepository.allTemplates.size >= 20)
        assertTrue(TemplatesRepository.buildSampleProjects().size >= 12)
        assertTrue(TemplatesRepository.guideArticles.size >= 6)
    }

    @Test
    fun codeGeneratorIncludesWebViewAdMobAndPermissions() {
        val config = ProjectConfig(
            id = 42,
            appName = "Test Portal",
            packageName = "com.mrvn.portal",
            appType = AppType.WEBVIEW_APP,
            webSourceMode = WebSourceMode.WEBSITE_URL,
            websiteUrl = "https://example.org",
            jsEnabled = true,
            domStorageEnabled = true,
            pullToRefreshEnabled = true,
            adMobEnabled = true,
            permCamera = true,
            permLocation = true
        )
        val java = CodeGenerator.generateMainActivityJava(config)
        val manifest = CodeGenerator.generateAndroidManifest(config)
        val gradle = CodeGenerator.generateAppBuildGradle(config)

        assertTrue(java.contains("package com.mrvn.portal;"))
        assertTrue(java.contains("setJavaScriptEnabled(true)"))
        assertTrue(java.contains("MobileAds.initialize"))
        assertTrue(manifest.contains("android.permission.CAMERA"))
        assertTrue(manifest.contains("android.permission.ACCESS_FINE_LOCATION"))
        assertTrue(gradle.contains("play-services-ads"))
    }

    @Test
    fun syntaxHighlighterProducesAnnotatedStyles() {
        val annotated = SyntaxHighlighter.highlight(
            "public class MainActivity { String x = \"hello\"; }",
            CodeLanguage.JAVA,
            darkTheme = true
        )
        assertTrue(annotated.spanStyles.isNotEmpty())
    }
}

package com.example

import com.example.data.model.AppType
import com.example.data.model.CodeLanguage
import com.example.data.model.ProjectConfig
import com.example.data.model.WebSourceMode
import com.example.data.templates.TemplatesRepository
import com.example.engine.CodeGenerator
import com.example.engine.SyntaxHighlighter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class BuilderEngineTest {

    @Test
    fun onlyOneRealStarterTemplateExists() {
        assertEquals(1, TemplatesRepository.allTemplates.size)
        assertEquals("tpl_real_webview_starter", TemplatesRepository.allTemplates.first().id)
        assertEquals("Real WebView Starter", TemplatesRepository.allTemplates.first().name)
    }

    @Test
    fun codeGeneratorGeneratesCompleteRealGradleProjectFiles() {
        val config = ProjectConfig(
            id = 42,
            appName = "Test Portal",
            packageName = "com.mrvn.portal",
            versionName = "1.2.0",
            versionCode = 3,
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
        val kotlinMain = CodeGenerator.generateMainActivityKt(config)
        val manifest = CodeGenerator.generateAndroidManifest(config)
        val appGradle = CodeGenerator.generateAppBuildGradleKts(config)
        val rootGradle = CodeGenerator.generateRootBuildGradleKts()
        val settingsGradle = CodeGenerator.generateSettingsGradleKts(config)
        val workflowYml = CodeGenerator.generateGitHubWorkflowYml()

        assertTrue(kotlinMain.contains("package com.mrvn.portal"))
        assertTrue(kotlinMain.contains("class MainActivity : AppCompatActivity()"))
        assertTrue(kotlinMain.contains("javaScriptEnabled = true"))
        assertTrue(kotlinMain.contains("MobileAds.initialize(this)"))

        assertTrue(manifest.contains("android.permission.CAMERA"))
        assertTrue(manifest.contains("android.permission.ACCESS_FINE_LOCATION"))
        assertTrue(manifest.contains("""android:name=".MainActivity""""))

        assertTrue(appGradle.contains("""applicationId = "com.mrvn.portal""""))
        assertTrue(appGradle.contains("play-services-ads"))
        assertTrue(appGradle.contains("signingConfigs"))

        assertTrue(rootGradle.contains("com.android.application"))
        assertTrue(settingsGradle.contains("include(\":app\")"))
        assertTrue(workflowYml.contains("name: Build Signed APK"))
        assertTrue(workflowYml.contains("gradle/actions/setup-gradle@v3"))
        assertTrue(workflowYml.contains("secrets.KEYSTORE_BASE64"))
        assertTrue(workflowYml.contains("-Pandroid.injected.signing.store.file=\$PWD/release.keystore"))
        assertTrue(workflowYml.contains("actions/upload-artifact@v4"))
        assertFalse(workflowYml.contains("setup-android"))
        assertFalse(workflowYml.contains("Set up Android SDK"))
    }

    @Test
    fun syntaxHighlighterProducesAnnotatedStylesForKotlinYamlAndGradle() {
        val ktAnnotated = SyntaxHighlighter.highlight(
            "class MainActivity : AppCompatActivity() { val url = \"https://example.org\" }",
            CodeLanguage.KOTLIN,
            darkTheme = true
        )
        val ymlAnnotated = SyntaxHighlighter.highlight(
            "runs-on: ubuntu-latest\n# real CI workflow",
            CodeLanguage.YAML,
            darkTheme = true
        )
        val gradleAnnotated = SyntaxHighlighter.highlight(
            "plugins { id(\"com.android.application\") }",
            CodeLanguage.GRADLE,
            darkTheme = true
        )
        assertTrue(ktAnnotated.spanStyles.isNotEmpty())
        assertTrue(ymlAnnotated.spanStyles.isNotEmpty())
        assertTrue(gradleAnnotated.spanStyles.isNotEmpty())
    }

    @Test
    fun apkVerificationRejectsFakeApkWithoutClassesDexAndAcceptsValidStructure() {
        val fakeApk = File.createTempFile("fake_test", ".apk")
        val realApk = File.createTempFile("real_test", ".apk")
        try {
            ZipOutputStream(FileOutputStream(fakeApk)).use { zos ->
                zos.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zos.write(byteArrayOf(1, 2, 3))
                zos.closeEntry()
            }
            ZipOutputStream(FileOutputStream(realApk)).use { zos ->
                zos.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zos.write(byteArrayOf(1, 2, 3))
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("classes.dex"))
                zos.write(byteArrayOf(4, 5, 6))
                zos.closeEntry()
                zos.putNextEntry(ZipEntry("resources.arsc"))
                zos.write(byteArrayOf(7, 8, 9))
                zos.closeEntry()
            }

            fun hasRealApkEntries(file: File): Boolean {
                ZipFile(file).use { zip ->
                    val names = zip.entries().asSequence().map { it.name }.toSet()
                    return names.any { it.matches(Regex("classes\\d*\\.dex")) } &&
                        names.contains("AndroidManifest.xml") &&
                        names.contains("resources.arsc")
                }
            }

            assertFalse(hasRealApkEntries(fakeApk))
            assertTrue(hasRealApkEntries(realApk))
        } finally {
            fakeApk.delete()
            realApk.delete()
        }
    }
}

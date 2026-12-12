package com.example.engine

import android.content.Context
import com.example.data.model.ProjectConfig
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ProjectMaterializer(
    private val context: Context,
    private val htmlZipProcessor: HtmlZipProcessor
) {

    fun materializeGradleProject(config: ProjectConfig): File {
        val projectRoot = File(context.filesDir, "projects/${config.id}")
        val gradleDir = File(projectRoot, "gradle_project")
        if (gradleDir.exists()) gradleDir.deleteRecursively()
        gradleDir.mkdirs()

        val cleanPkg = config.packageName.ifBlank { "com.mrvn.webviewapp" }
        val pkgPath = cleanPkg.replace('.', '/')

        fun resolveOverrideOrGenerate(relPath: String): String {
            val overrideFile = File(projectRoot, "overrides/$relPath")
            if (overrideFile.exists()) {
                val existing = overrideFile.readText()
                if (relPath == ".github/workflows/build-apk.yml" && existing.contains("setup-android")) {
                    overrideFile.delete()
                } else {
                    return existing
                }
            }
            return CodeGenerator.generateFileContent(config, relPath)
        }

        fun writeFile(relPath: String, content: String) {
            val out = File(gradleDir, relPath)
            out.parentFile?.mkdirs()
            out.writeText(content)
        }

        // Core Gradle & GitHub Actions files
        writeFile("settings.gradle.kts", resolveOverrideOrGenerate("settings.gradle.kts"))
        writeFile("build.gradle.kts", resolveOverrideOrGenerate("build.gradle.kts"))
        writeFile("gradle.properties", resolveOverrideOrGenerate("gradle.properties"))
        writeFile("app/build.gradle.kts", resolveOverrideOrGenerate("app/build.gradle.kts"))
        writeFile(
            "app/proguard-rules.pro",
            "# ProGuard rules for ${config.appName}\n-keepclassmembers class * {\n    @android.webkit.JavascriptInterface <methods>;\n}\n"
        )
        writeFile(".github/workflows/build-apk.yml", resolveOverrideOrGenerate(".github/workflows/build-apk.yml"))

        // Kotlin MainActivity.kt in real package directory
        val mainActivityContent = resolveOverrideOrGenerate("app/src/main/java/MainActivity.kt")
        writeFile("app/src/main/java/$pkgPath/MainActivity.kt", mainActivityContent)

        // Manifest & Resources
        writeFile("app/src/main/AndroidManifest.xml", resolveOverrideOrGenerate("app/src/main/AndroidManifest.xml"))
        writeFile(
            "app/src/main/res/layout/activity_main.xml",
            resolveOverrideOrGenerate("app/src/main/res/layout/activity_main.xml")
        )
        writeFile("app/src/main/res/values/strings.xml", resolveOverrideOrGenerate("app/src/main/res/values/strings.xml"))
        writeFile("app/src/main/res/values/colors.xml", resolveOverrideOrGenerate("app/src/main/res/values/colors.xml"))
        writeFile("app/src/main/res/values/themes.xml", resolveOverrideOrGenerate("app/src/main/res/values/themes.xml"))

        // Copy real assets into app/src/main/assets/
        val assetsDir = htmlZipProcessor.getAssetsDir(config.id)
        if (assetsDir.listFiles().isNullOrEmpty()) {
            File(assetsDir, "index.html").writeText(CodeGenerator.generateDefaultHtml(config))
            File(assetsDir, "styles.css").writeText(CodeGenerator.generateDefaultCss())
            File(assetsDir, "app.js").writeText(CodeGenerator.generateDefaultJs())
        }
        val targetAssetsDir = File(gradleDir, "app/src/main/assets").apply { mkdirs() }
        assetsDir.walkTopDown().filter { it.isFile }.forEach { src ->
            val rel = src.relativeTo(assetsDir).path
            val dst = File(targetAssetsDir, rel)
            dst.parentFile?.mkdirs()
            src.copyTo(dst, overwrite = true)
        }

        return gradleDir
    }

    fun exportGradleProjectZip(config: ProjectConfig): File {
        val gradleDir = materializeGradleProject(config)
        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = config.appName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "mrvn_project" }
        val zipFile = File(exportDir, "${safeName}_gradle_project.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            gradleDir.walkTopDown().filter { it.isFile }.forEach { file ->
                val rel = file.relativeTo(gradleDir).path.replace("\\", "/")
                zos.putNextEntry(ZipEntry(rel))
                file.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }
        }
        return zipFile
    }
}

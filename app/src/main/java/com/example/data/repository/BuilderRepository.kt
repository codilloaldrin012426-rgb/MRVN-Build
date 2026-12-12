package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDao
import com.example.data.local.BuildRecordEntity
import com.example.data.local.BuilderPreferences
import com.example.data.local.GitHubSecurePrefs
import com.example.data.local.ProjectEntity
import com.example.data.local.SettingsDataStore
import com.example.data.model.CodeLanguage
import com.example.data.model.GitHubArtifactInfo
import com.example.data.model.GitHubBuildRunState
import com.example.data.model.GitHubConfig
import com.example.data.model.KeystoreInfo
import com.example.data.model.ProjectCodeFile
import com.example.data.model.ProjectConfig
import com.example.data.model.TemplateItem
import com.example.data.model.WebSourceMode
import com.example.engine.CodeGenerator
import com.example.engine.GitHubActionsClient
import com.example.engine.HtmlZipProcessor
import com.example.engine.ImportedAssetResult
import com.example.engine.KeystoreManager
import com.example.engine.ProjectMaterializer
import com.example.engine.VerifiedApkDownload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class BuilderRepository(
    private val context: Context,
    private val dao: AppDao,
    private val settingsDataStore: SettingsDataStore,
    private val gitHubSecurePrefs: GitHubSecurePrefs,
    private val htmlZipProcessor: HtmlZipProcessor,
    private val keystoreManager: KeystoreManager,
    private val projectMaterializer: ProjectMaterializer,
    private val gitHubActionsClient: GitHubActionsClient
) {

    val projectsFlow: Flow<List<ProjectConfig>> = dao.observeProjects().map { list ->
        list.map { it.toModel() }
    }

    val buildHistoryFlow: Flow<List<BuildRecordEntity>> = dao.observeBuilds()

    val preferencesFlow: Flow<BuilderPreferences> = settingsDataStore.preferencesFlow

    suspend fun initializeKeystore(): KeystoreInfo = withContext(Dispatchers.IO) {
        keystoreManager.ensureKeystores()
    }

    suspend fun createProject(config: ProjectConfig, template: TemplateItem? = null): Long =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val clean = config.copy(createdAt = now, updatedAt = now, assetFileCount = 3)
            val id = dao.insertProject(ProjectEntity.fromModel(clean))
            val saved = clean.copy(id = id)
            writeProjectAssets(
                projectId = id,
                html = template?.htmlContent ?: CodeGenerator.generateDefaultHtml(saved),
                css = template?.cssContent ?: CodeGenerator.generateDefaultCss(),
                js = template?.jsContent ?: CodeGenerator.generateDefaultJs()
            )
            projectMaterializer.materializeGradleProject(saved)
            id
        }

    suspend fun createFromTemplate(template: TemplateItem): Long {
        val config = ProjectConfig(
            appName = template.name,
            packageName = "com.mrvn.${template.defaultPackageSuffix}",
            versionName = "1.0.0",
            versionCode = 1,
            appType = template.appType,
            webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
            primaryColorHex = template.accentColorHex,
            themeColorHex = template.secondaryColorHex,
            statusBarColorHex = "#120B2E",
            navigationBarColorHex = "#090714",
            splashTitle = template.name,
            templateId = template.id
        )
        return createProject(config, template)
    }

    suspend fun updateProject(config: ProjectConfig) = withContext(Dispatchers.IO) {
        val assetCount = htmlZipProcessor.listAssetFiles(config.id).size
        val updated = config.copy(
            updatedAt = System.currentTimeMillis(),
            assetFileCount = assetCount
        )
        dao.updateProject(ProjectEntity.fromModel(updated))
        projectMaterializer.materializeGradleProject(updated)
    }

    suspend fun deleteProject(projectId: Long) = withContext(Dispatchers.IO) {
        dao.deleteProjectById(projectId)
        File(context.filesDir, "projects/$projectId").deleteRecursively()
    }

    suspend fun importHtmlOrZip(projectId: Long, uri: Uri): ImportedAssetResult =
        withContext(Dispatchers.IO) {
            val result = htmlZipProcessor.importDocumentUri(projectId, uri)
            val existing = dao.getProjectById(projectId)?.toModel()
            if (existing != null) {
                val count = htmlZipProcessor.listAssetFiles(projectId).size
                val updated = existing.copy(
                    webSourceMode = WebSourceMode.LOCAL_HTML_ZIP,
                    assetFileCount = count,
                    updatedAt = System.currentTimeMillis()
                )
                dao.updateProject(ProjectEntity.fromModel(updated))
                projectMaterializer.materializeGradleProject(updated)
            }
            result
        }

    fun getAssetsIndexUrl(projectId: Long): String {
        val indexFile = File(htmlZipProcessor.getAssetsDir(projectId), "index.html")
        return if (indexFile.exists()) {
            "file://${indexFile.absolutePath}"
        } else {
            val firstHtml = htmlZipProcessor.listAssetFiles(projectId)
                .firstOrNull { it.extension.equals("html", ignoreCase = true) }
            if (firstHtml != null) "file://${firstHtml.absolutePath}" else ""
        }
    }

    suspend fun listEditableFiles(projectId: Long): List<ProjectCodeFile> =
        withContext(Dispatchers.IO) {
            val core = CodeGenerator.listCoreSourceFiles()
            val assetsDir = htmlZipProcessor.getAssetsDir(projectId)
            val assetFiles = htmlZipProcessor.listAssetFiles(projectId)
                .filter { it.extension.lowercase() in setOf("html", "htm", "css", "js", "json", "txt", "svg") }
                .map { file ->
                    val rel = file.relativeTo(assetsDir).path.replace("\\", "/")
                    val lang = when (file.extension.lowercase()) {
                        "css" -> CodeLanguage.CSS
                        "js" -> CodeLanguage.JS
                        else -> CodeLanguage.HTML
                    }
                    ProjectCodeFile(
                        relativePath = "assets/$rel",
                        displayName = "assets/$rel",
                        language = lang,
                        isAsset = true
                    )
                }
            core + assetFiles
        }

    suspend fun readCodeFile(config: ProjectConfig, file: ProjectCodeFile): String =
        withContext(Dispatchers.IO) {
            if (file.isAsset) {
                val rel = file.relativePath.removePrefix("assets/")
                val target = File(htmlZipProcessor.getAssetsDir(config.id), rel)
                if (target.exists()) target.readText() else ""
            } else {
                val overrideFile = File(context.filesDir, "projects/${config.id}/overrides/${file.relativePath}")
                if (overrideFile.exists()) {
                    val existing = overrideFile.readText()
                    if (file.relativePath == ".github/workflows/build-apk.yml" && existing.contains("setup-android")) {
                        overrideFile.delete()
                        CodeGenerator.generateFileContent(config, file.relativePath)
                    } else {
                        existing
                    }
                } else {
                    CodeGenerator.generateFileContent(config, file.relativePath)
                }
            }
        }

    suspend fun saveCodeFile(project: ProjectConfig, file: ProjectCodeFile, content: String) =
        withContext(Dispatchers.IO) {
            if (file.isAsset) {
                val rel = file.relativePath.removePrefix("assets/")
                val target = File(htmlZipProcessor.getAssetsDir(project.id), rel)
                target.parentFile?.mkdirs()
                target.writeText(content)
            } else {
                val overrideFile = File(context.filesDir, "projects/${project.id}/overrides/${file.relativePath}")
                overrideFile.parentFile?.mkdirs()
                overrideFile.writeText(content)
            }
            projectMaterializer.materializeGradleProject(project)
        }

    suspend fun resetCodeFileToGenerated(config: ProjectConfig, file: ProjectCodeFile): String =
        withContext(Dispatchers.IO) {
            if (!file.isAsset) {
                val overrideFile = File(context.filesDir, "projects/${config.id}/overrides/${file.relativePath}")
                if (overrideFile.exists()) overrideFile.delete()
                projectMaterializer.materializeGradleProject(config)
                CodeGenerator.generateFileContent(config, file.relativePath)
            } else {
                readCodeFile(config, file)
            }
        }

    suspend fun exportGradleProjectZip(config: ProjectConfig): File = withContext(Dispatchers.IO) {
        projectMaterializer.exportGradleProjectZip(config)
    }

    // Real GitHub Actions Operations
    fun loadGitHubConfig(): GitHubConfig = gitHubSecurePrefs.loadConfig()

    fun saveGitHubConfig(config: GitHubConfig) {
        gitHubSecurePrefs.saveConfig(config)
    }

    suspend fun verifyGitHubRepo(config: GitHubConfig): Result<String> =
        gitHubActionsClient.verifyRepoAccess(config)

    suspend fun pushProjectAndDispatchGitHubBuild(
        ghConfig: GitHubConfig,
        project: ProjectConfig
    ): Result<String> {
        val gradleDir = withContext(Dispatchers.IO) {
            projectMaterializer.materializeGradleProject(project)
        }
        return gitHubActionsClient.pushProjectAndDispatchBuild(ghConfig, gradleDir, project)
    }

    suspend fun fetchLatestGitHubRun(ghConfig: GitHubConfig): Result<GitHubBuildRunState> =
        gitHubActionsClient.fetchLatestRunState(ghConfig)

    suspend fun downloadAndVerifyGitHubApk(
        ghConfig: GitHubConfig,
        project: ProjectConfig,
        runId: Long,
        runUrl: String,
        artifact: GitHubArtifactInfo
    ): Result<VerifiedApkDownload> {
        val buildsDir = File(context.filesDir, "builds/${project.id}")
        val result = gitHubActionsClient.downloadAndVerifyApkArtifact(
            gh = ghConfig,
            artifact = artifact,
            destDir = buildsDir,
            appName = project.appName
        )
        result.onSuccess { verified ->
            val zipFile = withContext(Dispatchers.IO) {
                projectMaterializer.exportGradleProjectZip(project)
            }
            dao.insertBuild(
                BuildRecordEntity(
                    projectId = project.id,
                    appName = project.appName,
                    packageName = project.packageName,
                    versionName = project.versionName,
                    versionCode = project.versionCode,
                    githubRunId = runId,
                    githubRunUrl = runUrl,
                    artifactName = artifact.name,
                    apkPath = verified.apkFile.absolutePath,
                    studioZipPath = zipFile.absolutePath,
                    apkSizeBytes = verified.sizeBytes,
                    sha256Checksum = verified.sha256Checksum,
                    hasClassesDex = verified.hasClassesDex,
                    hasAndroidManifest = verified.hasAndroidManifest,
                    hasResourcesArsc = verified.hasResourcesArsc,
                    builtAt = System.currentTimeMillis()
                )
            )
        }
        return result
    }

    suspend fun deleteBuildRecord(record: BuildRecordEntity) = withContext(Dispatchers.IO) {
        dao.deleteBuildById(record.id)
        runCatching { File(record.apkPath).delete() }
        runCatching { File(record.studioZipPath).delete() }
    }

    suspend fun getKeystoreInfo(): KeystoreInfo = withContext(Dispatchers.IO) {
        keystoreManager.ensureKeystores()
    }

    suspend fun regenerateKeystores(): KeystoreInfo = withContext(Dispatchers.IO) {
        keystoreManager.regenerateKeystores()
    }

    suspend fun setDarkTheme(enabled: Boolean) = settingsDataStore.setDarkTheme(enabled)
    suspend fun setAutoSave(enabled: Boolean) = settingsDataStore.setAutoSave(enabled)
    suspend fun setSignRelease(enabled: Boolean) = settingsDataStore.setSignRelease(enabled)

    private fun writeProjectAssets(projectId: Long, html: String, css: String, js: String) {
        val dir = htmlZipProcessor.getAssetsDir(projectId)
        File(dir, "index.html").writeText(html)
        File(dir, "styles.css").writeText(css)
        File(dir, "app.js").writeText(js)
    }
}

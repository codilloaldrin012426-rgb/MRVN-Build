package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BuildRecordEntity
import com.example.data.local.BuilderPreferences
import com.example.data.local.GitHubSecurePrefs
import com.example.data.local.SettingsDataStore
import com.example.data.model.GitHubArtifactInfo
import com.example.data.model.GitHubBuildRunState
import com.example.data.model.GitHubConfig
import com.example.data.model.KeystoreInfo
import com.example.data.model.ProjectCodeFile
import com.example.data.model.ProjectConfig
import com.example.data.model.TemplateItem
import com.example.data.repository.BuilderRepository
import com.example.engine.GitHubActionsClient
import com.example.engine.HtmlZipProcessor
import com.example.engine.KeystoreManager
import com.example.engine.ProjectMaterializer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class AppDestination(val title: String) {
    DASHBOARD("Dashboard"),
    MY_PROJECTS("My Projects"),
    CREATE_PROJECT("Create Project"),
    TEMPLATES("Starter Template"),
    BUILD_HISTORY("Build History"),
    SETTINGS("Settings"),
    WORKSPACE("Studio Workspace")
}

enum class WorkspaceTab(val label: String) {
    PREVIEW("Preview"),
    WEBVIEW("WebView & ZIP"),
    CUSTOMIZE("Customize"),
    MONETIZE("Monetize"),
    CODE_EDITOR("Code Editor"),
    BUILD_APK("GitHub Build")
}

class BuilderViewModel(application: Application) : ViewModel() {

    private val database = AppDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val gitHubSecurePrefs = GitHubSecurePrefs(application)
    private val htmlZipProcessor = HtmlZipProcessor(application)
    private val keystoreManager = KeystoreManager(application)
    private val projectMaterializer = ProjectMaterializer(application, htmlZipProcessor)
    private val gitHubActionsClient = GitHubActionsClient()

    private val repository = BuilderRepository(
        context = application,
        dao = database.appDao(),
        settingsDataStore = settingsStore,
        gitHubSecurePrefs = gitHubSecurePrefs,
        htmlZipProcessor = htmlZipProcessor,
        keystoreManager = keystoreManager,
        projectMaterializer = projectMaterializer,
        gitHubActionsClient = gitHubActionsClient
    )

    val projects: StateFlow<List<ProjectConfig>> = repository.projectsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val buildHistory: StateFlow<List<BuildRecordEntity>> = repository.buildHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<BuilderPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BuilderPreferences())

    private val _currentDestination = MutableStateFlow(AppDestination.DASHBOARD)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _backStack = mutableListOf<AppDestination>()

    private val _activeProjectId = MutableStateFlow<Long?>(null)
    val activeProject: StateFlow<ProjectConfig?> = combine(projects, _activeProjectId) { list, id ->
        if (id == null) null else list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _workspaceTab = MutableStateFlow(WorkspaceTab.PREVIEW)
    val workspaceTab: StateFlow<WorkspaceTab> = _workspaceTab.asStateFlow()

    private val _editableFiles = MutableStateFlow<List<ProjectCodeFile>>(emptyList())
    val editableFiles: StateFlow<List<ProjectCodeFile>> = _editableFiles.asStateFlow()

    private val _selectedCodeFile = MutableStateFlow<ProjectCodeFile?>(null)
    val selectedCodeFile: StateFlow<ProjectCodeFile?> = _selectedCodeFile.asStateFlow()

    private val _editorContent = MutableStateFlow("")
    val editorContent: StateFlow<String> = _editorContent.asStateFlow()

    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _editorDirty = MutableStateFlow(false)
    val editorDirty: StateFlow<Boolean> = _editorDirty.asStateFlow()

    private var autoSaveJob: Job? = null
    private var pollJob: Job? = null

    private val _gitHubConfig = MutableStateFlow(GitHubConfig())
    val gitHubConfig: StateFlow<GitHubConfig> = _gitHubConfig.asStateFlow()

    private val _gitHubBuildState = MutableStateFlow(GitHubBuildRunState())
    val gitHubBuildState: StateFlow<GitHubBuildRunState> = _gitHubBuildState.asStateFlow()

    private val _keystoreInfo = MutableStateFlow<KeystoreInfo?>(null)
    val keystoreInfo: StateFlow<KeystoreInfo?> = _keystoreInfo.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _assetFilePaths = MutableStateFlow<List<String>>(emptyList())
    val assetFilePaths: StateFlow<List<String>> = _assetFilePaths.asStateFlow()

    private val _previewReloadNonce = MutableStateFlow(0)
    val previewReloadNonce: StateFlow<Int> = _previewReloadNonce.asStateFlow()

    init {
        viewModelScope.launch {
            _keystoreInfo.value = repository.initializeKeystore()
            _gitHubConfig.value = repository.loadGitHubConfig()
        }
    }

    fun navigateTo(destination: AppDestination) {
        if (_currentDestination.value != destination) {
            _backStack.add(_currentDestination.value)
            _currentDestination.value = destination
        }
    }

    fun navigateBack(): Boolean {
        if (_backStack.isNotEmpty()) {
            _currentDestination.value = _backStack.removeAt(_backStack.lastIndex)
            return true
        }
        if (_currentDestination.value != AppDestination.DASHBOARD) {
            _currentDestination.value = AppDestination.DASHBOARD
            return true
        }
        return false
    }

    fun openProjectWorkspace(projectId: Long, initialTab: WorkspaceTab = WorkspaceTab.PREVIEW) {
        _activeProjectId.value = projectId
        _workspaceTab.value = initialTab
        _gitHubBuildState.value = GitHubBuildRunState()
        navigateTo(AppDestination.WORKSPACE)
        refreshWorkspaceFiles(projectId)
    }

    fun selectWorkspaceTab(tab: WorkspaceTab) {
        _workspaceTab.value = tab
        val proj = activeProject.value
        if (proj != null && tab == WorkspaceTab.CODE_EDITOR) {
            refreshWorkspaceFiles(proj.id)
        }
        if (tab == WorkspaceTab.PREVIEW) {
            _previewReloadNonce.value += 1
        }
    }

    fun createNewProject(config: ProjectConfig, openImmediately: Boolean = true) {
        viewModelScope.launch {
            val id = repository.createProject(config)
            _snackbarMessage.value = "Created Android Gradle project: ${config.appName}"
            if (openImmediately) {
                openProjectWorkspace(id, WorkspaceTab.WEBVIEW)
            } else {
                navigateTo(AppDestination.MY_PROJECTS)
            }
        }
    }

    fun useTemplate(template: TemplateItem) {
        viewModelScope.launch {
            val id = repository.createFromTemplate(template)
            _snackbarMessage.value = "Created real WebView Gradle project from starter template"
            openProjectWorkspace(id, WorkspaceTab.PREVIEW)
        }
    }

    fun updateActiveProject(transform: (ProjectConfig) -> ProjectConfig) {
        val current = activeProject.value ?: return
        val updated = transform(current)
        viewModelScope.launch {
            repository.updateProject(updated)
            val selected = _selectedCodeFile.value
            if (selected != null && !selected.isAsset) {
                val content = repository.readCodeFile(updated, selected)
                _editorContent.value = content
            }
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            if (_activeProjectId.value == projectId) {
                _activeProjectId.value = null
                _currentDestination.value = AppDestination.MY_PROJECTS
            }
            _snackbarMessage.value = "Project deleted"
        }
    }

    fun importHtmlOrZip(uri: Uri) {
        val proj = activeProject.value ?: return
        viewModelScope.launch {
            runCatching {
                val result = repository.importHtmlOrZip(proj.id, uri)
                refreshWorkspaceFiles(proj.id)
                _previewReloadNonce.value += 1
                val msg = if (result.hasIndexHtml) {
                    "Imported ${result.importedFiles.size} file(s) into /assets (index.html ready)"
                } else {
                    "Imported ${result.importedFiles.size} file(s). Tip: include index.html."
                }
                _snackbarMessage.value = msg
            }.onFailure {
                _snackbarMessage.value = "Import failed: ${it.localizedMessage ?: "Invalid file"}"
            }
        }
    }

    fun getProjectPreviewEntryUrl(project: ProjectConfig): String {
        return repository.getAssetsIndexUrl(project.id)
    }

    private fun refreshWorkspaceFiles(projectId: Long) {
        viewModelScope.launch {
            val files = repository.listEditableFiles(projectId)
            _editableFiles.value = files
            _assetFilePaths.value = files.filter { it.isAsset }.map { it.relativePath.removePrefix("assets/") }
            val proj = projects.value.firstOrNull { it.id == projectId } ?: activeProject.value
            val currentSelection = _selectedCodeFile.value
            val target = if (currentSelection != null && files.any { it.relativePath == currentSelection.relativePath }) {
                currentSelection
            } else {
                files.firstOrNull()
            }
            if (proj != null && target != null) {
                loadFileIntoEditor(proj, target)
            }
        }
    }

    fun selectCodeFile(file: ProjectCodeFile) {
        val proj = activeProject.value ?: return
        loadFileIntoEditor(proj, file)
    }

    private fun loadFileIntoEditor(project: ProjectConfig, file: ProjectCodeFile) {
        viewModelScope.launch {
            val text = repository.readCodeFile(project, file)
            _selectedCodeFile.value = file
            _editorContent.value = text
            undoStack.clear()
            redoStack.clear()
            _canUndo.value = false
            _canRedo.value = false
            _editorDirty.value = false
        }
    }

    fun onEditorTextChanged(newText: String) {
        val prev = _editorContent.value
        if (prev == newText) return
        if (undoStack.size >= 40) undoStack.removeFirst()
        undoStack.addLast(prev)
        redoStack.clear()
        _editorContent.value = newText
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = false
        _editorDirty.value = true

        if (preferences.value.codeEditorAutoSave) {
            autoSaveJob?.cancel()
            autoSaveJob = viewModelScope.launch {
                delay(700)
                saveCurrentCodeFile(silent = true)
            }
        }
    }

    fun undoEditor() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_editorContent.value)
        _editorContent.value = prev
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        _editorDirty.value = true
    }

    fun redoEditor() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_editorContent.value)
        _editorContent.value = next
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        _editorDirty.value = true
    }

    fun findAndReplaceAll(findText: String, replaceText: String): Int {
        if (findText.isEmpty()) return 0
        val current = _editorContent.value
        val count = Regex(Regex.escape(findText)).findAll(current).count()
        if (count > 0) {
            onEditorTextChanged(current.replace(findText, replaceText))
            _snackbarMessage.value = "Replaced $count occurrence(s)"
        } else {
            _snackbarMessage.value = "No matches found for '$findText'"
        }
        return count
    }

    fun saveCurrentCodeFile(silent: Boolean = false) {
        val proj = activeProject.value ?: return
        val file = _selectedCodeFile.value ?: return
        viewModelScope.launch {
            repository.saveCodeFile(proj, file, _editorContent.value)
            _editorDirty.value = false
            _previewReloadNonce.value += 1
            if (!silent) {
                _snackbarMessage.value = "Saved ${file.displayName}"
            }
        }
    }

    fun resetCurrentCodeFile() {
        val proj = activeProject.value ?: return
        val file = _selectedCodeFile.value ?: return
        viewModelScope.launch {
            val fresh = repository.resetCodeFileToGenerated(proj, file)
            _editorContent.value = fresh
            undoStack.clear()
            redoStack.clear()
            _canUndo.value = false
            _canRedo.value = false
            _editorDirty.value = false
            _snackbarMessage.value = "Synced ${file.displayName} with project settings"
        }
    }

    suspend fun exportRealGradleProjectZip(project: ProjectConfig): File {
        if (_editorDirty.value) {
            saveCurrentCodeFile(silent = true)
        }
        return repository.exportGradleProjectZip(project)
    }

    // Real GitHub Actions Configuration & Build Dispatch
    fun saveGitHubConfig(config: GitHubConfig, verifyAfterSave: Boolean = true) {
        repository.saveGitHubConfig(config)
        _gitHubConfig.value = config
        if (verifyAfterSave && config.isConfigured) {
            viewModelScope.launch {
                repository.verifyGitHubRepo(config)
                    .onSuccess { msg -> _snackbarMessage.value = msg }
                    .onFailure { err -> _snackbarMessage.value = err.localizedMessage ?: "Verification failed" }
            }
        } else {
            _snackbarMessage.value = "GitHub Actions settings saved securely"
        }
    }

    fun pushAndTriggerGitHubBuild() {
        val proj = activeProject.value ?: return
        val gh = _gitHubConfig.value
        if (!gh.isConfigured) {
            _snackbarMessage.value = "Enter GitHub Owner, Repository, and PAT first."
            return
        }

        pollJob?.cancel()
        viewModelScope.launch {
            if (_editorDirty.value) {
                saveCurrentCodeFile(silent = true)
            }
            _gitHubBuildState.value = GitHubBuildRunState(
                isWorking = true,
                status = "dispatching",
                actionMessage = "Pushing Gradle project to ${gh.owner}/${gh.repo} (${gh.branch}) and dispatching ${gh.workflowFile}..."
            )
            repository.pushProjectAndDispatchGitHubBuild(gh, proj)
                .onSuccess { commitSha ->
                    _gitHubBuildState.value = _gitHubBuildState.value.copy(
                        isWorking = false,
                        status = "queued",
                        headSha = commitSha,
                        actionMessage = "Committed ${commitSha.take(7)} & dispatched workflow. Polling GitHub Actions..."
                    )
                    delay(2500L)
                    startPollingGitHubRun()
                }
                .onFailure { err ->
                    _gitHubBuildState.value = GitHubBuildRunState(
                        isWorking = false,
                        status = "completed",
                        conclusion = "failure",
                        actionMessage = "Failed to push/dispatch workflow",
                        errorLogs = err.localizedMessage ?: "GitHub API error"
                    )
                    _snackbarMessage.value = err.localizedMessage ?: "GitHub push/dispatch failed"
                }
        }
    }

    fun refreshGitHubRunStatus() {
        val gh = _gitHubConfig.value
        if (!gh.isConfigured) {
            _snackbarMessage.value = "GitHub repository and token not configured."
            return
        }
        viewModelScope.launch {
            _gitHubBuildState.value = _gitHubBuildState.value.copy(isWorking = true)
            repository.fetchLatestGitHubRun(gh)
                .onSuccess { state ->
                    val prevApkPath = _gitHubBuildState.value.downloadedApkPath
                    val prevSize = _gitHubBuildState.value.downloadedApkSizeBytes
                    val prevSha = _gitHubBuildState.value.downloadedApkSha256
                    val prevDex = _gitHubBuildState.value.hasClassesDex
                    val prevMan = _gitHubBuildState.value.hasAndroidManifest
                    val prevRes = _gitHubBuildState.value.hasResourcesArsc
                    _gitHubBuildState.value = state.copy(
                        downloadedApkPath = prevApkPath,
                        downloadedApkSizeBytes = prevSize,
                        downloadedApkSha256 = prevSha,
                        hasClassesDex = prevDex,
                        hasAndroidManifest = prevMan,
                        hasResourcesArsc = prevRes
                    )
                }
                .onFailure { err ->
                    _gitHubBuildState.value = _gitHubBuildState.value.copy(
                        isWorking = false,
                        errorLogs = err.localizedMessage ?: "Unable to fetch workflow run"
                    )
                }
        }
    }

    private fun startPollingGitHubRun() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            val gh = _gitHubConfig.value
            repeat(60) {
                repository.fetchLatestGitHubRun(gh).onSuccess { state ->
                    _gitHubBuildState.value = state
                    if (state.status == "completed") {
                        return@launch
                    }
                }
                delay(5000L)
            }
        }
    }

    fun downloadAndVerifyArtifact(artifact: GitHubArtifactInfo) {
        val proj = activeProject.value ?: return
        val gh = _gitHubConfig.value
        val runState = _gitHubBuildState.value
        val runId = runState.runId ?: 0L
        viewModelScope.launch {
            _gitHubBuildState.value = _gitHubBuildState.value.copy(
                isWorking = true,
                actionMessage = "Downloading ${artifact.name} from GitHub Actions & verifying DEX/Manifest/Resources..."
            )
            repository.downloadAndVerifyGitHubApk(
                ghConfig = gh,
                project = proj,
                runId = runId,
                runUrl = runState.htmlUrl,
                artifact = artifact
            ).onSuccess { verified ->
                _gitHubBuildState.value = _gitHubBuildState.value.copy(
                    isWorking = false,
                    actionMessage = "Verified real APK: ${verified.apkFile.name}",
                    downloadedApkPath = verified.apkFile.absolutePath,
                    downloadedApkSizeBytes = verified.sizeBytes,
                    downloadedApkSha256 = verified.sha256Checksum,
                    hasClassesDex = verified.hasClassesDex,
                    hasAndroidManifest = verified.hasAndroidManifest,
                    hasResourcesArsc = verified.hasResourcesArsc
                )
                _snackbarMessage.value = "Real APK downloaded & verified (${verified.sizeBytes} bytes)"
            }.onFailure { err ->
                _gitHubBuildState.value = _gitHubBuildState.value.copy(
                    isWorking = false,
                    actionMessage = "Artifact verification failed",
                    errorLogs = err.localizedMessage ?: "Invalid APK artifact"
                )
                _snackbarMessage.value = err.localizedMessage ?: "APK verification failed"
            }
        }
    }

    fun deleteBuildRecord(record: BuildRecordEntity) {
        viewModelScope.launch {
            repository.deleteBuildRecord(record)
            _snackbarMessage.value = "Build removed from history"
        }
    }

    fun regenerateKeystore() {
        viewModelScope.launch {
            _keystoreInfo.value = repository.regenerateKeystores()
            _snackbarMessage.value = "Generated fresh RSA-2048 Debug & Release keypairs"
        }
    }

    fun setBuilderDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun setEditorAutoSave(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoSave(enabled) }
    }

    fun setDefaultSignRelease(enabled: Boolean) {
        viewModelScope.launch { repository.setSignRelease(enabled) }
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BuilderViewModel(application) as T
                }
            }
    }
}

package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BuildRecordEntity
import com.example.data.local.BuilderPreferences
import com.example.data.local.SettingsDataStore
import com.example.data.model.BuildLogEntry
import com.example.data.model.BuildResultSummary
import com.example.data.model.BuildStage
import com.example.data.model.KeystoreInfo
import com.example.data.model.ProjectCodeFile
import com.example.data.model.ProjectConfig
import com.example.data.model.TemplateItem
import com.example.data.repository.BuilderRepository
import com.example.engine.ApkBuildEngine
import com.example.engine.HtmlZipProcessor
import com.example.engine.KeystoreManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val title: String) {
    DASHBOARD("Dashboard"),
    MY_PROJECTS("My Projects"),
    CREATE_PROJECT("Create Project"),
    TEMPLATES("Templates"),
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
    BUILD_APK("Build APK")
}

class BuilderViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val htmlZipProcessor = HtmlZipProcessor(application)
    private val keystoreManager = KeystoreManager(application)
    private val apkBuildEngine = ApkBuildEngine(application, keystoreManager, htmlZipProcessor)

    private val repository = BuilderRepository(
        context = application,
        dao = database.appDao(),
        settingsDataStore = settingsStore,
        htmlZipProcessor = htmlZipProcessor,
        keystoreManager = keystoreManager,
        apkBuildEngine = apkBuildEngine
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

    private val _buildStage = MutableStateFlow(BuildStage.IDLE)
    val buildStage: StateFlow<BuildStage> = _buildStage.asStateFlow()

    private val _buildLogs = MutableStateFlow<List<BuildLogEntry>>(emptyList())
    val buildLogs: StateFlow<List<BuildLogEntry>> = _buildLogs.asStateFlow()

    private val _lastBuildResult = MutableStateFlow<BuildResultSummary?>(null)
    val lastBuildResult: StateFlow<BuildResultSummary?> = _lastBuildResult.asStateFlow()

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
            repository.seedInitialDataIfEmpty()
            _keystoreInfo.value = repository.getKeystoreInfo()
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
        _buildStage.value = BuildStage.IDLE
        _buildLogs.value = emptyList()
        _lastBuildResult.value = null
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
            _snackbarMessage.value = "Created ${config.appName}"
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
            _snackbarMessage.value = "Template '${template.name}' ready!"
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
                    "Imported ${result.importedFiles.size} file(s). Tip: upload index.html for entry."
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
            repository.saveCodeFile(proj.id, file, _editorContent.value)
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

    fun triggerOneClickBuild() {
        val proj = activeProject.value ?: return
        if (_buildStage.value in setOf(
                BuildStage.INITIALIZING,
                BuildStage.COMPILING,
                BuildStage.PACKAGING,
                BuildStage.SIGNING
            )
        ) return

        viewModelScope.launch {
            if (_editorDirty.value) {
                saveCurrentCodeFile(silent = true)
            }
            _buildLogs.value = emptyList()
            _lastBuildResult.value = null
            runCatching {
                val summary = repository.buildApk(
                    config = proj,
                    onStageChanged = { stage -> _buildStage.value = stage },
                    onLog = { entry -> _buildLogs.value = _buildLogs.value + entry }
                )
                _lastBuildResult.value = summary
                _snackbarMessage.value = "APK Built & Signed Successfully!"
            }.onFailure { err ->
                _buildStage.value = BuildStage.FAILED
                _snackbarMessage.value = "Build failed: ${err.localizedMessage}"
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
}

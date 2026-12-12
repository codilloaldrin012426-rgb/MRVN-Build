package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AboutMrvnDialog
import com.example.ui.components.MrvnSidebarContent
import com.example.ui.screens.BuildHistoryScreen
import com.example.ui.screens.CreateProjectScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ProjectWorkspaceScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.MrvnBuilderTheme
import com.example.ui.theme.MrvnCyan
import com.example.viewmodel.AppDestination
import com.example.viewmodel.BuilderViewModel
import com.example.viewmodel.WorkspaceTab
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: BuilderViewModel = viewModel(
                factory = BuilderViewModel.factory(application)
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            MrvnBuilderTheme(darkTheme = preferences.builderDarkTheme) {
                MrvnBuilderApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MrvnBuilderApp(viewModel: BuilderViewModel) {
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val buildHistory by viewModel.buildHistory.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
    val workspaceTab by viewModel.workspaceTab.collectAsStateWithLifecycle()
    val editableFiles by viewModel.editableFiles.collectAsStateWithLifecycle()
    val selectedCodeFile by viewModel.selectedCodeFile.collectAsStateWithLifecycle()
    val editorContent by viewModel.editorContent.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val editorDirty by viewModel.editorDirty.collectAsStateWithLifecycle()
    val gitHubConfig by viewModel.gitHubConfig.collectAsStateWithLifecycle()
    val gitHubBuildState by viewModel.gitHubBuildState.collectAsStateWithLifecycle()
    val keystoreInfo by viewModel.keystoreInfo.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val assetFilePaths by viewModel.assetFilePaths.collectAsStateWithLifecycle()
    val previewReloadNonce by viewModel.previewReloadNonce.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showAboutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    BackHandler(enabled = destination != AppDestination.DASHBOARD) {
        viewModel.navigateBack()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        navigationIcon = {
                            if (destination == AppDestination.WORKSPACE) {
                                IconButton(
                                    onClick = { viewModel.navigateBack() },
                                    modifier = Modifier.testTag("top_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            } else if (!isExpanded) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_sidebar_button")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open Sidebar")
                                }
                            }
                        },
                        title = {
                            Row {
                                Text(
                                    text = if (destination == AppDestination.WORKSPACE) {
                                        activeProject?.appName ?: "Studio"
                                    } else {
                                        destination.title
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            if (destination != AppDestination.CREATE_PROJECT) {
                                IconButton(
                                    onClick = { viewModel.navigateTo(AppDestination.CREATE_PROJECT) },
                                    modifier = Modifier.testTag("topbar_new_project")
                                ) {
                                    Icon(
                                        Icons.Filled.AddCircle,
                                        contentDescription = "Create New Project",
                                        tint = MrvnCyan
                                    )
                                }
                            }
                        }
                    )
                }
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)
                when (destination) {
                    AppDestination.DASHBOARD -> {
                        DashboardScreen(
                            projects = projects,
                            builds = buildHistory,
                            gitHubConfig = gitHubConfig,
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenProject = { id -> viewModel.openProjectWorkspace(id, WorkspaceTab.PREVIEW) },
                            onAboutClick = { showAboutDialog = true },
                            modifier = contentModifier
                        )
                    }

                    AppDestination.MY_PROJECTS -> {
                        ProjectsScreen(
                            projects = projects,
                            onCreateNew = { viewModel.navigateTo(AppDestination.CREATE_PROJECT) },
                            onOpenProject = { id, tab -> viewModel.openProjectWorkspace(id, tab) },
                            onDeleteProject = { id -> viewModel.deleteProject(id) },
                            modifier = contentModifier
                        )
                    }

                    AppDestination.CREATE_PROJECT -> {
                        CreateProjectScreen(
                            onCreateProject = { cfg -> viewModel.createNewProject(cfg, openImmediately = true) },
                            modifier = contentModifier
                        )
                    }

                    AppDestination.TEMPLATES -> {
                        TemplatesScreen(
                            onUseTemplate = { tpl -> viewModel.useTemplate(tpl) },
                            modifier = contentModifier
                        )
                    }

                    AppDestination.BUILD_HISTORY -> {
                        BuildHistoryScreen(
                            builds = buildHistory,
                            onDeleteBuild = { rec -> viewModel.deleteBuildRecord(rec) },
                            onFeedback = { msg -> viewModel.showMessage(msg) },
                            modifier = contentModifier
                        )
                    }

                    AppDestination.SETTINGS -> {
                        SettingsScreen(
                            preferences = preferences,
                            keystoreInfo = keystoreInfo,
                            gitHubConfig = gitHubConfig,
                            onToggleDarkTheme = { viewModel.setBuilderDarkTheme(it) },
                            onToggleAutoSave = { viewModel.setEditorAutoSave(it) },
                            onToggleSignRelease = { viewModel.setDefaultSignRelease(it) },
                            onSaveGitHubConfig = { cfg -> viewModel.saveGitHubConfig(cfg) },
                            onRegenerateKeystore = { viewModel.regenerateKeystore() },
                            onOpenAbout = { showAboutDialog = true },
                            modifier = contentModifier
                        )
                    }

                    AppDestination.WORKSPACE -> {
                        val localEntryUrl = activeProject?.let { viewModel.getProjectPreviewEntryUrl(it) }.orEmpty()
                        ProjectWorkspaceScreen(
                            project = activeProject,
                            activeTab = workspaceTab,
                            localEntryUrl = localEntryUrl,
                            previewReloadNonce = previewReloadNonce,
                            assetFiles = assetFilePaths,
                            editableFiles = editableFiles,
                            selectedCodeFile = selectedCodeFile,
                            editorContent = editorContent,
                            canUndo = canUndo,
                            canRedo = canRedo,
                            editorDirty = editorDirty,
                            autoSaveEnabled = preferences.codeEditorAutoSave,
                            gitHubConfig = gitHubConfig,
                            gitHubBuildState = gitHubBuildState,
                            onSelectTab = { viewModel.selectWorkspaceTab(it) },
                            onUpdateProject = { transform -> viewModel.updateActiveProject(transform) },
                            onImportHtmlOrZip = { uri -> viewModel.importHtmlOrZip(uri) },
                            onSelectCodeFile = { file -> viewModel.selectCodeFile(file) },
                            onEditorTextChanged = { txt -> viewModel.onEditorTextChanged(txt) },
                            onUndo = { viewModel.undoEditor() },
                            onRedo = { viewModel.redoEditor() },
                            onSaveCode = { viewModel.saveCurrentCodeFile(silent = false) },
                            onResetCode = { viewModel.resetCurrentCodeFile() },
                            onFindReplaceAll = { f, r -> viewModel.findAndReplaceAll(f, r) },
                            onSaveGitHubConfig = { cfg -> viewModel.saveGitHubConfig(cfg) },
                            onPushAndBuild = { viewModel.pushAndTriggerGitHubBuild() },
                            onRefreshRunStatus = { viewModel.refreshGitHubRunStatus() },
                            onDownloadArtifact = { art -> viewModel.downloadAndVerifyArtifact(art) },
                            onExportGradleZip = {
                                val p = activeProject ?: error("No active project")
                                viewModel.exportRealGradleProjectZip(p)
                            },
                            onFeedback = { msg -> viewModel.showMessage(msg) },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(modifier = Modifier.width(280.dp)) {
                        MrvnSidebarContent(
                            currentDestination = destination,
                            projectCount = projects.size,
                            buildCount = buildHistory.size,
                            onSelectDestination = { viewModel.navigateTo(it) },
                            onOpenAboutDialog = { showAboutDialog = true }
                        )
                    }
                },
                content = mainScaffold
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(290.dp)) {
                        MrvnSidebarContent(
                            currentDestination = destination,
                            projectCount = projects.size,
                            buildCount = buildHistory.size,
                            onSelectDestination = { dest ->
                                viewModel.navigateTo(dest)
                                scope.launch { drawerState.close() }
                            },
                            onOpenAboutDialog = {
                                scope.launch { drawerState.close() }
                                showAboutDialog = true
                            }
                        )
                    }
                },
                content = mainScaffold
            )
        }
    }

    if (showAboutDialog) {
        AboutMrvnDialog(onDismiss = { showAboutDialog = false })
    }
}

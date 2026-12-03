package com.aistudio.toonflow.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.model.AppLanguage
import com.aistudio.toonflow.data.model.ExploreShowcaseItem
import com.aistudio.toonflow.ui.ToonflowViewModel
import com.aistudio.toonflow.ui.components.ToonflowBrandMark
import com.aistudio.toonflow.ui.screens.AssetsScreen
import com.aistudio.toonflow.ui.screens.ExploreScreen
import com.aistudio.toonflow.ui.screens.HomeScreen
import com.aistudio.toonflow.ui.screens.PluginMarketScreen
import com.aistudio.toonflow.ui.screens.ProjectsScreen
import com.aistudio.toonflow.ui.screens.SettingsScreen
import com.aistudio.toonflow.ui.screens.TrumanMapScreen
import com.aistudio.toonflow.ui.screens.WorkspaceScreen
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data object ProjectsRoute
@Serializable data object AssetsRoute
@Serializable data object TrumanMapRoute
@Serializable data object ExploreRoute
@Serializable data class WorkspaceRoute(val projectId: String)
@Serializable data object SettingsRoute
@Serializable data object PluginMarketRoute

private data class TopLevelDestination(
    val labelRes: Int,
    val icon: ImageVector,
    val route: Any,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(R.string.nav_home, Icons.Outlined.Home, HomeRoute, "nav_home"),
    TopLevelDestination(R.string.nav_projects, Icons.Outlined.FolderCopy, ProjectsRoute, "nav_projects"),
    TopLevelDestination(R.string.nav_assets, Icons.Outlined.PhotoLibrary, AssetsRoute, "nav_assets"),
    TopLevelDestination(R.string.nav_truman_map, Icons.Outlined.Videocam, TrumanMapRoute, "nav_truman_map"),
    TopLevelDestination(R.string.nav_explore, Icons.Outlined.Explore, ExploreRoute, "nav_explore")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToonflowAppShell(
    viewModel: ToonflowViewModel,
    onLanguageChanged: (AppLanguage) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val context = LocalContext.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val modelCatalog by viewModel.modelCatalog.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val trumanScenes by viewModel.trumanScenes.collectAsStateWithLifecycle()
    val trumanShots by viewModel.allTrumanShots.collectAsStateWithLifecycle()
    val activeNodes by viewModel.activeNodes.collectAsStateWithLifecycle()
    val activeEdges by viewModel.activeEdges.collectAsStateWithLifecycle()
    val activeDocuments by viewModel.activeDocuments.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val selectedNodeId by viewModel.selectedNodeId.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val agentBusy by viewModel.agentBusy.collectAsStateWithLifecycle()

    var selectedExploreShowcase by remember { mutableStateOf<ExploreShowcaseItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(context) {
        viewModel.events.collect { event ->
            val message = if (event.args.isEmpty()) {
                context.getString(event.resId)
            } else {
                context.getString(event.resId, *event.args.toTypedArray())
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val isTopLevel = destination?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<ProjectsRoute>() ||
            dest.hasRoute<AssetsRoute>() ||
            dest.hasRoute<TrumanMapRoute>() ||
            dest.hasRoute<ExploreRoute>()
    } ?: true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val isExpandedWidth = maxWidth >= 840.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isTopLevel) {
                    Column {
                        TopAppBar(
                            title = {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    ToonflowBrandMark(size = 28.dp)
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { navController.navigate(PluginMarketRoute) },
                                    modifier = Modifier.testTag("top_market_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Extension,
                                        contentDescription = stringResource(R.string.action_plugin_market)
                                    )
                                }
                                IconButton(
                                    onClick = { navController.navigate(SettingsRoute) },
                                    modifier = Modifier.testTag("top_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Settings,
                                        contentDescription = stringResource(R.string.action_settings)
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        topLevelDestinations.forEach { item ->
                            val selected = destination?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.1f))
                        topLevelDestinations.forEach { item ->
                            val selected = destination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                projects = projects,
                                settings = settings,
                                isLiveAiConnected = viewModel.aiRepository.isLiveFirebaseConnected,
                                onCreateProject = { title, prompt, attachments ->
                                    if (attachments.isNotEmpty()) {
                                        viewModel.importPickedMediaUris(attachments)
                                    }
                                    viewModel.createProjectFromPrompt(title, prompt) { newId ->
                                        navController.navigate(WorkspaceRoute(newId))
                                    }
                                },
                                onOpenProject = { project ->
                                    viewModel.selectProject(project.id)
                                    navController.navigate(WorkspaceRoute(project.id))
                                },
                                onOpenProjectsTab = { navigateTopLevel(ProjectsRoute) },
                                onOpenExploreTab = { navigateTopLevel(ExploreRoute) },
                                onOpenExploreDetail = { showcase ->
                                    selectedExploreShowcase = showcase
                                    navigateTopLevel(ExploreRoute)
                                },
                                onSelectModel = viewModel::selectModel,
                                onSelectEffort = viewModel::selectReasoningEffort
                            )
                        }

                        composable<ProjectsRoute> {
                            ProjectsScreen(
                                projects = projects,
                                onCreateProject = { title ->
                                    viewModel.createProjectFromPrompt(title, "") { newId ->
                                        navController.navigate(WorkspaceRoute(newId))
                                    }
                                },
                                onOpenProject = { project ->
                                    viewModel.selectProject(project.id)
                                    navController.navigate(WorkspaceRoute(project.id))
                                },
                                onRenameProject = viewModel::renameProject,
                                onDeleteProject = viewModel::deleteProject,
                                syncStatus = syncStatus,
                                onSyncProjects = viewModel::syncProjectsFromServer
                            )
                        }

                        composable<AssetsRoute> {
                            AssetsScreen(
                                assets = assets,
                                onImportUris = { uris -> viewModel.importPickedMediaUris(uris) },
                                onRenameAsset = viewModel::renameAsset,
                                onDeleteAsset = viewModel::deleteAsset,
                                onInsertIntoWorkspace = { asset ->
                                    viewModel.insertAssetIntoWorkspace(asset)
                                }
                            )
                        }

                        composable<TrumanMapRoute> {
                            TrumanMapScreen(
                                scenes = trumanScenes,
                                shots = trumanShots,
                                onCreateScene = { prompt, ratio, duration, weather, time, terrain ->
                                    viewModel.createTrumanScene(prompt, ratio, duration, weather, time, terrain) {}
                                },
                                onUpdateSceneEnvironment = viewModel::updateTrumanEnvironment,
                                onUpdateShot = viewModel::updateTrumanShot,
                                onDeleteScene = viewModel::deleteTrumanScene
                            )
                        }

                        composable<ExploreRoute> {
                            ExploreScreen(
                                selectedShowcase = selectedExploreShowcase,
                                onSelectShowcase = { selectedExploreShowcase = it },
                                onCloneShowcase = { showcase ->
                                    viewModel.cloneExploreProject(showcase) { newId ->
                                        navController.navigate(WorkspaceRoute(newId))
                                    }
                                }
                            )
                        }

                        composable<WorkspaceRoute> { entry ->
                            val route = entry.toRoute<WorkspaceRoute>()
                            LaunchedEffect(route.projectId) {
                                viewModel.selectProject(route.projectId)
                            }
                            val currentProject = projects.find { it.id == route.projectId }
                            WorkspaceScreen(
                                project = currentProject,
                                nodes = activeNodes,
                                edges = activeEdges,
                                documents = activeDocuments,
                                messages = activeMessages,
                                selectedNodeId = selectedNodeId,
                                canUndo = canUndo,
                                canRedo = canRedo,
                                agentBusy = agentBusy,
                                isLiveAiConnected = viewModel.aiRepository.isLiveFirebaseConnected,
                                settings = settings,
                                isExpandedWidth = isExpandedWidth,
                                onBack = { navController.popBackStack() },
                                onSelectNode = viewModel::selectNode,
                                onAddNode = viewModel::addCanvasNode,
                                onMoveNode = viewModel::moveCanvasNode,
                                onUpdateNodeContent = viewModel::updateNodeContent,
                                onRunNode = viewModel::runCanvasNode,
                                onConnectNodes = viewModel::connectNodes,
                                onDeleteNode = viewModel::deleteSelectedNode,
                                onUndo = viewModel::undoCanvas,
                                onRedo = viewModel::redoCanvas,
                                onSaveDocument = viewModel::saveDocument,
                                onDeleteDocument = viewModel::deleteDocument,
                                onSendAgentPrompt = viewModel::sendAgentPrompt,
                                onClearAgentHistory = viewModel::clearAgentHistory,
                                onSelectModel = viewModel::selectModel,
                                onSelectEffort = viewModel::selectReasoningEffort
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onLanguageSelected = onLanguageChanged,
                                onThemeMode = viewModel::updateThemeMode,
                                onAccentColor = viewModel::updateAccentColor,
                                onFontScale = viewModel::updateFontScale,
                                onCornerRadius = viewModel::updateCornerRadius,
                                onEdgeAnimation = viewModel::setEdgeAnimation,
                                onAgentNotifications = viewModel::setAgentNotifications,
                                onLocalMemoryEnabled = viewModel::setLocalMemoryEnabled,
                                onSaveInstructions = viewModel::saveStudioInstructions,
                                onSaveMemory = viewModel::saveLocalMemory,
                                onClearMemory = viewModel::clearLocalMemory,
                                onToggleProvider = viewModel::toggleProvider,
                                onSaveServerConnection = viewModel::updateServerConnection,
                                onSaveDirectProvider = viewModel::updateDirectProvider,
                                directTestStatus = viewModel.directTestStatus.collectAsStateWithLifecycle().value,
                                onTestDirectProvider = viewModel::testDirectProviderConnection
                            )
                        }

                        composable<PluginMarketRoute> {
                            PluginMarketScreen(
                                installedPluginIds = settings.installedPluginIds,
                                onBack = { navController.popBackStack() },
                                onTogglePlugin = viewModel::togglePlugin
                            )
                        }
                    }
                }
            }
        }
    }
}

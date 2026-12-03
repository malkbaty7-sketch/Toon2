package com.aistudio.toonflow.ui

import android.app.Application
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.ai.AiRepository
import com.aistudio.toonflow.data.ai.ToonflowRemoteAiRepository
import com.aistudio.toonflow.data.remote.ToonflowApiClient
import com.aistudio.toonflow.data.local.AgentMessageEntity
import com.aistudio.toonflow.data.local.AssetItemEntity
import com.aistudio.toonflow.data.local.CanvasEdgeEntity
import com.aistudio.toonflow.data.local.CanvasNodeEntity
import com.aistudio.toonflow.data.local.ProjectEntity
import com.aistudio.toonflow.data.local.ScriptDocumentEntity
import com.aistudio.toonflow.data.local.SettingsRepository
import com.aistudio.toonflow.data.local.ToonflowDatabase
import com.aistudio.toonflow.data.local.TrumanSceneEntity
import com.aistudio.toonflow.data.local.TrumanShotEntity
import com.aistudio.toonflow.data.model.AgentRole
import com.aistudio.toonflow.data.model.AppLanguage
import com.aistudio.toonflow.data.model.AssetCategory
import com.aistudio.toonflow.data.model.CanvasSnapshot
import com.aistudio.toonflow.data.model.ModelOption
import com.aistudio.toonflow.data.model.StudioCatalog
import com.aistudio.toonflow.data.model.ExploreShowcaseItem
import com.aistudio.toonflow.data.model.NodeStatus
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.data.model.StudioSettingsState
import com.aistudio.toonflow.data.model.ThemeMode
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather
import com.aistudio.toonflow.data.repository.ToonflowRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class ToonflowViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ToonflowDatabase.getInstance(application)
    private val repository = ToonflowRepository(database.toonflowDao())
    private val settingsRepository = SettingsRepository(application)
    private val apiClient = ToonflowApiClient()
    val aiRepository: AiRepository = ToonflowRemoteAiRepository(settingsRepository, apiClient)

    val settings: StateFlow<StudioSettingsState> = settingsRepository.settings

    private val _modelCatalog = MutableStateFlow(StudioCatalog.defaultModels)
    val modelCatalog: StateFlow<List<ModelOption>> = _modelCatalog.asStateFlow()

    private val _syncStatus = MutableStateFlow<String?>(null)
    val syncStatus: StateFlow<String?> = _syncStatus.asStateFlow()

    fun updateServerConnection(serverUrl: String, apiToken: String) {
        settingsRepository.update {
            it.copy(serverUrl = serverUrl.trim(), apiToken = apiToken.trim())
        }
        refreshCatalogFromServer()
        syncProjectsFromServer()
    }

    fun testDirectProviderConnection(baseUrl: String, apiKey: String, model: String) {
        val cleanUrl = baseUrl.trim()
        val cleanKey = apiKey.trim()
        val cleanModel = model.trim().ifBlank { "deepseek-chat" }
        if (cleanUrl.isBlank() || cleanKey.isBlank()) {
            _directTestStatus.value = "Error: Base URL and API Key are required"
            return
        }
        viewModelScope.launch {
            _directTestStatus.value = "Testing connection..."
            val start = System.currentTimeMillis()
            val result = apiClient.generateOpenAiCompatible(
                baseUrl = cleanUrl,
                apiKey = cleanKey,
                model = cleanModel,
                prompt = "Reply with OK"
            )
            val elapsed = System.currentTimeMillis() - start
            _directTestStatus.value = result.fold(
                onSuccess = { reply -> "Connected ✓ (${elapsed}ms): ${reply.take(60)}" },
                onFailure = { err -> "Failed: ${err.message ?: "Unknown error"}" }
            )
        }
    }

    fun updateDirectProvider(providerId: String, baseUrl: String, apiKey: String, model: String) {
        settingsRepository.update {
            it.copy(
                directProviderId = providerId.trim(),
                directProviderBaseUrl = baseUrl.trim(),
                directProviderApiKey = apiKey.trim(),
                directProviderModel = model.trim()
            )
        }
    }

    fun syncProjectsFromServer() {
        val current = settingsRepository.settings.value
        if (current.serverUrl.isBlank()) {
            _syncStatus.value = null
            return
        }
        viewModelScope.launch {
            _syncStatus.value = "Syncing..."
            val remoteProjects = apiClient.fetchProjects(current.serverUrl, current.apiToken).getOrElse { err ->
                _syncStatus.value = "Sync failed: ${err.message ?: "Unknown error"}"
                return@launch
            }
            val existingNames = projects.value.map { it.name }.toSet()
            for (remote in remoteProjects) {
                if (remote.title !in existingNames) {
                    repository.createProject(
                        name = remote.title,
                        initialPrompt = remote.summary.ifBlank { "Synced from Toonflow Server" },
                        modelId = current.selectedModelId
                    )
                }
            }
            _syncStatus.value = "Synced ${remoteProjects.size} projects"
        }
    }

    fun refreshCatalogFromServer() {
        val current = settingsRepository.settings.value
        if (current.serverUrl.isBlank()) {
            _modelCatalog.value = StudioCatalog.defaultModels
            return
        }
        viewModelScope.launch {
            apiClient.fetchModels(current.serverUrl, current.apiToken).onSuccess { remoteModels ->
                if (remoteModels.isNotEmpty()) {
                    _modelCatalog.value = remoteModels
                }
            }
        }
    }

    val projects: StateFlow<List<ProjectEntity>> = repository.observeProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val assets: StateFlow<List<AssetItemEntity>> = repository.observeAssets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trumanScenes: StateFlow<List<TrumanSceneEntity>> = repository.observeTrumanScenes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allTrumanShots: StateFlow<List<TrumanShotEntity>> = repository.observeAllTrumanShots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _activeProjectId = MutableStateFlow<String?>(null)
    val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeNodes: StateFlow<List<CanvasNodeEntity>> = _activeProjectId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeNodes(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeEdges: StateFlow<List<CanvasEdgeEntity>> = _activeProjectId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeEdges(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeDocuments: StateFlow<List<ScriptDocumentEntity>> = _activeProjectId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeDocuments(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<AgentMessageEntity>> = _activeProjectId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeAgentMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedNodeId = MutableStateFlow<String?>(null)
    val selectedNodeId: StateFlow<String?> = _selectedNodeId.asStateFlow()

    private val _agentBusy = MutableStateFlow(false)
    val agentBusy: StateFlow<Boolean> = _agentBusy.asStateFlow()

    private val _directTestStatus = MutableStateFlow<String?>(null)
    val directTestStatus: StateFlow<String?> = _directTestStatus.asStateFlow()

    private val undoStack = mutableListOf<CanvasSnapshot>()
    private val redoStack = mutableListOf<CanvasSnapshot>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    data class StudioEvent(@StringRes val resId: Int, val args: List<Any> = emptyList())

    private val _events = MutableSharedFlow<StudioEvent>(extraBufferCapacity = 10)
    val events: SharedFlow<StudioEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectProject(projectId: String) {
        if (_activeProjectId.value != projectId) {
            _activeProjectId.value = projectId
            _selectedNodeId.value = null
            undoStack.clear()
            redoStack.clear()
            syncUndoRedoFlags()
        }
    }

    fun selectNode(nodeId: String?) {
        _selectedNodeId.value = nodeId
    }

    fun createProjectFromPrompt(
        title: String,
        prompt: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank {
                prompt.trim().take(28).ifBlank { "Untitled Project" }
            }
            val newId = repository.createProject(
                name = cleanTitle,
                initialPrompt = prompt,
                modelId = settings.value.selectedModelId
            )
            _activeProjectId.value = newId
            _events.emit(StudioEvent(R.string.event_workspace_created, listOf(cleanTitle)))
            onCreated(newId)
        }
    }

    fun cloneExploreProject(item: ExploreShowcaseItem, onCloned: (String) -> Unit) {
        viewModelScope.launch {
            val newId = repository.cloneExploreProject(item)
            _activeProjectId.value = newId
            _events.emit(StudioEvent(R.string.event_explore_cloned, listOf(item.title)))
            onCloned(newId)
        }
    }

    fun renameProject(projectId: String, name: String) {
        viewModelScope.launch {
            repository.renameProject(projectId, name)
            _events.emit(StudioEvent(R.string.event_project_renamed))
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            if (_activeProjectId.value == projectId) _activeProjectId.value = null
            _events.emit(StudioEvent(R.string.event_project_deleted))
        }
    }

    fun addCanvasNode(type: NodeType) {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch {
            pushUndo(projectId)
            val existingCount = activeNodes.value.size
            val col = existingCount % 3
            val row = existingCount / 3
            val node = CanvasNodeEntity(
                id = "node-${UUID.randomUUID().toString().take(8)}",
                projectId = projectId,
                title = "${type.label} ${existingCount + 1}",
                type = type,
                content = when (type) {
                    NodeType.TEXT -> "Scene beat description and dialogue cues."
                    NodeType.IMAGE -> "Storyboard keyframe composition prompt."
                    NodeType.VIDEO -> "5s camera motion and interpolation pass."
                    NodeType.AUDIO -> "Narration and ambient sound design track."
                    NodeType.FRAME_ANALYSIS -> "Shot framing, lighting, and camera lens telemetry."
                },
                status = NodeStatus.IDLE,
                modelId = settings.value.selectedModelId,
                posX = 48f + col * 290f,
                posY = 64f + row * 190f,
                widthDp = 240f,
                heightDp = 152f,
                durationSec = if (type == NodeType.VIDEO || type == NodeType.AUDIO) 5 else 0,
                progress = 0f
            )
            repository.upsertNode(node)
            _selectedNodeId.value = node.id
        }
    }

    fun moveCanvasNode(node: CanvasNodeEntity, dxDp: Float, dyDp: Float) {
        viewModelScope.launch {
            repository.upsertNode(
                node.copy(
                    posX = (node.posX + dxDp).coerceAtLeast(16f),
                    posY = (node.posY + dyDp).coerceAtLeast(16f)
                )
            )
        }
    }

    fun updateNodeContent(node: CanvasNodeEntity, title: String, content: String) {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch {
            pushUndo(projectId)
            repository.upsertNode(node.copy(title = title.trim().ifBlank { node.title }, content = content))
            _events.emit(StudioEvent(R.string.event_node_saved))
        }
    }

    fun runCanvasNode(node: CanvasNodeEntity) {
        viewModelScope.launch {
            repository.upsertNode(node.copy(status = NodeStatus.RUNNING, progress = 0.45f))
            val result = aiRepository.runNodeGeneration(
                nodeTitle = node.title,
                nodeType = node.type,
                prompt = node.content,
                modelId = node.modelId
            )
            repository.upsertNode(
                node.copy(
                    content = result.content,
                    status = NodeStatus.COMPLETED,
                    progress = 1f
                )
            )
        }
    }

    fun connectNodes(sourceId: String, targetId: String, label: String = "Flow") {
        val projectId = _activeProjectId.value ?: return
        if (sourceId == targetId) return
        val duplicate = activeEdges.value.any { it.sourceNodeId == sourceId && it.targetNodeId == targetId }
        if (duplicate) return
        viewModelScope.launch {
            pushUndo(projectId)
            repository.upsertEdge(
                CanvasEdgeEntity(
                    id = "edge-${UUID.randomUUID().toString().take(8)}",
                    projectId = projectId,
                    sourceNodeId = sourceId,
                    targetNodeId = targetId,
                    label = label
                )
            )
            _events.emit(StudioEvent(R.string.event_nodes_connected))
        }
    }

    fun deleteSelectedNode(nodeId: String) {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch {
            pushUndo(projectId)
            repository.deleteNode(projectId, nodeId)
            if (_selectedNodeId.value == nodeId) _selectedNodeId.value = null
        }
    }

    fun deleteEdge(edgeId: String) {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch {
            pushUndo(projectId)
            repository.deleteEdge(edgeId)
        }
    }

    fun undoCanvas() {
        val projectId = _activeProjectId.value ?: return
        if (undoStack.isEmpty()) return
        viewModelScope.launch {
            val current = repository.captureCanvasSnapshot(projectId)
            val previous = undoStack.removeAt(undoStack.lastIndex)
            redoStack.add(current)
            repository.restoreCanvasSnapshot(projectId, previous)
            syncUndoRedoFlags()
        }
    }

    fun redoCanvas() {
        val projectId = _activeProjectId.value ?: return
        if (redoStack.isEmpty()) return
        viewModelScope.launch {
            val current = repository.captureCanvasSnapshot(projectId)
            val next = redoStack.removeAt(redoStack.lastIndex)
            undoStack.add(current)
            repository.restoreCanvasSnapshot(projectId, next)
            syncUndoRedoFlags()
        }
    }

    private suspend fun pushUndo(projectId: String) {
        undoStack.add(repository.captureCanvasSnapshot(projectId))
        if (undoStack.size > 20) undoStack.removeAt(0)
        redoStack.clear()
        syncUndoRedoFlags()
    }

    private fun syncUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun saveDocument(docId: String?, title: String, folder: String, content: String) {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch {
            repository.upsertDocument(
                ScriptDocumentEntity(
                    id = docId ?: "doc-${UUID.randomUUID().toString().take(8)}",
                    projectId = projectId,
                    title = title.trim().ifBlank { "Untitled Script" },
                    folderName = folder.trim().ifBlank { "scripts" },
                    content = content,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _events.emit(StudioEvent(R.string.event_doc_saved))
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            repository.deleteDocument(docId)
            _events.emit(StudioEvent(R.string.event_doc_deleted))
        }
    }

    fun importPickedMediaUris(uris: List<Uri>, folderPath: String = "imports") {
        if (uris.isEmpty()) return
        val resolver = getApplication<Application>().contentResolver
        viewModelScope.launch {
            uris.forEachIndexed { idx, uri ->
                val mime = resolver.getType(uri) ?: "image/jpeg"
                val category = when {
                    mime.startsWith("video/") -> AssetCategory.VIDEO
                    mime.startsWith("audio/") -> AssetCategory.AUDIO
                    mime.startsWith("text/") -> AssetCategory.DOCUMENT
                    else -> AssetCategory.IMAGE
                }
                val fileName = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null }
                    ?: "imported_${System.currentTimeMillis()}_$idx"
                repository.upsertAsset(
                    AssetItemEntity(
                        id = "asset-${UUID.randomUUID().toString().take(8)}",
                        name = fileName,
                        folderPath = folderPath,
                        category = category,
                        mimeType = mime,
                        uriString = uri.toString(),
                        sizeBytes = 0L,
                        durationLabel = if (category == AssetCategory.VIDEO) "Imported Clip" else "Media",
                        createdAt = System.currentTimeMillis() + idx
                    )
                )
            }
            _events.emit(StudioEvent(R.string.event_media_imported, listOf(uris.size)))
        }
    }

    fun renameAsset(assetId: String, newName: String) {
        viewModelScope.launch { repository.renameAsset(assetId, newName) }
    }

    fun deleteAsset(assetId: String) {
        viewModelScope.launch {
            repository.deleteAsset(assetId)
            _events.emit(StudioEvent(R.string.event_asset_deleted))
        }
    }

    fun insertAssetIntoWorkspace(asset: AssetItemEntity) {
        val projectId = _activeProjectId.value ?: projects.value.firstOrNull()?.id ?: return
        viewModelScope.launch {
            val type = when (asset.category) {
                AssetCategory.VIDEO -> NodeType.VIDEO
                AssetCategory.AUDIO -> NodeType.AUDIO
                AssetCategory.DOCUMENT -> NodeType.TEXT
                else -> NodeType.IMAGE
            }
            val offset = activeNodes.value.size
            repository.upsertNode(
                CanvasNodeEntity(
                    id = "node-${UUID.randomUUID().toString().take(8)}",
                    projectId = projectId,
                    title = asset.name,
                    type = type,
                    content = "Linked asset: ${asset.folderPath}/${asset.name}",
                    status = NodeStatus.COMPLETED,
                    modelId = settings.value.selectedModelId,
                    posX = 60f + (offset % 3) * 280f,
                    posY = 80f + (offset / 3) * 180f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 5,
                    progress = 1f
                )
            )
            _events.emit(StudioEvent(R.string.event_asset_inserted, listOf(asset.name)))
        }
    }

    fun createTrumanScene(
        prompt: String,
        aspectRatio: String,
        durationSec: Int,
        weather: TrumanWeather,
        timeOfDay: TrumanTimeOfDay,
        terrain: TrumanTerrain,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val title = prompt.trim().take(32).ifBlank { "3D White-Model Stage" }
            val sceneId = repository.createTrumanScene(
                name = title,
                prompt = prompt,
                aspectRatio = aspectRatio,
                durationSec = durationSec,
                weather = weather,
                timeOfDay = timeOfDay,
                terrain = terrain
            )
            _events.emit(StudioEvent(R.string.event_truman_created, listOf(title)))
            onCreated(sceneId)
        }
    }

    fun updateTrumanEnvironment(scene: TrumanSceneEntity) {
        viewModelScope.launch {
            repository.updateTrumanSceneEnvironment(scene.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun updateTrumanShot(shot: TrumanShotEntity) {
        viewModelScope.launch { repository.updateTrumanShot(shot) }
    }

    fun renameTrumanScene(sceneId: String, name: String) {
        viewModelScope.launch { repository.renameTrumanScene(sceneId, name) }
    }

    fun deleteTrumanScene(sceneId: String) {
        viewModelScope.launch { repository.deleteTrumanScene(sceneId) }
    }

    fun sendAgentPrompt(userPrompt: String, mentions: List<String>) {
        val projectId = _activeProjectId.value ?: return
        val projectTitle = projects.value.find { it.id == projectId }?.name ?: "Studio Project"
        if (userPrompt.isBlank()) return
        viewModelScope.launch {
            _agentBusy.value = true
            val now = System.currentTimeMillis()
            val mentionsText = mentions.joinToString(" ")
            repository.addAgentMessage(
                AgentMessageEntity(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    projectId = projectId,
                    role = AgentRole.USER,
                    content = userPrompt.trim(),
                    modelLabel = settings.value.selectedModelId,
                    mentionsSummary = mentionsText,
                    timestamp = now
                )
            )
            val response = aiRepository.replyToAgent(
                projectTitle = projectTitle,
                userPrompt = userPrompt,
                mentions = mentions,
                modelId = settings.value.selectedModelId,
                reasoningEffort = settings.value.reasoningEffort
            )
            repository.addAgentMessage(
                AgentMessageEntity(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    projectId = projectId,
                    role = AgentRole.ASSISTANT,
                    content = response.content,
                    modelLabel = settings.value.selectedModelId,
                    mentionsSummary = mentionsText,
                    timestamp = System.currentTimeMillis()
                )
            )
            _agentBusy.value = false
        }
    }

    fun clearAgentHistory() {
        val projectId = _activeProjectId.value ?: return
        viewModelScope.launch { repository.clearAgentMessages(projectId) }
    }

    fun updateLanguage(language: AppLanguage) {
        settingsRepository.update(commitSync = true) { it.copy(appLanguage = language) }
    }
    fun updateThemeMode(mode: ThemeMode) = settingsRepository.update { it.copy(themeMode = mode) }
    fun updateAccentColor(hex: Long) = settingsRepository.update { it.copy(primaryColorHex = hex) }
    fun updateFontScale(percent: Int) = settingsRepository.update { it.copy(fontScalePercent = percent.coerceIn(85, 125)) }
    fun updateCornerRadius(dp: Int) = settingsRepository.update { it.copy(cornerRadiusDp = dp.coerceIn(0, 16)) }
    fun setEdgeAnimation(enabled: Boolean) = settingsRepository.update { it.copy(canvasEdgeAnimation = enabled) }
    fun setAgentNotifications(enabled: Boolean) = settingsRepository.update { it.copy(agentNotifications = enabled) }
    fun setAssetFoldersExpanded(expanded: Boolean) = settingsRepository.update { it.copy(assetFoldersExpanded = expanded) }
    fun setLocalMemoryEnabled(enabled: Boolean) = settingsRepository.update { it.copy(localMemoryEnabled = enabled) }
    fun saveStudioInstructions(text: String) {
        settingsRepository.update { it.copy(studioInstructions = text) }
        viewModelScope.launch { _events.emit(StudioEvent(R.string.event_instructions_saved)) }
    }
    fun saveLocalMemory(text: String) {
        settingsRepository.update { it.copy(localMemory = text) }
        viewModelScope.launch { _events.emit(StudioEvent(R.string.event_memory_updated)) }
    }
    fun clearLocalMemory() {
        settingsRepository.update { it.copy(localMemory = "") }
        viewModelScope.launch { _events.emit(StudioEvent(R.string.event_memory_cleared)) }
    }
    fun selectModel(modelId: String) = settingsRepository.update { it.copy(selectedModelId = modelId) }
    fun selectReasoningEffort(effort: String) = settingsRepository.update { it.copy(reasoningEffort = effort) }
    fun togglePlugin(pluginId: String) = settingsRepository.update { current ->
        val next = if (pluginId in current.installedPluginIds) {
            current.installedPluginIds - pluginId
        } else {
            current.installedPluginIds + pluginId
        }
        current.copy(installedPluginIds = next)
    }
    fun toggleProvider(providerId: String) = settingsRepository.update { current ->
        current.copy(
            providers = current.providers.map {
                if (it.id == providerId) it.copy(enabled = !it.enabled) else it
            }
        )
    }
}

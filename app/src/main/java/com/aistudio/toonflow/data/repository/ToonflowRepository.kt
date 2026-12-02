package com.aistudio.toonflow.data.repository

import com.aistudio.toonflow.data.local.AgentMessageEntity
import com.aistudio.toonflow.data.local.AssetItemEntity
import com.aistudio.toonflow.data.local.CanvasEdgeEntity
import com.aistudio.toonflow.data.local.CanvasNodeEntity
import com.aistudio.toonflow.data.local.ProjectEntity
import com.aistudio.toonflow.data.local.ScriptDocumentEntity
import com.aistudio.toonflow.data.local.ToonflowDao
import com.aistudio.toonflow.data.local.TrumanSceneEntity
import com.aistudio.toonflow.data.local.TrumanShotEntity
import com.aistudio.toonflow.data.model.AgentRole
import com.aistudio.toonflow.data.model.AssetCategory
import com.aistudio.toonflow.data.model.CanvasEdgeSnapshot
import com.aistudio.toonflow.data.model.CanvasNodeSnapshot
import com.aistudio.toonflow.data.model.CanvasSnapshot
import com.aistudio.toonflow.data.model.ExploreShowcaseItem
import com.aistudio.toonflow.data.model.NodeStatus
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.data.model.StudioCatalog
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ToonflowRepository(private val dao: ToonflowDao) {

    fun observeProjects(): Flow<List<ProjectEntity>> = dao.observeProjects()
    fun observeNodes(projectId: String): Flow<List<CanvasNodeEntity>> = dao.observeNodes(projectId)
    fun observeEdges(projectId: String): Flow<List<CanvasEdgeEntity>> = dao.observeEdges(projectId)
    fun observeDocuments(projectId: String): Flow<List<ScriptDocumentEntity>> = dao.observeDocuments(projectId)
    fun observeAssets(): Flow<List<AssetItemEntity>> = dao.observeAssets()
    fun observeTrumanScenes(): Flow<List<TrumanSceneEntity>> = dao.observeTrumanScenes()
    fun observeAllTrumanShots(): Flow<List<TrumanShotEntity>> = dao.observeAllTrumanShots()
    fun observeAgentMessages(projectId: String): Flow<List<AgentMessageEntity>> = dao.observeAgentMessages(projectId)

    suspend fun ensureSeeded() {
        if (dao.countProjects() > 0) return
        val now = System.currentTimeMillis()

        val neonId = "proj-neon-rain"
        val jiangnanId = "proj-jiangnan"

        dao.upsertProject(
            ProjectEntity(
                id = neonId,
                name = "Neon Rain · Episode 01",
                summary = "Cyberpunk rain-night animated short featuring multi-angle dolly tracking and bilingual voiceover.",
                workspacePath = "/studio/projects/neon_rain_ep01",
                aspectRatio = "16:9",
                coverDrawableName = "img_explore_cyber_alley",
                nodeCount = 5,
                lastOpenedAt = now,
                createdAt = now - 86_400_000L
            )
        )
        dao.upsertProject(
            ProjectEntity(
                id = jiangnanId,
                name = "Lanterns of Jiangnan",
                summary = "Misty twilight canal town drama with wooden bridge blocking and flowing red lantern reflections.",
                workspacePath = "/studio/projects/lanterns_jiangnan",
                aspectRatio = "16:9",
                coverDrawableName = "img_explore_jiangnan_town",
                nodeCount = 3,
                lastOpenedAt = now - 3_600_000L,
                createdAt = now - 172_800_000L
            )
        )

        val n1 = "node-nr-1"
        val n2 = "node-nr-2"
        val n3 = "node-nr-3"
        val n4 = "node-nr-4"
        val n5 = "node-nr-5"
        dao.upsertNodes(
            listOf(
                CanvasNodeEntity(
                    id = n1,
                    projectId = neonId,
                    title = "EP01 Beat Breakdown",
                    type = NodeType.TEXT,
                    content = "INT/EXT. RAIN ALLEY - NIGHT. Lin steps under the holographic awning. Android courier 09 waits beside the parked sedan.",
                    status = NodeStatus.COMPLETED,
                    modelId = "gemini-2.5-flash",
                    posX = 40f,
                    posY = 80f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 0,
                    progress = 1f
                ),
                CanvasNodeEntity(
                    id = n2,
                    projectId = neonId,
                    title = "Alley Keyframe · Cyan Rim",
                    type = NodeType.IMAGE,
                    content = "Wet asphalt mirror reflection, cyan neon signage, two silhouettes facing off at crosswalk.",
                    status = NodeStatus.COMPLETED,
                    modelId = "toonflow-storyboard-pro",
                    posX = 330f,
                    posY = 40f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 0,
                    progress = 1f
                ),
                CanvasNodeEntity(
                    id = n3,
                    projectId = neonId,
                    title = "Slow Push-In Shot 04",
                    type = NodeType.VIDEO,
                    content = "5s tracking dolly move past foreground streetlamp toward Lin.",
                    status = NodeStatus.COMPLETED,
                    modelId = "toonflow-director-v2",
                    posX = 630f,
                    posY = 90f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 5,
                    progress = 1f
                ),
                CanvasNodeEntity(
                    id = n4,
                    projectId = neonId,
                    title = "Rain & Voiceover Cue",
                    type = NodeType.AUDIO,
                    content = "Soft rainfall ambience + calm detective narration line 01.",
                    status = NodeStatus.IDLE,
                    modelId = "gemini-2.5-flash",
                    posX = 330f,
                    posY = 250f,
                    widthDp = 240f,
                    heightDp = 148f,
                    durationSec = 8,
                    progress = 0f
                ),
                CanvasNodeEntity(
                    id = n5,
                    projectId = neonId,
                    title = "Pacing & Shot Analysis",
                    type = NodeType.FRAME_ANALYSIS,
                    content = "Camera azimuth +30 deg, elevation 28 deg, focal length 35mm.",
                    status = NodeStatus.COMPLETED,
                    modelId = "gemini-2.5-pro",
                    posX = 630f,
                    posY = 290f,
                    widthDp = 240f,
                    heightDp = 148f,
                    durationSec = 5,
                    progress = 1f
                )
            )
        )
        dao.upsertEdges(
            listOf(
                CanvasEdgeEntity("edge-nr-1", neonId, n1, n2, "Prompt"),
                CanvasEdgeEntity("edge-nr-2", neonId, n2, n3, "Keyframe"),
                CanvasEdgeEntity("edge-nr-3", neonId, n1, n4, "Script"),
                CanvasEdgeEntity("edge-nr-4", neonId, n3, n5, "Clip")
            )
        )

        dao.upsertNodes(
            listOf(
                CanvasNodeEntity(
                    id = "node-jn-1",
                    projectId = jiangnanId,
                    title = "Canal Opening Script",
                    type = NodeType.TEXT,
                    content = "Twilight mist drifts across the arched stone bridge as red paper lanterns ignite along the water.",
                    status = NodeStatus.COMPLETED,
                    modelId = "gemini-2.5-flash",
                    posX = 50f,
                    posY = 90f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 0,
                    progress = 1f
                ),
                CanvasNodeEntity(
                    id = "node-jn-2",
                    projectId = jiangnanId,
                    title = "Lantern Bridge Concept",
                    type = NodeType.IMAGE,
                    content = "Ink-wash watercolor anime background, warm lantern glow on misty river.",
                    status = NodeStatus.COMPLETED,
                    modelId = "toonflow-storyboard-pro",
                    posX = 350f,
                    posY = 90f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 0,
                    progress = 1f
                ),
                CanvasNodeEntity(
                    id = "node-jn-3",
                    projectId = jiangnanId,
                    title = "Crane Reveal Shot",
                    type = NodeType.VIDEO,
                    content = "6s crane sweep from canal boat level up over tile rooftops.",
                    status = NodeStatus.IDLE,
                    modelId = "toonflow-director-v2",
                    posX = 650f,
                    posY = 90f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 6,
                    progress = 0f
                )
            )
        )
        dao.upsertEdges(
            listOf(
                CanvasEdgeEntity("edge-jn-1", jiangnanId, "node-jn-1", "node-jn-2", "Scene"),
                CanvasEdgeEntity("edge-jn-2", jiangnanId, "node-jn-2", "node-jn-3", "Motion")
            )
        )

        dao.upsertDocument(
            ScriptDocumentEntity(
                id = "doc-nr-1",
                projectId = neonId,
                title = "Episode 01 · Shooting Script",
                folderName = "scripts",
                content = """
                    # Episode 01 — Neon Rain

                    ## Scene 01 · Wet Crosswalk (Night)
                    - **Camera**: WIDE 28° elevation, +30° azimuth, slow track push-in.
                    - **Lin**: "You're forty minutes late, 09. The district grid shuts down at midnight."
                    - **Courier 09**: "Traffic wasn't the delay. Someone scrubbed the memory core before drop-off."

                    ## Scene 02 · Close-Up Cut
                    - Cut to `CLOSE` framing as blue streetlamp reflection crosses Lin's visor.
                """.trimIndent(),
                updatedAt = now
            )
        )
        dao.upsertDocument(
            ScriptDocumentEntity(
                id = "doc-nr-2",
                projectId = neonId,
                title = "Character Bible · Detective Lin",
                folderName = "characters",
                content = """
                    # Character Sheet — Detective Lin

                    - **Silhouette**: Long charcoal trenchcoat, silver collar pin, rain-dampened bob haircut.
                    - **Palette**: Slate charcoal (#1E2432), cyan rim accent (#25DCCC).
                    - **Voice**: Calm, measured baritone; unhurried cadence.
                """.trimIndent(),
                updatedAt = now - 10_000L
            )
        )
        dao.upsertDocument(
            ScriptDocumentEntity(
                id = "doc-jn-1",
                projectId = jiangnanId,
                title = "Prologue · Canal Lanterns",
                folderName = "scripts",
                content = "# Prologue\n\nA wooden skiff glides under the stone arch while dusk mist settles.",
                updatedAt = now - 20_000L
            )
        )

        dao.upsertAssets(
            listOf(
                AssetItemEntity(
                    id = "asset-1",
                    name = "cyber_alley_keyframe.jpg",
                    folderPath = "keyframes/neon_rain",
                    category = AssetCategory.IMAGE,
                    mimeType = "image/jpeg",
                    uriString = "drawable://img_explore_cyber_alley",
                    sizeBytes = 418_240L,
                    durationLabel = "1920x1080",
                    createdAt = now
                ),
                AssetItemEntity(
                    id = "asset-2",
                    name = "jiangnan_lantern_plate.jpg",
                    folderPath = "keyframes/jiangnan",
                    category = AssetCategory.IMAGE,
                    mimeType = "image/jpeg",
                    uriString = "drawable://img_explore_jiangnan_town",
                    sizeBytes = 392_100L,
                    durationLabel = "1920x1080",
                    createdAt = now - 5_000L
                ),
                AssetItemEntity(
                    id = "asset-3",
                    name = "rooftop_golden_hour.jpg",
                    folderPath = "environments/sunset",
                    category = AssetCategory.IMAGE,
                    mimeType = "image/jpeg",
                    uriString = "drawable://img_explore_rooftop_sunset",
                    sizeBytes = 405_600L,
                    durationLabel = "1920x1080",
                    createdAt = now - 10_000L
                ),
                AssetItemEntity(
                    id = "asset-4",
                    name = "rain_ambience_loop_24bit.wav",
                    folderPath = "audio/sfx",
                    category = AssetCategory.AUDIO,
                    mimeType = "audio/wav",
                    uriString = "studio://audio/rain_ambience",
                    sizeBytes = 2_840_000L,
                    durationLabel = "00:24",
                    createdAt = now - 15_000L
                ),
                AssetItemEntity(
                    id = "asset-5",
                    name = "alley_dolly_previs_cut.mp4",
                    folderPath = "renders/previs",
                    category = AssetCategory.VIDEO,
                    mimeType = "video/mp4",
                    uriString = "studio://video/alley_dolly",
                    sizeBytes = 8_120_000L,
                    durationLabel = "00:08",
                    createdAt = now - 20_000L
                ),
                AssetItemEntity(
                    id = "asset-6",
                    name = "ep01_beat_sheet.md",
                    folderPath = "scripts",
                    category = AssetCategory.DOCUMENT,
                    mimeType = "text/markdown",
                    uriString = "studio://docs/ep01_beat_sheet",
                    sizeBytes = 12_480L,
                    durationLabel = "Markdown",
                    createdAt = now - 25_000L
                )
            )
        )

        val scene1Id = "truman-rain-alley"
        dao.upsertTrumanScene(
            TrumanSceneEntity(
                id = scene1Id,
                name = "Rain Alley Standoff",
                prompt = StudioCatalog.trumanSuggestions.first(),
                aspectRatio = "16:9",
                durationSec = 8,
                weather = TrumanWeather.RAIN,
                timeOfDay = TrumanTimeOfDay.NIGHT,
                terrain = TrumanTerrain.URBAN_STREET,
                updatedAt = now
            )
        )
        dao.upsertTrumanShots(
            StudioCatalog.trumanPresetShots.mapIndexed { idx, preset ->
                TrumanShotEntity(
                    id = "shot-$scene1Id-${preset.name.lowercase()}",
                    sceneId = scene1Id,
                    orderIndex = idx,
                    name = preset.name,
                    targetX = preset.targetX,
                    targetY = preset.targetY,
                    targetZ = preset.targetZ,
                    distance = preset.distance,
                    elevation = preset.elevation,
                    azimuth = preset.azimuth,
                    focal = preset.focal,
                    hasRig = preset.hasRig,
                    notes = "${preset.name} stage camera blocking"
                )
            }
        )

        dao.upsertAgentMessage(
            AgentMessageEntity(
                id = "msg-seed-1",
                projectId = neonId,
                role = AgentRole.ASSISTANT,
                content = "Studio workspace loaded with 5 connected workflow nodes and 2 script documents. Use @node or @doc references to inspect beats or generate new storyboard nodes.",
                modelLabel = "Toonflow Studio",
                mentionsSummary = "@EP01 Beat Breakdown",
                timestamp = now - 60_000L
            )
        )
    }

    suspend fun createProject(name: String, initialPrompt: String, modelId: String): String {
        val now = System.currentTimeMillis()
        val id = "proj-${UUID.randomUUID().toString().take(8)}"
        val safeName = name.ifBlank { "Untitled Studio Project" }
        val node1 = "node-${UUID.randomUUID().toString().take(8)}"
        val node2 = "node-${UUID.randomUUID().toString().take(8)}"

        dao.upsertProject(
            ProjectEntity(
                id = id,
                name = safeName,
                summary = initialPrompt.ifBlank { "Fresh animated drama workflow ready for script & visual nodes." },
                workspacePath = "/studio/projects/${safeName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
                aspectRatio = "16:9",
                coverDrawableName = "img_explore_rooftop_sunset",
                nodeCount = 2,
                lastOpenedAt = now,
                createdAt = now
            )
        )
        dao.upsertNodes(
            listOf(
                CanvasNodeEntity(
                    id = node1,
                    projectId = id,
                    title = "Story Concept",
                    type = NodeType.TEXT,
                    content = initialPrompt.ifBlank { "Write your logline or paste a novel scene to split into beats." },
                    status = NodeStatus.COMPLETED,
                    modelId = modelId,
                    posX = 50f,
                    posY = 80f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 0,
                    progress = 1f
                ),
                CanvasNodeEntity(
                    id = node2,
                    projectId = id,
                    title = "Hero Visual Frame",
                    type = NodeType.IMAGE,
                    content = "Key visual establishing shot derived from story concept.",
                    status = NodeStatus.IDLE,
                    modelId = "toonflow-storyboard-pro",
                    posX = 350f,
                    posY = 80f,
                    widthDp = 240f,
                    heightDp = 152f,
                    durationSec = 0,
                    progress = 0f
                )
            )
        )
        dao.upsertEdge(
            CanvasEdgeEntity(
                id = "edge-${UUID.randomUUID().toString().take(8)}",
                projectId = id,
                sourceNodeId = node1,
                targetNodeId = node2,
                label = "Prompt"
            )
        )
        dao.upsertDocument(
            ScriptDocumentEntity(
                id = "doc-${UUID.randomUUID().toString().take(8)}",
                projectId = id,
                title = "Draft 01 · Beat Outline",
                folderName = "scripts",
                content = "# $safeName\n\n${initialPrompt.ifBlank { "Scene 01 — Opening establishing beat." }}",
                updatedAt = now
            )
        )
        return id
    }

    suspend fun cloneExploreProject(item: ExploreShowcaseItem): String {
        val cover = when (item.id) {
            "explore-cyber-alley" -> "img_explore_cyber_alley"
            "explore-jiangnan-town" -> "img_explore_jiangnan_town"
            else -> "img_explore_rooftop_sunset"
        }
        val projectId = createProject(
            name = "${item.title} (Remix)",
            initialPrompt = item.promptTemplate,
            modelId = "gemini-2.5-flash"
        )
        val existing = dao.getProject(projectId) ?: return projectId
        dao.upsertProject(existing.copy(coverDrawableName = cover, summary = item.summary))
        return projectId
    }

    suspend fun renameProject(projectId: String, name: String) {
        if (name.isNotBlank()) dao.renameProject(projectId, name.trim())
    }

    suspend fun deleteProject(projectId: String) = dao.deleteProject(projectId)

    suspend fun captureCanvasSnapshot(projectId: String): CanvasSnapshot {
        val nodes = dao.getNodesOnce(projectId).map {
            CanvasNodeSnapshot(
                id = it.id,
                title = it.title,
                type = it.type.name,
                content = it.content,
                status = it.status.name,
                modelId = it.modelId,
                posX = it.posX,
                posY = it.posY,
                widthDp = it.widthDp,
                heightDp = it.heightDp,
                durationSec = it.durationSec,
                progress = it.progress
            )
        }
        val edges = dao.getEdgesOnce(projectId).map {
            CanvasEdgeSnapshot(it.id, it.sourceNodeId, it.targetNodeId, it.label)
        }
        return CanvasSnapshot(nodes, edges)
    }

    suspend fun restoreCanvasSnapshot(projectId: String, snapshot: CanvasSnapshot) {
        dao.deleteEdgesForProject(projectId)
        dao.deleteNodesForProject(projectId)
        dao.upsertNodes(
            snapshot.nodes.map {
                CanvasNodeEntity(
                    id = it.id,
                    projectId = projectId,
                    title = it.title,
                    type = NodeType.valueOf(it.type),
                    content = it.content,
                    status = NodeStatus.valueOf(it.status),
                    modelId = it.modelId,
                    posX = it.posX,
                    posY = it.posY,
                    widthDp = it.widthDp,
                    heightDp = it.heightDp,
                    durationSec = it.durationSec,
                    progress = it.progress
                )
            }
        )
        dao.upsertEdges(
            snapshot.edges.map {
                CanvasEdgeEntity(it.id, projectId, it.sourceNodeId, it.targetNodeId, it.label)
            }
        )
        dao.updateProjectStats(projectId, System.currentTimeMillis(), snapshot.nodes.size)
    }

    suspend fun upsertNode(node: CanvasNodeEntity) {
        dao.upsertNode(node)
        val count = dao.getNodesOnce(node.projectId).size
        dao.updateProjectStats(node.projectId, System.currentTimeMillis(), count)
    }

    suspend fun deleteNode(projectId: String, nodeId: String) {
        dao.deleteEdgesForNode(nodeId)
        dao.deleteNode(nodeId)
        val count = dao.getNodesOnce(projectId).size
        dao.updateProjectStats(projectId, System.currentTimeMillis(), count)
    }

    suspend fun upsertEdge(edge: CanvasEdgeEntity) = dao.upsertEdge(edge)
    suspend fun deleteEdge(edgeId: String) = dao.deleteEdge(edgeId)
    suspend fun upsertDocument(doc: ScriptDocumentEntity) = dao.upsertDocument(doc)
    suspend fun deleteDocument(docId: String) = dao.deleteDocument(docId)

    suspend fun upsertAsset(asset: AssetItemEntity) = dao.upsertAsset(asset)
    suspend fun renameAsset(assetId: String, newName: String) {
        if (newName.isNotBlank()) dao.renameAsset(assetId, newName.trim())
    }
    suspend fun deleteAsset(assetId: String) = dao.deleteAsset(assetId)

    suspend fun createTrumanScene(
        name: String,
        prompt: String,
        aspectRatio: String,
        durationSec: Int,
        weather: TrumanWeather,
        timeOfDay: TrumanTimeOfDay,
        terrain: TrumanTerrain
    ): String {
        val now = System.currentTimeMillis()
        val sceneId = "truman-${UUID.randomUUID().toString().take(8)}"
        dao.upsertTrumanScene(
            TrumanSceneEntity(
                id = sceneId,
                name = name.ifBlank { "3D White-Model Stage" },
                prompt = prompt,
                aspectRatio = aspectRatio,
                durationSec = durationSec,
                weather = weather,
                timeOfDay = timeOfDay,
                terrain = terrain,
                updatedAt = now
            )
        )
        dao.upsertTrumanShots(
            StudioCatalog.trumanPresetShots.mapIndexed { idx, preset ->
                TrumanShotEntity(
                    id = "shot-$sceneId-${preset.name.lowercase()}",
                    sceneId = sceneId,
                    orderIndex = idx,
                    name = preset.name,
                    targetX = preset.targetX,
                    targetY = preset.targetY,
                    targetZ = preset.targetZ,
                    distance = preset.distance,
                    elevation = preset.elevation,
                    azimuth = preset.azimuth,
                    focal = preset.focal,
                    hasRig = preset.hasRig,
                    notes = if (prompt.isNotBlank() && idx == 3) prompt else "${preset.name} framing"
                )
            }
        )
        return sceneId
    }

    suspend fun updateTrumanSceneEnvironment(scene: TrumanSceneEntity) = dao.upsertTrumanScene(scene)
    suspend fun updateTrumanShot(shot: TrumanShotEntity) = dao.upsertTrumanShot(shot)
    suspend fun renameTrumanScene(sceneId: String, name: String) {
        if (name.isNotBlank()) dao.renameTrumanScene(sceneId, name.trim())
    }
    suspend fun deleteTrumanScene(sceneId: String) = dao.deleteTrumanScene(sceneId)

    suspend fun addAgentMessage(message: AgentMessageEntity) = dao.upsertAgentMessage(message)
    suspend fun clearAgentMessages(projectId: String) = dao.clearAgentMessages(projectId)
}

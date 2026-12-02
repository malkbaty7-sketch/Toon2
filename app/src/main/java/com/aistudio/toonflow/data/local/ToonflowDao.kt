package com.aistudio.toonflow.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ToonflowDao {
    @Query("SELECT * FROM projects ORDER BY lastOpenedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
    suspend fun getProject(projectId: String): ProjectEntity?

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun countProjects(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Query("UPDATE projects SET name = :name WHERE id = :projectId")
    suspend fun renameProject(projectId: String, name: String)

    @Query("UPDATE projects SET lastOpenedAt = :timestamp, nodeCount = :nodeCount WHERE id = :projectId")
    suspend fun updateProjectStats(projectId: String, timestamp: Long, nodeCount: Int)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    @Query("SELECT * FROM canvas_nodes WHERE projectId = :projectId ORDER BY posX ASC, posY ASC")
    fun observeNodes(projectId: String): Flow<List<CanvasNodeEntity>>

    @Query("SELECT * FROM canvas_nodes WHERE projectId = :projectId")
    suspend fun getNodesOnce(projectId: String): List<CanvasNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNode(node: CanvasNodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNodes(nodes: List<CanvasNodeEntity>)

    @Query("DELETE FROM canvas_nodes WHERE id = :nodeId")
    suspend fun deleteNode(nodeId: String)

    @Query("DELETE FROM canvas_nodes WHERE projectId = :projectId")
    suspend fun deleteNodesForProject(projectId: String)

    @Query("SELECT * FROM canvas_edges WHERE projectId = :projectId")
    fun observeEdges(projectId: String): Flow<List<CanvasEdgeEntity>>

    @Query("SELECT * FROM canvas_edges WHERE projectId = :projectId")
    suspend fun getEdgesOnce(projectId: String): List<CanvasEdgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEdge(edge: CanvasEdgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEdges(edges: List<CanvasEdgeEntity>)

    @Query("DELETE FROM canvas_edges WHERE sourceNodeId = :nodeId OR targetNodeId = :nodeId")
    suspend fun deleteEdgesForNode(nodeId: String)

    @Query("DELETE FROM canvas_edges WHERE id = :edgeId")
    suspend fun deleteEdge(edgeId: String)

    @Query("DELETE FROM canvas_edges WHERE projectId = :projectId")
    suspend fun deleteEdgesForProject(projectId: String)

    @Query("SELECT * FROM script_documents WHERE projectId = :projectId ORDER BY updatedAt DESC")
    fun observeDocuments(projectId: String): Flow<List<ScriptDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(document: ScriptDocumentEntity)

    @Query("DELETE FROM script_documents WHERE id = :documentId")
    suspend fun deleteDocument(documentId: String)

    @Query("SELECT * FROM asset_items ORDER BY createdAt DESC")
    fun observeAssets(): Flow<List<AssetItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAsset(asset: AssetItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssets(assets: List<AssetItemEntity>)

    @Query("UPDATE asset_items SET name = :newName WHERE id = :assetId")
    suspend fun renameAsset(assetId: String, newName: String)

    @Query("DELETE FROM asset_items WHERE id = :assetId")
    suspend fun deleteAsset(assetId: String)

    @Query("SELECT * FROM truman_scenes ORDER BY updatedAt DESC")
    fun observeTrumanScenes(): Flow<List<TrumanSceneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrumanScene(scene: TrumanSceneEntity)

    @Query("UPDATE truman_scenes SET name = :name WHERE id = :sceneId")
    suspend fun renameTrumanScene(sceneId: String, name: String)

    @Query("DELETE FROM truman_scenes WHERE id = :sceneId")
    suspend fun deleteTrumanScene(sceneId: String)

    @Query("SELECT * FROM truman_shots WHERE sceneId = :sceneId ORDER BY orderIndex ASC")
    fun observeShotsForScene(sceneId: String): Flow<List<TrumanShotEntity>>

    @Query("SELECT * FROM truman_shots ORDER BY orderIndex ASC")
    fun observeAllTrumanShots(): Flow<List<TrumanShotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrumanShot(shot: TrumanShotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrumanShots(shots: List<TrumanShotEntity>)

    @Query("SELECT * FROM agent_messages WHERE projectId = :projectId ORDER BY timestamp ASC")
    fun observeAgentMessages(projectId: String): Flow<List<AgentMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgentMessage(message: AgentMessageEntity)

    @Query("DELETE FROM agent_messages WHERE projectId = :projectId")
    suspend fun clearAgentMessages(projectId: String)
}

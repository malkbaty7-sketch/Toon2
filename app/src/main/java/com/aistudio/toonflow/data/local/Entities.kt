package com.aistudio.toonflow.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aistudio.toonflow.data.model.AgentRole
import com.aistudio.toonflow.data.model.AssetCategory
import com.aistudio.toonflow.data.model.NodeStatus
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val summary: String,
    val workspacePath: String,
    val aspectRatio: String,
    val coverDrawableName: String,
    val nodeCount: Int,
    val lastOpenedAt: Long,
    val createdAt: Long
)

@Entity(
    tableName = "canvas_nodes",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class CanvasNodeEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val type: NodeType,
    val content: String,
    val status: NodeStatus,
    val modelId: String,
    val posX: Float,
    val posY: Float,
    val widthDp: Float,
    val heightDp: Float,
    val durationSec: Int,
    val progress: Float
)

@Entity(
    tableName = "canvas_edges",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class CanvasEdgeEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val sourceNodeId: String,
    val targetNodeId: String,
    val label: String
)

@Entity(
    tableName = "script_documents",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class ScriptDocumentEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val folderName: String,
    val content: String,
    val updatedAt: Long
)

@Entity(tableName = "asset_items")
data class AssetItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val folderPath: String,
    val category: AssetCategory,
    val mimeType: String,
    val uriString: String,
    val sizeBytes: Long,
    val durationLabel: String,
    val createdAt: Long
)

@Entity(tableName = "truman_scenes")
data class TrumanSceneEntity(
    @PrimaryKey val id: String,
    val name: String,
    val prompt: String,
    val aspectRatio: String,
    val durationSec: Int,
    val weather: TrumanWeather,
    val timeOfDay: TrumanTimeOfDay,
    val terrain: TrumanTerrain,
    val updatedAt: Long
)

@Entity(
    tableName = "truman_shots",
    foreignKeys = [
        ForeignKey(
            entity = TrumanSceneEntity::class,
            parentColumns = ["id"],
            childColumns = ["sceneId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sceneId")]
)
data class TrumanShotEntity(
    @PrimaryKey val id: String,
    val sceneId: String,
    val orderIndex: Int,
    val name: String,
    val targetX: Float,
    val targetY: Float,
    val targetZ: Float,
    val distance: Float,
    val elevation: Float,
    val azimuth: Float,
    val focal: Float,
    val hasRig: Boolean,
    val notes: String
)

@Entity(
    tableName = "agent_messages",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class AgentMessageEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val role: AgentRole,
    val content: String,
    val modelLabel: String,
    val mentionsSummary: String,
    val timestamp: Long
)

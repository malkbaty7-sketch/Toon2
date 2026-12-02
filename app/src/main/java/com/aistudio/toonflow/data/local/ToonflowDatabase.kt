package com.aistudio.toonflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.aistudio.toonflow.data.model.AgentRole
import com.aistudio.toonflow.data.model.AssetCategory
import com.aistudio.toonflow.data.model.NodeStatus
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather

class ToonflowConverters {
    @TypeConverter fun fromNodeType(value: NodeType): String = value.name
    @TypeConverter fun toNodeType(value: String): NodeType = NodeType.valueOf(value)

    @TypeConverter fun fromNodeStatus(value: NodeStatus): String = value.name
    @TypeConverter fun toNodeStatus(value: String): NodeStatus = NodeStatus.valueOf(value)

    @TypeConverter fun fromAssetCategory(value: AssetCategory): String = value.name
    @TypeConverter fun toAssetCategory(value: String): AssetCategory = AssetCategory.valueOf(value)

    @TypeConverter fun fromTrumanWeather(value: TrumanWeather): String = value.name
    @TypeConverter fun toTrumanWeather(value: String): TrumanWeather = TrumanWeather.valueOf(value)

    @TypeConverter fun fromTrumanTimeOfDay(value: TrumanTimeOfDay): String = value.name
    @TypeConverter fun toTrumanTimeOfDay(value: String): TrumanTimeOfDay = TrumanTimeOfDay.valueOf(value)

    @TypeConverter fun fromTrumanTerrain(value: TrumanTerrain): String = value.name
    @TypeConverter fun toTrumanTerrain(value: String): TrumanTerrain = TrumanTerrain.valueOf(value)

    @TypeConverter fun fromAgentRole(value: AgentRole): String = value.name
    @TypeConverter fun toAgentRole(value: String): AgentRole = AgentRole.valueOf(value)
}

@Database(
    entities = [
        ProjectEntity::class,
        CanvasNodeEntity::class,
        CanvasEdgeEntity::class,
        ScriptDocumentEntity::class,
        AssetItemEntity::class,
        TrumanSceneEntity::class,
        TrumanShotEntity::class,
        AgentMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ToonflowConverters::class)
abstract class ToonflowDatabase : RoomDatabase() {
    abstract fun toonflowDao(): ToonflowDao

    companion object {
        @Volatile
        private var instance: ToonflowDatabase? = null

        fun getInstance(context: Context): ToonflowDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ToonflowDatabase::class.java,
                    "toonflow_studio.db"
                ).build().also { instance = it }
            }
        }
    }
}

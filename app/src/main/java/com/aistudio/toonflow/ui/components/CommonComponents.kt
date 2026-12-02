package com.aistudio.toonflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.model.AppLanguage
import com.aistudio.toonflow.data.model.AssetCategory
import com.aistudio.toonflow.data.model.ModelOption
import com.aistudio.toonflow.data.model.NodeStatus
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.data.model.StudioCatalog
import com.aistudio.toonflow.data.model.ThemeMode
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather
import com.aistudio.toonflow.ui.theme.AmberWarning
import com.aistudio.toonflow.ui.theme.CyanAccent
import com.aistudio.toonflow.ui.theme.EmeraldSuccess
import com.aistudio.toonflow.ui.theme.VioletAccent

@Composable
fun AppLanguage.localizedLabel(): String = when (this) {
    AppLanguage.SYSTEM -> stringResource(R.string.lang_system)
    AppLanguage.ARABIC -> stringResource(R.string.lang_arabic)
    AppLanguage.ENGLISH -> stringResource(R.string.lang_english)
}

@Composable
fun ThemeMode.localizedLabel(): String = when (this) {
    ThemeMode.DARK -> stringResource(R.string.theme_dark)
    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
}

@Composable
fun NodeType.localizedLabel(): String = when (this) {
    NodeType.TEXT -> stringResource(R.string.node_type_text)
    NodeType.IMAGE -> stringResource(R.string.node_type_image)
    NodeType.VIDEO -> stringResource(R.string.node_type_video)
    NodeType.AUDIO -> stringResource(R.string.node_type_audio)
    NodeType.FRAME_ANALYSIS -> stringResource(R.string.node_type_frame)
}

@Composable
fun NodeStatus.localizedLabel(): String = when (this) {
    NodeStatus.IDLE -> stringResource(R.string.node_status_idle)
    NodeStatus.RUNNING -> stringResource(R.string.node_status_running)
    NodeStatus.COMPLETED -> stringResource(R.string.node_status_completed)
    NodeStatus.FAILED -> stringResource(R.string.node_status_failed)
}

@Composable
fun AssetCategory.localizedLabel(): String = when (this) {
    AssetCategory.ALL -> stringResource(R.string.asset_cat_all)
    AssetCategory.IMAGE -> stringResource(R.string.asset_cat_image)
    AssetCategory.VIDEO -> stringResource(R.string.asset_cat_video)
    AssetCategory.AUDIO -> stringResource(R.string.asset_cat_audio)
    AssetCategory.DOCUMENT -> stringResource(R.string.asset_cat_document)
}

@Composable
fun TrumanWeather.localizedLabel(): String = when (this) {
    TrumanWeather.CLEAR -> stringResource(R.string.weather_clear)
    TrumanWeather.RAIN -> stringResource(R.string.weather_rain)
    TrumanWeather.FOG -> stringResource(R.string.weather_fog)
    TrumanWeather.SNOW -> stringResource(R.string.weather_snow)
}

@Composable
fun TrumanTimeOfDay.localizedLabel(): String = when (this) {
    TrumanTimeOfDay.DAWN -> stringResource(R.string.time_dawn)
    TrumanTimeOfDay.NOON -> stringResource(R.string.time_noon)
    TrumanTimeOfDay.DUSK -> stringResource(R.string.time_dusk)
    TrumanTimeOfDay.NIGHT -> stringResource(R.string.time_night)
}

@Composable
fun TrumanTerrain.localizedLabel(): String = when (this) {
    TrumanTerrain.URBAN_STREET -> stringResource(R.string.terrain_urban)
    TrumanTerrain.CANAL_TOWN -> stringResource(R.string.terrain_canal)
    TrumanTerrain.SUBWAY_PLATFORM -> stringResource(R.string.terrain_subway)
    TrumanTerrain.ROOFTOP -> stringResource(R.string.terrain_rooftop)
}

@Composable
fun localizedReasoningEffort(effort: String): String = when (effort) {
    "Off" -> stringResource(R.string.effort_off)
    "Low" -> stringResource(R.string.effort_low)
    "Medium" -> stringResource(R.string.effort_medium)
    "High" -> stringResource(R.string.effort_high)
    else -> effort
}

@Composable
fun nodeAccentColor(type: NodeType): Color = when (type) {
    NodeType.TEXT -> MaterialTheme.colorScheme.primary
    NodeType.IMAGE -> CyanAccent
    NodeType.VIDEO -> VioletAccent
    NodeType.AUDIO -> EmeraldSuccess
    NodeType.FRAME_ANALYSIS -> AmberWarning
}

@Composable
fun ToonflowBrandMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onPrimary
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            brush = Brush.linearGradient(listOf(primary, secondary)),
            cornerRadius = CornerRadius(w * 0.28f, h * 0.28f),
            size = Size(w, h)
        )
        val filmPath = Path().apply {
            moveTo(w * 0.28f, h * 0.30f)
            lineTo(w * 0.72f, h * 0.30f)
            moveTo(w * 0.50f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.74f)
        }
        drawPath(
            path = filmPath,
            color = onSurface,
            style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = onSurface,
            radius = w * 0.075f,
            center = Offset(w * 0.72f, h * 0.68f)
        )
    }
}

@Composable
fun FirebaseAiNoticeBanner(
    isLiveConnected: Boolean,
    modifier: Modifier = Modifier
) {
    if (isLiveConnected) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.ai_firebase_notice),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun NodeStatusChip(status: NodeStatus, modifier: Modifier = Modifier) {
    val dotColor = when (status) {
        NodeStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
        NodeStatus.RUNNING -> MaterialTheme.colorScheme.primary
        NodeStatus.COMPLETED -> EmeraldSuccess
        NodeStatus.FAILED -> MaterialTheme.colorScheme.error
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = dotColor.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = status.localizedLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = dotColor
            )
        }
    }
}

@Composable
fun ModelPillButton(
    selectedModelId: String,
    reasoningEffort: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    models: List<ModelOption> = StudioCatalog.defaultModels
) {
    val model = models.find { it.id == selectedModelId }
        ?: models.firstOrNull()
        ?: StudioCatalog.defaultModels.first()
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("model_selector_button"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Psychology,
                contentDescription = stringResource(R.string.model_select_cd),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${model.label} · ${localizedReasoningEffort(reasoningEffort)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelSelectorSheet(
    selectedModelId: String,
    reasoningEffort: String,
    onSelectModel: (String) -> Unit,
    onSelectEffort: (String) -> Unit,
    onDismiss: () -> Unit,
    models: List<ModelOption> = StudioCatalog.defaultModels
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.model_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            models.forEach { option: ModelOption ->
                val active = option.id == selectedModelId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectModel(option.id) }
                        .testTag("model_option_${option.id}"),
                    shape = MaterialTheme.shapes.medium,
                    color = if (active) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        1.dp,
                        if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${option.providerLabel} · ${option.contextWindow}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (active) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = stringResource(R.string.model_selected_cd),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = stringResource(R.string.model_reasoning_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Off", "Low", "Medium", "High").forEach { level ->
                    val selected = reasoningEffort == level
                    Surface(
                        onClick = { onSelectEffort(level) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reasoning_${level.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = localizedReasoningEffort(level),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun EmptyStudioView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToonflowBrandMark(size = 40.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun drawableResByName(name: String): Int = when (name) {
    "img_explore_cyber_alley" -> R.drawable.img_explore_cyber_alley
    "img_explore_jiangnan_town" -> R.drawable.img_explore_jiangnan_town
    else -> R.drawable.img_explore_rooftop_sunset
}

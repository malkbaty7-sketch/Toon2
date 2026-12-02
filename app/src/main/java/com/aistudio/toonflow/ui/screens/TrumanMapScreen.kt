package com.aistudio.toonflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.local.TrumanSceneEntity
import com.aistudio.toonflow.data.local.TrumanShotEntity
import com.aistudio.toonflow.data.model.AspectRatioOption
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather
import com.aistudio.toonflow.ui.components.localizedLabel
import kotlin.math.roundToInt

@Composable
fun TrumanMapScreen(
    scenes: List<TrumanSceneEntity>,
    shots: List<TrumanShotEntity>,
    onCreateScene: (
        prompt: String,
        aspectRatio: String,
        durationSec: Int,
        weather: TrumanWeather,
        timeOfDay: TrumanTimeOfDay,
        terrain: TrumanTerrain
    ) -> Unit,
    onUpdateSceneEnvironment: (TrumanSceneEntity) -> Unit,
    onUpdateShot: (TrumanShotEntity) -> Unit,
    onDeleteScene: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSceneId by remember(scenes) { mutableStateOf(scenes.firstOrNull()?.id) }
    val activeScene = scenes.find { it.id == activeSceneId } ?: scenes.firstOrNull()
    val sceneShots = remember(activeScene?.id, shots) {
        shots.filter { it.sceneId == activeScene?.id }.sortedBy { it.orderIndex }
    }
    var activeShotIdx by remember(activeScene?.id) { mutableIntStateOf(3.coerceAtMost((sceneShots.size - 1).coerceAtLeast(0))) }
    val activeShot = sceneShots.getOrNull(activeShotIdx)

    var prompt by remember { mutableStateOf("") }
    var aspectRatio by remember { mutableStateOf(AspectRatioOption.RATIO_16_9.value) }
    var durationSec by remember { mutableIntStateOf(8) }
    val suggestions = stringArrayResource(R.array.truman_suggestions).toList()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1080.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.truman_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.truman_subtitle),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.truman_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (activeScene != null && activeShot != null) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(MaterialTheme.shapes.large)
                            ) {
                                TrumanMapStageRenderer(
                                    targetX = activeShot.targetX,
                                    targetY = activeShot.targetY,
                                    targetZ = activeShot.targetZ,
                                    distance = activeShot.distance,
                                    elevation = activeShot.elevation,
                                    azimuth = activeShot.azimuth,
                                    focal = activeShot.focal,
                                    showRig = activeShot.hasRig,
                                    weather = activeScene.weather,
                                    timeOfDay = activeScene.timeOfDay,
                                    terrain = activeScene.terrain
                                )

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    shape = MaterialTheme.shapes.small,
                                    color = Color.Black.copy(alpha = 0.55f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.error)
                                        )
                                        Text(
                                            text = "REC · 00:00:12:08",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp),
                                    shape = MaterialTheme.shapes.small,
                                    color = Color.Black.copy(alpha = 0.55f)
                                ) {
                                    Text(
                                        text = "${(activeShotIdx + 1).toString().padStart(2, '0')}  ${activeShot.name} · ${activeScene.aspectRatio}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                itemsIndexed(sceneShots, key = { _, s -> s.id }) { index, shot ->
                                    val isCurrent = index == activeShotIdx
                                    Surface(
                                        onClick = { activeShotIdx = index },
                                        modifier = Modifier
                                            .width(if (isCurrent) 148.dp else 120.dp)
                                            .aspectRatio(16f / 9f)
                                            .testTag("truman_shot_${shot.name.lowercase()}"),
                                        shape = MaterialTheme.shapes.medium,
                                        border = BorderStroke(
                                            width = if (isCurrent) 2.dp else 1.dp,
                                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            TrumanMapStageRenderer(
                                                targetX = shot.targetX,
                                                targetY = shot.targetY,
                                                targetZ = shot.targetZ,
                                                distance = shot.distance,
                                                elevation = shot.elevation,
                                                azimuth = shot.azimuth,
                                                focal = shot.focal,
                                                showRig = shot.hasRig,
                                                weather = activeScene.weather,
                                                timeOfDay = activeScene.timeOfDay,
                                                terrain = activeScene.terrain
                                            )
                                            Surface(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(4.dp),
                                                shape = MaterialTheme.shapes.extraSmall,
                                                color = Color.Black.copy(alpha = 0.55f)
                                            ) {
                                                Text(
                                                    text = "${(index + 1).toString().padStart(2, '0')} ${shot.name}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.truman_camera_orbit_format, activeShot.name),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.truman_azimuth_format, activeShot.azimuth.roundToInt()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Slider(
                                            value = activeShot.azimuth,
                                            onValueChange = { onUpdateShot(activeShot.copy(azimuth = it)) },
                                            valueRange = -180f..180f
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.truman_elevation_format, activeShot.elevation.roundToInt()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Slider(
                                            value = activeShot.elevation,
                                            onValueChange = { onUpdateShot(activeShot.copy(elevation = it)) },
                                            valueRange = -30f..85f
                                        )
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(TrumanWeather.entries) { w ->
                                    FilterChip(
                                        selected = activeScene.weather == w,
                                        onClick = { onUpdateSceneEnvironment(activeScene.copy(weather = w)) },
                                        label = { Text(w.localizedLabel()) }
                                    )
                                }
                                items(TrumanTimeOfDay.entries) { t ->
                                    FilterChip(
                                        selected = activeScene.timeOfDay == t,
                                        onClick = { onUpdateSceneEnvironment(activeScene.copy(timeOfDay = t)) },
                                        label = { Text(t.localizedLabel()) }
                                    )
                                }
                                items(TrumanTerrain.entries) { terr ->
                                    FilterChip(
                                        selected = activeScene.terrain == terr,
                                        onClick = { onUpdateSceneEnvironment(activeScene.copy(terrain = terr)) },
                                        label = { Text(terr.localizedLabel()) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("truman_prompt_input"),
                            minLines = 2,
                            maxLines = 4,
                            placeholder = { Text(stringResource(R.string.truman_prompt_hint)) }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(AspectRatioOption.entries) { ratio ->
                                    FilterChip(
                                        selected = aspectRatio == ratio.value,
                                        onClick = { aspectRatio = ratio.value },
                                        label = { Text(ratio.value) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onCreateScene(
                                        prompt,
                                        aspectRatio,
                                        durationSec,
                                        activeScene?.weather ?: TrumanWeather.RAIN,
                                        activeScene?.timeOfDay ?: TrumanTimeOfDay.NIGHT,
                                        activeScene?.terrain ?: TrumanTerrain.URBAN_STREET
                                    )
                                    prompt = ""
                                },
                                modifier = Modifier.testTag("truman_generate_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(" ${stringResource(R.string.truman_build_stage)}")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(suggestions, key = { it }) { suggestion ->
                                Surface(
                                    onClick = { prompt = suggestion },
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = suggestion,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 260.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.truman_saved_stages),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(scenes, key = { it.id }) { scene ->
                val isSelected = scene.id == activeScene?.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .clickable { activeSceneId = scene.id }
                        .testTag("truman_scene_${scene.id}"),
                    shape = MaterialTheme.shapes.large,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Videocam,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = scene.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${scene.terrain.localizedLabel()} · ${scene.weather.localizedLabel()} · ${scene.timeOfDay.localizedLabel()} · ${scene.aspectRatio}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (scenes.size > 1) {
                            IconButton(onClick = { onDeleteScene(scene.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.truman_delete_cd),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

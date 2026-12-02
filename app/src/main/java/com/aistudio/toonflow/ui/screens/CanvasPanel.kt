package com.aistudio.toonflow.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.local.CanvasEdgeEntity
import com.aistudio.toonflow.data.local.CanvasNodeEntity
import com.aistudio.toonflow.data.model.NodeStatus
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.ui.components.NodeStatusChip
import com.aistudio.toonflow.ui.components.localizedLabel
import com.aistudio.toonflow.ui.components.nodeAccentColor
import kotlin.math.roundToInt

@Composable
fun CanvasPanel(
    nodes: List<CanvasNodeEntity>,
    edges: List<CanvasEdgeEntity>,
    selectedNodeId: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    edgeAnimationEnabled: Boolean,
    onSelectNode: (String?) -> Unit,
    onAddNode: (NodeType) -> Unit,
    onMoveNode: (CanvasNodeEntity, Float, Float) -> Unit,
    onUpdateNodeContent: (CanvasNodeEntity, String, String) -> Unit,
    onRunNode: (CanvasNodeEntity) -> Unit,
    onConnectNodes: (String, String) -> Unit,
    onDeleteNode: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var showAddMenu by remember { mutableStateOf(false) }
    var linkingFromId by remember { mutableStateOf<String?>(null) }
    var editingNode by remember { mutableStateOf<CanvasNodeEntity?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editContent by remember { mutableStateOf("") }

    val density = LocalDensity.current
    val transition = rememberInfiniteTransition(label = "edge_flow")
    val dashPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dash_phase"
    )

    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val edgeColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.surfaceContainerLowest

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        zoom = (zoom * zoomChange).coerceIn(0.6f, 1.6f)
                        panX += pan.x
                        panY += pan.y
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 36.dp.toPx() * zoom
                val offsetX = ((panX % step) + step) % step
                val offsetY = ((panY % step) + step) % step
                var x = offsetX
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = offsetY
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }

                val nodeMap = nodes.associateBy { it.id }
                edges.forEach { edge ->
                    val src = nodeMap[edge.sourceNodeId] ?: return@forEach
                    val dst = nodeMap[edge.targetNodeId] ?: return@forEach
                    val sx = with(density) { (src.posX + src.widthDp).dp.toPx() } * zoom + panX
                    val sy = with(density) { (src.posY + src.heightDp / 2f).dp.toPx() } * zoom + panY
                    val tx = with(density) { dst.posX.dp.toPx() } * zoom + panX
                    val ty = with(density) { (dst.posY + dst.heightDp / 2f).dp.toPx() } * zoom + panY
                    val ctrl = ((tx - sx).coerceAtLeast(60f)) * 0.5f
                    val path = Path().apply {
                        moveTo(sx, sy)
                        cubicTo(sx + ctrl, sy, tx - ctrl, ty, tx, ty)
                    }
                    drawPath(
                        path = path,
                        color = edgeColor.copy(alpha = 0.78f),
                        style = Stroke(
                            width = 2.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = if (edgeAnimationEnabled) {
                                PathEffect.dashPathEffect(floatArrayOf(12f, 8f), dashPhase)
                            } else {
                                null
                            }
                        )
                    )
                }
            }

            nodes.forEach { node ->
                val xPx = with(density) { node.posX.dp.toPx() } * zoom + panX
                val yPx = with(density) { node.posY.dp.toPx() } * zoom + panY
                val isSelected = node.id == selectedNodeId
                val isLinkSource = node.id == linkingFromId
                val accent = nodeAccentColor(node.type)

                Surface(
                    onClick = {
                        val activeLinkSource = linkingFromId
                        if (activeLinkSource != null && activeLinkSource != node.id) {
                            onConnectNodes(activeLinkSource, node.id)
                            linkingFromId = null
                        } else {
                            onSelectNode(node.id)
                        }
                    },
                    modifier = Modifier
                        .absoluteOffset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                        .width((node.widthDp * zoom).dp)
                        .pointerInput(node.id, zoom) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val dxDp = with(density) { (dragAmount.x / zoom).toDp().value }
                                val dyDp = with(density) { (dragAmount.y / zoom).toDp().value }
                                onMoveNode(node, dxDp, dyDp)
                            }
                        }
                        .testTag("canvas_node_${node.id}"),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = if (isSelected) 6.dp else 2.dp,
                    border = BorderStroke(
                        width = if (isSelected || isLinkSource) 2.dp else 1.dp,
                        color = when {
                            isLinkSource -> MaterialTheme.colorScheme.secondary
                            isSelected -> accent
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = node.type.localizedLabel(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    maxLines = 1
                                )
                            }
                            NodeStatusChip(status = node.status)
                        }

                        Text(
                            text = node.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = node.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (node.status == NodeStatus.RUNNING) {
                            LinearProgressIndicator(
                                progress = { node.progress },
                                modifier = Modifier.fillMaxWidth().height(3.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    editTitle = node.title
                                    editContent = node.content
                                    editingNode = node
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.canvas_edit_cd),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    linkingFromId = if (linkingFromId == node.id) null else node.id
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Link,
                                    contentDescription = stringResource(R.string.canvas_connect_cd),
                                    tint = if (isLinkSource) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { onRunNode(node) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("run_node_${node.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = stringResource(R.string.canvas_run_cd),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteNode(node.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.canvas_delete_cd),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (linkingFromId != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.canvas_link_prompt),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    TextButton(onClick = { linkingFromId = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(14.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box {
                    Button(
                        onClick = { showAddMenu = true },
                        modifier = Modifier.testTag("canvas_add_node_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" ${stringResource(R.string.canvas_add_node)}", style = MaterialTheme.typography.labelLarge)
                    }
                    DropdownMenu(
                        expanded = showAddMenu,
                        onDismissRequest = { showAddMenu = false }
                    ) {
                        NodeType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.localizedLabel()) },
                                onClick = {
                                    showAddMenu = false
                                    onAddNode(type)
                                }
                            )
                        }
                    }
                }

                FilledTonalIconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier.testTag("canvas_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = stringResource(R.string.canvas_undo_cd))
                }

                FilledTonalIconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier.testTag("canvas_redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = stringResource(R.string.canvas_redo_cd))
                }

                FilledTonalIconButton(
                    onClick = {
                        panX = 0f
                        panY = 0f
                        zoom = 1f
                    },
                    modifier = Modifier.testTag("canvas_reset_view_button")
                ) {
                    Icon(Icons.Outlined.CenterFocusStrong, contentDescription = stringResource(R.string.canvas_reset_cd))
                }

                Text(
                    text = "${(zoom * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }
    }

    editingNode?.let { node ->
        AlertDialog(
            onDismissRequest = { editingNode = null },
            title = { Text(stringResource(R.string.canvas_edit_node_format, node.type.localizedLabel())) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text(stringResource(R.string.canvas_node_title_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editContent,
                        onValueChange = { editContent = it },
                        label = { Text(stringResource(R.string.canvas_node_content_label)) },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateNodeContent(node, editTitle, editContent)
                        editingNode = null
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNode = null }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

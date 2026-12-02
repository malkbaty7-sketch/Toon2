package com.aistudio.toonflow.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.local.AgentMessageEntity
import com.aistudio.toonflow.data.local.CanvasEdgeEntity
import com.aistudio.toonflow.data.local.CanvasNodeEntity
import com.aistudio.toonflow.data.local.ProjectEntity
import com.aistudio.toonflow.data.local.ScriptDocumentEntity
import com.aistudio.toonflow.data.model.NodeType
import com.aistudio.toonflow.data.model.StudioSettingsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(
    project: ProjectEntity?,
    nodes: List<CanvasNodeEntity>,
    edges: List<CanvasEdgeEntity>,
    documents: List<ScriptDocumentEntity>,
    messages: List<AgentMessageEntity>,
    selectedNodeId: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    agentBusy: Boolean,
    isLiveAiConnected: Boolean,
    settings: StudioSettingsState,
    isExpandedWidth: Boolean,
    onBack: () -> Unit,
    onSelectNode: (String?) -> Unit,
    onAddNode: (NodeType) -> Unit,
    onMoveNode: (CanvasNodeEntity, Float, Float) -> Unit,
    onUpdateNodeContent: (CanvasNodeEntity, String, String) -> Unit,
    onRunNode: (CanvasNodeEntity) -> Unit,
    onConnectNodes: (String, String) -> Unit,
    onDeleteNode: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveDocument: (String?, String, String, String) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onSendAgentPrompt: (String, List<String>) -> Unit,
    onClearAgentHistory: () -> Unit,
    onSelectModel: (String) -> Unit,
    onSelectEffort: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var showAgentSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = project?.name ?: stringResource(R.string.workspace_title_default),
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.workspace_stats_format, nodes.size, documents.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("workspace_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.workspace_back_cd)
                            )
                        }
                    },
                    actions = {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            SegmentedButton(
                                selected = activeTab == 0,
                                onClick = { activeTab = 0 },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("workspace_tab_canvas")
                            ) {
                                Text(stringResource(R.string.workspace_tab_canvas))
                            }
                            SegmentedButton(
                                selected = activeTab == 1,
                                onClick = { activeTab = 1 },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("workspace_tab_documents")
                            ) {
                                Text(stringResource(R.string.workspace_tab_document))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        floatingActionButton = {
            if (!isExpandedWidth) {
                ExtendedFloatingActionButton(
                    onClick = { showAgentSheet = true },
                    icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                    text = { Text(stringResource(R.string.workspace_agent_fab)) },
                    modifier = Modifier
                        .padding(bottom = if (activeTab == 0) 68.dp else 0.dp)
                        .testTag("workspace_open_agent_button")
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (activeTab == 0) {
                    CanvasPanel(
                        nodes = nodes,
                        edges = edges,
                        selectedNodeId = selectedNodeId,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        edgeAnimationEnabled = settings.canvasEdgeAnimation,
                        onSelectNode = onSelectNode,
                        onAddNode = onAddNode,
                        onMoveNode = onMoveNode,
                        onUpdateNodeContent = onUpdateNodeContent,
                        onRunNode = onRunNode,
                        onConnectNodes = onConnectNodes,
                        onDeleteNode = onDeleteNode,
                        onUndo = onUndo,
                        onRedo = onRedo
                    )
                } else {
                    DocumentPanel(
                        documents = documents,
                        onSaveDocument = onSaveDocument,
                        onDeleteDocument = onDeleteDocument
                    )
                }
            }

            if (isExpandedWidth) {
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Surface(
                    modifier = Modifier.width(360.dp).fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    AgentPanelContent(
                        messages = messages,
                        nodes = nodes,
                        documents = documents,
                        settings = settings,
                        isBusy = agentBusy,
                        isLiveAiConnected = isLiveAiConnected,
                        onSendPrompt = onSendAgentPrompt,
                        onClearHistory = onClearAgentHistory,
                        onSelectModel = onSelectModel,
                        onSelectEffort = onSelectEffort
                    )
                }
            }
        }
    }

    if (showAgentSheet && !isExpandedWidth) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAgentSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Box(modifier = Modifier.fillMaxHeight(0.84f)) {
                AgentPanelContent(
                    messages = messages,
                    nodes = nodes,
                    documents = documents,
                    settings = settings,
                    isBusy = agentBusy,
                    isLiveAiConnected = isLiveAiConnected,
                    onSendPrompt = onSendAgentPrompt,
                    onClearHistory = onClearAgentHistory,
                    onSelectModel = onSelectModel,
                    onSelectEffort = onSelectEffort
                )
            }
        }
    }
}

package com.aistudio.toonflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.local.AgentMessageEntity
import com.aistudio.toonflow.data.local.CanvasNodeEntity
import com.aistudio.toonflow.data.local.ScriptDocumentEntity
import com.aistudio.toonflow.data.model.AgentRole
import com.aistudio.toonflow.data.model.ModelOption
import com.aistudio.toonflow.data.model.StudioCatalog
import com.aistudio.toonflow.data.model.StudioSettingsState
import com.aistudio.toonflow.ui.components.FirebaseAiNoticeBanner
import com.aistudio.toonflow.ui.components.ModelPillButton
import com.aistudio.toonflow.ui.components.ModelSelectorSheet

@Composable
fun AgentPanelContent(
    messages: List<AgentMessageEntity>,
    nodes: List<CanvasNodeEntity>,
    documents: List<ScriptDocumentEntity>,
    settings: StudioSettingsState,
    isBusy: Boolean,
    isLiveAiConnected: Boolean,
    onSendPrompt: (String, List<String>) -> Unit,
    onClearHistory: () -> Unit,
    onSelectModel: (String) -> Unit,
    onSelectEffort: (String) -> Unit,
    models: List<ModelOption> = StudioCatalog.defaultModels,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var showModelSheet by remember { mutableStateOf(false) }
    val selectedMentions = remember { mutableStateListOf<String>() }

    val availableMentions = remember(nodes, documents) {
        nodes.map { "@${it.title}" } + documents.map { "@${it.title}" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.agent_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onClearHistory,
                modifier = Modifier.testTag("agent_clear_button")
            ) {
                Icon(Icons.Outlined.DeleteSweep, contentDescription = stringResource(R.string.agent_clear_cd))
            }
        }

        FirebaseAiNoticeBanner(isLiveConnected = isLiveAiConnected)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == AgentRole.USER
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = if (isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isUser) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (msg.mentionsSummary.isNotBlank()) {
                                Text(
                                    text = msg.mentionsSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = msg.modelLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isBusy) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(
                            text = stringResource(R.string.agent_thinking),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (availableMentions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(availableMentions, key = { it }) { mention ->
                    val active = mention in selectedMentions
                    FilterChip(
                        selected = active,
                        onClick = {
                            if (active) selectedMentions.remove(mention) else selectedMentions.add(mention)
                        },
                        label = { Text(mention, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ModelPillButton(
                selectedModelId = settings.selectedModelId,
                reasoningEffort = settings.reasoningEffort,
                onClick = { showModelSheet = true }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("agent_prompt_input"),
                placeholder = { Text(stringResource(R.string.agent_input_hint)) },
                maxLines = 4
            )
            IconButton(
                onClick = {
                    val promptText = input.trim()
                    if (promptText.isNotEmpty()) {
                        onSendPrompt(promptText, selectedMentions.toList())
                        input = ""
                    }
                },
                enabled = !isBusy && input.isNotBlank(),
                modifier = Modifier.testTag("agent_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Send,
                    contentDescription = stringResource(R.string.agent_send_cd),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (showModelSheet) {
        ModelSelectorSheet(
            selectedModelId = settings.selectedModelId,
            reasoningEffort = settings.reasoningEffort,
            onSelectModel = onSelectModel,
            onSelectEffort = onSelectEffort,
            onDismiss = { showModelSheet = false }
        )
    }
}

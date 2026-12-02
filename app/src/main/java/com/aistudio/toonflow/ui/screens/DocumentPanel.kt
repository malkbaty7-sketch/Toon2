package com.aistudio.toonflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.local.ScriptDocumentEntity
import com.aistudio.toonflow.ui.components.EmptyStudioView

@Composable
fun DocumentPanel(
    documents: List<ScriptDocumentEntity>,
    onSaveDocument: (docId: String?, title: String, folder: String, content: String) -> Unit,
    onDeleteDocument: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDocId by remember(documents) { mutableStateOf(documents.firstOrNull()?.id) }
    val activeDoc = documents.find { it.id == selectedDocId }

    var title by remember(activeDoc?.id) { mutableStateOf(activeDoc?.title ?: "") }
    var folder by remember(activeDoc?.id) { mutableStateOf(activeDoc?.folderName ?: "scripts") }
    var content by remember(activeDoc?.id) { mutableStateOf(activeDoc?.content ?: "") }

    LaunchedEffect(activeDoc?.id) {
        if (activeDoc != null) {
            title = activeDoc.title
            folder = activeDoc.folderName
            content = activeDoc.content
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.docs_header),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            FilledTonalButton(
                onClick = {
                    selectedDocId = null
                    title = "New Script Chapter"
                    folder = "scripts"
                    content = "# Scene Outline\n\nDescribe camera cuts, setting, and dialogue."
                    onSaveDocument(null, title, folder, content)
                },
                modifier = Modifier.testTag("doc_new_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" ${stringResource(R.string.docs_new_button)}")
            }
        }

        if (documents.isEmpty()) {
            EmptyStudioView(
                title = stringResource(R.string.docs_empty_title),
                subtitle = stringResource(R.string.docs_empty_subtitle)
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(documents, key = { it.id }) { doc ->
                    val selected = doc.id == activeDoc?.id
                    Surface(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { selectedDocId = doc.id }
                            .testTag("doc_chip_${doc.id}"),
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = doc.title,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (activeDoc != null) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text(stringResource(R.string.docs_title_label)) },
                                singleLine = true,
                                modifier = Modifier.weight(2f)
                            )
                            OutlinedTextField(
                                value = folder,
                                onValueChange = { folder = it },
                                label = { Text(stringResource(R.string.docs_folder_label)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text(stringResource(R.string.docs_content_label)) },
                            minLines = 12,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doc_content_editor")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onDeleteDocument(activeDoc.id) },
                        modifier = Modifier.testTag("doc_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.docs_delete_cd),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = { onSaveDocument(activeDoc.id, title, folder, content) },
                        modifier = Modifier.testTag("doc_save_button")
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" ${stringResource(R.string.docs_save_button)}")
                    }
                }
            }
        }
    }
}

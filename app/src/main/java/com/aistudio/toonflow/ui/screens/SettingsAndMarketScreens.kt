package com.aistudio.toonflow.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.toonflow.R
import com.aistudio.toonflow.data.model.AppLanguage
import com.aistudio.toonflow.data.model.StudioCatalog
import com.aistudio.toonflow.data.model.StudioSettingsState
import com.aistudio.toonflow.data.model.ThemeMode
import com.aistudio.toonflow.ui.components.ToonflowBrandMark
import com.aistudio.toonflow.ui.components.localizedLabel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: StudioSettingsState,
    onBack: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onAccentColor: (Long) -> Unit,
    onFontScale: (Int) -> Unit,
    onCornerRadius: (Int) -> Unit,
    onEdgeAnimation: (Boolean) -> Unit,
    onAgentNotifications: (Boolean) -> Unit,
    onLocalMemoryEnabled: (Boolean) -> Unit,
    onSaveInstructions: (String) -> Unit,
    onSaveMemory: (String) -> Unit,
    onClearMemory: () -> Unit,
    onToggleProvider: (String) -> Unit,
    onSaveServerConnection: (String, String) -> Unit = { _, _ -> },
    onSaveDirectProvider: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    directTestStatus: String? = null,
    onTestDirectProvider: (String, String, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var instructionsDraft by remember(settings.studioInstructions) { mutableStateOf(settings.studioInstructions) }
    var memoryDraft by remember(settings.localMemory) { mutableStateOf(settings.localMemory) }
    var serverUrlDraft by remember(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var apiTokenDraft by remember(settings.apiToken) { mutableStateOf(settings.apiToken) }
    var directProviderIdDraft by remember(settings.directProviderId) { mutableStateOf(settings.directProviderId) }
    var directBaseUrlDraft by remember(settings.directProviderBaseUrl) { mutableStateOf(settings.directProviderBaseUrl) }
    var directApiKeyDraft by remember(settings.directProviderApiKey) { mutableStateOf(settings.directProviderApiKey) }
    var directModelDraft by remember(settings.directProviderModel) { mutableStateOf(settings.directProviderModel) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.action_settings)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SettingsSectionCard(title = stringResource(R.string.settings_section_appearance)) {
                        Text(
                            text = stringResource(R.string.settings_language_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { language ->
                                FilterChip(
                                    selected = settings.appLanguage == language,
                                    onClick = { onLanguageSelected(language) },
                                    label = { Text(language.localizedLabel()) },
                                    modifier = Modifier.testTag("app_language_${language.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_color_mode),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { onThemeMode(mode) },
                                    label = { Text(mode.localizedLabel()) },
                                    modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_accent_color),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(StudioCatalog.accentColorPresets, key = { it.first }) { (label, hex) ->
                                val selected = settings.primaryColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape
                                        )
                                        .clickable { onAccentColor(hex) }
                                        .testTag("accent_${label.lowercase().replace(' ', '_')}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = label,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_font_scale_format, settings.fontScalePercent),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = settings.fontScalePercent.toFloat(),
                            onValueChange = { onFontScale(it.roundToInt()) },
                            valueRange = 85f..125f
                        )

                        Text(
                            text = stringResource(R.string.settings_corner_radius_format, settings.cornerRadiusDp),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = settings.cornerRadiusDp.toFloat(),
                            onValueChange = { onCornerRadius(it.roundToInt()) },
                            valueRange = 0f..16f
                        )
                    }
                }

                item {
                    SettingsSectionCard(title = stringResource(R.string.settings_section_canvas)) {
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_edge_anim_title),
                            subtitle = stringResource(R.string.settings_edge_anim_sub),
                            checked = settings.canvasEdgeAnimation,
                            onCheckedChange = onEdgeAnimation
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_agent_notif_title),
                            subtitle = stringResource(R.string.settings_agent_notif_sub),
                            checked = settings.agentNotifications,
                            onCheckedChange = onAgentNotifications
                        )
                    }
                }

                item {
                    SettingsSectionCard(title = stringResource(R.string.settings_section_personalization)) {
                        OutlinedTextField(
                            value = instructionsDraft,
                            onValueChange = { instructionsDraft = it },
                            label = { Text(stringResource(R.string.settings_instructions_label)) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(onClick = { onSaveInstructions(instructionsDraft) }) {
                                Text(stringResource(R.string.settings_save_instructions))
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_enable_memory_title),
                            subtitle = stringResource(R.string.settings_enable_memory_sub),
                            checked = settings.localMemoryEnabled,
                            onCheckedChange = onLocalMemoryEnabled
                        )

                        OutlinedTextField(
                            value = memoryDraft,
                            onValueChange = { memoryDraft = it },
                            label = { Text(stringResource(R.string.settings_memory_label)) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            OutlinedButton(onClick = onClearMemory) {
                                Text(stringResource(R.string.settings_clear_memory))
                            }
                            Button(onClick = { onSaveMemory(memoryDraft) }) {
                                Text(stringResource(R.string.settings_save_memory))
                            }
                        }
                    }
                }

                item {
                    SettingsSectionCard(title = "Direct AI Provider (No Server Needed)") {
                        Text(
                            text = if (settings.directProviderApiKey.isNotBlank()) {
                                "Active: ${settings.directProviderId.uppercase()} (${settings.directProviderModel})"
                            } else {
                                "Select a provider and enter your API Key to run AI directly from your phone"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StudioCatalog.directProviderPresets.forEach { (id, label, url) ->
                                FilterChip(
                                    selected = directProviderIdDraft == id,
                                    onClick = {
                                        directProviderIdDraft = id
                                        directBaseUrlDraft = url
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = directBaseUrlDraft,
                            onValueChange = { directBaseUrlDraft = it },
                            label = { Text("API Base URL") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = directApiKeyDraft,
                            onValueChange = { directApiKeyDraft = it },
                            label = { Text("API Key") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = directModelDraft,
                            onValueChange = { directModelDraft = it },
                            label = { Text("Model ID (e.g. deepseek-chat, deepseek-reasoner, qwen-max)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            if (directApiKeyDraft.isNotBlank()) {
                                OutlinedButton(onClick = {
                                    directApiKeyDraft = ""
                                    onSaveDirectProvider(directProviderIdDraft, directBaseUrlDraft, "", directModelDraft)
                                }) {
                                    Text("Clear Key")
                                }
                            }
                            Button(onClick = {
                                onSaveDirectProvider(
                                    directProviderIdDraft,
                                    directBaseUrlDraft,
                                    directApiKeyDraft,
                                    directModelDraft
                                )
                            }) {
                                Text("Save Direct AI")
                            }
                        }
                    }
                }

                item {
                    SettingsSectionCard(title = "Toonflow Server API") {
                        Text(
                            text = if (settings.serverUrl.isNotBlank()) "Connected: ${settings.serverUrl}" else "Offline fallback mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = serverUrlDraft,
                            onValueChange = { serverUrlDraft = it },
                            label = { Text("Server URL (e.g. http://10.0.2.2:3000)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = apiTokenDraft,
                            onValueChange = { apiTokenDraft = it },
                            label = { Text("API Token (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            if (serverUrlDraft.isNotBlank()) {
                                OutlinedButton(onClick = {
                                    serverUrlDraft = ""
                                    apiTokenDraft = ""
                                    onSaveServerConnection("", "")
                                }) {
                                    Text("Disconnect")
                                }
                            }
                            Button(onClick = { onSaveServerConnection(serverUrlDraft, apiTokenDraft) }) {
                                Text("Save & Sync Models")
                            }
                        }
                    }
                }

                item {
                    SettingsSectionCard(title = stringResource(R.string.settings_section_providers)) {
                        settings.providers.forEach { provider ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(provider.label, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${provider.protocol} · ${provider.models.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = provider.enabled,
                                    onCheckedChange = { onToggleProvider(provider.id) }
                                )
                            }
                        }
                    }
                }

                item {
                    SettingsSectionCard(title = stringResource(R.string.settings_section_about)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ToonflowBrandMark(size = 44.dp)
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_about_version_format, StudioCatalog.STUDIO_VERSION),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = stringResource(R.string.settings_about_channel_format, StudioCatalog.BUILD_CHANNEL),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = stringResource(
                                R.string.settings_about_links_format,
                                StudioCatalog.REPOSITORY_URL,
                                StudioCatalog.WEBSITE_URL
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginMarketScreen(
    installedPluginIds: Set<String>,
    onBack: () -> Unit,
    onTogglePlugin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.action_plugin_market)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("market_back_button")) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(StudioCatalog.pluginMarketItems, key = { it.id }) { plugin ->
                    val installed = plugin.id in installedPluginIds
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Extension,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = plugin.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${plugin.category} · v${plugin.version} · ${plugin.author}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = plugin.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (installed) {
                                OutlinedButton(
                                    onClick = { onTogglePlugin(plugin.id) },
                                    modifier = Modifier.testTag("plugin_toggle_${plugin.id}")
                                ) {
                                    Text(stringResource(R.string.plugin_enabled))
                                }
                            } else {
                                Button(
                                    onClick = { onTogglePlugin(plugin.id) },
                                    modifier = Modifier.testTag("plugin_toggle_${plugin.id}")
                                ) {
                                    Text(stringResource(R.string.plugin_install))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

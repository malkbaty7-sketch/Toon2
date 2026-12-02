package com.aistudio.toonflow.data.local

import android.content.Context
import com.aistudio.toonflow.data.model.AppLanguage
import com.aistudio.toonflow.data.model.StudioSettingsState
import com.aistudio.toonflow.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("toonflow_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadInitial())
    val settings: StateFlow<StudioSettingsState> = _settings.asStateFlow()

    private fun loadInitial(): StudioSettingsState {
        val default = StudioSettingsState()
        val langName = prefs.getString("app_language", default.appLanguage.name) ?: default.appLanguage.name
        val appLanguage = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(default.appLanguage)
        val themeName = prefs.getString("theme_mode", default.themeMode.name) ?: default.themeMode.name
        val themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(default.themeMode)
        return default.copy(
            appLanguage = appLanguage,
            themeMode = themeMode,
            primaryColorHex = prefs.getLong("primary_color", default.primaryColorHex),
            fontScalePercent = prefs.getInt("font_scale", default.fontScalePercent).coerceIn(85, 125),
            cornerRadiusDp = prefs.getInt("corner_radius", default.cornerRadiusDp).coerceIn(0, 16),
            canvasEdgeAnimation = prefs.getBoolean("canvas_edge_anim", default.canvasEdgeAnimation),
            agentNotifications = prefs.getBoolean("agent_notifications", default.agentNotifications),
            assetFoldersExpanded = prefs.getBoolean("asset_folders_expanded", default.assetFoldersExpanded),
            localMemoryEnabled = prefs.getBoolean("local_memory_enabled", default.localMemoryEnabled),
            studioInstructions = prefs.getString("studio_instructions", default.studioInstructions) ?: default.studioInstructions,
            localMemory = prefs.getString("local_memory", default.localMemory) ?: default.localMemory,
            selectedModelId = prefs.getString("selected_model", default.selectedModelId) ?: default.selectedModelId,
            reasoningEffort = prefs.getString("reasoning_effort", default.reasoningEffort) ?: default.reasoningEffort,
            installedPluginIds = prefs.getStringSet("installed_plugins", default.installedPluginIds) ?: default.installedPluginIds,
            serverUrl = prefs.getString("server_url", default.serverUrl) ?: default.serverUrl,
            apiToken = prefs.getString("api_token", default.apiToken) ?: default.apiToken,
            directProviderId = prefs.getString("direct_provider_id", default.directProviderId) ?: default.directProviderId,
            directProviderBaseUrl = prefs.getString("direct_provider_base_url", default.directProviderBaseUrl) ?: default.directProviderBaseUrl,
            directProviderApiKey = prefs.getString("direct_provider_api_key", default.directProviderApiKey) ?: default.directProviderApiKey,
            directProviderModel = prefs.getString("direct_provider_model", default.directProviderModel) ?: default.directProviderModel
        )
    }

    fun update(commitSync: Boolean = false, transform: (StudioSettingsState) -> StudioSettingsState) {
        _settings.update { current ->
            val next = transform(current)
            val editor = prefs.edit()
                .putString("app_language", next.appLanguage.name)
                .putString("theme_mode", next.themeMode.name)
                .putLong("primary_color", next.primaryColorHex)
                .putInt("font_scale", next.fontScalePercent)
                .putInt("corner_radius", next.cornerRadiusDp)
                .putBoolean("canvas_edge_anim", next.canvasEdgeAnimation)
                .putBoolean("agent_notifications", next.agentNotifications)
                .putBoolean("asset_folders_expanded", next.assetFoldersExpanded)
                .putBoolean("local_memory_enabled", next.localMemoryEnabled)
                .putString("studio_instructions", next.studioInstructions)
                .putString("local_memory", next.localMemory)
                .putString("selected_model", next.selectedModelId)
                .putString("reasoning_effort", next.reasoningEffort)
                .putStringSet("installed_plugins", next.installedPluginIds)
                .putString("server_url", next.serverUrl)
                .putString("api_token", next.apiToken)
                .putString("direct_provider_id", next.directProviderId)
                .putString("direct_provider_base_url", next.directProviderBaseUrl)
                .putString("direct_provider_api_key", next.directProviderApiKey)
                .putString("direct_provider_model", next.directProviderModel)
            if (commitSync) editor.commit() else editor.apply()
            next
        }
    }

    companion object {
        fun readSavedLanguage(context: Context): AppLanguage {
            val prefs = context.getSharedPreferences("toonflow_settings", Context.MODE_PRIVATE)
            val name = prefs.getString("app_language", AppLanguage.SYSTEM.name) ?: AppLanguage.SYSTEM.name
            return runCatching { AppLanguage.valueOf(name) }.getOrDefault(AppLanguage.SYSTEM)
        }
    }
}

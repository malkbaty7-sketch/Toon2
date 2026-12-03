package com.aistudio.toonflow.data.model

import com.aistudio.toonflow.R
import kotlinx.serialization.Serializable

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    ARABIC("ar"),
    ENGLISH("en")
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class NodeType(val label: String, val menuId: String) {
    TEXT("Text Node", "remote-textNode"),
    IMAGE("Image Node", "remote-imageNode"),
    VIDEO("Video Node", "remote-videoNode"),
    AUDIO("Audio Node", "remote-audioNode"),
    FRAME_ANALYSIS("Frame Analysis", "remote-frameAnalysisNode")
}

enum class NodeStatus(val label: String) {
    IDLE("Ready"),
    RUNNING("Running"),
    COMPLETED("Done"),
    FAILED("Error")
}

enum class AssetCategory(val label: String) {
    ALL("All"),
    IMAGE("Images"),
    VIDEO("Videos"),
    AUDIO("Audio"),
    DOCUMENT("Documents")
}

enum class TrumanWeather(val label: String) {
    CLEAR("Clear"),
    RAIN("Rain"),
    FOG("Mist"),
    SNOW("Snow")
}

enum class TrumanTimeOfDay(val label: String) {
    DAWN("Dawn"),
    NOON("Noon"),
    DUSK("Dusk"),
    NIGHT("Night")
}

enum class TrumanTerrain(val label: String) {
    URBAN_STREET("Urban Street"),
    CANAL_TOWN("Canal Town"),
    SUBWAY_PLATFORM("Subway Platform"),
    ROOFTOP("Rooftop")
}

enum class AgentRole {
    USER,
    ASSISTANT
}

enum class AspectRatioOption(val value: String) {
    RATIO_16_9("16:9"),
    RATIO_9_16("9:16"),
    RATIO_1_1("1:1"),
    RATIO_21_9("21:9")
}

@Serializable
data class CanvasSnapshot(
    val nodes: List<CanvasNodeSnapshot>,
    val edges: List<CanvasEdgeSnapshot>
)

@Serializable
data class CanvasNodeSnapshot(
    val id: String,
    val title: String,
    val type: String,
    val content: String,
    val status: String,
    val modelId: String,
    val posX: Float,
    val posY: Float,
    val widthDp: Float,
    val heightDp: Float,
    val durationSec: Int,
    val progress: Float
)

@Serializable
data class CanvasEdgeSnapshot(
    val id: String,
    val sourceNodeId: String,
    val targetNodeId: String,
    val label: String
)

@Serializable
data class ApiEnvelope<T>(
    val code: Int = 200,
    val data: T? = null,
    val message: String = ""
)

@Serializable
data class ModelOption(
    val id: String,
    val label: String,
    val providerLabel: String,
    val contextWindow: String,
    val reasoningLevels: List<String> = listOf("Off", "Low", "Medium", "High")
)

@Serializable
data class CustomProviderConfig(
    val id: String,
    val label: String,
    val protocol: String,
    val apiUrl: String,
    val models: List<String>,
    val enabled: Boolean
)

data class PluginMarketItem(
    val id: String,
    val name: String,
    val category: String,
    val author: String,
    val version: String,
    val description: String,
    val installed: Boolean
)

data class ExploreShowcaseItem(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val summary: String,
    val promptTemplate: String,
    val drawableRes: Int,
    val episodeCount: Int,
    val shotCount: Int,
    val likes: Int
)

data class TrumanPresetShot(
    val name: String,
    val targetX: Float,
    val targetY: Float,
    val targetZ: Float,
    val distance: Float,
    val elevation: Float,
    val azimuth: Float,
    val focal: Float,
    val hasRig: Boolean = false
)

data class StudioSettingsState(
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val primaryColorHex: Long = 0xFF409EFF,
    val fontScalePercent: Int = 100,
    val cornerRadiusDp: Int = 8,
    val canvasEdgeAnimation: Boolean = true,
    val agentNotifications: Boolean = true,
    val assetFoldersExpanded: Boolean = false,
    val localMemoryEnabled: Boolean = true,
    val studioInstructions: String = "Maintain consistent character costumes, rainy neon lighting cues, and concise storyboard shot numbering.",
    val localMemory: String = "Preferred frame rate: 24fps cinematic 16:9.\nPrimary dialogue language: Bilingual EN/ZH storyboard annotations.",
    val selectedModelId: String = "gemini-2.5-flash",
    val reasoningEffort: String = "Medium",
    val installedPluginIds: Set<String> = setOf("plugin-storyboard-pro", "plugin-truman-rig", "plugin-lip-sync"),
    val providers: List<CustomProviderConfig> = StudioCatalog.defaultProviders,
    val serverUrl: String = "",
    val apiToken: String = "",
    val directProviderId: String = "deepseek",
    val directProviderBaseUrl: String = "https://api.deepseek.com/v1",
    val directProviderApiKey: String = "",
    val directProviderModel: String = "deepseek-chat"
)

object StudioCatalog {
    const val REPOSITORY_URL = "https://github.com/HBAI-Ltd/Toonflow-app"
    const val WEBSITE_URL = "https://toonflow.net"
    const val STUDIO_VERSION = "2.4.0"
    const val BUILD_CHANNEL = "android-studio-port"

    val directProviderPresets: List<Triple<String, String, String>> = listOf(
        Triple("weimeta", "WEIMETA AI", "https://api.weimeta.ai/v1"),
        Triple("deepseek", "DeepSeek", "https://api.deepseek.com/v1"),
        Triple("apimart", "APIMart", "https://api.apimart.ai/v1"),
        Triple("ucloud", "优云智算", "https://api.compshare.cn/v1")
    )

    val accentColorPresets: List<Pair<String, Long>> = listOf(
        "Toonflow Blue" to 0xFF409EFF,
        "Cyan Studio" to 0xFF25DCCC,
        "Violet Cine" to 0xFF765BD3,
        "Emerald Cut" to 0xFF10B981,
        "Amber Reel" to 0xFFF59E0B,
        "Crimson Rec" to 0xFFEF4444
    )

    // Matches the 10 rotating placeholder phrases in apps/web/src/pages/home/pages/home/index.vue
    val homePlaceholderPhrases: List<String> = listOf(
        "Describe what you want to create and let inspiration start here…",
        "Turn a story spark into a captivating short animated film…",
        "Design distinctive silhouettes and personalities for your lead characters…",
        "Direct a cinematic sequence along a rain-slicked midnight street…",
        "Break down this narrative passage into a coherent shot-by-shot storyboard…",
        "Generate rich fantasy environments and hero characters for an adventure…",
        "Compose an atmospheric score that fits the rhythm of your scene…",
        "Write warm voiceover narration to carry the emotional arc of the story…",
        "Craft an imaginative visual commercial with dynamic camera transitions…",
        "Start from a single sentence and build your complete creation workflow…"
    )

    // Matches the 3 prompt suggestions in apps/web/src/pages/home/pages/trumanMap/index.vue
    val trumanSuggestions: List<String> = listOf(
        "Two rivals face off in a rain-drenched alley at night while the camera pushes slowly behind them",
        "Subway platform chase sequence with handheld tracking shots weaving through commuters",
        "Sunset farewell on an urban rooftop with a slow 360 orbit pulling back to a wide master shot"
    )

    // Matches the exact 7 camera definitions in apps/web/src/pages/home/pages/trumanMap/index.vue
    val trumanPresetShots: List<TrumanPresetShot> = listOf(
        TrumanPresetShot("TOP", 640f, 820f, 0f, 640f, 84f, 0f, 1.4f, hasRig = true),
        TrumanPresetShot("MEDIUM", 650f, 818f, 10f, 200f, 12f, 30f, 1.5f),
        TrumanPresetShot("CLOSE", 636f, 812f, 15f, 56f, 6f, -35f, 1.7f),
        TrumanPresetShot("WIDE", 620f, 770f, 40f, 1000f, 28f, 30f, 1.5f, hasRig = true),
        TrumanPresetShot("LOW", 700f, 640f, 110f, 330f, -18f, 20f, 1.4f),
        TrumanPresetShot("TRACK", 650f, 820f, 10f, 260f, 8f, 90f, 1.5f),
        TrumanPresetShot("OVER", 631f, 813f, 14f, 85f, 8f, 60f, 1.5f)
    )

    val defaultModels: List<ModelOption> = listOf(
        ModelOption("gemini-2.5-flash", "Gemini 2.5 Flash", "Firebase AI Logic", "1M ctx"),
        ModelOption("gemini-2.5-pro", "Gemini 2.5 Pro", "Firebase AI Logic", "2M ctx"),
        ModelOption("toonflow-director-v2", "Toonflow Director v2", "Studio Pipeline", "256K ctx"),
        ModelOption("toonflow-storyboard-pro", "Storyboard Pro", "Studio Pipeline", "128K ctx")
    )

    val defaultProviders: List<CustomProviderConfig> = listOf(
        CustomProviderConfig(
            id = "Toonflow",
            label = "Toonflow Cloud",
            protocol = "toonflow-channel",
            apiUrl = "https://api.toonflow.net/v1",
            models = listOf("toonflow-director-v2", "toonflow-storyboard-pro"),
            enabled = true
        ),
        CustomProviderConfig(
            id = "deepseek-direct",
            label = "DeepSeek AI",
            protocol = "chat-completions",
            apiUrl = "https://api.deepseek.com/v1",
            models = listOf("deepseek-chat", "deepseek-reasoner"),
            enabled = true
        ),
        CustomProviderConfig(
            id = "qwen-direct",
            label = "Qwen (Alibaba)",
            protocol = "chat-completions",
            apiUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1",
            models = listOf("qwen-max", "qwen-vl-max"),
            enabled = false
        ),
        CustomProviderConfig(
            id = "anthropic-compat",
            label = "Anthropic Compatible",
            protocol = "anthropic-messages",
            apiUrl = "https://api.anthropic.com/v1",
            models = listOf("claude-sonnet-4"),
            enabled = false
        )
    )

    val exploreShowcases: List<ExploreShowcaseItem> = listOf(
        ExploreShowcaseItem(
            id = "explore-cyber-alley",
            title = "Neon Rain · Alley Standoff",
            author = "Kurokawa Lab",
            category = "Sci-Fi Noir",
            summary = "Cyberpunk rain-night animated short featuring multi-angle tracking cuts, wet asphalt reflections, and AI voiceover timing.",
            promptTemplate = "Cyberpunk neon rain alley standoff between detective Lin and android courier, slow dolly push-in, cyan and magenta rim lighting.",
            drawableRes = R.drawable.img_explore_cyber_alley,
            episodeCount = 6,
            shotCount = 28,
            likes = 1420
        ),
        ExploreShowcaseItem(
            id = "explore-jiangnan-town",
            title = "Lanterns of Jiangnan",
            author = "Momo Ink Studio",
            category = "Animated Drama",
            summary = "Poetic misty water-town episode blocking traditional wooden bridges, drifting lanterns, and rhythmic canal boat dialogue.",
            promptTemplate = "Misty twilight Jiangnan canal town with glowing red lanterns reflecting on stone bridges, gentle crane reveal and poetic narration.",
            drawableRes = R.drawable.img_explore_jiangnan_town,
            episodeCount = 12,
            shotCount = 44,
            likes = 986
        ),
        ExploreShowcaseItem(
            id = "explore-rooftop-sunset",
            title = "Golden Hour Farewell",
            author = "Vesper Motion",
            category = "Youth Romance",
            summary = "Warm golden-hour rooftop drama with 360 orbital camera choreography, wind-blown hair keyframes, and synth-piano score.",
            promptTemplate = "Golden hour Tokyo rooftop farewell between two childhood friends, warm amber backlight, orbital track shot rising into panoramic skyline.",
            drawableRes = R.drawable.img_explore_rooftop_sunset,
            episodeCount = 8,
            shotCount = 32,
            likes = 1194
        )
    )

    val pluginMarketItems: List<PluginMarketItem> = listOf(
        PluginMarketItem(
            id = "plugin-storyboard-pro",
            name = "Storyboard Script Splitter",
            category = "Workflow Tool",
            author = "HBAI-Ltd",
            version = "2.4.0",
            description = "Converts novel chapters directly into structured shot lists, character sheets, and linked canvas nodes.",
            installed = true
        ),
        PluginMarketItem(
            id = "plugin-truman-rig",
            name = "TrumanMap Dolly & Crane Rig",
            category = "3D Previs",
            author = "Toonflow Team",
            version = "1.8.2",
            description = "Adds track rail geometry, crane elevation presets, and FOV frustum overlays inside TrumanMap stages.",
            installed = true
        ),
        PluginMarketItem(
            id = "plugin-lip-sync",
            name = "Dialogue Lip-Sync Timing",
            category = "Audio & Voice",
            author = "Studio Extensions",
            version = "1.3.5",
            description = "Aligns Audio Node speech segments to character close-up frames and generates subtitle cue markers.",
            installed = true
        ),
        PluginMarketItem(
            id = "plugin-frame-analyzer",
            name = "Frame-by-Frame Analyzer",
            category = "Node Extension",
            author = "Toonflow Team",
            version = "1.5.0",
            description = "Extracts camera movement, lens focal length, and lighting mood from reference video clips.",
            installed = false
        ),
        PluginMarketItem(
            id = "plugin-subtitle-burn",
            name = "Bilingual SRT & Subtitle Styler",
            category = "Post Production",
            author = "Community",
            version = "1.1.0",
            description = "Exports clean EN/ZH dual-track subtitle files synchronized with timeline playhead cuts.",
            installed = false
        )
    )
}

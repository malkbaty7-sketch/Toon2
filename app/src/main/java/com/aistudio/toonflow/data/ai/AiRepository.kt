package com.aistudio.toonflow.data.ai

import com.aistudio.toonflow.data.model.NodeType
import kotlinx.coroutines.delay

data class AiGenerationResponse(
    val title: String,
    val content: String,
    val isFallbackPreview: Boolean
)

interface AiRepository {
    val isLiveFirebaseConnected: Boolean
    suspend fun runNodeGeneration(
        nodeTitle: String,
        nodeType: NodeType,
        prompt: String,
        modelId: String
    ): AiGenerationResponse

    suspend fun replyToAgent(
        projectTitle: String,
        userPrompt: String,
        mentions: List<String>,
        modelId: String,
        reasoningEffort: String
    ): AiGenerationResponse
}

class StudioAiFallbackRepository : AiRepository {
    override val isLiveFirebaseConnected: Boolean = false

    override suspend fun runNodeGeneration(
        nodeTitle: String,
        nodeType: NodeType,
        prompt: String,
        modelId: String
    ): AiGenerationResponse {
        delay(550)
        val cleanPrompt = prompt.trim().ifBlank { nodeTitle }
        val resultText = when (nodeType) {
            NodeType.TEXT -> "[Studio Preview · $modelId]\nShot Breakdown for \"$cleanPrompt\":\n• Beat 01 (WIDE): Establish atmospheric environment & actor blocking.\n• Beat 02 (MEDIUM): Over-the-shoulder tension exchange.\n• Beat 03 (CLOSE): Lighting shift & key dialogue cue."
            NodeType.IMAGE -> "[Keyframe Prompt · $modelId]\n16:9 cinematic anime still: $cleanPrompt, volumetric rain rim light, clean cel-shaded silhouette, 35mm depth of field."
            NodeType.VIDEO -> "[Motion Render Spec · $modelId]\n5s smooth dolly push-in on \"$cleanPrompt\", 24fps keyframe interpolation, consistent lighting pass."
            NodeType.AUDIO -> "[Audio Cue Sheet · $modelId]\nAmbience bed + dialogue timing markers generated for \"$cleanPrompt\" (48kHz stereo cue)."
            NodeType.FRAME_ANALYSIS -> "[Frame Telemetry · $modelId]\nDetected slow track-in (azimuth +28°, elevation +12°, f/2.0, cool cyan/slate contrast)."
        }
        return AiGenerationResponse(
            title = nodeTitle,
            content = resultText,
            isFallbackPreview = true
        )
    }

    override suspend fun replyToAgent(
        projectTitle: String,
        userPrompt: String,
        mentions: List<String>,
        modelId: String,
        reasoningEffort: String
    ): AiGenerationResponse {
        delay(650)
        val contextTag = if (mentions.isNotEmpty()) "Referenced: ${mentions.joinToString(", ")}\n\n" else ""
        val reply = buildString {
            append(contextTag)
            append("Studio Agent ($modelId · Reasoning $reasoningEffort) prepared a structured production plan for \"$projectTitle\":\n")
            append("1. Story Beat: \"$userPrompt\"\n")
            append("2. Recommended Pipeline: Text Beat Node -> Keyframe Image Node -> 5s Dolly Video Node.\n")
            append("3. Connect Firebase AI Logic when ready for live cloud Gemini generation.")
        }
        return AiGenerationResponse(
            title = "Agent Plan",
            content = reply,
            isFallbackPreview = true
        )
    }
}

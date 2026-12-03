package com.aistudio.toonflow.data.remote

import com.aistudio.toonflow.data.model.ModelOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class RemoteProjectDto(
    val id: String,
    val title: String,
    val summary: String
)

class ToonflowApiClient {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun fetchModels(baseUrl: String, token: String): Result<List<ModelOption>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val raw = request(
                    baseUrl = baseUrl,
                    path = "/ai/models",
                    method = "GET",
                    token = token,
                    body = null
                )
                val root = json.parseToJsonElement(raw).jsonObject
                val code = root["code"]?.jsonPrimitive?.intOrNull ?: 200
                if (code !in 200..299) {
                    val msg = root["message"]?.jsonPrimitive?.contentOrNull ?: "Failed to load models ($code)"
                    error(msg)
                }
                val dataEl = root["data"]
                val items: List<JsonObject> = when (dataEl) {
                    is JsonArray -> dataEl.mapNotNull { it as? JsonObject }
                    is JsonObject -> {
                        val listEl = dataEl["models"] ?: dataEl["list"] ?: dataEl["items"]
                        (listEl as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()
                    }
                    else -> emptyList()
                }
                items.mapNotNull { obj ->
                    val id = obj["id"]?.jsonPrimitive?.contentOrNull
                        ?: obj["model"]?.jsonPrimitive?.contentOrNull
                        ?: return@mapNotNull null
                    val label = obj["label"]?.jsonPrimitive?.contentOrNull
                        ?: obj["name"]?.jsonPrimitive?.contentOrNull
                        ?: id
                    val provider = obj["providerLabel"]?.jsonPrimitive?.contentOrNull
                        ?: obj["provider"]?.jsonPrimitive?.contentOrNull
                        ?: "Toonflow Server"
                    val contextWindow = obj["contextWindow"]?.jsonPrimitive?.contentOrNull
                        ?: obj["context"]?.jsonPrimitive?.contentOrNull
                        ?: "128K"
                    ModelOption(
                        id = id,
                        label = label,
                        providerLabel = provider,
                        contextWindow = contextWindow
                    )
                }
            }
        }

    suspend fun generateText(
        baseUrl: String,
        token: String,
        prompt: String,
        modelId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("prompt", prompt)
                put("model", modelId)
                put("modelId", modelId)
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/ai/generate",
                method = "POST",
                token = token,
                body = payload
            )
            extractContent(raw)
        }
    }

    suspend fun generateMedia(
        baseUrl: String,
        token: String,
        mediaType: String,
        prompt: String,
        modelId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("type", mediaType)
                put("prompt", prompt)
                put("model", modelId)
                put("modelId", modelId)
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/ai/media/generate",
                method = "POST",
                token = token,
                body = payload
            )
            extractContent(raw)
        }
    }

    suspend fun fetchProjects(baseUrl: String, token: String): Result<List<RemoteProjectDto>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val raw = request(
                    baseUrl = baseUrl,
                    path = "/project/list",
                    method = "GET",
                    token = token,
                    body = null
                )
                val root = json.parseToJsonElement(raw).jsonObject
                val code = root["code"]?.jsonPrimitive?.intOrNull ?: 200
                if (code !in 200..299) {
                    val msg = root["message"]?.jsonPrimitive?.contentOrNull ?: "Failed to load projects ($code)"
                    error(msg)
                }
                val dataEl = root["data"]
                val items: List<JsonObject> = when (dataEl) {
                    is JsonArray -> dataEl.mapNotNull { it as? JsonObject }
                    is JsonObject -> {
                        val listEl = dataEl["list"] ?: dataEl["projects"] ?: dataEl["items"]
                        (listEl as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()
                    }
                    else -> emptyList()
                }
                items.mapNotNull { obj ->
                    val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                    val title = obj["name"]?.jsonPrimitive?.contentOrNull
                        ?: obj["title"]?.jsonPrimitive?.contentOrNull
                        ?: "Untitled Project"
                    val summary = obj["intro"]?.jsonPrimitive?.contentOrNull
                        ?: obj["description"]?.jsonPrimitive?.contentOrNull
                        ?: obj["summary"]?.jsonPrimitive?.contentOrNull
                        ?: ""
                    RemoteProjectDto(id = id, title = title, summary = summary)
                }
            }
        }

    suspend fun sendAgentMessage(
        baseUrl: String,
        token: String,
        projectId: String,
        prompt: String,
        modelId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("projectId", projectId)
                put("message", prompt)
                put("prompt", prompt)
                put("model", modelId)
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/agent/message",
                method = "POST",
                token = token,
                body = payload
            )
            extractContent(raw)
        }
    }

    suspend fun generateOpenAiCompatible(
        baseUrl: String,
        apiKey: String,
        model: String,
        prompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("model", model)
                put("messages", buildJsonArray {
                    addJsonObject {
                        put("role", "user")
                        put("content", prompt)
                    }
                })
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/chat/completions",
                method = "POST",
                token = apiKey,
                body = payload
            )
            val root = json.parseToJsonElement(raw).jsonObject
            val choices = root["choices"] as? JsonArray
            val firstChoice = choices?.firstOrNull() as? JsonObject
            val message = firstChoice?.get("message") as? JsonObject
            message?.get("content")?.jsonPrimitive?.contentOrNull
                ?: root["error"]?.toString()
                ?: raw
        }
    }

    suspend fun generateOpenAiCompatibleImage(
        baseUrl: String,
        apiKey: String,
        model: String,
        prompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("model", model)
                put("prompt", prompt)
                put("n", 1)
                put("size", "1024x1024")
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/images/generations",
                method = "POST",
                token = apiKey,
                body = payload
            )
            val root = json.parseToJsonElement(raw).jsonObject
            val data = root["data"] as? JsonArray
            val first = data?.firstOrNull() as? JsonObject
            first?.get("url")?.jsonPrimitive?.contentOrNull
                ?: first?.get("b64_json")?.jsonPrimitive?.contentOrNull?.let { "data:image/png;base64,$it" }
                ?: root["error"]?.toString()
                ?: raw
        }
    }

    suspend fun generateOpenAiCompatibleVideo(
        baseUrl: String,
        apiKey: String,
        model: String,
        prompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("model", model)
                put("prompt", prompt)
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/videos/generations",
                method = "POST",
                token = apiKey,
                body = payload
            )
            val root = json.parseToJsonElement(raw).jsonObject
            val data = root["data"] as? JsonArray
            val first = data?.firstOrNull() as? JsonObject
            first?.get("url")?.jsonPrimitive?.contentOrNull
                ?: root["url"]?.jsonPrimitive?.contentOrNull
                ?: root["task_id"]?.jsonPrimitive?.contentOrNull?.let { "Video Task Submitted: $it" }
                ?: root["id"]?.jsonPrimitive?.contentOrNull?.let { "Video Task Submitted: $it" }
                ?: root["error"]?.toString()
                ?: raw
        }
    }

    suspend fun generateOpenAiCompatibleAudio(
        baseUrl: String,
        apiKey: String,
        model: String,
        prompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildJsonObject {
                put("model", model)
                put("input", prompt)
                put("voice", "alloy")
            }.toString()
            val raw = request(
                baseUrl = baseUrl,
                path = "/audio/speech",
                method = "POST",
                token = apiKey,
                body = payload
            )
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                val root = json.parseToJsonElement(trimmed).jsonObject
                root["url"]?.jsonPrimitive?.contentOrNull
                    ?: root["data"]?.jsonPrimitive?.contentOrNull
                    ?: root["error"]?.toString()
                    ?: trimmed
            } else {
                "Audio synthesized (${raw.length} bytes)"
            }
        }
    }

    private fun extractContent(raw: String): String {
        val root = json.parseToJsonElement(raw).jsonObject
        val code = root["code"]?.jsonPrimitive?.intOrNull ?: 200
        if (code !in 200..299) {
            val msg = root["message"]?.jsonPrimitive?.contentOrNull ?: "Server error ($code)"
            error(msg)
        }
        val data = root["data"]
        return when (data) {
            is JsonPrimitive -> data.contentOrNull ?: raw
            is JsonObject -> {
                data["content"]?.jsonPrimitive?.contentOrNull
                    ?: data["text"]?.jsonPrimitive?.contentOrNull
                    ?: data["url"]?.jsonPrimitive?.contentOrNull
                    ?: data["result"]?.jsonPrimitive?.contentOrNull
                    ?: data.toString()
            }
            else -> root["message"]?.jsonPrimitive?.contentOrNull ?: raw
        }
    }

    private fun request(
        baseUrl: String,
        path: String,
        method: String,
        token: String,
        body: String?
    ): String {
        val cleanBase = baseUrl.trim().trimEnd('/')
        require(cleanBase.isNotEmpty()) { "Server URL is not configured" }
        val url = URL("$cleanBase$path")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 45_000
            setRequestProperty("Accept", "application/json")
            if (token.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${token.trim()}")
            }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (body != null) {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(body)
                    writer.flush()
                }
            }
            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (status !in 200..299) {
                error("HTTP $status: $text")
            }
            return text
        } finally {
            conn.disconnect()
        }
    }
}

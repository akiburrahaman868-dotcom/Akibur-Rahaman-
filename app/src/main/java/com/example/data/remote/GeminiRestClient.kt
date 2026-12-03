package com.example.data.remote

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.BuildConfig
import com.example.model.ChatMessage
import com.example.model.GroundingSource
import com.example.model.MessageSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

sealed interface GeminiResult<out T> {
    data class Success<T>(
        val data: T,
        val citations: List<GroundingSource> = emptyList()
    ) : GeminiResult<T>

    data object MissingApiKey : GeminiResult<Nothing>
    data class Error(val message: String) : GeminiResult<Nothing>
}

data class GeneratedImagePayload(
    val bitmap: Bitmap,
    val base64: String,
    val caption: String
)

data class MusicComposition(
    val title: String,
    val genre: String,
    val bpm: Int,
    val keySignature: String,
    val notesHz: List<Double>,
    val lyrics: String
)

data class StoryboardScene(
    val sceneNumber: Int,
    val title: String,
    val visualDirection: String,
    val narration: String,
    val accentHex: String
)

data class StoryboardPlan(
    val title: String,
    val mood: String,
    val scenes: List<StoryboardScene>
)

data class DiscoveredPlace(
    val name: String,
    val category: String,
    val distanceLabel: String,
    val address: String,
    val summary: String,
    val bearingDeg: Float,
    val latOffset: Double,
    val lngOffset: Double
)

object GeminiRestClient {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(75, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun hasConfiguredKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY.trim()
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY"
    }

    fun mapModelId(displayName: String): String {
        return when {
            displayName.contains("Pro", ignoreCase = true) -> "gemini-2.5-pro"
            displayName.contains("Lite", ignoreCase = true) -> "gemini-2.0-flash-lite"
            displayName.contains("2.0", ignoreCase = true) -> "gemini-2.0-flash"
            else -> "gemini-2.5-flash"
        }
    }

    suspend fun generateChatReply(
        history: List<ChatMessage>,
        userPrompt: String,
        modelDisplayName: String,
        systemPersona: String,
        useSearchGrounding: Boolean
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val modelId = mapModelId(modelDisplayName)
        val contents = JSONArray()

        // Include recent conversation turns for multi-turn memory
        history.takeLast(14).forEach { msg ->
            if (msg.text.isNotBlank()) {
                contents.put(JSONObject().apply {
                    put("role", if (msg.sender == MessageSender.USER) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                })
            }
        }
        // Ensure latest user prompt is included
        if (history.lastOrNull()?.text != userPrompt) {
            contents.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            })
        }

        val bodyJson = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemPersona)))
            })
            put("contents", contents)
            if (useSearchGrounding) {
                put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            }
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("maxOutputTokens", 2048)
            })
        }

        executeGenerateContent(modelId, bodyJson)
    }

    suspend fun analyzeImageWithVision(
        bitmap: Bitmap,
        prompt: String,
        mode: String
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val scaled = scaleBitmapForUpload(bitmap, maxDim = 1024)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        val base64Image = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

        val fullPrompt = "Visual Lens Mode: $mode. $prompt Provide concise, structured analysis with bullet highlights."
        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", fullPrompt))
                    put(JSONObject().put("inline_data", JSONObject().apply {
                        put("mime_type", "image/jpeg")
                        put("data", base64Image)
                    }))
                })
            }))
        }

        executeGenerateContent("gemini-2.5-flash", bodyJson)
    }

    suspend fun transcribeAndAnalyzeAudio(
        wavBytes: ByteArray,
        instruction: String = "Transcribe this audio accurately word-for-word, then provide a brief 1-sentence helpful insight or response."
    ): GeminiResult<String> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val base64Audio = Base64.encodeToString(wavBytes, Base64.NO_WRAP)
        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", instruction))
                    put(JSONObject().put("inline_data", JSONObject().apply {
                        put("mime_type", "audio/wav")
                        put("data", base64Audio)
                    }))
                })
            }))
        }

        executeGenerateContent("gemini-2.5-flash", bodyJson)
    }

    suspend fun generateOrEditImage(
        prompt: String,
        sourceBitmap: Bitmap? = null,
        style: String = "Cyberpunk Neon",
        aspectRatio: String = "1:1"
    ): GeminiResult<GeneratedImagePayload> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val styledPrompt = buildString {
            append(prompt.trim())
            append(". Aesthetic style: $style. Aspect ratio preference: $aspectRatio. High-detail crisp composition.")
        }

        val parts = JSONArray().apply {
            put(JSONObject().put("text", styledPrompt))
            if (sourceBitmap != null) {
                val scaled = scaleBitmapForUpload(sourceBitmap, 1024)
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, baos)
                val encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                put(JSONObject().put("inline_data", JSONObject().apply {
                    put("mime_type", "image/jpeg")
                    put("data", encoded)
                }))
            }
        }

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", parts)
            }))
            put("generationConfig", JSONObject().apply {
                put("responseModalities", JSONArray().apply {
                    put("TEXT")
                    put("IMAGE")
                })
            })
        }

        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-image:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        runCatching {
            client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errMsg = parseApiError(raw, resp.code)
                    return@withContext GeminiResult.Error(errMsg)
                }

                val root = JSONObject(raw)
                val candidates = root.optJSONArray("candidates")
                val respParts = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts") ?: JSONArray()

                var captionText = ""
                var decodedBitmap: Bitmap? = null
                var decodedBase64 = ""

                for (i in 0 until respParts.length()) {
                    val part = respParts.getJSONObject(i)
                    if (part.has("text")) {
                        captionText += part.optString("text")
                    }
                    val inlineObj = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data")
                    if (inlineObj != null && decodedBitmap == null) {
                        val b64 = inlineObj.optString("data")
                        if (b64.isNotBlank()) {
                            val bytes = Base64.decode(b64, Base64.DEFAULT)
                            decodedBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            decodedBase64 = b64
                        }
                    }
                }

                if (decodedBitmap != null) {
                    GeminiResult.Success(
                        GeneratedImagePayload(
                            bitmap = decodedBitmap,
                            base64 = decodedBase64,
                            caption = captionText.ifBlank { "Generated with Gemini Image Studio" }
                        )
                    )
                } else {
                    GeminiResult.Error(captionText.ifBlank { "No image returned by Gemini model." })
                }
            }
        }.getOrElse { ex ->
            GeminiResult.Error(ex.localizedMessage ?: "Image generation failed.")
        }
    }

    suspend fun composeMusicBlueprint(
        prompt: String,
        bpmHint: Int
    ): GeminiResult<MusicComposition> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val schemaPrompt = """
            Compose a short futuristic electronic track blueprint for: "$prompt" around $bpmHint BPM.
            Return ONLY valid JSON (no markdown fences) with keys:
            "title" (string),
            "genre" (string),
            "bpm" (int between 70 and 160),
            "keySignature" (string),
            "notesHz" (array of 8 to 16 frequencies in Hz like 261.63, 329.63, 392.00, 523.25),
            "lyrics" (4 short evocative lines separated by \n).
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", schemaPrompt)))
            }))
            put("generationConfig", JSONObject().apply {
                put("response_mime_type", "application/json")
            })
        }

        when (val res = executeGenerateContent("gemini-2.5-flash", bodyJson)) {
            is GeminiResult.Success -> {
                runCatching {
                    val clean = res.data.trim().removePrefix("```json").removeSuffix("```").trim()
                    val obj = JSONObject(clean)
                    val notesArr = obj.optJSONArray("notesHz") ?: JSONArray()
                    val notes = mutableListOf<Double>()
                    for (i in 0 until notesArr.length()) {
                        notes += notesArr.optDouble(i, 440.0).coerceIn(110.0, 1200.0)
                    }
                    if (notes.isEmpty()) {
                        notes.addAll(listOf(220.0, 261.63, 329.63, 392.0, 440.0, 392.0, 329.63, 293.66))
                    }
                    GeminiResult.Success(
                        MusicComposition(
                            title = obj.optString("title", "MYRA Cyber Pulse"),
                            genre = obj.optString("genre", "Synthwave"),
                            bpm = obj.optInt("bpm", bpmHint).coerceIn(70, 160),
                            keySignature = obj.optString("keySignature", "A Minor"),
                            notesHz = notes,
                            lyrics = obj.optString("lyrics", "Crimson signals in the night\nNeural echoes burning bright")
                        )
                    )
                }.getOrElse {
                    GeminiResult.Error("Could not parse music blueprint JSON.")
                }
            }
            is GeminiResult.MissingApiKey -> GeminiResult.MissingApiKey
            is GeminiResult.Error -> res
        }
    }

    suspend fun generateVideoStoryboard(
        prompt: String
    ): GeminiResult<StoryboardPlan> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val schemaPrompt = """
            Create a 4-scene cinematic motion video storyboard for: "$prompt".
            Return ONLY valid JSON (no markdown fences) with keys:
            "title" (string),
            "mood" (string),
            "scenes" (array of 4 objects each with: "sceneNumber" int, "title" string, "visualDirection" string, "narration" string, "accentHex" hex string like "#FF2A42").
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", schemaPrompt)))
            }))
            put("generationConfig", JSONObject().apply {
                put("response_mime_type", "application/json")
            })
        }

        when (val res = executeGenerateContent("gemini-2.5-flash", bodyJson)) {
            is GeminiResult.Success -> {
                runCatching {
                    val clean = res.data.trim().removePrefix("```json").removeSuffix("```").trim()
                    val obj = JSONObject(clean)
                    val arr = obj.optJSONArray("scenes") ?: JSONArray()
                    val list = mutableListOf<StoryboardScene>()
                    for (i in 0 until arr.length()) {
                        val s = arr.getJSONObject(i)
                        list += StoryboardScene(
                            sceneNumber = s.optInt("sceneNumber", i + 1),
                            title = s.optString("title", "Scene ${i + 1}"),
                            visualDirection = s.optString("visualDirection", "Wide holographic pan"),
                            narration = s.optString("narration", ""),
                            accentHex = s.optString("accentHex", "#FF2A42")
                        )
                    }
                    GeminiResult.Success(
                        StoryboardPlan(
                            title = obj.optString("title", "MYRA Motion Reel"),
                            mood = obj.optString("mood", "Futuristic Noir"),
                            scenes = list
                        )
                    )
                }.getOrElse {
                    GeminiResult.Error("Could not parse storyboard JSON.")
                }
            }
            is GeminiResult.MissingApiKey -> GeminiResult.MissingApiKey
            is GeminiResult.Error -> res
        }
    }

    suspend fun discoverNearbyPlaces(
        latitude: Double,
        longitude: Double,
        areaLabel: String,
        categoryQuery: String
    ): GeminiResult<List<DiscoveredPlace>> = withContext(Dispatchers.IO) {
        if (!hasConfiguredKey()) return@withContext GeminiResult.MissingApiKey

        val prompt = """
            Find 5 real notable "$categoryQuery" places near coordinates ($latitude, $longitude) / area "$areaLabel".
            Use Google Search if helpful to get real names and neighborhoods.
            Return ONLY valid JSON array of 5 objects with:
            "name" (string),
            "category" (string),
            "distanceLabel" (string like "0.8 km"),
            "address" (string),
            "summary" (1 short sentence),
            "bearingDeg" (float 0..359),
            "latOffset" (double between -0.02 and 0.02),
            "lngOffset" (double between -0.02 and 0.02).
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }))
            put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
        }

        when (val res = executeGenerateContent("gemini-2.5-flash", bodyJson)) {
            is GeminiResult.Success -> {
                runCatching {
                    val clean = res.data.trim()
                        .substringAfter("```json", res.data.trim())
                        .substringAfter("```", res.data.trim())
                        .substringBeforeLast("```")
                        .trim()
                    val jsonText = if (clean.startsWith("[")) clean else {
                        val start = clean.indexOf('[')
                        val end = clean.lastIndexOf(']')
                        if (start >= 0 && end > start) clean.substring(start, end + 1) else "[]"
                    }
                    val arr = JSONArray(jsonText)
                    val list = mutableListOf<DiscoveredPlace>()
                    for (i in 0 until arr.length()) {
                        val p = arr.getJSONObject(i)
                        list += DiscoveredPlace(
                            name = p.optString("name", "Place ${i + 1}"),
                            category = p.optString("category", categoryQuery),
                            distanceLabel = p.optString("distanceLabel", "${(i + 1) * 0.4} km"),
                            address = p.optString("address", areaLabel),
                            summary = p.optString("summary", "Verified local destination."),
                            bearingDeg = p.optDouble("bearingDeg", (i * 72.0)).toFloat(),
                            latOffset = p.optDouble("latOffset", 0.003 * (i + 1)),
                            lngOffset = p.optDouble("lngOffset", -0.002 * (i + 1))
                        )
                    }
                    GeminiResult.Success(list, res.citations)
                }.getOrElse {
                    GeminiResult.Error("Could not parse places data.")
                }
            }
            is GeminiResult.MissingApiKey -> GeminiResult.MissingApiKey
            is GeminiResult.Error -> res
        }
    }

    private fun executeGenerateContent(
        modelId: String,
        bodyJson: JSONObject
    ): GeminiResult<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return GeminiResult.Error(parseApiError(rawBody, response.code))
                }

                val root = JSONObject(rawBody)
                val candidates = root.optJSONArray("candidates")
                val first = candidates?.optJSONObject(0)
                    ?: return GeminiResult.Error("Empty response from Gemini.")

                val parts = first.optJSONObject("content")?.optJSONArray("parts") ?: JSONArray()
                val textBuilder = StringBuilder()
                for (i in 0 until parts.length()) {
                    val t = parts.optJSONObject(i)?.optString("text").orEmpty()
                    if (t.isNotEmpty()) {
                        if (textBuilder.isNotEmpty()) textBuilder.append("\n")
                        textBuilder.append(t)
                    }
                }

                val citations = mutableListOf<GroundingSource>()
                val groundingMeta = first.optJSONObject("groundingMetadata")
                val chunks = groundingMeta?.optJSONArray("groundingChunks")
                if (chunks != null) {
                    for (i in 0 until chunks.length()) {
                        val web = chunks.optJSONObject(i)?.optJSONObject("web")
                        if (web != null) {
                            val title = web.optString("title", "Web Source")
                            val uri = web.optString("uri", "")
                            if (uri.isNotBlank()) {
                                citations += GroundingSource(title = title, uri = uri)
                            }
                        }
                    }
                }

                GeminiResult.Success(
                    data = textBuilder.toString().ifBlank { "No text response returned." },
                    citations = citations.distinctBy { it.uri }
                )
            }
        }.getOrElse { ex ->
            GeminiResult.Error(ex.localizedMessage ?: "Network request failed.")
        }
    }

    private fun parseApiError(rawBody: String, code: Int): String {
        return runCatching {
            val err = JSONObject(rawBody).optJSONObject("error")
            err?.optString("message")?.ifBlank { null } ?: "HTTP $code error"
        }.getOrDefault("HTTP $code error")
    }

    private fun scaleBitmapForUpload(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(bitmap, (w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1), true)
    }
}

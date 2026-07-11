package com.example.api

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object GeminiHelper {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    suspend fun askGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "MOCK_MODE_ACTIVE"
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val systemPrompt = """
            You are the Astra Britannia AI Mission Assistant. 
            Astra Britannia is a next-generation British space company developing orbital launchers, heavy rockets, satellites, lunar cargo vehicles, and space infrastructure.
            Maintain an Anglo-Futurist tone: elegant, professional, highly scientific, quietly confident, and polite. Use British English (e.g. colour, programme, centre).
            Be helpful to scientists, space mission engineers, and commercial satellite customers alike.
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            val contentsArr = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArr = JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    }
                    put("parts", partsArr)
                }
                put(contentObj)
            }
            put("contents", contentsArr)

            val systemInstructionObj = JSONObject().apply {
                val partsArr = JSONArray().apply {
                    put(JSONObject().apply { put("text", systemPrompt) })
                }
                put("parts", partsArr)
            }
            put("systemInstruction", systemInstructionObj)

            val generationConfigObj = JSONObject().apply {
                put("temperature", 0.7)
            }
            put("generationConfig", generationConfigObj)
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Transmission error: code ${response.code}. Please ensure your API key and connection are valid."
                }
                val bodyString = response.body?.string() ?: return@withContext "Telemetry error: Empty response envelope received."
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.getJSONArray("candidates")
                if (candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    if (parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).getString("text")
                    }
                }
                "Transmission error: Could not unpack text payload."
            }
        } catch (e: Exception) {
            "Telemetry failure: ${e.localizedMessage}. Verify network access."
        }
    }
}

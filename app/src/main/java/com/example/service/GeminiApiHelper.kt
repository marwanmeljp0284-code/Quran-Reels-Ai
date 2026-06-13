package com.example.service

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiCinematicDesign(
    val visualMood: String,
    val particlesStyle: String, // e.g. "Slow Floating Dust", "Golden Light Rings", "Soft Falling Water"
    val typographyShadow: String, // e.g. "Warm Gold Glow", "Deep Silhouette Shadow"
    val subtitleColorCode: String, // Hex string in gold/emerald/cream
    val dynamicReflection: String // Islamic inspiring quote/message about this ayah
)

object GeminiApiHelper {
    private const val TAG = "GeminiApiHelper"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    /**
     * Calls Gemini to generate standard Islamic Reflections & customized cinematic overlays
     * based on chosen Surah and Ayah index.
     */
    suspend fun generateCinematicDesign(
        surahName: String,
        ayahText: String,
        englishTranslation: String
    ): AiCinematicDesign = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder or empty. Using offline premium presets.")
            return@withContext getOfflineFallbackDesign(surahName)
        }

        val prompt = """
            You are a helpful premium Islamic cinematic visualizer AI engine.
            The user wants to generate an automatic short video (Instagram Reel / TikTok) for the following Quran verse:
            Surah: $surahName
            Verse Arabic: "$ayahText"
            English Translation: "$englishTranslation"
            
            Based on this verse, generate a beautiful cinematic theme styling in strict JSON format. Do not return any other text, only valid JSON matching this schema:
            {
               "visualMood": "A descriptive cinematic phrase of the emotional mood (e.g. Divine Majesty, Eternal Peace, Pure Reflection)",
               "particlesStyle": "Particles to draw on screen (choose EXACTLY one of: 'Soft Floating Dust', 'Golden Star Dust', 'Shining Water Drops', 'Gentle Rain Drops', 'Forest Leaves Glow', 'Cosmic Rays')",
               "typographyShadow": "Describe the glowing effect (e.g., 'Soft Emerald Glow', 'Classic Gold Shine', 'No Shadow')",
               "subtitleColorCode": "A golden, emerald, or warm creamy paper-like hex color code (e.g. '#D4AF37', '#FFDF00', '#F9F6F0', '#E5FFDF', '#FFE5A3')",
               "dynamicReflection": "A short, beautiful, premium spiritual reflection (under 12 words) that can fit on a vertical Reels screen as an overlay."
            }
        """.trimIndent()

        try {
            // Build direct REST API request body manually to avoid complex serialization issues
            val partsArray = JSONArray().put(JSONObject().put("text", prompt))
            val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
            
            // System instructions
            val systemInstruction = JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "You are an expert Islamic art curator and video designer. Respond ONLY in valid raw JSON.")))
            
            val jsonRequest = JSONObject().apply {
                put("contents", contentsArray)
                put("systemInstruction", systemInstruction)
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.7)
                })
            }

            val requestBodyString = jsonRequest.toString()
            Log.d(TAG, "Request payload: $requestBodyString")

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBodyString.toRequestBody("application/json".toMediaType()))
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val bodyString = response.body?.string()
                Log.d(TAG, "Raw response code: ${response.code}, body: $bodyString")
                if (response.isSuccessful && !bodyString.isNullOrEmpty()) {
                    val rootJson = JSONObject(bodyString)
                    val candidates = rootJson.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val content = firstCandidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val firstPart = parts?.optJSONObject(0)
                    val textResult = firstPart?.optString("text")

                    if (!textResult.isNullOrEmpty()) {
                        val parsedJson = JSONObject(textResult.trim())
                        return@withContext AiCinematicDesign(
                            visualMood = parsedJson.optString("visualMood", "Divine Reflection"),
                            particlesStyle = parsedJson.optString("particlesStyle", "Golden Star Dust"),
                            typographyShadow = parsedJson.optString("typographyShadow", "Classic Gold Shine"),
                            subtitleColorCode = parsedJson.optString("subtitleColorCode", "#D4AF37"),
                            dynamicReflection = parsedJson.optString("dynamicReflection", "Let your heart find peace in the remembrance of Allah.")
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed calling Gemini API, falling back safely: ${e.message}", e)
        }

        return@withContext getOfflineFallbackDesign(surahName)
    }

    private fun getOfflineFallbackDesign(surahName: String): AiCinematicDesign {
        return when {
            surahName.contains("Fatihah", ignoreCase = true) -> AiCinematicDesign(
                visualMood = "Divine Praise & Opening",
                particlesStyle = "Golden Star Dust",
                typographyShadow = "Classic Gold Shine",
                subtitleColorCode = "#D4AF37",
                dynamicReflection = "Indeed, the opening of the Book is the healer of hearts."
            )
            surahName.contains("Rahman", ignoreCase = true) -> AiCinematicDesign(
                visualMood = "Lush Abundance & Cosmic Grace",
                particlesStyle = "Shining Water Drops",
                typographyShadow = "Soft Emerald Glow",
                subtitleColorCode = "#E5FFDF",
                dynamicReflection = "Every favor from Him is a beautiful light guiding us."
            )
            surahName.contains("Mulk", ignoreCase = true) -> AiCinematicDesign(
                visualMood = "Celestial Sovereignty",
                particlesStyle = "Cosmic Rays",
                typographyShadow = "Deep Silhouette Shadow",
                subtitleColorCode = "#FFE5A3",
                dynamicReflection = "He who created the starry heavens is the master of all."
            )
            else -> AiCinematicDesign(
                visualMood = "Deep Spiritual Serenity",
                particlesStyle = "Soft Floating Dust",
                typographyShadow = "Classic Gold Shine",
                subtitleColorCode = "#F9F6F0",
                dynamicReflection = "A pure verse of guidance to soothe your daily reflection."
            )
        }
    }
}

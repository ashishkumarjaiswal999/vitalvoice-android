package com.vitalvoice.app.api

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.SafetySetting
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.vitalvoice.app.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class GeminiService {

    private val safetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT,        BlockThreshold.MEDIUM_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH,       BlockThreshold.MEDIUM_AND_ABOVE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.MEDIUM_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.ONLY_HIGH)
    )

    private val generationConfig = generationConfig {
        temperature     = 0.7f
        topK            = 40
        topP            = 0.95f
        maxOutputTokens = 2048

    }

    // ── Use gemini-pro for v1beta compatibility ────────────────────────────
    private val textModel = GenerativeModel(
        modelName        = "gemini-3-flash-preview",
        apiKey           = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig,
        safetySettings   = safetySettings
    )

    // ── Use gemini-pro-vision for image analysis ───────────────────────────
    private val visionModel = GenerativeModel(
        modelName        = "gemini-3-flash-preview",
        apiKey           = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig,
        safetySettings   = safetySettings
    )

    suspend fun generateResponse(
        userMessage  : String,
        systemPrompt : String = GeminiPrompts.GENERAL_HEALTH
    ): GeminiResult {
        return try {
            val fullPrompt = buildPrompt(systemPrompt, userMessage)
            val response   = textModel.generateContent(fullPrompt)
            val text       = response.text?.trim()
            if (text.isNullOrBlank()) {
                GeminiResult.Error("Vita didn't respond. Please try again.")
            } else {
                GeminiResult.Success(text)
            }
        } catch (e: Throwable) {
            GeminiResult.Error(parseError(e))
        }
    }

    fun generateResponseStream(
        userMessage  : String,
        systemPrompt : String = GeminiPrompts.GENERAL_HEALTH
    ): Flow<String> {
        val fullPrompt = buildPrompt(systemPrompt, userMessage)
        return textModel
            .generateContentStream(fullPrompt)
            .map  { chunk -> chunk.text ?: "" }
            .catch { e -> emit("Error: ${parseError(e)}") }
    }

    fun startChat(
        systemPrompt : String = GeminiPrompts.GENERAL_HEALTH,
        history      : List<Content> = emptyList()
    ): GeminiChatSession {
        val seedHistory = if (history.isEmpty()) {
            listOf(
                content(role = "user")  { text(systemPrompt) },
                content(role = "model") { text("Understood. I am Vita, your VitalVoice health assistant. How can I help you today?") }
            )
        } else {
            history
        }
        val chat = textModel.startChat(history = seedHistory)
        return GeminiChatSession(chat)
    }

    suspend fun analyzeImage(
        bitmap       : Bitmap,
        userMessage  : String,
        systemPrompt : String = GeminiPrompts.REPORT_EXPLAINER
    ): GeminiResult {
        return try {
            val inputContent = content {
                image(bitmap)
                text("$systemPrompt\n\nUser request: $userMessage")
            }
            val response = visionModel.generateContent(inputContent)
            val text     = response.text?.trim()
            if (text.isNullOrBlank()) {
                GeminiResult.Error("Could not analyse the image. Please try again.")
            } else {
                GeminiResult.Success(text)
            }
        } catch (e: Throwable) {
            GeminiResult.Error(parseError(e))
        }
    }

    private fun buildPrompt(systemPrompt: String, userMessage: String): String {
        return """
$systemPrompt

---

User: $userMessage
        """.trimIndent()
    }

    private fun parseError(e: Throwable): String {
        return when {
            e.message?.contains("API_KEY", ignoreCase = true) == true ->
                "API key error. Please check your configuration."
            e.message?.contains("quota", ignoreCase = true) == true ->
                "API quota exceeded. Please try again later."
            e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("timeout", ignoreCase = true) == true ->
                "No internet connection. Please check your network."
            e.message?.contains("SAFETY", ignoreCase = true) == true ->
                "Response blocked by safety filter. Please rephrase your question."
            else ->
                "Something went wrong. Please try again.\n(${e.message?.take(80)})"
        }
    }
}

sealed class GeminiResult {
    data class Success(val text: String)  : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

class GeminiChatSession(
    private val chat: com.google.ai.client.generativeai.Chat
) {
    suspend fun sendMessage(message: String): GeminiResult {
        return try {
            val response = chat.sendMessage(message)
            val text     = response.text?.trim()
            if (text.isNullOrBlank()) {
                GeminiResult.Error("No response received.")
            } else {
                GeminiResult.Success(text)
            }
        } catch (e: Throwable) {
            GeminiResult.Error("Chat error: ${e.message?.take(100)}")
        }
    }

    fun sendMessageStream(message: String): Flow<String> {
        return chat
            .sendMessageStream(message)
            .map  { chunk -> chunk.text ?: "" }
            .catch { e -> emit("Error: ${e.message?.take(100)}") }
    }
}
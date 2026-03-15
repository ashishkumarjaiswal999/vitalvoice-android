package com.vitalvoice.app.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming

// ── Request / Response models ──────────────────────────────────────────────

data class ElevenLabsTTSRequest(
    val text        : String,
    val model_id    : String       = "eleven_multilingual_v2",
    val voice_settings: VoiceSettings = VoiceSettings()
)

data class VoiceSettings(
    val stability        : Float   = 0.5f,
    val similarity_boost : Float   = 0.75f,
    val style            : Float   = 0.3f,
    val use_speaker_boost: Boolean = true
)

// ── Retrofit service interface ─────────────────────────────────────────────

interface ElevenLabsApi {

    /**
     * Standard TTS — returns full audio bytes at once.
     * Best for short responses (< 200 words).
     */
    @POST("text-to-speech/{voice_id}")
    suspend fun textToSpeech(
        @Header("xi-api-key") apiKey  : String,
        @Path("voice_id")    voiceId  : String,
        @Body               request   : ElevenLabsTTSRequest
    ): Response<ResponseBody>

    /**
     * Streaming TTS — audio starts playing before full download.
     * Best for long Gemini responses. Lower perceived latency.
     */
    @Streaming
    @POST("text-to-speech/{voice_id}/stream")
    suspend fun textToSpeechStream(
        @Header("xi-api-key") apiKey  : String,
        @Path("voice_id")    voiceId  : String,
        @Body               request   : ElevenLabsTTSRequest
    ): Response<ResponseBody>
}

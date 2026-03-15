package com.vitalvoice.app.api

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.vitalvoice.app.BuildConfig
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

private const val TAG = "ElevenLabsService"

/**
 * ElevenLabsService — manages all text-to-speech functionality.
 *
 * Features:
 * - Converts Gemini text responses to natural speech
 * - Module-aware: each module uses its own voice + settings
 * - Smart text chunking: splits long responses into speakable chunks
 * - Full playback control: play, pause, stop, resume
 * - State flow for UI to observe playback status
 */
class ElevenLabsService(private val context: Context) {

    // ── Retrofit client ────────────────────────────────────────────────────
    private val api: ElevenLabsApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)   // Long timeout for audio download
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.elevenlabs.io/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
            .create(ElevenLabsApi::class.java)
    }

    // ── Playback state ─────────────────────────────────────────────────────
    private val _playbackState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private val audioCache  = mutableListOf<File>()  // Track temp files for cleanup

    // ── Core speak function ────────────────────────────────────────────────

    /**
     * Converts text to speech and plays it.
     * Automatically selects voice and settings based on the module.
     *
     * @param text   The text to speak (Gemini response)
     * @param module Which VitalVoice module is calling
     */
    suspend fun speak(
        text   : String,
        module : VoiceModule = VoiceModule.SYMPTOM_CHECKER
    ) {
        if (text.isBlank()) return

        val voiceId  = ElevenLabsVoices.getVoiceForModule(module)
        val settings = ElevenLabsVoices.getSettingsForModule(module)

        // Clean markdown symbols from Gemini responses before speaking
        val cleanText = cleanTextForSpeech(text)

        // Split long text into chunks (ElevenLabs has a 5000 char limit)
        val chunks = splitIntoChunks(cleanText, maxChars = 800)

        _playbackState.value = PlaybackState.Loading

        // Play each chunk sequentially
        for ((index, chunk) in chunks.withIndex()) {
            if (chunk.isBlank()) continue
            val success = speakChunk(chunk, voiceId, settings)
            if (!success) {
                _playbackState.value = PlaybackState.Error("Voice generation failed")
                return
            }
            // Small natural pause between chunks
            if (index < chunks.lastIndex) {
                kotlinx.coroutines.delay(300)
            }
        }
        _playbackState.value = PlaybackState.Idle
    }

    /**
     * Speaks a single chunk of text.
     * Returns true if successful, false on error.
     */
    private suspend fun speakChunk(
        text    : String,
        voiceId : String,
        settings: VoiceSettings
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val request  = ElevenLabsTTSRequest(
                text           = text,
                model_id       = "eleven_multilingual_v2",
                voice_settings = settings
            )
            val response = api.textToSpeech(
                apiKey  = BuildConfig.ELEVEN_LABS_API_KEY,
                voiceId = voiceId,
                request = request
            )

            if (!response.isSuccessful) {
                Log.e(TAG, "ElevenLabs error ${response.code()}: ${response.errorBody()?.string()}")
                // Fall back to Android TTS on API error
                withContext(Dispatchers.Main) {
                    fallbackToAndroidTts(text)
                }
                return@withContext true  // Don't fail — fallback handled it
            }

            val audioBytes = response.body()?.bytes()
            if (audioBytes == null || audioBytes.isEmpty()) {
                Log.e(TAG, "Empty audio response")
                return@withContext false
            }

            // Write to temp file and play
            withContext(Dispatchers.Main) {
                playAudioBytes(audioBytes)
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "speakChunk failed: ${e.message}")
            withContext(Dispatchers.Main) {
                fallbackToAndroidTts(text)
            }
            true  // Fallback handled it
        }
    }

    /**
     * Plays raw audio bytes via MediaPlayer.
     * Writes to a temp file in cache dir — cleaned up after playback.
     */
    private suspend fun playAudioBytes(bytes: ByteArray) {
        val tempFile = File.createTempFile("vita_tts_", ".mp3", context.cacheDir)
        audioCache.add(tempFile)

        withContext(Dispatchers.IO) {
            FileOutputStream(tempFile).use { it.write(bytes) }
        }

        withContext(Dispatchers.Main) {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_ASSISTANT)
                        .build()
                )
                setDataSource(tempFile.absolutePath)
                prepare()
                start()
                _playbackState.value = PlaybackState.Playing

                setOnCompletionListener {
                    _playbackState.value = PlaybackState.Idle
                    tempFile.delete()
                    audioCache.remove(tempFile)
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error: what=$what extra=$extra")
                    _playbackState.value = PlaybackState.Error("Playback error")
                    false
                }
            }
        }
    }

    // ── Playback controls ──────────────────────────────────────────────────

    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _playbackState.value = PlaybackState.Paused
            }
        }
    }

    fun resume() {
        mediaPlayer?.let {
            it.start()
            _playbackState.value = PlaybackState.Playing
        }
    }

    fun stop() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
        _playbackState.value = PlaybackState.Idle
    }

    fun release() {
        stop()
        // Clean up any remaining temp files
        audioCache.forEach { it.delete() }
        audioCache.clear()
    }

    val isPlaying: Boolean
        get() = mediaPlayer?.isPlaying == true

    // ── Fallback: Android built-in TTS ────────────────────────────────────

    private var androidTts: android.speech.tts.TextToSpeech? = null

    /**
     * Falls back to Android's built-in TTS when ElevenLabs is unavailable.
     * Ensures the app always speaks even without internet or API quota.
     */
    private fun fallbackToAndroidTts(text: String) {
        if (androidTts == null) {
            androidTts = android.speech.tts.TextToSpeech(context) { status ->
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    androidTts?.language = java.util.Locale.US
                    androidTts?.speak(
                        text,
                        android.speech.tts.TextToSpeech.QUEUE_FLUSH,
                        null,
                        "vita_fallback"
                    )
                }
            }
        } else {
            androidTts?.speak(
                text,
                android.speech.tts.TextToSpeech.QUEUE_FLUSH,
                null,
                "vita_fallback"
            )
        }
        _playbackState.value = PlaybackState.Playing
    }

    // ── Text pre-processing ────────────────────────────────────────────────

    /**
     * Removes markdown symbols from Gemini responses
     * so they don't get read aloud literally (e.g. "asterisk asterisk").
     */
    private fun cleanTextForSpeech(text: String): String {
        return text
            .replace(Regex("#{1,6}\\s"), "")        // Remove ## headers
            .replace("**", "")                       // Remove bold markers
            .replace("*", "")                        // Remove italic markers
            .replace("_", " ")                       // Replace underscores
            .replace(Regex("`{1,3}"), "")            // Remove code ticks
            .replace("🔍", "")                       // Remove emojis
            .replace("⚡", "")
            .replace("💊", "")
            .replace("👨‍⚕️", "")
            .replace("🚨", "Emergency. ")            // Replace emergency emoji with word
            .replace("⚠️", "Warning. ")
            .replace("✅", "")
            .replace("🦷", "")
            .replace("🧬", "")
            .replace("🎯", "")
            .replace("🥗", "")
            .replace("💪", "")
            .replace("📋", "")
            .replace(Regex("\\| .+\\|"), "")         // Remove table rows
            .replace(Regex("-{2,}"), "")             // Remove horizontal rules
            .replace(Regex("\\[.*?\\]\\(.*?\\)"), "") // Remove markdown links
            .replace(Regex("\\n{3,}"), "\n\n")       // Collapse multiple newlines
            .trim()
    }

    /**
     * Splits long text into speakable chunks at natural sentence boundaries.
     * Respects ElevenLabs' character limit and keeps sentences whole.
     */
    private fun splitIntoChunks(text: String, maxChars: Int = 800): List<String> {
        if (text.length <= maxChars) return listOf(text)

        val chunks    = mutableListOf<String>()
        val sentences = text.split(Regex("(?<=[.!?])\\s+"))
        var current   = StringBuilder()

        for (sentence in sentences) {
            if (current.length + sentence.length > maxChars) {
                if (current.isNotEmpty()) {
                    chunks.add(current.toString().trim())
                    current = StringBuilder()
                }
                // If single sentence is too long, split by comma
                if (sentence.length > maxChars) {
                    sentence.split(", ").forEach { part ->
                        if (current.length + part.length > maxChars) {
                            chunks.add(current.toString().trim())
                            current = StringBuilder()
                        }
                        current.append(part).append(", ")
                    }
                } else {
                    current.append(sentence).append(" ")
                }
            } else {
                current.append(sentence).append(" ")
            }
        }
        if (current.isNotEmpty()) chunks.add(current.toString().trim())
        return chunks.filter { it.isNotBlank() }
    }

    // ── Singleton ──────────────────────────────────────────────────────────
    companion object {
        @Volatile private var INSTANCE: ElevenLabsService? = null

        fun getInstance(context: Context): ElevenLabsService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElevenLabsService(context.applicationContext)
                    .also { INSTANCE = it }
            }
        }
    }
}

// ── Playback state sealed class ────────────────────────────────────────────

sealed class PlaybackState {
    data object Idle    : PlaybackState()
    data object Loading : PlaybackState()
    data object Playing : PlaybackState()
    data object Paused  : PlaybackState()
    data class  Error(val message: String) : PlaybackState()
}

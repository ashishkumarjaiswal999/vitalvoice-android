package com.vitalvoice.app.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * SpeechRecognizerHelper — reusable voice input helper for all modules.
 *
 * Wraps Android's SpeechRecognizer into a clean StateFlow-based API.
 * Used by Symptom Checker, Mental Health, Emergency First Aid, and others.
 */
class SpeechRecognizerHelper(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    private val _speechState = MutableStateFlow<SpeechState>(SpeechState.Idle)
    val speechState: StateFlow<SpeechState> = _speechState.asStateFlow()

    // ── Start listening ────────────────────────────────────────────────────
    fun startListening(languageCode: String = Locale.getDefault().toLanguageTag()) {
        recognizer?.destroy()

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _speechState.value = SpeechState.Error("Speech recognition not available on this device.")
            return
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) {
                    _speechState.value = SpeechState.Listening
                }

                override fun onBeginningOfSpeech() {
                    _speechState.value = SpeechState.Listening
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val currentState = _speechState.value
                    if (currentState is SpeechState.Listening) {
                        _speechState.value = SpeechState.Listening
                    }
                }

                override fun onEndOfSpeech() {
                    _speechState.value = SpeechState.Processing
                }

                override fun onResults(results: Bundle?) {
                    val matches = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val transcript = matches?.firstOrNull() ?: ""
                    _speechState.value = if (transcript.isNotBlank()) {
                        SpeechState.Result(transcript)
                    } else {
                        SpeechState.Error("Could not understand. Please try again.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull() ?: ""
                    if (partial.isNotBlank()) {
                        _speechState.value = SpeechState.PartialResult(partial)
                    }
                }

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO             -> "Audio recording error."
                        SpeechRecognizer.ERROR_CLIENT            -> "Client side error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Microphone permission denied."
                        SpeechRecognizer.ERROR_NETWORK           -> "Network error. Check your connection."
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT   -> "Network timeout."
                        SpeechRecognizer.ERROR_NO_MATCH          -> "No speech detected. Try again."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY   -> "Recognizer busy. Try again."
                        SpeechRecognizer.ERROR_SERVER            -> "Server error. Try again later."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT    -> "No speech input. Try again."
                        else                                     -> "Speech error ($error). Try again."
                    }
                    _speechState.value = SpeechState.Error(message)
                }

                override fun onBufferReceived(buffer: ByteArray?)     {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            startListening(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageCode)
                    // REMOVED: EXTRA_ONLY_RETURN_LANGUAGE_RESULTS — does not exist in RecognizerIntent
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        "Describe your symptoms..."
                    )
                }
            )
        }
    }

    // ── Stop and reset ─────────────────────────────────────────────────────
    fun stopListening() {
        recognizer?.stopListening()
        _speechState.value = SpeechState.Idle
    }

    fun resetState() {
        _speechState.value = SpeechState.Idle
    }

    fun destroy() {
        recognizer?.destroy()
        recognizer = null
        _speechState.value = SpeechState.Idle
    }
}

// ── Speech state sealed class ──────────────────────────────────────────────

sealed class SpeechState {
    /** Mic is off — initial state */
    data object Idle : SpeechState()

    /** Actively recording user speech */
    data object Listening : SpeechState()

    /** Audio captured — waiting for result */
    data object Processing : SpeechState()

    /** Interim partial result (shown while speaking) */
    data class PartialResult(val text: String) : SpeechState()

    /** Final recognised text */
    data class Result(val text: String) : SpeechState()

    /** Something went wrong */
    data class Error(val message: String) : SpeechState()
}
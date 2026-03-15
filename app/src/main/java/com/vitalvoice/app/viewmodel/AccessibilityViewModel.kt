package com.vitalvoice.app.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vitalvoice.app.api.PlaybackState
import com.vitalvoice.app.models.ChatMessage
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.repository.CrewRepository
import com.vitalvoice.app.repository.ElevenLabsRepository
import com.vitalvoice.app.utils.SpeechState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

val accessibilityPresets = listOf(
    "How do I take my blood pressure?",
    "Show me simple exercises for seniors",
    "Explain what high cholesterol means",
    "I have trouble reading medicine labels",
    "Give me tips for better sleep"
)

class AccessibilityViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    // Screen-specific state names to match UI
    val queryText: StateFlow<String> = _chatInput.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    private val _speechState = MutableStateFlow<SpeechState>(SpeechState.Idle)
    val speechState: StateFlow<SpeechState> = _speechState.asStateFlow()

    // Accessibility settings state
    private val _largeText = MutableStateFlow(false)
    val largeText: StateFlow<Boolean> = _largeText.asStateFlow()

    private val _highContrast = MutableStateFlow(false)
    val highContrast: StateFlow<Boolean> = _highContrast.asStateFlow()

    private val _autoSpeak = MutableStateFlow(true)
    val autoSpeak: StateFlow<Boolean> = _autoSpeak.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null

    fun onChatInputChanged(input: String) { _chatInput.value = input }
    fun onQueryChanged(input: String) { _chatInput.value = input }
    fun onSpeechResult(text: String) { _chatInput.value = text }

    fun toggleLargeText() { _largeText.value = !_largeText.value }
    fun toggleHighContrast() { _highContrast.value = !_highContrast.value }
    fun toggleAutoSpeak() { _autoSpeak.value = !_autoSpeak.value }

    fun clearChat() {
        _messages.value = emptyList()
        _uiState.value = GeminiUiState.Idle
        _chatInput.value = ""
        stopVoice()
    }

    fun reset() = clearChat()

    fun sendMessage() {
        val message = _chatInput.value.trim()
        if (message.isBlank()) return

        _messages.value = _messages.value + ChatMessage(text = message, isFromUser = true)
        _chatInput.value = ""

        viewModelScope.launch {
            crewRepository.analyze(message = message, module = "accessibility")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _messages.value = _messages.value + ChatMessage(text = state.response, isFromUser = false)
                        if (_autoSpeak.value) {
                            speakMessage(state.response)
                        }
                    }
                }
        }
    }

    fun askQuestion() = sendMessage()

    fun speakLatestResponse() {
        val last = _messages.value.lastOrNull { !it.isFromUser } ?: return
        viewModelScope.launch { elevenLabsRepo.speakAccessibleResponse(last.text) }
    }

    fun speakResponse() = speakLatestResponse()

    fun speakMessage(text: String) {
        viewModelScope.launch { elevenLabsRepo.speakAccessibleResponse(text) }
    }

    fun pauseVoice()  { elevenLabsRepo.pause() }
    fun resumeVoice() { elevenLabsRepo.resume() }
    fun stopVoice()   { elevenLabsRepo.stop() }

    fun startListening() {
        val context = getApplication<Application>()
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { _speechState.value = SpeechState.Listening }
                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                    _speechState.value = SpeechState.Result(text)
                    if (text.isNotBlank()) _chatInput.value = text
                }
                override fun onError(error: Int) { _speechState.value = SpeechState.Error("Could not hear you.") }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            })
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _speechState.value = SpeechState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
        elevenLabsRepo.stop()
    }
}

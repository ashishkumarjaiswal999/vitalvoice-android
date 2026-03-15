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

data class RuralTopic(val emoji: String, val title: String, val query: String)

val ruralHealthQuickTopics = listOf(
    RuralTopic("💧", "Water Safety", "Guidelines for testing and purifying rural water sources"),
    RuralTopic("🦟", "Malaria/Dengue", "Prevention and early symptoms of vector-borne diseases"),
    RuralTopic("🤱", "Maternal Care", "Essential prenatal and postnatal checks for rural mothers"),
    RuralTopic("💉", "Immunization", "Explaining the importance of childhood vaccines to villagers"),
    RuralTopic("🥗", "Nutrition", "Addressing common nutritional deficiencies in rural areas"),
    RuralTopic("🩹", "Wound Care", "Basic wound cleaning and infection prevention in the field")
)

class RuralHealthViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()
    val inputText: StateFlow<String> = _chatInput.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    private val _speechState = MutableStateFlow<SpeechState>(SpeechState.Idle)
    val speechState: StateFlow<SpeechState> = _speechState.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null

    fun onChatInputChanged(input: String) { _chatInput.value = input }
    fun onInputChanged(input: String) { _chatInput.value = input }
    fun onSpeechResult(text: String) { _chatInput.value = text }

    fun clearChat() {
        _messages.value = emptyList()
        _uiState.value = GeminiUiState.Idle
        _chatInput.value = ""
        stopVoice()
    }

    fun startNewSession() = clearChat()

    fun sendMessage() {
        val message = _chatInput.value.trim()
        if (message.isBlank()) return

        _uiState.value = GeminiUiState.Loading
        _messages.value = _messages.value + ChatMessage(text = message, isFromUser = true)
        _chatInput.value = ""

        viewModelScope.launch {
            crewRepository.analyze(message = message, module = "rural_health")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _messages.value = _messages.value + ChatMessage(text = state.response, isFromUser = false)
                    }
                }
        }
    }

    fun speakLatestResponse() {
        val last = _messages.value.lastOrNull { !it.isFromUser } ?: return
        viewModelScope.launch { elevenLabsRepo.speakRuralHealthAdvice(last.text) }
    }

    fun speakResponse() = speakLatestResponse()

    fun speakMessage(text: String) {
        viewModelScope.launch { elevenLabsRepo.speakRuralHealthAdvice(text) }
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

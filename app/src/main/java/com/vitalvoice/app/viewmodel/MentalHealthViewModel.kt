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
import com.vitalvoice.app.data.MentalHealthEntry
import com.vitalvoice.app.data.MoodLevel
import com.vitalvoice.app.data.VitalVoiceDatabase
import com.vitalvoice.app.models.ChatMessage
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.repository.CrewRepository
import com.vitalvoice.app.repository.ElevenLabsRepository
import com.vitalvoice.app.utils.SpeechState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MentalHealthTab {
    CHECK_IN,
    CHAT,
    HISTORY
}

class MentalHealthViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)
    private val dao            = VitalVoiceDatabase.getInstance(application).mentalHealthDao()

    private val _currentTab = MutableStateFlow(MentalHealthTab.CHECK_IN)
    val currentTab: StateFlow<MentalHealthTab> = _currentTab.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    private val _speechState = MutableStateFlow<SpeechState>(SpeechState.Idle)
    val speechState: StateFlow<SpeechState> = _speechState.asStateFlow()

    // Check-in state
    private val _selectedMood = MutableStateFlow<MoodLevel?>(null)
    val selectedMood: StateFlow<MoodLevel?> = _selectedMood.asStateFlow()

    private val _selectedEmotions = MutableStateFlow<Set<String>>(emptySet())
    val selectedEmotions: StateFlow<Set<String>> = _selectedEmotions.asStateFlow()

    private val _journalText = MutableStateFlow("")
    val journalText: StateFlow<String> = _journalText.asStateFlow()

    private val _checkInSubmitted = MutableStateFlow(false)
    val checkInSubmitted: StateFlow<Boolean> = _checkInSubmitted.asStateFlow()

    // History from Database
    val historyEntries: StateFlow<List<MentalHealthEntry>> = dao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var speechRecognizer: SpeechRecognizer? = null

    fun switchTab(tab: MentalHealthTab) { _currentTab.value = tab }
    fun onChatInputChanged(input: String) { _chatInput.value = input }
    fun onSpeechResult(text: String) { _chatInput.value = text }

    fun selectMood(mood: MoodLevel) { _selectedMood.value = mood }
    fun toggleEmotion(emotion: String) {
        val current = _selectedEmotions.value
        _selectedEmotions.value = if (current.contains(emotion)) current - emotion else current + emotion
    }
    
    // UI expects onJournalTextChanged
    fun onJournalTextChanged(text: String) { _journalText.value = text }
    fun onJournalChanged(text: String) { _journalText.value = text }

    fun submitCheckIn() {
        val mood = _selectedMood.value ?: return
        val emotions = _selectedEmotions.value.joinToString(", ")
        val journal = _journalText.value
        
        val prompt = "Daily Mental Health Check-in. Mood: ${mood.label}. Emotions: $emotions. Journal entry: $journal"
        
        _uiState.value = GeminiUiState.Loading
        viewModelScope.launch {
            crewRepository.analyze(message = prompt, module = "mental_health")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _checkInSubmitted.value = true
                        
                        // Save to database
                        dao.insertEntry(
                            MentalHealthEntry(
                                moodScore   = mood.score,
                                emotions    = emotions,
                                journalNote = journal,
                                aiResponse  = state.response,
                                date        = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            )
                        )
                    }
                }
        }
    }

    fun resetCheckIn() {
        _selectedMood.value = null
        _selectedEmotions.value = emptySet()
        _journalText.value = ""
        _checkInSubmitted.value = false
        _uiState.value = GeminiUiState.Idle
    }

    fun clearChat() {
        _messages.value = emptyList()
        _uiState.value = GeminiUiState.Idle
        _chatInput.value = ""
        stopVoice()
    }

    fun sendMessage() {
        val message = _chatInput.value.trim()
        if (message.isBlank()) return

        _messages.value = _messages.value + ChatMessage(text = message, isFromUser = true)
        _chatInput.value = ""

        viewModelScope.launch {
            crewRepository.analyze(message = message, module = "mental_health")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _messages.value = _messages.value + ChatMessage(text = state.response, isFromUser = false)
                    }
                }
        }
    }
    
    // UI expects sendChatMessage
    fun sendChatMessage() = sendMessage()

    fun speakLatestResponse() {
        val last = _messages.value.lastOrNull { !it.isFromUser } ?: return
        viewModelScope.launch { elevenLabsRepo.speakMentalHealthResponse(last.text) }
    }

    fun speakMessage(text: String) {
        viewModelScope.launch { elevenLabsRepo.speakMentalHealthResponse(text) }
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

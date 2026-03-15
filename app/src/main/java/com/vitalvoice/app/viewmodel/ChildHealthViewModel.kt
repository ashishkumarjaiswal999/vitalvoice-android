package com.vitalvoice.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vitalvoice.app.api.PlaybackState
import com.vitalvoice.app.models.ChatMessage
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.repository.CrewRepository
import com.vitalvoice.app.repository.ElevenLabsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

val childHealthTopics = listOf(
    "Vaccination Schedule",
    "Fever & Teething",
    "Nutrition & Growth",
    "Sleep Patterns",
    "Common Rashes",
    "Milestones"
)

fun formatChildAge(months: Int): String {
    return when {
        months < 1 -> "Newborn"
        months < 12 -> "$months months"
        else -> {
            val years = months / 12
            val remainingMonths = months % 12
            if (remainingMonths == 0) "$years years"
            else "$years years, $remainingMonths months"
        }
    }
}

class ChildHealthViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _childName = MutableStateFlow("")
    val childName: StateFlow<String> = _childName.asStateFlow()

    private val _childAgeMonths = MutableStateFlow(0)
    val childAgeMonths: StateFlow<Int> = _childAgeMonths.asStateFlow()

    private val _queryText = MutableStateFlow("")
    val queryText: StateFlow<String> = _queryText.asStateFlow()

    private val _selectedTopic = MutableStateFlow("")
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    fun onChildNameChanged(name: String) { _childName.value = name }
    fun onAgeChanged(months: Int) { _childAgeMonths.value = months }
    fun onQueryChanged(query: String) { _queryText.value = query }

    fun selectQuickTopic(topic: String) {
        _selectedTopic.value = topic
        _queryText.value = "Tell me about $topic for a ${formatChildAge(_childAgeMonths.value)} old child."
        askQuestion()
    }

    fun resetQuery() {
        _queryText.value = ""
        _selectedTopic.value = ""
        _uiState.value = GeminiUiState.Idle
        stopVoice()
    }

    fun askQuestion() {
        val query = _queryText.value.trim()
        if (query.isBlank()) return

        val context = if (_childName.value.isNotBlank()) "Child's Name: ${_childName.value}. " else ""
        val ageContext = "Age: ${formatChildAge(_childAgeMonths.value)}. "
        val fullPrompt = "$context$ageContext$query"

        _uiState.value = GeminiUiState.Loading

        viewModelScope.launch {
            crewRepository.analyze(message = fullPrompt, module = "child_health")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        // In Child Health we don't necessarily need a chat history in the same way,
                        // but we'll store it just in case.
                        _messages.value = _messages.value + ChatMessage(text = state.response, isFromUser = false)
                    }
                }
        }
    }

    fun speakResponse() {
        val lastResponse = (uiState.value as? GeminiUiState.Success)?.response ?: return
        viewModelScope.launch { elevenLabsRepo.speakChildHealthAdvice(lastResponse) }
    }

    fun pauseVoice()  { elevenLabsRepo.pause() }
    fun resumeVoice() { elevenLabsRepo.resume() }
    fun stopVoice()   { elevenLabsRepo.stop() }

    override fun onCleared() {
        super.onCleared()
        elevenLabsRepo.stop()
    }
}

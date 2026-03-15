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

val geneticRiskTopics = listOf(
    "Type 2 Diabetes",
    "Breast Cancer (BRCA)",
    "Alzheimer's Disease",
    "Heart Disease",
    "Hypertension",
    "Cystic Fibrosis",
    "Huntington's"
)

class GeneticRiskViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    val history: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _queryText = MutableStateFlow("")
    val queryText: StateFlow<String> = _queryText.asStateFlow()

    private val _selectedTopic = MutableStateFlow("")
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    fun onQueryChanged(query: String) {
        _queryText.value = query
    }

    fun selectTopic(topic: String) {
        _selectedTopic.value = topic
        _queryText.value = "Explain the genetic risk factors for $topic."
        explainRisk()
    }

    fun reset() {
        _messages.value = emptyList()
        _uiState.value = GeminiUiState.Idle
        _queryText.value = ""
        _selectedTopic.value = ""
        stopVoice()
    }

    fun explainRisk() {
        val query = _queryText.value.trim()
        if (query.isBlank()) return

        _uiState.value = GeminiUiState.Loading
        _messages.value = _messages.value + ChatMessage(text = query, isFromUser = true)

        viewModelScope.launch {
            crewRepository.analyze(message = query, module = "genetic_risk")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _messages.value = _messages.value + ChatMessage(text = state.response, isFromUser = false)
                    }
                }
        }
    }

    fun speakResponse() {
        val lastResponse = (_uiState.value as? GeminiUiState.Success)?.response ?: return
        viewModelScope.launch {
            elevenLabsRepo.speakGeneticRiskInfo(lastResponse)
        }
    }

    fun pauseVoice()  { elevenLabsRepo.pause() }
    fun resumeVoice() { elevenLabsRepo.resume() }
    fun stopVoice()   { elevenLabsRepo.stop() }

    override fun onCleared() {
        super.onCleared()
        elevenLabsRepo.stop()
    }
}

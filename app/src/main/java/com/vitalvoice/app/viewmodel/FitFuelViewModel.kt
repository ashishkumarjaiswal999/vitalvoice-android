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

enum class FitGoal(val label: String, val emoji: String) {
    LOSE_WEIGHT("Lose Weight", "🔥"),
    BUILD_MUSCLE("Build Muscle", "💪"),
    STAY_FIT("Stay Fit", "🏃"),
    IMPROVE_DIET("Improve Diet", "🥗")
}

enum class FitnessLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class FitTopic(val emoji: String, val title: String, val query: String)

val fitFuelTopics = listOf(
    FitTopic("🥗", "Daily Meal Plan", "Give me a balanced daily meal plan"),
    FitTopic("💪", "Strength Routine", "A 20-minute bodyweight strength workout"),
    FitTopic("🍎", "Healthy Snacks", "Quick high-protein snack ideas"),
    FitTopic("🧘", "Flexibility", "Stretches to improve posture and flexibility"),
    FitTopic("⚡", "Energy Boosters", "Natural ways to increase energy levels"),
    FitTopic("😴", "Recovery Tips", "Best practices for muscle recovery")
)

class FitFuelViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _selectedGoal = MutableStateFlow(FitGoal.STAY_FIT)
    val selectedGoal: StateFlow<FitGoal> = _selectedGoal.asStateFlow()

    private val _fitnessLevel = MutableStateFlow(FitnessLevel.BEGINNER)
    val fitnessLevel: StateFlow<FitnessLevel> = _fitnessLevel.asStateFlow()

    private val _queryText = MutableStateFlow("")
    val queryText: StateFlow<String> = _queryText.asStateFlow()

    private val _selectedTopic = MutableStateFlow("")
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    private val _history = MutableStateFlow<List<ChatMessage>>(emptyList())
    val history: StateFlow<List<ChatMessage>> = _history.asStateFlow()

    fun selectGoal(goal: FitGoal) { _selectedGoal.value = goal }
    fun selectLevel(level: FitnessLevel) { _fitnessLevel.value = level }
    fun onQueryChanged(query: String) { _queryText.value = query }

    fun selectTopic(topicQuery: String) {
        _selectedTopic.value = topicQuery
        _queryText.value = topicQuery
        getAdvice()
    }

    fun reset() {
        _uiState.value = GeminiUiState.Idle
        _queryText.value = ""
        _selectedTopic.value = ""
        stopVoice()
    }

    fun getAdvice() {
        val query = _queryText.value.trim()
        if (query.isBlank()) return

        _uiState.value = GeminiUiState.Loading

        val context = "Goal: ${_selectedGoal.value.label}. Level: ${_fitnessLevel.value.label}. "
        val fullPrompt = "$context$query"

        viewModelScope.launch {
            crewRepository.analyze(message = fullPrompt, module = "fitfuel")
                .collectLatest { state ->
                    _uiState.value = state
                }
        }
    }

    fun speakResponse() {
        val response = (uiState.value as? GeminiUiState.Success)?.response ?: return
        viewModelScope.launch {
            elevenLabsRepo.speakFitFuelAdvice(response)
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

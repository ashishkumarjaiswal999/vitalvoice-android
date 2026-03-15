package com.vitalvoice.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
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

enum class ReportInputMode {
    CHOOSE,
    IMAGE, // Screen calls it IMAGE
    TEXT
}

data class ReportAnalysis(
    val type: String,
    val question: String,
    val answer: String
)

class ReportExplainerViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _inputMode = MutableStateFlow(ReportInputMode.CHOOSE)
    val inputMode: StateFlow<ReportInputMode> = _inputMode.asStateFlow()

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _reportText = MutableStateFlow("")
    val reportText: StateFlow<String> = _reportText.asStateFlow()

    private val _followUpQuestion = MutableStateFlow("")
    val followUpQuestion: StateFlow<String> = _followUpQuestion.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    private val _analysisHistory = MutableStateFlow<List<ReportAnalysis>>(emptyList())
    val analysisHistory: StateFlow<List<ReportAnalysis>> = _analysisHistory.asStateFlow()

    fun selectMode(mode: ReportInputMode) { _inputMode.value = mode }
    
    fun onCameraCapture(bitmap: Bitmap) {
        _selectedBitmap.value = bitmap
    }

    fun onImageUriSelected(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                _selectedBitmap.value = bitmap
            } catch (e: Exception) {
                _uiState.value = GeminiUiState.Error("Failed to load image")
            }
        }
    }

    fun onReportTextChanged(text: String) { _reportText.value = text }
    fun onFollowUpQuestionChanged(text: String) { _followUpQuestion.value = text }

    fun clearImage() { _selectedBitmap.value = null }
    
    fun resetToChoose() {
        _inputMode.value = ReportInputMode.CHOOSE
        _selectedBitmap.value = null
        _reportText.value = ""
        _followUpQuestion.value = ""
        _uiState.value = GeminiUiState.Idle
        stopVoice()
    }

    fun analyzeImageReport() {
        if (_selectedBitmap.value == null) return
        _uiState.value = GeminiUiState.Loading
        
        viewModelScope.launch {
            val prompt = if (_followUpQuestion.value.isNotBlank()) {
                "Analyze this report image and answer this specific question: ${_followUpQuestion.value}"
            } else {
                "Please analyze this medical report image and explain it in simple terms."
            }
            
            crewRepository.analyze(message = prompt, module = "report")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _analysisHistory.value = _analysisHistory.value + ReportAnalysis(
                            type     = "Image Scan",
                            question = if (_followUpQuestion.value.isNotBlank()) _followUpQuestion.value else "General explanation",
                            answer   = state.response
                        )
                    }
                }
        }
    }

    fun analyzeTextReport() {
        val text = _reportText.value.trim()
        if (text.isBlank()) return
        _uiState.value = GeminiUiState.Loading
        
        viewModelScope.launch {
            crewRepository.analyze(message = "Explain this medical report text: $text", module = "report")
                .collectLatest { state ->
                    _uiState.value = state
                    if (state is GeminiUiState.Success) {
                        _analysisHistory.value = _analysisHistory.value + ReportAnalysis(
                            type     = "Text Input",
                            question = if (text.length > 50) text.take(47) + "..." else text,
                            answer   = state.response
                        )
                    }
                }
        }
    }

    fun speakResponse() {
        val response = (uiState.value as? GeminiUiState.Success)?.response ?: return
        viewModelScope.launch { elevenLabsRepo.speakReportExplanation(response) }
    }

    fun pauseVoice()  { elevenLabsRepo.pause() }
    fun resumeVoice() { elevenLabsRepo.resume() }
    fun stopVoice()   { elevenLabsRepo.stop() }

    override fun onCleared() {
        super.onCleared()
        elevenLabsRepo.stop()
    }
}

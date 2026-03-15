package com.vitalvoice.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vitalvoice.app.api.PlaybackState
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.repository.CrewRepository
import com.vitalvoice.app.repository.ElevenLabsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

val dentalSymptoms = listOf(
    "Toothache",
    "Sensitive Teeth",
    "Bleeding Gums",
    "Bad Breath",
    "Broken Tooth",
    "Mouth Sores",
    "Swollen Jaw"
)

class DentalHealthViewModel(application: Application) : AndroidViewModel(application) {

    private val crewRepository = CrewRepository()
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _concernText = MutableStateFlow("")
    val concernText: StateFlow<String> = _concernText.asStateFlow()

    private val _selectedSymptom = MutableStateFlow("")
    val selectedSymptom: StateFlow<String> = _selectedSymptom.asStateFlow()

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    fun onCameraCapture(bitmap: Bitmap) {
        _selectedBitmap.value = bitmap
    }

    fun onGalleryPick(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                _selectedBitmap.value = bitmap
            } catch (e: Exception) {
                _uiState.value = GeminiUiState.Error("Failed to load image from gallery")
            }
        }
    }

    fun onConcernChanged(text: String) {
        _concernText.value = text
    }

    fun selectSymptom(symptom: String) {
        _selectedSymptom.value = if (_selectedSymptom.value == symptom) "" else symptom
    }

    fun clearImage() {
        _selectedBitmap.value = null
    }

    fun reset() {
        _selectedBitmap.value = null
        _concernText.value = ""
        _selectedSymptom.value = ""
        _uiState.value = GeminiUiState.Idle
        stopVoice()
    }

    fun analyse() {
        val concern = _concernText.value.trim()
        val symptom = _selectedSymptom.value
        if (concern.isBlank() && symptom.isBlank() && _selectedBitmap.value == null) return

        _uiState.value = GeminiUiState.Loading

        val prompt = buildString {
            append("Dental Concern Assessment. ")
            if (symptom.isNotBlank()) append("Main Symptom: $symptom. ")
            if (concern.isNotBlank()) append("Description: $concern. ")
            if (_selectedBitmap.value != null) append("An image of the concern has been provided for visual analysis.")
        }

        viewModelScope.launch {
            crewRepository.analyze(message = prompt, module = "dental")
                .collectLatest { state ->
                    _uiState.value = state
                }
        }
    }

    fun speakResponse() {
        val response = (uiState.value as? GeminiUiState.Success)?.response ?: return
        viewModelScope.launch {
            elevenLabsRepo.speakDentalAdvice(response)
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

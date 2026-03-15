package com.vitalvoice.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vitalvoice.app.api.GeminiResult
import com.vitalvoice.app.api.PlaybackState
import com.vitalvoice.app.data.Medicine
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.repository.ElevenLabsRepository
import com.vitalvoice.app.repository.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicineReminderViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val medicineRepo   = MedicineRepository.getInstance(application)
    private val elevenLabsRepo = ElevenLabsRepository.getInstance(application)

    // ── Medicine list from Room (reactive) ────────────────────────────────
    val medicines: StateFlow<List<Medicine>> =
        MutableStateFlow<List<Medicine>>(emptyList()).also { flow ->
            viewModelScope.launch {
                medicineRepo.getAllMedicines().collect { flow.value = it }
            }
        }

    val activeMedicineCount: StateFlow<Int> =
        MutableStateFlow(0).also { flow ->
            viewModelScope.launch {
                medicineRepo.getActiveMedicineCount().collect { flow.value = it }
            }
        }

    // ── Add medicine dialog state ─────────────────────────────────────────
    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    // ── AI info state ─────────────────────────────────────────────────────
    private val _aiInfoState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val aiInfoState: StateFlow<GeminiUiState> = _aiInfoState.asStateFlow()

    // ── Selected medicine (for detail view) ───────────────────────────────
    private val _selectedMedicine = MutableStateFlow<Medicine?>(null)
    val selectedMedicine: StateFlow<Medicine?> = _selectedMedicine.asStateFlow()

    // ── Snackbar message ──────────────────────────────────────────────────
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // ── Voice playback ────────────────────────────────────────────────────
    val playbackState: StateFlow<PlaybackState> = elevenLabsRepo.playbackState

    // ── Form state for Add dialog ─────────────────────────────────────────
    private val _formState = MutableStateFlow(MedicineFormState())
    val formState: StateFlow<MedicineFormState> = _formState.asStateFlow()

    // ── Dialog controls ───────────────────────────────────────────────────

    fun showAddMedicineDialog() {
        _formState.value  = MedicineFormState()
        _showAddDialog.value = true
    }

    fun hideAddMedicineDialog() {
        _showAddDialog.value = false
    }

    fun updateForm(update: MedicineFormState.() -> MedicineFormState) {
        _formState.value = _formState.value.update()
    }

    // ── CRUD operations ───────────────────────────────────────────────────

    fun addMedicine() {
        val form = _formState.value
        if (form.name.isBlank()) {
            _snackbarMessage.value = "Please enter a medicine name"
            return
        }
        if (form.selectedTimes.isEmpty()) {
            _snackbarMessage.value = "Please add at least one reminder time"
            return
        }

        viewModelScope.launch {
            val medicine = Medicine(
                name          = form.name.trim(),
                dosage        = form.dosage.trim(),
                frequency     = form.frequency,
                scheduleTimes = form.selectedTimes.joinToString(","),
                notes         = form.notes.trim(),
                colorIndex    = form.colorIndex
            )
            val newId = medicineRepo.addMedicine(medicine)
            _showAddDialog.value  = false
            _snackbarMessage.value = "✅ ${medicine.name} reminder added!"

            // Auto-fetch AI info for this medicine
            fetchAiInfo(medicine.copy(id = newId.toInt()))
        }
    }

    fun toggleMedicineActive(medicine: Medicine) {
        viewModelScope.launch {
            medicineRepo.toggleMedicineActive(medicine)
            val status = if (medicine.isActive) "paused" else "resumed"
            _snackbarMessage.value = "${medicine.name} $status"
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            medicineRepo.deleteMedicine(medicine)
            _snackbarMessage.value = "${medicine.name} deleted"
        }
    }

    // ── AI info ───────────────────────────────────────────────────────────

    fun fetchAiInfo(medicine: Medicine) {
        _selectedMedicine.value = medicine
        if (medicine.aiInfo.isNotBlank()) {
            // Already fetched — use cached version
            _aiInfoState.value = GeminiUiState.Success(medicine.aiInfo)
            return
        }

        _aiInfoState.value = GeminiUiState.Loading
        viewModelScope.launch {
            when (val result = medicineRepo.fetchAndSaveAiInfo(medicine)) {
                is GeminiResult.Success -> {
                    _aiInfoState.value = GeminiUiState.Success(result.text)
                    speakMedicineInfo(result.text)
                }
                is GeminiResult.Error -> {
                    _aiInfoState.value = GeminiUiState.Error(result.message)
                }
            }
        }
    }

    // ── Voice ─────────────────────────────────────────────────────────────

    fun speakMedicineInfo(text: String) {
        viewModelScope.launch {
            elevenLabsRepo.speakMedicineInfo(text)
        }
    }

    fun stopVoice()   = elevenLabsRepo.stop()
    fun pauseVoice()  = elevenLabsRepo.pause()
    fun resumeVoice() = elevenLabsRepo.resume()

    // ── Snackbar ──────────────────────────────────────────────────────────

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        elevenLabsRepo.stop()
    }
}

// ── Form state for Add Medicine dialog ────────────────────────────────────

data class MedicineFormState(
    val name          : String       = "",
    val dosage        : String       = "",
    val frequency     : String       = "Once daily",
    val notes         : String       = "",
    val selectedTimes : List<String> = emptyList(),
    val colorIndex    : Int          = 0,
    val showTimePicker: Boolean      = false
)
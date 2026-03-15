package com.vitalvoice.app.repository

import com.vitalvoice.app.api.CrewApiService
import com.vitalvoice.app.api.CrewRequest
import com.vitalvoice.app.api.CrewRetrofitClient
import com.vitalvoice.app.models.GeminiUiState
import com.vitalvoice.app.utils.LanguageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CrewRepository {

    private val api: CrewApiService = CrewRetrofitClient.instance

    /**
     * analyze — streams UI states (Loading -> Success/Error) back to the ViewModel.
     * Renamed parameter to 'message' to match all calling ViewModels.
     */
    fun analyze(message: String, module: String = "general"): Flow<GeminiUiState> = flow {
        emit(GeminiUiState.Loading)
        try {
            // Append language instruction
            val languageInstruction = LanguageManager.getLanguageInstruction()
            val messageWithLanguage = "$message\n\n[$languageInstruction]"

            val request  = CrewRequest(message = messageWithLanguage, module = module)
            val response = api.analyze(request)

            if (response.blocked) {
                emit(GeminiUiState.Error("Response blocked by safety filters."))
            } else {
                emit(GeminiUiState.Success(response.response))
            }
        } catch (e: Exception) {
            emit(GeminiUiState.Error(e.message ?: "Failed to connect to AI service"))
        }
    }
}

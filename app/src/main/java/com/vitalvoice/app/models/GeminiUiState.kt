package com.vitalvoice.app.models

/**
 * Shared UI state for all Gemini-powered module screens.
 *
 * Every ViewModel exposes a StateFlow<GeminiUiState> that
 * drives the Compose UI — loading spinners, response text, errors.
 *
 * Usage in ViewModel:
 *   private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
 *   val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()
 *
 * Usage in Compose:
 *   val uiState by viewModel.uiState.collectAsStateWithLifecycle()
 *   when (uiState) {
 *       is GeminiUiState.Idle    -> { ... }
 *       is GeminiUiState.Loading -> { CircularProgressIndicator() }
 *       is GeminiUiState.Success -> { Text(uiState.response) }
 *       is GeminiUiState.Error   -> { Text(uiState.message) }
 *       is GeminiUiState.Streaming -> { Text(uiState.partialText) }
 *   }
 */
sealed class GeminiUiState {

    /** Initial state — no request has been made yet */
    data object Idle : GeminiUiState()

    /** Request in progress — show loading indicator */
    data object Loading : GeminiUiState()

    /**
     * Streaming state — text arriving token by token.
     * The UI should display partialText and keep updating as
     * new tokens arrive from the Flow.
     */
    data class Streaming(val partialText: String) : GeminiUiState()

    /**
     * Full response received successfully.
     * @param response The complete text from Gemini
     * @param isVoiceReady True when ElevenLabs has been triggered for this response
     */
    data class Success(
        val response     : String,
        val isVoiceReady : Boolean = false
    ) : GeminiUiState()

    /**
     * An error occurred.
     * @param message User-friendly error message
     * @param isRetryable True if the user can retry the same request
     */
    data class Error(
        val message     : String,
        val isRetryable : Boolean = true
    ) : GeminiUiState()
}

/**
 * Chat message model for multi-turn conversations
 * (Mental Health, Rural Health Worker modules)
 */
data class ChatMessage(
    val id        : Long   = System.currentTimeMillis(),
    val text      : String,
    val isFromUser: Boolean,
    val timestamp : Long   = System.currentTimeMillis()
)

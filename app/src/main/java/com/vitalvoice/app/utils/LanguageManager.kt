package com.vitalvoice.app.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppLanguage(
    val code        : String,
    val displayName : String,
    val nativeName  : String,
    val flag        : String,
    val localeCode  : String  // for Android TTS & SpeechRecognizer
)

object LanguageManager {

    val supportedLanguages = listOf(
        AppLanguage("en", "English",    "English",    "🇬🇧", "en-IN"),
        AppLanguage("hi", "Hindi",      "हिंदी",       "🇮🇳", "hi-IN"),
        AppLanguage("bn", "Bengali",    "বাংলা",       "🇮🇳", "bn-IN"),
        AppLanguage("ta", "Tamil",      "தமிழ்",       "🇮🇳", "ta-IN"),
        AppLanguage("te", "Telugu",     "తెలుగు",      "🇮🇳", "te-IN"),
        AppLanguage("mr", "Marathi",    "मराठी",       "🇮🇳", "mr-IN"),
        AppLanguage("gu", "Gujarati",   "ગુજરાતી",     "🇮🇳", "gu-IN"),
        AppLanguage("kn", "Kannada",    "ಕನ್ನಡ",       "🇮🇳", "kn-IN"),
        AppLanguage("ml", "Malayalam",  "മലയാളം",      "🇮🇳", "ml-IN"),
        AppLanguage("pa", "Punjabi",    "ਪੰਜਾਬੀ",      "🇮🇳", "pa-IN")
    )

    private val _currentLanguage = MutableStateFlow(supportedLanguages[0])
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
    }

    fun getLanguageInstruction(): String {
        val lang = _currentLanguage.value
        return if (lang.code == "en") {
            "Respond in clear English."
        } else {
            "IMPORTANT: You MUST respond entirely in ${lang.displayName} (${lang.nativeName}). " +
                    "Do not use English except for medical terms that have no translation. " +
                    "Keep the response helpful and easy to understand."
        }
    }
}
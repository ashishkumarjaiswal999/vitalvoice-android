package com.vitalvoice.app.repository

import android.content.Context
import com.vitalvoice.app.api.ElevenLabsService
import com.vitalvoice.app.api.PlaybackState
import com.vitalvoice.app.api.VoiceModule
import kotlinx.coroutines.flow.StateFlow

/**
 * ElevenLabsRepository — clean MVVM repository wrapping ElevenLabsService.
 *
 * ViewModels call these named functions instead of touching the service
 * directly. Each function maps to a specific module's speaking context.
 */
class ElevenLabsRepository(context: Context) {

    private val service = ElevenLabsService.getInstance(context)

    /** Observe current playback state from the UI */
    val playbackState: StateFlow<PlaybackState> = service.playbackState

    val isPlaying: Boolean get() = service.isPlaying

    // ── Playback controls (used by all modules) ────────────────────────────
    fun pause()   = service.pause()
    fun resume()  = service.resume()
    fun stop()    = service.stop()
    fun release() = service.release()

    // ── Module-specific speak functions ───────────────────────────────────

    /** Module 1 — Symptom Checker: warm, clear voice */
    suspend fun speakSymptomResponse(text: String) =
        service.speak(text, VoiceModule.SYMPTOM_CHECKER)

    /** Module 2 — Medicine Reminder: clear, professional */
    suspend fun speakMedicineInfo(text: String) =
        service.speak(text, VoiceModule.MEDICINE_REMINDER)

    /** Module 3 — Mental Health: soft, empathetic voice */
    suspend fun speakMentalHealthResponse(text: String) =
        service.speak(text, VoiceModule.MENTAL_HEALTH)

    /** Module 4 — Report Explainer: measured, authoritative */
    suspend fun speakReportExplanation(text: String) =
        service.speak(text, VoiceModule.REPORT_EXPLAINER)

    /** Module 5 — Child Health: gentle, parent-friendly */
    suspend fun speakChildHealthAdvice(text: String) =
        service.speak(text, VoiceModule.CHILD_HEALTH)

    /** Module 6 — Emergency First Aid: commanding, urgent */
    suspend fun speakEmergencyGuidance(text: String) =
        service.speak(text, VoiceModule.EMERGENCY)

    /** Module 7 — Rural Health Worker: calm, clear field voice */
    suspend fun speakRuralHealthAdvice(text: String) =
        service.speak(text, VoiceModule.RURAL_HEALTH)

    /** Module 8 — Genetic Risk: authoritative educator */
    suspend fun speakGeneticRiskInfo(text: String) =
        service.speak(text, VoiceModule.GENETIC_RISK)

    /** Module 9 — Dental Health: friendly, approachable */
    suspend fun speakDentalAdvice(text: String) =
        service.speak(text, VoiceModule.DENTAL_HEALTH)

    /** Module 10 — Accessibility: maximum clarity, slow pacing */
    suspend fun speakAccessibleResponse(text: String) =
        service.speak(text, VoiceModule.ACCESSIBILITY)

    /** Module 11 — FitFuel: energetic coaching voice */
    suspend fun speakFitFuelAdvice(text: String) =
        service.speak(text, VoiceModule.FITFUEL)

    // ── Singleton ──────────────────────────────────────────────────────────
    companion object {
        @Volatile private var INSTANCE: ElevenLabsRepository? = null

        fun getInstance(context: Context): ElevenLabsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElevenLabsRepository(context.applicationContext)
                    .also { INSTANCE = it }
            }
        }
    }
}
package com.vitalvoice.app.api

/**
 * ElevenLabsVoices — centralised voice management for VitalVoice.
 *
 * Each module uses a specific voice persona chosen for its context:
 * - Warm/calm voices for Mental Health and Child Health
 * - Authoritative voices for Emergency First Aid
 * - Clear/slow voices for Accessibility Mode
 *
 * These are free ElevenLabs pre-made voices available on all plans.
 * You can replace any voice_id with your own cloned voice from
 * https://elevenlabs.io/voice-library
 */
object ElevenLabsVoices {

    // ── Pre-made voice IDs (available on free tier) ────────────────────────

    /** Rachel — warm, clear, professional female. Default Vita voice. */
    const val RACHEL = "21m00Tcm4TlvDq8ikWAM"

    /** Adam — deep, authoritative male. Used for Emergency First Aid. */
    const val ADAM = "pNInz6obpgDQGcFmaJgB"

    /** Bella — soft, gentle female. Used for Mental Health + Child Health. */
    const val BELLA = "EXAVITQu4vr4xnSDxMaL"

    /** Antoni — warm, friendly male. Used for FitFuel coaching. */
    const val ANTONI = "ErXwobaYiN019PkySvjV"

    /** Josh — conversational, calm male. Used for Rural Health Worker. */
    const val JOSH = "TxGEqnHWrfWFTfGW9XjX"

    /** Arnold — clear, measured male. Used for Report Explainer + Genetic Risk. */
    const val ARNOLD = "VR6AewLTigWG4xSOukaG"

    /** Elli — young, friendly female. Used for Dental Health. */
    const val ELLI = "MF3mGyEYCl7XYWbV9V6O"

    // ── Per-module voice assignments ───────────────────────────────────────

    /** Returns the best ElevenLabs voice ID for each module */
    fun getVoiceForModule(module: VoiceModule): String = when (module) {
        VoiceModule.SYMPTOM_CHECKER   -> RACHEL   // Warm, reassuring
        VoiceModule.MEDICINE_REMINDER -> RACHEL   // Clear and professional
        VoiceModule.MENTAL_HEALTH     -> BELLA    // Soft and empathetic
        VoiceModule.REPORT_EXPLAINER  -> ARNOLD   // Measured and clear
        VoiceModule.CHILD_HEALTH      -> BELLA    // Gentle, parent-friendly
        VoiceModule.EMERGENCY         -> ADAM     // Commanding, urgent
        VoiceModule.RURAL_HEALTH      -> JOSH     // Calm, field-ready
        VoiceModule.GENETIC_RISK      -> ARNOLD   // Authoritative educator
        VoiceModule.DENTAL_HEALTH     -> ELLI     // Friendly, approachable
        VoiceModule.ACCESSIBILITY     -> RACHEL   // Crystal clear
        VoiceModule.FITFUEL           -> ANTONI   // Energetic coach
    }

    /**
     * Returns voice settings tuned for each module.
     * Emergency uses high stability (calm under pressure).
     * Mental Health uses higher style for warmth.
     * Accessibility uses maximum stability for clarity.
     */
    fun getSettingsForModule(module: VoiceModule): VoiceSettings = when (module) {
        VoiceModule.EMERGENCY     -> VoiceSettings(
            stability         = 0.85f,  // Very stable — clear in panic
            similarity_boost  = 0.80f,
            style             = 0.10f,  // Low style — no drama, just clear
            use_speaker_boost = true
        )
        VoiceModule.MENTAL_HEALTH -> VoiceSettings(
            stability         = 0.55f,
            similarity_boost  = 0.75f,
            style             = 0.50f,  // Higher style — warm and expressive
            use_speaker_boost = true
        )
        VoiceModule.ACCESSIBILITY -> VoiceSettings(
            stability         = 0.90f,  // Maximum clarity
            similarity_boost  = 0.80f,
            style             = 0.05f,  // Minimal style variation
            use_speaker_boost = true
        )
        VoiceModule.FITFUEL       -> VoiceSettings(
            stability         = 0.50f,
            similarity_boost  = 0.75f,
            style             = 0.60f,  // Energetic and motivating
            use_speaker_boost = true
        )
        else                      -> VoiceSettings() // Balanced defaults
    }
}

/** Enum identifying each VitalVoice module for voice selection */
enum class VoiceModule {
    SYMPTOM_CHECKER,
    MEDICINE_REMINDER,
    MENTAL_HEALTH,
    REPORT_EXPLAINER,
    CHILD_HEALTH,
    EMERGENCY,
    RURAL_HEALTH,
    GENETIC_RISK,
    DENTAL_HEALTH,
    ACCESSIBILITY,
    FITFUEL
}

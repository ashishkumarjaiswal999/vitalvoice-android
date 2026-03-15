package com.vitalvoice.app.repository

import android.graphics.Bitmap
import com.vitalvoice.app.api.GeminiChatSession
import com.vitalvoice.app.api.GeminiPrompts
import com.vitalvoice.app.api.GeminiResult
import com.vitalvoice.app.api.GeminiService
import kotlinx.coroutines.flow.Flow

/**
 * GeminiRepository — single entry point for all Gemini AI calls across all 11 modules.
 *
 * Method name mapping from GeminiService:
 *  - Single-turn  → generateResponse(userMessage, systemPrompt)
 *  - Streaming    → generateResponseStream(userMessage, systemPrompt)
 *  - Vision       → analyzeImage(bitmap, userMessage, systemPrompt)
 *  - Chat         → startChat(systemPrompt)
 */
class GeminiRepository private constructor() {

    private val service = GeminiService()

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 1 — Symptom Checker
    // ─────────────────────────────────────────────────────────────────────

    fun startSymptomChat(): GeminiChatSession =
        service.startChat(GeminiPrompts.SYMPTOM_CHECKER)

    suspend fun checkSymptoms(symptoms: String): GeminiResult =
        service.generateResponse(symptoms, GeminiPrompts.SYMPTOM_CHECKER)

    fun checkSymptomsStream(symptoms: String): Flow<String> =
        service.generateResponseStream(symptoms, GeminiPrompts.SYMPTOM_CHECKER)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 2 — Medicine Reminder
    // ─────────────────────────────────────────────────────────────────────

    suspend fun getMedicineInfo(medicineName: String): GeminiResult =
        service.generateResponse(
            userMessage  = "Explain this medicine: $medicineName",
            systemPrompt = GeminiPrompts.MEDICINE_REMINDER
        )

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 3 — Mental Health Check-in
    // ─────────────────────────────────────────────────────────────────────

    fun startMentalHealthChat(): GeminiChatSession =
        service.startChat(GeminiPrompts.MENTAL_HEALTH)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 4 — Medical Report Explainer
    // ─────────────────────────────────────────────────────────────────────

    suspend fun explainReportFromImage(bitmap: Bitmap, question: String): GeminiResult =
        service.analyzeImage(
            bitmap       = bitmap,
            userMessage  = question,
            systemPrompt = GeminiPrompts.REPORT_EXPLAINER
        )

    suspend fun explainReportFromText(reportText: String): GeminiResult =
        service.generateResponse(
            userMessage  = "Explain this medical report in plain English:\n\n$reportText",
            systemPrompt = GeminiPrompts.REPORT_EXPLAINER
        )

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 5 — Child Health Tracker
    // ─────────────────────────────────────────────────────────────────────

    suspend fun getChildHealthAdvice(query: String, ageMonths: Int): GeminiResult {
        val ageContext = when {
            ageMonths < 1  -> "The child is a newborn."
            ageMonths < 12 -> "The child is $ageMonths months old."
            else           -> {
                val y = ageMonths / 12
                val m = ageMonths % 12
                "The child is $y year${if (y == 1) "" else "s"}${if (m > 0) " and $m month${if (m == 1) "" else "s"}" else ""} old."
            }
        }
        return service.generateResponse(
            userMessage  = "$ageContext\n\nQuestion: $query",
            systemPrompt = GeminiPrompts.CHILD_HEALTH
        )
    }

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 6 — Emergency First Aid
    // ─────────────────────────────────────────────────────────────────────

    fun getEmergencyGuidanceStream(emergency: String): Flow<String> =
        service.generateResponseStream(emergency, GeminiPrompts.EMERGENCY_FIRST_AID)

    suspend fun getEmergencyGuidance(emergency: String): GeminiResult =
        service.generateResponse(emergency, GeminiPrompts.EMERGENCY_FIRST_AID)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 7 — Rural Health Worker
    // ─────────────────────────────────────────────────────────────────────

    fun startRuralHealthChat(): GeminiChatSession =
        service.startChat(GeminiPrompts.RURAL_HEALTH_WORKER)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 8 — Genetic Risk Explainer
    // ─────────────────────────────────────────────────────────────────────

    suspend fun explainGeneticRisk(topic: String): GeminiResult =
        service.generateResponse(topic, GeminiPrompts.GENETIC_RISK)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 9 — Dental Health AI
    // ─────────────────────────────────────────────────────────────────────

    suspend fun analyzeDentalImage(bitmap: Bitmap, concern: String): GeminiResult =
        service.analyzeImage(
            bitmap       = bitmap,
            userMessage  = concern,
            systemPrompt = GeminiPrompts.DENTAL_HEALTH
        )

    suspend fun getDentalAdvice(concern: String): GeminiResult =
        service.generateResponse(concern, GeminiPrompts.DENTAL_HEALTH)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 10 — Accessibility Mode
    // ─────────────────────────────────────────────────────────────────────

    suspend fun getAccessibleResponse(query: String): GeminiResult =
        service.generateResponse(query, GeminiPrompts.ACCESSIBILITY_MODE)

    // ─────────────────────────────────────────────────────────────────────
    // MODULE 11 — FitFuel
    // ─────────────────────────────────────────────────────────────────────

    suspend fun getFitFuelAdvice(enrichedQuery: String): GeminiResult =
        service.generateResponse(enrichedQuery, GeminiPrompts.FITFUEL)

    // ─────────────────────────────────────────────────────────────────────
    // Singleton
    // ─────────────────────────────────────────────────────────────────────

    companion object {
        @Volatile private var INSTANCE: GeminiRepository? = null

        fun getInstance(): GeminiRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: GeminiRepository().also { INSTANCE = it }
            }
    }
}
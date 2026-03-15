package com.vitalvoice.app.repository

import android.content.Context
import com.vitalvoice.app.api.GeminiPrompts
import com.vitalvoice.app.api.GeminiResult
import com.vitalvoice.app.api.GeminiService
import com.vitalvoice.app.data.Medicine
import com.vitalvoice.app.data.VitalVoiceDatabase
import com.vitalvoice.app.utils.MedicineReminderWorker
import kotlinx.coroutines.flow.Flow

/**
 * MedicineRepository — single source of truth for the Medicine Reminder module.
 *
 * Coordinates:
 * - Room DB (CRUD for medicines)
 * - WorkManager (scheduling/cancelling notifications)
 * - Gemini (fetching AI info about medicines)
 */
class MedicineRepository(private val context: Context) {

    private val db          = VitalVoiceDatabase.getInstance(context)
    private val dao         = db.medicineDao()
    private val geminiService = GeminiService()

    // ── Read ───────────────────────────────────────────────────────────────

    fun getAllMedicines(): Flow<List<Medicine>> = dao.getAllMedicines()

    fun getActiveMedicineCount(): Flow<Int> = dao.getActiveMedicineCount()

    suspend fun getMedicineById(id: Int): Medicine? = dao.getMedicineById(id)

    // ── Create ─────────────────────────────────────────────────────────────

    /**
     * Adds a new medicine and immediately schedules its WorkManager reminders.
     * Returns the new medicine's ID.
     */
    suspend fun addMedicine(medicine: Medicine): Long {
        val newId = dao.insertMedicine(medicine)

        // Schedule WorkManager notifications for all dose times
        MedicineReminderWorker.scheduleAllRemindersForMedicine(
            context       = context,
            medicineId    = newId.toInt(),
            medicineName  = medicine.name,
            dosage        = medicine.dosage,
            scheduleTimes = medicine.scheduleTimes
        )
        return newId
    }

    // ── Update ─────────────────────────────────────────────────────────────

    /**
     * Updates a medicine and reschedules its reminders.
     */
    suspend fun updateMedicine(medicine: Medicine) {
        dao.updateMedicine(medicine)

        // Cancel old schedule and create new one
        if (medicine.isActive) {
            MedicineReminderWorker.scheduleAllRemindersForMedicine(
                context       = context,
                medicineId    = medicine.id,
                medicineName  = medicine.name,
                dosage        = medicine.dosage,
                scheduleTimes = medicine.scheduleTimes
            )
        } else {
            MedicineReminderWorker.cancelRemindersForMedicine(context, medicine.id)
        }
    }

    /**
     * Toggles a medicine's active status.
     * Schedules or cancels reminders accordingly.
     */
    suspend fun toggleMedicineActive(medicine: Medicine) {
        val newStatus = !medicine.isActive
        dao.setActiveStatus(medicine.id, newStatus)

        if (newStatus) {
            MedicineReminderWorker.scheduleAllRemindersForMedicine(
                context       = context,
                medicineId    = medicine.id,
                medicineName  = medicine.name,
                dosage        = medicine.dosage,
                scheduleTimes = medicine.scheduleTimes
            )
        } else {
            MedicineReminderWorker.cancelRemindersForMedicine(context, medicine.id)
        }
    }

    // ── Delete ─────────────────────────────────────────────────────────────

    /**
     * Deletes a medicine and cancels all its WorkManager reminders.
     */
    suspend fun deleteMedicine(medicine: Medicine) {
        MedicineReminderWorker.cancelRemindersForMedicine(context, medicine.id)
        dao.deleteMedicine(medicine)
    }

    // ── AI Info ────────────────────────────────────────────────────────────

    /**
     * Fetches AI-generated medicine information from Gemini
     * and saves it to the database.
     */
    suspend fun fetchAndSaveAiInfo(medicine: Medicine): GeminiResult {
        val result = geminiService.generateResponse(
            userMessage  = "Tell me about: ${medicine.name} ${medicine.dosage}",
            systemPrompt = GeminiPrompts.MEDICINE_REMINDER
        )
        if (result is GeminiResult.Success) {
            dao.updateAiInfo(medicine.id, result.text)
        }
        return result
    }

    // ── Reschedule all (used after reboot) ─────────────────────────────────

    /**
     * Called by RescheduleRemindersWorker after device reboot.
     * Re-queues all active medicine reminders.
     */
    suspend fun rescheduleAllActive() {
        dao.getActiveMedicines().forEach { medicine ->
            MedicineReminderWorker.scheduleAllRemindersForMedicine(
                context       = context,
                medicineId    = medicine.id,
                medicineName  = medicine.name,
                dosage        = medicine.dosage,
                scheduleTimes = medicine.scheduleTimes
            )
        }
    }

    // ── Singleton ──────────────────────────────────────────────────────────
    companion object {
        @Volatile private var INSTANCE: MedicineRepository? = null

        fun getInstance(context: Context): MedicineRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MedicineRepository(context.applicationContext)
                    .also { INSTANCE = it }
            }
        }
    }
}
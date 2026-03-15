package com.vitalvoice.app.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Re-enqueues all active medicine reminders after device reboot.
 * Queries the Room database for active reminders and reschedules each one.
 * Full implementation will be added in the Medicine Reminder module (STEP N).
 */
class RescheduleRemindersWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            com.vitalvoice.app.repository.MedicineRepository
                .getInstance(applicationContext)
                .rescheduleAllActive()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
package com.vitalvoice.app.utils

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.vitalvoice.app.MainActivity
import com.vitalvoice.app.R
import com.vitalvoice.app.VitalVoiceApp
import com.vitalvoice.app.data.VitalVoiceDatabase
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * MedicineReminderWorker — fires at the exact scheduled time for each medicine.
 *
 * Each medicine dose creates one OneTimeWorkRequest with an initial delay
 * calculated from the current time to the scheduled dose time.
 * After firing, it reschedules itself for the next occurrence.
 */
class MedicineReminderWorker(
    private val context: Context,
    params             : WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val medicineId   = inputData.getInt(KEY_MEDICINE_ID, -1)
        val medicineName = inputData.getString(KEY_MEDICINE_NAME) ?: "Medicine"
        val dosage       = inputData.getString(KEY_DOSAGE) ?: ""
        val hour         = inputData.getInt(KEY_HOUR, 0)
        val minute       = inputData.getInt(KEY_MINUTE, 0)

        if (medicineId == -1) return Result.failure()

        // Check if medicine is still active in DB
        val db       = VitalVoiceDatabase.getInstance(context)
        val medicine = db.medicineDao().getMedicineById(medicineId)

        if (medicine == null || !medicine.isActive) {
            return Result.success() // Silently skip inactive medicines
        }

        // Fire the notification
        showReminderNotification(
            medicineId   = medicineId,
            medicineName = medicineName,
            dosage       = dosage,
            hour         = hour,
            minute       = minute
        )

        // Reschedule for next day (same time)
        scheduleSingleReminder(
            context      = context,
            medicineId   = medicineId,
            medicineName = medicineName,
            dosage       = dosage,
            hour         = hour,
            minute       = minute
        )

        return Result.success()
    }

    private fun showReminderNotification(
        medicineId   : Int,
        medicineName : String,
        dosage       : String,
        hour         : Int,
        minute       : Int
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Deep-link intent to open the app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "medicine_reminder")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            medicineId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val h      = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
        val m      = minute.toString().padStart(2, '0')
        val ampm   = if (hour >= 12) "PM" else "AM"
        val timeStr = "$h:$m $ampm"

        val notification = NotificationCompat.Builder(context, VitalVoiceApp.CHANNEL_MEDICINE)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("💊 Time for $medicineName")
            .setContentText(
                if (dosage.isNotBlank()) "Take $dosage at $timeStr"
                else "Scheduled dose at $timeStr"
            )
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "It's time to take your $medicineName.\n" +
                                (if (dosage.isNotBlank()) "Dosage: $dosage\n" else "") +
                                "Scheduled: $timeStr"
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .build()

        // Use medicineId as notification ID so each medicine has its own notification
        notificationManager.notify(medicineId * 100 + hour, notification)
    }

    companion object {
        const val KEY_MEDICINE_ID   = "medicine_id"
        const val KEY_MEDICINE_NAME = "medicine_name"
        const val KEY_DOSAGE        = "dosage"
        const val KEY_HOUR          = "hour"
        const val KEY_MINUTE        = "minute"

        /**
         * Schedules a single one-time reminder for a specific medicine dose time.
         * Automatically calculates delay to the next occurrence of that time.
         */
        fun scheduleSingleReminder(
            context      : Context,
            medicineId   : Int,
            medicineName : String,
            dosage       : String,
            hour         : Int,
            minute       : Int
        ) {
            val delayMillis = calculateDelayMillis(hour, minute)

            val inputData = workDataOf(
                KEY_MEDICINE_ID   to medicineId,
                KEY_MEDICINE_NAME to medicineName,
                KEY_DOSAGE        to dosage,
                KEY_HOUR          to hour,
                KEY_MINUTE        to minute
            )

            val workRequest = OneTimeWorkRequestBuilder<MedicineReminderWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(inputData)
                .addTag("medicine_$medicineId")
                .addTag("medicine_${medicineId}_${hour}_${minute}")
                .build()

            WorkManager.getInstance(context).enqueue(workRequest)
        }

        /**
         * Schedules all dose times for a single medicine.
         * Called when a medicine is added or reactivated.
         */
        fun scheduleAllRemindersForMedicine(
            context      : Context,
            medicineId   : Int,
            medicineName : String,
            dosage       : String,
            scheduleTimes: String
        ) {
            // Cancel existing reminders for this medicine first
            cancelRemindersForMedicine(context, medicineId)

            scheduleTimes
                .split(",")
                .filter { it.isNotBlank() }
                .forEach { timeStr ->
                    val parts = timeStr.trim().split(":")
                    if (parts.size == 2) {
                        val hour   = parts[0].toIntOrNull() ?: return@forEach
                        val minute = parts[1].toIntOrNull() ?: return@forEach
                        scheduleSingleReminder(
                            context      = context,
                            medicineId   = medicineId,
                            medicineName = medicineName,
                            dosage       = dosage,
                            hour         = hour,
                            minute       = minute
                        )
                    }
                }
        }

        /**
         * Cancels all WorkManager tasks for a specific medicine.
         * Called when medicine is deleted or deactivated.
         */
        fun cancelRemindersForMedicine(context: Context, medicineId: Int) {
            WorkManager.getInstance(context).cancelAllWorkByTag("medicine_$medicineId")
        }

        /**
         * Calculates millisecond delay from now until the next occurrence of
         * the given hour:minute. If that time has already passed today,
         * it schedules for tomorrow.
         */
        private fun calculateDelayMillis(hour: Int, minute: Int): Long {
            val now    = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            // If target time is in the past today, schedule for tomorrow
            if (target.timeInMillis <= now.timeInMillis) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            return target.timeInMillis - now.timeInMillis
        }
    }
}
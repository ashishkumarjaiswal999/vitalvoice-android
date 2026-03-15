package com.vitalvoice.app.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/**
 * Listens for BOOT_COMPLETED broadcast.
 * When the device restarts, WorkManager tasks are cleared —
 * this receiver re-enqueues all pending medicine reminders.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            // Re-schedule medicine reminders after reboot
            // The actual worker will query Room DB for active reminders
            val rescheduleRequest = OneTimeWorkRequestBuilder<RescheduleRemindersWorker>()
                .build()
            WorkManager.getInstance(context).enqueue(rescheduleRequest)
        }
    }
}

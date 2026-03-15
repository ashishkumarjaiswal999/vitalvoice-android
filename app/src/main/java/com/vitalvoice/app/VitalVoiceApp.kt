package com.vitalvoice.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class VitalVoiceApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            // Medicine Reminder Channel
            NotificationChannel(
                CHANNEL_MEDICINE,
                "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for scheduled medicine doses"
                enableVibration(true)
                manager.createNotificationChannel(this)
            }

            // General Health Alerts Channel
            NotificationChannel(
                CHANNEL_HEALTH,
                "Health Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General health tips and check-in reminders"
                manager.createNotificationChannel(this)
            }

            // Emergency Channel
            NotificationChannel(
                CHANNEL_EMERGENCY,
                "Emergency Alerts",
                NotificationManager.IMPORTANCE_MAX
            ).apply {
                description = "Critical emergency notifications"
                enableVibration(true)
                manager.createNotificationChannel(this)
            }
        }
    }

    companion object {
        const val CHANNEL_MEDICINE  = "medicine_reminders"
        const val CHANNEL_HEALTH    = "health_alerts"
        const val CHANNEL_EMERGENCY = "emergency_alerts"
    }
}

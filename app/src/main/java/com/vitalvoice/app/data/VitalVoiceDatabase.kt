package com.vitalvoice.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * VitalVoiceDatabase — central Room database.
 *
 * Version history:
 *  v1 — Medicine Reminder (Medicine entity)
 *  v2 — Mental Health Check-in (MentalHealthEntry entity)
 *
 * fallbackToDestructiveMigration() is used for the hackathon MVP.
 * Replace with proper Migration objects before production release.
 */
@Database(
    entities = [
        Medicine::class,
        MentalHealthEntry::class
    ],
    version      = 2,
    exportSchema = false
)
abstract class VitalVoiceDatabase : RoomDatabase() {

    abstract fun medicineDao()     : MedicineDao
    abstract fun mentalHealthDao() : MentalHealthDao

    companion object {
        @Volatile
        private var INSTANCE: VitalVoiceDatabase? = null

        fun getInstance(context: Context): VitalVoiceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitalVoiceDatabase::class.java,
                    "vitalvoice_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
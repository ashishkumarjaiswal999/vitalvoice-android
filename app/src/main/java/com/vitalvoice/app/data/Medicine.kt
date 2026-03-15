package com.vitalvoice.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Medicine — Room entity representing a single medicine reminder.
 *
 * Each medicine has:
 * - Basic info (name, dosage, notes)
 * - Schedule (times per day, specific hours/minutes)
 * - Status (active/inactive)
 * - AI-generated info fetched from Gemini (optional)
 */
@Entity(tableName = "medicines")
data class Medicine(

    @PrimaryKey(autoGenerate = true)
    val id          : Int     = 0,

    /** Medicine name e.g. "Paracetamol 500mg" */
    val name        : String,

    /** Dosage string e.g. "1 tablet", "5ml", "2 capsules" */
    val dosage      : String,

    /** Frequency label e.g. "Once daily", "Twice daily", "3 times a day" */
    val frequency   : String,

    /**
     * Scheduled times stored as comma-separated "HH:mm" strings.
     * e.g. "08:00,14:00,20:00" for three times a day.
     */
    val scheduleTimes : String,

    /** Optional notes e.g. "Take after meals", "With plenty of water" */
    val notes       : String   = "",

    /** Whether this reminder is currently active */
    val isActive    : Boolean  = true,

    /** Color index (0-5) for card color on UI */
    val colorIndex  : Int      = 0,

    /** AI-generated info about this medicine from Gemini */
    val aiInfo      : String   = "",

    /** Timestamp when this reminder was created */
    val createdAt   : Long     = System.currentTimeMillis(),

    /** Start date in millis (0 = today) */
    val startDate   : Long     = System.currentTimeMillis(),

    /** End date in millis (0 = no end date) */
    val endDate     : Long     = 0L
)

// ── Helper extensions ──────────────────────────────────────────────────────

/** Parses scheduleTimes string into list of Pair(hour, minute) */
fun Medicine.getScheduleList(): List<Pair<Int, Int>> {
    return scheduleTimes
        .split(",")
        .filter { it.isNotBlank() }
        .mapNotNull { time ->
            val parts = time.trim().split(":")
            if (parts.size == 2) {
                val hour   = parts[0].toIntOrNull() ?: return@mapNotNull null
                val minute = parts[1].toIntOrNull() ?: return@mapNotNull null
                Pair(hour, minute)
            } else null
        }
}

/** Returns a readable display string for the schedule */
fun Medicine.getScheduleDisplay(): String {
    val times = getScheduleList()
    return times.joinToString(" · ") { (hour, minute) ->
        val h   = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
        val m   = minute.toString().padStart(2, '0')
        val ampm = if (hour >= 12) "PM" else "AM"
        "$h:$m $ampm"
    }
}

/** Medicine card colors — pastel palette */
val medicineCardColors = listOf(
    0xFF_E8F5E9.toInt(),  // Light green
    0xFF_E3F2FD.toInt(),  // Light blue
    0xFF_FFF3E0.toInt(),  // Light orange
    0xFF_F3E5F5.toInt(),  // Light purple
    0xFF_E0F7FA.toInt(),  // Light cyan
    0xFF_FCE4EC.toInt()   // Light pink
)
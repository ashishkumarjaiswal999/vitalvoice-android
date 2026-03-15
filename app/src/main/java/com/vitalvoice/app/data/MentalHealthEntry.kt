package com.vitalvoice.app.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ── Entity ─────────────────────────────────────────────────────────────────

/**
 * MentalHealthEntry — persists each daily mood check-in.
 *
 * Stores mood score, emotions, journal note, and the
 * AI response so users can review past check-ins.
 */
@Entity(tableName = "mental_health_entries")
data class MentalHealthEntry(

    @PrimaryKey(autoGenerate = true)
    val id            : Int    = 0,

    /** Mood score 1–5 (1=Very Low, 5=Very Good) */
    val moodScore     : Int,

    /** Selected emotion tags e.g. "Anxious,Tired,Hopeful" */
    val emotions      : String = "",

    /** Optional journal text the user typed */
    val journalNote   : String = "",

    /** Vita's AI response for this check-in */
    val aiResponse    : String = "",

    /** Date string "yyyy-MM-dd" for grouping */
    val date          : String,

    /** Full timestamp for sorting */
    val timestamp     : Long   = System.currentTimeMillis()
)

// ── DAO ────────────────────────────────────────────────────────────────────

@Dao
interface MentalHealthDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: MentalHealthEntry): Long

    /** All entries, newest first — for history list */
    @Query("SELECT * FROM mental_health_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<MentalHealthEntry>>

    /** Last 7 entries for weekly mood chart */
    @Query("SELECT * FROM mental_health_entries ORDER BY timestamp DESC LIMIT 7")
    suspend fun getLastSevenEntries(): List<MentalHealthEntry>

    /** Today's entry (if exists) */
    @Query("SELECT * FROM mental_health_entries WHERE date = :date LIMIT 1")
    suspend fun getEntryForDate(date: String): MentalHealthEntry?

    /** Average mood score for the last 7 days */
    @Query("SELECT AVG(moodScore) FROM mental_health_entries ORDER BY timestamp DESC LIMIT 7")
    suspend fun getAverageMoodLastWeek(): Float?

    @Query("DELETE FROM mental_health_entries WHERE id = :id")
    suspend fun deleteEntry(id: Int)
}

// ── Mood level helpers ─────────────────────────────────────────────────────

enum class MoodLevel(
    val score     : Int,
    val label     : String,
    val emoji     : String,
    val colorHex  : Long
) {
    VERY_LOW  (1, "Very Low",  "😞", 0xFF_EF9A9A),
    LOW       (2, "Low",       "😕", 0xFF_FFCC80),
    NEUTRAL   (3, "Okay",      "😐", 0xFF_FFF176),
    GOOD      (4, "Good",      "🙂", 0xFF_A5D6A7),
    VERY_GOOD (5, "Very Good", "😄", 0xFF_80DEEA);

    companion object {
        fun fromScore(score: Int) = entries.firstOrNull { it.score == score } ?: NEUTRAL
    }
}

/** Common emotion tags shown as selectable chips */
val emotionTags = listOf(
    "Happy", "Anxious", "Sad", "Angry", "Tired",
    "Hopeful", "Overwhelmed", "Grateful", "Lonely",
    "Calm", "Stressed", "Excited", "Confused", "Loved"
)
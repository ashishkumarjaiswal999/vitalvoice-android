package com.vitalvoice.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {

    // ── Create ─────────────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    // ── Read ───────────────────────────────────────────────────────────────

    /** Observe all medicines — UI auto-updates when DB changes */
    @Query("SELECT * FROM medicines ORDER BY createdAt DESC")
    fun getAllMedicines(): Flow<List<Medicine>>

    /** Get only active medicines (for WorkManager scheduling) */
    @Query("SELECT * FROM medicines WHERE isActive = 1")
    suspend fun getActiveMedicines(): List<Medicine>

    /** Get medicine by ID */
    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: Int): Medicine?

    /** Get count of active medicines */
    @Query("SELECT COUNT(*) FROM medicines WHERE isActive = 1")
    fun getActiveMedicineCount(): Flow<Int>

    // ── Update ─────────────────────────────────────────────────────────────
    @Update
    suspend fun updateMedicine(medicine: Medicine)

    /** Toggle active/inactive status */
    @Query("UPDATE medicines SET isActive = :isActive WHERE id = :id")
    suspend fun setActiveStatus(id: Int, isActive: Boolean)

    /** Update AI info from Gemini */
    @Query("UPDATE medicines SET aiInfo = :aiInfo WHERE id = :id")
    suspend fun updateAiInfo(id: Int, aiInfo: String)

    // ── Delete ─────────────────────────────────────────────────────────────
    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Int)

    @Query("DELETE FROM medicines")
    suspend fun deleteAllMedicines()
}
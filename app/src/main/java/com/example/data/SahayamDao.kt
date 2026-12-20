package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SahayamDao {
    // Sugar Logs
    @Query("SELECT * FROM sugar_logs ORDER BY timestamp DESC")
    fun observeSugarLogs(): Flow<List<SugarLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSugarLog(entry: SugarLogEntity)

    @Query("DELETE FROM sugar_logs WHERE id = :id")
    suspend fun deleteSugarLog(id: Long)

    // BP Logs
    @Query("SELECT * FROM bp_logs ORDER BY timestamp DESC")
    fun observeBpLogs(): Flow<List<BpLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBpLog(entry: BpLogEntity)

    @Query("DELETE FROM bp_logs WHERE id = :id")
    suspend fun deleteBpLog(id: Long)

    // Medicines
    @Query("SELECT * FROM medicines ORDER BY createdAt DESC")
    fun observeMedicines(): Flow<List<MedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity)

    @Query("UPDATE medicines SET lastTakenDate = :date WHERE id = :id")
    suspend fun updateMedicineTakenDate(id: Long, date: String?)

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicine(id: Long)

    // Emergency Card
    @Query("SELECT * FROM emergency_card WHERE id = 1 LIMIT 1")
    fun observeEmergencyCard(): Flow<EmergencyCardEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveEmergencyCard(card: EmergencyCardEntity)

    // Weight Logs
    @Query("SELECT * FROM weight_logs ORDER BY timestamp DESC")
    fun observeWeightLogs(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(entry: WeightLogEntity)

    @Query("DELETE FROM weight_logs WHERE id = :id")
    suspend fun deleteWeightLog(id: Long)

    // Test Reminders
    @Query("SELECT * FROM test_reminders")
    fun observeTestReminders(): Flow<List<TestReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTestReminder(reminder: TestReminderEntity)
}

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

    // Medicine Refill
    @Query("UPDATE medicines SET tabletsLeft = :tabletsLeft WHERE id = :id")
    suspend fun updateMedicineTabletsLeft(id: Long, tabletsLeft: Int)

    @Query("UPDATE medicines SET lastTakenDate = :date, tabletsLeft = :tabletsLeft WHERE id = :id")
    suspend fun updateMedicineTakenAndRefill(id: Long, date: String?, tabletsLeft: Int)

    // Walk Logs
    @Query("SELECT * FROM walk_logs ORDER BY timestamp DESC")
    fun observeWalkLogs(): Flow<List<WalkLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalkLog(entry: WalkLogEntity)

    @Query("DELETE FROM walk_logs WHERE id = :id")
    suspend fun deleteWalkLog(id: Long)

    // ASHA Notes
    @Query("SELECT * FROM asha_notes")
    fun observeAshaNotes(): Flow<List<AshaNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAshaNote(note: AshaNoteEntity)

    // Telemedicine Bookings
    @Query("SELECT * FROM telemedicine_bookings ORDER BY createdAt DESC")
    fun observeTelemedicineBookings(): Flow<List<TelemedicineBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTelemedicineBooking(booking: TelemedicineBookingEntity)

    @Query("DELETE FROM telemedicine_bookings WHERE id = :id")
    suspend fun deleteTelemedicineBooking(id: Long)

    // Symptom Checks
    @Query("SELECT * FROM symptom_checks ORDER BY timestamp DESC")
    fun observeSymptomChecks(): Flow<List<SymptomCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptomCheck(check: SymptomCheckEntity)

    @Query("DELETE FROM symptom_checks WHERE id = :id")
    suspend fun deleteSymptomCheck(id: Long)

    // Custom Clinics
    @Query("SELECT * FROM custom_clinics ORDER BY distanceKm ASC")
    fun observeCustomClinics(): Flow<List<CustomClinicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomClinic(clinic: CustomClinicEntity)

    @Query("DELETE FROM custom_clinics WHERE id = :id")
    suspend fun deleteCustomClinic(id: Long)

    // Clear all user data (DPDP / HIPAA delete request)
    @Query("DELETE FROM sugar_logs")
    suspend fun clearSugarLogs()

    @Query("DELETE FROM bp_logs")
    suspend fun clearBpLogs()

    @Query("DELETE FROM weight_logs")
    suspend fun clearWeightLogs()

    @Query("DELETE FROM medicines")
    suspend fun clearMedicines()

    @Query("DELETE FROM test_reminders")
    suspend fun clearTestReminders()

    @Query("DELETE FROM emergency_card")
    suspend fun clearEmergencyCard()

    @Query("DELETE FROM walk_logs")
    suspend fun clearWalkLogs()

    @Query("DELETE FROM asha_notes")
    suspend fun clearAshaNotes()

    @Query("DELETE FROM telemedicine_bookings")
    suspend fun clearTelemedicineBookings()

    @Query("DELETE FROM symptom_checks")
    suspend fun clearSymptomChecks()

    @Query("DELETE FROM custom_clinics")
    suspend fun clearCustomClinics()
}

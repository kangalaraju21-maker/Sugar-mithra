package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SahayamRepository(
    private val dao: SahayamDao,
    private val pinPreferences: PinPreferences
) {
    val sugarLogs: Flow<List<SugarLogEntity>> = dao.observeSugarLogs()
    val bpLogs: Flow<List<BpLogEntity>> = dao.observeBpLogs()
    val medicines: Flow<List<MedicineEntity>> = dao.observeMedicines()
    val emergencyCard: Flow<EmergencyCardEntity> = dao.observeEmergencyCard()
        .map { it ?: EmergencyCardEntity() }
    val weightLogs: Flow<List<WeightLogEntity>> = dao.observeWeightLogs()
    val testReminders: Flow<List<TestReminderEntity>> = dao.observeTestReminders()

    suspend fun addSugarLog(value: Int, mealType: SugarMealType) {
        dao.insertSugarLog(
            SugarLogEntity(
                value = value,
                mealType = mealType.code,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSugarLog(id: Long) = dao.deleteSugarLog(id)

    suspend fun addBpLog(systolic: Int, diastolic: Int) {
        dao.insertBpLog(
            BpLogEntity(
                systolic = systolic,
                diastolic = diastolic,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBpLog(id: Long) = dao.deleteBpLog(id)

    suspend fun addWeightLog(weightKg: Double) {
        dao.insertWeightLog(
            WeightLogEntity(
                weightKg = weightKg,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteWeightLog(id: Long) = dao.deleteWeightLog(id)

    suspend fun saveTestReminder(reminder: TestReminderEntity) {
        dao.saveTestReminder(reminder)
    }

    suspend fun addMedicine(
        name: String,
        timeLabel: String,
        photoPath: String?,
        category: MedicineCategory,
        dose: String,
        whenToTake: String,
        brandHint: String
    ) {
        dao.insertMedicine(
            MedicineEntity(
                name = name.trim(),
                timeLabel = timeLabel.trim(),
                photoPath = photoPath,
                category = category.code,
                dose = dose.trim(),
                whenToTake = whenToTake.trim(),
                brandHint = brandHint.trim()
            )
        )
    }

    suspend fun toggleMedicineTaken(id: Long, dateKey: String, markTaken: Boolean) {
        dao.updateMedicineTakenDate(id, if (markTaken) dateKey else null)
    }

    suspend fun deleteMedicine(id: Long) = dao.deleteMedicine(id)

    suspend fun saveEmergencyCard(card: EmergencyCardEntity) {
        dao.saveEmergencyCard(card.copy(id = 1))
    }

    fun hasPin(): Boolean = pinPreferences.hasPin()
    fun savePin(pin: String) = pinPreferences.savePin(pin)
    fun verifyPin(pin: String): Boolean = pinPreferences.verifyPin(pin)
    fun getOrCreateFamilyCode(): String = pinPreferences.getOrCreateFamilyCode()
    fun regenerateFamilyCode(): String = pinPreferences.regenerateFamilyCode()
}

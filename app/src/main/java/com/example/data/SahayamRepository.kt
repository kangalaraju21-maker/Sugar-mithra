package com.example.data

import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.example.utils.UserRole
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
    val walkLogs: Flow<List<WalkLogEntity>> = dao.observeWalkLogs()
    val ashaNotes: Flow<List<AshaNoteEntity>> = dao.observeAshaNotes()
    val telemedicineBookings: Flow<List<TelemedicineBookingEntity>> = dao.observeTelemedicineBookings()
    val symptomChecks: Flow<List<SymptomCheckEntity>> = dao.observeSymptomChecks()
    val customClinics: Flow<List<CustomClinicEntity>> = dao.observeCustomClinics()

    suspend fun addSugarLog(value: Int, mealType: SugarMealType) {
        dao.insertSugarLog(
            SugarLogEntity(
                value = value,
                mealType = mealType.code,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun insertRawSugarLog(entry: SugarLogEntity) = dao.insertSugarLog(entry)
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

    suspend fun insertRawBpLog(entry: BpLogEntity) = dao.insertBpLog(entry)
    suspend fun deleteBpLog(id: Long) = dao.deleteBpLog(id)

    suspend fun addWeightLog(weightKg: Double) {
        dao.insertWeightLog(
            WeightLogEntity(
                weightKg = weightKg,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun insertRawWeightLog(entry: WeightLogEntity) = dao.insertWeightLog(entry)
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
        brandHint: String,
        tabletsLeft: Int = 30
    ) {
        dao.insertMedicine(
            MedicineEntity(
                name = name.trim(),
                timeLabel = timeLabel.trim(),
                photoPath = photoPath,
                category = category.code,
                dose = dose.trim(),
                whenToTake = whenToTake.trim(),
                brandHint = brandHint.trim(),
                tabletsLeft = tabletsLeft.coerceAtLeast(0)
            )
        )
    }

    suspend fun insertRawMedicine(medicine: MedicineEntity) = dao.insertMedicine(medicine)

    suspend fun toggleMedicineTakenWithRefill(
        medicine: MedicineEntity,
        dateKey: String,
        markTaken: Boolean
    ) {
        val nextCount = if (markTaken) {
            (medicine.tabletsLeft - 1).coerceAtLeast(0)
        } else {
            medicine.tabletsLeft + 1
        }
        dao.updateMedicineTakenAndRefill(
            id = medicine.id,
            date = if (markTaken) dateKey else null,
            tabletsLeft = nextCount
        )
    }

    suspend fun updateMedicineTabletsLeft(id: Long, tabletsLeft: Int) {
        dao.updateMedicineTabletsLeft(id, tabletsLeft.coerceAtLeast(0))
    }

    suspend fun deleteMedicine(id: Long) = dao.deleteMedicine(id)

    suspend fun saveEmergencyCard(card: EmergencyCardEntity) {
        dao.saveEmergencyCard(card.copy(id = 1))
    }

    suspend fun addWalkLog(minutes: Int, steps: Int) {
        dao.insertWalkLog(
            WalkLogEntity(
                minutes = minutes.coerceAtLeast(1),
                steps = steps.coerceAtLeast(0),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun insertRawWalkLog(entry: WalkLogEntity) = dao.insertWalkLog(entry)
    suspend fun deleteWalkLog(id: Long) = dao.deleteWalkLog(id)

    suspend fun saveAshaNote(patientId: String, note: String) {
        dao.saveAshaNote(AshaNoteEntity(patientId = patientId, note = note.trim()))
    }

    suspend fun insertRawAshaNote(note: AshaNoteEntity) = dao.saveAshaNote(note)

    suspend fun addTelemedicineBooking(
        doctorName: String,
        speciality: String,
        dateLabel: String,
        timeSlot: String
    ) {
        dao.insertTelemedicineBooking(
            TelemedicineBookingEntity(
                doctorName = doctorName,
                speciality = speciality,
                dateLabel = dateLabel,
                timeSlot = timeSlot
            )
        )
    }

    suspend fun deleteTelemedicineBooking(id: Long) = dao.deleteTelemedicineBooking(id)

    suspend fun addSymptomCheck(resultLevel: SymptomResultLevel, yesSummary: String) {
        dao.insertSymptomCheck(
            SymptomCheckEntity(
                resultLevel = resultLevel.code,
                yesSummary = yesSummary,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun insertRawSymptomCheck(check: SymptomCheckEntity) = dao.insertSymptomCheck(check)
    suspend fun deleteSymptomCheck(id: Long) = dao.deleteSymptomCheck(id)

    suspend fun addCustomClinic(clinic: CustomClinicEntity) = dao.insertCustomClinic(clinic)
    suspend fun deleteCustomClinic(id: Long) = dao.deleteCustomClinic(id)

    suspend fun clearAllUserData() {
        dao.clearSugarLogs()
        dao.clearBpLogs()
        dao.clearWeightLogs()
        dao.clearMedicines()
        dao.clearTestReminders()
        dao.clearEmergencyCard()
        dao.clearWalkLogs()
        dao.clearAshaNotes()
        dao.clearTelemedicineBookings()
        dao.clearSymptomChecks()
        dao.clearCustomClinics()
    }

    fun hasPin(): Boolean = pinPreferences.hasPin()
    fun savePin(pin: String) = pinPreferences.savePin(pin)
    fun verifyPin(pin: String): Boolean = pinPreferences.verifyPin(pin)
    fun getPinFailedCount(): Int = pinPreferences.getPinFailedCount()
    fun setPinFailedCount(count: Int) = pinPreferences.setPinFailedCount(count)
    fun getPinLockoutUntil(): Long = pinPreferences.getPinLockoutUntil()
    fun setPinLockoutUntil(epochMillis: Long) = pinPreferences.setPinLockoutUntil(epochMillis)
    fun resetPinLockout() = pinPreferences.resetPinLockout()

    fun getOrCreateFamilyCode(): String = pinPreferences.getOrCreateFamilyCode()
    fun regenerateFamilyCode(): String = pinPreferences.regenerateFamilyCode()

    fun isDpdpAgreed(): Boolean = pinPreferences.isDpdpAgreed()
    fun setDpdpAgreed(agreed: Boolean) = pinPreferences.setDpdpAgreed(agreed)

    fun isLanguageChosen(): Boolean = pinPreferences.isLanguageChosen()
    fun setLanguageChosen(chosen: Boolean) = pinPreferences.setLanguageChosen(chosen)

    fun getUserRole(): UserRole? = pinPreferences.getUserRole()
    fun setUserRole(role: UserRole?) = pinPreferences.setUserRole(role)

    fun getUserName(): String = pinPreferences.getUserName()
    fun setUserName(name: String) = pinPreferences.setUserName(name)

    fun getProfilePhotoPath(): String? = pinPreferences.getProfilePhotoPath()
    fun setProfilePhotoPath(path: String?) = pinPreferences.setProfilePhotoPath(path)

    fun getLanguage(): AppLanguage = pinPreferences.getLanguage()
    fun setLanguage(language: AppLanguage) = pinPreferences.setLanguage(language)

    fun getCountryMode(): CountryMode = pinPreferences.getCountryMode()
    fun setCountryMode(mode: CountryMode) = pinPreferences.setCountryMode(mode)

    fun isCountryChosen(): Boolean = pinPreferences.isCountryChosen()
    fun setCountryChosen(chosen: Boolean) = pinPreferences.setCountryChosen(chosen)

    fun isAuthIntroCompleted(): Boolean = pinPreferences.isAuthIntroCompleted()
    fun setAuthIntroCompleted(completed: Boolean) = pinPreferences.setAuthIntroCompleted(completed)

    fun isWeightUnitLbs(): Boolean = pinPreferences.isWeightUnitLbs()
    fun setWeightUnitLbs(useLbs: Boolean) = pinPreferences.setWeightUnitLbs(useLbs)

    fun getLastSyncMillis(): Long = pinPreferences.getLastSyncMillis()
    fun setLastSyncMillis(epochMillis: Long) = pinPreferences.setLastSyncMillis(epochMillis)
    fun getPendingSyncCount(): Int = pinPreferences.getPendingSyncCount()
    fun setPendingSyncCount(count: Int) = pinPreferences.setPendingSyncCount(count)
}

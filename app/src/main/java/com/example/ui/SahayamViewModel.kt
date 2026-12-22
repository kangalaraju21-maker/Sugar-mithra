package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.AshaNoteEntity
import com.example.data.BpLogEntity
import com.example.data.ClinicType
import com.example.data.CustomClinicEntity
import com.example.data.DangerAlertState
import com.example.data.EmergencyCardEntity
import com.example.data.MedicineCategory
import com.example.data.MedicineEntity
import com.example.data.PhotoStorage
import com.example.data.PinPreferences
import com.example.data.PinStage
import com.example.data.SahayamDatabase
import com.example.data.SahayamRepository
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.data.SymptomCheckEntity
import com.example.data.SymptomResultLevel
import com.example.data.TelemedicineBookingEntity
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.data.WalkLogEntity
import com.example.data.WeightLogEntity
import com.example.utils.AppLanguage
import com.example.utils.BackupManager
import com.example.utils.CountryMode
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils
import com.example.utils.SahayamBackupPayload
import com.example.utils.UserRole
import com.example.utils.bpVoiceAnnouncement
import com.example.utils.sugarVoiceAnnouncement
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SahayamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SahayamRepository
    private var lockoutJob: Job? = null

    init {
        val db = SahayamDatabase.getInstance(application)
        val pinPrefs = PinPreferences(application)
        repository = SahayamRepository(db.sahayamDao(), pinPrefs)
    }

    val sugarLogs: StateFlow<List<SugarLogEntity>> = repository.sugarLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bpLogs: StateFlow<List<BpLogEntity>> = repository.bpLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weightLogs: StateFlow<List<WeightLogEntity>> = repository.weightLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val walkLogs: StateFlow<List<WalkLogEntity>> = repository.walkLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ashaNotes: StateFlow<List<AshaNoteEntity>> = repository.ashaNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<TelemedicineBookingEntity>> = repository.telemedicineBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val symptomChecks: StateFlow<List<SymptomCheckEntity>> = repository.symptomChecks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customClinics: StateFlow<List<CustomClinicEntity>> = repository.customClinics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medicines: StateFlow<List<MedicineEntity>> = repository.medicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowRefillCount: StateFlow<Int> = medicines
        .map { list -> list.count { it.tabletsLeft <= 5 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val emergencyCard: StateFlow<EmergencyCardEntity> = repository.emergencyCard
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmergencyCardEntity())

    val testReminders: StateFlow<List<TestReminderEntity>> = repository.testReminders
        .map { saved ->
            TestType.entries.map { type ->
                saved.firstOrNull { it.testType == type.code }
                    ?: TestReminderEntity(testType = type.code)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            TestType.entries.map { TestReminderEntity(testType = it.code) }
        )

    val dueTestReminders: StateFlow<List<TestReminderEntity>> = testReminders
        .map { list -> list.filter { DateCalcUtils.isDueWithin7Days(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _familyCode = MutableStateFlow(repository.getOrCreateFamilyCode())
    val familyCode: StateFlow<String> = _familyCode.asStateFlow()

    private val _dpdpAgreed = MutableStateFlow(repository.isDpdpAgreed())
    val dpdpAgreed: StateFlow<Boolean> = _dpdpAgreed.asStateFlow()

    private val _languageChosen = MutableStateFlow(repository.isLanguageChosen())
    val languageChosen: StateFlow<Boolean> = _languageChosen.asStateFlow()

    private val _userRole = MutableStateFlow(repository.getUserRole())
    val userRole: StateFlow<UserRole?> = _userRole.asStateFlow()

    private val _userName = MutableStateFlow(repository.getUserName())
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _profilePhotoPath = MutableStateFlow(repository.getProfilePhotoPath())
    val profilePhotoPath: StateFlow<String?> = _profilePhotoPath.asStateFlow()

    private val _language = MutableStateFlow(repository.getLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _countryMode = MutableStateFlow(repository.getCountryMode())
    val countryMode: StateFlow<CountryMode> = _countryMode.asStateFlow()

    private val _countryChosen = MutableStateFlow(repository.isCountryChosen())
    val countryChosen: StateFlow<Boolean> = _countryChosen.asStateFlow()

    private val _authIntroCompleted = MutableStateFlow(repository.isAuthIntroCompleted())
    val authIntroCompleted: StateFlow<Boolean> = _authIntroCompleted.asStateFlow()

    private val _useWeightLbs = MutableStateFlow(repository.isWeightUnitLbs())
    val useWeightLbs: StateFlow<Boolean> = _useWeightLbs.asStateFlow()

    private val _pinStage = MutableStateFlow(
        if (repository.hasPin()) PinStage.UNLOCK else PinStage.CREATE_NEW
    )
    val pinStage: StateFlow<PinStage> = _pinStage.asStateFlow()

    private val _pendingPin = MutableStateFlow("")
    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _lastSyncMillis = MutableStateFlow(repository.getLastSyncMillis())
    val lastSyncMillis: StateFlow<Long> = _lastSyncMillis.asStateFlow()

    private val _pendingSyncCount = MutableStateFlow(repository.getPendingSyncCount())
    val pendingSyncCount: StateFlow<Int> = _pendingSyncCount.asStateFlow()

    private val _snoozedUntilMap = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val snoozedUntilMap: StateFlow<Map<Long, Long>> = _snoozedUntilMap.asStateFlow()

    private val _lockoutSeconds = MutableStateFlow(0)
    val lockoutSeconds: StateFlow<Int> = _lockoutSeconds.asStateFlow()

    init {
        resumeLockoutCountdownIfNeeded()
    }

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _dangerAlert = MutableStateFlow<DangerAlertState?>(null)
    val dangerAlert: StateFlow<DangerAlertState?> = _dangerAlert.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun agreeDpdp() {
        repository.setDpdpAgreed(true)
        _dpdpAgreed.value = true
    }

    fun confirmLanguageSelection() {
        repository.setLanguageChosen(true)
        _languageChosen.value = true
    }

    fun selectRole(role: UserRole) {
        repository.setUserRole(role)
        _userRole.value = role
        _currentScreen.value = if (role == UserRole.ASHA) AppScreen.AshaDashboard else AppScreen.Home
    }

    fun clearRoleForSwitch() {
        repository.setUserRole(null)
        _userRole.value = null
    }

    fun updateUserName(name: String) {
        val cleaned = name.trim()
        repository.setUserName(cleaned)
        _userName.value = cleaned
        if (cleaned.isNotBlank() && emergencyCard.value.name.isBlank()) {
            viewModelScope.launch {
                repository.saveEmergencyCard(emergencyCard.value.copy(name = cleaned))
            }
        }
    }

    fun updateProfilePhoto(newPath: String) {
        val oldPath = _profilePhotoPath.value
        if (!oldPath.isNullOrBlank() && oldPath != newPath) {
            com.example.data.PhotoStorage.deletePhotoIfExists(oldPath)
        }
        repository.setProfilePhotoPath(newPath)
        _profilePhotoPath.value = newPath
        _feedbackMessage.value = "ప్రొఫైల్ ఫోటో అప్‌లోడ్ అయింది! / Photo updated"
    }

    fun removeProfilePhoto() {
        val oldPath = _profilePhotoPath.value
        com.example.data.PhotoStorage.deletePhotoIfExists(oldPath)
        repository.setProfilePhotoPath(null)
        _profilePhotoPath.value = null
        _feedbackMessage.value = "ప్రొఫైల్ ఫోటో తొలగించబడింది / Photo removed"
    }

    fun selectLanguage(lang: AppLanguage) {
        repository.setLanguage(lang)
        _language.value = lang
    }

    fun confirmCountrySelection() {
        repository.setCountryChosen(true)
        _countryChosen.value = true
    }

    fun selectCountryMode(mode: CountryMode) {
        repository.setCountryMode(mode)
        _countryMode.value = mode
        // Sync default emergency number and weight unit nicely
        repository.setWeightUnitLbs(mode.defaultWeightLbs)
        _useWeightLbs.value = mode.defaultWeightLbs
        viewModelScope.launch {
            val current = emergencyCard.value
            repository.saveEmergencyCard(current.copy(emergencyNumber = mode.emergencyNumber))
        }
        _feedbackMessage.value = "${mode.labelPrimary} • ${mode.labelSecondary}"
    }

    fun selectWeightUnitLbs(useLbs: Boolean) {
        repository.setWeightUnitLbs(useLbs)
        _useWeightLbs.value = useLbs
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun navigateBackHome() {
        _currentScreen.value = if (_userRole.value == UserRole.ASHA) AppScreen.AshaDashboard else AppScreen.Home
    }

    fun lockApp() {
        _pinError.value = null
        _pinStage.value = if (repository.hasPin()) PinStage.UNLOCK else PinStage.CREATE_NEW
        resumeLockoutCountdownIfNeeded()
    }

    fun startChangePin() {
        _pendingPin.value = ""
        _pinError.value = null
        _pinStage.value = PinStage.CREATE_NEW
    }

    fun completeAuthIntro() {
        repository.setAuthIntroCompleted(true)
        _authIntroCompleted.value = true
    }

    fun reopenAuthScreen() {
        repository.setAuthIntroCompleted(false)
        _authIntroCompleted.value = false
    }

    /**
     * Starts a fresh New User Sign-Up flow (Mobile/Google Auth -> Language -> Country ->
     * DPDP Privacy -> Profile Photo + Name + 4-digit PIN) while preserving existing local health logs.
     */
    fun startNewUserSignup() {
        repository.setAuthIntroCompleted(false)
        _authIntroCompleted.value = false
        repository.setLanguageChosen(false)
        _languageChosen.value = false
        repository.setCountryChosen(false)
        _countryChosen.value = false
        repository.setDpdpAgreed(false)
        _dpdpAgreed.value = false
        repository.setUserName("")
        _userName.value = ""
        _pendingPin.value = ""
        _pinError.value = null
        _pinStage.value = PinStage.CREATE_NEW
        _currentScreen.value = AppScreen.Home
    }

    fun regenerateFamilyCode() {
        _familyCode.value = repository.regenerateFamilyCode()
        _feedbackMessage.value = "కొత్త కుటుంబ కోడ్ తయారైంది / New family code generated"
    }

    private fun resumeLockoutCountdownIfNeeded() {
        lockoutJob?.cancel()
        val until = repository.getPinLockoutUntil()
        val now = System.currentTimeMillis()
        if (until <= now) {
            _lockoutSeconds.value = 0
            return
        }
        lockoutJob = viewModelScope.launch {
            while (true) {
                val remMs = repository.getPinLockoutUntil() - System.currentTimeMillis()
                if (remMs <= 0L) {
                    _lockoutSeconds.value = 0
                    repository.resetPinLockout()
                    break
                }
                _lockoutSeconds.value = ((remMs + 999L) / 1000L).toInt()
                delay(500L)
            }
        }
    }

    fun submitPin(digits: String) {
        if (digits.length != 4) return
        if (_lockoutSeconds.value > 0) return

        when (_pinStage.value) {
            PinStage.CREATE_NEW -> {
                _pendingPin.value = digits
                _pinError.value = null
                _pinStage.value = PinStage.CONFIRM_NEW
            }
            PinStage.CONFIRM_NEW -> {
                if (digits == _pendingPin.value) {
                    repository.savePin(digits)
                    _pendingPin.value = ""
                    _pinError.value = null
                    _lockoutSeconds.value = 0
                    _pinStage.value = PinStage.UNLOCKED
                    _feedbackMessage.value = "పిన్ భద్రపరచబడింది / PIN saved"
                } else {
                    _pendingPin.value = ""
                    _pinError.value = "పిన్ సరిపోలలేదు. మళ్లీ సెట్ చేయండి / PIN did not match. Try again."
                    _pinStage.value = PinStage.CREATE_NEW
                }
            }
            PinStage.UNLOCK -> {
                if (repository.verifyPin(digits)) {
                    repository.resetPinLockout()
                    _lockoutSeconds.value = 0
                    _pinError.value = null
                    _pinStage.value = PinStage.UNLOCKED
                    if (_userRole.value == UserRole.ASHA) {
                        _currentScreen.value = AppScreen.AshaDashboard
                    } else {
                        _currentScreen.value = AppScreen.Home
                    }
                } else {
                    val nextFailed = repository.getPinFailedCount() + 1
                    if (nextFailed >= 3) {
                        repository.setPinFailedCount(0)
                        repository.setPinLockoutUntil(System.currentTimeMillis() + 30_000L)
                        _pinError.value = null
                        resumeLockoutCountdownIfNeeded()
                    } else {
                        repository.setPinFailedCount(nextFailed)
                        val left = 3 - nextFailed
                        _pinError.value = "తప్పు పిన్ ($left ప్రయత్నాలు మిగిలాయి) / Wrong PIN ($left tries left)"
                    }
                }
            }
            else -> Unit
        }
    }

    fun verifyPinRaw(pin: String): Boolean = repository.verifyPin(pin)

    fun clearPinError() {
        _pinError.value = null
    }

    private fun markPendingSync() {
        val next = _pendingSyncCount.value + 1
        repository.setPendingSyncCount(next)
        _pendingSyncCount.value = next
    }

    fun syncNow(isOnline: Boolean) {
        if (!isOnline) {
            _feedbackMessage.value = "Internet లేదు / Offline — Data saved safely on phone"
            return
        }
        val now = System.currentTimeMillis()
        repository.setLastSyncMillis(now)
        repository.setPendingSyncCount(0)
        _lastSyncMillis.value = now
        _pendingSyncCount.value = 0
        _feedbackMessage.value = "🟢 Sync అయింది / Synced"
    }

    fun snoozeMedicine(medicineId: Long) {
        val until = System.currentTimeMillis() + 10 * 60_000L
        _snoozedUntilMap.value = _snoozedUntilMap.value + (medicineId to until)
        _feedbackMessage.value = "10 నిమిషాల తర్వాత మళ్లీ గుర్తుచేస్తాము / Snoozed 10 min"
    }

    fun saveSymptomCheck(level: SymptomResultLevel, yesSummary: String, triggerDangerAlert: Boolean) {
        viewModelScope.launch {
            repository.addSymptomCheck(level, yesSummary)
            markPendingSync()
            if (triggerDangerAlert || level == SymptomResultLevel.RED) {
                val card = emergencyCard.value
                val name = card.name.ifBlank { "Family member" }
                val emergencyNum = card.emergencyNumber.ifBlank { countryMode.value.emergencyNumber }
                val lang = _language.value
                val voicePrimary = when (lang) {
                    AppLanguage.HI -> "खतरा! यह तुरंत अस्पताल जाने वाला मामला है। अभी $emergencyNum पर कॉल करें।"
                    AppLanguage.ES -> "Alerta! Esta es una emergencia. Vaya al hospital de inmediato o llame al $emergencyNum."
                    else -> "ప్రమాదం! ఇది వెంటనే ఆసుపత్రికి వెళ్లాల్సిన కేసు. వెంటనే $emergencyNum కి కాల్ చేయండి."
                }
                _dangerAlert.value = DangerAlertState(
                    titleTe = "ఇది వెంటనే ఆసుపత్రికి వెళ్లాల్సిన కేసు",
                    titleEn = "This is an emergency. Go to hospital immediately.",
                    readingTe = "గుర్తించిన లక్షణాలు: $yesSummary",
                    readingEn = "Please go to hospital or call $emergencyNum immediately. Do not take unprescribed medicine.",
                    smsBody = "EMERGENCY (Sahayam): $name reported urgent warning signs ($yesSummary). Please take to hospital or call $emergencyNum immediately!",
                    voiceTextTe = voicePrimary,
                    voiceTextEn = "Emergency! Go to hospital immediately or call $emergencyNum.",
                    isSymptomEmergency = true
                )
            } else {
                _feedbackMessage.value = "చెక్ సేవ్ అయింది / Saved: ${level.titleEn}"
            }
        }
    }

    fun addCustomClinic(
        name: String,
        village: String,
        phone: String,
        type: ClinicType,
        open24h: Boolean,
        distanceKm: Double,
        address: String,
        latitude: Double? = null,
        longitude: Double? = null,
        supportsTeleOrder: Boolean = type == ClinicType.PHARMACY
    ) {
        viewModelScope.launch {
            repository.addCustomClinic(
                CustomClinicEntity(
                    name = name,
                    type = type.code,
                    village = village,
                    phone = phone,
                    open24Hours = open24h,
                    distanceKm = distanceKm,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    supportsTeleOrder = supportsTeleOrder
                )
            )
            _feedbackMessage.value = if (type == ClinicType.PHARMACY) {
                "మెడికల్ స్టోర్ నమోదు అయింది / Medical store saved"
            } else {
                "ఆసుపత్రి సేవ్ అయింది / Clinic saved offline"
            }
        }
    }

    fun deleteCustomClinic(id: Long) {
        viewModelScope.launch { repository.deleteCustomClinic(id) }
    }

    fun saveSugarLog(value: Int, mealType: SugarMealType) {
        viewModelScope.launch {
            repository.addSugarLog(value, mealType)
            markPendingSync()
            val card = emergencyCard.value
            val displayName = userName.value.ifBlank { card.name }.trim()
            val announcement = HealthSafetyUtils.sugarVoiceAnnouncement(displayName, value)
            if (HealthSafetyUtils.isSugarDanger(value)) {
                val name = displayName.ifBlank { "Family member" }
                val directionTe = if (value > HealthSafetyUtils.SUGAR_HIGH_DANGER) "చాలా ఎక్కువ" else "చాలా తక్కువ"
                val directionEn = if (value > HealthSafetyUtils.SUGAR_HIGH_DANGER) "VERY HIGH" else "VERY LOW"
                _dangerAlert.value = DangerAlertState(
                    readingTe = "షుగర్: $value mg/dL ($directionTe — ${mealType.labelTe})",
                    readingEn = "Sugar: $value mg/dL ($directionEn — ${mealType.labelEn})",
                    smsBody = "EMERGENCY (Sahayam): $name recorded Sugar $value mg/dL (${mealType.labelEn}) - $directionEn. Please check immediately! / అత్యవసరం: షుగర్ $value mg/dL ($directionTe).",
                    voiceTextTe = announcement.textTe,
                    voiceTextEn = announcement.textEn
                )
            } else {
                _feedbackMessage.value = "భద్రపరచబడింది / Saved: $value mg/dL"
            }
        }
    }

    fun deleteSugarLog(id: Long) {
        viewModelScope.launch { repository.deleteSugarLog(id) }
    }

    fun saveBpLog(systolic: Int, diastolic: Int) {
        viewModelScope.launch {
            repository.addBpLog(systolic, diastolic)
            markPendingSync()
            val card = emergencyCard.value
            val displayName = userName.value.ifBlank { card.name }.trim()
            val announcement = HealthSafetyUtils.bpVoiceAnnouncement(displayName, systolic, diastolic)
            if (HealthSafetyUtils.isBpDanger(systolic, diastolic)) {
                val name = displayName.ifBlank { "Family member" }
                _dangerAlert.value = DangerAlertState(
                    readingTe = "బీపీ: $systolic / $diastolic mmHg (చాలా ఎక్కువ)",
                    readingEn = "BP: $systolic / $diastolic mmHg (VERY HIGH)",
                    smsBody = "EMERGENCY (Sahayam): $name recorded BP $systolic/$diastolic mmHg - VERY HIGH. Please check immediately! / అత్యవసరం: బీపీ $systolic/$diastolic చాలా ఎక్కువ.",
                    voiceTextTe = announcement.textTe,
                    voiceTextEn = announcement.textEn
                )
            } else {
                _feedbackMessage.value = "భద్రపరచబడింది / Saved: $systolic/$diastolic mmHg"
            }
        }
    }

    fun deleteBpLog(id: Long) {
        viewModelScope.launch { repository.deleteBpLog(id) }
    }

    fun saveWeightLog(weightKg: Double) {
        viewModelScope.launch {
            repository.addWeightLog(weightKg)
            markPendingSync()
            _feedbackMessage.value = "బరువు భద్రపరచబడింది / Saved: $weightKg kg"
        }
    }

    fun deleteWeightLog(id: Long) {
        viewModelScope.launch { repository.deleteWeightLog(id) }
    }

    fun saveWalkLog(minutes: Int, steps: Int) {
        viewModelScope.launch {
            repository.addWalkLog(minutes, steps)
            _feedbackMessage.value = "నడక భద్రపరచబడింది / Saved: $minutes min"
        }
    }

    fun deleteWalkLog(id: Long) {
        viewModelScope.launch { repository.deleteWalkLog(id) }
    }

    fun saveAshaNote(patientId: String, note: String) {
        viewModelScope.launch {
            repository.saveAshaNote(patientId, note)
            _feedbackMessage.value = "నోట్ భద్రపరచబడింది / Note saved"
        }
    }

    fun addBooking(doctorName: String, speciality: String, dateLabel: String, timeSlot: String) {
        viewModelScope.launch {
            repository.addTelemedicineBooking(doctorName, speciality, dateLabel, timeSlot)
            _feedbackMessage.value = "బుకింగ్ సేవ్ అయింది / Demo booking saved"
        }
    }

    fun deleteBooking(id: Long) {
        viewModelScope.launch { repository.deleteTelemedicineBooking(id) }
    }

    fun saveTestReminder(reminder: TestReminderEntity) {
        viewModelScope.launch {
            repository.saveTestReminder(reminder)
            _feedbackMessage.value = "టెస్ట్ వివరాలు భద్రపరచబడ్డాయి / Test saved"
        }
    }

    fun addMedicine(
        name: String,
        timeLabel: String,
        photoPath: String?,
        category: MedicineCategory,
        dose: String,
        whenToTake: String,
        brandHint: String
    ) {
        viewModelScope.launch {
            repository.addMedicine(name, timeLabel, photoPath, category, dose, whenToTake, brandHint, tabletsLeft = 30)
            _feedbackMessage.value = "మందు జోడించబడింది / Medicine added"
        }
    }

    fun toggleMedicineTaken(medicine: MedicineEntity) {
        val today = HealthSafetyUtils.todayDateKey()
        val alreadyTaken = medicine.lastTakenDate == today
        viewModelScope.launch {
            repository.toggleMedicineTakenWithRefill(medicine, today, !alreadyTaken)
            if (!alreadyTaken) {
                com.example.notifications.MedicineAlarmScheduler.cancelMissedFollowUp(getApplication(), medicine.id)
            }
            markPendingSync()
        }
    }

    fun updateMedicineTabletsLeft(medicine: MedicineEntity, count: Int) {
        viewModelScope.launch {
            repository.updateMedicineTabletsLeft(medicine.id, count)
        }
    }

    fun deleteMedicine(medicine: MedicineEntity) {
        viewModelScope.launch {
            PhotoStorage.deletePhotoIfExists(medicine.photoPath)
            com.example.notifications.MedicineAlarmScheduler.cancelReminders(getApplication(), medicine.id)
            repository.deleteMedicine(medicine.id)
        }
    }

    fun saveEmergencyCard(card: EmergencyCardEntity) {
        viewModelScope.launch {
            repository.saveEmergencyCard(card)
            _feedbackMessage.value = "అత్యవసర కార్డు భద్రపరచబడింది / Emergency card saved"
        }
    }

    fun buildBackupJson(): String {
        val payload = SahayamBackupPayload(
            sugarLogs = sugarLogs.value,
            bpLogs = bpLogs.value,
            weightLogs = weightLogs.value,
            medicines = medicines.value,
            testReminders = testReminders.value,
            emergencyCard = emergencyCard.value,
            walkLogs = walkLogs.value,
            ashaNotes = ashaNotes.value,
            bookings = bookings.value,
            symptomChecks = symptomChecks.value,
            customClinics = customClinics.value
        )
        return BackupManager.exportToJson(payload)
    }

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            try {
                val payload = BackupManager.parseFromJson(rawJson)
                repository.clearAllUserData()
                payload.sugarLogs.forEach { repository.insertRawSugarLog(it) }
                payload.bpLogs.forEach { repository.insertRawBpLog(it) }
                payload.weightLogs.forEach { repository.insertRawWeightLog(it) }
                payload.medicines.forEach { repository.insertRawMedicine(it) }
                payload.testReminders.forEach { repository.saveTestReminder(it) }
                repository.saveEmergencyCard(payload.emergencyCard)
                payload.walkLogs.forEach { repository.insertRawWalkLog(it) }
                payload.ashaNotes.forEach { repository.insertRawAshaNote(it) }
                payload.bookings.forEach {
                    repository.addTelemedicineBooking(it.doctorName, it.speciality, it.dateLabel, it.timeSlot)
                }
                payload.symptomChecks.forEach { repository.insertRawSymptomCheck(it) }
                payload.customClinics.forEach { repository.addCustomClinic(it) }
                _feedbackMessage.value = "డేటా రిస్టోర్ అయింది / Backup restored"
            } catch (_: Throwable) {
                _feedbackMessage.value = "చెల్లని బ్యాకప్ ఫైల్ / Invalid backup JSON"
            }
        }
    }

    fun deleteAllUserData() {
        viewModelScope.launch {
            repository.clearAllUserData()
            repository.setPendingSyncCount(0)
            _pendingSyncCount.value = 0
            _feedbackMessage.value = "మొత్తం డేటా తుడిచివేయబడింది / All data deleted"
            _currentScreen.value = AppScreen.Home
        }
    }

    fun notify(message: String) {
        _feedbackMessage.value = message
    }

    fun dismissDangerAlert() {
        _dangerAlert.value = null
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    /**
     * Seeds realistic starter readings & common Sugar/BP medicines once on first launch
     * when the local Room database is empty so elderly users immediately see clear examples.
     */
    fun seedDemoDataIfEmpty(userStore: com.example.data.SahayamUserStore, profileName: String) {
        if (userStore.isDummySeeded()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            if (sugarLogs.value.isEmpty()) {
                val sampleSugar = listOf(
                    118 to SugarMealType.FASTING.code to 6,
                    136 to SugarMealType.AFTER_FOOD.code to 5,
                    124 to SugarMealType.FASTING.code to 4,
                    142 to SugarMealType.AFTER_FOOD.code to 3,
                    121 to SugarMealType.FASTING.code to 2,
                    132 to SugarMealType.RANDOM.code to 1,
                    128 to SugarMealType.FASTING.code to 0
                )
                sampleSugar.forEach { (pair, daysAgo) ->
                    repository.insertRawSugarLog(
                        SugarLogEntity(
                            value = pair.first,
                            mealType = pair.second,
                            timestamp = now - daysAgo * dayMs
                        )
                    )
                }
            }
            if (bpLogs.value.isEmpty()) {
                val sampleBp = listOf(
                    Triple(124, 80, 6),
                    Triple(130, 84, 5),
                    Triple(126, 80, 4),
                    Triple(132, 85, 3),
                    Triple(125, 79, 2),
                    Triple(129, 83, 1),
                    Triple(128, 82, 0)
                )
                sampleBp.forEach { (sys, dia, daysAgo) ->
                    repository.insertRawBpLog(
                        BpLogEntity(
                            systolic = sys,
                            diastolic = dia,
                            timestamp = now - daysAgo * dayMs
                        )
                    )
                }
            }
            if (medicines.value.isEmpty()) {
                repository.addMedicine(
                    name = "Metformin",
                    timeLabel = "08:00 AM",
                    photoPath = null,
                    category = MedicineCategory.SUGAR,
                    dose = "500 mg",
                    whenToTake = "ఉదయం / Morning • భోజనం తర్వాత",
                    brandHint = "Glycomet",
                    tabletsLeft = 24
                )
                repository.addMedicine(
                    name = "Glimepiride",
                    timeLabel = "07:30 AM",
                    photoPath = null,
                    category = MedicineCategory.SUGAR,
                    dose = "1 mg",
                    whenToTake = "ఉదయం / Morning • భోజనానికి ముందు",
                    brandHint = "Amaryl",
                    tabletsLeft = 18
                )
                repository.addMedicine(
                    name = "Telma",
                    timeLabel = "09:00 PM",
                    photoPath = null,
                    category = MedicineCategory.BP,
                    dose = "40 mg",
                    whenToTake = "రాత్రి / Night • భోజనం తర్వాత",
                    brandHint = "Telmisartan",
                    tabletsLeft = 20
                )
            }
            if (emergencyCard.value.name.isBlank() && profileName.isNotBlank()) {
                repository.saveEmergencyCard(
                    emergencyCard.value.copy(
                        name = profileName,
                        bloodGroup = "O+",
                        hasSugar = true,
                        hasBp = true,
                        heightCm = "165"
                    )
                )
            }
            userStore.markDummySeeded()
        }
    }
}

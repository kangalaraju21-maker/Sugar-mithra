package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.BpLogEntity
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
import com.example.data.TestReminderEntity
import com.example.data.TestType
import com.example.data.WeightLogEntity
import com.example.utils.DateCalcUtils
import com.example.utils.HealthSafetyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SahayamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SahayamRepository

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

    val medicines: StateFlow<List<MedicineEntity>> = repository.medicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    private val _pinStage = MutableStateFlow(
        if (repository.hasPin()) PinStage.UNLOCK else PinStage.CREATE_NEW
    )
    val pinStage: StateFlow<PinStage> = _pinStage.asStateFlow()

    private val _pendingPin = MutableStateFlow("")
    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _dangerAlert = MutableStateFlow<DangerAlertState?>(null)
    val dangerAlert: StateFlow<DangerAlertState?> = _dangerAlert.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun navigateBackHome() {
        _currentScreen.value = AppScreen.Home
    }

    fun lockApp() {
        _pinError.value = null
        _pinStage.value = if (repository.hasPin()) PinStage.UNLOCK else PinStage.CREATE_NEW
    }

    fun regenerateFamilyCode() {
        _familyCode.value = repository.regenerateFamilyCode()
        _feedbackMessage.value = "కొత్త కుటుంబ కోడ్ తయారైంది / New family code generated"
    }

    fun submitPin(digits: String) {
        if (digits.length != 4) return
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
                    _pinStage.value = PinStage.UNLOCKED
                } else {
                    _pendingPin.value = ""
                    _pinError.value = "పిన్ సరిపోలలేదు. మళ్లీ సెట్ చేయండి / PIN did not match. Try again."
                    _pinStage.value = PinStage.CREATE_NEW
                }
            }
            PinStage.UNLOCK -> {
                if (repository.verifyPin(digits)) {
                    _pinError.value = null
                    _pinStage.value = PinStage.UNLOCKED
                } else {
                    _pinError.value = "తప్పు పిన్. మళ్లీ ప్రయత్నించండి / Wrong PIN. Try again."
                }
            }
            else -> Unit
        }
    }

    fun clearPinError() {
        _pinError.value = null
    }

    fun saveSugarLog(value: Int, mealType: SugarMealType) {
        viewModelScope.launch {
            repository.addSugarLog(value, mealType)
            if (HealthSafetyUtils.isSugarDanger(value)) {
                val card = emergencyCard.value
                val name = card.name.ifBlank { "Family member" }
                val directionTe = if (value > HealthSafetyUtils.SUGAR_HIGH_DANGER) "చాలా ఎక్కువ" else "చాలా తక్కువ"
                val directionEn = if (value > HealthSafetyUtils.SUGAR_HIGH_DANGER) "VERY HIGH" else "VERY LOW"
                _dangerAlert.value = DangerAlertState(
                    readingTe = "షుగర్: $value mg/dL ($directionTe — ${mealType.labelTe})",
                    readingEn = "Sugar: $value mg/dL ($directionEn — ${mealType.labelEn})",
                    smsBody = "EMERGENCY (Sahayam): $name recorded Sugar $value mg/dL (${mealType.labelEn}) - $directionEn. Please check immediately! / అత్యవసరం: షుగర్ $value mg/dL ($directionTe).",
                    voiceTextTe = "ప్రమాదం! షుగర్ $value. వెంటనే ఆసుపత్రికి వెళ్లండి.",
                    voiceTextEn = "Alert! Sugar reading is $value. Go to hospital immediately."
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
            if (HealthSafetyUtils.isBpDanger(systolic, diastolic)) {
                val card = emergencyCard.value
                val name = card.name.ifBlank { "Family member" }
                _dangerAlert.value = DangerAlertState(
                    readingTe = "బీపీ: $systolic / $diastolic mmHg (చాలా ఎక్కువ)",
                    readingEn = "BP: $systolic / $diastolic mmHg (VERY HIGH)",
                    smsBody = "EMERGENCY (Sahayam): $name recorded BP $systolic/$diastolic mmHg - VERY HIGH. Please check immediately! / అత్యవసరం: బీపీ $systolic/$diastolic చాలా ఎక్కువ.",
                    voiceTextTe = "ప్రమాదం! బీపీ $systolic బై $diastolic. వెంటనే ఆసుపత్రికి వెళ్లండి.",
                    voiceTextEn = "Alert! Blood pressure is $systolic over $diastolic. Go to hospital immediately."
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
            _feedbackMessage.value = "బరువు భద్రపరచబడింది / Saved: ${weightKg} kg"
        }
    }

    fun deleteWeightLog(id: Long) {
        viewModelScope.launch { repository.deleteWeightLog(id) }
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
            repository.addMedicine(name, timeLabel, photoPath, category, dose, whenToTake, brandHint)
            _feedbackMessage.value = "మందు జోడించబడింది / Medicine added"
        }
    }

    fun toggleMedicineTaken(medicine: MedicineEntity) {
        val today = HealthSafetyUtils.todayDateKey()
        val alreadyTaken = medicine.lastTakenDate == today
        viewModelScope.launch {
            repository.toggleMedicineTaken(medicine.id, today, !alreadyTaken)
        }
    }

    fun deleteMedicine(medicine: MedicineEntity) {
        viewModelScope.launch {
            PhotoStorage.deletePhotoIfExists(medicine.photoPath)
            repository.deleteMedicine(medicine.id)
        }
    }

    fun saveEmergencyCard(card: EmergencyCardEntity) {
        viewModelScope.launch {
            repository.saveEmergencyCard(card)
            _feedbackMessage.value = "అత్యవసర కార్డు భద్రపరచబడింది / Emergency card saved"
        }
    }

    fun dismissDangerAlert() {
        _dangerAlert.value = null
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }
}

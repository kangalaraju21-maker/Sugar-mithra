package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppScreen
import com.example.data.ClinicItem
import com.example.data.PinStage
import com.example.firebase.CloudClinicRepository
import com.example.firebase.CloudDirectoryUiState
import com.example.firebase.CloudDirectoryViewModel
import com.example.firebase.attemptAutoSignIn
import com.example.ui.SahayamViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.example.ui.components.DangerAlertOverlay
import com.example.ui.components.FloatingEmergencyButton
import com.example.ui.components.SahayamBottomNav
import com.example.ui.screens.AshaDashboardScreen
import com.example.ui.screens.BpLogScreen
import com.example.ui.screens.CountrySelectScreen
import com.example.ui.screens.DpdpConsentScreen
import com.example.ui.screens.EmergencyCardScreen
import com.example.ui.screens.FamilyPlusScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.FirstAidScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.GraphScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageSelectScreen
import com.example.ui.screens.MedicinesScreen
import com.example.ui.screens.MobileAuthScreen
import com.example.ui.screens.NearestClinicsScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RoleSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SugarLogScreen
import com.example.ui.screens.SymptomCheckerScreen
import com.example.ui.screens.TelemedicineScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.WalkingScreen
import com.example.ui.theme.SahayamTheme
import com.example.utils.AppStrings
import com.example.utils.HealthSafetyUtils
import com.example.utils.NetworkUtils
import com.example.utils.UserRole

class MainActivity : ComponentActivity() {
    private val viewModel: SahayamViewModel by viewModels()
    private val launchedReminderMedId = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleReminderIntent(intent)
        setContent {
            SahayamTheme {
                SahayamAppRoot(
                    viewModel = viewModel,
                    launchedReminderMedId = launchedReminderMedId.value,
                    onConsumeLaunchedReminder = { launchedReminderMedId.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleReminderIntent(intent)
    }

    private fun handleReminderIntent(intent: android.content.Intent?) {
        val medId = intent?.getLongExtra(
            com.example.notifications.MedicineAlarmScheduler.EXTRA_MED_ID,
            -1L
        ) ?: -1L
        if (medId > 0L) {
            launchedReminderMedId.value = medId
        }
    }
}

@Composable
private fun SahayamAppRoot(
    viewModel: SahayamViewModel,
    launchedReminderMedId: Long? = null,
    onConsumeLaunchedReminder: () -> Unit = {}
) {
    val context = LocalContext.current

    val dpdpAgreed by viewModel.dpdpAgreed.collectAsStateWithLifecycle()
    val languageChosen by viewModel.languageChosen.collectAsStateWithLifecycle()
    val countryChosen by viewModel.countryChosen.collectAsStateWithLifecycle()
    val authIntroCompleted by viewModel.authIntroCompleted.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }
    var editingLanguageOverlay by remember { mutableStateOf(false) }
    var editingCountryOverlay by remember { mutableStateOf(false) }
    var showRolePickerFromSettings by remember { mutableStateOf(false) }
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val profilePhotoPath by viewModel.profilePhotoPath.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val countryMode by viewModel.countryMode.collectAsStateWithLifecycle()
    val useWeightLbs by viewModel.useWeightLbs.collectAsStateWithLifecycle()

    val pinStage by viewModel.pinStage.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val lockoutSeconds by viewModel.lockoutSeconds.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val sugarLogs by viewModel.sugarLogs.collectAsStateWithLifecycle()
    val bpLogs by viewModel.bpLogs.collectAsStateWithLifecycle()
    val weightLogs by viewModel.weightLogs.collectAsStateWithLifecycle()
    val walkLogs by viewModel.walkLogs.collectAsStateWithLifecycle()
    val ashaNotes by viewModel.ashaNotes.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val symptomChecks by viewModel.symptomChecks.collectAsStateWithLifecycle()
    val customClinics by viewModel.customClinics.collectAsStateWithLifecycle()
    val lastSyncMillis by viewModel.lastSyncMillis.collectAsStateWithLifecycle()
    val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
    val snoozedUntilMap by viewModel.snoozedUntilMap.collectAsStateWithLifecycle()
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val lowRefillCount by viewModel.lowRefillCount.collectAsStateWithLifecycle()
    val testReminders by viewModel.testReminders.collectAsStateWithLifecycle()
    val dueTests by viewModel.dueTestReminders.collectAsStateWithLifecycle()
    val familyCode by viewModel.familyCode.collectAsStateWithLifecycle()
    val emergencyCard by viewModel.emergencyCard.collectAsStateWithLifecycle()
    val dangerAlert by viewModel.dangerAlert.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isOnline = NetworkUtils.isDeviceOnline(context)

    // Observe Firebase Auth state (Google Sign-In only; zero anonymous auth)
    var currentUser by remember { mutableStateOf(runCatching { Firebase.auth.currentUser }.getOrNull()) }
    DisposableEffect(Unit) {
        val auth = runCatching { Firebase.auth }.getOrNull()
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth?.addAuthStateListener(listener)
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }

    // Attempt silent Credential Manager sign-in once app is unlocked
    val currentUid = currentUser?.uid?.takeIf { it.isNotBlank() }
    LaunchedEffect(pinStage, showSplash) {
        if (!showSplash && pinStage == PinStage.UNLOCKED && currentUid == null) {
            attemptAutoSignIn(context)
        }
    }

    // UID-scoped CloudDirectoryViewModel (only created while signed in so no unauth Firestore listeners run)
    val cloudViewModel: CloudDirectoryViewModel? = if (currentUid != null) {
        key(currentUid) {
            viewModel(
                key = "cloud_dir_$currentUid",
                factory = viewModelFactory {
                    initializer {
                        CloudDirectoryViewModel(
                            repository = CloudClinicRepository(context.applicationContext),
                            userId = currentUid
                        )
                    }
                }
            )
        }
    } else {
        null
    }

    val cloudUiState: CloudDirectoryUiState = cloudViewModel?.uiState?.collectAsStateWithLifecycle()?.value
        ?: CloudDirectoryUiState.Loading
    val cloudClinics: List<ClinicItem> = remember(cloudUiState, currentUid) {
        when (cloudUiState) {
            is CloudDirectoryUiState.Success -> cloudUiState.clinics.map { it.toClinicItem(currentUid) }
            else -> emptyList()
        }
    }
    val cloudError: String? = (cloudUiState as? CloudDirectoryUiState.Error)?.message

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeFeedback()
        }
    }

    val effectiveUserName = userName.ifBlank { emergencyCard.name }
    val emergencyNumber = emergencyCard.emergencyNumber.ifBlank { countryMode.emergencyNumber }
    val todayDateKey = HealthSafetyUtils.todayDateKey()
    val todayMedsTaken = medicines.count { it.lastTakenDate == todayDateKey }
    val latestSugarText = sugarLogs.firstOrNull()?.value?.toString() ?: "--"
    val latestBpText = bpLogs.firstOrNull()?.let { "${it.systolic}/${it.diastolic}" } ?: "--/--"

    val speakPraiseTe = com.example.ui.components.rememberLocalizedSpeaker(com.example.utils.AppLanguage.TE)
    var activeGlobalReminder by remember { mutableStateOf<com.example.utils.DueMedicineReminder?>(null) }
    var dismissedReminderKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Keep daily offline AlarmManager reminders synchronized with saved medicines
    LaunchedEffect(medicines) {
        com.example.notifications.MedicineAlarmScheduler.syncAllReminders(context, medicines)
    }

    // Open reminder popup immediately when tapped from a local notification
    LaunchedEffect(launchedReminderMedId, medicines, pinStage, showSplash) {
        if (launchedReminderMedId != null && !showSplash && pinStage == PinStage.UNLOCKED) {
            val med = medicines.firstOrNull { it.id == launchedReminderMedId }
            if (med != null && med.lastTakenDate != todayDateKey) {
                val isMissed = com.example.utils.MedicineReminderUtils.isMedicineMissedToday(med, todayDateKey)
                val parsed = com.example.utils.MedicineReminderUtils.parseTimeLabelToHourMinute(med.timeLabel) ?: (8 to 0)
                activeGlobalReminder = com.example.utils.DueMedicineReminder(
                    medicine = med,
                    scheduledHour24 = parsed.first,
                    scheduledMinute = parsed.second,
                    minutesOverdue = if (isMissed) com.example.utils.MedicineReminderUtils.MISSED_THRESHOLD_MINUTES else 0,
                    isMissed = isMissed
                )
            }
            onConsumeLaunchedReminder()
        }
    }

    // Lightweight global ticker: checks every 30s if any tablet is due or missed (even on Home/Graph/Sugar screens!)
    val isAppUnlocked = !showSplash && (authIntroCompleted || currentUid != null) &&
        languageChosen && !editingLanguageOverlay &&
        !editingCountryOverlay && (countryChosen || dpdpAgreed) &&
        dpdpAgreed && pinStage == PinStage.UNLOCKED && !showRolePickerFromSettings
    LaunchedEffect(isAppUnlocked, medicines, snoozedUntilMap, dangerAlert) {
        if (!isAppUnlocked || dangerAlert != null) return@LaunchedEffect
        while (true) {
            val nowMs = System.currentTimeMillis()
            val today = HealthSafetyUtils.todayDateKey()
            val due = com.example.utils.MedicineReminderUtils.findDueOrMissedMedicine(
                medicines = medicines,
                todayKey = today,
                snoozedUntilMap = snoozedUntilMap,
                nowMillis = nowMs
            )
            if (due != null) {
                val sessionKey = "${due.medicine.id}_${today}_${if (due.isMissed) "missed" else "due"}"
                val snoozeExpired = (snoozedUntilMap[due.medicine.id] ?: 0L).let { it in 1L..nowMs }
                if (activeGlobalReminder == null && (snoozeExpired || sessionKey !in dismissedReminderKeys)) {
                    activeGlobalReminder = due
                }
            }
            kotlinx.coroutines.delay(30_000L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            // 0. Branded Teal Splash Screen
            showSplash -> {
                SplashScreen(onFinished = { showSplash = false })
            }

            // 0.5. Sign Up / Sign In via Mobile Number (SMS OTP) or Google right after app open
            !authIntroCompleted && currentUid == null -> {
                MobileAuthScreen(
                    language = language,
                    countryMode = countryMode,
                    userName = userName,
                    profilePhotoPath = profilePhotoPath,
                    onSelectCountryMode = viewModel::selectCountryMode,
                    onUpdateUserName = viewModel::updateUserName,
                    onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                    onAuthSuccess = {
                        viewModel.completeAuthIntro()
                        viewModel.notify("సైన్-ఇన్ విజయవంతమైంది! / Signed in")
                    },
                    onContinueOffline = {
                        viewModel.completeAuthIntro()
                    }
                )
            }

            // 1. Language Selection Screen (first launch or triggered from Home header)
            !languageChosen || editingLanguageOverlay -> {
                LanguageSelectScreen(
                    selectedLanguage = language,
                    onSelectLanguage = viewModel::selectLanguage,
                    onContinue = {
                        viewModel.confirmLanguageSelection()
                        editingLanguageOverlay = false
                    }
                )
            }

            // 2. Country Selection Screen (during first-time signup, or opened from PIN setup)
            editingCountryOverlay || (!countryChosen && !dpdpAgreed) -> {
                CountrySelectScreen(
                    selectedCountry = countryMode,
                    onSelectCountry = viewModel::selectCountryMode,
                    onContinue = {
                        viewModel.confirmCountrySelection()
                        editingCountryOverlay = false
                    }
                )
            }

            // 3. Mandatory DPDP/HIPAA Privacy Consent Gate
            !dpdpAgreed -> {
                DpdpConsentScreen(onAgree = viewModel::agreeDpdp)
            }

            // 4. 4-digit PIN Lock Gate (with 30-second lockout after 3 wrong tries)
            pinStage != PinStage.UNLOCKED -> {
                PinLockScreen(
                    stage = pinStage,
                    errorMessage = pinError,
                    lockoutSecondsRemaining = lockoutSeconds,
                    language = language,
                    countryMode = countryMode,
                    userName = userName,
                    profilePhotoPath = profilePhotoPath,
                    onNameChange = viewModel::updateUserName,
                    onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                    onChangeCountry = { editingCountryOverlay = true },
                    onStartNewUserSignup = viewModel::startNewUserSignup,
                    onPinComplete = viewModel::submitPin,
                    onClearError = viewModel::clearPinError
                )
            }

            // 4. Role Selection Gate ONLY when requested from Settings (elders go straight to Home as Patient)
            showRolePickerFromSettings -> {
                RoleSelectScreen(
                    language = language,
                    onSelectRole = { role ->
                        showRolePickerFromSettings = false
                        viewModel.selectRole(role)
                    }
                )
            }

            // 5. Unlocked App Screens
            else -> {
                val activeRole = userRole ?: UserRole.PATIENT
                LaunchedEffect(userRole) {
                    if (userRole == null) {
                        viewModel.selectRole(UserRole.PATIENT)
                    }
                }
                Crossfade(
                    targetState = currentScreen,
                    animationSpec = tween(durationMillis = 200),
                    label = "sahayam_screen"
                ) { screen ->
                    when (screen) {
                        AppScreen.Home -> HomeScreen(
                            emergencyNumber = emergencyNumber,
                            dueTests = dueTests,
                            lowRefillCount = lowRefillCount,
                            userName = userName,
                            profilePhotoPath = profilePhotoPath,
                            language = language,
                            isOnline = isOnline,
                            pendingSyncCount = pendingSyncCount,
                            lastSyncMillis = lastSyncMillis,
                            latestSugarText = latestSugarText,
                            latestBpText = latestBpText,
                            medsTakenToday = todayMedsTaken,
                            medsTotalCount = medicines.size,
                            onSyncNow = { viewModel.syncNow(NetworkUtils.isDeviceOnline(context)) },
                            onSelectLanguage = viewModel::selectLanguage,
                            onOpenLanguageSelect = { editingLanguageOverlay = true },
                            onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                            onSahayamUserLoggedIn = { profile ->
                                viewModel.updateUserName(profile.name)
                                val mappedLang = when (profile.language.lowercase()) {
                                    "telugu" -> com.example.utils.AppLanguage.TE
                                    "english" -> com.example.utils.AppLanguage.EN
                                    "hindi" -> com.example.utils.AppLanguage.HI
                                    "tamil" -> com.example.utils.AppLanguage.TA
                                    "kannada" -> com.example.utils.AppLanguage.KN
                                    "spanish" -> com.example.utils.AppLanguage.ES
                                    else -> null
                                }
                                if (mappedLang != null) {
                                    viewModel.selectLanguage(mappedLang)
                                }
                            },
                            onNavigate = viewModel::navigateTo,
                            onLock = viewModel::lockApp
                        )
                        AppScreen.SugarLog -> SugarLogScreen(
                            recentLogs = sugarLogs,
                            userName = userName.ifBlank { emergencyCard.name },
                            onSave = viewModel::saveSugarLog,
                            onDelete = viewModel::deleteSugarLog,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.BpLog -> BpLogScreen(
                            recentLogs = bpLogs,
                            weightLogs = weightLogs,
                            heightCm = emergencyCard.heightCm,
                            userName = userName.ifBlank { emergencyCard.name },
                            onSave = viewModel::saveBpLog,
                            onDelete = viewModel::deleteBpLog,
                            onSaveWeight = viewModel::saveWeightLog,
                            onDeleteWeight = viewModel::deleteWeightLog,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.Medicines -> MedicinesScreen(
                            medicines = medicines,
                            onAddMedicine = viewModel::addMedicine,
                            onToggleTaken = viewModel::toggleMedicineTaken,
                            onUpdateTabletsLeft = viewModel::updateMedicineTabletsLeft,
                            onDeleteMedicine = viewModel::deleteMedicine,
                            onBack = viewModel::navigateBackHome,
                            snoozedUntilMap = snoozedUntilMap,
                            onSnoozeMedicine = viewModel::snoozeMedicine,
                            userName = effectiveUserName,
                            customClinics = customClinics,
                            cloudClinics = cloudClinics
                        )
                        AppScreen.Graph -> GraphScreen(
                            sugarLogs = sugarLogs,
                            bpLogs = bpLogs,
                            weightLogs = weightLogs,
                            walkLogs = walkLogs,
                            medicines = medicines,
                            testReminders = testReminders,
                            emergencyCard = emergencyCard,
                            useWeightLbs = useWeightLbs,
                            countryMode = countryMode,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.EmergencyCard -> EmergencyCardScreen(
                            card = emergencyCard,
                            onSaveCard = viewModel::saveEmergencyCard,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.Family -> FamilyScreen(
                            familyCode = familyCode,
                            emergencyCard = emergencyCard,
                            sugarLogs = sugarLogs,
                            bpLogs = bpLogs,
                            medicines = medicines,
                            currentUserUid = currentUid,
                            currentUserEmail = currentUser?.email,
                            onRegenerateCode = viewModel::regenerateFamilyCode,
                            onOpenFamilyPlus = { viewModel.navigateTo(AppScreen.FamilyPlus) },
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.Food -> FoodScreen(
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.Tests -> TestsScreen(
                            reminders = testReminders,
                            onSaveReminder = viewModel::saveTestReminder,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.AshaDashboard -> {
                            val todayKey = HealthSafetyUtils.todayDateKey()
                            val takenToday = medicines.count { it.lastTakenDate == todayKey }
                            val latestSugar = sugarLogs.firstOrNull()?.let { "${it.value} mg/dL" } ?: "—"
                            val latestBp = bpLogs.firstOrNull()?.let { "${it.systolic}/${it.diastolic}" } ?: "—"
                            val latestWeight = weightLogs.firstOrNull()?.let {
                                AppStrings.formatWeight(it.weightKg, useWeightLbs)
                            } ?: "—"
                            val latestSymptom = symptomChecks.firstOrNull()?.resultLevel ?: "—"
                            AshaDashboardScreen(
                                notes = ashaNotes,
                                language = language,
                                useWeightLbs = useWeightLbs,
                                deviceFamilyCode = familyCode,
                                deviceSugarLatest = latestSugar,
                                deviceBpLatest = latestBp,
                                deviceWeightLatest = latestWeight,
                                deviceMedicinesTakenSummary = "$takenToday/${medicines.size}",
                                deviceLastSymptomResult = latestSymptom,
                                onSaveNote = viewModel::saveAshaNote,
                                onSwitchToPatient = {
                                    viewModel.selectRole(UserRole.PATIENT)
                                }
                            )
                        }
                        AppScreen.Walking -> WalkingScreen(
                            walkLogs = walkLogs,
                            language = language,
                            countryMode = countryMode,
                            onSaveWalk = viewModel::saveWalkLog,
                            onDeleteWalk = viewModel::deleteWalkLog,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.Telemedicine -> TelemedicineScreen(
                            bookings = bookings,
                            sugarLogs = sugarLogs,
                            bpLogs = bpLogs,
                            emergencyCard = emergencyCard,
                            language = language,
                            onBookDoctor = viewModel::addBooking,
                            onDeleteBooking = viewModel::deleteBooking,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.Settings -> SettingsScreen(
                            language = language,
                            countryMode = countryMode,
                            useWeightLbs = useWeightLbs,
                            userName = userName,
                            profilePhotoPath = profilePhotoPath,
                            onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                            onRemoveProfilePhoto = viewModel::removeProfilePhoto,
                            onSelectLanguage = viewModel::selectLanguage,
                            onSelectCountryMode = viewModel::selectCountryMode,
                            onSelectWeightLbs = viewModel::selectWeightUnitLbs,
                            onChangePin = viewModel::startChangePin,
                            onStartNewUserSignup = viewModel::startNewUserSignup,
                            onSwitchRole = { showRolePickerFromSettings = true },
                            onOpenPrivacy = { viewModel.navigateTo(AppScreen.Privacy) },
                            onOpenFamilyPlus = { viewModel.navigateTo(AppScreen.FamilyPlus) },
                            onBuildBackupJson = viewModel::buildBackupJson,
                            onRestoreBackupJson = viewModel::restoreBackupJson,
                            onNotify = viewModel::notify,
                            onSignedOut = viewModel::reopenAuthScreen,
                            cloudUserEmail = currentUser?.email,
                            isCloudSignedIn = currentUid != null,
                            cloudClinicCount = cloudClinics.size,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.FamilyPlus -> FamilyPlusScreen(
                            countryMode = countryMode,
                            language = language,
                            onBack = { viewModel.navigateTo(AppScreen.Settings) }
                        )
                        AppScreen.Privacy -> PrivacyScreen(
                            language = language,
                            onBuildBackupJson = viewModel::buildBackupJson,
                            onVerifyPin = viewModel::verifyPinRaw,
                            onDeleteAllData = viewModel::deleteAllUserData,
                            onNotify = viewModel::notify,
                            onBack = { viewModel.navigateTo(AppScreen.Settings) }
                        )
                        AppScreen.SymptomChecker -> SymptomCheckerScreen(
                            language = language,
                            history = symptomChecks,
                            onSaveCheck = viewModel::saveSymptomCheck,
                            onFindHospital = { viewModel.navigateTo(AppScreen.NearestClinics) },
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.FirstAid -> FirstAidScreen(
                            emergencyNumber = emergencyNumber,
                            language = language,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.NearestClinics -> NearestClinicsScreen(
                            customClinics = customClinics,
                            cloudClinics = cloudClinics,
                            currentUserUid = currentUid,
                            currentUserEmail = currentUser?.email,
                            cloudError = cloudError,
                            language = language,
                            userName = effectiveUserName,
                            savedMedicines = medicines,
                            onAddCustomClinic = { name, village, phone, type, open24h, distanceKm, address, lat, lng, teleOrder ->
                                // Save locally for offline access
                                viewModel.addCustomClinic(
                                    name, village, phone, type, open24h, distanceKm, address, lat, lng, teleOrder
                                )
                                // Also publish to live shared Firestore directory when signed in and phone meets rule bounds
                                if (phone.trim().length >= 6) {
                                    cloudViewModel?.addClinicToCloud(
                                        name = name,
                                        village = village,
                                        phone = phone,
                                        type = type,
                                        open24Hours = open24h,
                                        distanceKm = distanceKm,
                                        address = address,
                                        latitude = lat,
                                        longitude = lng,
                                        supportsTeleOrder = teleOrder
                                    ) { result ->
                                        result.onSuccess {
                                            viewModel.notify("క్లౌడ్‌లో అందరికీ షేర్ అయింది! / Shared live")
                                        }.onFailure {
                                            viewModel.notify("ఫోన్‌లో సేవ్ అయింది (క్లౌడ్ సింక్ విఫలమైంది)")
                                        }
                                    }
                                }
                            },
                            onDeleteCustomClinic = viewModel::deleteCustomClinic,
                            onDeleteCloudClinic = { cloudId ->
                                cloudViewModel?.deleteClinicFromCloud(cloudId) { result ->
                                    result.onSuccess {
                                        viewModel.notify("క్లౌడ్ నుండి తొలగించబడింది / Deleted")
                                    }.onFailure {
                                        viewModel.notify("తొలగించడం విఫలమైంది / Delete failed")
                                    }
                                }
                            },
                            onSaveCloudArea = { area ->
                                cloudViewModel?.saveUserArea(effectiveUserName, area)
                            },
                            onBack = viewModel::navigateBackHome
                        )
                    }
                }

                val showBottomNav = activeRole == UserRole.PATIENT &&
                    currentScreen in listOf(
                        AppScreen.Home,
                        AppScreen.Graph,
                        AppScreen.Medicines,
                        AppScreen.Settings,
                        AppScreen.Privacy
                    )

                // Show Floating 108/911 pill ONLY on secondary screens (Home already has the big clear red Emergency button!)
                if (currentScreen != AppScreen.Home) {
                    FloatingEmergencyButton(
                        emergencyNumber = emergencyNumber,
                        language = language,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 14.dp, bottom = if (showBottomNav) 108.dp else 72.dp)
                    )
                }

                // Floating Deep Teal Bottom Nav with soft fade backdrop so content never bleeds underneath
                if (showBottomNav) {
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        com.example.ui.theme.WarmPaperBg.copy(alpha = 0.88f),
                                        com.example.ui.theme.WarmPaperBg
                                    )
                                )
                            )
                            .navigationBarsPadding()
                            .padding(top = 10.dp)
                    ) {
                        SahayamBottomNav(
                            currentScreen = currentScreen,
                            onNavigate = viewModel::navigateTo
                        )
                    }
                }
            }
        }

        dangerAlert?.let { alert ->
            DangerAlertOverlay(
                alert = alert,
                familyPhone = emergencyCard.familyPhone,
                emergencyNumber = emergencyNumber,
                language = language,
                onFindHospital = { viewModel.navigateTo(AppScreen.NearestClinics) },
                onDismiss = viewModel::dismissDangerAlert
            )
        }

        if (dangerAlert == null) {
            activeGlobalReminder?.let { due ->
                val med = due.medicine
                com.example.ui.components.MedicineReminderPopup(
                    medicine = med,
                    userName = effectiveUserName,
                    isMissed = due.isMissed,
                    minutesOverdue = due.minutesOverdue,
                    familyPhone = emergencyCard.familyPhone,
                    autoSpeak = true,
                    onTaken = {
                        viewModel.toggleMedicineTaken(med)
                        com.example.notifications.MedicineAlarmScheduler.cancelMissedFollowUp(context, med.id)
                        val cleanName = effectiveUserName.trim()
                        val praiseTe = if (cleanName.isNotEmpty()) {
                            "చాలా మంచిది $cleanName గారు! మందు తీసుకున్నట్లు నమోదైంది."
                        } else {
                            "చాలా మంచిది! మందు తీసుకున్నట్లు నమోదైంది."
                        }
                        speakPraiseTe(praiseTe, "Good job! Medicine marked as taken.", 1)
                        activeGlobalReminder = null
                    },
                    onSnooze = {
                        viewModel.snoozeMedicine(med.id)
                        com.example.notifications.MedicineAlarmScheduler.scheduleMissedFollowUp(
                            context = context,
                            medicine = med,
                            delayMillis = 10 * 60_000L
                        )
                        val sessionKey = "${med.id}_${todayDateKey}_${if (due.isMissed) "missed" else "due"}"
                        dismissedReminderKeys = dismissedReminderKeys + sessionKey
                        activeGlobalReminder = null
                    },
                    onDismiss = {
                        // Dismissing without taking still reminds again if missed after snooze!
                        val sessionKey = "${med.id}_${todayDateKey}_${if (due.isMissed) "missed" else "due"}"
                        dismissedReminderKeys = dismissedReminderKeys + sessionKey
                        activeGlobalReminder = null
                    }
                )
            }
        }
    }
}

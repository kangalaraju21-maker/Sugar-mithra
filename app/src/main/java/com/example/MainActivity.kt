package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppScreen
import com.example.data.PinStage
import com.example.ui.SahayamViewModel
import com.example.ui.components.DangerAlertOverlay
import com.example.ui.components.FloatingEmergencyButton
import com.example.ui.components.SahayamBottomNav
import com.example.ui.screens.AshaDashboardScreen
import com.example.ui.screens.BpLogScreen
import com.example.ui.screens.DpdpConsentScreen
import com.example.ui.screens.EmergencyCardScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.FirstAidScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.GraphScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageSelectScreen
import com.example.ui.screens.MedicinesScreen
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SahayamTheme {
                SahayamAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SahayamAppRoot(viewModel: SahayamViewModel) {
    val context = LocalContext.current

    val dpdpAgreed by viewModel.dpdpAgreed.collectAsStateWithLifecycle()
    val languageChosen by viewModel.languageChosen.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }
    var editingLanguageOverlay by remember { mutableStateOf(false) }
    var showRolePickerFromSettings by remember { mutableStateOf(false) }
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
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

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeFeedback()
        }
    }

    val emergencyNumber = emergencyCard.emergencyNumber.ifBlank { countryMode.emergencyNumber }
    val todayDateKey = HealthSafetyUtils.todayDateKey()
    val todayMedsTaken = medicines.count { it.lastTakenDate == todayDateKey }
    val latestSugarText = sugarLogs.firstOrNull()?.value?.toString() ?: "--"
    val latestBpText = bpLogs.firstOrNull()?.let { "${it.systolic}/${it.diastolic}" } ?: "--/--"

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            // 0. Branded Teal Splash Screen
            showSplash -> {
                SplashScreen(onFinished = { showSplash = false })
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

            // 2. Mandatory DPDP/HIPAA Privacy Consent Gate
            !dpdpAgreed -> {
                DpdpConsentScreen(onAgree = viewModel::agreeDpdp)
            }

            // 3. 4-digit PIN Lock Gate (with 30-second lockout after 3 wrong tries)
            pinStage != PinStage.UNLOCKED -> {
                PinLockScreen(
                    stage = pinStage,
                    errorMessage = pinError,
                    lockoutSecondsRemaining = lockoutSeconds,
                    language = language,
                    userName = userName,
                    onNameChange = viewModel::updateUserName,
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
                            onNavigate = viewModel::navigateTo,
                            onLock = viewModel::lockApp
                        )
                        AppScreen.SugarLog -> SugarLogScreen(
                            recentLogs = sugarLogs,
                            onSave = viewModel::saveSugarLog,
                            onDelete = viewModel::deleteSugarLog,
                            onBack = viewModel::navigateBackHome
                        )
                        AppScreen.BpLog -> BpLogScreen(
                            recentLogs = bpLogs,
                            weightLogs = weightLogs,
                            heightCm = emergencyCard.heightCm,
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
                            onSnoozeMedicine = viewModel::snoozeMedicine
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
                            onRegenerateCode = viewModel::regenerateFamilyCode,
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
                            onSelectLanguage = viewModel::selectLanguage,
                            onSelectCountryMode = viewModel::selectCountryMode,
                            onSelectWeightLbs = viewModel::selectWeightUnitLbs,
                            onChangePin = viewModel::startChangePin,
                            onSwitchRole = { showRolePickerFromSettings = true },
                            onOpenPrivacy = { viewModel.navigateTo(AppScreen.Privacy) },
                            onBuildBackupJson = viewModel::buildBackupJson,
                            onRestoreBackupJson = viewModel::restoreBackupJson,
                            onNotify = viewModel::notify,
                            onBack = viewModel::navigateBackHome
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
                            language = language,
                            onAddCustomClinic = viewModel::addCustomClinic,
                            onDeleteCustomClinic = viewModel::deleteCustomClinic,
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
                            .padding(end = 14.dp, bottom = if (showBottomNav) 86.dp else 72.dp)
                    )
                }

                // Floating White Bottom Nav (Home, Graph, Medicines, Profile) on core tabs
                if (showBottomNav) {
                    SahayamBottomNav(
                        currentScreen = currentScreen,
                        onNavigate = viewModel::navigateTo,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                    )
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
    }
}

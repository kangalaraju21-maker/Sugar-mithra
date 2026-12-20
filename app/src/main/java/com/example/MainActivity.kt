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
import com.example.ui.screens.AshaDashboardScreen
import com.example.ui.screens.BpLogScreen
import com.example.ui.screens.DpdpConsentScreen
import com.example.ui.screens.EmergencyCardScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.GraphScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MedicinesScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RoleSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SugarLogScreen
import com.example.ui.screens.TelemedicineScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.WalkingScreen
import com.example.ui.theme.SahayamTheme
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
    val userRole by viewModel.userRole.collectAsStateWithLifecycle()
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
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val lowRefillCount by viewModel.lowRefillCount.collectAsStateWithLifecycle()
    val testReminders by viewModel.testReminders.collectAsStateWithLifecycle()
    val dueTests by viewModel.dueTestReminders.collectAsStateWithLifecycle()
    val familyCode by viewModel.familyCode.collectAsStateWithLifecycle()
    val emergencyCard by viewModel.emergencyCard.collectAsStateWithLifecycle()
    val dangerAlert by viewModel.dangerAlert.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        feedback?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeFeedback()
        }
    }

    val emergencyNumber = emergencyCard.emergencyNumber.ifBlank { countryMode.emergencyNumber }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            // 1. Mandatory DPDP Privacy Consent Gate on first launch
            !dpdpAgreed -> {
                DpdpConsentScreen(onAgree = viewModel::agreeDpdp)
            }

            // 2. 4-digit PIN Lock Gate (with 30-second lockout after 3 wrong tries)
            pinStage != PinStage.UNLOCKED -> {
                PinLockScreen(
                    stage = pinStage,
                    errorMessage = pinError,
                    lockoutSecondsRemaining = lockoutSeconds,
                    language = language,
                    onPinComplete = viewModel::submitPin,
                    onClearError = viewModel::clearPinError
                )
            }

            // 3. Role Selection Gate (Patient vs ASHA Worker)
            userRole == null -> {
                RoleSelectScreen(
                    language = language,
                    onSelectRole = viewModel::selectRole
                )
            }

            // 4. Unlocked App Screens
            else -> {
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
                            language = language,
                            onSelectLanguage = viewModel::selectLanguage,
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
                            onBack = viewModel::navigateBackHome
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
                        AppScreen.AshaDashboard -> AshaDashboardScreen(
                            notes = ashaNotes,
                            language = language,
                            useWeightLbs = useWeightLbs,
                            onSaveNote = viewModel::saveAshaNote,
                            onSwitchToPatient = {
                                viewModel.selectRole(UserRole.PATIENT)
                            }
                        )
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
                            onSwitchRole = viewModel::clearRoleForSwitch,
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
                    }
                }

                // Floating 1-touch Red Emergency Button (108 / 911) on every unlocked screen
                FloatingEmergencyButton(
                    emergencyNumber = emergencyNumber,
                    language = language,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 14.dp, bottom = if (currentScreen == AppScreen.Home) 158.dp else 72.dp)
                )
            }
        }

        dangerAlert?.let { alert ->
            DangerAlertOverlay(
                alert = alert,
                familyPhone = emergencyCard.familyPhone,
                emergencyNumber = emergencyNumber,
                language = language,
                onDismiss = viewModel::dismissDangerAlert
            )
        }
    }
}

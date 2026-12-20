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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppScreen
import com.example.data.PinStage
import com.example.ui.SahayamViewModel
import com.example.ui.components.DangerAlertOverlay
import com.example.ui.screens.BpLogScreen
import com.example.ui.screens.EmergencyCardScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.GraphScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MedicinesScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SugarLogScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.SahayamTheme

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

    val pinStage by viewModel.pinStage.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val sugarLogs by viewModel.sugarLogs.collectAsStateWithLifecycle()
    val bpLogs by viewModel.bpLogs.collectAsStateWithLifecycle()
    val weightLogs by viewModel.weightLogs.collectAsStateWithLifecycle()
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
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

    val emergencyNumber = emergencyCard.emergencyNumber.ifBlank { "108" }

    Box(modifier = Modifier.fillMaxSize()) {
        if (pinStage != PinStage.UNLOCKED) {
            PinLockScreen(
                stage = pinStage,
                errorMessage = pinError,
                onPinComplete = viewModel::submitPin,
                onClearError = viewModel::clearPinError
            )
        } else {
            Crossfade(
                targetState = currentScreen,
                animationSpec = tween(durationMillis = 200),
                label = "sahayam_screen"
            ) { screen ->
                when (screen) {
                    AppScreen.Home -> HomeScreen(
                        emergencyNumber = emergencyNumber,
                        dueTests = dueTests,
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
                        onDeleteMedicine = viewModel::deleteMedicine,
                        onBack = viewModel::navigateBackHome
                    )
                    AppScreen.Graph -> GraphScreen(
                        sugarLogs = sugarLogs,
                        bpLogs = bpLogs,
                        weightLogs = weightLogs,
                        medicines = medicines,
                        testReminders = testReminders,
                        emergencyCard = emergencyCard,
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
                }
            }
        }

        dangerAlert?.let { alert ->
            DangerAlertOverlay(
                alert = alert,
                familyPhone = emergencyCard.familyPhone,
                emergencyNumber = emergencyNumber,
                onDismiss = viewModel::dismissDangerAlert
            )
        }
    }
}

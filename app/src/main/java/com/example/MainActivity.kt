package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ClinicFilterMode
import com.example.data.MedicineEntity
import com.example.data.SahayamUserStore
import com.example.notifications.MedicineAlarmScheduler
import com.example.ui.SahayamViewModel
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamAddReadingScreen
import com.example.ui.sahayam.SahayamHomeScreen
import com.example.ui.sahayam.SahayamLoginScreen
import com.example.ui.sahayam.SahayamMedicineScreen
import com.example.ui.sahayam.SahayamProfileScreen
import com.example.ui.sahayam.SahayamReportsScreen
import com.example.ui.sahayam.SahayamTab
import com.example.ui.screens.EmergencyCardScreen
import com.example.ui.screens.FamilyPlusScreen
import com.example.ui.screens.FamilyScreen
import com.example.ui.screens.FirstAidScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.NearestClinicsScreen
import com.example.ui.screens.ReferralScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SymptomCheckerScreen
import com.example.ui.screens.TelemedicineScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.WalkingScreen
import com.example.firebase.PartnerDiagnosticCenter
import com.example.firebase.PartnerDoctor
import com.example.ui.admin.AdminPanelScreen
import com.example.ui.partner.PartnerHubScreen
import com.example.ui.theme.SahayamTheme
import com.example.utils.AppLanguage
import com.example.utils.CountryMode
import com.example.utils.LocalCountryMode
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.example.utils.SahayamCopy

enum class SahayamOverlay {
    NONE,
    DOCTOR,
    SETTINGS,
    WALKING,
    FOOD,
    TESTS,
    SYMPTOMS,
    FIRST_AID,
    CLINICS,
    EMERGENCY_CARD,
    FAMILY,
    FAMILY_PLUS,
    REFERRAL,
    PARTNER_HUB,
    PARTNER_ADMIN
}

class MainActivity : ComponentActivity() {
    private val viewModel: SahayamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SahayamTheme {
                SahayamSixScreenApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
private fun SahayamSixScreenApp(viewModel: SahayamViewModel) {
    val context = LocalContext.current
    val userStore = remember(context) { SahayamUserStore(context) }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var activeUser by remember { mutableStateOf(userStore.loadCurrentUser()) }
    var familyMembers by remember { mutableStateOf(userStore.loadFamilyMembers()) }
    var activeTab by remember { mutableStateOf(SahayamTab.HOME) }
    var overlay by remember { mutableStateOf(SahayamOverlay.NONE) }
    var adminReturnOverlay by remember { mutableStateOf(SahayamOverlay.NONE) }
    var pendingRefillMedicine by remember { mutableStateOf<MedicineEntity?>(null) }
    var pendingPartnerDoctor by remember { mutableStateOf<PartnerDoctor?>(null) }
    var pendingPartnerDoctorIsVideo by remember { mutableStateOf(false) }
    var pendingPartnerLab by remember { mutableStateOf<PartnerDiagnosticCenter?>(null) }

    val sugarLogs by viewModel.sugarLogs.collectAsStateWithLifecycle()
    val bpLogs by viewModel.bpLogs.collectAsStateWithLifecycle()
    val weightLogs by viewModel.weightLogs.collectAsStateWithLifecycle()
    val walkLogs by viewModel.walkLogs.collectAsStateWithLifecycle()
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val testReminders by viewModel.testReminders.collectAsStateWithLifecycle()
    val emergencyCard by viewModel.emergencyCard.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val symptomChecks by viewModel.symptomChecks.collectAsStateWithLifecycle()
    val customClinics by viewModel.customClinics.collectAsStateWithLifecycle()
    val familyCode by viewModel.familyCode.collectAsStateWithLifecycle()
    val profilePhotoPath by viewModel.profilePhotoPath.collectAsStateWithLifecycle()
    val countryMode by viewModel.countryMode.collectAsStateWithLifecycle()
    val useWeightLbs by viewModel.useWeightLbs.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val emergencyNumber = emergencyCard.emergencyNumber.ifBlank { countryMode.emergencyNumber }

    LaunchedEffect(feedback) {
        feedback?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeFeedback()
        }
    }

    // Keep daily offline AlarmManager reminders synchronized with saved medicines
    LaunchedEffect(medicines) {
        MedicineAlarmScheduler.syncAllReminders(context, medicines)
        com.example.notifications.AppointmentReminderScheduler.ensureNotificationChannel(context)
    }

    val sahayamStrings = remember(language) { SahayamCopy.of(language) }

    // Ensure starter demo readings exist once logged in on an empty phone and sync chosen language
    LaunchedEffect(activeUser) {
        activeUser?.let { profile ->
            val mapped = when (profile.language.lowercase()) {
                "telugu" -> AppLanguage.TE
                "hindi" -> AppLanguage.HI
                "tamil" -> AppLanguage.TA
                "kannada" -> AppLanguage.KN
                "spanish" -> AppLanguage.ES
                else -> AppLanguage.EN
            }
            if (language != mapped) viewModel.selectLanguage(mapped)
            viewModel.seedDemoDataIfEmpty(userStore, profile.name)
        }
    }

    val view = LocalView.current
    val useLightStatusBarIcons = showSplash ||
        activeUser == null ||
        overlay != SahayamOverlay.NONE

    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !useLightStatusBarIcons
        controller.isAppearanceLightNavigationBars = !showSplash && activeUser != null
    }

    CompositionLocalProvider(
        LocalSahayamLang provides language,
        LocalCountryMode provides countryMode,
        LocalSahayamStrings provides sahayamStrings
    ) {
    when {
        showSplash -> {
            SplashScreen(onFinished = { showSplash = false })
        }

        // Strict Login Gate — cannot reach Home without logging in; persisted offline
        activeUser == null -> {
            SahayamLoginScreen(
                profilePhotoPath = profilePhotoPath,
                onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                onSelectLanguage = viewModel::selectLanguage,
                onLoginSuccess = { profile ->
                    activeUser = profile
                    viewModel.updateUserName(profile.name)
                    val mapped = when (profile.language.lowercase()) {
                        "telugu" -> AppLanguage.TE
                        "hindi" -> AppLanguage.HI
                        "tamil" -> AppLanguage.TA
                        "kannada" -> AppLanguage.KN
                        "spanish" -> AppLanguage.ES
                        else -> AppLanguage.EN
                    }
                    viewModel.selectLanguage(mapped)
                    val matchedMode = when (profile.countryCode) {
                        "+1" -> CountryMode.USA
                        "+44" -> CountryMode.UK
                        "+61" -> CountryMode.AUSTRALIA
                        "+971", "+966", "+974" -> CountryMode.UAE
                        else -> CountryMode.INDIA
                    }
                    viewModel.selectCountryMode(matchedMode)
                    viewModel.seedDemoDataIfEmpty(userStore, profile.name)
                    activeTab = SahayamTab.HOME
                    overlay = SahayamOverlay.NONE
                    val s = SahayamCopy.of(mapped)
                    Toast.makeText(
                        context,
                        "${s.loginSuccessPrefix}, ${profile.name}!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }

        overlay != SahayamOverlay.NONE -> {
            val current = activeUser!!
            val goBack: () -> Unit = {
                overlay = SahayamOverlay.NONE
                pendingRefillMedicine = null
                pendingPartnerDoctor = null
                pendingPartnerLab = null
            }
            BackHandler(onBack = goBack)

            when (overlay) {
                SahayamOverlay.DOCTOR -> TelemedicineScreen(
                    bookings = bookings,
                    sugarLogs = sugarLogs,
                    bpLogs = bpLogs,
                    emergencyCard = emergencyCard.copy(name = emergencyCard.name.ifBlank { current.name }),
                    language = language,
                    onBookDoctor = viewModel::addBooking,
                    onDeleteBooking = viewModel::deleteBooking,
                    onBack = goBack,
                    preselectedPartnerDoctor = pendingPartnerDoctor,
                    preselectedPartnerIsVideo = pendingPartnerDoctorIsVideo,
                    onClearPreselectedPartner = {
                        pendingPartnerDoctor = null
                        pendingPartnerDoctorIsVideo = false
                    }
                )

                SahayamOverlay.WALKING -> WalkingScreen(
                    walkLogs = walkLogs,
                    language = language,
                    countryMode = countryMode,
                    onSaveWalk = viewModel::saveWalkLog,
                    onDeleteWalk = viewModel::deleteWalkLog,
                    onBack = goBack,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.FOOD -> FoodScreen(
                    onBack = goBack,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.TESTS -> TestsScreen(
                    reminders = testReminders,
                    onSaveReminder = viewModel::saveTestReminder,
                    onBack = goBack,
                    onSelectTab = { tab ->
                        pendingPartnerLab = null
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    },
                    preselectedPartnerLab = pendingPartnerLab,
                    userName = current.name,
                    onClearPreselectedLab = { pendingPartnerLab = null }
                )

                SahayamOverlay.SYMPTOMS -> SymptomCheckerScreen(
                    language = language,
                    history = symptomChecks,
                    onSaveCheck = viewModel::saveSymptomCheck,
                    onFindHospital = { overlay = SahayamOverlay.CLINICS },
                    onBack = goBack,
                    emergencyNumber = emergencyNumber,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.FIRST_AID -> FirstAidScreen(
                    emergencyNumber = emergencyNumber,
                    language = language,
                    onBack = goBack,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.CLINICS -> NearestClinicsScreen(
                    customClinics = customClinics,
                    cloudClinics = emptyList(),
                    currentUserUid = null,
                    currentUserEmail = null,
                    cloudError = null,
                    language = language,
                    userName = current.name,
                    savedMedicines = medicines,
                    initialFilterMode = if (pendingRefillMedicine != null) ClinicFilterMode.PHARMACIES else ClinicFilterMode.ALL,
                    refillMedicine = pendingRefillMedicine,
                    onClearRefillMedicine = { pendingRefillMedicine = null },
                    onAddCustomClinic = { name, village, phone, type, open24h, distanceKm, address, lat, lng, teleOrder ->
                        viewModel.addCustomClinic(
                            name, village, phone, type, open24h, distanceKm, address, lat, lng, teleOrder
                        )
                    },
                    onDeleteCustomClinic = viewModel::deleteCustomClinic,
                    onDeleteCloudClinic = {},
                    onSaveCloudArea = {},
                    onBack = goBack,
                    onSelectTab = { tab ->
                        pendingRefillMedicine = null
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    },
                    onBookPartnerDoctor = { doctor, isVideo ->
                        pendingPartnerDoctor = doctor
                        pendingPartnerDoctorIsVideo = isVideo
                        overlay = SahayamOverlay.DOCTOR
                    },
                    onBookPartnerDiagnostic = { lab ->
                        pendingPartnerLab = lab
                        overlay = SahayamOverlay.TESTS
                    }
                )

                SahayamOverlay.EMERGENCY_CARD -> EmergencyCardScreen(
                    card = emergencyCard.copy(
                        name = emergencyCard.name.ifBlank { current.name },
                        bloodGroup = emergencyCard.bloodGroup.ifBlank { current.bloodGroup },
                        age = emergencyCard.age.ifBlank { current.age },
                        heightCm = emergencyCard.heightCm.ifBlank { current.heightCm },
                        familyPhone = emergencyCard.familyPhone.ifBlank { familyMembers.firstOrNull()?.phone.orEmpty() },
                        emergencyNumber = emergencyNumber
                    ),
                    onSaveCard = viewModel::saveEmergencyCard,
                    onBack = goBack,
                    profilePhotoPath = profilePhotoPath,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.FAMILY -> FamilyScreen(
                    familyCode = familyCode,
                    emergencyCard = emergencyCard.copy(name = emergencyCard.name.ifBlank { current.name }),
                    sugarLogs = sugarLogs,
                    bpLogs = bpLogs,
                    medicines = medicines,
                    currentUserUid = null,
                    currentUserEmail = null,
                    familyMembers = familyMembers,
                    onRegenerateCode = viewModel::regenerateFamilyCode,
                    onOpenFamilyPlus = { overlay = SahayamOverlay.FAMILY_PLUS },
                    onBack = goBack,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.FAMILY_PLUS -> FamilyPlusScreen(
                    countryMode = countryMode,
                    language = language,
                    userName = current.name,
                    userMobile = current.mobile,
                    onOpenReferral = { overlay = SahayamOverlay.REFERRAL },
                    onBack = goBack,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.REFERRAL -> ReferralScreen(
                    userName = current.name,
                    userMobile = current.mobile,
                    onOpenUpgrade = { overlay = SahayamOverlay.FAMILY_PLUS },
                    onBack = goBack,
                    onSelectTab = { tab ->
                        overlay = SahayamOverlay.NONE
                        activeTab = tab
                    }
                )

                SahayamOverlay.SETTINGS -> SettingsScreen(
                    language = language,
                    countryMode = countryMode,
                    useWeightLbs = useWeightLbs,
                    userName = current.name,
                    profilePhotoPath = profilePhotoPath,
                    onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                    onRemoveProfilePhoto = viewModel::removeProfilePhoto,
                    onSelectLanguage = { newLang ->
                        viewModel.selectLanguage(newLang)
                        val langName = when (newLang) {
                            AppLanguage.TE -> "Telugu"
                            AppLanguage.HI -> "Hindi"
                            AppLanguage.TA -> "Tamil"
                            AppLanguage.KN -> "Kannada"
                            AppLanguage.ES -> "Spanish"
                            else -> "English"
                        }
                        val updated = current.copy(language = langName)
                        userStore.saveUser(updated)
                        activeUser = updated
                    },
                    onSelectCountryMode = viewModel::selectCountryMode,
                    onSelectWeightLbs = viewModel::selectWeightUnitLbs,
                    onChangePin = viewModel::startChangePin,
                    onStartNewUserSignup = {
                        userStore.clearCurrentUser()
                        activeUser = null
                        overlay = SahayamOverlay.NONE
                    },
                    onSwitchRole = {},
                    onOpenPrivacy = goBack,
                    onOpenFamilyPlus = { overlay = SahayamOverlay.FAMILY_PLUS },
                    onBuildBackupJson = viewModel::buildBackupJson,
                    onRestoreBackupJson = viewModel::restoreBackupJson,
                    onNotify = viewModel::notify,
                    onSignedOut = {
                        userStore.clearCurrentUser()
                        activeUser = null
                        overlay = SahayamOverlay.NONE
                    },
                    onBack = goBack
                )

                SahayamOverlay.PARTNER_HUB -> PartnerHubScreen(
                    lang = language,
                    defaultCountry = countryMode,
                    defaultName = current.name,
                    defaultMobile = current.fullNumber,
                    onOpenAdminPanel = {
                        adminReturnOverlay = SahayamOverlay.PARTNER_HUB
                        overlay = SahayamOverlay.PARTNER_ADMIN
                    },
                    onGoHome = {
                        overlay = SahayamOverlay.NONE
                        activeTab = SahayamTab.HOME
                    },
                    onBack = goBack
                )

                SahayamOverlay.PARTNER_ADMIN -> AdminPanelScreen(
                    repository = remember(context) { com.example.firebase.AdminRepository(context) },
                    onBack = { overlay = adminReturnOverlay }
                )

                SahayamOverlay.NONE -> Unit
            }
        }

        else -> {
            val current = activeUser!!
            if (activeTab != SahayamTab.HOME) {
                BackHandler { activeTab = SahayamTab.HOME }
            }

            val isImeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EmPalette.MintBg)
            ) {
                Box(
                    modifier = Modifier
                        .displayCutoutPadding()
                        .imePadding()
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .align(Alignment.TopCenter)
                ) {
                Crossfade(
                    targetState = activeTab,
                    animationSpec = tween(180),
                    label = "sahayam_tab"
                ) { tab ->
                    when (tab) {
                        SahayamTab.HOME -> SahayamHomeScreen(
                            user = current,
                            profilePhotoPath = profilePhotoPath,
                            emergencyNumber = emergencyNumber,
                            sugarLogs = sugarLogs,
                            bpLogs = bpLogs,
                            medicines = medicines,
                            onSelectTab = { activeTab = it },
                            onOpenOverlay = { overlay = it }
                        )

                        SahayamTab.ADD -> SahayamAddReadingScreen(
                            familyMembers = familyMembers,
                            sugarLogs = sugarLogs,
                            bpLogs = bpLogs,
                            onSaveSugar = { value, meal ->
                                viewModel.saveSugarLog(value, meal)
                            },
                            onSaveBp = { sys, dia ->
                                viewModel.saveBpLog(sys, dia)
                            },
                            onDeleteSugar = viewModel::deleteSugarLog,
                            onDeleteBp = viewModel::deleteBpLog,
                            onSavedGoHome = {
                                activeTab = SahayamTab.HOME
                            }
                        )

                        SahayamTab.MEDICINE -> SahayamMedicineScreen(
                            medicines = medicines,
                            onToggleTaken = viewModel::toggleMedicineTaken,
                            onUpdateTabletsLeft = viewModel::updateMedicineTabletsLeft,
                            onAddMedicine = { name, timeLabel, category, dose, whenText ->
                                viewModel.addMedicine(
                                    name = name,
                                    timeLabel = timeLabel,
                                    photoPath = null,
                                    category = category,
                                    dose = dose,
                                    whenToTake = whenText,
                                    brandHint = ""
                                )
                            },
                            onDeleteMedicine = viewModel::deleteMedicine,
                            onRefillOrder = { med ->
                                pendingRefillMedicine = med
                                overlay = SahayamOverlay.CLINICS
                            }
                        )

                        SahayamTab.REPORTS -> SahayamReportsScreen(
                            userName = current.name,
                            sugarLogs = sugarLogs,
                            bpLogs = bpLogs,
                            weightLogs = weightLogs,
                            walkLogs = walkLogs,
                            medicines = medicines,
                            testReminders = testReminders,
                            emergencyCard = emergencyCard
                        )

                        SahayamTab.PROFILE -> SahayamProfileScreen(
                            user = current,
                            profilePhotoPath = profilePhotoPath,
                            familyMembers = familyMembers,
                            onUpdatePhoto = viewModel::updateProfilePhoto,
                            onUpdateUser = { updated ->
                                userStore.saveUser(updated)
                                activeUser = updated
                                viewModel.updateUserName(updated.name)
                                val mapped = when (updated.language.lowercase()) {
                                    "telugu" -> AppLanguage.TE
                                    "english" -> AppLanguage.EN
                                    "hindi" -> AppLanguage.HI
                                    "tamil" -> AppLanguage.TA
                                    "kannada" -> AppLanguage.KN
                                    else -> AppLanguage.TE
                                }
                                viewModel.selectLanguage(mapped)
                            },
                            onSaveFamilyMembers = { list ->
                                familyMembers = list
                                userStore.saveFamilyMembers(list)
                            },
                            onOpenEmergencyCard = { overlay = SahayamOverlay.EMERGENCY_CARD },
                            onOpenFamilyShare = { overlay = SahayamOverlay.FAMILY },
                            onOpenUpgrade = { overlay = SahayamOverlay.FAMILY_PLUS },
                            onOpenReferral = { overlay = SahayamOverlay.REFERRAL },
                            onOpenPartner = { overlay = SahayamOverlay.PARTNER_HUB },
                            onOpenAdminPanel = {
                                adminReturnOverlay = SahayamOverlay.NONE
                                overlay = SahayamOverlay.PARTNER_ADMIN
                            },
                            onOpenSettings = { overlay = SahayamOverlay.SETTINGS },
                            onLogout = {
                                userStore.clearCurrentUser()
                                activeUser = null
                                activeTab = SahayamTab.HOME
                                Toast.makeText(context, sahayamStrings.profileLoggedOut, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
                }

                // Persistent 5-slot Bottom Nav (hidden while soft keyboard is open so inputs stay clear)
                if (!isImeOpen) {
                    EmeraldBottomNav(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
    }
}

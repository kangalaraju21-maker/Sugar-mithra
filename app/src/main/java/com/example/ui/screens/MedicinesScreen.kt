package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MedicineCatalog
import com.example.data.MedicineCategory
import com.example.data.MedicineEntity
import com.example.data.MedicineOption
import com.example.data.PhotoStorage
import com.example.data.WhenOption
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.LargeNumberPad
import com.example.ui.components.SahayamTopBar
import com.example.ui.theme.BorderStone
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.MedGreenTint
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SugarRedTint
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.HealthSafetyUtils
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MedicinesScreen(
    medicines: List<MedicineEntity>,
    onAddMedicine: (
        name: String,
        timeLabel: String,
        photoPath: String?,
        category: MedicineCategory,
        dose: String,
        whenToTake: String,
        brandHint: String
    ) -> Unit,
    onToggleTaken: (MedicineEntity) -> Unit,
    onUpdateTabletsLeft: (MedicineEntity, Int) -> Unit = { _, _ -> },
    onDeleteMedicine: (MedicineEntity) -> Unit,
    onBack: () -> Unit,
    snoozedUntilMap: Map<Long, Long> = emptyMap(),
    onSnoozeMedicine: (Long) -> Unit = {},
    userName: String = "",
    customClinics: List<com.example.data.CustomClinicEntity> = emptyList(),
    cloudClinics: List<com.example.data.ClinicItem> = emptyList()
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf(MedicineCategory.SUGAR) }
    var scannedOption by remember { mutableStateOf<MedicineOption?>(null) }
    var scannedPhotoPath by remember { mutableStateOf<String?>(null) }
    var deleteCandidate by remember { mutableStateOf<MedicineEntity?>(null) }
    var refillCandidate by remember { mutableStateOf<MedicineEntity?>(null) }
    var activeReminderMed by remember { mutableStateOf<MedicineEntity?>(null) }
    var autoPromptedThisVisit by remember { mutableStateOf(false) }
    var showAddForm by remember(medicines.isEmpty()) { mutableStateOf(medicines.isEmpty()) }
    val speakTe = com.example.ui.components.rememberLocalizedSpeaker(com.example.utils.AppLanguage.TE)

    val todayKey = HealthSafetyUtils.todayDateKey()
    val takenCount = medicines.count { it.lastTakenDate == todayKey }
    val catColors = categoryColors(selectedCategory)
    val nowMs = System.currentTimeMillis()
    val dueReminder = com.example.utils.MedicineReminderUtils.findDueOrMissedMedicine(
        medicines = medicines,
        todayKey = todayKey,
        snoozedUntilMap = snoozedUntilMap,
        nowMillis = nowMs
    )
    val nextDueMed = dueReminder?.medicine ?: medicines.firstOrNull { med ->
        med.lastTakenDate != todayKey && (snoozedUntilMap[med.id] ?: 0L) <= nowMs
    }

    val context = LocalContext.current
    var hasNotifPermission by remember {
        mutableStateOf(
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            SahayamTopBar(
                titleTe = "నా మందులు",
                titleEn = "My Medicines",
                accentColor = MedGreen,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Prominent Red Safety Text
                MedicineSafetyBanner()

                // Android 13+ Notification permission helper (offline daily tablet alerts)
                if (!hasNotifPermission && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = com.example.ui.theme.TealTint,
                        border = BorderStroke(1.5.dp, com.example.ui.theme.PrimaryTeal)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🔔 సమయానికి అలర్ట్ రావడానికి నోటిఫికేషన్లు ఆన్ చేయండి",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = com.example.ui.theme.TealGradientDark
                            )
                            Text(
                                text = "Turn on notifications so you get tablet reminders even when the app is closed.",
                                fontFamily = JakartaFont,
                                fontSize = 13.5.sp,
                                color = InkSecondary
                            )
                            Button(
                                onClick = {
                                    notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = com.example.ui.theme.PrimaryTeal,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("enable_medicine_notifications_button")
                            ) {
                                Text(
                                    text = "అలర్ట్ ఆన్ చేయండి / Turn On Alerts",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                // Quick Personalized Medicine Reminder Voice Check button
                if (nextDueMed != null) {
                    Button(
                        onClick = { activeReminderMed = nextDueMed },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("medicine_reminder_check_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dueReminder?.isMissed == true) EmergencyCrimson else com.example.ui.theme.CautionAmber,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (dueReminder?.isMissed == true) {
                                "⚠️ మందు ఇంకా వేసుకోలేదు! / Missed Reminder"
                            } else {
                                "🔔 రిమైండర్ వినండి / Test Reminder Voice"
                            },
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                }

                // Today's Saved Medicines FIRST (calm & fast for elderly users)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "నా మందుల జాబితా",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            color = InkPrimary
                        )
                        Text(
                            text = "Today's Medicines • Tap Taken after taking",
                            fontFamily = JakartaFont,
                            fontSize = 14.sp,
                            color = InkSecondary
                        )
                    }
                    if (medicines.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (takenCount == medicines.size) MedGreenTint else SugarRedTint,
                            border = BorderStroke(1.5.dp, if (takenCount == medicines.size) MedGreen else SugarRed)
                        ) {
                            Text(
                                text = "$takenCount / ${medicines.size}",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = if (takenCount == medicines.size) MedGreenDark else SugarRed,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (medicines.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, BorderStone),
                        shadowElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_meds_icon_1797827056334),
                                contentDescription = stringResource(R.string.cd_medicine_photo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(1.5.dp, MedGreen.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "ఇంకా మందులు లేవు",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap Add Medicine below to pick from the doctor-prescribed list or scan strip.",
                                fontFamily = JakartaFont,
                                fontSize = 15.sp,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    medicines.forEach { medicine ->
                        MedicineCard(
                            medicine = medicine,
                            isTakenToday = medicine.lastTakenDate == todayKey,
                            onToggleTaken = { onToggleTaken(medicine) },
                            onUpdateTabletsLeft = { newCount -> onUpdateTabletsLeft(medicine, newCount) },
                            onOrderRefill = { refillCandidate = medicine },
                            onDeleteClick = { deleteCandidate = medicine }
                        )
                    }
                }

                // Expandable Add Medicine section (keeps main screen super clean for elders!)
                Button(
                    onClick = { showAddForm = !showAddForm },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .testTag("medicine_toggle_add_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showAddForm) SoftCreamSurface else com.example.ui.theme.PrimaryTeal,
                        contentColor = if (showAddForm) InkPrimary else Color.White
                    ),
                    border = if (showAddForm) BorderStroke(2.dp, com.example.ui.theme.PrimaryTeal) else null
                ) {
                    Text(
                        text = if (showAddForm) "✕ ఫారమ్ మూసివేయి / Hide Add Form" else "➕ కొత్త మందు జోడించండి / Add Medicine",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                }

                if (showAddForm) {
                    // 3 Tabs on top: Sugar Tablets, BP Tablets, Insulin
                    MedicineCategoryTabs(
                        selected = selectedCategory,
                        onSelect = { selectedCategory = it }
                    )

                    // Offline OCR Strip Scan button (never auto-saves; pre-selects for confirmation)
                    MedicineStripScanCard(
                        onMedicineMatched = { matchedCategory, matchedOption, savedPath ->
                            selectedCategory = matchedCategory
                            scannedOption = matchedOption
                            scannedPhotoPath = savedPath
                        }
                    )

                    // Dropdown Selector Card (select, not type!)
                    MedicineSelectorForm(
                        category = selectedCategory,
                        colors = catColors,
                        preselectedOption = scannedOption,
                        preselectedPhotoPath = scannedPhotoPath,
                        onPreselectionConsumed = {
                            scannedOption = null
                            scannedPhotoPath = null
                        },
                        onSave = { name, timeLabel, photoPath, dose, whenToTake, brandHint ->
                            onAddMedicine(
                                name,
                                timeLabel,
                                photoPath,
                                selectedCategory,
                                dose,
                                whenToTake,
                                brandHint
                            )
                            showAddForm = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(118.dp))
                DisclaimerFooter()
            }
        }
    }

    refillCandidate?.let { med ->
        com.example.ui.components.PharmacyRefillDialog(
            medicine = med,
            customClinics = customClinics,
            cloudClinics = cloudClinics,
            userName = userName,
            onDismiss = { refillCandidate = null }
        )
    }

    activeReminderMed?.let { med ->
        val isMedMissed = com.example.utils.MedicineReminderUtils.isMedicineMissedToday(med, todayKey)
        val overdueMins = if (dueReminder?.medicine?.id == med.id) dueReminder.minutesOverdue else 0
        com.example.ui.components.MedicineReminderPopup(
            medicine = med,
            userName = userName,
            isMissed = isMedMissed,
            minutesOverdue = overdueMins,
            autoSpeak = true,
            onTaken = {
                onToggleTaken(med)
                val cleanName = userName.trim()
                val praiseTe = if (cleanName.isNotEmpty()) {
                    "చాలా మంచిది $cleanName గారు! మందు తీసుకున్నట్లు నమోదైంది."
                } else {
                    "చాలా మంచిది! మందు తీసుకున్నట్లు నమోదైంది."
                }
                speakTe(praiseTe, "Good job! Medicine marked as taken.", 1)
                activeReminderMed = null
            },
            onSnooze = {
                onSnoozeMedicine(med.id)
                com.example.notifications.MedicineAlarmScheduler.scheduleMissedFollowUp(
                    context = context,
                    medicine = med,
                    delayMillis = 10 * 60_000L
                )
                activeReminderMed = null
            },
            onDismiss = { activeReminderMed = null }
        )
    }

    deleteCandidate?.let { med ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = {
                Text(
                    text = "మందును తీసివేయాలా? / Delete?",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            },
            text = {
                Text(
                    text = med.name,
                    fontFamily = NotoTeluguFont,
                    fontSize = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMedicine(med)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyCrimson),
                    modifier = Modifier.heightIn(min = 50.dp)
                ) {
                    Text("తీసివేయి / Delete", fontFamily = NotoTeluguFont, fontSize = 16.sp)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { deleteCandidate = null },
                    modifier = Modifier.heightIn(min = 50.dp)
                ) {
                    Text("వద్దు / Cancel", fontFamily = NotoTeluguFont, fontSize = 16.sp)
                }
            }
        )
    }
}

@Composable
private fun MedicineSelectorForm(
    category: MedicineCategory,
    colors: CategoryColors,
    preselectedOption: MedicineOption?,
    preselectedPhotoPath: String?,
    onPreselectionConsumed: () -> Unit,
    onSave: (
        name: String,
        timeLabel: String,
        photoPath: String?,
        dose: String,
        whenToTake: String,
        brandHint: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedOption by remember(category) { mutableStateOf<MedicineOption?>(null) }
    var customOtherName by remember(category) { mutableStateOf("") }
    var selectedDose by remember(category) { mutableStateOf("") }
    var insulinUnitsDigits by remember(category) { mutableStateOf("") }
    var selectedWhen by remember(category) { mutableStateOf<WhenOption?>(null) }
    var timeLabel by remember(category) { mutableStateOf("ఉదయం 8:00 AM") }
    var photoPath by remember(category) { mutableStateOf<String?>(null) }
    var errorText by remember(category) { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(preselectedOption, preselectedPhotoPath) {
        if (preselectedOption != null) {
            selectedOption = preselectedOption
            if (preselectedPhotoPath != null) photoPath = preselectedPhotoPath
            errorText = null
            onPreselectionConsumed()
        }
    }

    var showMedicinePicker by remember { mutableStateOf(false) }
    var showDosePicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = PhotoStorage.saveMedicinePhoto(context, uri)
                if (savedPath != null) {
                    PhotoStorage.deletePhotoIfExists(photoPath)
                    photoPath = savedPath
                } else {
                    errorText = "ఫోటో సేవ్ కాలేదు / Could not save photo"
                }
            }
        }
    }

    val previewBitmap = remember(photoPath) { PhotoStorage.loadBitmap(photoPath) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.5.dp, colors.primary),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dropdown trigger button (search inside modal)
            val displayTe = selectedOption?.teluguName.orEmpty()
            val displaySub = selectedOption?.let { opt ->
                if (opt.brands.isNotBlank()) "${opt.englishName} (${opt.brands})" else opt.englishName
            }.orEmpty()

            PickerDropdownButton(
                labelTe = "${category.labelTe} ఎంచుకోండి",
                labelEn = "Select from list",
                valueTe = displayTe,
                valueSub = displaySub,
                accentColor = colors.primary,
                accentTint = colors.tint,
                testTag = "medicine_dropdown_button",
                onClick = {
                    errorText = null
                    showMedicinePicker = true
                }
            )

            // Manual text box ONLY if user selects "Other / ఇతరం"
            if (selectedOption?.isOther == true) {
                OutlinedTextField(
                    value = customOtherName,
                    onValueChange = {
                        customOtherName = it
                        errorText = null
                    },
                    label = {
                        Text(
                            text = "మందు పేరు / Type medicine name",
                            fontFamily = NotoTeluguFont,
                            fontSize = 17.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medicine_other_name_input")
                )
            }

            // Show Dose, When, Time, Photo ONLY after selecting a medicine
            if (selectedOption != null) {
                // 1. DOSE (Dropdown for Tablets; Big Number Pad 1-100 Units for Insulin)
                if (category == MedicineCategory.INSULIN) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "యూనిట్లు / Insulin Units (1 – 100)",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.dark
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("insulin_units_display"),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.tint,
                            border = BorderStroke(2.5.dp, colors.primary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (insulinUnitsDigits.isEmpty()) "__" else insulinUnitsDigits,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 42.sp,
                                    color = colors.dark
                                )
                                Text(
                                    text = "యూనిట్లు / Units",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = colors.primary
                                )
                            }
                        }
                        LargeNumberPad(
                            accentColor = colors.primary,
                            keyHeight = 56.dp,
                            onDigit = { d ->
                                val candidate = insulinUnitsDigits + d
                                val parsed = candidate.toIntOrNull()
                                if (parsed != null && parsed in 1..100) {
                                    insulinUnitsDigits = candidate
                                    errorText = null
                                } else if (insulinUnitsDigits.isEmpty() && d != "0") {
                                    insulinUnitsDigits = d
                                    errorText = null
                                }
                            },
                            onBackspace = {
                                if (insulinUnitsDigits.isNotEmpty()) {
                                    insulinUnitsDigits = insulinUnitsDigits.dropLast(1)
                                }
                            },
                            onClear = { insulinUnitsDigits = "" }
                        )
                    }
                } else {
                    PickerDropdownButton(
                        labelTe = "మోతాదు",
                        labelEn = "Dose",
                        valueTe = selectedDose,
                        valueSub = if (selectedDose.isBlank()) "Tap to pick mg dose" else "",
                        accentColor = colors.primary,
                        accentTint = colors.tint,
                        testTag = "medicine_dose_dropdown_button",
                        onClick = { showDosePicker = true }
                    )
                }

                // 2. WHEN (6 Telugu/English meal timings)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ఎప్పుడు వేసుకోవాలి / When to take",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkPrimary
                    )
                    MedicineCatalog.WHEN_OPTIONS.forEach { option ->
                        val isSelected = selectedWhen == option
                        Surface(
                            onClick = {
                                selectedWhen = option
                                timeLabel = option.defaultTime
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) colors.tint else SoftCreamSurface,
                            border = BorderStroke(2.dp, if (isSelected) colors.primary else BorderStone)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.labelTe,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = if (isSelected) colors.dark else InkPrimary
                                    )
                                    Text(
                                        text = option.labelEn,
                                        fontFamily = JakartaFont,
                                        fontSize = 13.sp,
                                        color = InkSecondary
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = colors.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. TIME PICKER BIG + Quick Morning/Afternoon/Night slots
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "సమయం / Time",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "ఉదయం" to "ఉదయం 8:00 AM",
                            "మధ్యాహ్నం" to "మధ్యాహ్నం 1:00 PM",
                            "రాత్రి" to "రాత్రి 8:00 PM"
                        ).forEach { (slotLabel, slotVal) ->
                            val isSel = timeLabel.startsWith(slotLabel)
                            Surface(
                                onClick = { timeLabel = slotVal },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("medicine_slot_$slotLabel"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) colors.primary else SoftCreamSurface,
                                border = BorderStroke(1.5.dp, if (isSel) colors.dark else BorderStone)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                                    Text(
                                        text = slotLabel,
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isSel) Color.White else InkPrimary
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, hourOfDay, minute ->
                                    val isPm = hourOfDay >= 12
                                    val h12 = when {
                                        hourOfDay == 0 -> 12
                                        hourOfDay > 12 -> hourOfDay - 12
                                        else -> hourOfDay
                                    }
                                    val periodTe = when {
                                        hourOfDay < 12 -> "ఉదయం"
                                        hourOfDay < 17 -> "మధ్యాహ్నం"
                                        else -> "రాత్రి"
                                    }
                                    timeLabel = String.format(
                                        Locale.US,
                                        "%s %d:%02d %s",
                                        periodTe,
                                        h12,
                                        minute,
                                        if (isPm) "PM" else "AM"
                                    )
                                },
                                8,
                                0,
                                false
                            ).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .testTag("medicine_time_picker_button"),
                        shape = RoundedCornerShape(16.dp),
                        color = SoftCreamSurface,
                        border = BorderStroke(2.dp, colors.primary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "సమయం / Time",
                                tint = colors.primary,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = timeLabel,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "సమయం మార్చడానికి నొక్కండి / Tap to pick time",
                                    fontFamily = JakartaFont,
                                    fontSize = 13.sp,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                // 4. PHOTO OF STRIP OR PEN (zero-permission Photo Picker)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_medicine_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, colors.primary, RoundedCornerShape(14.dp))
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .testTag("medicine_photo_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, colors.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddAPhoto,
                            contentDescription = "ఫోటో",
                            tint = colors.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (previewBitmap == null) {
                                "ఫోటో (స్ట్రిప్ / పెన్)\nPhoto of strip or pen"
                            } else {
                                "ఫోటో మార్చు\nChange Photo"
                            },
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            color = colors.dark,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EmergencyCrimson
                    )
                }

                // SAVE BUTTON
                Button(
                    onClick = {
                        val opt = selectedOption ?: return@Button
                        val finalName = if (opt.isOther) {
                            customOtherName.trim()
                        } else {
                            opt.displayKey
                        }
                        if (opt.isOther && finalName.isBlank()) {
                            errorText = "దయచేసి మందు పేరు నమోదు చేయండి / Please enter the medicine name"
                            return@Button
                        }
                        val finalDose = if (category == MedicineCategory.INSULIN) {
                            val units = insulinUnitsDigits.toIntOrNull()
                            if (units == null || units !in 1..100) {
                                errorText = "దయచేసి 1 నుండి 100 మధ్య యూనిట్లు నమోదు చేయండి / Enter 1–100 Units"
                                return@Button
                            }
                            "$units Units"
                        } else {
                            if (selectedDose.isBlank()) {
                                errorText = "దయచేసి మోతాదు ఎంచుకోండి / Please select a dose"
                                return@Button
                            }
                            selectedDose
                        }
                        onSave(
                            finalName,
                            timeLabel,
                            photoPath,
                            finalDose,
                            selectedWhen?.combined.orEmpty(),
                            opt.brands
                        )
                        // Reset form cleanly after saving
                        selectedOption = null
                        customOtherName = ""
                        selectedDose = ""
                        insulinUnitsDigits = ""
                        selectedWhen = null
                        photoPath = null
                        errorText = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 74.dp)
                        .testTag("medicine_save_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = "భద్రపరచు", modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "భద్రపరచు / Save Medicine",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp
                    )
                }
            }
        }
    }

    if (showMedicinePicker) {
        SearchableMedicineDropdownDialog(
            category = category,
            selectedOption = selectedOption,
            onSelect = { opt ->
                selectedOption = opt
                if (!opt.isOther) customOtherName = ""
                errorText = null
            },
            onDismiss = { showMedicinePicker = false }
        )
    }

    if (showDosePicker) {
        DoseDropdownDialog(
            selectedDose = selectedDose,
            accentColor = colors.primary,
            accentDark = colors.dark,
            accentTint = colors.tint,
            onSelect = { d ->
                selectedDose = d
                errorText = null
            },
            onDismiss = { showDosePicker = false }
        )
    }
}

@Composable
private fun MedicineCard(
    medicine: MedicineEntity,
    isTakenToday: Boolean,
    onToggleTaken: () -> Unit,
    onUpdateTabletsLeft: (Int) -> Unit,
    onOrderRefill: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val category = MedicineCategory.fromCode(medicine.category)
    val catColors = categoryColors(category)
    val bitmap = remember(medicine.photoPath) { PhotoStorage.loadBitmap(medicine.photoPath) }
    val statusBg = if (isTakenToday) MedGreenTint else SugarRedTint
    val statusColor = if (isTakenToday) MedGreenDark else SugarRed

    val parts = medicine.name.split(" / ", limit = 2)
    val displayTe = parts.firstOrNull().orEmpty()
    val displayEn = if (parts.size > 1) parts[1] else ""

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medicine_card_${medicine.id}"),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(2.5.dp, catColors.primary),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Category Badge (Red = Sugar, Blue = BP, Purple = Insulin)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = catColors.primary,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${category.labelTe} / ${category.labelEn}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (medicine.dose.isNotBlank()) {
                    Surface(
                        color = catColors.tint,
                        border = BorderStroke(1.5.dp, catColors.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = medicine.dose,
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = catColors.dark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_medicine_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, catColors.primary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_meds_icon_1797827056334),
                        contentDescription = stringResource(R.string.cd_medicine_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, catColors.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTe,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 29.sp,
                        color = InkPrimary
                    )
                    if (displayEn.isNotBlank() || medicine.brandHint.isNotBlank()) {
                        Text(
                            text = if (medicine.brandHint.isNotBlank()) {
                                "$displayEn (${medicine.brandHint})"
                            } else {
                                displayEn
                            },
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = InkSecondary
                        )
                    }
                    if (medicine.whenToTake.isNotBlank()) {
                        Text(
                            text = medicine.whenToTake,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.5.sp,
                            color = catColors.dark
                        )
                    }
                    Text(
                        text = "⏰ ${medicine.timeLabel}",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.5.sp,
                        color = InkSecondary
                    )
                }
            }

            val isMissedNow = !isTakenToday && com.example.utils.MedicineReminderUtils.isMedicineMissedToday(
                medicine = medicine,
                todayKey = HealthSafetyUtils.todayDateKey()
            )
            Surface(
                color = when {
                    isTakenToday -> statusBg
                    isMissedNow -> SugarRedTint
                    else -> statusBg
                },
                border = if (isMissedNow) BorderStroke(1.5.dp, SugarRed) else null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        isTakenToday -> "✓ ఈరోజు వేసుకున్నాను / Taken Today"
                        isMissedNow -> "⚠️ సమయం దాటింది — వేసుకోలేదు! / Missed"
                        else -> "✕ వేసుకోలేదు / Not Taken Today"
                    },
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = if (isMissedNow) com.example.ui.theme.EmergencyDarkRed else statusColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            // Pharmacy Refill Counter (tablets left) + Order Refill button
            val isLowStock = medicine.tabletsLeft <= 5
            Surface(
                color = if (isLowStock) com.example.ui.theme.CautionAmberTint else SoftCreamSurface,
                border = BorderStroke(1.5.dp, if (isLowStock) com.example.ui.theme.CautionAmber else BorderStone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ఎన్ని మాత్రలు మిగిలాయి? / Tablets left",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = InkPrimary
                            )
                            if (isLowStock) {
                                Text(
                                    text = "💊 మందు అయిపోతోంది / Refill soon",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = com.example.ui.theme.CautionAmber
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = { if (medicine.tabletsLeft > 0) onUpdateTabletsLeft(medicine.tabletsLeft - 1) },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, BorderStone),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("-", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = InkPrimary)
                                }
                            }
                            Text(
                                text = "${medicine.tabletsLeft}",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = if (isLowStock) com.example.ui.theme.CautionAmber else InkPrimary
                            )
                            Surface(
                                onClick = { onUpdateTabletsLeft(medicine.tabletsLeft + 1) },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.5.dp, BorderStone),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = InkPrimary)
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onOrderRefill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("medicine_refill_button_${medicine.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (isLowStock) com.example.ui.theme.CautionAmber else MedGreen)
                    ) {
                        Text(
                            text = "🏪 రీఫిల్ ఆర్డర్ / Order Refill",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isLowStock) com.example.ui.theme.CautionAmber else MedGreenDark
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onToggleTaken,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("medicine_taken_button_${medicine.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTakenToday) SoftCreamSurface else MedGreen,
                        contentColor = if (isTakenToday) InkPrimary else Color.White
                    ),
                    border = if (isTakenToday) BorderStroke(2.dp, MedGreen) else null
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTakenToday) "మళ్లీ మార్చు / Undo" else "వేసుకున్నాను / Taken",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                Surface(
                    onClick = onDeleteClick,
                    shape = RoundedCornerShape(16.dp),
                    color = SugarRedTint,
                    border = BorderStroke(1.5.dp, SugarRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .heightIn(min = 68.dp)
                        .testTag("medicine_delete_button_${medicine.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = SugarRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "తీసివేయి",
                            fontFamily = NotoTeluguFont,
                            fontSize = 13.sp,
                            color = SugarRed
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.sahayam

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Sick
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.SahayamOverlay
import com.example.data.BpLogEntity
import com.example.data.MedicineEntity
import com.example.data.SahayamUserProfile
import com.example.data.SugarLogEntity
import com.example.data.SugarMealType
import com.example.data.WaterReminderStore
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DAILY_HEALTH_TIPS = listOf(
    "ప్రతి రోజు ఉదయం 20 నిమిషాలు నడవండి — షుగర్ మరియు బీపీ రెండూ కంట్రోల్‌లో ఉంటాయి." to
        "Walk 20 minutes every morning to keep Sugar and BP steady.",
    "భోజనంలో ఉప్పు తక్కువగా, ఆకుకూరలు ఎక్కువగా తీసుకోండి." to
        "Reduce salt and add fresh leafy greens to daily meals.",
    "మందులు ప్రతిరోజూ ఒకే సమయానికి వేసుకోవడం చాలా ముఖ్యం." to
        "Take your Sugar & BP medicines at the same time every day."
)

/**
 * Screen 2 — Corporate Premium Sahayam Home Dashboard.
 * Strict Emerald Green palette (#0B4F4A, #0F766E, #E6F4F1, #FFFFFF).
 */
@Composable
fun SahayamHomeScreen(
    user: SahayamUserProfile,
    profilePhotoPath: String?,
    emergencyNumber: String,
    sugarLogs: List<SugarLogEntity>,
    bpLogs: List<BpLogEntity>,
    medicines: List<MedicineEntity>,
    onSelectTab: (SahayamTab) -> Unit,
    onOpenOverlay: (SahayamOverlay) -> Unit
) {
    val context = LocalContext.current
    val speakTe = rememberLocalizedSpeaker(AppLanguage.TE)
    var showReminderDialog by remember { mutableStateOf(false) }
    var waterGlasses by remember { mutableIntStateOf(WaterReminderStore.getTodayGlasses(context)) }
    val waterGoal = WaterReminderStore.DAILY_GOAL

    val latestSugar = sugarLogs.firstOrNull()
    val sugarValue = latestSugar?.value ?: 128
    val sugarMealLabel = latestSugar?.let { SugarMealType.fromCode(it.mealType).labelEn } ?: "Fasting"
    val sugarHigh = sugarValue >= 200 || sugarValue <= 70
    val sugarStatus = when {
        sugarValue >= 200 -> "High"
        sugarValue <= 70 -> "Low"
        else -> "Normal"
    }

    val latestBp = bpLogs.firstOrNull()
    val sysVal = latestBp?.systolic ?: 128
    val diaVal = latestBp?.diastolic ?: 82
    val bpTimeLabel = remember(latestBp) {
        if (latestBp != null) SimpleDateFormat("dd MMM", Locale.ENGLISH).format(Date(latestBp.timestamp))
        else "Today"
    }
    val bpHigh = sysVal >= 160 || diaVal >= 100
    val bpStatus = if (bpHigh) "High" else "Normal"

    val todayKey = HealthSafetyUtils.todayDateKey()
    val takenCount = medicines.count { it.lastTakenDate == todayKey }
    val pendingMeds = medicines.filter { it.lastTakenDate != todayKey }

    val weekSugar = remember(sugarLogs) {
        val last7 = sugarLogs.take(7).reversed()
        if (last7.isEmpty()) listOf(118f, 136f, 124f, 142f, 121f, 132f, 128f)
        else last7.map { it.value.toFloat() }
    }
    val weekLabels = remember(sugarLogs) {
        val fmt = SimpleDateFormat("EEE", Locale.ENGLISH)
        val last7 = sugarLogs.take(7).reversed()
        if (last7.isEmpty()) listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        else last7.map { fmt.format(Date(it.timestamp)) }
    }

    val dailyTip = remember {
        DAILY_HEALTH_TIPS[(System.currentTimeMillis() / 86_400_000L).toInt() % DAILY_HEALTH_TIPS.size]
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("sahayam_home_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Bar: Logo | Bell | Profile Photo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SahayamEmLogo(size = 44.dp)
                Column {
                    Text(
                        text = "సహాయం",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = EmPalette.Deep,
                        lineHeight = 22.sp
                    )
                    Text(
                        text = "Sugar & BP Care",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = EmPalette.Muted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = {
                        showReminderDialog = true
                        if (pendingMeds.isNotEmpty()) {
                            speakTe("టాబ్లెట్ వేసుకునే టైమ్ అయింది.", "It is time to take your tablet.", 1)
                        }
                    },
                    shape = CircleShape,
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_bell_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Reminders",
                            tint = EmPalette.Deep,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                ProfileAvatar(
                    photoPath = profilePhotoPath,
                    size = 48.dp,
                    borderColor = EmPalette.Primary,
                    borderWidth = 2.dp,
                    contentDescription = user.name,
                    onClick = { onSelectTab(SahayamTab.PROFILE) },
                    modifier = Modifier.testTag("home_profile_avatar")
                )
            }
        }

        // 2. Greeting
        Column {
            Text(
                text = "నమస్కారం, ${user.name} గారు",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                color = EmPalette.Ink
            )
            Text(
                text = "Namaskaram, ${user.name} garu",
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                color = EmPalette.Muted
            )
        }

        // 3. Premium Emerald Green Summary Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = EmPalette.Deep,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(EmPalette.Deep, EmPalette.Primary)))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmPalette.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "ఈరోజు ఆరోగ్య స్థితి • Today",
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = EmPalette.Mint,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (!sugarHigh && !bpHigh) "అన్నీ నార్మల్‌గా ఉన్నాయి" else "వైద్యుని సలహా తీసుకోండి",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = EmPalette.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "మందులు: $takenCount/${medicines.size} • నీళ్లు: $waterGlasses/$waterGoal",
                            fontFamily = NotoTeluguFont,
                            fontSize = 14.sp,
                            color = EmPalette.Mint
                        )
                    }
                    Surface(
                        onClick = {
                            val msg = "నమస్కారం ${user.name} గారు. మీ షుగర్ $sugarValue, బీపీ $sysVal బై $diaVal గా ఉంది. ఈరోజు ${medicines.size} మందులలో $takenCount వేసుకున్నారు."
                            speakTe(msg, "Your sugar is $sugarValue and BP is $sysVal over $diaVal.", 1)
                        },
                        shape = CircleShape,
                        color = EmPalette.White,
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("home_voice_summary_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Read summary",
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Two Big Reading Cards: Sugar & BP
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EmeraldCard(
                onClick = { onSelectTab(SahayamTab.ADD) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_sugar_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = EmPalette.Mint, modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.WaterDrop, null, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
                            }
                        }
                        EmeraldStatusPill(label = sugarStatus, isWarning = sugarHigh)
                    }
                    BilingualLabel(te = "షుగర్", en = "Sugar • $sugarMealLabel", teSize = 15.sp, enSize = 11.5.sp)
                    Text(
                        text = "$sugarValue",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        color = if (sugarHigh) EmPalette.AlertRed else EmPalette.Deep
                    )
                    Text(
                        text = "mg/dL",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = EmPalette.Muted
                    )
                }
            }

            EmeraldCard(
                onClick = { onSelectTab(SahayamTab.ADD) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_bp_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = EmPalette.Mint, modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Favorite, null, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
                            }
                        }
                        EmeraldStatusPill(label = bpStatus, isWarning = bpHigh)
                    }
                    BilingualLabel(te = "బీపీ", en = "BP • $bpTimeLabel", teSize = 15.sp, enSize = 11.5.sp)
                    Text(
                        text = "$sysVal/$diaVal",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = if (bpHigh) EmPalette.AlertRed else EmPalette.Deep
                    )
                    Text(
                        text = "mmHg",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = EmPalette.Muted
                    )
                }
            }
        }

        // 5. Compact Week Graph
        EmeraldCard(
            onClick = { onSelectTab(SahayamTab.REPORTS) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualLabel(
                        te = "ఈ వారం షుగర్ గ్రాఫ్",
                        en = "7-Day Sugar Trend",
                        teSize = 17.sp,
                        enSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Reports",
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EmPalette.Primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EmPalette.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                EmeraldTrendChart(
                    primaryValues = weekSugar,
                    labels = weekLabels,
                    height = 120.dp
                )
            }
        }

        // 6. Four Quick Action Buttons: Add Reading | Medicine | Reports | Doctor
        BilingualLabel(te = "త్వరిత సేవలు", en = "Quick Actions", teSize = 19.sp, enSize = 12.5.sp)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionTile(
                    icon = Icons.Rounded.AddCircleOutline,
                    te = "రీడింగ్ చేర్చు",
                    en = "Add Reading",
                    onClick = { onSelectTab(SahayamTab.ADD) },
                    modifier = Modifier.weight(1f).testTag("home_action_add")
                )
                QuickActionTile(
                    icon = Icons.Rounded.Medication,
                    te = "మందులు",
                    en = "Medicine",
                    onClick = { onSelectTab(SahayamTab.MEDICINE) },
                    modifier = Modifier.weight(1f).testTag("home_action_medicine")
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionTile(
                    icon = Icons.Rounded.Assessment,
                    te = "రిపోర్ట్స్",
                    en = "Reports",
                    onClick = { onSelectTab(SahayamTab.REPORTS) },
                    modifier = Modifier.weight(1f).testTag("home_action_reports")
                )
                QuickActionTile(
                    icon = Icons.Rounded.MedicalServices,
                    te = "డాక్టర్",
                    en = "Doctor",
                    onClick = { onOpenOverlay(SahayamOverlay.DOCTOR) },
                    modifier = Modifier.weight(1f).testTag("home_action_doctor")
                )
            }
        }

        // 7. Daily Water Intake Tracker Card (with Telugu Voice Praise)
        EmeraldCard(modifier = Modifier.fillMaxWidth().testTag("home_water_card")) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BilingualLabel(te = "నీళ్ల ట్రాకర్", en = "Daily Water Intake", teSize = 17.sp, enSize = 12.sp)
                    EmeraldStatusPill(label = "$waterGlasses / $waterGoal glasses")
                }
                LinearProgressIndicator(
                    progress = { (waterGlasses.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f) },
                    color = EmPalette.Primary,
                    trackColor = EmPalette.Mint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { waterGlasses = WaterReminderStore.setTodayGlasses(context, waterGlasses - 1) },
                        shape = CircleShape,
                        color = EmPalette.Mint,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Remove, "Remove glass", tint = EmPalette.Deep)
                        }
                    }
                    Button(
                        onClick = {
                            val updated = WaterReminderStore.setTodayGlasses(context, waterGlasses + 1)
                            waterGlasses = updated
                            val msg = if (updated >= waterGoal) {
                                "చాలా బాగుంది ${user.name} గారు! ఈరోజు $waterGoal గ్లాసుల నీళ్లు పూర్తి చేశారు."
                            } else {
                                "మంచిది ${user.name} గారు! ఈరోజు $updated గ్లాసుల నీళ్లు త్రాగారు."
                            }
                            speakTe(msg, "Great! You drank $updated glasses of water.", 1)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Primary),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = EmPalette.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+1 గ్లాసు / Add Glass", fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // 8. Daily Health Tip Card (Light Mint)
        EmeraldCard(
            backgroundColor = EmPalette.Mint,
            borderColor = EmPalette.Primary.copy(alpha = 0.2f),
            elevation = 0.dp,
            onClick = { speakTe(dailyTip.first, dailyTip.second, 1) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = CircleShape, color = EmPalette.Primary, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Lightbulb, null, tint = EmPalette.White, modifier = Modifier.size(22.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ఈరోజు ఆరోగ్య చిట్కా • Health Tip",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = EmPalette.Deep
                    )
                    Text(
                        text = dailyTip.first,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp,
                        lineHeight = 22.sp,
                        color = EmPalette.Ink
                    )
                    Text(
                        text = dailyTip.second,
                        fontFamily = JakartaFont,
                        fontSize = 12.5.sp,
                        color = EmPalette.Muted
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = EmPalette.Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 9. More Daily Care Features (all existing real tools restored & unified in Emerald!)
        BilingualLabel(te = "రోజువారీ ఆరోగ్య సేవలు", en = "More Care Tools", teSize = 19.sp, enSize = 12.5.sp)
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                CareRow(Icons.AutoMirrored.Rounded.DirectionsWalk, "నడక & రన్నింగ్", "Walking & Running Tracker") { onOpenOverlay(SahayamOverlay.WALKING) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Restaurant, "ఇది తినొచ్చా?", "Food Guide (40+ Foods)") { onOpenOverlay(SahayamOverlay.FOOD) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Science, "టెస్టులు", "HbA1c, Lipid & Kidney Tests") { onOpenOverlay(SahayamOverlay.TESTS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Sick, "నాకు బాగోలేదు", "Symptom Checker") { onOpenOverlay(SahayamOverlay.SYMPTOMS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.MedicalServices, "ప్రథమ చికిత్స", "First Aid Guide") { onOpenOverlay(SahayamOverlay.FIRST_AID) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.LocalHospital, "ఆసుపత్రి & స్టోర్", "Nearest Clinics & Pharmacy") { onOpenOverlay(SahayamOverlay.CLINICS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Groups, "కుటుంబం షేర్ కోడ్", "Family Code & Summary") { onOpenOverlay(SahayamOverlay.FAMILY) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Badge, "అత్యవసర కార్డు", "Emergency Health Card") { onOpenOverlay(SahayamOverlay.EMERGENCY_CARD) }
            }
        }

        // 10. Big 1-Tap Emergency Ambulance Call Button
        Button(
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$emergencyNumber")))
                }
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("home_sos_button")
        ) {
            Icon(Icons.Rounded.Call, null, tint = EmPalette.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            BilingualLabel(
                te = "అత్యవసరం $emergencyNumber కి కాల్ చేయండి",
                en = "Emergency Call $emergencyNumber",
                teSize = 16.sp,
                enSize = 11.5.sp,
                teColor = EmPalette.White,
                enColor = EmPalette.AlertTint,
                horizontalAlignment = Alignment.CenterHorizontally
            )
        }

        // Breathing room above persistent Bottom Nav + elevated center + button
        Spacer(modifier = Modifier.height(104.dp))
    }

    if (showReminderDialog) {
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            containerColor = EmPalette.White,
            title = {
                BilingualLabel(te = "మందుల రిమైండర్", en = "Medicine Reminders", teSize = 20.sp, enSize = 13.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pendingMeds.isEmpty()) {
                        Text(
                            text = "ఈరోజు అన్ని మందులు వేసుకున్నారు! / All medicines taken today.",
                            fontFamily = NotoTeluguFont,
                            fontSize = 15.sp,
                            color = EmPalette.Deep
                        )
                    } else {
                        pendingMeds.forEach { med ->
                            Text(
                                text = "• ${med.name} ${med.dose} — ${med.timeLabel}",
                                fontFamily = JakartaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = EmPalette.Ink
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showReminderDialog = false
                        onSelectTab(SahayamTab.MEDICINE)
                    }
                ) {
                    Text("మందులు చూడండి / View", color = EmPalette.Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReminderDialog = false }) {
                    Text("OK", color = EmPalette.Muted)
                }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    te: String,
    en: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EmeraldCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        modifier = modifier.heightIn(min = 82.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmPalette.Mint,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = en, tint = EmPalette.Primary, modifier = Modifier.size(24.dp))
                }
            }
            BilingualLabel(te = te, en = en, teSize = 16.sp, enSize = 11.5.sp)
        }
    }
}

@Composable
private fun CareRow(icon: ImageVector, te: String, en: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = EmPalette.Mint, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = EmPalette.Deep, modifier = Modifier.size(20.dp))
                }
            }
            BilingualLabel(te = te, en = en, teSize = 15.5.sp, enSize = 11.5.sp)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = EmPalette.Muted)
    }
}

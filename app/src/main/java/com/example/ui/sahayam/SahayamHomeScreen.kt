package com.example.ui.sahayam

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.CardGiftcard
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
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.HeaderBannerBackground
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.example.utils.locText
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
    val activeLang = LocalSahayamLang.current
    val s = LocalSahayamStrings.current
    val speakActive = rememberLocalizedSpeaker(activeLang)
    var showReminderDialog by remember { mutableStateOf(false) }
    var waterGlasses by remember { mutableIntStateOf(WaterReminderStore.getTodayGlasses(context)) }
    val waterGoal = WaterReminderStore.DAILY_GOAL

    val latestSugar = sugarLogs.firstOrNull()
    val sugarValue = latestSugar?.value ?: 128
    val sugarMealLabel = latestSugar?.let { SugarMealType.fromCode(it.mealType).labelEn } ?: "Fasting"
    val sugarHigh = sugarValue >= 200 || sugarValue <= 70
    val sugarStatus = when {
        sugarValue >= 200 -> s.high
        sugarValue <= 70 -> s.low
        else -> s.normal
    }

    val latestBp = bpLogs.firstOrNull()
    val sysVal = latestBp?.systolic ?: 128
    val diaVal = latestBp?.diastolic ?: 82
    val bpTimeLabel = remember(latestBp) {
        if (latestBp != null) SimpleDateFormat("dd MMM", Locale.ENGLISH).format(Date(latestBp.timestamp))
        else "Today"
    }
    val bpHigh = sysVal >= 160 || diaVal >= 100
    val bpStatus = if (bpHigh) s.high else s.normal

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

    val tipsList = remember(s) { listOf(s.homeTip1, s.homeTip2, s.homeTip3) }
    val dailyTip = remember(tipsList) {
        tipsList[(System.currentTimeMillis() / 86_400_000L).toInt() % tipsList.size]
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("sahayam_home_screen"),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // 1. Top Bar: Logo | Bell | Profile Photo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VelaCareLogo(size = 38.dp, showBorder = true)
                Column {
                    VelaCareWordmark(fontSize = 18.sp, onDark = false)
                    Text(
                        text = "Sugar BP Reminder",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp,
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
                            speakActive(
                                locText(activeLang, "It is time to take your tablet.", "టాబ్లెట్ వేసుకునే టైమ్ అయింది.", "दवा लेने का समय हो गया है।", "மாத்திரை எடுத்துக்கொள்ளும் நேரம் ஆகிவிட்டது.", "ಮಾತ್ರೆ ತೆಗೆದುಕೊಳ್ಳುವ ಸಮಯವಾಗಿದೆ."),
                                "It is time to take your tablet.",
                                1
                            )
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
                    Surface(
                        shape = CircleShape,
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_bell_reminder_icon_1797933568881),
                            contentDescription = "Reminders",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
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

        // 2. Greeting (e.g. నమస్తే Raju 🙏 / Hello Raju 🙏)
        Text(
            text = "${s.homeGreetingPrefix} ${user.name} 🙏",
            fontFamily = if (activeLang == AppLanguage.TE) NotoTeluguFont else JakartaFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = EmPalette.Ink
        )

        // 3. Deep Green Summary Card with real photo banner
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmPalette.Deep,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            HeaderBannerBackground(
                bannerRes = R.drawable.img_banner_home_1797987377264,
                cornerShape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmPalette.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = s.homeTodayStatus,
                                fontFamily = NotoTeluguFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                color = EmPalette.Mint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (activeLang == AppLanguage.TE) {
                                if (!sugarHigh && !bpHigh) "అన్నీ సాధారణంగా ఉన్నాయి ✅" else "డాక్టర్‌ను సంప్రదించండి ⚠️"
                            } else {
                                if (!sugarHigh && !bpHigh) "Everything looks normal ✅" else s.homeConsultDoctor
                            },
                            fontFamily = if (activeLang == AppLanguage.TE) NotoTeluguFont else JakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            color = EmPalette.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${s.homeMedsLabel}: $takenCount/${medicines.size}  •  ${s.homeWaterLabel}: $waterGlasses/$waterGoal",
                            fontFamily = NotoTeluguFont,
                            fontSize = 12.sp,
                            color = EmPalette.Mint
                        )
                    }
                    Surface(
                        onClick = {
                            val msg = locText(
                                activeLang,
                                en = "Hello ${user.name}. Your sugar is $sugarValue and BP is $sysVal over $diaVal.",
                                te = "నమస్కారం ${user.name}. మీ షుగర్ $sugarValue, బీపీ $sysVal బై $diaVal గా ఉంది.",
                                hi = "नमस्ते ${user.name}. आपका शुगर $sugarValue और बीपी $sysVal बाय $diaVal है।",
                                ta = "வணக்கம் ${user.name}. உங்கள் சர்க்கரை அளவு $sugarValue, ரத்த அழுத்தம் $sysVal/${diaVal}.",
                                kn = "ನಮಸ್ಕಾರ ${user.name}. ನಿಮ್ಮ ಶುಗರ್ $sugarValue, ಬಿಪಿ $sysVal ಬೈ $diaVal ಇದೆ."
                            )
                            speakActive(msg, "Hello ${user.name}. Your sugar is $sugarValue and BP is $sysVal over $diaVal.", 1)
                        },
                        shape = CircleShape,
                        color = EmPalette.White,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_voice_summary_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Read summary",
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Two Reading Cards: Sugar & BP
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EmeraldMintInfoCard(
                onClick = { onSelectTab(SahayamTab.ADD) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_sugar_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sugar_icon_1797827055743),
                                contentDescription = "Sugar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        EmeraldStatusPill(label = sugarStatus, isWarning = sugarHigh)
                    }
                    Text(
                        text = s.homeSugar,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = EmPalette.Deep
                    )
                    Text(
                        text = "$sugarValue",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = if (sugarHigh) EmPalette.AlertRed else EmPalette.Ink
                    )
                    Text(
                        text = "mg/dL",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = EmPalette.Muted
                    )
                }
            }

            EmeraldCreamInfoCard(
                onClick = { onSelectTab(SahayamTab.ADD) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_bp_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_bp_icon_1797827056471),
                                contentDescription = "BP",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        EmeraldStatusPill(label = bpStatus, isWarning = bpHigh)
                    }
                    Text(
                        text = s.homeBp,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = EmPalette.Deep
                    )
                    Text(
                        text = "$sysVal/$diaVal",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = if (bpHigh) EmPalette.AlertRed else EmPalette.Ink
                    )
                    Text(
                        text = "mmHg",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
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
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activeLang == AppLanguage.TE) "📈 7 రోజుల షుగర్ ట్రెండ్" else "📈 7-Day Sugar Trend",
                        fontFamily = if (activeLang == AppLanguage.TE) NotoTeluguFont else JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = EmPalette.Deep
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = s.homeReportsLink,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = EmPalette.Primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EmPalette.Primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                EmeraldTrendChart(
                    primaryValues = weekSugar,
                    labels = weekLabels,
                    height = 100.dp
                )
            }
        }

        // 6. Four Quick Action Buttons
        Text(
            text = s.homeQuickActions,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp,
            color = EmPalette.Deep
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionTile(
                    icon = Icons.Rounded.AddCircleOutline,
                    imageRes = R.drawable.img_sugar_icon_1797827055743,
                    title = s.homeAddReading,
                    onClick = { onSelectTab(SahayamTab.ADD) },
                    modifier = Modifier.weight(1f).testTag("home_action_add")
                )
                QuickActionTile(
                    icon = Icons.Rounded.Medication,
                    imageRes = R.drawable.img_meds_icon_1797827056334,
                    title = s.homeMedicine,
                    onClick = { onSelectTab(SahayamTab.MEDICINE) },
                    modifier = Modifier.weight(1f).testTag("home_action_medicine")
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionTile(
                    icon = Icons.Rounded.Assessment,
                    imageRes = R.drawable.img_graph_icon_1797827056585,
                    title = s.homeReports,
                    onClick = { onSelectTab(SahayamTab.REPORTS) },
                    modifier = Modifier.weight(1f).testTag("home_action_reports")
                )
                QuickActionTile(
                    icon = Icons.Rounded.MedicalServices,
                    imageRes = R.drawable.img_doctor_consult_icon_1797933518463,
                    title = s.homeDoctor,
                    onClick = { onOpenOverlay(SahayamOverlay.DOCTOR) },
                    modifier = Modifier.weight(1f).testTag("home_action_doctor")
                )
            }
        }

        // 7. Daily Water Intake Tracker Card
        EmeraldCard(modifier = Modifier.fillMaxWidth().testTag("home_water_card")) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmPalette.Mint,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_water_glass_icon_1797933567323),
                                contentDescription = s.homeWaterTracker,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = s.homeWaterTracker,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = EmPalette.Deep
                        )
                    }
                    EmeraldStatusPill(label = "$waterGlasses / $waterGoal ${s.homeGlasses}")
                }
                LinearProgressIndicator(
                    progress = { (waterGlasses.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f) },
                    color = EmPalette.Primary,
                    trackColor = EmPalette.Mint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { waterGlasses = WaterReminderStore.setTodayGlasses(context, waterGlasses - 1) },
                        shape = CircleShape,
                        color = EmPalette.Mint,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Remove, "Remove glass", tint = EmPalette.Deep, modifier = Modifier.size(20.dp))
                        }
                    }
                    Button(
                        onClick = {
                            val updated = WaterReminderStore.setTodayGlasses(context, waterGlasses + 1)
                            waterGlasses = updated
                            speakActive(
                                locText(
                                    activeLang,
                                    en = "Great! You drank $updated glasses of water today.",
                                    te = "మంచిది! ఈరోజు $updated గ్లాసుల నీళ్లు త్రాగారు.",
                                    hi = "बढ़िया! आज आपने $updated गिलास पानी पिया।",
                                    ta = "நன்று! இன்று $updated டம்ளர் தண்ணீர் குடித்தீர்கள்.",
                                    kn = "ಉತ್ತಮ! ಇಂದು ನೀವು $updated ಗ್ಲಾಸ್ ನೀರು ಕುಡಿದಿದ್ದೀರಿ."
                                ),
                                "Great! You drank $updated glasses of water today.",
                                1
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text(s.homeAddGlass, fontFamily = NotoTeluguFont, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = EmPalette.White)
                    }
                }
            }
        }

        // 8. Daily Health Tip Card (Peach #FFE8D1)
        EmeraldPeachInfoCard(
            onClick = { speakActive(dailyTip, dailyTip, 1) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = EmPalette.IconYellow,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier.size(36.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_health_tip_bulb_icon_1797933565902),
                        contentDescription = s.homeHealthTipTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = s.homeHealthTipTitle,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = EmPalette.Deep
                    )
                    Text(
                        text = dailyTip,
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = EmPalette.Ink
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = EmPalette.Primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // 9. More Daily Care Features
        Text(
            text = s.homeMoreTools,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp,
            color = EmPalette.Deep
        )
        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 2.dp)) {
                CareRow(Icons.AutoMirrored.Rounded.DirectionsWalk, s.homeToolWalking, imageRes = R.drawable.img_walking_shoes_icon_1797933515972) { onOpenOverlay(SahayamOverlay.WALKING) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Restaurant, s.homeToolFood, imageRes = R.drawable.img_nutrition_bowl_icon_1797933541062) { onOpenOverlay(SahayamOverlay.FOOD) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Science, s.homeToolTests, imageRes = R.drawable.img_diagnostic_lab_1797932969099) { onOpenOverlay(SahayamOverlay.TESTS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Sick, s.homeToolSymptoms, imageRes = R.drawable.img_symptom_check_icon_1797933518201) { onOpenOverlay(SahayamOverlay.SYMPTOMS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.MedicalServices, s.homeToolFirstAid, imageRes = R.drawable.img_firstaid_mother_1797913272212) { onOpenOverlay(SahayamOverlay.FIRST_AID) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.LocalHospital, s.homeToolClinics, imageRes = R.drawable.img_hospital_building_1797913271419) { onOpenOverlay(SahayamOverlay.CLINICS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Groups, s.homeToolFamily, imageRes = R.drawable.img_family_group_icon_1797933515877) { onOpenOverlay(SahayamOverlay.FAMILY) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.CardGiftcard, s.homeToolReferral, imageRes = R.drawable.img_referral_gift_icon_1797933518467) { onOpenOverlay(SahayamOverlay.REFERRAL) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.WorkspacePremium, s.homeToolUpgrade, imageRes = R.drawable.img_premium_crown_icon_1797933539328) { onOpenOverlay(SahayamOverlay.FAMILY_PLUS) }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = EmPalette.Border)
                CareRow(Icons.Rounded.Badge, s.homeToolEmergencyCard, imageRes = R.drawable.img_health_shield_1797913273586) { onOpenOverlay(SahayamOverlay.EMERGENCY_CARD) }
            }
        }

        // 9b. Partner Self Registration CTA
        Surface(
            onClick = { onOpenOverlay(SahayamOverlay.PARTNER_HUB) },
            shape = RoundedCornerShape(14.dp),
            color = EmPalette.Deep,
            border = BorderStroke(1.5.dp, EmPalette.Orange),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("home_partner_join_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmPalette.Orange,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MedicalServices,
                                contentDescription = null,
                                tint = EmPalette.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = com.example.ui.partner.partnerCtaTitle(activeLang),
                            style = com.example.ui.partner.partnerTextStyle(
                                lang = activeLang,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmPalette.White,
                                lineHeight = 20.sp
                            )
                        )
                        Text(
                            text = com.example.ui.partner.partnerCtaSubtitle(activeLang),
                            style = com.example.ui.partner.partnerTextStyle(
                                lang = activeLang,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = EmPalette.MintBg,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = EmPalette.White
                )
            }
        }

        // 10. 1-Tap Emergency Ambulance Call Button
        Button(
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$emergencyNumber")))
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.AlertRed),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("home_sos_button")
        ) {
            Surface(
                shape = CircleShape,
                color = EmPalette.White,
                modifier = Modifier.size(28.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_emergency_ambulance_1797932589315),
                    contentDescription = "Emergency",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${s.homeEmergencyCall} $emergencyNumber",
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = EmPalette.White
            )
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
    }

    if (showReminderDialog) {
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            containerColor = EmPalette.White,
            title = {
                Text(
                    text = s.homeRemindersTitle,
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = EmPalette.Deep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pendingMeds.isEmpty()) {
                        Text(
                            text = s.homeAllMedsTaken,
                            fontFamily = NotoTeluguFont,
                            fontSize = 15.sp,
                            color = EmPalette.Deep
                        )
                    } else {
                        pendingMeds.forEach { med ->
                            Text(
                                text = "💊 ${med.name} ${med.dose} — ${med.timeLabel}",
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
                    Text(s.view, color = EmPalette.Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReminderDialog = false }) {
                    Text(s.ok, color = EmPalette.Muted)
                }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageRes: Int? = null
) {
    EmeraldCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = modifier.heightIn(min = 58.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmPalette.IconCircle,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.size(36.dp)
            ) {
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = title, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Text(
                text = title,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = EmPalette.Deep,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun CareRow(
    icon: ImageVector,
    title: String,
    imageRes: Int? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = CircleShape,
                color = EmPalette.IconCircle,
                border = BorderStroke(1.dp, EmPalette.Border),
                modifier = Modifier.size(34.dp)
            ) {
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = EmPalette.Primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                text = title,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = EmPalette.Deep
            )
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = EmPalette.Muted, modifier = Modifier.size(20.dp))
    }
}

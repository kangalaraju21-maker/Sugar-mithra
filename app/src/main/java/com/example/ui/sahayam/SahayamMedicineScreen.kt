package com.example.ui.sahayam

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.core.content.ContextCompat
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import com.example.notifications.MedicineAlarmScheduler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.HeaderBannerBackground
import com.example.ui.components.PageHeaderIconBadge
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.MedicineCategory
import com.example.data.MedicineEntity
import com.example.ui.components.rememberLocalizedSpeaker
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.HealthSafetyUtils
import com.example.utils.LocalSahayamLang
import com.example.utils.LocalSahayamStrings
import com.example.utils.locText
import java.util.Locale

private val TABLET_CATALOG = listOf(
    "Metformin" to MedicineCategory.SUGAR,
    "Glimepiride" to MedicineCategory.SUGAR,
    "Telma" to MedicineCategory.BP,
    "Amlodipine" to MedicineCategory.BP,
    "Insulin" to MedicineCategory.INSULIN,
    "Gliclazide" to MedicineCategory.SUGAR,
    "Losartan" to MedicineCategory.BP,
    "Sitagliptin" to MedicineCategory.SUGAR,
    "Ecosprin" to MedicineCategory.BP,
    "Atorvastatin" to MedicineCategory.BP,
    "__OTHER__" to MedicineCategory.SUGAR
)

private val TIME_SLOTS = listOf("07:00 AM", "08:00 AM", "01:00 PM", "08:00 PM", "09:00 PM")

/**
 * Screen 4 — Corporate Premium Medicines & Reminders.
 * Pending/Taken filter, Custom tablet & TimePickerDialog, Stock Refill badge, AlarmManager & Telugu voice prompt.
 */
@Composable
fun SahayamMedicineScreen(
    medicines: List<MedicineEntity>,
    onToggleTaken: (MedicineEntity) -> Unit,
    onUpdateTabletsLeft: (MedicineEntity, Int) -> Unit,
    onAddMedicine: (name: String, timeLabel: String, category: MedicineCategory, dose: String, whenToTake: String) -> Unit,
    onDeleteMedicine: (MedicineEntity) -> Unit,
    onRefillOrder: (MedicineEntity) -> Unit = {}
) {
    val context = LocalContext.current
    val s = LocalSahayamStrings.current
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    val speak = rememberLocalizedSpeaker(lang)
    var showAddDialog by remember { mutableStateOf(false) }
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=Pending, 2=Taken
    var pendingTestAfterPermission by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    fun checkNotifGranted(): Boolean {
        val runtimeOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return runtimeOk && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    var hasNotifPermission by remember { mutableStateOf(checkNotifGranted()) }
    var hasExactAlarmPermission by remember { mutableStateOf(MedicineAlarmScheduler.canScheduleExactAlarms(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = checkNotifGranted()
                hasExactAlarmPermission = MedicineAlarmScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = checkNotifGranted()
        if (pendingTestAfterPermission) {
            pendingTestAfterPermission = false
            val targetMed = medicines.firstOrNull { it.lastTakenDate != HealthSafetyUtils.todayDateKey() } ?: medicines.firstOrNull()
            MedicineAlarmScheduler.triggerTestReminder(context, targetMed)
            Toast.makeText(
                context,
                if (granted) {
                    locText(
                        lang,
                        en = "Test message & voice reminder sent! 🔔",
                        te = "టెస్ట్ మెసేజ్ & వాయిస్ రిమైండర్ పంపబడింది! 🔔",
                        hi = "टेस्ट मैसेज और वॉइस रिमाइंडर भेजा गया! 🔔",
                        ta = "சோதனை செய்தி & குரல் நினைவூட்டல் அனுப்பப்பட்டது! 🔔",
                        kn = "ಟೆಸ್ಟ್ ಮೆಸೇಜ್ & ವಾಯ್ಸ್ ರಿಮೈಂಡರ್ ಕಳುಹಿಸಲಾಗಿದೆ! 🔔"
                    )
                } else {
                    locText(
                        lang,
                        en = "Allow notifications in App Settings to receive message reminders",
                        te = "మెసేజ్ రిమైండర్ కోసం యాప్ సెట్టింగ్స్‌లో నోటిఫికేషన్లు ఆన్ చేయండి",
                        hi = "मैसेज रिमाइंडर के लिए ऐप सेटिंग्स में नोटिफिकेशन चालू करें",
                        ta = "செய்தி நினைவூட்டலுக்கு அறிவிப்புகளை இயக்கவும்",
                        kn = "ಮೆಸೇಜ್ ರಿಮೈಂಡರ್‌ಗಾಗಿ ನೋಟಿಫಿಕೇಶನ್ ಆನ್ ಮಾಡಿ"
                    )
                },
                Toast.LENGTH_SHORT
            ).show()
        } else {
            showAddDialog = true
        }
    }

    fun triggerTestNow() {
        val runtimeDenied = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (runtimeDenied) {
            pendingTestAfterPermission = true
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        val targetMed = medicines.firstOrNull { it.lastTakenDate != HealthSafetyUtils.todayDateKey() } ?: medicines.firstOrNull()
        MedicineAlarmScheduler.triggerTestReminder(context, targetMed)
        Toast.makeText(
            context,
            if (checkNotifGranted()) {
                locText(
                    lang,
                    en = "Test message & voice reminder sent! 🔔",
                    te = "టెస్ట్ మెసేజ్ & వాయిస్ రిమైండర్ పంపబడింది! 🔔",
                    hi = "टेस्ट मैसेज और वॉइस रिमाइंडर भेजा गया! 🔔",
                    ta = "சோதனை செய்தி & குரல் நினைவூட்டல் அனுப்பப்பட்டது! 🔔",
                    kn = "ಟೆಸ್ಟ್ ಮೆಸೇಜ್ & ವಾಯ್ಸ್ ರಿಮೈಂಡರ್ ಕಳುಹಿಸಲಾಗಿದೆ! 🔔"
                )
            } else {
                locText(
                    lang,
                    en = "Notifications are blocked — tap Enable to turn them on",
                    te = "నోటిఫికేషన్లు ఆఫ్‌లో ఉన్నాయి — ఆన్ బటన్ నొక్కండి",
                    hi = "नोटिफिकेशन बंद हैं — चालू करने के लिए बटन दबाएँ",
                    ta = "அறிவிப்புகள் முடக்கப்பட்டுள்ளன — இயக்கவும்",
                    kn = "ನೋಟಿಫಿಕೇಶನ್ ಆಫ್ ಆಗಿದೆ — ಆನ್ ಮಾಡಿ"
                )
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    val todayKey = HealthSafetyUtils.todayDateKey()
    val takenCount = medicines.count { it.lastTakenDate == todayKey }
    val filteredMedicines = remember(medicines, filterMode, todayKey) {
        when (filterMode) {
            1 -> medicines.filter { it.lastTakenDate != todayKey }
            2 -> medicines.filter { it.lastTakenDate == todayKey }
            else -> medicines
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("sahayam_medicine_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Single unified Medicines Header Banner Card (merged title, progress & voice reminder)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = EmPalette.Deep,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            HeaderBannerBackground(
                bannerRes = R.drawable.img_banner_medicines_1797987377419,
                cornerShape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PageHeaderIconBadge(
                                iconRes = R.drawable.tablet_logo_png_1797915129421,
                                contentDescription = "Tablet logo",
                                size = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.medsTitle,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = EmPalette.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "💊 $takenCount / ${medicines.size} ${s.medsCompletedOf}",
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    color = EmPalette.Mint,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = {
                                val needsNotifPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                if (needsNotifPermission) {
                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    showAddDialog = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = EmPalette.Orange,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("medicine_add_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = EmPalette.White, modifier = Modifier.size(18.dp))
                                Text(s.add, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = EmPalette.White)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (medicines.isNotEmpty() && takenCount == medicines.size) s.medsProgressAllDone else s.medsProgressKeepGoing,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = EmPalette.Mint,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = {
                                speak(
                                    locText(
                                        lang,
                                        en = "It is time to take your tablet. $takenCount of ${medicines.size} completed.",
                                        te = "టాబ్లెట్ వేసుకునే టైమ్ అయింది. ఈరోజు ${medicines.size} మందులలో $takenCount వేసుకున్నారు.",
                                        hi = "दवा लेने का समय हो गया है। आज ${medicines.size} में से $takenCount ली हैं।",
                                        ta = "மாத்திரை எடுத்துக்கொள்ளும் நேரம். இன்று ${medicines.size} இல் $takenCount எடுத்தீர்கள்.",
                                        kn = "ಮಾತ್ರೆ ತೆಗೆದುಕೊಳ್ಳುವ ಸಮಯ. ಇಂದು ${medicines.size} ರಲ್ಲಿ $takenCount ತೆಗೆದುಕೊಂಡಿದ್ದೀರಿ."
                                    ),
                                    "It is time to take your tablet. $takenCount of ${medicines.size} completed.",
                                    1
                                )
                            },
                            shape = CircleShape,
                            color = EmPalette.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, s.medsTitle, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Compact Reminder Status & One-Tap Test Bar (cream/yellow, not a second dark header)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = EmPalette.CardCream,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = if (hasNotifPermission && hasExactAlarmPermission) EmPalette.Primary else EmPalette.Orange,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when {
                        !hasNotifPermission -> locText(
                            lang,
                            en = "Enable message reminders",
                            te = "మెసేజ్ రిమైండర్లు ఆన్ చేయండి",
                            hi = "मैसेज रिमाइंडर चालू करें",
                            ta = "செய்தி நினைவூட்டலை இயக்கவும்",
                            kn = "ಮೆಸೇಜ್ ರಿಮೈಂಡರ್ ಆನ್ ಮಾಡಿ"
                        )
                        !hasExactAlarmPermission -> locText(
                            lang,
                            en = "Allow exact-time alarm",
                            te = "కరెక్ట్ టైమ్ అలారం ఆన్ చేయండి",
                            hi = "सटीक समय अलार्म चालू करें",
                            ta = "துல்லிய அலாரம் இயக்கவும்",
                            kn = "ನಿಖರ ಸಮಯ ಅಲಾರಂ ಆನ್ ಮಾಡಿ"
                        )
                        else -> locText(
                            lang,
                            en = "Message & Voice alerts ON",
                            te = "మెసేజ్ & వాయిస్ అలర్ట్స్ ఆన్",
                            hi = "मैसेज और वॉइस अलर्ट चालू",
                            ta = "செய்தி & குரல் அலர்ட் ஆன்",
                            kn = "ಮೆಸೇಜ್ & ವಾಯ್ಸ್ ಅಲರ್ಟ್ ಆನ್"
                        )
                    },
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = EmPalette.Ink,
                    modifier = Modifier.weight(1f)
                )

                if (!hasNotifPermission) {
                    Surface(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                pendingTestAfterPermission = false
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = EmPalette.Orange,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                text = locText(lang, en = "Enable", te = "ఆన్", hi = "चालू", ta = "இயக்கு", kn = "ಆನ್"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = EmPalette.White
                            )
                        }
                    }
                } else if (!hasExactAlarmPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Surface(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = EmPalette.Orange,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                text = locText(lang, en = "Exact", te = "ఆన్", hi = "चालू", ta = "இயக்கு", kn = "ಆನ್"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = EmPalette.White
                            )
                        }
                    }
                }

                Surface(
                    onClick = { triggerTestNow() },
                    shape = RoundedCornerShape(10.dp),
                    color = EmPalette.Primary,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("medicine_test_reminder_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = locText(lang, en = "🔔 Test", te = "🔔 టెస్ట్", hi = "🔔 टेस्ट", ta = "🔔 சோதனை", kn = "🔔 ಟೆಸ್ಟ್"),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = EmPalette.White
                        )
                    }
                }
            }
        }

        // Filter Chips: All | Pending | Taken
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                0 to "${s.all} (${medicines.size})",
                1 to "${s.pending} (${medicines.size - takenCount})",
                2 to "${s.taken} ($takenCount)"
            ).forEach { (idx, lbl) ->
                val active = filterMode == idx
                Surface(
                    onClick = { filterMode = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) EmPalette.Primary else EmPalette.White,
                    border = BorderStroke(1.dp, if (active) EmPalette.Primary else EmPalette.Border),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(lbl, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = if (active) EmPalette.White else EmPalette.Deep)
                    }
                }
            }
        }

        if (filteredMedicines.isEmpty()) {
            EmeraldCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmPalette.IconYellow,
                        border = BorderStroke(1.5.dp, EmPalette.Border),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(88.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.tablet_logo_png_1797915129421),
                            contentDescription = "Tablet logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))
                        )
                    }
                    Text(
                        text = if (medicines.isEmpty()) "💊 ${s.medsEmptyTitle}" else "📋 ${s.medsEmptyFiltered}",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EmPalette.Deep
                    )
                }
            }
        } else {
            filteredMedicines.forEach { med ->
                val isTaken = med.lastTakenDate == todayKey
                val isNight = med.timeLabel.contains("PM", ignoreCase = true) || med.whenToTake.contains("Night", ignoreCase = true)
                val lowStock = med.tabletsLeft <= 5
                EmeraldCard(
                    backgroundColor = if (isTaken) EmPalette.Mint else EmPalette.White,
                    borderColor = when {
                        lowStock -> EmPalette.AlertRed
                        isTaken -> EmPalette.Primary
                        else -> EmPalette.Border
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(modifier = Modifier.size(42.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmPalette.IconYellow,
                                        border = BorderStroke(1.dp, if (isTaken) EmPalette.Primary else EmPalette.Border),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.tablet_logo_png_1797915129421),
                                            contentDescription = "Tablet logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                                        )
                                    }
                                    if (isTaken) {
                                        Surface(
                                            shape = CircleShape,
                                            color = EmPalette.Primary,
                                            border = BorderStroke(1.5.dp, EmPalette.White),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .align(Alignment.BottomEnd)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Taken",
                                                    tint = EmPalette.White,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Column {
                                    Text(
                                        text = "${med.name} ${med.dose}".trim(),
                                        fontFamily = JakartaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Ink
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Schedule, null, tint = EmPalette.Primary, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = "${med.timeLabel} • ${if (isNight) "🌙 ${s.night}" else "☀️ ${s.morning}"}",
                                            fontFamily = fontFamily,
                                            fontSize = 11.5.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                    if (med.whenToTake.isNotBlank()) {
                                        val cleanWhen = med.whenToTake.replace("ఉదయం / Morning", s.morning)
                                            .replace("రాత్రి / Night", s.night)
                                        Text(cleanWhen, fontFamily = fontFamily, fontSize = 11.sp, color = EmPalette.Deep)
                                    }
                                }
                            }
                            IconButton(onClick = {
                                speak(
                                    locText(
                                        lang,
                                        en = "Time to take ${med.name}.",
                                        te = "${med.name} టాబ్లెట్ వేసుకునే టైమ్ అయింది.",
                                        hi = "${med.name} दवा लेने का समय हो गया है।",
                                        ta = "${med.name} மாத்திரை எடுக்கும் நேரம்.",
                                        kn = "${med.name} ಮಾತ್ರೆ ತೆಗೆದುಕೊಳ್ಳುವ ಸಮಯ."
                                    ),
                                    "Time to take ${med.name}.",
                                    1
                                )
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, med.name, tint = EmPalette.Primary, modifier = Modifier.size(20.dp))
                            }
                        }

                        // Stock & Refill (opens Medical Stores for WhatsApp booking) row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmeraldStatusPill(
                                label = if (lowStock) "${s.medsLowStock}: ${med.tabletsLeft}" else "${s.medsStock}: ${med.tabletsLeft}",
                                isWarning = lowStock
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { onUpdateTabletsLeft(med, med.tabletsLeft + 10) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmPalette.MintBg,
                                    border = BorderStroke(1.dp, EmPalette.Border),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("med_stock_plus10_${med.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text(
                                            text = "+10",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = EmPalette.Deep
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onRefillOrder(med) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF16A34A),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("med_refill_order_${med.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ShoppingCart,
                                            contentDescription = "Refill via WhatsApp",
                                            tint = EmPalette.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = locText(lang, en = "Refill", te = "రీఫిల్", hi = "रिफिल", ta = "ரீஃபில்", kn = "ರೀಫಿಲ್"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = EmPalette.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onToggleTaken(med) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isTaken) EmPalette.Deep else EmPalette.Primary),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = EmPalette.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isTaken) "✅ ${s.taken}" else s.markTaken,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = EmPalette.White
                                )
                            }
                            IconButton(onClick = { onDeleteMedicine(med) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, s.delete, tint = EmPalette.Muted, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
    }

    if (showAddDialog) {
        AddMedicineDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, timeLabel, category, dose, whenText ->
                onAddMedicine(name, timeLabel, category, dose, whenText)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddMedicineDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, MedicineCategory, String, String) -> Unit
) {
    val context = LocalContext.current
    val s = LocalSahayamStrings.current
    val lang = LocalSahayamLang.current
    val fontFamily = if (lang == AppLanguage.EN) JakartaFont else NotoTeluguFont
    var selectedTablet by remember { mutableStateOf(TABLET_CATALOG.first()) }
    var customTabletName by remember { mutableStateOf("") }
    var dropdownOpen by remember { mutableStateOf(false) }
    var doseText by remember { mutableStateOf("500 mg") }
    var selectedTime by remember { mutableStateOf("08:00 AM") }
    var isMorning by remember { mutableStateOf(true) }
    var isBeforeFood by remember { mutableStateOf(false) }

    val isOtherSelected = selectedTablet.first == "__OTHER__"
    val selectedTabletLabel = if (isOtherSelected) s.medsCustom else selectedTablet.first

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmPalette.White,
            border = BorderStroke(1.dp, EmPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.IconYellow,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.tablet_logo_png_1797915129421),
                            contentDescription = "Tablet logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Text(
                        text = s.medsAddDialogTitle,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = EmPalette.Deep
                    )
                }

                Box {
                    Surface(
                        onClick = { dropdownOpen = true },
                        shape = RoundedCornerShape(14.dp),
                        color = EmPalette.MintBg,
                        border = BorderStroke(1.2.dp, EmPalette.Border),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.tablet_logo_png_1797915129421),
                                    contentDescription = "Selected tablet",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Text(selectedTabletLabel, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmPalette.Ink)
                            }
                            Icon(Icons.Rounded.ArrowDropDown, s.medsTabletName, tint = EmPalette.Deep)
                        }
                    }
                    DropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }, modifier = Modifier.background(EmPalette.White)) {
                        TABLET_CATALOG.forEach { item ->
                            val itemLabel = if (item.first == "__OTHER__") s.medsCustom else item.first
                            DropdownMenuItem(
                                text = { Text(itemLabel, fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, color = EmPalette.Ink) },
                                onClick = {
                                    selectedTablet = item
                                    doseText = when (item.first) {
                                        "Telma", "Losartan" -> "40 mg"
                                        "Amlodipine" -> "5 mg"
                                        "Glimepiride" -> "1 mg"
                                        "Insulin" -> "10 Units"
                                        else -> "500 mg"
                                    }
                                    dropdownOpen = false
                                }
                            )
                        }
                    }
                }

                if (isOtherSelected) {
                    OutlinedTextField(
                        value = customTabletName,
                        onValueChange = { customTabletName = it.take(30) },
                        label = { Text(s.medsTabletName, fontFamily = fontFamily) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = doseText,
                    onValueChange = { doseText = it.take(20) },
                    label = { Text(s.medsDoseLabel, fontFamily = fontFamily) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmPalette.Primary, unfocusedBorderColor = EmPalette.Border),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(s.medsTimeLabel, fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EmPalette.Ink)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TIME_SLOTS.take(3).forEach { slot ->
                        val active = selectedTime == slot
                        Surface(
                            onClick = { selectedTime = slot; isMorning = slot.contains("AM") },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(slot, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmPalette.White else EmPalette.Deep)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TIME_SLOTS.drop(3).forEach { slot ->
                        val active = selectedTime == slot
                        Surface(
                            onClick = { selectedTime = slot; isMorning = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(slot, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmPalette.White else EmPalette.Deep)
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            TimePickerDialog(context, { _, hour, minute ->
                                val isAm = hour < 12
                                val h12 = when {
                                    hour == 0 -> 12
                                    hour > 12 -> hour - 12
                                    else -> hour
                                }
                                selectedTime = String.format(Locale.ENGLISH, "%02d:%02d %s", h12, minute, if (isAm) "AM" else "PM")
                                isMorning = isAm
                            }, 8, 0, false).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = EmPalette.Mint,
                        border = BorderStroke(1.dp, EmPalette.Primary.copy(alpha = 0.4f)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccessTime, s.medsCustom, tint = EmPalette.Deep, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(s.medsCustom, fontFamily = fontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmPalette.Deep)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "🍽️ ${s.beforeFood}", false to "🍛 ${s.afterFood}").forEach { (before, lbl) ->
                        val active = isBeforeFood == before
                        Surface(
                            onClick = { isBeforeFood = before },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EmPalette.Primary else EmPalette.MintBg,
                            border = BorderStroke(1.dp, if (active) EmPalette.Primary else EmPalette.Border),
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                Text(lbl, fontFamily = fontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) EmPalette.White else EmPalette.Ink)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = EmPalette.White),
                        border = BorderStroke(1.5.dp, EmPalette.Deep),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text(s.cancel, fontFamily = fontFamily, color = EmPalette.Deep, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val finalName = if (isOtherSelected) customTabletName.trim().ifBlank { s.medsCustom } else selectedTablet.first
                            val whenText = "${if (isMorning) s.morning else s.night} • ${if (isBeforeFood) s.beforeFood else s.afterFood}"
                            onSave(finalName, selectedTime, selectedTablet.second, doseText.ifBlank { "1" }, whenText)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text(s.save, fontFamily = fontFamily, fontWeight = FontWeight.Bold, color = EmPalette.White)
                    }
                }
            }
        }
    }
}

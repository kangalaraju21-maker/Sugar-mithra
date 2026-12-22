package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.WalkLogEntity
import com.example.sensors.WorkoutSensorTracker
import com.example.ui.sahayam.BilingualLabel
import com.example.ui.sahayam.EmPalette
import com.example.ui.sahayam.EmeraldBottomNav
import com.example.ui.sahayam.SahayamTab
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.NotoTeluguFont
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.CountryMode
import com.example.utils.HealthSafetyUtils
import com.example.utils.locText
import com.example.utils.pickLangPair
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SoftMintBar = EmPalette.PillMint
private val RingTrackMint = EmPalette.PillMint
private val SoftHeaderTint = EmPalette.Primary

private data class WeeklyBarDay(
    val teLabel: String,
    val enLabel: String,
    val minutes: Int,
    val isToday: Boolean
)

@Composable
fun WalkingScreen(
    walkLogs: List<WalkLogEntity>,
    language: AppLanguage,
    countryMode: CountryMode,
    onSaveWalk: (minutes: Int, steps: Int) -> Unit,
    onDeleteWalk: (Long) -> Unit,
    onBack: () -> Unit,
    onSelectTab: ((SahayamTab) -> Unit)? = null
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = AppStrings.of(language)
    val fontFamily = if (language == AppLanguage.EN || language == AppLanguage.ES) JakartaFont else NotoTeluguFont
    val todayKey = HealthSafetyUtils.todayDateKey()
    val todayMinutes = remember(walkLogs, todayKey) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        walkLogs.filter { sdf.format(Date(it.timestamp)) == todayKey }
            .sumOf { it.minutes }
    }
    val todaySavedSteps = remember(walkLogs, todayKey) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        walkLogs.filter { sdf.format(Date(it.timestamp)) == todayKey }
            .sumOf { it.steps }
    }

    var isWalking by remember { mutableStateOf(false) }
    var activityMode by remember { mutableStateOf("WALK") } // "WALK" or "RUN"
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var manualMinutesText by remember { mutableStateOf("") }
    var showTipDialog by remember { mutableStateOf(false) }

    val sensorTracker = remember(context) { WorkoutSensorTracker(context) }
    val sensorSnapshot by sensorTracker.snapshot.collectAsState()
    val liveSteps = sensorSnapshot.displaySteps
    val distanceKm = sensorSnapshot.distanceKm
    val calories = sensorSnapshot.estimatedCalories(activityMode)

    val permissionsToRequest = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }.toTypedArray()
    }

    val sensorPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        sensorTracker.refreshAvailabilityAndPermissions()
    }

    val startActivityWithSensors: (String) -> Unit = { mode ->
        activityMode = mode
        elapsedSeconds = 0
        sensorTracker.resetSession()
        isWalking = true
        sensorTracker.start(mode)
        val hasStepSensor = sensorSnapshot.hasStepCounter || sensorSnapshot.hasStepDetector
        val needsPerm =
            (hasStepSensor && !sensorTracker.hasActivityRecognitionPermission()) ||
                (sensorSnapshot.hasGpsHardware && !sensorTracker.hasFineLocationPermission())
        if (needsPerm) {
            sensorPermissionLauncher.launch(permissionsToRequest)
        }
    }

    val view = LocalView.current
    DisposableEffect(view, isWalking) {
        view.keepScreenOn = isWalking
        onDispose {
            view.keepScreenOn = false
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, sensorTracker) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                sensorTracker.refreshAvailabilityAndPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorTracker.stop()
        }
    }

    LaunchedEffect(isWalking) {
        while (isWalking) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    val goalMinutes = 30
    val liveMinutesRounded = (elapsedSeconds / 60).coerceAtLeast(if (elapsedSeconds >= 30) 1 else 0)
    val displayTotal = todayMinutes + if (isWalking) liveMinutesRounded else 0
    val progress = (displayTotal.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val progressPercent = (progress * 100f).toInt()
    val remainingMinutes = (goalMinutes - displayTotal).coerceAtLeast(0)
    val displaySteps = if (isWalking) todaySavedSteps + liveSteps else if (liveSteps > 0) liveSteps else todaySavedSteps

    // Build Mon-Sun weekly bar chart values from saved walk logs + today's live minutes
    val weekDays = remember(walkLogs, displayTotal) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val totalsByDay = walkLogs.groupBy { sdf.format(Date(it.timestamp)) }
            .mapValues { (_, list) -> list.sumOf { it.minutes } }

        val cal = Calendar.getInstance()
        val todayStr = sdf.format(cal.time)
        // Rewind to Monday of the current week
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val offsetFromMon = when (dow) {
            Calendar.SUNDAY -> 6
            else -> dow - Calendar.MONDAY
        }
        cal.add(Calendar.DAY_OF_YEAR, -offsetFromMon)

        val dayLabels = listOf(
            locText(language, "Mon", "సోమ", "सोम", "திங்", "ಸೋಮ"),
            locText(language, "Tue", "మంగళ", "मंगल", "செவ்", "ಮಂಗಳ"),
            locText(language, "Wed", "బుధ", "बुध", "புத", "ಬುಧ"),
            locText(language, "Thu", "గురు", "गुरु", "வியா", "ಗುರು"),
            locText(language, "Fri", "శుక్ర", "शुक्र", "வெள்", "ಶುಕ್ರ"),
            locText(language, "Sat", "శని", "शनि", "சனி", "ಶನಿ"),
            locText(language, "Sun", "ఆది", "रवि", "ஞா", "ಭಾನು")
        ).map { it to it }
        dayLabels.mapIndexed { idx, (te, en) ->
            val key = sdf.format(cal.time)
            val isToday = key == todayStr
            val mins = if (isToday) displayTotal else (totalsByDay[key] ?: 0)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            WeeklyBarDay(teLabel = te, enLabel = en, minutes = mins, isToday = isToday)
        }
    }

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val timerFormatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    val stepsFormatted = remember(displaySteps) {
        NumberFormat.getIntegerInstance(Locale.US).format(displaySteps)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmPalette.MintBg)
            .testTag("walking_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (onSelectTab != null) 92.dp else 24.dp)
        ) {
            // 1. Deep Emerald Header (content-sized so goal pill never overlaps) + Hero Progress Card
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmPalette.Deep)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                color = SoftHeaderTint.copy(alpha = 0.50f),
                                radius = h * 0.90f,
                                center = Offset(w * 0.92f, h * 0.15f)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = EmPalette.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("walking_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = "Back",
                                        tint = EmPalette.Deep,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = locText(language, "Walking & Running", "నడక మరియు పరుగు", "चलना और दौड़ना", "நடை மற்றும் ஓட்டம்", "ನಡಿಗೆ ಮತ್ತು ಓಟ"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    lineHeight = 24.sp,
                                    color = EmPalette.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = locText(language, "Daily Activity Tracker 🏃", "రోజువారీ వ్యాయామం 🏃", "दैनिक गतिविधि ट्रैकर 🏃", "தினசரி உடற்பயிற்சி 🏃", "ದೈನಂದಿನ ಚಟುವಟಿಕೆ 🏃"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = EmPalette.Mint
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmPalette.Primary.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, EmPalette.Mint.copy(alpha = 0.30f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                            contentDescription = null,
                                            tint = EmPalette.Mint,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = locText(language, "30 min Goal 🎯", "30 నిమిషాల లక్ష్యం 🎯", "30 मिनट का लक्ष्य 🎯", "30 நிமிட இலக்கு 🎯", "30 ನಿಮಿಷ ಗುರಿ 🎯"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = EmPalette.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = { showTipDialog = true },
                                shape = CircleShape,
                                color = EmPalette.White,
                                border = BorderStroke(1.5.dp, EmPalette.Mint),
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_walking_shoes_icon_1797933515972),
                                    contentDescription = "Walking Goal Info",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            }
                        }
                    }

                    // 2. Hero Progress Ring + Timer White Card sitting cleanly below the goal pill
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                                .background(EmPalette.Deep)
                        )
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EmPalette.White,
                            border = BorderStroke(1.dp, EmPalette.Border),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                            // Left: Circular Progress Ring
                            Box(
                                modifier = Modifier.size(124.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeW = 19f
                                    drawArc(
                                        color = RingTrackMint,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = if (progress >= 1f) EmPalette.Deep else EmPalette.Primary,
                                        startAngle = -90f,
                                        sweepAngle = 360f * progress.coerceAtLeast(if (displayTotal > 0) 0.04f else 0f),
                                        useCenter = false,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "$displayTotal",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 26.sp,
                                            color = EmPalette.Ink
                                        )
                                        Text(
                                            text = " / $goalMinutes",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = EmPalette.Primary,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = locText(language, "min", "నిమిషాలు", "मिनट", "நிமிடம்", "ನಿಮಿಷ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = EmPalette.Muted
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EmPalette.Mint
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                tint = EmPalette.Primary,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = "$progressPercent% " + locText(language, "done", "పూర్తి", "पूर्ण", "முடிவு", "ಪೂರ್ಣ"),
                                                fontFamily = fontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = EmPalette.Deep,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            // Right: Timer + Remaining pill + Steps
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = locText(language, "Timer", "సమయం", "टाइमर", "நேரம்", "ಸಮಯ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        color = EmPalette.Muted
                                    )
                                }

                                Text(
                                    text = timerFormatted,
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 30.sp,
                                    color = EmPalette.Ink,
                                    letterSpacing = 0.5.sp,
                                    modifier = Modifier.testTag("walk_timer_text")
                                )

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (remainingMinutes == 0) EmPalette.Deep else EmPalette.Primary
                                ) {
                                    Text(
                                        text = if (remainingMinutes == 0) {
                                            locText(language, "🎉 Goal Done!", "🎉 లక్ష్యం పూర్తయింది!", "🎉 लक्ष्य पूरा!", "🎉 இலக்கு முடிந்தது!", "🎉 ಗುರಿ ಪೂರ್ಣ!")
                                        } else {
                                            locText(language, "⏳ $remainingMinutes min left", "⏳ ఇంకా $remainingMinutes నిమి", "⏳ $remainingMinutes मिनट शेष", "⏳ $remainingMinutes நிமி மீதம்", "⏳ $remainingMinutes ನಿಮಿ ಬಾಕಿ")
                                        },
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = EmPalette.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(EmPalette.Primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                            contentDescription = null,
                                            tint = EmPalette.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = locText(language, "Steps", "అడుగులు", "कदम", "அடிகள்", "ಹೆಜ್ಜೆಗಳು"),
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.5.sp,
                                            color = EmPalette.Muted
                                        )
                                        Text(
                                            text = stepsFormatted,
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = EmPalette.Ink
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // 3. Three Mini Stat Cards (Distance, Speed, Calories)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WalkStatCard(
                        icon = Icons.Rounded.LocationOn,
                        value = String.format(Locale.US, "%.2f", distanceKm),
                        unit = "km",
                        label = locText(language, "Distance", "దూరం", "दूरी", "தூரம்", "ದೂರ"),
                        bgColor = EmPalette.Mint,
                        modifier = Modifier.weight(1f)
                    )
                    WalkStatCard(
                        icon = Icons.Rounded.Speed,
                        value = String.format(Locale.US, "%.1f", sensorSnapshot.gpsSpeedKmh),
                        unit = "km/h",
                        label = locText(language, "Speed", "వేగం", "गति", "வேகம்", "ವೇಗ"),
                        bgColor = EmPalette.CardCream,
                        modifier = Modifier.weight(1f)
                    )
                    WalkStatCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "$calories",
                        unit = "kcal",
                        label = locText(language, "Calories", "క్యాలరీలు", "कैलोरी", "கலோரிகள்", "ಕ್ಯಾಲೋರಿ"),
                        bgColor = EmPalette.CardPeach,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // 4. Start Walk (Orange) & Start Run (White + Dark Green Border)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isWalking) {
                        val isRun = activityMode == "RUN"
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmPalette.Mint,
                            border = BorderStroke(1.2.dp, EmPalette.Primary),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = if (isRun) {
                                    locText(language, "🏃 Running live...", "🏃 పరుగు నడుస్తోంది...", "🏃 दौड़ जारी है...", "🏃 ஓட்டம் நடக்கிறது...", "🏃 ಓಟ ನಡೆಯುತ್ತಿದೆ...")
                                } else {
                                    locText(language, "🚶 Walking live...", "🚶 నడక నడుస్తోంది...", "🚶 चलना जारी है...", "🚶 நடை நடக்கிறது...", "🚶 ನಡಿಗೆ ನಡೆಯುತ್ತಿದೆ...")
                                },
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = EmPalette.Deep,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Button(
                            onClick = {
                                val minutesToSave = (elapsedSeconds / 60).coerceAtLeast(1)
                                val stepsToSave = liveSteps
                                isWalking = false
                                sensorTracker.resetSession()
                                if (elapsedSeconds > 0 || stepsToSave > 0) {
                                    onSaveWalk(minutesToSave, stepsToSave)
                                }
                                elapsedSeconds = 0
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("walk_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Stop",
                                tint = EmPalette.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            BilingualLabel(
                                te = "⏹️ ఆపి సేవ్ చేయండి",
                                en = "Stop & Save Workout",
                                teSize = 17.sp,
                                enSize = 12.sp,
                                teColor = EmPalette.White,
                                enColor = EmPalette.White.copy(alpha = 0.9f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Orange Main Action Start Walk Button — centered icon + full label (no truncation)
                            Surface(
                                onClick = { startActivityWithSensors("WALK") },
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.Orange,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 66.dp)
                                    .testTag("walk_start_button")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(EmPalette.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                            contentDescription = "Start Walk",
                                            tint = EmPalette.Orange,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = locText(language, "Start Walk", "నడక ప్రారంభించండి", "चलना शुरू करें", "நடையைத் தொடங்கு", "ನಡಿಗೆ ಪ್ರಾರಂಭಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        color = EmPalette.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }

                            // White + Green Border Start Run Button — symmetric centered icon + full label
                            Surface(
                                onClick = { startActivityWithSensors("RUN") },
                                shape = RoundedCornerShape(16.dp),
                                color = EmPalette.White,
                                border = BorderStroke(1.5.dp, EmPalette.Primary),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 66.dp)
                                    .testTag("run_start_button")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(EmPalette.Mint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                                            contentDescription = "Start Run",
                                            tint = EmPalette.Primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = locText(language, "Start Run", "పరుగు ప్రారంభించండి", "दौड़ना शुरू करें", "ஓட்டத்தைத் தொடங்கு", "ಓಟ ಪ್ರಾರಂಭಿಸಿ"),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        color = EmPalette.Deep,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // 5. Week Bar Graph Card (Mon - Sun in Emerald Green)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(EmPalette.Mint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                BilingualLabel(
                                    te = "📊 ఈ వారపు నడక",
                                    en = "This Week",
                                    teSize = 15.sp,
                                    enSize = 11.sp
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmPalette.Mint
                            ) {
                                Text(
                                    text = locText(language, "7 Days", "7 రోజులు", "7 दिन", "7 நாட்கள்", "7 ದಿನಗಳು"),
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = EmPalette.Deep,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val maxMinutes = (weekDays.maxOfOrNull { it.minutes } ?: 30).coerceAtLeast(30)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weekDays.forEach { day ->
                                val fraction = (day.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                                val barHeight = (78f * fraction).coerceAtLeast(if (day.minutes > 0) 10f else 5f).dp
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    if (day.isToday) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = EmPalette.Primary
                                        ) {
                                            Text(
                                                text = "${day.minutes}",
                                                fontFamily = JakartaFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = EmPalette.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .offset(y = 3.dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(EmPalette.Primary)
                                        )
                                    } else {
                                        Text(
                                            text = "${day.minutes}",
                                            fontFamily = JakartaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = if (day.minutes > 0) EmPalette.Ink else EmPalette.Muted
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                            .background(if (day.isToday) EmPalette.Primary else SoftMintBar)
                                    )

                                    Spacer(modifier = Modifier.height(7.dp))

                                    Text(
                                        text = day.teLabel,
                                        fontFamily = fontFamily,
                                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 10.5.sp,
                                        color = if (day.isToday) EmPalette.Deep else EmPalette.Muted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // 6. Health Tip Mint Card
            item {
                Surface(
                    onClick = { showTipDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.CardPeach,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmPalette.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Health tip",
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = locText(language, "💡 Today's Health Tip", "💡 ఈరోజు ఆరోగ్య చిట్కా", "💡 आज का स्वास्थ्य सुझाव", "💡 இன்றைய ஆரோக்கிய குறிப்பு", "💡 ಇಂದಿನ ಆರೋಗ್ಯ ಸಲಹೆ"),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = EmPalette.Primary
                            )
                            Text(
                                text = locText(
                                    language,
                                    en = "🚶 A 10-minute walk after meals is helpful.",
                                    te = "🚶 భోజనం తర్వాత 10 నిమిషాల నడక చాలా మంచిది.",
                                    hi = "🚶 भोजन के बाद 10 मिनट की सैर लाभदायक है।",
                                    ta = "🚶 உணவுக்குப் பின் 10 நிமிட நடை நல்லது.",
                                    kn = "🚶 ಊಟದ ನಂತರ 10 ನಿಮಿಷ ನಡಿಗೆ ಉತ್ತಮ."
                                ),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                color = EmPalette.Deep
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(EmPalette.White.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = EmPalette.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // 7. Manual Entry White Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmPalette.White,
                    border = BorderStroke(1.dp, EmPalette.Border),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmPalette.Mint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = EmPalette.Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            BilingualLabel(
                                te = "⏱️ మీరు ఎన్ని నిమిషాలు నడిచారు?",
                                en = "Minutes walked today",
                                teSize = 16.5.sp,
                                enSize = 12.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = manualMinutesText,
                                onValueChange = {
                                    if (it.length <= 3) manualMinutesText = it.filter(Char::isDigit)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .testTag("walk_manual_minutes_input"),
                                placeholder = {
                                    Text(
                                        text = locText(language, "Minutes (e.g. 20)", "నిమిషాలు (ఉదా. 20)", "मिनट (जैसे 20)", "நிமிடங்கள் (எ.கா. 20)", "ನಿಮಿಷಗಳು (ಉದಾ. 20)"),
                                        fontFamily = fontFamily,
                                        fontSize = 13.5.sp,
                                        color = EmPalette.Muted
                                    )
                                },
                                trailingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(end = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = EmPalette.Muted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = locText(language, "min", "నిమి.", "मिनट", "நிமி.", "ನಿಮಿ."),
                                            fontFamily = fontFamily,
                                            fontSize = 12.sp,
                                            color = EmPalette.Muted
                                        )
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = EmPalette.Ink
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmPalette.Primary,
                                    unfocusedBorderColor = EmPalette.Border,
                                    focusedContainerColor = EmPalette.MintBg.copy(alpha = 0.4f),
                                    unfocusedContainerColor = EmPalette.MintBg.copy(alpha = 0.4f)
                                )
                            )

                            Button(
                                onClick = {
                                    val minsVal = manualMinutesText.toIntOrNull() ?: 0
                                    if (minsVal > 0) {
                                        onSaveWalk(minsVal, 0)
                                        manualMinutesText = ""
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmPalette.Orange),
                                modifier = Modifier
                                    .heightIn(min = 56.dp)
                                    .testTag("walk_manual_save_button")
                            ) {
                                BilingualLabel(
                                    te = "సేవ్ చేయండి",
                                    en = "Save",
                                    teSize = 13.5.sp,
                                    enSize = 11.sp,
                                    teColor = EmPalette.White,
                                    enColor = EmPalette.White.copy(alpha = 0.9f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                )
                            }
                        }
                    }
                }
            }

            // 8. Recent Walks History (keeps full existing log + delete functionality)
            if (walkLogs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    BilingualLabel(
                        te = "📋 ఇటీవలి నడక",
                        en = "Recent Walk Logs",
                        teSize = 17.sp,
                        enSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                    )
                }

                items(walkLogs.take(8), key = { it.id }) { log ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmPalette.White,
                        border = BorderStroke(1.dp, EmPalette.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 5.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(EmPalette.Mint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                        contentDescription = null,
                                        tint = EmPalette.Primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    val minWord = locText(language, "min", "నిమిషాలు", "मिनट", "நிமிடங்கள்", "ನಿಮಿಷಗಳು")
                                    val stepsWord = locText(language, "steps", "అడుగులు", "कदम", "அடிகள்", "ಹೆಜ್ಜೆಗಳು")
                                    Text(
                                        text = "${log.minutes} $minWord" + if (log.steps > 0) " • ${log.steps} $stepsWord" else "",
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = EmPalette.Ink
                                    )
                                    Text(
                                        text = AppStrings.formatDateTime(log.timestamp, countryMode),
                                        fontFamily = JakartaFont,
                                        fontSize = 12.sp,
                                        color = EmPalette.Muted
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteWalk(log.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete walk log",
                                    tint = EmPalette.Muted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Persistent Emerald Bottom Navigation
        if (onSelectTab != null) {
            EmeraldBottomNav(
                activeTab = SahayamTab.HOME,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showTipDialog) {
        AlertDialog(
            onDismissRequest = { showTipDialog = false },
            containerColor = EmPalette.White,
            title = {
                BilingualLabel(
                    te = "💡 ఆరోగ్య చిట్కా",
                    en = "Daily Walking Advice",
                    teSize = 19.sp,
                    enSize = 12.5.sp
                )
            },
            text = {
                Text(
                    text = locText(
                        language,
                        en = "🚶 A gentle 10-minute walk after meals helps keep blood sugar and blood pressure steady.",
                        te = "🚶 భోజనం తర్వాత 10 నిమిషాల నెమ్మదిగా నడక షుగర్ మరియు బీపీ నియంత్రణలో ఉంచుతుంది.",
                        hi = "🚶 भोजन के बाद 10 मिनट की हल्की सैर शुगर और बीपी को संतुलित रखती है।",
                        ta = "🚶 உணவுக்குப் பின் 10 நிமிட மெதுவான நடை சர்க்கரை மற்றும் ரத்த அழுத்தத்தைக் கட்டுப்படுத்தும்.",
                        kn = "🚶 ಊಟದ ನಂತರ 10 ನಿಮಿಷಗಳ ನಿಧಾನ ನಡಿಗೆ ಶುಗರ್ ಮತ್ತು ಬಿಪಿ ನಿಯಂತ್ರಣದಲ್ಲಿಡುತ್ತದೆ."
                    ),
                    fontFamily = fontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    color = EmPalette.Ink
                )
            },
            confirmButton = {
                TextButton(onClick = { showTipDialog = false }) {
                    Text(
                        text = locText(language, "👍 OK", "👍 సరే", "👍 ठीक है", "👍 சரி", "👍 ಸರಿ"),
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = EmPalette.Primary
                    )
                }
            }
        )
    }
}

@Composable
private fun WalkStatCard(
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    bgColor: Color = EmPalette.White,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, EmPalette.Border),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EmPalette.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = EmPalette.Deep,
                    modifier = Modifier.size(17.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = value,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.5.sp,
                    color = EmPalette.Ink
                )
                Text(
                    text = unit,
                    fontFamily = JakartaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = EmPalette.Deep,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }
            Text(
                text = label,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                color = EmPalette.Muted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.WalkLogEntity
import com.example.sensors.WorkoutSensorTracker
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.SahayamTopBar
import com.example.ui.components.WorkoutSensorsPanel
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.CardTealTint
import com.example.ui.theme.DisclaimerBg
import com.example.ui.theme.DisclaimerBorder
import com.example.ui.theme.DisclaimerInk
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SoftCreamSurface
import com.example.ui.theme.SugarRed
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.WarmPaperBg
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.example.utils.CountryMode
import com.example.utils.HealthSafetyUtils
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun WalkingScreen(
    walkLogs: List<WalkLogEntity>,
    language: AppLanguage,
    countryMode: CountryMode,
    onSaveWalk: (minutes: Int, steps: Int) -> Unit,
    onDeleteWalk: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = AppStrings.of(language)
    val todayKey = HealthSafetyUtils.todayDateKey()
    val todayMinutes = remember(walkLogs, todayKey) {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        walkLogs.filter { sdf.format(java.util.Date(it.timestamp)) == todayKey }
            .sumOf { it.minutes }
    }

    var isWalking by remember { mutableStateOf(false) }
    var activityMode by remember { mutableStateOf("WALK") } // "WALK" or "RUN"
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var manualMinutesText by remember { mutableStateOf("") }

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
        val needsPerm =
            (sensorSnapshot.hasStepCounter && !sensorTracker.hasActivityRecognitionPermission()) ||
                (sensorSnapshot.hasGpsHardware && !sensorTracker.hasFineLocationPermission())
        if (needsPerm) {
            sensorPermissionLauncher.launch(permissionsToRequest)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmPaperBg)
            .navigationBarsPadding()
            .testTag("walking_screen")
    ) {
        SahayamTopBar(
            titleTe = strings.walkingTitle,
            titleEn = "Walking & Running (30 min Goal)",
            accentColor = CardTeal,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Daily Goal Progress Circle
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, CardTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = Color(0xFFE2E8F0),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 22f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = if (progress >= 1f) MedGreen else CardTeal,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 22f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$displayTotal / $goalMinutes",
                                    fontFamily = JakartaFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 30.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "నిమిషాలు / min",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = CardTeal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val mins = elapsedSeconds / 60
                        val secs = elapsedSeconds % 60
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            fontFamily = JakartaFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 34.sp,
                            color = InkPrimary,
                            modifier = Modifier.testTag("walk_timer_text")
                        )
                        Text(
                            text = "అడుగులు / Steps: $liveSteps",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = InkSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Live Distance, Speed & Calories strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardTealTint, RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            WorkoutMetricItem(
                                label = "దూరం / km",
                                value = String.format(Locale.US, "%.2f", distanceKm)
                            )
                            WorkoutMetricItem(
                                label = "వేగం / km/h",
                                value = String.format(Locale.US, "%.1f", sensorSnapshot.gpsSpeedKmh)
                            )
                            WorkoutMetricItem(
                                label = "కేలరీలు / kcal",
                                value = "$calories"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (isWalking) {
                            val isRun = activityMode == "RUN"
                            val activeColor = if (isRun) Color(0xFFEA580C) else MedGreen
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = activeColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, activeColor)
                            ) {
                                Text(
                                    text = if (isRun) "🏃 పరుగు నడుస్తోంది... (Running)" else "🚶 నడక నడుస్తోంది... (Walking)",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = if (isRun) Color(0xFFC2410C) else MedGreenDark,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp)
                                    .testTag("walk_stop_button"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SugarRed)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop", modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ఆపి భద్రపరచు / Stop & Save",
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    textAlign = TextAlign.Center,
                                    color = Color.White
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { startActivityWithSensors("WALK") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 68.dp)
                                        .testTag("walk_start_button"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MedGreen)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                        contentDescription = "Start Walk",
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "నడక\nStart Walk",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        lineHeight = 19.sp,
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                }

                                Button(
                                    onClick = { startActivityWithSensors("RUN") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 68.dp)
                                        .testTag("run_start_button"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                                        contentDescription = "Start Run",
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "పరుగు\nStart Run",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        lineHeight = 19.sp,
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                WorkoutSensorsPanel(
                    snapshot = sensorSnapshot,
                    isTracking = isWalking,
                    activityMode = activityMode,
                    onRequestPermissions = {
                        sensorPermissionLauncher.launch(permissionsToRequest)
                    },
                    onOpenLocationSettings = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                        }
                    }
                )
            }

            item {
                // Manual entry
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SoftCreamSurface,
                    border = BorderStroke(2.dp, BorderStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ఎన్ని నిమిషాలు నడిచారు? / Minutes walked today",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = manualMinutesText,
                                onValueChange = { if (it.length <= 3) manualMinutesText = it.filter(Char::isDigit) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("walk_manual_minutes_input"),
                                label = { Text("Minutes (e.g. 20)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp)
                            )
                            Button(
                                onClick = {
                                    val mins = manualMinutesText.toIntOrNull() ?: 0
                                    if (mins > 0) {
                                        onSaveWalk(mins, 0)
                                        manualMinutesText = ""
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 56.dp)
                                    .testTag("walk_manual_save_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
                            ) {
                                Text(
                                    text = strings.saveLabel,
                                    fontFamily = NotoTeluguFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            item {
                // Telugu Safety Tip
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DisclaimerBg,
                    border = BorderStroke(2.dp, DisclaimerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "Walking tip",
                            tint = DisclaimerInk,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.walkingTip,
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            color = DisclaimerInk
                        )
                    }
                }
            }

            item {
                Text(
                    text = "ఇటీవలి నడక / Recent Walks",
                    fontFamily = NotoTeluguFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InkPrimary
                )
            }

            if (walkLogs.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardTealTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ఇంకా నడక నమోదు లేదు / No walks logged yet.",
                            fontFamily = NotoTeluguFont,
                            fontSize = 16.sp,
                            color = CardTeal,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(walkLogs.take(10), key = { it.id }) { log ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, BorderStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    tint = CardTeal,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${log.minutes} నిమిషాలు / min" + if (log.steps > 0) " • ${log.steps} steps" else "",
                                        fontFamily = NotoTeluguFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = AppStrings.formatDateTime(log.timestamp, countryMode),
                                        fontFamily = JakartaFont,
                                        fontSize = 13.sp,
                                        color = InkSecondary
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteWalk(log.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete walk log",
                                    tint = SugarRed
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            DisclaimerFooter(language = language)
        }
    }
}

@Composable
private fun WorkoutMetricItem(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JakartaFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            color = InkPrimary
        )
        Text(
            text = label,
            fontFamily = NotoTeluguFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            color = CardTeal
        )
    }
}

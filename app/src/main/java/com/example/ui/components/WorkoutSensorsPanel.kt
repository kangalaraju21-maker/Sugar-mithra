package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sensors.SensorStatus
import com.example.sensors.WorkoutSensorSnapshot
import com.example.ui.theme.BorderStone
import com.example.ui.theme.CardTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JakartaFont
import com.example.ui.theme.MedGreen
import com.example.ui.theme.MedGreenDark
import com.example.ui.theme.NotoTeluguFont
import com.example.ui.theme.SurfaceWhite
import java.util.Locale

private val OrangeAccent = Color(0xFFEA580C)
private val PurpleAccent = Color(0xFF7C3AED)
private val BlueAccent = Color(0xFF0284C7)
private val AmberWarn = Color(0xFFD97706)
private val GrayMuted = Color(0xFF64748B)

@Composable
fun WorkoutSensorsPanel(
    snapshot: WorkoutSensorSnapshot,
    isTracking: Boolean,
    activityMode: String,
    onRequestPermissions: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCount = listOf(
        snapshot.accelStatus,
        snapshot.gyroStatus,
        snapshot.stepCounterStatus,
        snapshot.gpsStatus,
        snapshot.magneticStatus,
        snapshot.lightStatus
    ).count { it == SensorStatus.ACTIVE || it == SensorStatus.SEARCHING }

    val needsPermissions =
        (snapshot.hasStepCounter && !snapshot.hasActivityPermission) ||
            (snapshot.hasGpsHardware && !snapshot.hasLocationPermission)

    val needsGpsToggle =
        snapshot.hasGpsHardware && snapshot.hasLocationPermission && !snapshot.gpsProviderEnabled

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, BorderStone),
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_sensors_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Sensors,
                        contentDescription = "Sensors",
                        tint = CardTeal,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "లైవ్ సెన్సార్లు / Live Sensors",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                        color = InkPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isTracking) MedGreen.copy(alpha = 0.14f) else CardTeal.copy(alpha = 0.10f)
                ) {
                    Text(
                        text = if (isTracking) "$activeCount / 6 ON" else "6 Sensors",
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isTracking) MedGreenDark else CardTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Row 1: Accelerometer + Gyroscope
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SensorTile(
                    titleTe = "యాక్సిలరోమీటర్",
                    titleEn = "Accelerometer",
                    icon = Icons.Rounded.Speed,
                    accent = CardTeal,
                    status = snapshot.accelStatus,
                    primaryValue = if (isTracking && snapshot.hasAccelerometer) {
                        String.format(Locale.US, "%.1f m/s²", snapshot.accelMagnitude)
                    } else if (snapshot.hasAccelerometer) {
                        "సిద్ధం / Ready"
                    } else {
                        "లేదు / N/A"
                    },
                    secondaryText = "Steps: ${snapshot.accelSteps}",
                    testTag = "sensor_tile_accelerometer",
                    modifier = Modifier.weight(1f)
                )

                SensorTile(
                    titleTe = "గైరోస్కోప్",
                    titleEn = "Gyroscope",
                    icon = Icons.Rounded.ScreenRotation,
                    accent = PurpleAccent,
                    status = snapshot.gyroStatus,
                    primaryValue = if (isTracking && snapshot.hasGyroscope) {
                        String.format(Locale.US, "%.2f rad/s", snapshot.gyroRateRadSec)
                    } else if (snapshot.hasGyroscope) {
                        "సిద్ధం / Ready"
                    } else {
                        "లేదు / N/A"
                    },
                    secondaryText = when {
                        !snapshot.hasGyroscope -> "Optional"
                        !isTracking -> "Swing check"
                        snapshot.gyroMotionActive -> "కదలిక ఉంది / Active"
                        else -> "స్థిరంగా / Steady"
                    },
                    testTag = "sensor_tile_gyroscope",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Step Counter + GPS Sensor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SensorTile(
                    titleTe = "స్టెప్ కౌంటర్",
                    titleEn = "Step Counter",
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    accent = MedGreen,
                    status = snapshot.stepCounterStatus,
                    primaryValue = when (snapshot.stepCounterStatus) {
                        SensorStatus.ACTIVE -> "${snapshot.hardwareSteps} steps"
                        SensorStatus.PERMISSION_REQUIRED -> "అనుమతి కావాలి"
                        SensorStatus.UNAVAILABLE -> "Accel Backup"
                        else -> "సిద్ధం / Ready"
                    },
                    secondaryText = when {
                        !snapshot.hasStepCounter -> "Using Accelerometer"
                        !snapshot.hasActivityPermission -> "Allow Physical Activity"
                        activityMode == "RUN" -> "Running pedometer"
                        else -> "Hardware pedometer"
                    },
                    testTag = "sensor_tile_step_counter",
                    modifier = Modifier.weight(1f)
                )

                val gpsValue = when (snapshot.gpsStatus) {
                    SensorStatus.ACTIVE -> String.format(Locale.US, "%.2f km", snapshot.gpsDistanceMeters / 1000.0)
                    SensorStatus.SEARCHING -> "వెతుకుతోంది..."
                    SensorStatus.PERMISSION_REQUIRED -> "అనుమతి కావాలి"
                    SensorStatus.DISABLED -> "GPS ఆఫ్‌లో ఉంది"
                    SensorStatus.UNAVAILABLE -> "లేదు / N/A"
                    SensorStatus.READY -> "సిద్ధం / Ready"
                }
                val gpsSub = when (snapshot.gpsStatus) {
                    SensorStatus.ACTIVE -> {
                        val acc = snapshot.gpsAccuracyMeters?.toInt()
                        val spd = String.format(Locale.US, "%.1f km/h", snapshot.gpsSpeedKmh)
                        if (acc != null) "$spd • ±${acc}m" else spd
                    }
                    SensorStatus.SEARCHING -> "Signal Searching"
                    SensorStatus.PERMISSION_REQUIRED -> "Allow Location"
                    SensorStatus.DISABLED -> "Turn on GPS"
                    SensorStatus.UNAVAILABLE -> "Stride estimate"
                    SensorStatus.READY -> "Distance & Speed"
                }

                SensorTile(
                    titleTe = "GPS సెన్సార్",
                    titleEn = "GPS Sensor",
                    icon = Icons.Rounded.GpsFixed,
                    accent = BlueAccent,
                    status = snapshot.gpsStatus,
                    primaryValue = gpsValue,
                    secondaryText = gpsSub,
                    testTag = "sensor_tile_gps",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 3: Magnetic / Compass + Light Detector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val compassValue = when {
                    !snapshot.hasMagnetometer -> "లేదు / N/A"
                    !isTracking -> "సిద్ధం / Ready"
                    snapshot.compassAzimuthDeg != null -> {
                        "${snapshot.compassAzimuthDeg.toInt()}° ${snapshot.compassDirectionEn}"
                    }
                    else -> String.format(Locale.US, "%.0f µT", snapshot.magneticFieldUt)
                }
                val compassSub = when {
                    !snapshot.hasMagnetometer -> "Optional"
                    !isTracking -> "Direction & Field"
                    snapshot.compassAzimuthDeg != null -> {
                        "${snapshot.compassDirectionTe} • ${String.format(Locale.US, "%.0f µT", snapshot.magneticFieldUt)}"
                    }
                    else -> "Calibrating compass..."
                }

                SensorTile(
                    titleTe = "మాగ్నెటిక్ / దిక్సూచి",
                    titleEn = "Magnetic / Compass",
                    icon = Icons.Rounded.Explore,
                    accent = Color(0xFF0D9488),
                    status = snapshot.magneticStatus,
                    primaryValue = compassValue,
                    secondaryText = compassSub,
                    testTag = "sensor_tile_compass",
                    modifier = Modifier.weight(1f)
                )

                val lightValue = when {
                    !snapshot.hasLightSensor -> "లేదు / N/A"
                    !isTracking -> "సిద్ధం / Ready"
                    snapshot.lightLux != null -> String.format(Locale.US, "%.0f lux", snapshot.lightLux)
                    else -> "చదువుతోంది..."
                }
                val lightSub = when {
                    !snapshot.hasLightSensor -> "Optional"
                    !isTracking -> "Light Detector"
                    else -> snapshot.lightLevelLabelTe
                }

                SensorTile(
                    titleTe = "లైట్ డిటెక్టర్",
                    titleEn = "Light Sensor",
                    icon = Icons.Rounded.LightMode,
                    accent = AmberWarn,
                    status = snapshot.lightStatus,
                    primaryValue = lightValue,
                    secondaryText = lightSub,
                    testTag = "sensor_tile_light",
                    modifier = Modifier.weight(1f)
                )
            }

            if (snapshot.isLowLightWarning) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberWarn.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberWarn),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sensor_low_light_warning")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "Low light warning",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "చీకటిగా ఉంది! దయచేసి లైట్/టార్చ్ వాడి జాగ్రత్తగా నడవండి. (Low light — walk carefully)",
                            fontFamily = NotoTeluguFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Color(0xFF92400E)
                        )
                    }
                }
            }

            if (needsPermissions) {
                Button(
                    onClick = onRequestPermissions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("sensors_request_permission_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BlueAccent)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GPS & Step సెన్సార్ అనుమతి / Enable Permissions",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            } else if (needsGpsToggle) {
                OutlinedButton(
                    onClick = onOpenLocationSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sensors_open_gps_settings_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, OrangeAccent)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        tint = OrangeAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GPS ఆన్ చేయండి / Turn On Location",
                        fontFamily = NotoTeluguFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = OrangeAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun SensorTile(
    titleTe: String,
    titleEn: String,
    icon: ImageVector,
    accent: Color,
    status: SensorStatus,
    primaryValue: String,
    secondaryText: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val dotColor = when (status) {
        SensorStatus.ACTIVE -> MedGreen
        SensorStatus.SEARCHING -> AmberWarn
        SensorStatus.READY -> CardTeal
        SensorStatus.PERMISSION_REQUIRED -> OrangeAccent
        SensorStatus.DISABLED -> OrangeAccent
        SensorStatus.UNAVAILABLE -> GrayMuted
    }
    val statusLabel = when (status) {
        SensorStatus.ACTIVE -> "ON"
        SensorStatus.SEARCHING -> "FIND"
        SensorStatus.READY -> "RDY"
        SensorStatus.PERMISSION_REQUIRED -> "PERM"
        SensorStatus.DISABLED -> "OFF"
        SensorStatus.UNAVAILABLE -> "N/A"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.06f),
        border = BorderStroke(
            width = if (status == SensorStatus.ACTIVE) 1.5.dp else 1.dp,
            color = if (status == SensorStatus.ACTIVE) accent.copy(alpha = 0.55f) else BorderStone
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = titleEn,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = statusLabel,
                        fontFamily = JakartaFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = dotColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(1.dp))

            Text(
                text = titleTe,
                fontFamily = NotoTeluguFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = titleEn,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = primaryValue,
                fontFamily = JakartaFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = secondaryText,
                fontFamily = NotoTeluguFont,
                fontSize = 11.sp,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

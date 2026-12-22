package com.example.sensors

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.sqrt

enum class SensorStatus {
    ACTIVE,
    READY,
    SEARCHING,
    PERMISSION_REQUIRED,
    DISABLED,
    UNAVAILABLE
}

data class WorkoutSensorSnapshot(
    // Hardware presence
    val hasAccelerometer: Boolean = false,
    val hasGyroscope: Boolean = false,
    val hasStepCounter: Boolean = false,
    val hasStepDetector: Boolean = false,
    val hasGpsHardware: Boolean = false,
    val hasMagnetometer: Boolean = false,
    val hasLightSensor: Boolean = false,

    // Permission states
    val hasActivityPermission: Boolean = true,
    val hasLocationPermission: Boolean = false,

    // Accelerometer live telemetry
    val accelStatus: SensorStatus = SensorStatus.READY,
    val accelMagnitude: Float = 0f,
    val accelSteps: Int = 0,

    // Gyroscope live telemetry
    val gyroStatus: SensorStatus = SensorStatus.READY,
    val gyroRateRadSec: Float = 0f,
    val gyroMotionActive: Boolean = false,

    // Hardware Step Counter / Step Detector telemetry
    val stepCounterStatus: SensorStatus = SensorStatus.READY,
    val hardwareSteps: Int = 0,
    val detectorSteps: Int = 0,
    val sessionSteps: Int = 0,

    // GPS live telemetry
    val gpsStatus: SensorStatus = SensorStatus.READY,
    val gpsProviderEnabled: Boolean = false,
    val gpsDistanceMeters: Double = 0.0,
    val gpsSpeedKmh: Float = 0f,
    val gpsAccuracyMeters: Float? = null,
    val lastLatitude: Double? = null,
    val lastLongitude: Double? = null,

    // Magnetic / Compass live telemetry
    val magneticStatus: SensorStatus = SensorStatus.READY,
    val magneticFieldUt: Float = 0f,
    val compassAzimuthDeg: Float? = null,

    // Light detector live telemetry
    val lightStatus: SensorStatus = SensorStatus.READY,
    val lightLux: Float? = null
) {
    val compassDirectionEn: String
        get() {
            val deg = compassAzimuthDeg ?: return "--"
            val norm = ((deg % 360f) + 360f) % 360f
            return when {
                norm < 22.5f || norm >= 337.5f -> "N"
                norm < 67.5f -> "NE"
                norm < 112.5f -> "E"
                norm < 157.5f -> "SE"
                norm < 202.5f -> "S"
                norm < 247.5f -> "SW"
                norm < 292.5f -> "W"
                else -> "NW"
            }
        }

    val compassDirectionTe: String
        get() {
            return when (compassDirectionEn) {
                "N" -> "ఉత్తరం"
                "NE" -> "ఈశాన్యం"
                "E" -> "తూర్పు"
                "SE" -> "ఆగ్నేయం"
                "S" -> "దక్షిణం"
                "SW" -> "నైరుతి"
                "W" -> "పడమర"
                "NW" -> "వాయువ్యం"
                else -> "--"
            }
        }

    val lightLevelLabelTe: String
        get() {
            val lux = lightLux ?: return "సిద్ధం / Ready"
            return when {
                lux < 15f -> "చీకటి / Dark (జాగ్రత్త)"
                lux < 80f -> "తక్కువ వెలుతురు / Dim"
                lux < 1000f -> "సాధారణ వెలుతురు / Good"
                lux < 15000f -> "పగటి వెలుతురు / Daylight"
                else -> "ఎక్కువ ఎండ / Bright Sun"
            }
        }

    val isLowLightWarning: Boolean
        get() {
            val lux = lightLux ?: return false
            return lightStatus == SensorStatus.ACTIVE && lux < 15f
        }
    /** Best available step count for the current session (never jumps backwards). */
    val displaySteps: Int
        get() = sessionSteps

    val distanceKm: Double
        get() = if (gpsDistanceMeters > 5.0) {
            gpsDistanceMeters / 1000.0
        } else {
            // Stride-length fallback (~0.70m per step for elderly walking) when indoors / no GPS fix
            (displaySteps * 0.70) / 1000.0
        }

    fun estimatedCalories(activityMode: String): Int {
        val isRun = activityMode == "RUN"
        return if (gpsDistanceMeters >= 50.0) {
            val km = gpsDistanceMeters / 1000.0
            (km * if (isRun) 75.0 else 55.0).toInt()
        } else {
            (displaySteps * if (isRun) 0.06 else 0.04).toInt()
        }
    }
}

/**
 * Coordinates all six real Android sensors for Walking & Running sessions:
 * 1. Accelerometer (zero-permission fallback step detection + acceleration m/s²)
 * 2. Gyroscope (zero-permission rotational velocity rad/s + arm/body swing check)
 * 3. Step Counter (hardware pedometer with ACTIVITY_RECOGNITION on API 29+)
 * 4. GPS Sensor (foreground-only LocationManager distance, speed & accuracy)
 * 5. Magnetic / Compass Sensor (zero-permission magnetometer + accel heading in degrees)
 * 6. Light Detector (zero-permission ambient brightness in lux + low-light safety alert)
 */
class WorkoutSensorTracker(context: Context) {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val stepCounterSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val stepDetectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private val magneticSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val lightSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val _snapshot = MutableStateFlow(buildInitialSnapshot())
    val snapshot: StateFlow<WorkoutSensorSnapshot> = _snapshot.asStateFlow()

    private var isTracking = false
    private var currentMode = "WALK"

    // Sampling-rate-independent accelerometer step detector
    private val stepPeakDetector = StepPeakDetector()

    // Hardware step counter baseline for the current workout session
    private var initialHardwareSteps: Float? = null

    // GPS tracking state
    private var previousLocation: Location? = null

    // Gyroscope swing timestamp for smooth status display
    private var lastGyroSwingMs = 0L

    // Compass calculation buffers (gravity + geomagnetic vectors)
    private val lastGravity = FloatArray(3)
    private var hasGravitySample = false
    private val lastGeomagnetic = FloatArray(3)
    private var hasGeomagneticSample = false
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var smoothedAzimuth: Float? = null

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (!isTracking) return
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> handleAccelerometer(event.values, event.timestamp)
                Sensor.TYPE_GYROSCOPE -> handleGyroscope(event.values)
                Sensor.TYPE_STEP_COUNTER -> handleStepCounter(event.values)
                Sensor.TYPE_STEP_DETECTOR -> handleStepDetector()
                Sensor.TYPE_MAGNETIC_FIELD -> handleMagnetometer(event.values)
                Sensor.TYPE_LIGHT -> handleLight(event.values)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (!isTracking) return
            handleLocationUpdate(location)
        }

        override fun onProviderEnabled(provider: String) {
            if (provider == LocationManager.GPS_PROVIDER) {
                _snapshot.update {
                    it.copy(
                        gpsProviderEnabled = true,
                        gpsStatus = if (isTracking) SensorStatus.SEARCHING else SensorStatus.READY
                    )
                }
            }
        }

        override fun onProviderDisabled(provider: String) {
            if (provider == LocationManager.GPS_PROVIDER) {
                _snapshot.update {
                    it.copy(
                        gpsProviderEnabled = false,
                        gpsStatus = SensorStatus.DISABLED
                    )
                }
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    }

    private fun buildInitialSnapshot(): WorkoutSensorSnapshot {
        val hasActivityPerm = hasActivityRecognitionPermission()
        val hasLocPerm = hasLocationPermission()
        val hasGps = hasGpsProvider()
        val gpsEnabled = isGpsEnabled()

        val hasAnyHardwareStep = stepCounterSensor != null || stepDetectorSensor != null

        return WorkoutSensorSnapshot(
            hasAccelerometer = accelSensor != null,
            hasGyroscope = gyroSensor != null,
            hasStepCounter = stepCounterSensor != null,
            hasStepDetector = stepDetectorSensor != null,
            hasGpsHardware = hasGps,
            hasMagnetometer = magneticSensor != null,
            hasLightSensor = lightSensor != null,
            hasActivityPermission = hasActivityPerm,
            hasLocationPermission = hasLocPerm,
            accelStatus = if (accelSensor != null) SensorStatus.READY else SensorStatus.UNAVAILABLE,
            gyroStatus = if (gyroSensor != null) SensorStatus.READY else SensorStatus.UNAVAILABLE,
            stepCounterStatus = when {
                !hasAnyHardwareStep -> SensorStatus.UNAVAILABLE
                !hasActivityPerm -> SensorStatus.PERMISSION_REQUIRED
                else -> SensorStatus.READY
            },
            gpsProviderEnabled = gpsEnabled,
            gpsStatus = when {
                !hasGps -> SensorStatus.UNAVAILABLE
                !hasLocPerm -> SensorStatus.PERMISSION_REQUIRED
                !gpsEnabled -> SensorStatus.DISABLED
                else -> SensorStatus.READY
            },
            magneticStatus = if (magneticSensor != null) SensorStatus.READY else SensorStatus.UNAVAILABLE,
            lightStatus = if (lightSensor != null) SensorStatus.READY else SensorStatus.UNAVAILABLE
        )
    }

    fun hasActivityRecognitionPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return hasFineLocationPermission() || coarse
    }

    private fun hasGpsProvider(): Boolean {
        return runCatching {
            locationManager?.allProviders?.contains(LocationManager.GPS_PROVIDER) == true
        }.getOrDefault(false)
    }

    private fun isGpsEnabled(): Boolean {
        return runCatching {
            locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        }.getOrDefault(false)
    }

    fun refreshAvailabilityAndPermissions() {
        val hasActivityPerm = hasActivityRecognitionPermission()
        val hasLocPerm = hasLocationPermission()
        val gpsEnabled = isGpsEnabled()
        val hasGps = hasGpsProvider()

        _snapshot.update { current ->
            current.copy(
                hasAccelerometer = accelSensor != null,
                hasGyroscope = gyroSensor != null,
                hasStepCounter = stepCounterSensor != null,
                hasStepDetector = stepDetectorSensor != null,
                hasGpsHardware = hasGps,
                hasMagnetometer = magneticSensor != null,
                hasLightSensor = lightSensor != null,
                hasActivityPermission = hasActivityPerm,
                hasLocationPermission = hasLocPerm,
                gpsProviderEnabled = gpsEnabled,
                accelStatus = when {
                    accelSensor == null -> SensorStatus.UNAVAILABLE
                    isTracking -> SensorStatus.ACTIVE
                    else -> SensorStatus.READY
                },
                gyroStatus = when {
                    gyroSensor == null -> SensorStatus.UNAVAILABLE
                    isTracking -> SensorStatus.ACTIVE
                    else -> SensorStatus.READY
                },
                stepCounterStatus = when {
                    stepCounterSensor == null && stepDetectorSensor == null -> SensorStatus.UNAVAILABLE
                    !hasActivityPerm -> SensorStatus.PERMISSION_REQUIRED
                    isTracking -> SensorStatus.ACTIVE
                    else -> SensorStatus.READY
                },
                gpsStatus = when {
                    !hasGps -> SensorStatus.UNAVAILABLE
                    !hasLocPerm -> SensorStatus.PERMISSION_REQUIRED
                    !gpsEnabled -> SensorStatus.DISABLED
                    isTracking && current.lastLatitude != null -> SensorStatus.ACTIVE
                    isTracking -> SensorStatus.SEARCHING
                    else -> SensorStatus.READY
                },
                magneticStatus = when {
                    magneticSensor == null -> SensorStatus.UNAVAILABLE
                    isTracking -> SensorStatus.ACTIVE
                    else -> SensorStatus.READY
                },
                lightStatus = when {
                    lightSensor == null -> SensorStatus.UNAVAILABLE
                    isTracking -> SensorStatus.ACTIVE
                    else -> SensorStatus.READY
                }
            )
        }

        // If user granted permissions mid-session, register the newly allowed sensors immediately.
        if (isTracking) {
            if (hasActivityPerm) {
                stepCounterSensor?.let { sc ->
                    runCatching {
                        sensorManager?.unregisterListener(sensorListener, sc)
                        sensorManager?.registerListener(sensorListener, sc, SensorManager.SENSOR_DELAY_UI)
                    }
                }
                stepDetectorSensor?.let { sd ->
                    runCatching {
                        sensorManager?.unregisterListener(sensorListener, sd)
                        sensorManager?.registerListener(sensorListener, sd, SensorManager.SENSOR_DELAY_FASTEST)
                    }
                }
            }
            if (hasLocPerm) {
                startGpsUpdates()
            }
        }
    }

    fun start(activityMode: String) {
        currentMode = activityMode
        if (isTracking) {
            refreshAvailabilityAndPermissions()
            return
        }
        isTracking = true
        stepPeakDetector.reset()
        initialHardwareSteps = null
        previousLocation = null
        lastGyroSwingMs = 0L

        hasGravitySample = false
        hasGeomagneticSample = false
        smoothedAzimuth = null

        val hasActivityPerm = hasActivityRecognitionPermission()
        val hasLocPerm = hasLocationPermission()
        val hasGps = hasGpsProvider()
        val gpsEnabled = isGpsEnabled()
        val hasAnyHardwareStep = stepCounterSensor != null || stepDetectorSensor != null

        _snapshot.value = WorkoutSensorSnapshot(
            hasAccelerometer = accelSensor != null,
            hasGyroscope = gyroSensor != null,
            hasStepCounter = stepCounterSensor != null,
            hasStepDetector = stepDetectorSensor != null,
            hasGpsHardware = hasGps,
            hasMagnetometer = magneticSensor != null,
            hasLightSensor = lightSensor != null,
            hasActivityPermission = hasActivityPerm,
            hasLocationPermission = hasLocPerm,
            accelStatus = if (accelSensor != null) SensorStatus.ACTIVE else SensorStatus.UNAVAILABLE,
            gyroStatus = if (gyroSensor != null) SensorStatus.ACTIVE else SensorStatus.UNAVAILABLE,
            stepCounterStatus = when {
                !hasAnyHardwareStep -> SensorStatus.UNAVAILABLE
                !hasActivityPerm -> SensorStatus.PERMISSION_REQUIRED
                else -> SensorStatus.ACTIVE
            },
            gpsProviderEnabled = gpsEnabled,
            gpsStatus = when {
                !hasGps -> SensorStatus.UNAVAILABLE
                !hasLocPerm -> SensorStatus.PERMISSION_REQUIRED
                !gpsEnabled -> SensorStatus.DISABLED
                else -> SensorStatus.SEARCHING
            },
            magneticStatus = if (magneticSensor != null) SensorStatus.ACTIVE else SensorStatus.UNAVAILABLE,
            lightStatus = if (lightSensor != null) SensorStatus.ACTIVE else SensorStatus.UNAVAILABLE
        )

        sensorManager?.let { sm ->
            accelSensor?.let {
                runCatching {
                    sm.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_GAME)
                }
            }
            gyroSensor?.let {
                runCatching {
                    sm.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
                }
            }
            if (hasActivityPerm) {
                stepCounterSensor?.let { sc ->
                    runCatching {
                        sm.registerListener(sensorListener, sc, SensorManager.SENSOR_DELAY_UI)
                    }
                }
                stepDetectorSensor?.let { sd ->
                    runCatching {
                        sm.registerListener(sensorListener, sd, SensorManager.SENSOR_DELAY_FASTEST)
                    }
                }
            }
            magneticSensor?.let {
                runCatching {
                    sm.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
                }
            }
            lightSensor?.let {
                runCatching {
                    sm.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
                }
            }
        }

        if (hasLocPerm) {
            startGpsUpdates()
        }
    }

    @SuppressLint("MissingPermission")
    private fun startGpsUpdates() {
        val lm = locationManager ?: return
        val fineGranted = hasFineLocationPermission()
        val hasAnyLoc = hasLocationPermission()
        if (!hasAnyLoc) return

        val gpsEnabled = isGpsEnabled()
        val networkEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }
            .getOrDefault(false)

        if (!gpsEnabled && !networkEnabled) {
            _snapshot.update { it.copy(gpsProviderEnabled = false, gpsStatus = SensorStatus.DISABLED) }
            return
        }

        runCatching {
            lm.removeUpdates(locationListener)
            if (fineGranted && gpsEnabled) {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2000L,
                    2f,
                    locationListener,
                    Looper.getMainLooper()
                )
            } else if (networkEnabled) {
                lm.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    4000L,
                    5f,
                    locationListener,
                    Looper.getMainLooper()
                )
            }
        }.onFailure {
            _snapshot.update { it.copy(gpsStatus = SensorStatus.PERMISSION_REQUIRED) }
        }
    }

    fun stop() {
        isTracking = false
        runCatching { sensorManager?.unregisterListener(sensorListener) }
        runCatching { locationManager?.removeUpdates(locationListener) }
        refreshAvailabilityAndPermissions()
    }

    fun resetSession() {
        stop()
        initialHardwareSteps = null
        previousLocation = null
        lastGyroSwingMs = 0L
        _snapshot.value = buildInitialSnapshot()
    }

    private fun handleAccelerometer(values: FloatArray, eventTimestampNs: Long) {
        val x = values.getOrElse(0) { 0f }
        val y = values.getOrElse(1) { 0f }
        val z = values.getOrElse(2) { 0f }

        // Save smoothed gravity vector for compass orientation matrix
        val alpha = 0.8f
        if (!hasGravitySample) {
            lastGravity[0] = x
            lastGravity[1] = y
            lastGravity[2] = z
            hasGravitySample = true
        } else {
            lastGravity[0] = alpha * lastGravity[0] + (1f - alpha) * x
            lastGravity[1] = alpha * lastGravity[1] + (1f - alpha) * y
            lastGravity[2] = alpha * lastGravity[2] + (1f - alpha) * z
        }

        val magnitude = sqrt(x * x + y * y + z * z)
        val timestampMs = if (eventTimestampNs > 0L) {
            eventTimestampNs / 1_000_000L
        } else {
            System.currentTimeMillis()
        }
        val detectedStep = stepPeakDetector.onAccelerometerSample(
            x = x,
            y = y,
            z = z,
            timestampMs = timestampMs,
            isRunningMode = currentMode == "RUN"
        )

        _snapshot.update { current ->
            val newAccelSteps = if (detectedStep) current.accelSteps + 1 else current.accelSteps
            // Show instant accelerometer steps while hardware step sensors warm up,
            // and keep sessionSteps strictly non-decreasing once hardware steps arrive.
            val best = resolveBestSteps(
                accelSteps = newAccelSteps,
                detectorSteps = current.detectorSteps,
                hardwareSteps = current.hardwareSteps,
                previousSession = current.sessionSteps
            )
            current.copy(
                accelStatus = SensorStatus.ACTIVE,
                accelMagnitude = magnitude,
                accelSteps = newAccelSteps,
                sessionSteps = best
            )
        }
    }

    private fun resolveBestSteps(
        accelSteps: Int,
        detectorSteps: Int,
        hardwareSteps: Int,
        previousSession: Int
    ): Int {
        val hwMax = maxOf(hardwareSteps, detectorSteps)
        val candidate = if (hwMax > 0) hwMax else accelSteps
        return maxOf(previousSession, candidate)
    }

    private fun handleStepDetector() {
        _snapshot.update { current ->
            val newDetector = current.detectorSteps + 1
            val best = resolveBestSteps(
                accelSteps = current.accelSteps,
                detectorSteps = newDetector,
                hardwareSteps = current.hardwareSteps,
                previousSession = current.sessionSteps
            )
            current.copy(
                stepCounterStatus = SensorStatus.ACTIVE,
                detectorSteps = newDetector,
                sessionSteps = best
            )
        }
    }

    private fun handleMagnetometer(values: FloatArray) {
        val mx = values.getOrElse(0) { 0f }
        val my = values.getOrElse(1) { 0f }
        val mz = values.getOrElse(2) { 0f }
        val fieldUt = sqrt(mx * mx + my * my + mz * mz)

        val alpha = 0.75f
        if (!hasGeomagneticSample) {
            lastGeomagnetic[0] = mx
            lastGeomagnetic[1] = my
            lastGeomagnetic[2] = mz
            hasGeomagneticSample = true
        } else {
            lastGeomagnetic[0] = alpha * lastGeomagnetic[0] + (1f - alpha) * mx
            lastGeomagnetic[1] = alpha * lastGeomagnetic[1] + (1f - alpha) * my
            lastGeomagnetic[2] = alpha * lastGeomagnetic[2] + (1f - alpha) * mz
        }

        var headingDeg: Float? = smoothedAzimuth
        if (hasGravitySample && SensorManager.getRotationMatrix(
                rotationMatrix,
                null,
                lastGravity,
                lastGeomagnetic
            )
        ) {
            SensorManager.getOrientation(rotationMatrix, orientationAngles)
            val rawAzimuth = ((Math.toDegrees(orientationAngles[0].toDouble()).toFloat() + 360f) % 360f)
            val prev = smoothedAzimuth
            headingDeg = if (prev == null) {
                rawAzimuth
            } else {
                // Shortest-angle smoothing across the 0/360 degree boundary
                var diff = rawAzimuth - prev
                if (diff > 180f) diff -= 360f
                if (diff < -180f) diff += 360f
                ((prev + diff * 0.25f) + 360f) % 360f
            }
            smoothedAzimuth = headingDeg
        }

        _snapshot.update { current ->
            current.copy(
                magneticStatus = SensorStatus.ACTIVE,
                magneticFieldUt = fieldUt,
                compassAzimuthDeg = headingDeg
            )
        }
    }

    private fun handleLight(values: FloatArray) {
        val lux = values.getOrElse(0) { 0f }.coerceAtLeast(0f)
        _snapshot.update { current ->
            current.copy(
                lightStatus = SensorStatus.ACTIVE,
                lightLux = lux
            )
        }
    }

    private fun handleGyroscope(values: FloatArray) {
        val gx = values.getOrElse(0) { 0f }
        val gy = values.getOrElse(1) { 0f }
        val gz = values.getOrElse(2) { 0f }
        val rate = sqrt(gx * gx + gy * gy + gz * gz)
        val now = System.currentTimeMillis()
        val swingThreshold = if (currentMode == "RUN") 1.1f else 0.55f
        if (rate >= swingThreshold) {
            lastGyroSwingMs = now
        }
        val activeSwing = (now - lastGyroSwingMs) < 1500L

        _snapshot.update { current ->
            current.copy(
                gyroStatus = SensorStatus.ACTIVE,
                gyroRateRadSec = rate,
                gyroMotionActive = activeSwing
            )
        }
    }

    private fun handleStepCounter(values: FloatArray) {
        val totalSinceBoot = values.getOrElse(0) { 0f }
        val baseline = initialHardwareSteps ?: totalSinceBoot.also { initialHardwareSteps = it }
        val hwSteps = (totalSinceBoot - baseline).toInt().coerceAtLeast(0)

        _snapshot.update { current ->
            val best = resolveBestSteps(
                accelSteps = current.accelSteps,
                detectorSteps = current.detectorSteps,
                hardwareSteps = hwSteps,
                previousSession = current.sessionSteps
            )
            current.copy(
                stepCounterStatus = SensorStatus.ACTIVE,
                hardwareSteps = hwSteps,
                sessionSteps = best
            )
        }
    }

    private fun handleLocationUpdate(location: Location) {
        val accuracy = if (location.hasAccuracy()) location.accuracy else null
        // Ignore very coarse indoor jumps when computing distance so numbers stay trustworthy.
        val accurateEnough = accuracy == null || accuracy <= 35f

        var addedMeters = 0.0
        val prev = previousLocation
        if (accurateEnough) {
            if (prev != null) {
                val delta = prev.distanceTo(location).toDouble()
                val maxJump = if (currentMode == "RUN") 100.0 else 60.0
                if (delta in 1.5..maxJump) {
                    addedMeters = delta
                }
            }
            previousLocation = location
        }

        val speedKmh = if (location.hasSpeed() && location.speed > 0.2f) {
            location.speed * 3.6f
        } else if (prev != null && addedMeters > 0.0) {
            val dtSec = ((location.time - prev.time) / 1000.0).coerceAtLeast(0.5)
            ((addedMeters / dtSec) * 3.6).toFloat().coerceAtMost(30f)
        } else {
            0f
        }

        _snapshot.update { current ->
            current.copy(
                gpsStatus = SensorStatus.ACTIVE,
                gpsProviderEnabled = true,
                gpsDistanceMeters = current.gpsDistanceMeters + addedMeters,
                gpsSpeedKmh = speedKmh,
                gpsAccuracyMeters = accuracy,
                lastLatitude = location.latitude,
                lastLongitude = location.longitude
            )
        }
    }
}

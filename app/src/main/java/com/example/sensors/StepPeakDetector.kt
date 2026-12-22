package com.example.sensors

import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Sampling-rate-independent accelerometer step detector.
 *
 * Uses a time-constant low-pass filter to separate gravity from walking/running
 * acceleration oscillations, plus hysteresis (rise above peakThreshold, then
 * fall below resetThreshold) so each footstep is counted reliably at any OEM
 * sensor frequency (5 Hz, 20 Hz, 50 Hz, 100 Hz) without double-counting.
 */
class StepPeakDetector {
    private var initialized = false
    private var gravityMag = 9.81f
    private var smoothedLinear = 0f
    private var lastSampleTimeMs = 0L
    private var lastStepTimeMs = 0L
    private var armed = true

    fun reset() {
        initialized = false
        gravityMag = 9.81f
        smoothedLinear = 0f
        lastSampleTimeMs = 0L
        lastStepTimeMs = 0L
        armed = true
    }

    /**
     * Feeds a raw 3-axis accelerometer sample ([x], [y], [z] in m/s²) with its
     * timestamp in milliseconds. Returns `true` if a new step was detected.
     */
    fun onAccelerometerSample(
        x: Float,
        y: Float,
        z: Float,
        timestampMs: Long,
        isRunningMode: Boolean
    ): Boolean {
        val rawMag = sqrt(x * x + y * y + z * z)
        if (!initialized) {
            gravityMag = rawMag
            smoothedLinear = 0f
            lastSampleTimeMs = timestampMs
            lastStepTimeMs = 0L
            armed = true
            initialized = true
            return false
        }

        val dtSec = ((timestampMs - lastSampleTimeMs).coerceIn(5L, 500L)) / 1000f
        lastSampleTimeMs = timestampMs

        // Slow gravity baseline (tau = 0.6s) — tracks phone tilt without eating step waves
        val gravityAlpha = exp(-dtSec / 0.60f)
        gravityMag = gravityAlpha * gravityMag + (1f - gravityAlpha) * rawMag

        // High-pass linear acceleration magnitude relative to gravity
        val linear = rawMag - gravityMag

        // Light smoothing (tau = 0.06s) — removes high-frequency jitter
        val smoothAlpha = exp(-dtSec / 0.06f)
        smoothedLinear = smoothAlpha * smoothedLinear + (1f - smoothAlpha) * linear

        val peakThreshold = if (isRunningMode) 1.65f else 0.85f
        val resetThreshold = if (isRunningMode) 0.55f else 0.25f
        val minStepGapMs = if (isRunningMode) 220L else 300L

        if (!armed && smoothedLinear <= resetThreshold) {
            armed = true
        }

        if (armed && smoothedLinear >= peakThreshold && (timestampMs - lastStepTimeMs) >= minStepGapMs) {
            armed = false
            lastStepTimeMs = timestampMs
            return true
        }

        return false
    }
}

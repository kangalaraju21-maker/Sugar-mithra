package com.example

import com.example.sensors.StepPeakDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class StepPeakDetectorTest {

    @Test
    fun `stationary phone produces zero steps`() {
        val detector = StepPeakDetector()
        var steps = 0
        var t = 0L
        repeat(250) { i ->
            val noise = 0.08f * sin(i * 0.5).toFloat()
            if (detector.onAccelerometerSample(0.05f, 9.81f + noise, 0.02f, t, isRunningMode = false)) {
                steps++
            }
            t += 20L // 50 Hz SENSOR_DELAY_GAME
        }
        assertEquals(0, steps)
    }

    @Test
    fun `gentle walking at 50Hz counts accurately`() {
        val detector = StepPeakDetector()
        var steps = 0
        val sampleIntervalMs = 20L // 50 Hz SENSOR_DELAY_GAME
        val stepHz = 1.6 // ~96 steps/min gentle elderly walk
        val durationSec = 10.0
        val totalSamples = (durationSec * 1000.0 / sampleIntervalMs).toInt()
        for (i in 0 until totalSamples) {
            val tMs = i * sampleIntervalMs
            val sec = tMs / 1000.0
            // Gentle 1.4 m/s^2 oscillation around gravity
            val accelY = 9.81f + (1.4 * sin(2.0 * PI * stepHz * sec)).toFloat()
            if (detector.onAccelerometerSample(0.1f, accelY, 0.2f, tMs, isRunningMode = false)) {
                steps++
            }
        }
        val expected = (durationSec * stepHz).toInt() // 16
        assertTrue("Expected ~16 steps, got $steps", steps in (expected - 2)..(expected + 1))
    }

    @Test
    fun `slow walking at 5Hz counts accurately`() {
        val detector = StepPeakDetector()
        var steps = 0
        val sampleIntervalMs = 200L // 5 Hz SENSOR_DELAY_NORMAL
        val stepHz = 1.1 // slow walk
        val durationSec = 10.0
        val totalSamples = (durationSec * 1000.0 / sampleIntervalMs).toInt()
        for (i in 0 until totalSamples) {
            val tMs = i * sampleIntervalMs
            val sec = tMs / 1000.0
            val accelY = 9.81f + (1.6 * sin(2.0 * PI * stepHz * sec)).toFloat()
            if (detector.onAccelerometerSample(0.05f, accelY, 0.1f, tMs, isRunningMode = false)) {
                steps++
            }
        }
        assertTrue("Expected ~10-11 steps, got $steps", steps in 8..12)
    }

    @Test
    fun `running at 50Hz counts accurately`() {
        val detector = StepPeakDetector()
        var steps = 0
        val sampleIntervalMs = 20L
        val stepHz = 2.8 // running cadence
        val durationSec = 5.0
        val totalSamples = (durationSec * 1000.0 / sampleIntervalMs).toInt()
        for (i in 0 until totalSamples) {
            val tMs = i * sampleIntervalMs
            val sec = tMs / 1000.0
            val accelY = 9.81f + (4.5 * sin(2.0 * PI * stepHz * sec)).toFloat()
            if (detector.onAccelerometerSample(0.3f, accelY, 0.4f, tMs, isRunningMode = true)) {
                steps++
            }
        }
        val expected = (durationSec * stepHz).toInt() // 14
        assertTrue("Expected ~14 steps, got $steps", steps in (expected - 2)..(expected + 1))
    }
}

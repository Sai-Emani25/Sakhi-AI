package com.example.security

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * [SensorEventListener] that detects a deliberate shaking motion on the phone's accelerometer
 * and triggers [onShake] once per gesture to execute Quick Exit back to the calculator screen.
 */
class ShakeDetector(
    private val gForceThreshold: Float = DEFAULT_G_FORCE_THRESHOLD,
    private val minPeakGapMs: Long = DEFAULT_MIN_PEAK_GAP_MS,
    private val shakeResetWindowMs: Long = DEFAULT_SHAKE_RESET_WINDOW_MS,
    private val requiredPeaks: Int = DEFAULT_REQUIRED_PEAKS,
    private val cooldownMs: Long = DEFAULT_COOLDOWN_MS,
    private val clockMs: () -> Long = System::currentTimeMillis,
    private val onShake: () -> Unit
) : SensorEventListener {

    private var lastPeakTimestampMs = 0L
    private var lastTriggerTimestampMs = 0L
    private var peakCount = 0

    override fun onSensorChanged(event: SensorEvent?) {
        val sensorEvent = event ?: return
        if (sensorEvent.sensor.type != Sensor.TYPE_ACCELEROMETER || sensorEvent.values.size < 3) {
            return
        }
        onAcceleration(
            x = sensorEvent.values[0],
            y = sensorEvent.values[1],
            z = sensorEvent.values[2],
            timestampMs = clockMs()
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun onAcceleration(x: Float, y: Float, z: Float, timestampMs: Long = clockMs()) {
        if (lastTriggerTimestampMs != 0L && timestampMs - lastTriggerTimestampMs < cooldownMs) {
            return
        }

        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce < gForceThreshold) return

        // Ignore consecutive high-rate samples belonging to the same single impulse.
        if (lastPeakTimestampMs != 0L && timestampMs - lastPeakTimestampMs < minPeakGapMs) {
            return
        }

        if (lastPeakTimestampMs != 0L && timestampMs - lastPeakTimestampMs > shakeResetWindowMs) {
            peakCount = 0
        }

        lastPeakTimestampMs = timestampMs
        peakCount++

        if (peakCount >= requiredPeaks) {
            peakCount = 0
            lastPeakTimestampMs = 0L
            lastTriggerTimestampMs = timestampMs
            onShake()
        }
    }

    fun reset() {
        lastPeakTimestampMs = 0L
        lastTriggerTimestampMs = 0L
        peakCount = 0
    }

    companion object {
        const val DEFAULT_G_FORCE_THRESHOLD = 2.3f
        const val DEFAULT_MIN_PEAK_GAP_MS = 120L
        const val DEFAULT_SHAKE_RESET_WINDOW_MS = 800L
        const val DEFAULT_REQUIRED_PEAKS = 2
        const val DEFAULT_COOLDOWN_MS = 1000L
    }
}

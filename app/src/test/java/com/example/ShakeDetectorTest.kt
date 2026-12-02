package com.example.security

import android.hardware.SensorManager
import org.junit.Assert.assertEquals
import org.junit.Test

class ShakeDetectorTest {

    @Test
    fun restingGravityDoesNotTriggerShake() {
        var nowMs = 1000L
        var triggerCount = 0
        val detector = ShakeDetector(clockMs = { nowMs }) { triggerCount++ }

        repeat(10) {
            detector.onAcceleration(0f, 0f, SensorManager.GRAVITY_EARTH, nowMs)
            nowMs += 60L
        }

        assertEquals(0, triggerCount)
    }

    @Test
    fun singleBumpWithRapidBurstSamplesDoesNotFalseTrigger() {
        var triggerCount = 0
        val detector = ShakeDetector { triggerCount++ }

        // Three samples 30ms apart belong to the same single impulse (< 120ms minPeakGapMs)
        detector.onAcceleration(28f, 0f, 0f, 1000L)
        detector.onAcceleration(26f, 0f, 0f, 1030L)
        detector.onAcceleration(24f, 0f, 0f, 1060L)

        assertEquals(0, triggerCount)
    }

    @Test
    fun twoDistinctShakePeaksTriggerQuickExitOnceWithinCooldown() {
        var triggerCount = 0
        val detector = ShakeDetector { triggerCount++ }

        // Peak 1 followed by reverse peak 200ms later, plus trailing samples within 1000ms cooldown
        detector.onAcceleration(26f, 0f, 0f, 1000L)
        detector.onAcceleration(-27f, 0f, 0f, 1200L)
        detector.onAcceleration(28f, 0f, 0f, 1400L)
        detector.onAcceleration(-28f, 0f, 0f, 1600L)

        assertEquals(1, triggerCount)
    }

    @Test
    fun widelySeparatedBumpsDoNotTriggerShake() {
        var triggerCount = 0
        val detector = ShakeDetector { triggerCount++ }

        detector.onAcceleration(26f, 0f, 0f, 1000L)
        detector.onAcceleration(26f, 0f, 0f, 2500L)

        assertEquals(0, triggerCount)
    }
}

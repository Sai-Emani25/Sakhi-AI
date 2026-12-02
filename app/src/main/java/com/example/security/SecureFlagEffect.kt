package com.example.security

import android.app.Activity
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Protects private Sakhi screens:
 * - Hides the Recent Apps thumbnail on Android 13+ via setRecentsScreenshotEnabled(false)
 * - Applies FLAG_SECURE on physical devices (and when explicitly forced) to block screenshots,
 *   while avoiding blacking out virtual-display emulator streams.
 * - Registers a lifecycle-aware [ShakeDetector] ([android.hardware.SensorEventListener]) on the
 *   device accelerometer so shaking the phone triggers Quick Exit back to MathBuddy.
 */
@Composable
fun SakhiPrivacyGuard(
    forceStrictFlagSecure: Boolean = false,
    onQuickExit: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnQuickExit by rememberUpdatedState(onQuickExit)
    val shakeDetector = remember {
        ShakeDetector {
            currentOnQuickExit()
        }
    }

    DisposableEffect(context, lifecycleOwner, forceStrictFlagSecure, shakeDetector) {
        val activity = context as? Activity
        val applyFlagSecure = forceStrictFlagSecure || !isEmulatorEnvironment()

        if (activity != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity.setRecentsScreenshotEnabled(false)
            }
            if (applyFlagSecure) {
                activity.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                activity.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var isRegistered = false

        fun registerShakeListener() {
            if (!isRegistered && sensorManager != null && accelerometer != null) {
                shakeDetector.reset()
                isRegistered = sensorManager.registerListener(
                    shakeDetector,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
                )
            }
        }

        fun unregisterShakeListener() {
            if (isRegistered && sensorManager != null) {
                sensorManager.unregisterListener(shakeDetector)
                isRegistered = false
            }
            shakeDetector.reset()
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> registerShakeListener()
                Lifecycle.Event.ON_PAUSE -> unregisterShakeListener()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            registerShakeListener()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            unregisterShakeListener()
            if (activity != null) {
                activity.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    activity.setRecentsScreenshotEnabled(true)
                }
            }
        }
    }
}

fun isEmulatorEnvironment(): Boolean {
    return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
        Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.startsWith("unknown") ||
        Build.FINGERPRINT.contains("qemu", ignoreCase = true) ||
        Build.HARDWARE.contains("goldfish", ignoreCase = true) ||
        Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
        Build.HARDWARE.contains("cutf", ignoreCase = true) ||
        Build.HARDWARE.contains("vbox", ignoreCase = true) ||
        Build.DEVICE.contains("vsoc", ignoreCase = true) ||
        Build.MODEL.contains("google_sdk", ignoreCase = true) ||
        Build.MODEL.contains("Emulator", ignoreCase = true) ||
        Build.MODEL.contains("Cuttlefish", ignoreCase = true) ||
        Build.MODEL.contains("Android SDK built for", ignoreCase = true) ||
        Build.MANUFACTURER.contains("Genymotion", ignoreCase = true) ||
        Build.PRODUCT.contains("sdk_gphone", ignoreCase = true) ||
        Build.PRODUCT.contains("cf_", ignoreCase = true) ||
        Build.PRODUCT.contains("aosp_cf", ignoreCase = true) ||
        Build.PRODUCT.contains("sdk", ignoreCase = true) ||
        Build.PRODUCT.contains("emulator", ignoreCase = true) ||
        Build.PRODUCT.contains("simulator", ignoreCase = true)
}

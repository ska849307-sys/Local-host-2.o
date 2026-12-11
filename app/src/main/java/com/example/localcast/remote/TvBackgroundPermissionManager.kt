package com.example.localcast.remote

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.view.inputmethod.InputMethodManager

object TvBackgroundPermissionManager {

    /**
     * Check if app is exempted from battery optimizations (can run unrestricted in background).
     */
    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        return powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    /**
     * Launch system settings so user can optionally disable battery optimization for LocalCast TV.
     */
    fun requestIgnoreBatteryOptimization(context: Context) {
        startTvBackgroundService(context)
        android.widget.Toast.makeText(context, "Opening TV Settings...", android.widget.Toast.LENGTH_SHORT).show()

        // 1. First priority for Android TV & Google TV: App Details Settings (Play Store compliant, works on all TVs)
        try {
            val appDetailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(appDetailsIntent)
            return
        } catch (_: Exception) {}

        // 2. Standard Battery Optimization Settings list (requires no restricted permission)
        try {
            val fallbackIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
            return
        } catch (_: Exception) {}

        // 3. General TV Settings fallback
        try {
            val tvSettingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(tvSettingsIntent)
        } catch (_: Exception) {}
    }

    /**
     * Check if LocalCastTvAccessibilityService is currently enabled in TV Settings.
     */
    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        if (LocalCastTvAccessibilityService.isRunning) return true
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return false
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return enabledServices.any {
            it.resolveInfo?.serviceInfo?.packageName == context.packageName
        }
    }

    /**
     * Open Android TV / Android Accessibility Settings page directly.
     */
    fun openAccessibilitySettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    /**
     * Check if LocalCast PSP Gamepad IME is enabled in Android TV Keyboard settings.
     */
    fun isGamepadImeEnabled(context: Context): Boolean {
        if (LocalCastGamepadImeService.isRunning) return true
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return false
            val targetClass = LocalCastGamepadImeService::class.java.name
            imm.enabledInputMethodList.any { info ->
                info.packageName == context.packageName &&
                    (info.serviceName == targetClass || info.id.contains("LocalCastGamepadImeService"))
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Check if LocalCast PSP Gamepad IME is currently selected as the active input method on TV.
     */
    fun isGamepadImeSelected(context: Context): Boolean {
        if (LocalCastGamepadImeService.isRunning) return true
        return try {
            val defaultIme = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            ).orEmpty()
            val expectedFlat = ComponentName(context, LocalCastGamepadImeService::class.java).flattenToShortString()
            defaultIme == expectedFlat ||
                (defaultIme.contains(context.packageName) && defaultIme.contains("LocalCastGamepadImeService"))
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Open Android TV Keyboard / Manage Keyboards Settings so user can toggle ON "LocalCast PSP Gamepad".
     */
    fun openInputMethodSettings(context: Context) {
        Handler(Looper.getMainLooper()).post {
            try {
                val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                try {
                    val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fallback)
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Open Android TV "Choose Keyboard" picker dialog so user can select "LocalCast PSP Gamepad".
     */
    fun showInputMethodPicker(context: Context) {
        Handler(Looper.getMainLooper()).post {
            try {
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                if (imm != null) {
                    imm.showInputMethodPicker()
                } else {
                    openInputMethodSettings(context)
                }
            } catch (_: Exception) {
                openInputMethodSettings(context)
            }
        }
    }

    /**
     * Start the persistent TV Background Remote Service with Foreground Notification & WakeLock.
     */
    fun startTvBackgroundService(context: Context) {
        try {
            val intent = Intent(context, LocalCastTvBackgroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            android.util.Log.e("TvBackgroundPerms", "Failed to start TV background service: ${e.message}")
        }
    }

    /**
     * Stop the TV Background Service.
     */
    fun stopTvBackgroundService(context: Context) {
        try {
            val intent = Intent(context, LocalCastTvBackgroundService::class.java)
            context.stopService(intent)
        } catch (_: Exception) {}
    }
}

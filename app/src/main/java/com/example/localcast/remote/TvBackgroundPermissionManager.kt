package com.example.localcast.remote

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

object TvBackgroundPermissionManager {

    /**
     * Check if app is exempted from battery optimizations (can run unrestricted in background).
     */
    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } else {
            true
        }
    }

    /**
     * Launch system dialog or settings to disable battery optimization for LocalCast TV.
     */
    fun requestIgnoreBatteryOptimization(context: Context) {
        startTvBackgroundService(context)
        android.widget.Toast.makeText(context, "Opening TV Settings...", android.widget.Toast.LENGTH_SHORT).show()

        // 1. First priority for Android TV & Google TV: App Details Settings (Always works on all TVs)
        try {
            val appDetailsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(appDetailsIntent)
            return
        } catch (_: Exception) {}

        // 2. Battery optimization request dialog
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {}

            try {
                val fallbackIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
                return
            } catch (_: Exception) {}
        }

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

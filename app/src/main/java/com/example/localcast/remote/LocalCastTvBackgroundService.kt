package com.example.localcast.remote

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.localcast.transfer.TvTurboTransferServer

class LocalCastTvBackgroundService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var remoteServer: TvRemoteServer? = null
    private var turboTransferServer: TvTurboTransferServer? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        Log.i(TAG, "LocalCastTvBackgroundService onCreate")

        createNotificationChannel()
        startForegroundSafe()
        acquireLocksSafe()

        // Start TV Remote HTTP Server on port 8088 regardless of foreground promotion result
        ensureRemoteServerRunning()
    }

    private fun startForegroundSafe() {
        val notification = buildForegroundNotification()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            try {
                startForeground(NOTIFICATION_ID, notification)
            } catch (e: Throwable) {
                Log.w(TAG, "startForeground failed (pre-Q): ${e.message}")
            }
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val hasConnectedDevicePerm =
                checkSelfPermission(android.Manifest.permission.CHANGE_NETWORK_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(android.Manifest.permission.BLUETOOTH_ADVERTISE) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val preferredType = if (hasConnectedDevicePerm) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE or ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
            try {
                startForeground(NOTIFICATION_ID, notification, preferredType)
                return
            } catch (e: Throwable) {
                Log.w(TAG, "startForeground($preferredType) failed, falling back to DATA_SYNC: ${e.message}")
            }
            try {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } catch (e: Throwable) {
                Log.e(TAG, "startForeground(DATA_SYNC) failed; continuing HTTP server without FGS: ${e.message}")
            }
        } else {
            try {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
            } catch (e: Throwable) {
                Log.w(TAG, "startForeground(CONNECTED_DEVICE) failed, falling back to DATA_SYNC: ${e.message}")
                try {
                    startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
                } catch (e2: Throwable) {
                    Log.e(TAG, "startForeground(DATA_SYNC) failed: ${e2.message}")
                }
            }
        }
    }

    private fun acquireLocksSafe() {
        // Acquire WakeLock & WifiLock so TV CPU and Wi-Fi never sleep during long movies
        try {
            if (wakeLock == null) {
                val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = powerManager?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "LocalCast:TvBackgroundWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(24 * 60 * 60 * 1000L) // 24 hours max
            }
        } catch (e: Throwable) {
            Log.w(TAG, "WakeLock acquire failed: ${e.message}")
        }

        try {
            if (wifiLock == null) {
                @Suppress("DEPRECATION")
                val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                } else {
                    WifiManager.WIFI_MODE_FULL_HIGH_PERF
                }
                wifiLock = wm?.createWifiLock(mode, "LocalCast:TvBackgroundWifiLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wifiLock?.isHeld == false) {
                wifiLock?.acquire()
            }
        } catch (e: Throwable) {
            Log.w(TAG, "WifiLock acquire failed: ${e.message}")
        }
    }

    @Synchronized
    private fun ensureRemoteServerRunning() {
        val current = remoteServer
        if (current == null || !current.isAlive) {
            try {
                current?.stop()
            } catch (_: Exception) {}
            try {
                remoteServer = TvRemoteServer(
                    context = applicationContext,
                    port = 8088,
                    onCommandReceived = { cmd ->
                        onCommandListener?.invoke(cmd)
                    }
                ).apply {
                    start()
                }
                Log.i(TAG, "TvRemoteServer started on port 8088 in background service")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start TvRemoteServer: ${e.message}")
                remoteServer = null
            }
        }

        val currentTurbo = turboTransferServer
        if (currentTurbo == null || !currentTurbo.isAlive) {
            try {
                currentTurbo?.stop()
            } catch (_: Exception) {}
            try {
                turboTransferServer = TvTurboTransferServer(
                    context = applicationContext,
                    port = TvTurboTransferServer.DEFAULT_TURBO_PORT
                ).apply {
                    start()
                }
                Log.i(TAG, "TvTurboTransferServer started on port ${TvTurboTransferServer.DEFAULT_TURBO_PORT} for high-speed Wi-Fi sharing")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start TvTurboTransferServer: ${e.message}")
                turboTransferServer = null
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundSafe()
        acquireLocksSafe()
        ensureRemoteServerRunning()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
        try {
            remoteServer?.stop()
        } catch (_: Exception) {}
        try {
            turboTransferServer?.stop()
        } catch (_: Exception) {}

        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {}

        try {
            if (wifiLock?.isHeld == true) {
                wifiLock?.release()
            }
        } catch (_: Exception) {}

        Log.i(TAG, "LocalCastTvBackgroundService destroyed")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "LocalCast TV Background Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps TV Remote receiver and media streaming active in the background"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("LocalCast TV Remote & Streaming Active")
            .setContentText("Running in background • Ready to receive remote commands")
            .setSmallIcon(android.R.drawable.ic_menu_slideshow)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val TAG = "TvBackgroundService"
        private const val CHANNEL_ID = "tv_background_service_channel"
        private const val NOTIFICATION_ID = 2026

        var instance: LocalCastTvBackgroundService? = null
            private set

        val isRemoteServerAlive: Boolean
            get() = instance?.remoteServer?.isAlive == true

        var onCommandListener: ((TvRemoteCommand) -> Unit)? = null
    }
}

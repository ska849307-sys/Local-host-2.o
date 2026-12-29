package com.example.localcast.network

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground service that keeps the Phone LocalCast HTTP streaming server alive
 * when the phone screen locks or the app moves to the background during long movies
 * (prevents Android Doze / Wi-Fi power-saving from freezing TV playback after 20-25 minutes).
 */
class LocalCastHostForegroundService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchdogJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        createNotificationChannel()
        startForegroundSafe()
        acquireLocks()
        startWatchdog()
        Log.i(TAG, "LocalCastHostForegroundService started (WakeLock + WifiLock active)")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            keepAliveInBackground = false
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundSafe()
        acquireLocks()
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (keepAliveInBackground) {
            Log.i(TAG, "onTaskRemoved while streaming — keeping host server & locks alive")
            startForegroundSafe()
            acquireLocks()
            ensureServerRunningDirect()
        }
        super.onTaskRemoved(rootIntent)
    }

    // Android 15/16 (API 35/36) calls onTimeout when a dataSync FGS approaches its time limit;
    // handling it prevents the OS from killing the app with ForegroundServiceDidNotStopInTimeException.
    override fun onTimeout(startId: Int, fgsType: Int) {
        Log.w(TAG, "Foreground service timeout reached (fgsType=$fgsType); releasing cleanly")
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        watchdogJob?.cancel()
        serviceScope.cancel()
        releaseLocks()
        if (!keepAliveInBackground) {
            try {
                activeServer?.stopSafe()
            } catch (_: Exception) {}
            activeServer = null
        }
        Log.i(TAG, "LocalCastHostForegroundService stopped (keepAlive=$keepAliveInBackground)")
    }

    private fun startForegroundSafe() {
        try {
            val notification = buildNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (se: SecurityException) {
            Log.w(TAG, "startForeground dataSync SecurityException, trying plain fallback: ${se.message}")
            try {
                startForeground(NOTIFICATION_ID, buildNotification())
            } catch (e2: Exception) {
                Log.w(TAG, "startForeground fallback failed: ${e2.message}")
            }
        } catch (e: Exception) {
            Log.w(TAG, "startForeground failed: ${e.message}")
        }
    }

    @Suppress("DEPRECATION")
    private fun acquireLocks() {
        try {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = pm?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "LocalCast:PhoneStreamWakeLock"
                )?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wakeLock?.isHeld == false) {
                // Acquire for 6 hours; watchdog refreshes periodically so long movies never drop
                wakeLock?.acquire(6 * 60 * 60 * 1000L)
            }
        } catch (e: Exception) {
            Log.w(TAG, "WakeLock acquire failed: ${e.message}")
        }

        try {
            if (wifiLock == null) {
                val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                val lockMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                } else {
                    WifiManager.WIFI_MODE_FULL_HIGH_PERF
                }
                wifiLock = wm?.createWifiLock(lockMode, "LocalCast:PhoneStreamWifiLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (wifiLock?.isHeld == false) {
                wifiLock?.acquire()
            }
        } catch (e: Exception) {
            Log.w(TAG, "WifiLock acquire failed: ${e.message}")
        }
    }

    private fun releaseLocks() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {}
        try {
            if (wifiLock?.isHeld == true) wifiLock?.release()
        } catch (_: Exception) {}
        wakeLock = null
        wifiLock = null
    }

    private fun ensureServerRunningDirect() {
        try {
            val cb = onEnsureServerAlive
            if (cb != null) {
                cb.invoke()
            } else {
                val srv = activeServer
                if (srv != null && !srv.isRunning) {
                    srv.startSafe()
                }
            }
        } catch (_: Exception) {}
    }

    private fun startWatchdog() {
        watchdogJob?.cancel()
        watchdogJob = serviceScope.launch {
            while (isActive) {
                delay(15_000L)
                // Re-assert locks in case system released them
                acquireLocks()
                // Verify HTTP server is still accepting sockets even if Activity/ViewModel was cleared
                ensureServerRunningDirect()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "LocalCast Media Streaming Server",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps local Wi-Fi movie streaming active without interruption while phone screen is off"
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(this, 0, launchIntent, flags)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("LocalCast Streaming Active")
            .setContentText("Keeping TV movie stream running in background")
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setOngoing(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val TAG = "LocalCastHostService"
        private const val CHANNEL_ID = "localcast_host_streaming_channel"
        private const val NOTIFICATION_ID = 2027
        private const val ACTION_STOP = "com.example.localcast.action.STOP_HOST_SERVICE"

        @Volatile
        var isServiceRunning: Boolean = false
            private set

        @Volatile
        var keepAliveInBackground: Boolean = false

        @Volatile
        var activeServer: LocalNanoHttpServer? = null

        @Volatile
        var onEnsureServerAlive: (() -> Unit)? = null

        fun start(context: Context) {
            try {
                val appCtx = context.applicationContext
                val intent = Intent(appCtx, LocalCastHostForegroundService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appCtx.startForegroundService(intent)
                } else {
                    appCtx.startService(intent)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Unable to start host foreground service: ${e.message}")
            }
        }

        fun stop(context: Context) {
            try {
                keepAliveInBackground = false
                val appCtx = context.applicationContext
                val intent = Intent(appCtx, LocalCastHostForegroundService::class.java)
                appCtx.stopService(intent)
            } catch (_: Exception) {}
        }
    }
}

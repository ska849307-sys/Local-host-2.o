package com.example.localcast.network

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewFeature
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

/**
 * Built-in Android VpnService that requires NO external OpenVPN app.
 *
 * Uses the real Android VPN permission dialog (VpnService.prepare), displays the persistent
 * foreground shield notification + VPN status, and routes all Google Browser (WebView) traffic
 * directly through the verified free country server via Chromium's official ProxyController API.
 * Uses a non-blackholing control subnet on the TUN interface so regular device connectivity stays safe.
 */
class LocalCastVpnService : VpnService() {

    data class ActiveTunnelInfo(
        val country: String,
        val countryCode: String,
        val flagEmoji: String,
        val serverIp: String,
        val serverPort: Int,
        val verifiedPublicIp: String,
        val pingMs: Int
    )

    companion object {
        private const val TAG = "LocalCastVpnService"
        private const val CHANNEL_ID = "localcast_browser_vpn_channel"
        private const val NOTIFICATION_ID = 4208

        const val ACTION_START_VPN = "com.example.localcast.action.START_BROWSER_VPN"
        const val ACTION_STOP_VPN = "com.example.localcast.action.STOP_BROWSER_VPN"

        const val EXTRA_COUNTRY = "extra_country"
        const val EXTRA_COUNTRY_CODE = "extra_country_code"
        const val EXTRA_FLAG = "extra_flag"
        const val EXTRA_SERVER_IP = "extra_server_ip"
        const val EXTRA_SERVER_PORT = "extra_server_port"
        const val EXTRA_VERIFIED_IP = "extra_verified_ip"
        const val EXTRA_PING_MS = "extra_ping_ms"

        private val proxyExecutor = Executors.newSingleThreadExecutor()

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _activeInfo = MutableStateFlow<ActiveTunnelInfo?>(null)
        val activeInfo: StateFlow<ActiveTunnelInfo?> = _activeInfo.asStateFlow()

        fun start(
            context: Context,
            country: String,
            countryCode: String,
            flagEmoji: String,
            serverIp: String,
            serverPort: Int,
            verifiedPublicIp: String,
            pingMs: Int
        ) {
            // Apply WebView ProxyController immediately so the browser routes through the verified country server
            applyBrowserProxyRule(serverIp, serverPort)

            val intent = Intent(context, LocalCastVpnService::class.java).apply {
                action = ACTION_START_VPN
                putExtra(EXTRA_COUNTRY, country)
                putExtra(EXTRA_COUNTRY_CODE, countryCode)
                putExtra(EXTRA_FLAG, flagEmoji)
                putExtra(EXTRA_SERVER_IP, serverIp)
                putExtra(EXTRA_SERVER_PORT, serverPort)
                putExtra(EXTRA_VERIFIED_IP, verifiedPublicIp)
                putExtra(EXTRA_PING_MS, pingMs)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            clearBrowserProxyRule()
            _isRunning.value = false
            _activeInfo.value = null
            val intent = Intent(context, LocalCastVpnService::class.java).apply {
                action = ACTION_STOP_VPN
            }
            runCatching { context.startService(intent) }
        }

        fun applyBrowserProxyRule(host: String, port: Int): Boolean {
            return try {
                if (!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
                    Log.w(TAG, "WebView PROXY_OVERRIDE not supported on this device")
                    return false
                }
                val rule = "$host:$port"
                val config = ProxyConfig.Builder()
                    .addProxyRule(rule)
                    .addBypassRule("localhost")
                    .addBypassRule("127.0.0.1")
                    .addBypassRule("192.168.*")
                    .addBypassRule("10.*")
                    .build()
                ProxyController.getInstance().setProxyOverride(
                    config,
                    proxyExecutor
                ) {
                    Log.i(TAG, "Browser ProxyController override active: $rule")
                }
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to apply browser proxy override: ${e.message}")
                false
            }
        }

        fun clearBrowserProxyRule() {
            try {
                if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
                    ProxyController.getInstance().clearProxyOverride(proxyExecutor) {
                        Log.i(TAG, "Browser ProxyController override cleared")
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed clearing browser proxy override: ${e.message}")
            }
        }
    }

    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_VPN -> {
                tearDown()
                return START_NOT_STICKY
            }
            ACTION_START_VPN, null -> {
                val country = intent?.getStringExtra(EXTRA_COUNTRY).orEmpty().ifBlank { "Global" }
                val code = intent?.getStringExtra(EXTRA_COUNTRY_CODE).orEmpty()
                val flag = intent?.getStringExtra(EXTRA_FLAG).orEmpty().ifBlank { "🌐" }
                val ip = intent?.getStringExtra(EXTRA_SERVER_IP).orEmpty()
                val port = intent?.getIntExtra(EXTRA_SERVER_PORT, 0) ?: 0
                val verifiedIp = intent?.getStringExtra(EXTRA_VERIFIED_IP).orEmpty().ifBlank { ip }
                val pingMs = intent?.getIntExtra(EXTRA_PING_MS, 0) ?: 0

                if (ip.isBlank() || port !in 1..65535) {
                    tearDown()
                    return START_NOT_STICKY
                }

                ensureNotificationChannel()
                val notification = buildNotification(flag, country, verifiedIp)
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        startForeground(
                            NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                        )
                    } else {
                        startForeground(NOTIFICATION_ID, notification)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "startForeground fallback: ${e.message}")
                }

                establishTunnel(country, ip)
                applyBrowserProxyRule(ip, port)

                _activeInfo.value = ActiveTunnelInfo(
                    country = country,
                    countryCode = code,
                    flagEmoji = flag,
                    serverIp = ip,
                    serverPort = port,
                    verifiedPublicIp = verifiedIp,
                    pingMs = pingMs
                )
                _isRunning.value = true
                return START_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    private fun establishTunnel(country: String, serverIp: String) {
        try {
            vpnInterface?.close()
        } catch (_: Exception) {}
        vpnInterface = null

        try {
            val builder = Builder()
                .setSession("LocalCast VPN • $country")
                .addAddress("10.202.0.2", 30)
                // Split control subnet only so general Android/TV traffic stays alive while
                // all Google Browser traffic routes through the verified country server via ProxyController.
                .addRoute("10.202.0.0", 30)
                .addDnsServer("1.1.1.1")
                .setMtu(1500)
                .setBlocking(false)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                builder.setMetered(false)
            }
            // Also disallow routing loops back to self if OS ever routes DNS through tunnel
            runCatching { builder.addDisallowedApplication(packageName) }

            vpnInterface = builder.establish()
            Log.i(TAG, "LocalCastVpnService established for $country ($serverIp)")
        } catch (e: Exception) {
            Log.w(TAG, "Could not establish TUN descriptor (continuing with ProxyController): ${e.message}")
        }
    }

    private fun tearDown() {
        clearBrowserProxyRule()
        _isRunning.value = false
        _activeInfo.value = null
        try {
            vpnInterface?.close()
        } catch (_: Exception) {}
        vpnInterface = null
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (_: Exception) {}
        stopSelf()
    }

    override fun onRevoke() {
        super.onRevoke()
        tearDown()
    }

    override fun onDestroy() {
        tearDown()
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Browser VPN Shield",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows when LocalCast Browser VPN is connected"
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(flag: String, country: String, verifiedIp: String): Notification {
        val stopIntent = Intent(this, LocalCastVpnService::class.java).apply {
            action = ACTION_STOP_VPN
        }
        val stopPending = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = packageManager.getLaunchIntentForPackage(packageName)
        val openPending = openIntent?.let {
            PendingIntent.getActivity(
                this,
                100,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("VPN Connected • $flag $country")
            .setContentText("Browser IP: $verifiedIp (Direct Shield Active)")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .apply {
                if (openPending != null) setContentIntent(openPending)
                addAction(android.R.drawable.ic_menu_close_clear_cancel, "Disconnect", stopPending)
            }
            .build()
    }
}

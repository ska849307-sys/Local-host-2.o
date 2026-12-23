package com.example.localcast.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class TvRemoteClient {

    private val client = OkHttpClient.Builder()
        .connectionPool(okhttp3.ConnectionPool(2, 10, TimeUnit.SECONDS))
        .connectTimeout(2000, TimeUnit.MILLISECONDS)
        .readTimeout(2000, TimeUnit.MILLISECONDS)
        .writeTimeout(2000, TimeUnit.MILLISECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendCommand(tvIp: String, port: Int = 8088, command: TvRemoteCommand): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanIp = tvIp.trim()
        if (cleanIp.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("TV IP address is empty"))
        }

        try {
            val url = "http://$cleanIp:$port/api/v1/tv/remote"
            val body = command.toJson().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .header("Connection", "close")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Command ${command.action} (${command.eventType}) to $cleanIp failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun pingTv(tvIp: String, port: Int = 8088): Result<Long> = withContext(Dispatchers.IO) {
        val cleanIp = tvIp.trim()
        if (cleanIp.isEmpty()) return@withContext Result.failure(IllegalArgumentException("TV IP is empty"))

        val startTime = System.currentTimeMillis()
        try {
            val url = "http://$cleanIp:$port/api/v1/tv/ping"
            val request = Request.Builder()
                .url(url)
                .header("Connection", "close")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val latency = System.currentTimeMillis() - startTime
                    Result.success(latency)
                } else {
                    Result.failure(Exception("HTTP ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTvStatus(tvIp: String, port: Int = 8088): Result<TvStatusInfo> = withContext(Dispatchers.IO) {
        val cleanIp = tvIp.trim()
        if (cleanIp.isEmpty()) return@withContext Result.failure(IllegalArgumentException("TV IP is empty"))

        try {
            val url = "http://$cleanIp:$port/api/v1/tv/status"
            val request = Request.Builder()
                .url(url)
                .header("Connection", "close")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val raw = response.body?.string() ?: "{}"
                    val json = JSONObject(raw)
                    val status = TvStatusInfo(
                        deviceName = json.optString("deviceName", "Android TV"),
                        ipAddress = cleanIp,
                        isBackgroundActive = json.optBoolean("isBackgroundServiceRunning", true),
                        isAccessibilityEnabled = json.optBoolean("isAccessibilityEnabled", false),
                        isAccessibilityServiceRunning = json.optBoolean(
                            "isAccessibilityServiceRunning",
                            json.optBoolean("isAccessibilityEnabled", false)
                        ),
                        isBatteryOptimizationIgnored = json.optBoolean("isBatteryOptimizationIgnored", false),
                        isGamepadImeEnabled = json.optBoolean("isGamepadImeEnabled", false),
                        isGamepadImeSelected = json.optBoolean("isGamepadImeSelected", false),
                        hasGamepadInputConnection = json.optBoolean("hasGamepadInputConnection", false),
                        activeAppOrScreen = json.optString("activeApp", "Android TV"),
                        volumeLevel = json.optInt("volumePercent", 50)
                    )
                    Result.success(status)
                } else {
                    Result.failure(Exception("HTTP ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "TvRemoteClient"
    }
}

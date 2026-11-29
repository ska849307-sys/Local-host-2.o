package com.example.localcast.transfer

import android.content.Context
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.net.InetAddress
import java.net.Socket
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory

/**
 * High-speed streaming HTTP client that sends any file (Video, APK, Photo, Music, Document, ZIP)
 * from Mobile to Android TV's persistent TvRemoteServer (port 8088) over local Wi-Fi / Hotspot.
 * Tuned with 1MB TCP send buffers, TCP_NODELAY, 512KB direct streaming, and WifiLock for max LAN speed.
 */
class MobileFileShareClient {

    private val highSpeedSocketFactory = object : SocketFactory() {
        private val delegate = getDefault()

        private fun tune(socket: Socket): Socket {
            try {
                socket.tcpNoDelay = true
                socket.sendBufferSize = 1024 * 1024
                socket.receiveBufferSize = 256 * 1024
                socket.setPerformancePreferences(0, 1, 2)
            } catch (_: Exception) {}
            return socket
        }

        override fun createSocket(): Socket = tune(delegate.createSocket())
        override fun createSocket(host: String?, port: Int): Socket = tune(delegate.createSocket(host, port))
        override fun createSocket(host: String?, port: Int, localHost: InetAddress?, localPort: Int): Socket =
            tune(delegate.createSocket(host, port, localHost, localPort))
        override fun createSocket(host: InetAddress?, port: Int): Socket = tune(delegate.createSocket(host, port))
        override fun createSocket(address: InetAddress?, port: Int, localAddress: InetAddress?, localPort: Int): Socket =
            tune(delegate.createSocket(address, port, localAddress, localPort))
    }

    private val uploadClient = OkHttpClient.Builder()
        .socketFactory(highSpeedSocketFactory)
        .connectionPool(ConnectionPool(4, 2, TimeUnit.MINUTES))
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(0, TimeUnit.SECONDS) // Unlimited for multi-GB videos
        .callTimeout(0, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val scanClient = OkHttpClient.Builder()
        .connectTimeout(260, TimeUnit.MILLISECONDS)
        .readTimeout(340, TimeUnit.MILLISECONDS)
        .writeTimeout(260, TimeUnit.MILLISECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private val activeCalls = ConcurrentHashMap<String, Call>()

    fun cancelUpload(taskId: String) {
        activeCalls.remove(taskId)?.cancel()
    }

    suspend fun uploadFileToTv(
        context: Context,
        taskId: String,
        tvIp: String,
        port: Int = 8088,
        fileUri: Uri,
        fileName: String,
        fileSizeBytes: Long,
        mimeType: String,
        onProgress: (sentBytes: Long, speedBytesPerSec: Long) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanIp = tvIp.trim()
        if (cleanIp.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter or scan TV IP address first"))
        }

        val resolvedSize = resolveExactSize(context, fileUri, fileSizeBytes)
        val senderName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
            .trim()
            .ifBlank { "Mobile Phone" }

        val encodedName = try {
            URLEncoder.encode(fileName, "UTF-8")
        } catch (_: Exception) {
            fileName
        }
        val encodedSender = try {
            URLEncoder.encode(senderName, "UTF-8")
        } catch (_: Exception) {
            "Mobile"
        }

        // Hold high-performance Wi-Fi lock during transfer to prevent power-save throttling
        val wifiLock = try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val lockMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY
            } else {
                @Suppress("DEPRECATION")
                WifiManager.WIFI_MODE_FULL_HIGH_PERF
            }
            wm?.createWifiLock(lockMode, "LocalCast:FastShare")?.apply {
                setReferenceCounted(false)
                acquire()
            }
        } catch (_: Exception) {
            null
        }

        val streamingBody = object : RequestBody() {
            override fun contentType(): MediaType? =
                (mimeType.ifBlank { "application/octet-stream" }).toMediaTypeOrNull()

            override fun contentLength(): Long = if (resolvedSize > 0L) resolvedSize else -1L

            override fun writeTo(sink: BufferedSink) {
                val rawInput = openStreamForUri(context, fileUri)
                    ?: throw IOException("Cannot read selected file. Please re-select the file.")

                val buffer = ByteArray(STREAM_BUFFER_SIZE)
                var totalSent = 0L
                val startMs = System.currentTimeMillis()
                var lastReportMs = 0L

                // Flush OkHttp headers first then stream directly to raw OutputStream (avoids 8KB Okio segment copies)
                sink.flush()
                val rawOut = sink.outputStream()

                BufferedInputStream(rawInput, STREAM_BUFFER_SIZE).use { stream ->
                    while (true) {
                        val read = stream.read(buffer)
                        if (read == -1) break
                        rawOut.write(buffer, 0, read)
                        totalSent += read

                        val now = System.currentTimeMillis()
                        if (now - lastReportMs >= 160L) {
                            lastReportMs = now
                            val elapsedSec = ((now - startMs).coerceAtLeast(1L)) / 1000.0
                            val speed = (totalSent / elapsedSec).toLong()
                            onProgress(totalSent, speed)
                        }
                    }
                    rawOut.flush()
                    sink.flush()
                    val elapsedSec = ((System.currentTimeMillis() - startMs).coerceAtLeast(1L)) / 1000.0
                    val finalSpeed = (totalSent / elapsedSec).toLong()
                    onProgress(totalSent, finalSpeed)
                }
            }
        }

        val url = "http://$cleanIp:$port/api/v1/tv/receive-file"
        val request = Request.Builder()
            .url(url)
            .post(streamingBody)
            .header("X-File-Name", encodedName)
            .header("X-File-Size", resolvedSize.toString())
            .header("X-File-Mime", mimeType.ifBlank { "application/octet-stream" })
            .header("X-Sender-Name", encodedSender)
            .build()

        val call = uploadClient.newCall(request)
        activeCalls[taskId] = call

        try {
            call.execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val savedPath = try {
                        val json = JSONObject(rawBody)
                        json.optString("savedLocation", "Downloads/LocalCast/$fileName")
                    } catch (_: Exception) {
                        "Downloads/LocalCast/$fileName"
                    }
                    Result.success(savedPath)
                } else {
                    val errMsg = try {
                        JSONObject(rawBody).optString("error", "HTTP ${response.code}")
                    } catch (_: Exception) {
                        "TV returned HTTP ${response.code}"
                    }
                    Result.failure(IOException(errMsg))
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Upload failed for $fileName to $cleanIp: ${e.message}")
            Result.failure(e)
        } finally {
            activeCalls.remove(taskId)
            try {
                if (wifiLock?.isHeld == true) wifiLock.release()
            } catch (_: Exception) {}
        }
    }

    /**
     * Rapidly scans the local Wi-Fi / Hotspot /24 subnet on port 8088 for Android TVs
     * running LocalCast (TvRemoteServer). Completes in ~1 second.
     */
    suspend fun scanForTvReceivers(
        localIp: String,
        knownIps: List<String> = emptyList(),
        port: Int = 8088
    ): List<DiscoveredTvReceiver> = withContext(Dispatchers.IO) {
        val candidates = linkedSetOf<String>()
        knownIps.map { it.trim() }
            .filter { it.isNotBlank() && it != "127.0.0.1" && it != localIp }
            .forEach { candidates.add(it) }

        val parts = localIp.trim().split(".")
        if (parts.size == 4 && !localIp.startsWith("127.")) {
            val prefix = "${parts[0]}.${parts[1]}.${parts[2]}"
            for (host in 1..254) {
                val ip = "$prefix.$host"
                if (ip != localIp) candidates.add(ip)
            }
        }

        val found = mutableListOf<DiscoveredTvReceiver>()
        val batches = candidates.toList().chunked(64)
        for (batch in batches) {
            val batchResults = coroutineScope {
                batch.map { ip ->
                    async { probeSingleTv(ip, port) }
                }.awaitAll()
            }
            batchResults.filterNotNull().forEach { found.add(it) }
        }
        found.distinctBy { it.ipAddress }.sortedBy { it.latencyMs }
    }

    private fun probeSingleTv(ip: String, port: Int): DiscoveredTvReceiver? {
        val start = System.currentTimeMillis()
        return try {
            val req = Request.Builder()
                .url("http://$ip:$port/api/v1/tv/status")
                .get()
                .build()
            scanClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val raw = resp.body?.string() ?: return null
                val json = JSONObject(raw)
                val name = json.optString("deviceName", "Android TV").ifBlank { "Android TV" }
                val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                DiscoveredTvReceiver(
                    ipAddress = ip,
                    deviceName = name,
                    port = port,
                    latencyMs = latency
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun openStreamForUri(context: Context, uri: Uri) = try {
        if (uri.scheme == "file" || uri.scheme.isNullOrBlank()) {
            val path = uri.path
            if (!path.isNullOrBlank()) FileInputStream(File(path)) else null
        } else {
            context.contentResolver.openInputStream(uri)
        }
    } catch (_: Exception) {
        null
    }

    private fun resolveExactSize(context: Context, uri: Uri, hintSize: Long): Long {
        if (hintSize > 0L) return hintSize
        return try {
            if (uri.scheme == "file" || uri.scheme.isNullOrBlank()) {
                val path = uri.path
                if (!path.isNullOrBlank()) File(path).length() else -1L
            } else {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            }
        } catch (_: Exception) {
            -1L
        }
    }

    companion object {
        private const val TAG = "MobileFileShareClient"
        private const val STREAM_BUFFER_SIZE = 512 * 1024
    }
}

package com.example.localcast.transfer

import android.content.Context
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.PowerManager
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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.net.ConnectException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.net.SocketFactory

/**
 * High-speed file & APK transfer client from Mobile to Android TV.
 *
 * Primary Engine (Turbo Raw TCP on Port 8089):
 *  - Bypasses OkHttp/Okio 8KB segmentation and NanoHTTPD 8KB buffers completely.
 *  - Uses 3 parallel raw TCP streams for files >= 4 MB (multi-connection boost over Wi-Fi/Hotspot)
 *    with 2MB-4MB TCP send buffers, TCP_NODELAY, IPTOS_THROUGHPUT, WifiLock & WakeLock.
 *  - Uses single-stream raw TCP for smaller files (< 4 MB).
 *
 * Fallback Engine (HTTP on Port 8088):
 *  - Automatically used only if the TV is running an older LocalCast version without port 8089.
 */
class MobileFileShareClient {

    private val highSpeedSocketFactory = object : SocketFactory() {
        private val delegate = getDefault()

        private fun tune(socket: Socket): Socket {
            try {
                socket.tcpNoDelay = true
                socket.sendBufferSize = 2 * 1024 * 1024
                socket.receiveBufferSize = 256 * 1024
                socket.trafficClass = 0x08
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
        .writeTimeout(0, TimeUnit.SECONDS)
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
    private val activeSockets = ConcurrentHashMap<String, CopyOnWriteArrayList<Socket>>()
    private val cancelledTasks = ConcurrentHashMap<String, AtomicBoolean>()

    fun cancelUpload(taskId: String) {
        cancelledTasks.computeIfAbsent(taskId) { AtomicBoolean(false) }.set(true)
        activeCalls.remove(taskId)?.cancel()
        activeSockets.remove(taskId)?.forEach { sock ->
            try { sock.close() } catch (_: Exception) {}
        }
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

        val cancelFlag = cancelledTasks.computeIfAbsent(taskId) { AtomicBoolean(false) }
        cancelFlag.set(false)
        activeSockets[taskId] = CopyOnWriteArrayList()

        val resolvedSize = resolveExactSize(context, fileUri, fileSizeBytes)
        val resolvedMime = mimeType.ifBlank { "application/octet-stream" }
        val senderName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
            .trim()
            .ifBlank { "Mobile Phone" }

        // Hold high-performance Wi-Fi lock + CPU wake lock so radio & CPU never throttle during transfer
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

        val wakeLock = try {
            val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "LocalCast:FastShareCpu")?.apply {
                setReferenceCounted(false)
                acquire(60 * 60 * 1000L)
            }
        } catch (_: Exception) {
            null
        }

        try {
            // 1. Primary path: Direct Raw TCP Turbo Engine on port 8089 (5x-20x faster than HTTP/NanoHTTPD!)
            val turboPort = TvTurboTransferServer.DEFAULT_TURBO_PORT
            val turboAttempt = tryTurboUpload(
                context = context,
                taskId = taskId,
                cancelFlag = cancelFlag,
                cleanIp = cleanIp,
                turboPort = turboPort,
                fileUri = fileUri,
                fileName = fileName,
                resolvedSize = resolvedSize,
                mimeType = resolvedMime,
                senderName = senderName,
                onProgress = onProgress
            )
            if (turboAttempt != null) {
                return@withContext turboAttempt
            }

            if (cancelFlag.get()) {
                return@withContext Result.failure(IOException("Cancelled"))
            }

            // 2. Automatic fallback to legacy HTTP port 8088 if TV doesn't have port 8089 open yet
            Log.i(TAG, "Turbo port $turboPort unavailable on $cleanIp; falling back to HTTP port $port")
            uploadViaHttpFallback(
                context = context,
                taskId = taskId,
                cleanIp = cleanIp,
                port = port,
                fileUri = fileUri,
                fileName = fileName,
                resolvedSize = resolvedSize,
                mimeType = resolvedMime,
                senderName = senderName,
                onProgress = onProgress
            )
        } finally {
            activeCalls.remove(taskId)
            activeSockets.remove(taskId)?.forEach { sock ->
                try { sock.close() } catch (_: Exception) {}
            }
            cancelledTasks.remove(taskId)
            try { if (wifiLock?.isHeld == true) wifiLock.release() } catch (_: Exception) {}
            try { if (wakeLock?.isHeld == true) wakeLock.release() } catch (_: Exception) {}
        }
    }

    /**
     * Attempts Direct Raw TCP Turbo Transfer on port 8089.
     * Returns null ONLY when port 8089 is unreachable (so caller can fall back to HTTP 8088).
     */
    private suspend fun tryTurboUpload(
        context: Context,
        taskId: String,
        cancelFlag: AtomicBoolean,
        cleanIp: String,
        turboPort: Int,
        fileUri: Uri,
        fileName: String,
        resolvedSize: Long,
        mimeType: String,
        senderName: String,
        onProgress: (sentBytes: Long, speedBytesPerSec: Long) -> Unit
    ): Result<String>? {
        // Use 3 parallel raw TCP streams for files >= 4 MB when source supports random-access seeking
        if (resolvedSize >= MULTI_STREAM_THRESHOLD_BYTES && canOpenSeekableSource(context, fileUri)) {
            val initResult = sendTurboControlRequest(
                taskId = taskId,
                cleanIp = cleanIp,
                turboPort = turboPort,
                payload = JSONObject().apply {
                    put("op", "INIT_MULTI")
                    put("fileName", fileName)
                    put("fileSize", resolvedSize)
                    put("mimeType", mimeType)
                    put("senderName", senderName)
                    put("streams", PARALLEL_STREAM_COUNT)
                },
                connectTimeoutMs = TURBO_PROBE_TIMEOUT_MS
            )

            // Port 8089 unreachable -> trigger HTTP fallback
            if (initResult == null) return null

            if (initResult.optBoolean("success", false) && initResult.optBoolean("supportsMulti", false)) {
                val sessionId = initResult.optString("sessionId", "")
                if (sessionId.isNotBlank()) {
                    return executeMultiStreamTurbo(
                        context = context,
                        taskId = taskId,
                        cancelFlag = cancelFlag,
                        cleanIp = cleanIp,
                        turboPort = turboPort,
                        sessionId = sessionId,
                        fileUri = fileUri,
                        fileName = fileName,
                        totalSize = resolvedSize,
                        onProgress = onProgress
                    )
                }
            }
        }

        // Single-stream Direct Raw TCP (for files < 4 MB or if TV didn't support random-access multi-stream)
        return executeSingleStreamTurbo(
            context = context,
            taskId = taskId,
            cancelFlag = cancelFlag,
            cleanIp = cleanIp,
            turboPort = turboPort,
            fileUri = fileUri,
            fileName = fileName,
            resolvedSize = resolvedSize,
            mimeType = mimeType,
            senderName = senderName,
            onProgress = onProgress
        )
    }

    private suspend fun executeMultiStreamTurbo(
        context: Context,
        taskId: String,
        cancelFlag: AtomicBoolean,
        cleanIp: String,
        turboPort: Int,
        sessionId: String,
        fileUri: Uri,
        fileName: String,
        totalSize: Long,
        onProgress: (sentBytes: Long, speedBytesPerSec: Long) -> Unit
    ): Result<String> {
        val streamCount = PARALLEL_STREAM_COUNT
        val baseChunk = totalSize / streamCount
        val ranges = (0 until streamCount).map { idx ->
            val start = idx * baseChunk
            val len = if (idx == streamCount - 1) (totalSize - start) else baseChunk
            start to len
        }.filter { it.second > 0L }

        val totalSent = AtomicLong(0L)
        val startMs = System.currentTimeMillis()
        val lastReportMs = AtomicLong(0L)
        val winStartMs = AtomicLong(startMs)
        val winStartBytes = AtomicLong(0L)

        try {
            val workerResults = coroutineScope {
                ranges.map { (offset, length) ->
                    async(Dispatchers.IO) {
                        sendSingleChunkOverTurboSocket(
                            context = context,
                            taskId = taskId,
                            cancelFlag = cancelFlag,
                            cleanIp = cleanIp,
                            turboPort = turboPort,
                            sessionId = sessionId,
                            fileUri = fileUri,
                            offset = offset,
                            length = length,
                            onBytesSent = { delta ->
                                val sentNow = totalSent.addAndGet(delta)
                                val now = System.currentTimeMillis()
                                val prev = lastReportMs.get()
                                if (now - prev >= 150L && lastReportMs.compareAndSet(prev, now)) {
                                    val wStart = winStartMs.get()
                                    val wDt = (now - wStart).coerceAtLeast(1L)
                                    val speed = if (wDt >= 450L && winStartMs.compareAndSet(wStart, now)) {
                                        val wPrevBytes = winStartBytes.getAndSet(sentNow)
                                        ((sentNow - wPrevBytes).coerceAtLeast(0L) * 1000L) / wDt
                                    } else {
                                        (sentNow * 1000L) / (now - startMs).coerceAtLeast(1L)
                                    }
                                    onProgress(sentNow.coerceAtMost(totalSize), speed)
                                }
                            }
                        )
                    }
                }.awaitAll()
            }

            val firstFailure = workerResults.firstOrNull { it.isFailure }
            if (firstFailure != null || cancelFlag.get()) {
                sendTurboControlRequest(
                    taskId = taskId,
                    cleanIp = cleanIp,
                    turboPort = turboPort,
                    payload = JSONObject().apply {
                        put("op", "ABORT_MULTI")
                        put("sessionId", sessionId)
                    },
                    connectTimeoutMs = 2000
                )
                val err = firstFailure?.exceptionOrNull() ?: IOException("Cancelled")
                return Result.failure(err)
            }

            // Finalize & publish file on TV
            val commitResp = sendTurboControlRequest(
                taskId = taskId,
                cleanIp = cleanIp,
                turboPort = turboPort,
                payload = JSONObject().apply {
                    put("op", "COMMIT_MULTI")
                    put("sessionId", sessionId)
                },
                connectTimeoutMs = 5000
            ) ?: return Result.failure(IOException("TV did not respond to finalize transfer"))

            val finalElapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val avgSpeed = (totalSize * 1000L) / finalElapsed
            onProgress(totalSize, avgSpeed)

            return if (commitResp.optBoolean("success", false)) {
                val savedPath = commitResp.optString("savedLocation", "Downloads/LocalCast/$fileName")
                Log.i(TAG, "Multi-Stream Turbo sent '$fileName' (${totalSize / 1024}KB) @ ${avgSpeed / 1024}KB/s")
                Result.success(savedPath)
            } else {
                Result.failure(IOException(commitResp.optString("error", "TV commit failed")))
            }
        } catch (e: Exception) {
            sendTurboControlRequest(
                taskId = taskId,
                cleanIp = cleanIp,
                turboPort = turboPort,
                payload = JSONObject().apply {
                    put("op", "ABORT_MULTI")
                    put("sessionId", sessionId)
                },
                connectTimeoutMs = 2000
            )
            return Result.failure(e)
        }
    }

    private fun sendSingleChunkOverTurboSocket(
        context: Context,
        taskId: String,
        cancelFlag: AtomicBoolean,
        cleanIp: String,
        turboPort: Int,
        sessionId: String,
        fileUri: Uri,
        offset: Long,
        length: Long,
        onBytesSent: (Long) -> Unit
    ): Result<Unit> {
        val socket = openTurboSocket(taskId, cleanIp, turboPort, 5000, SOCKET_MULTI_SND_BUF)
        return try {
            socket.use { sock ->
                val out = sock.getOutputStream()
                val header = JSONObject().apply {
                    put("op", "CHUNK")
                    put("sessionId", sessionId)
                    put("offset", offset)
                    put("length", length)
                }
                out.write((header.toString() + "\n").toByteArray(StandardCharsets.UTF_8))
                out.flush()

                var pfd: ParcelFileDescriptor? = null
                val inputStream: InputStream = if (fileUri.scheme == "file" || fileUri.scheme.isNullOrBlank()) {
                    val path = fileUri.path ?: throw IOException("Invalid file path")
                    FileInputStream(File(path)).also { fis ->
                        fis.channel.position(offset)
                    }
                } else {
                    val opened = context.contentResolver.openFileDescriptor(fileUri, "r")
                        ?: throw IOException("Cannot open file descriptor")
                    pfd = opened
                    FileInputStream(opened.fileDescriptor).also { fis ->
                        fis.channel.position(offset)
                    }
                }

                try {
                    inputStream.use { stream ->
                        val buffer = ByteArray(STREAM_BUFFER_SIZE)
                        var remaining = length
                        while (remaining > 0L) {
                            if (cancelFlag.get()) throw IOException("Cancelled")
                            val toRead = minOf(buffer.size.toLong(), remaining).toInt()
                            val read = stream.read(buffer, 0, toRead)
                            if (read == -1) {
                                throw IOException("Unexpected EOF while reading source file at offset $offset")
                            }
                            out.write(buffer, 0, read)
                            remaining -= read
                            onBytesSent(read.toLong())
                        }
                        out.flush()
                    }
                } finally {
                    try { pfd?.close() } catch (_: Exception) {}
                }

                val respLine = readResponseLine(sock.getInputStream())
                    ?: throw IOException("No chunk ACK from TV")
                val resp = JSONObject(respLine)
                if (resp.optBoolean("success", false)) {
                    Result.success(Unit)
                } else {
                    Result.failure(IOException(resp.optString("error", "TV chunk error")))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            activeSockets[taskId]?.remove(socket)
        }
    }

    private fun executeSingleStreamTurbo(
        context: Context,
        taskId: String,
        cancelFlag: AtomicBoolean,
        cleanIp: String,
        turboPort: Int,
        fileUri: Uri,
        fileName: String,
        resolvedSize: Long,
        mimeType: String,
        senderName: String,
        onProgress: (sentBytes: Long, speedBytesPerSec: Long) -> Unit
    ): Result<String>? {
        val socket = try {
            openTurboSocket(taskId, cleanIp, turboPort, TURBO_PROBE_TIMEOUT_MS, SOCKET_SINGLE_SND_BUF)
        } catch (e: ConnectException) {
            return null // Fallback to HTTP 8088
        } catch (e: SocketTimeoutException) {
            return null // Fallback to HTTP 8088
        } catch (e: Exception) {
            return Result.failure(e)
        }

        return try {
            socket.use { sock ->
                val rawOut = sock.getOutputStream()
                val header = JSONObject().apply {
                    put("op", "SINGLE")
                    put("fileName", fileName)
                    put("fileSize", resolvedSize)
                    put("mimeType", mimeType)
                    put("senderName", senderName)
                }
                rawOut.write((header.toString() + "\n").toByteArray(StandardCharsets.UTF_8))
                rawOut.flush()

                val rawInput = openStreamForUri(context, fileUri)
                    ?: return Result.failure(IOException("Cannot read selected file. Please re-select the file."))

                val buffer = ByteArray(STREAM_BUFFER_SIZE)
                var totalSent = 0L
                val startMs = System.currentTimeMillis()
                var lastReportMs = 0L
                var winStartMs = startMs
                var winStartBytes = 0L

                BufferedInputStream(rawInput, STREAM_BUFFER_SIZE).use { stream ->
                    while (true) {
                        if (cancelFlag.get()) throw IOException("Cancelled")
                        val read = stream.read(buffer)
                        if (read == -1) break
                        rawOut.write(buffer, 0, read)
                        totalSent += read

                        val now = System.currentTimeMillis()
                        if (now - lastReportMs >= 150L) {
                            lastReportMs = now
                            val winDt = (now - winStartMs).coerceAtLeast(1L)
                            val speed = if (winDt >= 400L) {
                                val s = ((totalSent - winStartBytes) * 1000L) / winDt
                                winStartMs = now
                                winStartBytes = totalSent
                                s
                            } else {
                                (totalSent * 1000L) / (now - startMs).coerceAtLeast(1L)
                            }
                            onProgress(totalSent, speed)
                        }
                    }
                    rawOut.flush()
                    if (resolvedSize <= 0L) {
                        try { sock.shutdownOutput() } catch (_: Exception) {}
                    }
                }

                val avgSpeed = (totalSent * 1000L) / (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                onProgress(totalSent, avgSpeed)

                val respLine = readResponseLine(sock.getInputStream())
                    ?: return Result.failure(IOException("TV closed connection before confirmation"))
                val resp = JSONObject(respLine)
                if (resp.optBoolean("success", false)) {
                    val savedPath = resp.optString("savedLocation", "Downloads/LocalCast/$fileName")
                    Log.i(TAG, "Single-Stream Turbo sent '$fileName' (${totalSent / 1024}KB) @ ${avgSpeed / 1024}KB/s")
                    Result.success(savedPath)
                } else {
                    Result.failure(IOException(resp.optString("error", "TV receive error")))
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Turbo single-stream failed for $fileName: ${e.message}")
            Result.failure(e)
        } finally {
            activeSockets[taskId]?.remove(socket)
        }
    }

    private fun openTurboSocket(
        taskId: String,
        ip: String,
        port: Int,
        connectTimeoutMs: Int,
        sendBufBytes: Int
    ): Socket {
        val socket = Socket()
        try {
            socket.tcpNoDelay = true
            socket.sendBufferSize = sendBufBytes
            socket.receiveBufferSize = 256 * 1024
            socket.trafficClass = 0x08 // IPTOS_THROUGHPUT
            socket.setPerformancePreferences(0, 1, 2)
        } catch (_: Exception) {}
        socket.connect(InetSocketAddress(ip, port), connectTimeoutMs)
        try {
            socket.soTimeout = 60_000
        } catch (_: Exception) {}
        activeSockets[taskId]?.add(socket)
        return socket
    }

    private fun sendTurboControlRequest(
        taskId: String,
        cleanIp: String,
        turboPort: Int,
        payload: JSONObject,
        connectTimeoutMs: Int
    ): JSONObject? {
        val socket = try {
            openTurboSocket(taskId, cleanIp, turboPort, connectTimeoutMs, 64 * 1024)
        } catch (e: ConnectException) {
            return null
        } catch (e: SocketTimeoutException) {
            return null
        } catch (e: Exception) {
            Log.w(TAG, "Turbo control connect failed: ${e.message}")
            return null
        }

        return try {
            socket.use { sock ->
                val out = sock.getOutputStream()
                out.write((payload.toString() + "\n").toByteArray(StandardCharsets.UTF_8))
                out.flush()
                val line = readResponseLine(sock.getInputStream()) ?: return null
                JSONObject(line)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Turbo control request error: ${e.message}")
            null
        } finally {
            activeSockets[taskId]?.remove(socket)
        }
    }

    private fun readResponseLine(input: InputStream): String? {
        val baos = ByteArrayOutputStream(256)
        var count = 0
        while (count < 16 * 1024) {
            val b = input.read()
            if (b == -1) return null
            if (b == '\n'.code) {
                return baos.toString(StandardCharsets.UTF_8.name()).trim()
            }
            if (b != '\r'.code) baos.write(b)
            count++
        }
        return null
    }

    private fun canOpenSeekableSource(context: Context, uri: Uri): Boolean {
        return try {
            if (uri.scheme == "file" || uri.scheme.isNullOrBlank()) {
                val p = uri.path
                !p.isNullOrBlank() && File(p).let { it.exists() && it.canRead() }
            } else {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    pfd.statSize >= 0L
                } ?: false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun uploadViaHttpFallback(
        context: Context,
        taskId: String,
        cleanIp: String,
        port: Int,
        fileUri: Uri,
        fileName: String,
        resolvedSize: Long,
        mimeType: String,
        senderName: String,
        onProgress: (sentBytes: Long, speedBytesPerSec: Long) -> Unit
    ): Result<String> {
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

        val streamingBody = object : RequestBody() {
            override fun contentType(): MediaType? = mimeType.toMediaTypeOrNull()

            override fun contentLength(): Long = if (resolvedSize > 0L) resolvedSize else -1L

            override fun writeTo(sink: BufferedSink) {
                val rawInput = openStreamForUri(context, fileUri)
                    ?: throw IOException("Cannot read selected file. Please re-select the file.")

                val buffer = ByteArray(STREAM_BUFFER_SIZE)
                var totalSent = 0L
                val startMs = System.currentTimeMillis()
                var lastReportMs = 0L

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
            .header("X-File-Mime", mimeType)
            .header("X-Sender-Name", encodedSender)
            .build()

        val call = uploadClient.newCall(request)
        activeCalls[taskId] = call

        return try {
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
            Log.w(TAG, "HTTP fallback upload failed for $fileName to $cleanIp: ${e.message}")
            Result.failure(e)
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
        private const val MULTI_STREAM_THRESHOLD_BYTES = 4L * 1024L * 1024L
        private const val PARALLEL_STREAM_COUNT = 3
        private const val SOCKET_SINGLE_SND_BUF = 4 * 1024 * 1024
        private const val SOCKET_MULTI_SND_BUF = 2 * 1024 * 1024
        private const val TURBO_PROBE_TIMEOUT_MS = 1800
    }
}

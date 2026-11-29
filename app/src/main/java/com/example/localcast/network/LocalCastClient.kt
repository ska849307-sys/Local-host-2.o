package com.example.localcast.network

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.localcast.model.MediaFolder
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.storage.DownloadSpeedTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

data class DiscoveredServer(
    val name: String,
    val ip: String,
    val port: Int = 8080,
    val fileCount: Int = 0
)

data class PairRequestSendResult(
    val success: Boolean,
    val requestId: String,
    val message: String
)

data class PairStatusResult(
    val requestId: String,
    val status: String, // "PENDING", "APPROVED", "DECLINED"
    val token: String = "",
    val deviceName: String = ""
)

class LocalCastClient(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val downloadClient = OkHttpClient.Builder()
        .dispatcher(Dispatcher().apply {
            maxRequests = 32
            maxRequestsPerHost = 12
        })
        .connectionPool(ConnectionPool(8, 2, TimeUnit.MINUTES))
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(0, TimeUnit.MILLISECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val fastProbeClient = OkHttpClient.Builder()
        .connectTimeout(650, TimeUnit.MILLISECONDS)
        .readTimeout(800, TimeUnit.MILLISECONDS)
        .build()

    suspend fun fetchDeviceInfo(host: String, port: Int): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val url = "http://$host:$port/api/v1/device"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    JSONObject(body)
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun discoverLocalPhones(port: Int = 8080): List<DiscoveredServer> = withContext(Dispatchers.IO) {
        val primaryIp = LocalNetworkManager.getPrimaryIpAddress()
        val baseSubnet = if (primaryIp.contains(".")) {
            primaryIp.substringBeforeLast(".") + "."
        } else "192.168.1."

        val targetIps = mutableSetOf<String>()
        // 1. DHCP Gateway from WifiManager (Direct IP of the phone hotspot host)
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
            val dhcpInfo = wifiManager?.dhcpInfo
            if (dhcpInfo != null && dhcpInfo.gateway != 0) {
                val gw = dhcpInfo.gateway
                val gwIp = "${gw and 0xff}.${(gw shr 8) and 0xff}.${(gw shr 16) and 0xff}.${(gw shr 24) and 0xff}"
                if (gwIp != "0.0.0.0") {
                    targetIps.add(gwIp)
                }
            }
        } catch (_: Exception) {}

        // 2. Gateway and standard Android & iOS Hotspot Host IPs
        targetIps.add("${baseSubnet}1")
        targetIps.add("192.168.43.1")
        for (i in 1..10) targetIps.add("192.168.43.$i")
        targetIps.add("192.168.44.1")
        targetIps.add("192.168.49.1")
        targetIps.add("192.168.50.1")
        targetIps.add("172.20.10.1")
        targetIps.add("192.168.1.1")
        targetIps.add("192.168.0.1")
        targetIps.add("10.0.2.2")
        targetIps.add("127.0.0.1")

        // 3. Scan local subnet around TV's IP address
        for (i in 1..254) {
            targetIps.add("$baseSubnet$i")
        }
        targetIps.remove(primaryIp)

        coroutineScope {
            val jobs = targetIps.map { ip ->
                async {
                    try {
                        val url = "http://$ip:$port/api/v1/device"
                        val req = Request.Builder().url(url).build()
                        fastProbeClient.newCall(req).execute().use { resp ->
                            if (resp.isSuccessful) {
                                val body = resp.body?.string() ?: ""
                                val json = JSONObject(body)
                                val name = json.optString("deviceName", "Phone")
                                val count = json.optInt("authorizedFiles", 0)
                                DiscoveredServer(name = name, ip = ip, port = port, fileCount = count)
                            } else null
                        }
                    } catch (_: Exception) {
                        null
                    }
                }
            }
            jobs.awaitAll().filterNotNull()
        }
    }

    suspend fun ping(host: String, port: Int): Pair<Boolean, Long> = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val url = "http://$host:$port/api/v1/diagnostics/ping"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val elapsed = System.currentTimeMillis() - start
                Pair(response.isSuccessful, elapsed)
            }
        } catch (_: Exception) {
            Pair(false, -1L)
        }
    }

    data class KeepAliveStatus(
        val isAlive: Boolean,
        val catalogVersion: Long = -1L,
        val authorizedFiles: Int = -1
    )

    suspend fun fetchKeepAliveStatus(host: String, port: Int, token: String): KeepAliveStatus = withContext(Dispatchers.IO) {
        try {
            val url = if (token.isNotBlank()) {
                "http://$host:$port/api/v1/keepalive?token=${Uri.encode(token)}"
            } else {
                "http://$host:$port/api/v1/diagnostics/ping"
            }
            val request = Request.Builder()
                .url(url)
                .header("Connection", "close")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext KeepAliveStatus(isAlive = false)
                }
                val bodyStr = response.body?.string().orEmpty()
                val json = try { JSONObject(bodyStr) } catch (_: Exception) { null }
                KeepAliveStatus(
                    isAlive = true,
                    catalogVersion = json?.optLong("catalogVersion", -1L) ?: -1L,
                    authorizedFiles = json?.optInt("authorizedFiles", -1) ?: -1
                )
            }
        } catch (_: Exception) {
            KeepAliveStatus(isAlive = false)
        }
    }

    suspend fun sendKeepAlive(host: String, port: Int, token: String): Boolean {
        return fetchKeepAliveStatus(host, port, token).isAlive
    }

    suspend fun pairWithPin(
        host: String,
        port: Int,
        pin: String,
        clientName: String = "Android TV"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "http://$host:$port/api/v1/pair"
            val json = JSONObject().apply {
                put("pin", pin)
                put("clientName", clientName)
            }
            val body = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url(url).post(body).build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                val respJson = JSONObject(bodyStr)
                if (response.isSuccessful && respJson.optBoolean("success", false)) {
                    Result.success(respJson.getString("token"))
                } else {
                    Result.failure(Exception(respJson.optString("message", "Pairing failed. Check PIN.")))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPairRequest(
        host: String,
        port: Int,
        clientName: String = "Android TV"
    ): PairRequestSendResult = withContext(Dispatchers.IO) {
        try {
            val url = "http://$host:$port/api/v1/pair-request"
            val json = JSONObject().apply {
                put("clientName", clientName)
            }
            val body = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url(url).post(body).build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                val respJson = JSONObject(bodyStr)
                if (response.isSuccessful && respJson.optBoolean("success", false)) {
                    PairRequestSendResult(
                        success = true,
                        requestId = respJson.optString("requestId", ""),
                        message = respJson.optString("message", "Request sent")
                    )
                } else {
                    PairRequestSendResult(
                        success = false,
                        requestId = "",
                        message = respJson.optString("message", "Failed to send pair request")
                    )
                }
            }
        } catch (e: Exception) {
            PairRequestSendResult(
                success = false,
                requestId = "",
                message = e.message ?: "Network unreachable"
            )
        }
    }

    suspend fun checkPairStatus(
        host: String,
        port: Int,
        requestId: String
    ): PairStatusResult = withContext(Dispatchers.IO) {
        try {
            val url = "http://$host:$port/api/v1/pair-status?requestId=$requestId"
            val request = Request.Builder().url(url).build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                val respJson = JSONObject(bodyStr)
                PairStatusResult(
                    requestId = respJson.optString("requestId", requestId),
                    status = respJson.optString("status", "PENDING"),
                    token = respJson.optString("token", ""),
                    deviceName = respJson.optString("deviceName", "")
                )
            }
        } catch (_: Exception) {
            PairStatusResult(
                requestId = requestId,
                status = "PENDING"
            )
        }
    }

    suspend fun fetchMedia(
        host: String,
        port: Int,
        token: String,
        category: String? = null
    ): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        try {
            val urlBuilder = StringBuilder("http://$host:$port/api/v1/media?token=$token")
            if (!category.isNullOrBlank()) {
                urlBuilder.append("&category=$category")
            }
            val request = Request.Builder().url(urlBuilder.toString()).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: Unauthorized or unreachable"))
                }
                val bodyStr = response.body?.string() ?: ""
                val json = JSONObject(bodyStr)
                val array = json.getJSONArray("media")
                val items = mutableListOf<MediaItem>()
                for (i in 0 until array.length()) {
                    try {
                        val obj = array.getJSONObject(i)
                        val id = obj.optString("id", java.util.UUID.randomUUID().toString())
                        val typeStr = obj.optString("type", "VIDEO")
                        val type = try { MediaType.valueOf(typeStr) } catch (_: Exception) { MediaType.VIDEO }
                        val encodedId = Uri.encode(id)
                        val encodedToken = Uri.encode(token)
                        val rawThumb = obj.optString("thumbnailUri", "")
                        val fullThumbnailUri = when {
                            rawThumb.startsWith("http://") || rawThumb.startsWith("https://") -> rawThumb
                            rawThumb.startsWith("/api/v1/thumbnail/") -> "http://$host:$port/api/v1/thumbnail/$encodedId?token=$encodedToken"
                            rawThumb.startsWith("/") -> "http://$host:$port$rawThumb?token=$encodedToken"
                            rawThumb.isNotEmpty() && !rawThumb.startsWith("content://") -> "http://$host:$port/$rawThumb?token=$encodedToken"
                            else -> "http://$host:$port/api/v1/thumbnail/$encodedId?token=$encodedToken"
                        }
                        items.add(
                            MediaItem(
                                id = id,
                                name = obj.optString("name", "Media $id"),
                                type = type,
                                sizeBytes = obj.optLong("sizeBytes", 0L),
                                durationMs = obj.optLong("durationMs", 0L),
                                resolution = obj.optString("resolution", ""),
                                mimeType = obj.optString("mimeType", "video/mp4"),
                                folderName = obj.optString("folderName", "Shared"),
                                thumbnailUri = fullThumbnailUri,
                                contentUri = "http://$host:$port/api/v1/stream/$encodedId?token=$encodedToken",
                                format = obj.optString("format", ""),
                                artist = obj.optString("artist", ""),
                                album = obj.optString("album", "")
                            )
                        )
                    } catch (_: Exception) {}
                }
                Result.success(items)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testByteRange(
        host: String,
        port: Int,
        token: String,
        mediaId: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "http://$host:$port/api/v1/stream/${Uri.encode(mediaId)}?token=${Uri.encode(token)}"
            val request = Request.Builder()
                .url(url)
                .addHeader("Range", "bytes=0-1023")
                .build()
            client.newCall(request).execute().use { resp ->
                resp.code == 206 && resp.header("Content-Range") != null
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun sanitizeFileName(name: String): String {
        val clean = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        val hasExt = clean.contains('.') && clean.substringAfterLast('.').length in 2..4
        return if (hasExt) clean else "$clean.mp4"
    }

    private data class RangeProbeResult(
        val supportsRanges: Boolean,
        val totalLength: Long
    )

    private fun probeHttpRangeSupport(url: String): RangeProbeResult {
        // Probe with 1-byte Range request (most reliable across NanoHTTPD and all HTTP servers)
        try {
            val rangeReq = Request.Builder()
                .url(url)
                .header("Range", "bytes=0-0")
                .header("Accept-Encoding", "identity")
                .header("Connection", "close")
                .build()
            downloadClient.newCall(rangeReq).execute().use { resp ->
                if (resp.code == 206) {
                    val contentRange = resp.header("Content-Range") ?: ""
                    val total = contentRange.substringAfter("/", "").trim().toLongOrNull() ?: -1L
                    if (total > 0L) {
                        return RangeProbeResult(supportsRanges = true, totalLength = total)
                    }
                } else if (resp.isSuccessful) {
                    val len = resp.body?.contentLength() ?: -1L
                    val acceptsRanges = resp.header("Accept-Ranges")?.equals("bytes", ignoreCase = true) == true
                    if (len > 0L) {
                        return RangeProbeResult(supportsRanges = acceptsRanges, totalLength = len)
                    }
                }
            }
        } catch (_: Exception) {}
        return RangeProbeResult(supportsRanges = false, totalLength = -1L)
    }

    /**
     * High-speed HTTP video download using 4 concurrent byte-range connections (when server supports
     * RFC 7233 ranges and file >= 4 MB) with 2 MB sequential write coalescing into FileChannel,
     * falling back seamlessly to a 512 KB / 2 MB buffered single-stream download.
     * Reports TRUE real-time save speed based on bytes actually written to storage.
     */
    private suspend fun downloadHttpFast(
        url: String,
        tempPartFile: File,
        knownTotalLength: Long,
        speedTracker: DownloadSpeedTracker,
        onProgress: (bytesWritten: Long, totalBytes: Long, realBytesPerSec: Long) -> Unit
    ): Pair<Boolean, String?> = coroutineScope {
        val probe = probeHttpRangeSupport(url)
        val totalLength = when {
            probe.totalLength > 0L -> probe.totalLength
            knownTotalLength > 0L -> knownTotalLength
            else -> -1L
        }

        // Parallel 4-stream download for files >= 4 MB when Range requests are supported
        if (probe.supportsRanges && totalLength >= 4L * 1024L * 1024L) {
            val workerCount = if (totalLength >= 12L * 1024L * 1024L) 4 else 2
            val chunkSize = (totalLength + workerCount - 1L) / workerCount
            val bytesWritten = AtomicLong(0L)
            speedTracker.reset()

            try {
                RandomAccessFile(tempPartFile, "rw").use { raf ->
                    raf.setLength(totalLength)
                    val channel = raf.channel

                    val progressJob = launch(Dispatchers.IO) {
                        while (isActive) {
                            delay(250L)
                            val written = bytesWritten.get()
                            val realSpeed = speedTracker.record(written)
                            onProgress(written, totalLength, realSpeed)
                        }
                    }

                    try {
                        val workerJobs = (0 until workerCount).map { idx ->
                            val rangeStart = idx * chunkSize
                            val rangeEnd = ((idx + 1) * chunkSize - 1L).coerceAtMost(totalLength - 1L)
                            async(Dispatchers.IO) {
                                if (rangeStart > rangeEnd) return@async
                                var currentOffset = rangeStart
                                var attempt = 0
                                val readBuf = ByteArray(512 * 1024)
                                // Coalesce writes into 2 MB sequential blocks for blazing SD Card & eMMC throughput
                                val writeCoalesceSize = 2 * 1024 * 1024
                                val writeBuf = ByteArray(writeCoalesceSize)
                                var bufferedLen = 0
                                var flushOffset = currentOffset

                                fun flushCoalesced() {
                                    if (bufferedLen <= 0) return
                                    val bb = ByteBuffer.wrap(writeBuf, 0, bufferedLen)
                                    var pos = flushOffset
                                    while (bb.hasRemaining()) {
                                        val w = channel.write(bb, pos)
                                        if (w <= 0) break
                                        pos += w
                                    }
                                    bytesWritten.addAndGet(bufferedLen.toLong())
                                    flushOffset += bufferedLen
                                    bufferedLen = 0
                                }

                                while (currentOffset <= rangeEnd) {
                                    attempt++
                                    try {
                                        val req = Request.Builder()
                                            .url(url)
                                            .header("Range", "bytes=$currentOffset-$rangeEnd")
                                            .header("Accept-Encoding", "identity")
                                            .header("Connection", "close")
                                            .build()
                                        downloadClient.newCall(req).execute().use { resp ->
                                            if (currentOffset > 0L && resp.code != 206) {
                                                throw java.io.IOException("Server ignored Range header (HTTP ${resp.code})")
                                            }
                                            if (resp.code != 206 && resp.code != 200) {
                                                throw java.io.IOException("HTTP ${resp.code}: ${resp.message}")
                                            }
                                            val body = resp.body ?: throw java.io.IOException("Empty response body")
                                            val input = body.byteStream()
                                            var read = 0
                                            while (currentOffset <= rangeEnd && input.read(readBuf).also { read = it } != -1) {
                                                val remainingInChunk = (rangeEnd - currentOffset + 1L)
                                                val usable = read.toLong().coerceAtMost(remainingInChunk).toInt()
                                                if (usable <= 0) break
                                                var srcPos = 0
                                                while (srcPos < usable) {
                                                    val space = writeCoalesceSize - bufferedLen
                                                    val copyLen = (usable - srcPos).coerceAtMost(space)
                                                    System.arraycopy(readBuf, srcPos, writeBuf, bufferedLen, copyLen)
                                                    bufferedLen += copyLen
                                                    srcPos += copyLen
                                                    if (bufferedLen >= writeCoalesceSize) {
                                                        flushCoalesced()
                                                    }
                                                }
                                                currentOffset += usable
                                            }
                                            flushCoalesced()
                                        }
                                    } catch (e: Exception) {
                                        flushCoalesced()
                                        if (attempt >= 3) throw e
                                        delay(300L * attempt)
                                    }
                                }
                            }
                        }
                        workerJobs.awaitAll()
                        channel.force(false)
                    } finally {
                        progressJob.cancel()
                    }
                }

                val finalWritten = bytesWritten.get().coerceAtLeast(tempPartFile.length())
                val finalSpeed = speedTracker.record(finalWritten)
                onProgress(finalWritten, totalLength, finalSpeed)
                if (tempPartFile.exists() && tempPartFile.length() == totalLength) {
                    return@coroutineScope Pair(true, null)
                }
            } catch (e: Exception) {
                Log.w("LocalCastClient", "Parallel range download failed, falling back to single stream: ${e.message}")
                if (tempPartFile.exists()) tempPartFile.delete()
            }
        }

        // Single-stream turbo fallback (512 KB read buffer + 2 MB BufferedOutputStream)
        try {
            speedTracker.reset()
            val request = Request.Builder()
                .url(url)
                .header("Accept-Encoding", "identity")
                .header("Connection", "close")
                .build()
            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@coroutineScope Pair(false, "HTTP ${response.code}: ${response.message}")
                }
                val body = response.body ?: return@coroutineScope Pair(false, "Empty download body")
                val resolvedTotal = body.contentLength().takeIf { it > 0L } ?: totalLength.coerceAtLeast(1L)
                BufferedOutputStream(FileOutputStream(tempPartFile), 2 * 1024 * 1024).use { output ->
                    val buffer = ByteArray(512 * 1024)
                    var downloaded = 0L
                    var lastEmitTime = System.currentTimeMillis()
                    val input = body.byteStream()
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmitTime >= 250L || downloaded >= resolvedTotal) {
                            lastEmitTime = now
                            val realSpeed = speedTracker.record(downloaded, now)
                            onProgress(downloaded, resolvedTotal, realSpeed)
                        }
                    }
                    output.flush()
                    val endNow = System.currentTimeMillis()
                    onProgress(downloaded, resolvedTotal, speedTracker.record(downloaded, endNow))
                }
                if (tempPartFile.exists() && tempPartFile.length() > 0L) {
                    return@coroutineScope Pair(true, null)
                }
                return@coroutineScope Pair(false, "Downloaded file was empty")
            }
        } catch (e: Exception) {
            Log.w("LocalCastClient", "Single-stream HTTP download failed: ${e.message}")
            return@coroutineScope Pair(false, e.message)
        }
    }

    suspend fun downloadMediaFile(
        host: String,
        port: Int,
        token: String,
        item: MediaItem,
        sourceUri: String? = null,
        targetDirectory: File? = null,
        onProgress: (bytesDownloaded: Long, totalBytes: Long, realBytesPerSec: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val sanitizedName = sanitizeFileName(item.name)

            // Use explicit chosen storage (SD Card or Internal Storage), or default to app external Movies
            val targetDir = when {
                targetDirectory != null -> targetDirectory.apply { mkdirs() }
                else -> {
                    val externalMovies = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                    if (externalMovies != null) {
                        File(externalMovies, "LocalCast").apply { mkdirs() }
                    } else {
                        File(context.filesDir, "downloads").apply { mkdirs() }
                    }
                }
            }
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            if (!targetDir.exists() || !targetDir.canWrite()) {
                return@withContext Result.failure(Exception("Selected storage is not writable. Please check SD Card or try Internal Storage."))
            }

            val targetFile = File(targetDir, sanitizedName)
            val tempPartFile = File(targetDir, "${sanitizedName}.part_${System.currentTimeMillis()}")

            var downloadSuccess = false
            var totalLength = if (item.sizeBytes > 0L) item.sizeBytes else 0L
            var lastFailureError: String? = null
            val speedTracker = DownloadSpeedTracker()

            val candidateUri = sourceUri?.takeIf { it.isNotBlank() } ?: item.contentUri ?: ""

            // 1. If candidate is direct HTTP or HTTPS network stream URL (Turbo multi-stream / buffered)
            if (candidateUri.startsWith("http://") || candidateUri.startsWith("https://")) {
                val (ok, err) = downloadHttpFast(
                    url = candidateUri,
                    tempPartFile = tempPartFile,
                    knownTotalLength = totalLength,
                    speedTracker = speedTracker,
                    onProgress = onProgress
                )
                downloadSuccess = ok
                if (!ok && err != null) lastFailureError = err
            }

            // 2. Try phone HTTP streaming endpoint if connected to phone
            if (!downloadSuccess && host.isNotEmpty() && port > 0) {
                val url = "http://$host:$port/api/v1/stream/${Uri.encode(item.id)}?token=${Uri.encode(token)}"
                if (url != candidateUri) {
                    val (ok, err) = downloadHttpFast(
                        url = url,
                        tempPartFile = tempPartFile,
                        knownTotalLength = totalLength,
                        speedTracker = speedTracker,
                        onProgress = onProgress
                    )
                    downloadSuccess = ok
                    if (!ok && err != null) lastFailureError = err
                }
            }

            // 3. If candidate or item contentUri is Android content:// URI (Media Provider, SAF, Photo Picker)
            val contentUriToTry = listOf(candidateUri, item.contentUri ?: "").firstOrNull { it.startsWith("content://") }
            if (!downloadSuccess && contentUriToTry != null) {
                try {
                    val uri = Uri.parse(contentUriToTry)
                    val input = context.contentResolver.openInputStream(uri)
                    if (input != null) {
                        val pfd = try { context.contentResolver.openFileDescriptor(uri, "r") } catch (_: Exception) { null }
                        val pfdSize = pfd?.statSize ?: 0L
                        if (pfdSize > 0L) totalLength = pfdSize
                        pfd?.close()

                        speedTracker.reset()
                        var lastEmitTime = System.currentTimeMillis()
                        input.use { inStream ->
                            BufferedOutputStream(FileOutputStream(tempPartFile), 2 * 1024 * 1024).use { outStream ->
                                val buffer = ByteArray(512 * 1024)
                                var downloaded = 0L
                                var read: Int
                                while (inStream.read(buffer).also { read = it } != -1) {
                                    outStream.write(buffer, 0, read)
                                    downloaded += read
                                    val now = System.currentTimeMillis()
                                    if (now - lastEmitTime >= 200L || (totalLength > 0L && downloaded >= totalLength)) {
                                        lastEmitTime = now
                                        val realSpeed = speedTracker.record(downloaded, now)
                                        onProgress(downloaded, totalLength.coerceAtLeast(downloaded), realSpeed)
                                    }
                                }
                                outStream.flush()
                                val endNow = System.currentTimeMillis()
                                onProgress(downloaded, totalLength.coerceAtLeast(downloaded), speedTracker.record(downloaded, endNow))
                            }
                        }
                        if (tempPartFile.exists() && tempPartFile.length() > 0) {
                            downloadSuccess = true
                        }
                    }
                } catch (e: Exception) {
                    lastFailureError = e.message
                    Log.w("LocalCastClient", "Direct content URI copy attempt failed: ${e.message}")
                }
            }

            // 4. If candidate or item contentUri is direct local filesystem file
            val fileUriToTry = listOf(candidateUri, item.contentUri ?: "").firstOrNull {
                it.startsWith("file://") || (it.isNotBlank() && it.startsWith("/") && File(it).exists())
            }
            if (!downloadSuccess && fileUriToTry != null) {
                try {
                    val filePath = if (fileUriToTry.startsWith("file://")) Uri.parse(fileUriToTry).path ?: "" else fileUriToTry
                    val sourceFile = File(filePath)
                    if (sourceFile.exists() && sourceFile.isFile && sourceFile.length() > 0) {
                        totalLength = sourceFile.length()
                        speedTracker.reset()
                        var lastEmitTime = System.currentTimeMillis()
                        FileInputStream(sourceFile).use { inStream ->
                            BufferedOutputStream(FileOutputStream(tempPartFile), 2 * 1024 * 1024).use { outStream ->
                                val buffer = ByteArray(512 * 1024)
                                var downloaded = 0L
                                var read: Int
                                while (inStream.read(buffer).also { read = it } != -1) {
                                    outStream.write(buffer, 0, read)
                                    downloaded += read
                                    val now = System.currentTimeMillis()
                                    if (now - lastEmitTime >= 200L || downloaded >= totalLength) {
                                        lastEmitTime = now
                                        val realSpeed = speedTracker.record(downloaded, now)
                                        onProgress(downloaded, totalLength, realSpeed)
                                    }
                                }
                                outStream.flush()
                                val endNow = System.currentTimeMillis()
                                onProgress(downloaded, totalLength, speedTracker.record(downloaded, endNow))
                            }
                        }
                        if (tempPartFile.exists() && tempPartFile.length() > 0) {
                            downloadSuccess = true
                        }
                    }
                } catch (e: Exception) {
                    lastFailureError = e.message
                    Log.w("LocalCastClient", "Direct local file copy attempt failed: ${e.message}")
                }
            }

            if (!downloadSuccess || !tempPartFile.exists() || tempPartFile.length() == 0L) {
                if (tempPartFile.exists()) tempPartFile.delete()
                return@withContext Result.failure(Exception(lastFailureError ?: "Could not download video file. Please check connection."))
            }

            // Atomic rename from .part to final file
            if (targetFile.exists()) {
                targetFile.delete()
            }
            val renamed = tempPartFile.renameTo(targetFile)
            val finalFile = if (renamed && targetFile.exists()) {
                targetFile
            } else {
                tempPartFile.copyTo(targetFile, overwrite = true)
                tempPartFile.delete()
                targetFile
            }

            // Also make accessible to VLC / Gallery via MediaScanner
            try {
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(finalFile.absolutePath),
                    arrayOf(item.mimeType.ifEmpty { "video/mp4" })
                ) { path, uri ->
                    Log.d("LocalCastClient", "MediaScanner indexed: $path -> $uri")
                }
            } catch (_: Exception) {}

            if (finalFile.exists() && finalFile.length() > 0) {
                Result.success(finalFile)
            } else {
                Result.failure(Exception("Failed to finalize downloaded video file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

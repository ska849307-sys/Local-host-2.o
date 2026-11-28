package com.example.localcast.transfer

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * High-speed streaming HTTP client that sends any file (Video, APK, Photo, Music, Document, ZIP)
 * from Mobile to Android TV's persistent TvRemoteServer (port 8088) over local Wi-Fi / Hotspot.
 */
class MobileFileShareClient {

    private val uploadClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(0, TimeUnit.SECONDS) // Unlimited for multi-GB videos
        .callTimeout(0, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private val scanClient = OkHttpClient.Builder()
        .connectTimeout(420, TimeUnit.MILLISECONDS)
        .readTimeout(550, TimeUnit.MILLISECONDS)
        .writeTimeout(420, TimeUnit.MILLISECONDS)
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

        val streamingBody = object : RequestBody() {
            override fun contentType(): MediaType? =
                (mimeType.ifBlank { "application/octet-stream" }).toMediaTypeOrNull()

            override fun contentLength(): Long = if (resolvedSize > 0L) resolvedSize else -1L

            override fun writeTo(sink: BufferedSink) {
                val input = openStreamForUri(context, fileUri)
                    ?: throw IOException("Cannot read selected file. Please re-select the file.")

                val buffer = ByteArray(64 * 1024)
                var totalSent = 0L
                val startMs = System.currentTimeMillis()
                var lastReportMs = 0L

                input.use { stream ->
                    while (true) {
                        val read = stream.read(buffer)
                        if (read == -1) break
                        sink.write(buffer, 0, read)
                        totalSent += read

                        val now = System.currentTimeMillis()
                        if (now - lastReportMs >= 140L) {
                            lastReportMs = now
                            val elapsedSec = ((now - startMs).coerceAtLeast(1L)) / 1000.0
                            val speed = (totalSent / elapsedSec).toLong()
                            onProgress(totalSent, speed)
                        }
                    }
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
        }
    }

    /**
     * Rapidly scans the local Wi-Fi / Hotspot /24 subnet on port 8088 for Android TVs
     * running LocalCast (TvRemoteServer). Completes in ~1-2 seconds.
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
        val batches = candidates.toList().chunked(36)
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
    }
}

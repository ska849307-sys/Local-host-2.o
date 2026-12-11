package com.example.localcast.transfer

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.Locale
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Thread-safe singleton bridge between TvRemoteServer / TvTurboTransferServer
 * and the Android TV UI. Uses pipelined async disk writing and parallel positional
 * FileChannel writes so multi-gigabyte videos and APKs transfer at full Wi-Fi speed.
 */
object TvFileTransferHub {

    private const val TAG = "TvFileTransferHub"
    private const val PREFS_NAME = "localcast_tv_received_files"
    private const val KEY_FILES_JSON = "received_files_json"
    private const val FOLDER_SUBDIR = "LocalCast"
    private const val BUFFER_SIZE = 512 * 1024
    private const val DISK_WRITE_BUFFER_SIZE = 2 * 1024 * 1024
    private const val PIPELINE_QUEUE_DEPTH = 8

    private class PipelinedChunk(val data: ByteArray, val length: Int) {
        companion object {
            val EOF = PipelinedChunk(ByteArray(0), -1)
        }
    }

    private class MultiStreamSession(
        val id: String,
        val safeName: String,
        val resolvedMime: String,
        val category: SharedFileCategory,
        val senderName: String,
        val expectedSizeBytes: Long,
        val savedLabel: String,
        val mediaStoreUri: Uri?,
        val directFile: File?,
        val pfd: ParcelFileDescriptor?,
        val raf: RandomAccessFile?,
        val channel: FileChannel,
        val startTimeMs: Long = System.currentTimeMillis()
    ) {
        val receivedBytes = AtomicLong(0L)
        val lastUiEmitMs = AtomicLong(0L)
        val lastWindowTimeMs = AtomicLong(startTimeMs)
        val lastWindowBytes = AtomicLong(0L)

        fun closeQuietly() {
            try { channel.force(false) } catch (_: Exception) {}
            try { channel.close() } catch (_: Exception) {}
            try { pfd?.close() } catch (_: Exception) {}
            try { raf?.close() } catch (_: Exception) {}
        }
    }

    private val multiSessions = ConcurrentHashMap<String, MultiStreamSession>()

    private val _receivedFiles = MutableStateFlow<List<TvReceivedFile>>(emptyList())
    val receivedFiles: StateFlow<List<TvReceivedFile>> = _receivedFiles.asStateFlow()

    private val _incomingTransfer = MutableStateFlow<TvIncomingTransferProgress?>(null)
    val incomingTransfer: StateFlow<TvIncomingTransferProgress?> = _incomingTransfer.asStateFlow()

    @Volatile
    private var loadedOnce = false

    fun loadReceivedFiles(context: Context): List<TvReceivedFile> {
        val appCtx = context.applicationContext
        val merged = linkedMapOf<String, TvReceivedFile>()

        // 1. Restore saved metadata from SharedPreferences (verifying each URI/file still exists)
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_FILES_JSON, null)
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val file = TvReceivedFile(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        sizeBytes = obj.optLong("sizeBytes", 0L),
                        mimeType = obj.optString("mimeType", "application/octet-stream"),
                        category = try {
                            SharedFileCategory.valueOf(obj.optString("category", "DOCUMENT"))
                        } catch (_: Exception) {
                            SharedFileCategory.detect(obj.optString("name"))
                        },
                        contentUri = obj.optString("contentUri"),
                        filePath = obj.optString("filePath"),
                        savedLocationLabel = obj.optString("savedLocationLabel", "Downloads/LocalCast"),
                        senderName = obj.optString("senderName", "Mobile Phone"),
                        receivedAt = obj.optLong("receivedAt", System.currentTimeMillis())
                    )
                    if (file.id.isNotBlank() && doesEntryExist(appCtx, file)) {
                        merged[file.contentUri.ifBlank { file.id }] = file
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error loading saved received files: ${e.message}")
            }
        }

        // 2. Also scan app-private Downloads/LocalCast directory so nothing is ever lost
        scanLocalDirectory(getAppDownloadsDir(appCtx), "App Downloads/LocalCast", merged)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            try {
                val pubDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    FOLDER_SUBDIR
                )
                scanLocalDirectory(pubDir, "Downloads/LocalCast", merged)
            } catch (_: Exception) {}
        }

        val sorted = merged.values.sortedByDescending { it.receivedAt }
        _receivedFiles.value = sorted
        loadedOnce = true
        persistList(appCtx, sorted)
        return sorted
    }

    private fun ensureLoaded(context: Context) {
        if (!loadedOnce) {
            loadReceivedFiles(context)
        }
    }

    private fun scanLocalDirectory(
        dir: File,
        label: String,
        target: MutableMap<String, TvReceivedFile>
    ) {
        if (!dir.exists() || !dir.isDirectory) return
        val children = dir.listFiles() ?: return
        for (f in children) {
            if (!f.isFile || f.length() <= 0L || f.name.endsWith(".tmp")) continue
            val uriStr = Uri.fromFile(f).toString()
            if (target.values.none { it.filePath == f.absolutePath || it.contentUri == uriStr }) {
                val mime = guessMimeType(f.name)
                target[uriStr] = TvReceivedFile(
                    id = "tv_rx_${f.absolutePath.hashCode()}_${f.lastModified()}",
                    name = f.name,
                    sizeBytes = f.length(),
                    mimeType = mime,
                    category = SharedFileCategory.detect(f.name, mime),
                    contentUri = uriStr,
                    filePath = f.absolutePath,
                    savedLocationLabel = label,
                    senderName = "Mobile Phone",
                    receivedAt = f.lastModified()
                )
            }
        }
    }

    private fun doesEntryExist(context: Context, item: TvReceivedFile): Boolean {
        if (item.filePath.isNotBlank()) {
            val f = File(item.filePath)
            if (f.exists() && f.length() > 0L) return true
        }
        if (item.contentUri.startsWith("content://")) {
            return try {
                context.contentResolver.openAssetFileDescriptor(Uri.parse(item.contentUri), "r")?.use { true } ?: false
            } catch (_: Exception) {
                false
            }
        }
        if (item.contentUri.startsWith("file://")) {
            val path = Uri.parse(item.contentUri).path ?: return false
            val f = File(path)
            return f.exists() && f.length() > 0L
        }
        return false
    }

    /**
     * Streams raw request bytes from TvRemoteServer directly to TV Downloads storage.
     * Returns the saved TvReceivedFile on success.
     */
    fun receiveIncomingStream(
        context: Context,
        inputStream: InputStream,
        rawFileName: String,
        expectedSizeBytes: Long,
        mimeType: String,
        senderName: String
    ): Result<TvReceivedFile> {
        val appCtx = context.applicationContext
        ensureLoaded(appCtx)

        val safeName = sanitizeFileName(rawFileName)
        val resolvedMime = mimeType.takeIf { it.isNotBlank() && it != "application/octet-stream" }
            ?: guessMimeType(safeName)
        val category = SharedFileCategory.detect(safeName, resolvedMime)
        val transferId = "rx_${System.currentTimeMillis()}_${safeName.hashCode()}"

        _incomingTransfer.value = TvIncomingTransferProgress(
            id = transferId,
            fileName = safeName,
            senderName = senderName.ifBlank { "Mobile Phone" },
            category = category,
            receivedBytes = 0L,
            totalBytes = expectedSizeBytes.coerceAtLeast(0L),
            speedBytesPerSec = 0L
        )

        var mediaStoreUri: Uri? = null
        var directFile: File? = null
        var savedLabel = "Downloads/LocalCast"

        return try {
            val outputStream: OutputStream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val created = createPublicDownloadMediaStoreEntry(appCtx, safeName, resolvedMime)
                if (created != null) {
                    mediaStoreUri = created.first
                    savedLabel = "Downloads/LocalCast"
                    created.second
                } else {
                    val fallback = allocateUniqueFile(getAppDownloadsDir(appCtx), safeName)
                    directFile = fallback
                    savedLabel = "App Downloads/LocalCast"
                    FileOutputStream(fallback)
                }
            } else {
                val pubDir = try {
                    File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        FOLDER_SUBDIR
                    ).apply { mkdirs() }
                } catch (_: Exception) {
                    null
                }
                val chosenDir = if (pubDir != null && pubDir.exists() && pubDir.canWrite()) {
                    savedLabel = "Downloads/LocalCast"
                    pubDir
                } else {
                    savedLabel = "App Downloads/LocalCast"
                    getAppDownloadsDir(appCtx)
                }
                val dest = allocateUniqueFile(chosenDir, safeName)
                directFile = dest
                FileOutputStream(dest)
            }

            var totalRead = 0L
            val startTime = System.currentTimeMillis()
            var lastUiEmit = 0L
            var windowStartMs = startTime
            var windowStartBytes = 0L

            // Decouple network reading from TV disk/FUSE writing using a bounded 4MB async pipeline
            val writeQueue = ArrayBlockingQueue<PipelinedChunk>(PIPELINE_QUEUE_DEPTH)
            val freePool = ArrayBlockingQueue<ByteArray>(PIPELINE_QUEUE_DEPTH + 2).apply {
                repeat(PIPELINE_QUEUE_DEPTH + 2) { offer(ByteArray(BUFFER_SIZE)) }
            }
            val writeError = AtomicReference<Throwable?>(null)

            val writerThread = Thread({
                try {
                    BufferedOutputStream(outputStream, DISK_WRITE_BUFFER_SIZE).use { out ->
                        while (true) {
                            val chunk = writeQueue.take()
                            if (chunk === PipelinedChunk.EOF) break
                            out.write(chunk.data, 0, chunk.length)
                            freePool.offer(chunk.data)
                        }
                        out.flush()
                    }
                } catch (t: Throwable) {
                    writeError.compareAndSet(null, t)
                    try { outputStream.close() } catch (_: Exception) {}
                }
            }, "LocalCast-DiskWriter").apply {
                isDaemon = true
                start()
            }

            try {
                if (expectedSizeBytes > 0L) {
                    var remaining = expectedSizeBytes
                    while (remaining > 0L) {
                        writeError.get()?.let { throw it }
                        val buf = freePool.poll() ?: ByteArray(BUFFER_SIZE)
                        val toRead = minOf(buf.size.toLong(), remaining).toInt()
                        val read = inputStream.read(buf, 0, toRead)
                        if (read == -1) {
                            freePool.offer(buf)
                            break
                        }
                        writeQueue.put(PipelinedChunk(buf, read))
                        totalRead += read
                        remaining -= read

                        val now = System.currentTimeMillis()
                        if (now - lastUiEmit >= 160L) {
                            lastUiEmit = now
                            val winDt = (now - windowStartMs).coerceAtLeast(1L)
                            val speed = if (winDt >= 400L) {
                                val s = ((totalRead - windowStartBytes) * 1000L) / winDt
                                windowStartMs = now
                                windowStartBytes = totalRead
                                s
                            } else {
                                (totalRead * 1000L) / (now - startTime).coerceAtLeast(1L)
                            }
                            _incomingTransfer.value = TvIncomingTransferProgress(
                                id = transferId,
                                fileName = safeName,
                                senderName = senderName.ifBlank { "Mobile Phone" },
                                category = category,
                                receivedBytes = totalRead,
                                totalBytes = expectedSizeBytes,
                                speedBytesPerSec = speed
                            )
                        }
                    }
                } else {
                    while (true) {
                        writeError.get()?.let { throw it }
                        val buf = freePool.poll() ?: ByteArray(BUFFER_SIZE)
                        val read = inputStream.read(buf)
                        if (read == -1) {
                            freePool.offer(buf)
                            break
                        }
                        writeQueue.put(PipelinedChunk(buf, read))
                        totalRead += read

                        val now = System.currentTimeMillis()
                        if (now - lastUiEmit >= 160L) {
                            lastUiEmit = now
                            val speed = (totalRead * 1000L) / (now - startTime).coerceAtLeast(1L)
                            _incomingTransfer.value = TvIncomingTransferProgress(
                                id = transferId,
                                fileName = safeName,
                                senderName = senderName.ifBlank { "Mobile Phone" },
                                category = category,
                                receivedBytes = totalRead,
                                totalBytes = totalRead,
                                speedBytesPerSec = speed
                            )
                        }
                    }
                }
            } finally {
                writeQueue.put(PipelinedChunk.EOF)
                writerThread.join()
            }
            writeError.get()?.let { throw it }

            if (totalRead <= 0L) {
                cleanupFailedDestination(appCtx, mediaStoreUri, directFile)
                val err = "Empty file received"
                _incomingTransfer.value = TvIncomingTransferProgress(
                    id = transferId,
                    fileName = safeName,
                    senderName = senderName.ifBlank { "Mobile Phone" },
                    category = category,
                    receivedBytes = 0L,
                    totalBytes = expectedSizeBytes.coerceAtLeast(0L),
                    speedBytesPerSec = 0L,
                    isFailed = true,
                    errorMessage = err
                )
                return Result.failure(IllegalStateException(err))
            }

            // Finalize MediaStore pending entry on Android 10+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && mediaStoreUri != null) {
                try {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    appCtx.contentResolver.update(mediaStoreUri, values, null, null)
                } catch (e: Exception) {
                    Log.w(TAG, "Could not clear IS_PENDING: ${e.message}")
                }
            }

            val finalUriStr = mediaStoreUri?.toString()
                ?: Uri.fromFile(directFile!!).toString()
            val finalPath = directFile?.absolutePath ?: ""
            val finalName = directFile?.name ?: safeName

            val received = TvReceivedFile(
                id = transferId,
                name = finalName,
                sizeBytes = totalRead,
                mimeType = resolvedMime,
                category = category,
                contentUri = finalUriStr,
                filePath = finalPath,
                savedLocationLabel = savedLabel,
                senderName = senderName.ifBlank { "Mobile Phone" },
                receivedAt = System.currentTimeMillis()
            )

            val updatedList = listOf(received) + _receivedFiles.value.filter { it.id != received.id }
            _receivedFiles.value = updatedList
            persistList(appCtx, updatedList)

            val elapsedSec = ((System.currentTimeMillis() - startTime).coerceAtLeast(1L)) / 1000.0
            val avgSpeed = (totalRead / elapsedSec).toLong()
            _incomingTransfer.value = TvIncomingTransferProgress(
                id = transferId,
                fileName = finalName,
                senderName = senderName.ifBlank { "Mobile Phone" },
                category = category,
                receivedBytes = totalRead,
                totalBytes = totalRead,
                speedBytesPerSec = avgSpeed,
                isCompleted = true,
                receivedFile = received
            )

            Log.i(TAG, "Received file '$finalName' (${formatFileSizeBytes(totalRead)}) -> $savedLabel")
            Result.success(received)
        } catch (e: Exception) {
            Log.e(TAG, "Error receiving file '$safeName': ${e.message}", e)
            cleanupFailedDestination(appCtx, mediaStoreUri, directFile)
            _incomingTransfer.value = TvIncomingTransferProgress(
                id = transferId,
                fileName = safeName,
                senderName = senderName.ifBlank { "Mobile Phone" },
                category = category,
                receivedBytes = 0L,
                totalBytes = expectedSizeBytes.coerceAtLeast(0L),
                speedBytesPerSec = 0L,
                isFailed = true,
                errorMessage = e.message ?: "Receive failed"
            )
            Result.failure(e)
        }
    }

    /**
     * Opens a random-access FileChannel session so 3 parallel TCP streams can write
     * disjoint file ranges simultaneously via thread-safe positional FileChannel.write().
     * Returns sessionId on success, or null if random-access destination isn't supported.
     */
    fun beginMultiStreamSession(
        context: Context,
        rawFileName: String,
        expectedSizeBytes: Long,
        mimeType: String,
        senderName: String
    ): String? {
        if (expectedSizeBytes <= 0L) return null
        val appCtx = context.applicationContext
        ensureLoaded(appCtx)

        val safeName = sanitizeFileName(rawFileName)
        val resolvedMime = mimeType.takeIf { it.isNotBlank() && it != "application/octet-stream" }
            ?: guessMimeType(safeName)
        val category = SharedFileCategory.detect(safeName, resolvedMime)
        val sessionId = "ms_${System.currentTimeMillis()}_${safeName.hashCode()}"

        var mediaStoreUri: Uri? = null
        var directFile: File? = null
        var pfd: ParcelFileDescriptor? = null
        var raf: RandomAccessFile? = null
        var savedLabel = "Downloads/LocalCast"

        return try {
            val channel: FileChannel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val created = createPublicDownloadMediaStorePfd(appCtx, safeName, resolvedMime)
                if (created != null) {
                    mediaStoreUri = created.first
                    pfd = created.second
                    savedLabel = "Downloads/LocalCast"
                    FileOutputStream(pfd.fileDescriptor).channel
                } else {
                    val fallback = allocateUniqueFile(getAppDownloadsDir(appCtx), safeName)
                    directFile = fallback
                    savedLabel = "App Downloads/LocalCast"
                    raf = RandomAccessFile(fallback, "rw").apply { setLength(expectedSizeBytes) }
                    raf.channel
                }
            } else {
                val pubDir = try {
                    File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        FOLDER_SUBDIR
                    ).apply { mkdirs() }
                } catch (_: Exception) {
                    null
                }
                val chosenDir = if (pubDir != null && pubDir.exists() && pubDir.canWrite()) {
                    savedLabel = "Downloads/LocalCast"
                    pubDir
                } else {
                    savedLabel = "App Downloads/LocalCast"
                    getAppDownloadsDir(appCtx)
                }
                val dest = allocateUniqueFile(chosenDir, safeName)
                directFile = dest
                raf = RandomAccessFile(dest, "rw").apply { setLength(expectedSizeBytes) }
                raf.channel
            }

            val session = MultiStreamSession(
                id = sessionId,
                safeName = safeName,
                resolvedMime = resolvedMime,
                category = category,
                senderName = senderName.ifBlank { "Mobile Phone" },
                expectedSizeBytes = expectedSizeBytes,
                savedLabel = savedLabel,
                mediaStoreUri = mediaStoreUri,
                directFile = directFile,
                pfd = pfd,
                raf = raf,
                channel = channel
            )
            multiSessions[sessionId] = session
            _incomingTransfer.value = TvIncomingTransferProgress(
                id = sessionId,
                fileName = safeName,
                senderName = session.senderName,
                category = category,
                receivedBytes = 0L,
                totalBytes = expectedSizeBytes,
                speedBytesPerSec = 0L
            )
            Log.i(TAG, "Started Multi-Stream Turbo session $sessionId for '$safeName' (${formatFileSizeBytes(expectedSizeBytes)})")
            sessionId
        } catch (e: Exception) {
            Log.w(TAG, "Multi-stream session init fell back to single stream: ${e.message}")
            try { pfd?.close() } catch (_: Exception) {}
            try { raf?.close() } catch (_: Exception) {}
            cleanupFailedDestination(appCtx, mediaStoreUri, directFile)
            null
        }
    }

    /**
     * Streams a chunk of exact [length] bytes from [inputStream] into [sessionId] starting at [offset].
     * Thread-safe across concurrent worker sockets via positional FileChannel.write(buf, pos).
     */
    fun receiveMultiStreamChunk(
        sessionId: String,
        inputStream: InputStream,
        offset: Long,
        length: Long
    ): Result<Long> {
        val session = multiSessions[sessionId]
            ?: return Result.failure(IllegalStateException("Unknown or expired transfer session"))
        if (offset < 0L || length < 0L) {
            return Result.failure(IllegalArgumentException("Invalid chunk offset/length"))
        }

        return try {
            val buffer = ByteArray(BUFFER_SIZE)
            var remaining = length
            var filePos = offset
            var chunkWritten = 0L

            while (remaining > 0L) {
                val toRead = minOf(buffer.size.toLong(), remaining).toInt()
                val read = inputStream.read(buffer, 0, toRead)
                if (read == -1) {
                    throw IOException("Unexpected EOF while receiving chunk at offset $filePos (remaining=$remaining)")
                }

                val bb = ByteBuffer.wrap(buffer, 0, read)
                while (bb.hasRemaining()) {
                    val w = session.channel.write(bb, filePos)
                    if (w <= 0) throw IOException("FileChannel wrote 0 bytes at $filePos")
                    filePos += w
                }
                chunkWritten += read
                remaining -= read

                val totalSoFar = session.receivedBytes.addAndGet(read.toLong())
                val now = System.currentTimeMillis()
                val prevEmit = session.lastUiEmitMs.get()
                if (now - prevEmit >= 160L && session.lastUiEmitMs.compareAndSet(prevEmit, now)) {
                    val winStart = session.lastWindowTimeMs.get()
                    val winDt = (now - winStart).coerceAtLeast(1L)
                    val speed = if (winDt >= 450L && session.lastWindowTimeMs.compareAndSet(winStart, now)) {
                        val prevBytes = session.lastWindowBytes.getAndSet(totalSoFar)
                        ((totalSoFar - prevBytes).coerceAtLeast(0L) * 1000L) / winDt
                    } else {
                        (totalSoFar * 1000L) / (now - session.startTimeMs).coerceAtLeast(1L)
                    }
                    _incomingTransfer.value = TvIncomingTransferProgress(
                        id = session.id,
                        fileName = session.safeName,
                        senderName = session.senderName,
                        category = session.category,
                        receivedBytes = totalSoFar.coerceAtMost(session.expectedSizeBytes),
                        totalBytes = session.expectedSizeBytes,
                        speedBytesPerSec = speed
                    )
                }
            }
            Result.success(chunkWritten)
        } catch (e: Exception) {
            Log.w(TAG, "Chunk receive failed for session $sessionId at offset $offset: ${e.message}")
            Result.failure(e)
        }
    }

    fun commitMultiStreamSession(context: Context, sessionId: String): Result<TvReceivedFile> {
        val appCtx = context.applicationContext
        val session = multiSessions.remove(sessionId)
            ?: return Result.failure(IllegalStateException("Transfer session not found"))

        return try {
            session.closeQuietly()
            val totalReceived = session.receivedBytes.get()
            if (totalReceived <= 0L) {
                cleanupFailedDestination(appCtx, session.mediaStoreUri, session.directFile)
                return Result.failure(IllegalStateException("Empty file received"))
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && session.mediaStoreUri != null) {
                try {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    appCtx.contentResolver.update(session.mediaStoreUri, values, null, null)
                } catch (e: Exception) {
                    Log.w(TAG, "Could not clear IS_PENDING on multi-stream file: ${e.message}")
                }
            }

            val finalUriStr = session.mediaStoreUri?.toString()
                ?: Uri.fromFile(session.directFile!!).toString()
            val finalPath = session.directFile?.absolutePath ?: ""
            val finalName = session.directFile?.name ?: session.safeName

            val received = TvReceivedFile(
                id = session.id,
                name = finalName,
                sizeBytes = totalReceived,
                mimeType = session.resolvedMime,
                category = session.category,
                contentUri = finalUriStr,
                filePath = finalPath,
                savedLocationLabel = session.savedLabel,
                senderName = session.senderName,
                receivedAt = System.currentTimeMillis()
            )

            val updatedList = listOf(received) + _receivedFiles.value.filter { it.id != received.id }
            _receivedFiles.value = updatedList
            persistList(appCtx, updatedList)

            val elapsedSec = ((System.currentTimeMillis() - session.startTimeMs).coerceAtLeast(1L)) / 1000.0
            val avgSpeed = (totalReceived / elapsedSec).toLong()
            _incomingTransfer.value = TvIncomingTransferProgress(
                id = session.id,
                fileName = finalName,
                senderName = session.senderName,
                category = session.category,
                receivedBytes = totalReceived,
                totalBytes = totalReceived,
                speedBytesPerSec = avgSpeed,
                isCompleted = true,
                receivedFile = received
            )

            Log.i(
                TAG,
                "Multi-Stream Turbo received '$finalName' (${formatFileSizeBytes(totalReceived)}) @ ${formatFileSizeBytes(avgSpeed)}/s -> ${session.savedLabel}"
            )
            Result.success(received)
        } catch (e: Exception) {
            cleanupFailedDestination(appCtx, session.mediaStoreUri, session.directFile)
            Result.failure(e)
        }
    }

    fun abortMultiStreamSession(context: Context, sessionId: String) {
        val session = multiSessions.remove(sessionId) ?: return
        session.closeQuietly()
        cleanupFailedDestination(context.applicationContext, session.mediaStoreUri, session.directFile)
        _incomingTransfer.value = TvIncomingTransferProgress(
            id = session.id,
            fileName = session.safeName,
            senderName = session.senderName,
            category = session.category,
            receivedBytes = session.receivedBytes.get(),
            totalBytes = session.expectedSizeBytes,
            speedBytesPerSec = 0L,
            isFailed = true,
            errorMessage = "Transfer cancelled"
        )
    }

    fun abortAllMultiStreamSessions(context: Context) {
        val ids = multiSessions.keys.toList()
        ids.forEach { abortMultiStreamSession(context, it) }
    }

    private fun createPublicDownloadMediaStorePfd(
        context: Context,
        fileName: String,
        mimeType: String
    ): Pair<Uri, ParcelFileDescriptor>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$FOLDER_SUBDIR")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return null
            val pfd = context.contentResolver.openFileDescriptor(uri, "rw")
            if (pfd == null) {
                context.contentResolver.delete(uri, null, null)
                null
            } else {
                uri to pfd
            }
        } catch (e: Exception) {
            Log.w(TAG, "MediaStore.Downloads rw PFD fallback: ${e.message}")
            null
        }
    }

    fun dismissIncomingBanner() {
        val current = _incomingTransfer.value
        if (current != null && (current.isCompleted || current.isFailed)) {
            _incomingTransfer.value = null
        }
    }

    fun deleteReceivedFile(context: Context, id: String) {
        val appCtx = context.applicationContext
        val target = _receivedFiles.value.find { it.id == id }
        if (target != null) {
            try {
                if (target.contentUri.startsWith("content://")) {
                    appCtx.contentResolver.delete(Uri.parse(target.contentUri), null, null)
                }
            } catch (_: Exception) {}
            try {
                if (target.filePath.isNotBlank()) {
                    val f = File(target.filePath)
                    if (f.exists()) f.delete()
                } else if (target.contentUri.startsWith("file://")) {
                    val p = Uri.parse(target.contentUri).path
                    if (!p.isNullOrBlank()) {
                        val f = File(p)
                        if (f.exists()) f.delete()
                    }
                }
            } catch (_: Exception) {}
        }
        val updated = _receivedFiles.value.filter { it.id != id }
        _receivedFiles.value = updated
        persistList(appCtx, updated)
    }

    /**
     * Opens a received file (APK, PDF, ZIP, document, etc.) with Android TV's system viewer/handler
     * via FileProvider or MediaStore content URI without requiring restricted permissions.
     */
    fun openExternally(context: Context, item: TvReceivedFile): Boolean {
        return try {
            val viewUri: Uri = when {
                item.contentUri.startsWith("content://") -> Uri.parse(item.contentUri)
                item.filePath.isNotBlank() -> FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    File(item.filePath)
                )
                item.contentUri.startsWith("file://") -> {
                    val path = Uri.parse(item.contentUri).path ?: return false
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        File(path)
                    )
                }
                else -> return false
            }

            val mime = if (item.category == SharedFileCategory.APK) {
                "application/vnd.android.package-archive"
            } else {
                item.mimeType.ifBlank { guessMimeType(item.name) }
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(viewUri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Direct ACTION_VIEW failed for ${item.name}: ${e.message}")
            false
        }
    }

    fun openSystemDownloadsFolder(context: Context): Boolean {
        return try {
            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "*/*"
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun createPublicDownloadMediaStoreEntry(
        context: Context,
        fileName: String,
        mimeType: String
    ): Pair<Uri, OutputStream>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$FOLDER_SUBDIR")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return null
            val out = context.contentResolver.openOutputStream(uri)
            if (out == null) {
                context.contentResolver.delete(uri, null, null)
                null
            } else {
                uri to out
            }
        } catch (e: Exception) {
            Log.w(TAG, "MediaStore.Downloads insert fallback: ${e.message}")
            null
        }
    }

    private fun cleanupFailedDestination(context: Context, mediaStoreUri: Uri?, directFile: File?) {
        if (mediaStoreUri != null) {
            try {
                context.contentResolver.delete(mediaStoreUri, null, null)
            } catch (_: Exception) {}
        }
        if (directFile != null && directFile.exists()) {
            try {
                directFile.delete()
            } catch (_: Exception) {}
        }
    }

    private fun getAppDownloadsDir(context: Context): File {
        val base = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        return File(base, FOLDER_SUBDIR).apply { mkdirs() }
    }

    private fun allocateUniqueFile(dir: File, desiredName: String): File {
        dir.mkdirs()
        var candidate = File(dir, desiredName)
        if (!candidate.exists()) return candidate
        val dot = desiredName.lastIndexOf('.')
        val stem = if (dot > 0) desiredName.substring(0, dot) else desiredName
        val ext = if (dot > 0) desiredName.substring(dot) else ""
        var counter = 1
        while (candidate.exists() && counter < 500) {
            candidate = File(dir, "${stem}_$counter$ext")
            counter++
        }
        return candidate
    }

    private fun sanitizeFileName(raw: String): String {
        val trimmed = raw.substringAfterLast('/').substringAfterLast('\\').trim()
        val cleaned = trimmed.replace(Regex("[^a-zA-Z0-9._\\- ()\\[\\]+]"), "_")
        return cleaned.ifBlank { "SharedFile_${System.currentTimeMillis()}" }
    }

    private fun guessMimeType(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        return when (ext) {
            "apk" -> "application/vnd.android.package-archive"
            "mp4", "m4v" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "avi" -> "video/x-msvideo"
            "mov" -> "video/quicktime"
            "webm" -> "video/webm"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            "m4a", "aac" -> "audio/mp4"
            "pdf" -> "application/pdf"
            "zip" -> "application/zip"
            "txt" -> "text/plain"
            else -> android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
                ?: "application/octet-stream"
        }
    }

    private fun persistList(context: Context, list: List<TvReceivedFile>) {
        try {
            val arr = JSONArray()
            list.take(200).forEach { item ->
                arr.put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("sizeBytes", item.sizeBytes)
                    put("mimeType", item.mimeType)
                    put("category", item.category.name)
                    put("contentUri", item.contentUri)
                    put("filePath", item.filePath)
                    put("savedLocationLabel", item.savedLocationLabel)
                    put("senderName", item.senderName)
                    put("receivedAt", item.receivedAt)
                })
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FILES_JSON, arr.toString())
                .apply()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to persist received files: ${e.message}")
        }
    }
}

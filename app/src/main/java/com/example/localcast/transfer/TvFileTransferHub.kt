package com.example.localcast.transfer

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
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
import java.io.InputStream
import java.io.OutputStream
import java.util.Locale

/**
 * Thread-safe singleton bridge between TvRemoteServer (running in LocalCastTvBackgroundService)
 * and the Android TV UI. Streams incoming files directly to TV Downloads storage with zero RAM
 * buffering so multi-gigabyte videos, APKs, photos, and documents transfer reliably.
 */
object TvFileTransferHub {

    private const val TAG = "TvFileTransferHub"
    private const val PREFS_NAME = "localcast_tv_received_files"
    private const val KEY_FILES_JSON = "received_files_json"
    private const val FOLDER_SUBDIR = "LocalCast"
    private const val BUFFER_SIZE = 512 * 1024
    private const val DISK_WRITE_BUFFER_SIZE = 1024 * 1024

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
            val buffer = ByteArray(BUFFER_SIZE)

            BufferedOutputStream(outputStream, DISK_WRITE_BUFFER_SIZE).use { out ->
                if (expectedSizeBytes > 0L) {
                    var remaining = expectedSizeBytes
                    while (remaining > 0L) {
                        val toRead = minOf(buffer.size.toLong(), remaining).toInt()
                        val read = inputStream.read(buffer, 0, toRead)
                        if (read == -1) break
                        out.write(buffer, 0, read)
                        totalRead += read
                        remaining -= read

                        val now = System.currentTimeMillis()
                        if (now - lastUiEmit >= 160L) {
                            lastUiEmit = now
                            val elapsedSec = ((now - startTime).coerceAtLeast(1L)) / 1000.0
                            val speed = (totalRead / elapsedSec).toLong()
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
                        val read = inputStream.read(buffer)
                        if (read == -1) break
                        out.write(buffer, 0, read)
                        totalRead += read

                        val now = System.currentTimeMillis()
                        if (now - lastUiEmit >= 120L) {
                            lastUiEmit = now
                            val elapsedSec = ((now - startTime).coerceAtLeast(1L)) / 1000.0
                            val speed = (totalRead / elapsedSec).toLong()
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
                out.flush()
            }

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

package com.example.localcast.transfer

import android.net.Uri
import com.example.localcast.model.TransferStatus
import java.util.Locale

enum class SharedFileCategory {
    VIDEO,
    APK,
    PHOTO,
    AUDIO,
    DOCUMENT;

    fun label(): String = when (this) {
        VIDEO -> "Video"
        APK -> "APK"
        PHOTO -> "Photo"
        AUDIO -> "Audio"
        DOCUMENT -> "File"
    }

    companion object {
        fun detect(fileName: String, mimeType: String? = null): SharedFileCategory {
            val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
            val mime = (mimeType ?: "").lowercase(Locale.US)
            return when {
                ext == "apk" || ext == "apks" || ext == "xapk" || mime == "application/vnd.android.package-archive" -> APK
                ext in setOf("mp4", "mkv", "avi", "mov", "webm", "ts", "flv", "3gp", "m4v", "wmv") || mime.startsWith("video/") -> VIDEO
                ext in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif") || mime.startsWith("image/") -> PHOTO
                ext in setOf("mp3", "wav", "flac", "aac", "m4a", "ogg", "opus", "wma") || mime.startsWith("audio/") -> AUDIO
                else -> DOCUMENT
            }
        }
    }
}

data class QueuedSendFile(
    val id: String = java.util.UUID.randomUUID().toString(),
    val uri: Uri,
    val name: String,
    val sizeBytes: Long = 0L,
    val mimeType: String = "application/octet-stream",
    val category: SharedFileCategory = SharedFileCategory.detect(name, mimeType)
) {
    val formattedSize: String
        get() = formatFileSizeBytes(sizeBytes)
}

data class FileShareTransferTask(
    val id: String = java.util.UUID.randomUUID().toString(),
    val fileName: String,
    val totalBytes: Long,
    val sentBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val category: SharedFileCategory = SharedFileCategory.DOCUMENT,
    val targetTvIp: String,
    val status: TransferStatus = TransferStatus.PENDING,
    val errorMessage: String? = null,
    val savedPathOnTv: String? = null,
    val sourceUri: String? = null,
    val mimeType: String = "application/octet-stream",
    val startedAt: Long = System.currentTimeMillis()
) {
    val progress: Float
        get() = if (totalBytes > 0L) (sentBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100f).toInt().coerceIn(0, 100)

    val formattedSpeed: String
        get() = formatSpeedBytesPerSec(speedBytesPerSec)

    val formattedProgress: String
        get() = if (totalBytes > 0L) {
            "${formatFileSizeBytes(sentBytes)} / ${formatFileSizeBytes(totalBytes)}"
        } else {
            formatFileSizeBytes(sentBytes)
        }
}

data class TvReceivedFile(
    val id: String,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String,
    val category: SharedFileCategory,
    val contentUri: String,
    val filePath: String = "",
    val savedLocationLabel: String = "Downloads/LocalCast",
    val senderName: String = "Mobile Phone",
    val receivedAt: Long = System.currentTimeMillis()
) {
    val formattedSize: String
        get() = formatFileSizeBytes(sizeBytes)
}

data class TvIncomingTransferProgress(
    val id: String,
    val fileName: String,
    val senderName: String,
    val category: SharedFileCategory,
    val receivedBytes: Long,
    val totalBytes: Long,
    val speedBytesPerSec: Long,
    val isCompleted: Boolean = false,
    val isFailed: Boolean = false,
    val errorMessage: String? = null,
    val receivedFile: TvReceivedFile? = null
) {
    val progress: Float
        get() = if (totalBytes > 0L) (receivedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100f).toInt().coerceIn(0, 100)

    val formattedSpeed: String
        get() = formatSpeedBytesPerSec(speedBytesPerSec)

    val formattedProgress: String
        get() = if (totalBytes > 0L) {
            "${formatFileSizeBytes(receivedBytes)} / ${formatFileSizeBytes(totalBytes)}"
        } else {
            formatFileSizeBytes(receivedBytes)
        }
}

data class DiscoveredTvReceiver(
    val ipAddress: String,
    val deviceName: String,
    val port: Int = 8088,
    val latencyMs: Long = 0L
)

fun formatFileSizeBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", bytes.toDouble() / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes.toDouble() / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes.toDouble() / 1024.0)
    else -> "$bytes B"
}

fun formatSpeedBytesPerSec(bps: Long): String = when {
    bps >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB/s", bps.toDouble() / (1024.0 * 1024.0))
    bps >= 1024L -> String.format(Locale.US, "%.0f KB/s", bps.toDouble() / 1024.0)
    else -> "$bps B/s"
}

package com.example.localcast.model

import java.util.Locale

enum class AppMode {
    PHONE_SENDER,
    TV_RECEIVER
}

enum class MediaType {
    VIDEO,
    PHOTO,
    AUDIO,
    DOCUMENT;

    fun displayName(): String = when (this) {
        VIDEO -> "Videos"
        PHOTO -> "Photos"
        AUDIO -> "Music"
        DOCUMENT -> "Files"
    }
}

data class MediaItem(
    val id: String,
    val name: String,
    val type: MediaType = MediaType.VIDEO,
    val sizeBytes: Long = 0L,
    val durationMs: Long = 0L,
    val resolution: String = "1080p",
    val mimeType: String = "video/mp4",
    val relativePath: String = "",
    val folderName: String = "Internal",
    val thumbnailUri: String? = null,
    val contentUri: String? = null,
    val format: String = "MP4",
    val isSample: Boolean = false,
    val artist: String = "",
    val album: String = "",
    val originalId: String = "",
    val dateModified: Long = System.currentTimeMillis()
) {
    val formattedSize: String
        get() = when {
            sizeBytes >= 1024 * 1024 * 1024 -> String.format(Locale.US, "%.1f GB", sizeBytes.toDouble() / (1024 * 1024 * 1024))
            sizeBytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", sizeBytes.toDouble() / (1024 * 1024))
            sizeBytes >= 1024 -> String.format(Locale.US, "%.1f KB", sizeBytes.toDouble() / 1024)
            else -> "$sizeBytes B"
        }

    val formattedDuration: String
        get() {
            if (durationMs <= 0L) return ""
            val totalSeconds = durationMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            val hours = minutes / 60
            return if (hours > 0) {
                String.format(Locale.US, "%d:%02d:%02d", hours, minutes % 60, seconds)
            } else {
                String.format(Locale.US, "%02d:%02d", minutes, seconds)
            }
        }

    val title: String get() = name
    val genre: String get() = type.displayName()
    val year: String get() = "2026"
    val rating: String get() = "4.9 ★"
    val description: String get() = if (artist.isNotEmpty()) "$artist • $album" else relativePath
    val streamUrl: String get() = contentUri ?: ""
    val category: String get() = type.displayName()
}

data class MediaFolder(
    val id: String,
    val name: String,
    val path: String,
    val itemCount: Int,
    val isAuthorized: Boolean = true
)

enum class ServerStatus {
    OFFLINE,
    STARTING,
    SHARING,
    ERROR
}

enum class PairRequestStatus {
    PENDING,
    APPROVED,
    DECLINED
}

data class IncomingPairRequest(
    val requestId: String = java.util.UUID.randomUUID().toString(),
    val clientName: String,
    val clientIp: String,
    val timestamp: Long = System.currentTimeMillis(),
    var status: PairRequestStatus = PairRequestStatus.PENDING,
    var approvedToken: String = ""
)

data class ConnectedClient(
    val id: String,
    val name: String,
    val ipAddress: String,
    val pairedAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis(),
    val activeStreamId: String? = null
)

data class ServerInfo(
    val status: ServerStatus = ServerStatus.OFFLINE,
    val deviceName: String = "Pixel 8 Pro",
    val ipAddress: String = "192.168.43.1",
    val port: Int = 8080,
    val pinCode: String = "482739",
    val activeSessionToken: String = "",
    val authorizedFileCount: Int = 0,
    val connectedClients: List<ConnectedClient> = emptyList(),
    val networkInterface: String = "wlan0 (Wi-Fi / Hotspot)",
    val isScreenAwakeEnabled: Boolean = true,
    val lastError: String? = null
)

enum class TransferStatus {
    PENDING,
    ACTIVE,
    COMPLETED,
    FAILED,
    PAUSED
}

data class TransferItem(
    val id: String,
    val mediaId: String,
    val fileName: String,
    val totalBytes: Long,
    val transferredBytes: Long,
    val speedBytesPerSec: Long = 0L,
    val status: TransferStatus = TransferStatus.ACTIVE,
    val isDownload: Boolean = true,
    val startedAt: Long = System.currentTimeMillis(),
    val errorMessage: String? = null,
    val destinationLabel: String = "Internal Storage"
) {
    val progress: Float
        get() = if (totalBytes > 0) (transferredBytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f

    val formattedSpeed: String
        get() = when {
            speedBytesPerSec >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB/s", speedBytesPerSec.toDouble() / (1024 * 1024))
            speedBytesPerSec >= 1024 -> String.format(Locale.US, "%.0f KB/s", speedBytesPerSec.toDouble() / 1024)
            else -> "$speedBytesPerSec B/s"
        }

    val progressPercent: Int
        get() = (progress * 100).toInt()

    val formattedProgress: String
        get() {
            val transMb = transferredBytes.toDouble() / (1024 * 1024)
            val totalMb = totalBytes.toDouble() / (1024 * 1024)
            return if (totalBytes > 0) {
                String.format(Locale.US, "%.1f / %.1f MB", transMb, totalMb)
            } else {
                String.format(Locale.US, "%.1f MB", transMb)
            }
        }
}

data class NetworkDiagnosticsInfo(
    val serverStatus: String,
    val networkInterface: String,
    val localIp: String,
    val port: Int,
    val isPortAvailable: Boolean,
    val pairingStatus: String,
    val rangeSupportVerified: Boolean,
    val latencyMs: Long,
    val lastError: String? = null,
    val troubleshootingNotes: List<String> = emptyList()
)

data class PlaybackProgress(
    val videoKey: String,
    val videoId: String,
    val videoName: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastPlayedTimestamp: Long = System.currentTimeMillis(),
    val thumbnailUri: String? = null,
    val resolution: String = "",
    val sizeBytes: Long = 0L,
    val isCompleted: Boolean = false
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedPosition: String
        get() {
            val totalSec = (positionMs / 1000).coerceAtLeast(0)
            val min = totalSec / 60
            val sec = totalSec % 60
            val hr = min / 60
            return if (hr > 0) {
                String.format(Locale.US, "%d:%02d:%02d", hr, min % 60, sec)
            } else {
                String.format(Locale.US, "%02d:%02d", min, sec)
            }
        }

    val formattedDuration: String
        get() {
            val totalSec = (durationMs / 1000).coerceAtLeast(0)
            val min = totalSec / 60
            val sec = totalSec % 60
            val hr = min / 60
            return if (hr > 0) {
                String.format(Locale.US, "%d:%02d:%02d", hr, min % 60, sec)
            } else {
                String.format(Locale.US, "%02d:%02d", min, sec)
            }
        }
}

fun getVideoResumeKey(item: MediaItem): String {
    return if (item.sizeBytes > 0L) {
        "${item.name.trim()}_${item.sizeBytes}"
    } else {
        item.id.trim()
    }
}


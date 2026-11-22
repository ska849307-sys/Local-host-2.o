package com.example.localcast.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import java.io.File
import java.util.ArrayDeque
import java.util.Locale

enum class DownloadStorageType {
    INTERNAL,
    SD_CARD
}

data class DownloadStorageOption(
    val id: String,
    val type: DownloadStorageType,
    val label: String,
    val subtitle: String,
    val directory: File,
    val freeBytes: Long,
    val totalBytes: Long
) {
    val shortLabel: String
        get() = if (type == DownloadStorageType.SD_CARD) "SD Card" else "Internal Storage"

    val formattedFreeSpace: String
        get() = formatStorageSize(freeBytes)

    val formattedTotalSpace: String
        get() = formatStorageSize(totalBytes)

    fun hasEnoughSpace(requiredBytes: Long): Boolean {
        if (requiredBytes <= 0L || freeBytes <= 0L) return true
        // Keep at least 32 MB headroom
        return freeBytes >= requiredBytes + (32L * 1024L * 1024L)
    }

    companion object {
        fun formatStorageSize(bytes: Long): String {
            if (bytes <= 0L) return "0 MB"
            val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
            return if (gb >= 1.0) {
                String.format(Locale.US, "%.1f GB", gb)
            } else {
                val mb = bytes.toDouble() / (1024.0 * 1024.0)
                String.format(Locale.US, "%.0f MB", mb)
            }
        }
    }
}

/**
 * Discovers writable Internal Storage and mounted removable SD Card / USB storage directories
 * using standard Android app-scoped external storage APIs (zero extra storage permissions required).
 */
object StorageLocationHelper {

    fun getAvailableStorageOptions(context: Context): List<DownloadStorageOption> {
        val options = mutableListOf<DownloadStorageOption>()
        val seenPaths = mutableSetOf<String>()

        val externalMovieDirs = try {
            context.getExternalFilesDirs(Environment.DIRECTORY_MOVIES)
        } catch (_: Exception) {
            emptyArray()
        }

        val storageManager = try {
            context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
        } catch (_: Exception) {
            null
        }

        // 1. Primary Internal Storage (index 0 of getExternalFilesDirs, or fallback to filesDir)
        val primaryBase = externalMovieDirs.firstOrNull()?.takeIf { isMountedWritable(it) }
        val internalDir = if (primaryBase != null) {
            File(primaryBase, "LocalCast").apply { mkdirs() }
        } else {
            File(context.filesDir, "downloads").apply { mkdirs() }
        }
        val internalCanonical = safeCanonicalPath(internalDir)
        seenPaths.add(internalCanonical)
        val (intFree, intTotal) = readSpaceStats(internalDir)
        options.add(
            DownloadStorageOption(
                id = "internal_primary",
                type = DownloadStorageType.INTERNAL,
                label = "Internal Storage",
                subtitle = "TV Built-in Storage",
                directory = internalDir,
                freeBytes = intFree,
                totalBytes = intTotal
            )
        )

        // 2. Removable SD Card / External USB volumes (index >= 1 from getExternalFilesDirs)
        var sdIndex = 1
        for (i in 1 until externalMovieDirs.size) {
            val volDir = externalMovieDirs[i] ?: continue
            if (!isMountedWritable(volDir)) continue

            val targetDir = File(volDir, "LocalCast")
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            if (!targetDir.exists() || !targetDir.isDirectory || !targetDir.canWrite()) continue

            val canonical = safeCanonicalPath(targetDir)
            if (!seenPaths.add(canonical)) continue

            val volumeDesc = resolveVolumeDescription(context, storageManager, volDir)
            val displayLabel = when {
                !volumeDesc.isNullOrBlank() &&
                    !volumeDesc.equals("Internal shared storage", ignoreCase = true) -> {
                    if (volumeDesc.contains("sd", ignoreCase = true) ||
                        volumeDesc.contains("usb", ignoreCase = true) ||
                        volumeDesc.contains("card", ignoreCase = true)
                    ) {
                        volumeDesc
                    } else {
                        "SD Card ($volumeDesc)"
                    }
                }
                sdIndex == 1 -> "SD Card"
                else -> "SD Card $sdIndex"
            }

            val (free, total) = readSpaceStats(targetDir)
            options.add(
                DownloadStorageOption(
                    id = "sd_card_$sdIndex",
                    type = DownloadStorageType.SD_CARD,
                    label = displayLabel,
                    subtitle = "External Removable Storage",
                    directory = targetDir,
                    freeBytes = free,
                    totalBytes = total
                )
            )
            sdIndex++
        }

        return options
    }

    fun hasRemovableSdCard(options: List<DownloadStorageOption>): Boolean {
        return options.any { it.type == DownloadStorageType.SD_CARD }
    }

    fun getDefaultInternalOption(context: Context): DownloadStorageOption {
        return getAvailableStorageOptions(context).first()
    }

    /**
     * Checks whether a given file path resides on removable SD / USB storage rather than primary internal storage.
     */
    fun isFileOnSdCard(context: Context, file: File): Boolean {
        val canonicalFile = safeCanonicalPath(file)
        val externalMovieDirs = try {
            context.getExternalFilesDirs(Environment.DIRECTORY_MOVIES)
        } catch (_: Exception) {
            emptyArray()
        }
        for (i in 1 until externalMovieDirs.size) {
            val volDir = externalMovieDirs[i] ?: continue
            val volRoot = safeCanonicalPath(volDir)
            if (canonicalFile.startsWith(volRoot)) {
                return true
            }
        }
        return false
    }

    private fun isMountedWritable(dir: File): Boolean {
        return try {
            val state = Environment.getExternalStorageState(dir)
            state == Environment.MEDIA_MOUNTED
        } catch (_: Exception) {
            dir.exists() && dir.canWrite()
        }
    }

    private fun resolveVolumeDescription(
        context: Context,
        storageManager: StorageManager?,
        dir: File
    ): String? {
        if (storageManager != null) {
            return try {
                storageManager.getStorageVolume(dir)?.getDescription(context)?.trim()
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    private fun readSpaceStats(dir: File): Pair<Long, Long> {
        return try {
            val stat = StatFs(dir.absolutePath)
            Pair(stat.availableBytes, stat.totalBytes)
        } catch (_: Exception) {
            Pair(0L, 0L)
        }
    }

    private fun safeCanonicalPath(file: File): String {
        return try {
            file.canonicalPath
        } catch (_: Exception) {
            file.absolutePath
        }
    }
}

/**
 * Calculates real-time download save speed (bytes/sec) from actual bytes flushed to storage
 * over a sliding time window, instead of a lagging cumulative average from download start.
 */
class DownloadSpeedTracker(
    private val windowMs: Long = 1_500L
) {
    private data class Sample(val timestampMs: Long, val totalBytes: Long)

    private val samples = ArrayDeque<Sample>()
    private var lastReportedSpeed: Long = 0L

    @Synchronized
    fun reset(initialTimestampMs: Long = System.currentTimeMillis()) {
        samples.clear()
        samples.addLast(Sample(initialTimestampMs, 0L))
        lastReportedSpeed = 0L
    }

    @Synchronized
    fun record(totalBytesWritten: Long, nowMs: Long = System.currentTimeMillis()): Long {
        if (samples.isEmpty()) {
            samples.addLast(Sample(nowMs, totalBytesWritten))
            return 0L
        }

        val last = samples.peekLast()
        if (last != null && nowMs <= last.timestampMs) {
            return lastReportedSpeed
        }

        samples.addLast(Sample(nowMs, totalBytesWritten))

        // Trim samples older than the sliding window while keeping at least 2 points
        while (samples.size > 2 && (nowMs - samples.peekFirst()!!.timestampMs) > windowMs) {
            samples.removeFirst()
        }

        val oldest = samples.peekFirst() ?: return 0L
        val elapsedMs = (nowMs - oldest.timestampMs).coerceAtLeast(1L)
        val deltaBytes = (totalBytesWritten - oldest.totalBytes).coerceAtLeast(0L)

        // Require at least 80ms span before publishing speed to avoid noisy first-packet spikes
        if (elapsedMs < 80L) {
            return lastReportedSpeed
        }

        val instantBytesPerSec = ((deltaBytes.toDouble() * 1000.0) / elapsedMs.toDouble()).toLong()
        lastReportedSpeed = instantBytesPerSec
        return instantBytesPerSec
    }
}

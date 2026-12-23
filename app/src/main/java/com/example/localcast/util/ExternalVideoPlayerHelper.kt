package com.example.localcast.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File

data class InstalledVideoPlayer(
    val appName: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable?,
    val isRecommended: Boolean
)

/**
 * Discovers installed Android TV / Android video players (VLC, MX Player, Nova,
 * Just Player, Kodi, MPV, etc.) and launches a movie directly into the chosen app,
 * forwarding the saved resume position when supported.
 */
object ExternalVideoPlayerHelper {

    private const val TAG = "ExternalVideoPlayer"

    private val RECOMMENDED_ORDER = listOf(
        "org.videolan.vlc",
        "com.mxtech.videoplayer.pro",
        "com.mxtech.videoplayer.ad",
        "org.courville.nova",
        "com.brouken.player",
        "is.xyz.mpv",
        "org.xbmc.kodi",
        "video.player.videoplayer",
        "com.kms.free",
        "com.bsplayer.bspandroid.free"
    )

    private val RECOMMENDED_SET = RECOMMENDED_ORDER.toSet()

    fun queryInstalledVideoPlayers(
        context: Context,
        streamUri: String
    ): List<InstalledVideoPlayer> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val discovered = LinkedHashMap<String, InstalledVideoPlayer>()

        val probeIntents = mutableListOf<Intent>()
        val trimmed = streamUri.trim()
        if (trimmed.isNotEmpty()) {
            val probeUri = Uri.parse(trimmed)
            if (probeUri.scheme.equals("http", ignoreCase = true) ||
                probeUri.scheme.equals("https", ignoreCase = true) ||
                probeUri.scheme.equals("content", ignoreCase = true)
            ) {
                probeIntents.add(
                    Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(probeUri, "video/*")
                    }
                )
            }
        }
        // Always include standard http & content video probes so TV players show even before URI resolves
        probeIntents.add(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse("http://127.0.0.1/video.mp4"), "video/*")
            }
        )
        probeIntents.add(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse("content://localcast/video.mp4"), "video/*")
            }
        )

        for (probe in probeIntents) {
            val matches = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(
                        probe,
                        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
                }
            } catch (e: Exception) {
                Log.w(TAG, "queryIntentActivities failed: ${e.message}")
                emptyList()
            }

            for (ri in matches) {
                val ai = ri.activityInfo ?: continue
                val pkg = ai.packageName ?: continue
                if (pkg == selfPkg || pkg == "android" || pkg == "com.android.intentresolver") continue
                if (discovered.containsKey(pkg)) continue

                val appLabel = try {
                    ri.loadLabel(pm)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                        ?: pm.getApplicationLabel(ai.applicationInfo).toString()
                } catch (_: Exception) {
                    pkg.substringAfterLast('.')
                }
                val icon = try {
                    ri.loadIcon(pm)
                } catch (_: Exception) {
                    try {
                        pm.getApplicationIcon(pkg)
                    } catch (_: Exception) {
                        null
                    }
                }
                discovered[pkg] = InstalledVideoPlayer(
                    appName = appLabel,
                    packageName = pkg,
                    activityName = ai.name,
                    icon = icon,
                    isRecommended = pkg in RECOMMENDED_SET
                )
            }
        }

        // Also check well-known video player packages directly in case OEM ROM omitted http scheme in resolver
        for (pkg in RECOMMENDED_ORDER) {
            if (discovered.containsKey(pkg) || pkg == selfPkg) continue
            try {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkg, 0)
                }
                if (!appInfo.enabled) continue
                val label = pm.getApplicationLabel(appInfo).toString().ifBlank { pkg.substringAfterLast('.') }
                val icon = try { pm.getApplicationIcon(appInfo) } catch (_: Exception) { null }
                val launchActivity = pm.getLaunchIntentForPackage(pkg)?.component?.className.orEmpty()
                discovered[pkg] = InstalledVideoPlayer(
                    appName = label,
                    packageName = pkg,
                    activityName = launchActivity,
                    icon = icon,
                    isRecommended = true
                )
            } catch (_: Exception) {
                // Not installed on this TV
            }
        }

        return discovered.values.sortedWith(
            compareBy<InstalledVideoPlayer> {
                val idx = RECOMMENDED_ORDER.indexOf(it.packageName)
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.appName.lowercase() }
        )
    }

    fun launchInPlayer(
        context: Context,
        player: InstalledVideoPlayer?,
        streamUri: String,
        title: String,
        resumePositionMs: Long = 0L
    ): Result<Unit> {
        val trimmed = streamUri.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Video URL is empty"))
        }

        return try {
            val safeUri = resolveShareableUri(context, trimmed)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                // Use video/* for broad compatibility with VLC, MX Player, Nova, Kodi, Just Player, etc.
                setDataAndType(safeUri, "video/*")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)

                if (title.isNotBlank()) {
                    putExtra("title", title)
                    putExtra("name", title)
                    putExtra(Intent.EXTRA_TITLE, title)
                }

                if (resumePositionMs > 1500L) {
                    val isVlc = player?.packageName == "org.videolan.vlc"
                    if (isVlc) {
                        // VLC Android reads Long milliseconds in "position" and requires from_start = false
                        putExtra("position", resumePositionMs)
                        putExtra("from_start", false)
                    } else {
                        // MX Player / Nova / Just Player / MPV accept Int milliseconds in "position"
                        putExtra("position", resumePositionMs.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                    }
                    putExtra("return_result", false)
                }

                if (player != null) {
                    setPackage(player.packageName)
                    if (player.activityName.isNotBlank()) {
                        component = ComponentName(player.packageName, player.activityName)
                    }
                }
            }

            if (player == null) {
                val chooser = Intent.createChooser(intent, "Play Video With").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            } else {
                try {
                    context.startActivity(intent)
                } catch (_: Exception) {
                    // Retry targeting only package name in case explicit activity rejects http/content intent
                    val pkgOnlyIntent = Intent(intent).apply {
                        component = null
                        setPackage(player.packageName)
                    }
                    context.startActivity(pkgOnlyIntent)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to launch external player ${player?.packageName}: ${e.message}")
            Result.failure(e)
        }
    }

    private fun resolveShareableUri(context: Context, rawUri: String): Uri {
        val parsed = Uri.parse(rawUri)
        if (parsed.scheme.equals("file", ignoreCase = true)) {
            val path = parsed.path
            if (!path.isNullOrBlank()) {
                return try {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        File(path)
                    )
                } catch (_: Exception) {
                    parsed
                }
            }
        }
        return parsed
    }

    fun formatResumeTime(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val hr = totalSec / 3600L
        val min = (totalSec % 3600L) / 60L
        val sec = totalSec % 60L
        return if (hr > 0L) "%d:%02d:%02d".format(hr, min, sec)
        else "%02d:%02d".format(min, sec)
    }
}

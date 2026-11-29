package com.example.localcast.transfer

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val apkPath: String,
    val apkSizeBytes: Long,
    val isSystemApp: Boolean,
    val lastUpdateTime: Long
) {
    val formattedSize: String
        get() = formatFileSizeBytes(apkSizeBytes)

    fun toQueuedSendFile(): QueuedSendFile {
        val cleanName = appName
            .replace(Regex("[^a-zA-Z0-9._\\- ]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .ifBlank { packageName.substringAfterLast('.') }
        val cleanVer = versionName
            .replace(Regex("[^a-zA-Z0-9._\\-]"), "")
            .trim()
        val fileName = if (cleanVer.isNotBlank()) {
            "${cleanName}_v${cleanVer}.apk"
        } else {
            "${cleanName}.apk"
        }
        return QueuedSendFile(
            uri = Uri.fromFile(File(apkPath)),
            name = fileName,
            sizeBytes = apkSizeBytes,
            mimeType = "application/vnd.android.package-archive",
            category = SharedFileCategory.APK
        )
    }
}

/**
 * Play-Policy-compliant installed apps loader using standard LAUNCHER intent queries
 * (no QUERY_ALL_PACKAGES permission required) with in-memory LRU icon bitmap caching
 * for silky-smooth 60fps scrolling.
 */
object InstalledAppsRepository {

    private val iconCache = LruCache<String, ImageBitmap>(160)

    suspend fun loadInstalledApps(context: Context): List<InstalledAppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val seenPackages = HashSet<String>(resolveList.size)
        val result = ArrayList<InstalledAppItem>(resolveList.size)

        for (ri in resolveList) {
            val actInfo = ri.activityInfo ?: continue
            val pkg = actInfo.packageName ?: continue
            if (!seenPackages.add(pkg)) continue

            try {
                val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                val appInfo = pkgInfo.applicationInfo ?: actInfo.applicationInfo ?: continue
                val apkPath = appInfo.publicSourceDir?.takeIf { it.isNotBlank() }
                    ?: appInfo.sourceDir?.takeIf { it.isNotBlank() }
                    ?: continue
                val apkFile = File(apkPath)
                if (!apkFile.exists() || !apkFile.canRead()) continue
                val sizeBytes = apkFile.length()
                if (sizeBytes <= 0L) continue

                val label = try {
                    appInfo.loadLabel(pm)?.toString()?.trim().orEmpty()
                } catch (_: Exception) {
                    ""
                }.ifBlank {
                    try {
                        ri.loadLabel(pm)?.toString()?.trim().orEmpty()
                    } catch (_: Exception) {
                        pkg.substringAfterLast('.')
                    }
                }

                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

                result.add(
                    InstalledAppItem(
                        packageName = pkg,
                        appName = label,
                        versionName = pkgInfo.versionName.orEmpty(),
                        apkPath = apkPath,
                        apkSizeBytes = sizeBytes,
                        isSystemApp = isSystem,
                        lastUpdateTime = pkgInfo.lastUpdateTime
                    )
                )
            } catch (_: Exception) {
                // Skip inaccessible packages gracefully
            }
        }

        result.sortedWith(
            compareBy<InstalledAppItem> { it.isSystemApp }
                .thenBy { it.appName.lowercase() }
        )
    }

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache.get(packageName)

    suspend fun loadAppIcon(context: Context, packageName: String): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        return withContext(Dispatchers.IO) {
            iconCache.get(packageName)?.let { return@withContext it }
            try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                val bmp = drawableToScaledBitmap(drawable, 96)
                val imgBmp = bmp.asImageBitmap()
                iconCache.put(packageName, imgBmp)
                imgBmp
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun drawableToScaledBitmap(drawable: Drawable, targetPx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= targetPx && src.height <= targetPx) {
                return src
            }
            return Bitmap.createScaledBitmap(src, targetPx, targetPx, true)
        }
        val bitmap = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}

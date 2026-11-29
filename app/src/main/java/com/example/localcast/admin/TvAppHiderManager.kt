package com.example.localcast.admin

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class TvAppInfo(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean
)

data class HiddenTvAppRecord(
    val packageName: String,
    val appName: String,
    val hiddenAtMs: Long,
    val isSystemHidden: Boolean
)

data class HideAppsResult(
    val hiddenCount: Int,
    val systemHiddenCount: Int,
    val deviceOwnerActive: Boolean
)

/**
 * Manages TV App Hide vault & real Android TV system-level app hiding via
 * DevicePolicyManager.setApplicationHidden() when Device Owner is active.
 *
 * Also caches app icons on disk before hiding so hidden apps still render their real
 * icon inside LocalCast even when Android hides the package from PackageManager queries.
 */
object TvAppHiderManager {

    private const val TAG = "TvAppHiderManager"
    private const val PREFS_NAME = "localcast_tv_app_hide_prefs"
    private const val KEY_HIDDEN_APPS_JSON = "hidden_tv_apps_v1"
    private const val ICONS_DIR_NAME = "hidden_app_icons"

    private val iconCache = LruCache<String, ImageBitmap>(120)

    @Volatile
    private var activeTemporaryUnhiddenPackage: String? = null

    @Volatile
    private var temporaryUnhiddenAtMs: Long = 0L

    fun isDeviceOwner(context: Context): Boolean {
        return try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            dpm?.isDeviceOwnerApp(context.packageName) == true
        } catch (_: Exception) {
            false
        }
    }

    fun getDeviceOwnerAdbCommand(context: Context): String {
        val component = LocalCastDeviceAdminReceiver.getComponentName(context).flattenToShortString()
        return "adb shell dpm set-device-owner $component"
    }

    fun loadHiddenApps(context: Context): List<HiddenTvAppRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_HIDDEN_APPS_JSON, null) ?: return emptyList()
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val isOwner = isDeviceOwner(context)
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)

        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<HiddenTvAppRecord>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val pkg = obj.optString("packageName").trim()
                if (pkg.isEmpty() || pkg == context.packageName) continue
                val name = obj.optString("appName").ifBlank { pkg.substringAfterLast('.') }
                val hiddenAt = obj.optLong("hiddenAtMs", 0L)
                val actuallyHidden = if (isOwner && dpm != null) {
                    try {
                        dpm.isApplicationHidden(admin, pkg)
                    } catch (_: Exception) {
                        obj.optBoolean("isSystemHidden", false)
                    }
                } else {
                    false
                }
                result.add(
                    HiddenTvAppRecord(
                        packageName = pkg,
                        appName = name,
                        hiddenAtMs = hiddenAt,
                        isSystemHidden = actuallyHidden
                    )
                )
            }
            result.sortedBy { it.appName.lowercase() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse hidden apps", e)
            emptyList()
        }
    }

    private fun saveHiddenApps(context: Context, records: List<HiddenTvAppRecord>) {
        val arr = JSONArray()
        for (item in records) {
            arr.put(
                JSONObject().apply {
                    put("packageName", item.packageName)
                    put("appName", item.appName)
                    put("hiddenAtMs", item.hiddenAtMs)
                    put("isSystemHidden", item.isSystemHidden)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HIDDEN_APPS_JSON, arr.toString())
            .apply()
    }

    /**
     * Loads all launchable TV & phone apps installed on the TV device
     * (queries both CATEGORY_LEANBACK_LAUNCHER and CATEGORY_LAUNCHER without QUERY_ALL_PACKAGES),
     * excluding LocalCast itself and already-hidden apps.
     */
    suspend fun loadAvailableTvApps(context: Context): List<TvAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val hiddenSet = loadHiddenApps(context).map { it.packageName }.toHashSet()
        val combinedResolves = ArrayList<ResolveInfo>()

        val categories = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
        for (cat in categories) {
            val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(cat) }
            val resolved = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, 0)
                }
            } catch (_: Exception) {
                emptyList()
            }
            combinedResolves.addAll(resolved)
        }

        val seen = HashSet<String>()
        val result = ArrayList<TvAppInfo>()

        for (ri in combinedResolves) {
            val actInfo = ri.activityInfo ?: continue
            val pkg = actInfo.packageName ?: continue
            if (pkg == context.packageName) continue
            if (hiddenSet.contains(pkg)) continue
            if (!seen.add(pkg)) continue

            try {
                val appInfo = actInfo.applicationInfo ?: continue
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
                    TvAppInfo(
                        packageName = pkg,
                        appName = label,
                        isSystemApp = isSystem
                    )
                )
            } catch (_: Exception) {
                // Ignore inaccessible package
            }
        }

        result.sortedWith(
            compareBy<TvAppInfo> { it.isSystemApp }
                .thenBy { it.appName.lowercase() }
        )
    }

    suspend fun hideApps(context: Context, apps: List<TvAppInfo>): HideAppsResult = withContext(Dispatchers.IO) {
        if (apps.isEmpty()) {
            return@withContext HideAppsResult(0, 0, isDeviceOwner(context))
        }
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val isOwner = isDeviceOwner(context)
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)

        val current = loadHiddenApps(context).associateBy { it.packageName }.toMutableMap()
        val now = System.currentTimeMillis()
        var systemHiddenCount = 0

        for (app in apps) {
            if (app.packageName == context.packageName) continue
            // Save icon to disk BEFORE hiding so we can always display it inside LocalCast
            persistAppIconToDisk(context, app.packageName)

            val systemHidden = if (isOwner && dpm != null) {
                try {
                    dpm.setApplicationHidden(admin, app.packageName, true)
                } catch (e: Exception) {
                    Log.w(TAG, "setApplicationHidden(true) failed for ${app.packageName}: ${e.message}")
                    false
                }
            } else {
                false
            }
            if (systemHidden) systemHiddenCount++

            current[app.packageName] = HiddenTvAppRecord(
                packageName = app.packageName,
                appName = app.appName,
                hiddenAtMs = now,
                isSystemHidden = systemHidden
            )
        }

        saveHiddenApps(context, current.values.toList())
        HideAppsResult(
            hiddenCount = apps.size,
            systemHiddenCount = systemHiddenCount,
            deviceOwnerActive = isOwner
        )
    }

    /**
     * Re-applies OS-level hiding to all saved hidden apps once Device Owner is enabled.
     */
    suspend fun syncHiddenAppsWithSystem(context: Context): Int = withContext(Dispatchers.IO) {
        if (!isDeviceOwner(context)) return@withContext 0
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return@withContext 0
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)
        val existing = loadHiddenApps(context)
        var synced = 0
        val updated = existing.map { record ->
            if (record.packageName == activeTemporaryUnhiddenPackage) {
                record
            } else {
                persistAppIconToDisk(context, record.packageName)
                val hiddenOk = try {
                    dpm.setApplicationHidden(admin, record.packageName, true)
                } catch (_: Exception) {
                    false
                }
                if (hiddenOk) synced++
                record.copy(isSystemHidden = hiddenOk || record.isSystemHidden)
            }
        }
        saveHiddenApps(context, updated)
        synced
    }

    suspend fun unhideApp(context: Context, packageName: String): Boolean = withContext(Dispatchers.IO) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val isOwner = isDeviceOwner(context)
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)

        if (activeTemporaryUnhiddenPackage == packageName) {
            activeTemporaryUnhiddenPackage = null
        }

        if (isOwner && dpm != null) {
            try {
                dpm.setApplicationHidden(admin, packageName, false)
            } catch (e: Exception) {
                Log.w(TAG, "setApplicationHidden(false) failed for $packageName: ${e.message}")
            }
        }

        val updated = loadHiddenApps(context).filterNot { it.packageName == packageName }
        saveHiddenApps(context, updated)
        deleteDiskIcon(context, packageName)
        true
    }

    /**
     * Launches a hidden app exclusively from LocalCast.
     * When Device Owner is active, temporarily unhides the app just long enough to run it,
     * and automatically re-hides it once the user leaves the app or returns to LocalCast.
     */
    fun launchHiddenApp(context: Context, packageName: String): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val isOwner = isDeviceOwner(context)
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)
        var temporarilyUnhid = false

        try {
            if (isOwner && dpm != null) {
                val currentlyHidden = try {
                    dpm.isApplicationHidden(admin, packageName)
                } catch (_: Exception) {
                    false
                }
                if (currentlyHidden) {
                    dpm.setApplicationHidden(admin, packageName, false)
                    temporarilyUnhid = true
                    activeTemporaryUnhiddenPackage = packageName
                    temporaryUnhiddenAtMs = System.currentTimeMillis()
                }
            }

            val pm = context.packageManager
            val launchIntent = pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)

            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                context.startActivity(launchIntent)
                return true
            } else {
                // App could not be launched — immediately restore hidden state
                if (temporarilyUnhid && dpm != null) {
                    runCatching { dpm.setApplicationHidden(admin, packageName, true) }
                    activeTemporaryUnhiddenPackage = null
                }
                return false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch hidden app $packageName", e)
            if (temporarilyUnhid && dpm != null) {
                runCatching { dpm.setApplicationHidden(admin, packageName, true) }
                activeTemporaryUnhiddenPackage = null
            }
            return false
        }
    }

    /**
     * Called from LocalCastTvAccessibilityService when foreground window changes.
     * Automatically re-hides the temporarily unhidden app as soon as the user exits to TV Home or another app.
     */
    fun onForegroundPackageChanged(context: Context, foregroundPackage: String) {
        val tempPkg = activeTemporaryUnhiddenPackage ?: return
        if (foregroundPackage == tempPkg) return
        // Give the launched app ~1.8s grace window to appear before re-hiding
        if (System.currentTimeMillis() - temporaryUnhiddenAtMs < 1800L) return
        rehideTemporaryAppIfNeeded(context)
    }

    /**
     * Called on LocalCast TV ON_RESUME so returning to LocalCast immediately re-hides any launched app.
     */
    fun rehideTemporaryAppIfNeeded(context: Context) {
        val tempPkg = activeTemporaryUnhiddenPackage ?: return
        activeTemporaryUnhiddenPackage = null
        if (!isDeviceOwner(context)) return
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager ?: return
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)
        try {
            dpm.setApplicationHidden(admin, tempPkg, true)
            Log.i(TAG, "Auto re-hid temporary app $tempPkg")
        } catch (e: Exception) {
            Log.w(TAG, "Auto re-hide failed for $tempPkg: ${e.message}")
        }
    }

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache.get(packageName)

    suspend fun loadAppIcon(context: Context, packageName: String): ImageBitmap? {
        iconCache.get(packageName)?.let { return it }
        return withContext(Dispatchers.IO) {
            iconCache.get(packageName)?.let { return@withContext it }

            // 1. Try PackageManager first (works for visible apps)
            val fromPm = try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                drawableToScaledBitmap(drawable, 128).asImageBitmap()
            } catch (_: Exception) {
                null
            }
            if (fromPm != null) {
                iconCache.put(packageName, fromPm)
                return@withContext fromPm
            }

            // 2. Fallback to locally saved PNG icon (used when package is OS-hidden)
            val diskFile = getDiskIconFile(context, packageName)
            if (diskFile.exists()) {
                val bmp = try {
                    BitmapFactory.decodeFile(diskFile.absolutePath)?.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
                if (bmp != null) {
                    iconCache.put(packageName, bmp)
                    return@withContext bmp
                }
            }
            null
        }
    }

    private fun persistAppIconToDisk(context: Context, packageName: String) {
        try {
            val diskFile = getDiskIconFile(context, packageName)
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bmp = drawableToScaledBitmap(drawable, 128)
            diskFile.parentFile?.mkdirs()
            FileOutputStream(diskFile).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 92, out)
            }
            iconCache.put(packageName, bmp.asImageBitmap())
        } catch (_: Exception) {
            // Keep any previously saved icon if app is already hidden
        }
    }

    private fun deleteDiskIcon(context: Context, packageName: String) {
        runCatching {
            getDiskIconFile(context, packageName).delete()
        }
    }

    private fun getDiskIconFile(context: Context, packageName: String): File {
        val dir = File(context.filesDir, ICONS_DIR_NAME)
        val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(dir, "$safeName.png")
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

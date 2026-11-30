package com.example.localcast.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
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
import android.provider.Settings
import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.localcast.remote.TvBackgroundPermissionManager
import com.example.localcast.ui.tv.TvPrivateHomeActivity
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
    val deviceOwnerActive: Boolean,
    val directBlockActive: Boolean,
    val privateHomeActive: Boolean
)

/**
 * Manages TV App Hide across three layers:
 * 1. Direct Zero-ADB App Block (via LocalCast Accessibility Service): blocks opening hidden apps
 *    from TV Home / Recents unless launched from inside LocalCast App Hide.
 * 2. Direct Zero-ADB Private TV Home (optional 1-click clean TV Home screen): completely removes
 *    hidden app icons from the TV Home UI without any PC, root, or ADB command.
 * 3. Optional Advanced OS-level hide (DevicePolicyManager.setApplicationHidden) when Device Owner is active.
 */
object TvAppHiderManager {

    private const val TAG = "TvAppHiderManager"
    private const val PREFS_NAME = "localcast_tv_app_hide_prefs"
    private const val KEY_HIDDEN_APPS_JSON = "hidden_tv_apps_v1"
    private const val ICONS_DIR_NAME = "hidden_app_icons"

    private val iconCache = LruCache<String, ImageBitmap>(120)

    @Volatile
    private var cachedHiddenPackages: Set<String>? = null

    @Volatile
    private var authorizedVaultPackage: String? = null

    @Volatile
    private var authorizedVaultLaunchedAtMs: Long = 0L

    @Volatile
    private var activeTemporaryUnhiddenPackage: String? = null

    private val NEVER_BLOCK_PACKAGES = setOf(
        "com.android.systemui",
        "com.android.settings",
        "com.android.tv.settings",
        "android"
    )

    private val TRANSIENT_DIALOG_PACKAGES = setOf(
        "com.android.systemui",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "android"
    )

    fun isDeviceOwner(context: Context): Boolean {
        return try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            dpm?.isDeviceOwnerApp(context.packageName) == true
        } catch (_: Exception) {
            false
        }
    }

    fun isDirectBlockActive(context: Context): Boolean {
        return TvBackgroundPermissionManager.isAccessibilityServiceEnabled(context)
    }

    fun isPrivateHomeComponentEnabled(context: Context): Boolean {
        return try {
            val component = ComponentName(context, TvPrivateHomeActivity::class.java)
            context.packageManager.getComponentEnabledSetting(component) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } catch (_: Exception) {
            false
        }
    }

    fun isPrivateHomeDefaultLauncher(context: Context): Boolean {
        if (!isPrivateHomeComponentEnabled(context)) return false
        return try {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    homeIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolved?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Enables LocalCast's built-in Private TV Home launcher (Zero ADB) and opens Android's
     * Home selector so the user can choose LocalCast Home with 1 remote click.
     */
    fun enablePrivateHomeAndPrompt(context: Context): Boolean {
        return try {
            val component = ComponentName(context, TvPrivateHomeActivity::class.java)
            context.packageManager.setComponentEnabledSetting(
                component,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )

            // 1. Try standard Home App Settings (lets user pick default Home in 1 click)
            val openedHomeSettings = try {
                val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(homeSettings)
                true
            } catch (_: Exception) {
                false
            }

            // 2. Fallback: trigger Android TV Home chooser directly
            if (!openedHomeSettings) {
                val chooser = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(chooser, "Select LocalCast Private Home"))
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to enable Private TV Home: ${e.message}")
            false
        }
    }

    /**
     * Disables LocalCast Private TV Home so Android TV immediately restores the stock TV launcher.
     */
    fun disablePrivateHome(context: Context): Boolean {
        return try {
            val component = ComponentName(context, TvPrivateHomeActivity::class.java)
            context.packageManager.setComponentEnabledSetting(
                component,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to disable Private TV Home: ${e.message}")
            false
        }
    }

    fun getDeviceOwnerAdbCommand(context: Context): String {
        val component = LocalCastDeviceAdminReceiver.getComponentName(context).flattenToShortString()
        return "adb shell dpm set-device-owner $component"
    }

    fun getHiddenPackageSet(context: Context): Set<String> {
        cachedHiddenPackages?.let { return it }
        val loaded = loadHiddenApps(context).map { it.packageName }.toSet()
        cachedHiddenPackages = loaded
        return loaded
    }

    fun loadHiddenApps(context: Context): List<HiddenTvAppRecord> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_HIDDEN_APPS_JSON, null)
        if (raw == null) {
            cachedHiddenPackages = emptySet()
            return emptyList()
        }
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
            val sorted = result.sortedBy { it.appName.lowercase() }
            cachedHiddenPackages = sorted.map { it.packageName }.toSet()
            sorted
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse hidden apps", e)
            cachedHiddenPackages = emptySet()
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
        cachedHiddenPackages = records.map { it.packageName }.toSet()
    }

    /**
     * Loads launchable TV & phone apps installed on the TV device, excluding already-hidden apps
     * (and excluding LocalCast itself when picking apps to hide).
     */
    suspend fun loadAvailableTvApps(
        context: Context,
        includeLocalCast: Boolean = false
    ): List<TvAppInfo> = withContext(Dispatchers.IO) {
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
            if (!includeLocalCast && pkg == context.packageName) continue
            if (!includeLocalCast && pkg in NEVER_BLOCK_PACKAGES) continue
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
            compareBy<TvAppInfo> { it.packageName != context.packageName }
                .thenBy { it.isSystemApp }
                .thenBy { it.appName.lowercase() }
        )
    }

    suspend fun hideApps(context: Context, apps: List<TvAppInfo>): HideAppsResult = withContext(Dispatchers.IO) {
        val isOwner = isDeviceOwner(context)
        val directBlock = isDirectBlockActive(context)
        val privateHome = isPrivateHomeDefaultLauncher(context)

        if (apps.isEmpty()) {
            return@withContext HideAppsResult(0, 0, isOwner, directBlock, privateHome)
        }
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)

        val current = loadHiddenApps(context).associateBy { it.packageName }.toMutableMap()
        val now = System.currentTimeMillis()
        var systemHiddenCount = 0

        for (app in apps) {
            if (app.packageName == context.packageName || app.packageName in NEVER_BLOCK_PACKAGES) continue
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
            deviceOwnerActive = isOwner,
            directBlockActive = directBlock,
            privateHomeActive = privateHome
        )
    }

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
        if (authorizedVaultPackage == packageName) {
            authorizedVaultPackage = null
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
     * Launches a hidden app exclusively from LocalCast App Hide.
     * Authorizes the session so Direct App Block permits it, and if Device Owner is active,
     * temporarily unhides it and automatically re-hides it as soon as the user exits.
     */
    fun launchHiddenApp(context: Context, packageName: String): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val isOwner = isDeviceOwner(context)
        val admin = LocalCastDeviceAdminReceiver.getComponentName(context)
        var temporarilyUnhid = false

        try {
            // Authorize this hidden app for Direct App Block while launched from LocalCast
            authorizedVaultPackage = packageName
            authorizedVaultLaunchedAtMs = System.currentTimeMillis()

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
                authorizedVaultPackage = null
                if (temporarilyUnhid && dpm != null) {
                    runCatching { dpm.setApplicationHidden(admin, packageName, true) }
                    activeTemporaryUnhiddenPackage = null
                }
                return false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch hidden app $packageName", e)
            authorizedVaultPackage = null
            if (temporarilyUnhid && dpm != null) {
                runCatching { dpm.setApplicationHidden(admin, packageName, true) }
                activeTemporaryUnhiddenPackage = null
            }
            return false
        }
    }

    /**
     * Launches any regular visible TV app from LocalCast Private TV Home.
     */
    fun launchVisibleTvApp(context: Context, packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            val launchIntent = pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to launch app $packageName: ${e.message}")
            false
        }
    }

    /**
     * Called from LocalCastTvAccessibilityService when the foreground window changes.
     * Returns true if the foreground package is a hidden app opened OUTSIDE LocalCast
     * and must be immediately blocked (Zero-ADB Direct App Block).
     */
    fun onForegroundPackageChanged(context: Context, foregroundPackage: String): Boolean {
        if (foregroundPackage.isBlank()) return false
        if (foregroundPackage == context.packageName || foregroundPackage in NEVER_BLOCK_PACKAGES) {
            // Returning to LocalCast or Settings revokes any previous vault session after grace period
            if (foregroundPackage == context.packageName &&
                System.currentTimeMillis() - authorizedVaultLaunchedAtMs >= 1800L
            ) {
                authorizedVaultPackage = null
                rehideTemporaryAppIfNeeded(context)
            }
            return false
        }

        // Allow transient permission/installer system overlays while a vault app is running
        if (foregroundPackage in TRANSIENT_DIALOG_PACKAGES) {
            return false
        }

        val currentAuth = authorizedVaultPackage
        if (currentAuth != null) {
            if (foregroundPackage == currentAuth) {
                return false
            }
            // User switched away from the authorized hidden app after launch grace window
            if (System.currentTimeMillis() - authorizedVaultLaunchedAtMs >= 2200L) {
                authorizedVaultPackage = null
                rehideTemporaryAppIfNeeded(context)
            }
        }

        val hiddenSet = getHiddenPackageSet(context)
        if (hiddenSet.isEmpty()) return false
        return hiddenSet.contains(foregroundPackage) && foregroundPackage != authorizedVaultPackage
    }

    /**
     * Called on LocalCast TV ON_RESUME so returning to LocalCast immediately re-locks & re-hides
     * any hidden app that was opened from the vault.
     */
    fun rehideTemporaryAppIfNeeded(context: Context) {
        if (System.currentTimeMillis() - authorizedVaultLaunchedAtMs >= 1200L) {
            authorizedVaultPackage = null
        }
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
            // Keep any previously saved icon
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

package com.example.localcast.update

import android.net.Uri
import android.util.Log

/**
 * Represents the `appUpdate` node in Firebase Realtime Database:
 * {
 *   "appUpdate": {
 *     "latestVersionCode": 39,
 *     "latestVersionName": "1.0.39",
 *     "updateUrl": "https://your-website.com/update",
 *     "updateMessage": "A new version is available.",
 *     "forceUpdate": true,
 *     "minimumSupportedVersionCode": 39
 *   }
 * }
 */
data class AppUpdateConfig(
    val latestVersionCode: Long = 0L,
    val latestVersionName: String = "",
    val updateUrl: String = "",
    val updateMessage: String = "",
    val forceUpdate: Boolean = false,
    val minimumSupportedVersionCode: Long = 0L
) {
    fun hasValidVersionInfo(): Boolean =
        latestVersionCode > 0L || minimumSupportedVersionCode > 0L || latestVersionName.isNotBlank()
}

data class InstalledAppVersion(
    val versionCode: Long,
    val versionName: String
)

sealed interface UpdateUiState {
    data object UpToDate : UpdateUiState

    data class OptionalUpdate(
        val config: AppUpdateConfig,
        val installedVersion: InstalledAppVersion
    ) : UpdateUiState

    data class ForceUpdate(
        val config: AppUpdateConfig,
        val installedVersion: InstalledAppVersion,
        val isCachedOfflineEnforcement: Boolean = false
    ) : UpdateUiState
}

object UpdatePolicyEvaluator {

    private const val TAG = "LocalCastForceUpdate"
    private const val SEMANTIC_BASE_OFFSET = 10000L

    /**
     * LocalCast encodes Gradle versionCode as major*10000 + minor*100 + patch (e.g., 1.0.38 -> 10038).
     * If Firebase stores a short code like 39 alongside an installed code >= 10000, normalize it
     * to 10039 so both short codes (38, 39) and full semantic codes (10038, 10039) work accurately.
     */
    fun normalizeRemoteVersionCode(remoteCode: Long, installedCode: Long): Long {
        if (remoteCode <= 0L) return 0L
        return if (installedCode >= SEMANTIC_BASE_OFFSET && remoteCode in 1L until SEMANTIC_BASE_OFFSET) {
            SEMANTIC_BASE_OFFSET + remoteCode
        } else {
            remoteCode
        }
    }

    /**
     * Parses semantic version names such as "1.0.38", "v1.0.39", or "1.0.39-beta"
     * into numeric components [major, minor, patch] for safe version comparison.
     */
    fun parseSemanticVersion(rawVersionName: String): List<Int>? {
        val cleaned = rawVersionName.trim().removePrefix("v").removePrefix("V")
        if (cleaned.isBlank()) return null
        val core = cleaned.substringBefore('-').substringBefore('+').trim()
        val parts = core.split('.')
        if (parts.isEmpty()) return null
        val nums = parts.map { part -> part.toIntOrNull() ?: return null }
        return nums
    }

    /**
     * Returns negative if [a] < [b], 0 if equal, positive if [a] > [b], or null if either is unparseable.
     */
    fun compareSemanticVersions(a: String, b: String): Int? {
        val partsA = parseSemanticVersion(a) ?: return null
        val partsB = parseSemanticVersion(b) ?: return null
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val vA = partsA.getOrElse(i) { 0 }
            val vB = partsB.getOrElse(i) { 0 }
            if (vA != vB) return vA.compareTo(vB)
        }
        return 0
    }

    fun evaluate(
        config: AppUpdateConfig,
        installed: InstalledAppVersion,
        isCachedOfflineEnforcement: Boolean = false
    ): UpdateUiState {
        if (!config.hasValidVersionInfo() || installed.versionCode <= 0L) {
            safeLogW(
                TAG,
                "evaluate() -> UpToDate (invalid config or installed versionCode<=0: " +
                    "installed=$installed, config=$config)"
            )
            return UpdateUiState.UpToDate
        }

        val effectiveMinSupported = normalizeRemoteVersionCode(
            remoteCode = config.minimumSupportedVersionCode,
            installedCode = installed.versionCode
        )
        val effectiveLatest = normalizeRemoteVersionCode(
            remoteCode = config.latestVersionCode,
            installedCode = installed.versionCode
        )
        val semVerComparison = compareSemanticVersions(installed.versionName, config.latestVersionName)

        safeLogI(
            TAG,
            "evaluate() comparing versions: " +
                "installedCode=${installed.versionCode}, installedName='${installed.versionName}' | " +
                "rawMinSupported=${config.minimumSupportedVersionCode} -> effectiveMinSupported=$effectiveMinSupported | " +
                "rawLatestCode=${config.latestVersionCode} -> effectiveLatest=$effectiveLatest | " +
                "latestVersionName='${config.latestVersionName}' (semVerCmp=$semVerComparison) | " +
                "forceUpdate=${config.forceUpdate} | offline=$isCachedOfflineEnforcement"
        )

        // Rule 1: Below minimumSupportedVersionCode ALWAYS forces an update.
        if (effectiveMinSupported > 0L && installed.versionCode < effectiveMinSupported) {
            safeLogI(
                TAG,
                "evaluate() -> FORCE UPDATE (Rule 1: installedCode ${installed.versionCode} < effectiveMinSupported $effectiveMinSupported)"
            )
            return UpdateUiState.ForceUpdate(
                config = config,
                installedVersion = installed,
                isCachedOfflineEnforcement = isCachedOfflineEnforcement
            )
        }

        // Rule 2: Newer version available than installed versionCode.
        if (effectiveLatest > 0L && installed.versionCode < effectiveLatest) {
            return if (config.forceUpdate) {
                safeLogI(
                    TAG,
                    "evaluate() -> FORCE UPDATE (Rule 2: installedCode ${installed.versionCode} < effectiveLatest $effectiveLatest && forceUpdate=true)"
                )
                UpdateUiState.ForceUpdate(
                    config = config,
                    installedVersion = installed,
                    isCachedOfflineEnforcement = isCachedOfflineEnforcement
                )
            } else {
                safeLogI(
                    TAG,
                    "evaluate() -> OPTIONAL UPDATE (Rule 2: installedCode ${installed.versionCode} < effectiveLatest $effectiveLatest && forceUpdate=false)"
                )
                UpdateUiState.OptionalUpdate(
                    config = config,
                    installedVersion = installed
                )
            }
        }

        // Rule 3: Safeguard when CI build numbers inflated installed versionCode (e.g., run #100 -> 10100)
        // while the installed semantic versionName (e.g., "1.0.38") is strictly older than latestVersionName ("1.0.39").
        if (semVerComparison != null && semVerComparison < 0) {
            val requiresForce = config.forceUpdate ||
                (effectiveMinSupported > 0L && effectiveLatest > 0L && effectiveMinSupported >= effectiveLatest)
            return if (requiresForce) {
                safeLogI(
                    TAG,
                    "evaluate() -> FORCE UPDATE (Rule 3: installedName '${installed.versionName}' < latestVersionName '${config.latestVersionName}', " +
                        "forceUpdate=${config.forceUpdate}, minSupported=$effectiveMinSupported, latest=$effectiveLatest)"
                )
                UpdateUiState.ForceUpdate(
                    config = config,
                    installedVersion = installed,
                    isCachedOfflineEnforcement = isCachedOfflineEnforcement
                )
            } else {
                safeLogI(
                    TAG,
                    "evaluate() -> OPTIONAL UPDATE (Rule 3: installedName '${installed.versionName}' < latestVersionName '${config.latestVersionName}', forceUpdate=false)"
                )
                UpdateUiState.OptionalUpdate(
                    config = config,
                    installedVersion = installed
                )
            }
        }

        safeLogI(
            TAG,
            "evaluate() -> UP TO DATE (installedCode=${installed.versionCode}, installedName='${installed.versionName}')"
        )
        return UpdateUiState.UpToDate
    }

    /**
     * Strictly validates update URLs from Firebase so only http/https web links can be opened.
     */
    fun isValidUpdateUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val uri = try {
            Uri.parse(trimmed)
        } catch (_: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https" && scheme != "http") return false
        return !uri.host.isNullOrBlank()
    }

    internal fun safeLogI(tag: String, message: String) {
        try {
            Log.i(tag, message)
        } catch (_: Throwable) {
            // Ignored in pure JVM unit tests where android.util.Log is stubbed.
        }
    }

    internal fun safeLogW(tag: String, message: String) {
        try {
            Log.w(tag, message)
        } catch (_: Throwable) {
            // Ignored in pure JVM unit tests where android.util.Log is stubbed.
        }
    }
}

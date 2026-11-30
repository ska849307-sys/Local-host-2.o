package com.example.localcast.update

import android.net.Uri

/**
 * Represents the `appUpdate` node in Firebase Realtime Database:
 * {
 *   "appUpdate": {
 *     "latestVersionCode": 27,
 *     "latestVersionName": "1.0.27",
 *     "updateUrl": "https://your-website.com/update",
 *     "updateMessage": "A new version is available.",
 *     "forceUpdate": true,
 *     "minimumSupportedVersionCode": 26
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
        latestVersionCode > 0L || minimumSupportedVersionCode > 0L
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

    private const val SEMANTIC_BASE_OFFSET = 10000L

    /**
     * LocalCast encodes Gradle versionCode as major*10000 + minor*100 + patch (e.g., 1.0.28 -> 10028).
     * If Firebase stores a short code like 29 alongside an installed code >= 10000, normalize it
     * to 10029 so both short codes (28, 29) and full semantic codes (10028, 10029) work accurately.
     */
    fun normalizeRemoteVersionCode(remoteCode: Long, installedCode: Long): Long {
        if (remoteCode <= 0L) return 0L
        return if (installedCode >= SEMANTIC_BASE_OFFSET && remoteCode in 1L until SEMANTIC_BASE_OFFSET) {
            SEMANTIC_BASE_OFFSET + remoteCode
        } else {
            remoteCode
        }
    }

    fun evaluate(
        config: AppUpdateConfig,
        installed: InstalledAppVersion,
        isCachedOfflineEnforcement: Boolean = false
    ): UpdateUiState {
        if (!config.hasValidVersionInfo() || installed.versionCode <= 0L) {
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

        // Rule 1: Below minimumSupportedVersionCode ALWAYS forces an update.
        if (effectiveMinSupported > 0L && installed.versionCode < effectiveMinSupported) {
            return UpdateUiState.ForceUpdate(
                config = config,
                installedVersion = installed,
                isCachedOfflineEnforcement = isCachedOfflineEnforcement
            )
        }

        // Rule 2: Newer version available than installed versionCode.
        if (effectiveLatest > 0L && installed.versionCode < effectiveLatest) {
            return if (config.forceUpdate) {
                UpdateUiState.ForceUpdate(
                    config = config,
                    installedVersion = installed,
                    isCachedOfflineEnforcement = isCachedOfflineEnforcement
                )
            } else {
                UpdateUiState.OptionalUpdate(
                    config = config,
                    installedVersion = installed
                )
            }
        }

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
}

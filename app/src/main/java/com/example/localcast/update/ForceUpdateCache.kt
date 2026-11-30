package com.example.localcast.update

import android.content.Context

/**
 * Persists the last verified Firebase `appUpdate` configuration locally so that an already-known
 * unsupported old version can never mistakenly bypass Force Update during a temporary Firebase
 * or internet outage.
 */
class ForceUpdateCache(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun save(config: AppUpdateConfig) {
        if (!config.hasValidVersionInfo()) return
        prefs.edit()
            .putBoolean(KEY_HAS_CACHED, true)
            .putLong(KEY_LATEST_VERSION_CODE, config.latestVersionCode)
            .putString(KEY_LATEST_VERSION_NAME, config.latestVersionName)
            .putString(KEY_UPDATE_URL, config.updateUrl)
            .putString(KEY_UPDATE_MESSAGE, config.updateMessage)
            .putBoolean(KEY_FORCE_UPDATE, config.forceUpdate)
            .putLong(KEY_MIN_SUPPORTED_VERSION_CODE, config.minimumSupportedVersionCode)
            .apply()
    }

    fun load(): AppUpdateConfig? {
        if (!prefs.getBoolean(KEY_HAS_CACHED, false)) return null
        val config = AppUpdateConfig(
            latestVersionCode = prefs.getLong(KEY_LATEST_VERSION_CODE, 0L),
            latestVersionName = prefs.getString(KEY_LATEST_VERSION_NAME, "").orEmpty(),
            updateUrl = prefs.getString(KEY_UPDATE_URL, "").orEmpty(),
            updateMessage = prefs.getString(KEY_UPDATE_MESSAGE, "").orEmpty(),
            forceUpdate = prefs.getBoolean(KEY_FORCE_UPDATE, false),
            minimumSupportedVersionCode = prefs.getLong(KEY_MIN_SUPPORTED_VERSION_CODE, 0L)
        )
        return config.takeIf { it.hasValidVersionInfo() }
    }

    companion object {
        private const val PREFS_NAME = "localcast_force_update_cache"
        private const val KEY_HAS_CACHED = "has_cached"
        private const val KEY_LATEST_VERSION_CODE = "latest_version_code"
        private const val KEY_LATEST_VERSION_NAME = "latest_version_name"
        private const val KEY_UPDATE_URL = "update_url"
        private const val KEY_UPDATE_MESSAGE = "update_message"
        private const val KEY_FORCE_UPDATE = "force_update"
        private const val KEY_MIN_SUPPORTED_VERSION_CODE = "min_supported_version_code"
    }
}

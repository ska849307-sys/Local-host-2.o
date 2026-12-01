package com.example.localcast.update

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.core.content.pm.PackageInfoCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lifecycle-safe repository that synchronizes the `appUpdate` node from Firebase Realtime Database
 * using a single active listener and compares it against the real installed package version.
 */
class ForceUpdateRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cache = ForceUpdateCache(appContext)

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.UpToDate)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val isListening = AtomicBoolean(false)
    private var activeRef: DatabaseReference? = null
    private var activeListener: ValueEventListener? = null
    private var lastManualFetchElapsedMs: Long = 0L

    init {
        evaluateCachedPolicy(isOfflineFallback = false)
    }

    fun startListening() {
        if (!isListening.compareAndSet(false, true)) {
            return
        }

        val ref = resolveAppUpdateReference()
        if (ref == null) {
            isListening.set(false)
            evaluateCachedPolicy(isOfflineFallback = true)
            return
        }

        _isChecking.value = true
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isChecking.value = false
                handleSnapshot(snapshot)
            }

            override fun onCancelled(error: DatabaseError) {
                _isChecking.value = false
                Log.w(TAG, "Firebase appUpdate listener cancelled: ${error.code}")
                enforceCachedIfUnsupported()
            }
        }

        activeRef = ref
        activeListener = listener
        try {
            ref.addValueEventListener(listener)
        } catch (t: Throwable) {
            _isChecking.value = false
            isListening.set(false)
            activeRef = null
            activeListener = null
            Log.w(TAG, "Failed to attach Firebase appUpdate listener", t)
            enforceCachedIfUnsupported()
        }
    }

    fun stopListening() {
        val ref = activeRef
        val listener = activeListener
        activeRef = null
        activeListener = null
        isListening.set(false)
        if (ref != null && listener != null) {
            try {
                ref.removeEventListener(listener)
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to remove Firebase appUpdate listener", t)
            }
        }
    }

    /**
     * Re-verifies the currently installed app version and fetches fresh Firebase data
     * (e.g., when returning from the update website or tapping "Check Again").
     */
    fun recheckNow(forceFetch: Boolean = false) {
        // Immediately re-evaluate current installed version against cached policy.
        // If user already installed the new version, this unlocks right away.
        evaluateCachedPolicy(isOfflineFallback = false)

        if (!isListening.get()) {
            startListening()
        }

        val now = SystemClock.elapsedRealtime()
        if (!forceFetch && (now - lastManualFetchElapsedMs) < MIN_RECHECK_INTERVAL_MS) {
            return
        }
        lastManualFetchElapsedMs = now

        val ref = activeRef ?: resolveAppUpdateReference() ?: run {
            enforceCachedIfUnsupported()
            return
        }

        _isChecking.value = true
        try {
            ref.get()
                .addOnSuccessListener { snapshot ->
                    _isChecking.value = false
                    handleSnapshot(snapshot)
                }
                .addOnFailureListener { err ->
                    _isChecking.value = false
                    Log.w(TAG, "Firebase appUpdate manual fetch failed: ${err.message}")
                    enforceCachedIfUnsupported()
                }
        } catch (t: Throwable) {
            _isChecking.value = false
            Log.w(TAG, "Unexpected error querying Firebase appUpdate", t)
            enforceCachedIfUnsupported()
        }
    }

    fun readInstalledVersion(): InstalledAppVersion {
        return try {
            val pm = appContext.packageManager
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    appContext.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(appContext.packageName, 0)
            }
            InstalledAppVersion(
                versionCode = PackageInfoCompat.getLongVersionCode(packageInfo),
                versionName = packageInfo.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to read installed package version", t)
            InstalledAppVersion(versionCode = 0L, versionName = "1.0.0")
        }
    }

    private fun handleSnapshot(snapshot: DataSnapshot) {
        val installed = readInstalledVersion()
        if (!snapshot.exists()) {
            // Missing database node: do not crash and never unlock a previously-enforced unsupported version.
            enforceCachedIfUnsupported()
            return
        }

        val config = parseConfig(snapshot)
        if (!config.hasValidVersionInfo()) {
            // Incomplete/malformed database entry: preserve prior force enforcement if applicable.
            enforceCachedIfUnsupported()
            return
        }

        cache.save(config)
        _updateState.value = UpdatePolicyEvaluator.evaluate(
            config = config,
            installed = installed,
            isCachedOfflineEnforcement = false
        )
    }

    private fun evaluateCachedPolicy(isOfflineFallback: Boolean) {
        val cached = cache.load() ?: return
        val installed = readInstalledVersion()
        val evaluated = UpdatePolicyEvaluator.evaluate(
            config = cached,
            installed = installed,
            isCachedOfflineEnforcement = isOfflineFallback
        )
        // Always enforce cached ForceUpdate if version is still unsupported;
        // if version has been updated, immediately clear to UpToDate.
        _updateState.value = when (evaluated) {
            is UpdateUiState.ForceUpdate -> evaluated
            is UpdateUiState.UpToDate -> UpdateUiState.UpToDate
            is UpdateUiState.OptionalUpdate -> {
                if (isOfflineFallback) UpdateUiState.UpToDate else evaluated
            }
        }
    }

    private fun enforceCachedIfUnsupported() {
        val cached = cache.load() ?: return
        val installed = readInstalledVersion()
        val evaluated = UpdatePolicyEvaluator.evaluate(
            config = cached,
            installed = installed,
            isCachedOfflineEnforcement = true
        )
        if (evaluated is UpdateUiState.ForceUpdate) {
            _updateState.value = evaluated
        } else if (evaluated is UpdateUiState.UpToDate) {
            _updateState.value = UpdateUiState.UpToDate
        }
    }

    private fun resolveAppUpdateReference(): DatabaseReference? {
        return try {
            val app = FirebaseApp.getApps(appContext).firstOrNull()
                ?: FirebaseApp.initializeApp(appContext)
                ?: return null

            val configuredUrl = app.options.databaseUrl?.trim().orEmpty()
            val database = if (configuredUrl.isNotEmpty()) {
                FirebaseDatabase.getInstance(app)
            } else {
                val projectId = app.options.projectId?.trim().orEmpty()
                if (projectId.isNotEmpty()) {
                    FirebaseDatabase.getInstance(app, "https://$projectId-default-rtdb.firebaseio.com")
                } else {
                    FirebaseDatabase.getInstance(app)
                }
            }
            database.reference.child(NODE_APP_UPDATE)
        } catch (t: Throwable) {
            Log.w(TAG, "Firebase Realtime Database unavailable: ${t.message}")
            null
        }
    }

    private fun parseConfig(snapshot: DataSnapshot): AppUpdateConfig {
        return AppUpdateConfig(
            latestVersionCode = readLong(snapshot.child(FIELD_LATEST_VERSION_CODE)),
            latestVersionName = readString(snapshot.child(FIELD_LATEST_VERSION_NAME)),
            updateUrl = readString(snapshot.child(FIELD_UPDATE_URL)),
            updateMessage = readString(snapshot.child(FIELD_UPDATE_MESSAGE)),
            forceUpdate = readBoolean(snapshot.child(FIELD_FORCE_UPDATE)),
            minimumSupportedVersionCode = readLong(snapshot.child(FIELD_MIN_SUPPORTED_VERSION_CODE))
        )
    }

    private fun readLong(snapshot: DataSnapshot): Long {
        val raw = snapshot.value ?: return 0L
        return when (raw) {
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull() ?: 0L
            else -> 0L
        }
    }

    private fun readString(snapshot: DataSnapshot): String {
        val raw = snapshot.value ?: return ""
        return raw.toString().trim()
    }

    private fun readBoolean(snapshot: DataSnapshot): Boolean {
        val raw = snapshot.value ?: return false
        return when (raw) {
            is Boolean -> raw
            is String -> raw.trim().equals("true", ignoreCase = true)
            is Number -> raw.toInt() != 0
            else -> false
        }
    }

    companion object {
        private const val TAG = "ForceUpdateRepo"
        private const val NODE_APP_UPDATE = "appUpdate"
        private const val FIELD_LATEST_VERSION_CODE = "latestVersionCode"
        private const val FIELD_LATEST_VERSION_NAME = "latestVersionName"
        private const val FIELD_UPDATE_URL = "updateUrl"
        private const val FIELD_UPDATE_MESSAGE = "updateMessage"
        private const val FIELD_FORCE_UPDATE = "forceUpdate"
        private const val FIELD_MIN_SUPPORTED_VERSION_CODE = "minimumSupportedVersionCode"
        private const val MIN_RECHECK_INTERVAL_MS = 1_500L
    }
}

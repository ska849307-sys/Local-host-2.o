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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lifecycle-safe repository that synchronizes the `appUpdate` node from Firebase Realtime Database
 * using:
 * 1) A single live Firebase RTDB ValueEventListener (real-time updates, zero duplicates),
 * 2) An immediate SDK `get()` fetch, and
 * 3) A direct HTTPS REST fallback (`<firebaseDatabaseUrl>/appUpdate.json`) so devices with
 *    stalled WebSockets or missing Play Services still enforce Force Update within milliseconds.
 */
class ForceUpdateRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cache = ForceUpdateCache(appContext)
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .callTimeout(8, TimeUnit.SECONDS)
        .build()

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.UpToDate)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val isListening = AtomicBoolean(false)
    private val isRestFetchInFlight = AtomicBoolean(false)
    private var activeRef: DatabaseReference? = null
    private var activeListener: ValueEventListener? = null
    private var lastManualFetchElapsedMs: Long = 0L

    init {
        val installed = readInstalledVersion()
        Log.i(
            TAG,
            "Init ForceUpdateRepository | package=${appContext.packageName} | " +
                "installedVersionName='${installed.versionName}' | installedVersionCode=${installed.versionCode}"
        )
        evaluateCachedPolicy(isOfflineFallback = false)
    }

    fun startListening() {
        val installed = readInstalledVersion()
        Log.i(
            TAG,
            "startListening() called on launch | installedVersionName='${installed.versionName}' | " +
                "installedVersionCode=${installed.versionCode}"
        )

        if (!isListening.compareAndSet(false, true)) {
            Log.d(TAG, "startListening() skipped: listener already active")
            return
        }

        val resolvedDbUrl = resolveDatabaseUrl()
        Log.i(TAG, "Resolved Firebase Database URL='$resolvedDbUrl' | target path='$NODE_APP_UPDATE'")

        // Always kick off direct HTTPS REST fetch on launch as well so Force Update triggers immediately
        // even if Firebase RTDB WebSocket handshake is slow or blocked on the user's network/TV box.
        if (!resolvedDbUrl.isNullOrBlank()) {
            fetchViaRestFallback(resolvedDbUrl, reason = "app_launch")
        }

        val ref = resolveAppUpdateReference(resolvedDbUrl)
        if (ref == null) {
            Log.w(TAG, "Firebase SDK DatabaseReference unavailable; relying on REST/cached fallback")
            isListening.set(false)
            if (resolvedDbUrl.isNullOrBlank()) {
                evaluateCachedPolicy(isOfflineFallback = true)
            }
            return
        }

        Log.i(TAG, "Attaching single ValueEventListener on Firebase ref='$ref' (path='${ref.key}')")
        _isChecking.value = true
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.i(
                    TAG,
                    "ValueEventListener.onDataChange fired | exists=${snapshot.exists()} | " +
                        "ref='${snapshot.ref}' | rawValue=${snapshot.value}"
                )
                _isChecking.value = false
                handleSnapshot(snapshot, source = "RTDB_ValueEventListener")
            }

            override fun onCancelled(error: DatabaseError) {
                _isChecking.value = false
                Log.w(
                    TAG,
                    "Firebase appUpdate listener cancelled: code=${error.code}, message='${error.message}', details='${error.details}'"
                )
                if (!resolvedDbUrl.isNullOrBlank()) {
                    fetchViaRestFallback(resolvedDbUrl, reason = "listener_cancelled")
                } else {
                    enforceCachedIfUnsupported()
                }
            }
        }

        activeRef = ref
        activeListener = listener
        try {
            ref.addValueEventListener(listener)
            // Also run an immediate one-shot SDK get() on launch to force fresh server read.
            ref.get()
                .addOnSuccessListener { snapshot ->
                    Log.i(
                        TAG,
                        "Launch ref.get() succeeded | exists=${snapshot.exists()} | rawValue=${snapshot.value}"
                    )
                    _isChecking.value = false
                    handleSnapshot(snapshot, source = "RTDB_LaunchGet")
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "Launch ref.get() failed: ${err.message}")
                    if (!resolvedDbUrl.isNullOrBlank()) {
                        fetchViaRestFallback(resolvedDbUrl, reason = "launch_get_failed")
                    } else {
                        _isChecking.value = false
                        enforceCachedIfUnsupported()
                    }
                }
        } catch (t: Throwable) {
            _isChecking.value = false
            isListening.set(false)
            activeRef = null
            activeListener = null
            Log.w(TAG, "Failed to attach Firebase appUpdate listener", t)
            if (!resolvedDbUrl.isNullOrBlank()) {
                fetchViaRestFallback(resolvedDbUrl, reason = "attach_exception")
            } else {
                enforceCachedIfUnsupported()
            }
        }
    }

    fun stopListening() {
        Log.i(TAG, "stopListening() removing Firebase listener and cancelling background scope")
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
        repoScope.cancel()
    }

    /**
     * Re-verifies the currently installed app version and fetches fresh Firebase data
     * (e.g., when returning from the update website or tapping "Check Again").
     */
    fun recheckNow(forceFetch: Boolean = false) {
        val installed = readInstalledVersion()
        Log.i(
            TAG,
            "recheckNow(forceFetch=$forceFetch) | installedVersionName='${installed.versionName}' | " +
                "installedVersionCode=${installed.versionCode}"
        )

        // Immediately re-evaluate current installed version against cached policy.
        // If user already installed the new version, this unlocks right away.
        evaluateCachedPolicy(isOfflineFallback = false)

        if (!isListening.get()) {
            startListening()
        }

        val now = SystemClock.elapsedRealtime()
        if (!forceFetch && (now - lastManualFetchElapsedMs) < MIN_RECHECK_INTERVAL_MS) {
            Log.d(TAG, "recheckNow() throttled (${now - lastManualFetchElapsedMs}ms since last fetch)")
            return
        }
        lastManualFetchElapsedMs = now

        val resolvedDbUrl = resolveDatabaseUrl()
        if (!resolvedDbUrl.isNullOrBlank()) {
            fetchViaRestFallback(resolvedDbUrl, reason = if (forceFetch) "manual_recheck" else "resume_recheck")
        }

        val ref = activeRef ?: resolveAppUpdateReference(resolvedDbUrl) ?: run {
            if (resolvedDbUrl.isNullOrBlank()) {
                enforceCachedIfUnsupported()
            }
            return
        }

        _isChecking.value = true
        try {
            ref.get()
                .addOnSuccessListener { snapshot ->
                    Log.i(
                        TAG,
                        "recheckNow ref.get() succeeded | exists=${snapshot.exists()} | rawValue=${snapshot.value}"
                    )
                    _isChecking.value = false
                    handleSnapshot(snapshot, source = "RTDB_RecheckGet")
                }
                .addOnFailureListener { err ->
                    _isChecking.value = false
                    Log.w(TAG, "Firebase appUpdate manual fetch failed: ${err.message}")
                    if (resolvedDbUrl.isNullOrBlank()) {
                        enforceCachedIfUnsupported()
                    }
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
            val code = PackageInfoCompat.getLongVersionCode(packageInfo)
            val name = packageInfo.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
            InstalledAppVersion(
                versionCode = code,
                versionName = name
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to read installed package version", t)
            InstalledAppVersion(versionCode = 0L, versionName = "1.0.0")
        }
    }

    private fun handleSnapshot(snapshot: DataSnapshot, source: String) {
        val installed = readInstalledVersion()
        if (!snapshot.exists()) {
            Log.w(TAG, "[$source] Firebase node '$NODE_APP_UPDATE' does not exist (snapshot.exists=false)")
            enforceCachedIfUnsupported()
            return
        }

        val rawForce = snapshot.child(FIELD_FORCE_UPDATE).value
        val rawLatestCode = snapshot.child(FIELD_LATEST_VERSION_CODE).value
        val rawLatestName = snapshot.child(FIELD_LATEST_VERSION_NAME).value
        val rawMinSupported = snapshot.child(FIELD_MIN_SUPPORTED_VERSION_CODE).value
        val rawUrl = snapshot.child(FIELD_UPDATE_URL).value
        val rawMessage = snapshot.child(FIELD_UPDATE_MESSAGE).value

        Log.i(
            TAG,
            "[$source] Raw Firebase fields -> " +
                "latestVersionCode=$rawLatestCode (${rawLatestCode?.javaClass?.simpleName}), " +
                "latestVersionName=$rawLatestName (${rawLatestName?.javaClass?.simpleName}), " +
                "minimumSupportedVersionCode=$rawMinSupported (${rawMinSupported?.javaClass?.simpleName}), " +
                "forceUpdate=$rawForce (${rawForce?.javaClass?.simpleName}), " +
                "updateUrl=$rawUrl, updateMessage=$rawMessage"
        )

        val config = parseConfig(snapshot)
        applyVerifiedConfig(config, installed, source)
    }

    private fun fetchViaRestFallback(databaseUrl: String, reason: String) {
        if (!isRestFetchInFlight.compareAndSet(false, true)) {
            Log.d(TAG, "REST fallback skipped (already in-flight) | reason=$reason")
            return
        }

        val cleanBase = databaseUrl.trim().trimEnd('/')
        val restUrl = "$cleanBase/$NODE_APP_UPDATE.json"
        Log.i(TAG, "[REST:$reason] Fetching Firebase RTDB JSON from '$restUrl'")

        repoScope.launch {
            try {
                val request = Request.Builder()
                    .url(restUrl)
                    .get()
                    .header("Accept", "application/json")
                    .header("Cache-Control", "no-cache")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val code = response.code
                    val body = response.body?.string()?.trim().orEmpty()
                    Log.i(TAG, "[REST:$reason] HTTP $code | body=$body")

                    if (!response.isSuccessful || body.isEmpty() || body == "null") {
                        Log.w(TAG, "[REST:$reason] Unsuccessful or empty Firebase REST response (HTTP $code)")
                        _isChecking.value = false
                        enforceCachedIfUnsupported()
                        return@use
                    }

                    val config = parseJsonConfig(body)
                    if (config == null) {
                        Log.w(TAG, "[REST:$reason] Failed to parse JSON body into AppUpdateConfig")
                        _isChecking.value = false
                        enforceCachedIfUnsupported()
                        return@use
                    }

                    val installed = readInstalledVersion()
                    _isChecking.value = false
                    applyVerifiedConfig(config, installed, source = "RTDB_REST_$reason")
                }
            } catch (t: Throwable) {
                Log.w(TAG, "[REST:$reason] Network/REST fetch failed: ${t.javaClass.simpleName}: ${t.message}")
                _isChecking.value = false
                enforceCachedIfUnsupported()
            } finally {
                isRestFetchInFlight.set(false)
            }
        }
    }

    private fun applyVerifiedConfig(
        config: AppUpdateConfig,
        installed: InstalledAppVersion,
        source: String
    ) {
        Log.i(
            TAG,
            "[$source] Parsed AppUpdateConfig -> " +
                "latestVersionCode=${config.latestVersionCode}, " +
                "latestVersionName='${config.latestVersionName}', " +
                "minimumSupportedVersionCode=${config.minimumSupportedVersionCode}, " +
                "forceUpdate=${config.forceUpdate} (Boolean), " +
                "updateUrl='${config.updateUrl}', " +
                "updateMessage='${config.updateMessage}'"
        )

        if (!config.hasValidVersionInfo()) {
            Log.w(TAG, "[$source] Parsed config has no valid version info; preserving cached enforcement")
            enforceCachedIfUnsupported()
            return
        }

        cache.save(config)
        val evaluated = UpdatePolicyEvaluator.evaluate(
            config = config,
            installed = installed,
            isCachedOfflineEnforcement = false
        )
        Log.i(TAG, "[$source] Emitting UpdateUiState -> ${evaluated.javaClass.simpleName}")
        _updateState.value = evaluated
    }

    private fun evaluateCachedPolicy(isOfflineFallback: Boolean) {
        val cached = cache.load()
        if (cached == null) {
            Log.d(TAG, "evaluateCachedPolicy(offline=$isOfflineFallback): no cached config yet")
            return
        }
        val installed = readInstalledVersion()
        val evaluated = UpdatePolicyEvaluator.evaluate(
            config = cached,
            installed = installed,
            isCachedOfflineEnforcement = isOfflineFallback
        )
        val nextState = when (evaluated) {
            is UpdateUiState.ForceUpdate -> evaluated
            is UpdateUiState.UpToDate -> UpdateUiState.UpToDate
            is UpdateUiState.OptionalUpdate -> {
                if (isOfflineFallback) UpdateUiState.UpToDate else evaluated
            }
        }
        Log.i(
            TAG,
            "evaluateCachedPolicy(offline=$isOfflineFallback) -> ${nextState.javaClass.simpleName} " +
                "(installed=${installed.versionName}/${installed.versionCode}, cachedLatest=${cached.latestVersionName}/${cached.latestVersionCode})"
        )
        _updateState.value = nextState
    }

    private fun enforceCachedIfUnsupported() {
        val cached = cache.load()
        if (cached == null) {
            Log.d(TAG, "enforceCachedIfUnsupported(): no cached config present")
            return
        }
        val installed = readInstalledVersion()
        val evaluated = UpdatePolicyEvaluator.evaluate(
            config = cached,
            installed = installed,
            isCachedOfflineEnforcement = true
        )
        if (evaluated is UpdateUiState.ForceUpdate) {
            Log.i(TAG, "enforceCachedIfUnsupported() -> keeping FORCE UPDATE from cached policy")
            _updateState.value = evaluated
        } else if (evaluated is UpdateUiState.UpToDate) {
            Log.i(TAG, "enforceCachedIfUnsupported() -> installed version satisfies cached policy -> UpToDate")
            _updateState.value = UpdateUiState.UpToDate
        }
    }

    private fun resolveDatabaseUrl(): String? {
        return try {
            val app = FirebaseApp.getApps(appContext).firstOrNull()
                ?: FirebaseApp.initializeApp(appContext)

            val fromOptions = app?.options?.databaseUrl?.trim().orEmpty()
            if (fromOptions.isNotEmpty()) {
                Log.d(TAG, "Database URL resolved from FirebaseOptions.databaseUrl: $fromOptions")
                return fromOptions
            }

            // Fallback to google-services generated string resource `firebase_database_url`
            val resId = appContext.resources.getIdentifier(
                "firebase_database_url",
                "string",
                appContext.packageName
            )
            if (resId != 0) {
                val fromRes = appContext.getString(resId).trim()
                if (fromRes.isNotEmpty()) {
                    Log.d(TAG, "Database URL resolved from R.string.firebase_database_url: $fromRes")
                    return fromRes
                }
            }

            // Fallback from FirebaseOptions.projectId if google-services.json omitted firebase_url
            val projectId = app?.options?.projectId?.trim().orEmpty()
            if (projectId.isNotEmpty()) {
                val derived = "https://$projectId-default-rtdb.firebaseio.com"
                Log.d(TAG, "Database URL derived from FirebaseOptions.projectId: $derived")
                return derived
            }

            Log.w(TAG, "Unable to resolve Firebase Database URL: FirebaseApp not initialized and no firebase_database_url resource found")
            null
        } catch (t: Throwable) {
            Log.w(TAG, "Error resolving Firebase Database URL: ${t.message}")
            null
        }
    }

    private fun resolveAppUpdateReference(resolvedDbUrl: String?): DatabaseReference? {
        return try {
            val app = FirebaseApp.getApps(appContext).firstOrNull()
                ?: FirebaseApp.initializeApp(appContext)
                ?: run {
                    Log.w(TAG, "FirebaseApp.initializeApp() returned null (check app/google-services.json)")
                    return null
                }

            val database = if (!resolvedDbUrl.isNullOrBlank()) {
                FirebaseDatabase.getInstance(app, resolvedDbUrl)
            } else {
                FirebaseDatabase.getInstance(app)
            }
            val ref = database.reference.child(NODE_APP_UPDATE)
            Log.d(TAG, "Firebase DatabaseReference created: $ref")
            ref
        } catch (t: Throwable) {
            Log.w(TAG, "Firebase Realtime Database unavailable: ${t.message}", t)
            null
        }
    }

    private fun parseConfig(snapshot: DataSnapshot): AppUpdateConfig {
        return AppUpdateConfig(
            latestVersionCode = parseLongValue(snapshot.child(FIELD_LATEST_VERSION_CODE).value),
            latestVersionName = parseStringValue(snapshot.child(FIELD_LATEST_VERSION_NAME).value),
            updateUrl = parseStringValue(snapshot.child(FIELD_UPDATE_URL).value),
            updateMessage = parseStringValue(snapshot.child(FIELD_UPDATE_MESSAGE).value),
            forceUpdate = parseBooleanValue(snapshot.child(FIELD_FORCE_UPDATE).value),
            minimumSupportedVersionCode = parseLongValue(snapshot.child(FIELD_MIN_SUPPORTED_VERSION_CODE).value)
        )
    }

    companion object {
        private const val TAG = "LocalCastForceUpdate"
        private const val NODE_APP_UPDATE = "appUpdate"
        private const val FIELD_LATEST_VERSION_CODE = "latestVersionCode"
        private const val FIELD_LATEST_VERSION_NAME = "latestVersionName"
        private const val FIELD_UPDATE_URL = "updateUrl"
        private const val FIELD_UPDATE_MESSAGE = "updateMessage"
        private const val FIELD_FORCE_UPDATE = "forceUpdate"
        private const val FIELD_MIN_SUPPORTED_VERSION_CODE = "minimumSupportedVersionCode"
        private const val MIN_RECHECK_INTERVAL_MS = 1_500L

        internal fun parseJsonConfig(rawJson: String): AppUpdateConfig? {
            return try {
                val root = JSONObject(rawJson)
                // Support both direct `/appUpdate.json` object and wrapped `{"appUpdate": {...}}`
                val node = root.optJSONObject(NODE_APP_UPDATE) ?: root
                AppUpdateConfig(
                    latestVersionCode = parseLongValue(node.opt(FIELD_LATEST_VERSION_CODE)),
                    latestVersionName = parseStringValue(node.opt(FIELD_LATEST_VERSION_NAME)),
                    updateUrl = parseStringValue(node.opt(FIELD_UPDATE_URL)),
                    updateMessage = parseStringValue(node.opt(FIELD_UPDATE_MESSAGE)),
                    forceUpdate = parseBooleanValue(node.opt(FIELD_FORCE_UPDATE)),
                    minimumSupportedVersionCode = parseLongValue(node.opt(FIELD_MIN_SUPPORTED_VERSION_CODE))
                )
            } catch (_: Throwable) {
                null
            }
        }

        internal fun parseLongValue(raw: Any?): Long {
            if (raw == null || raw == JSONObject.NULL) return 0L
            return when (raw) {
                is Number -> raw.toLong()
                is String -> raw.trim().toLongOrNull() ?: 0L
                else -> 0L
            }
        }

        internal fun parseStringValue(raw: Any?): String {
            if (raw == null || raw == JSONObject.NULL) return ""
            return raw.toString().trim()
        }

        internal fun parseBooleanValue(raw: Any?): Boolean {
            if (raw == null || raw == JSONObject.NULL) return false
            return when (raw) {
                is Boolean -> raw
                is String -> raw.trim().equals("true", ignoreCase = true) || raw.trim() == "1"
                is Number -> raw.toInt() != 0
                else -> false
            }
        }
    }
}

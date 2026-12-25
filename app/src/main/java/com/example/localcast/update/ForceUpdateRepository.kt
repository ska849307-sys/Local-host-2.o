package com.example.localcast.update

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Lifecycle-safe repository that synchronizes the `appUpdate` node from Firebase Realtime Database
 * on real Android phones, Android TVs, and emulators using:
 * 1) A single live Firebase RTDB ValueEventListener (real-time updates, zero duplicates),
 * 2) An immediate SDK `get()` fetch (`database.goOnline()`),
 * 3) A direct HTTPS REST fetch (`<firebaseDatabaseUrl>/appUpdate.json`, `CacheControl.FORCE_NETWORK`)
 *    with automatic retry/backoff so devices with stalled WebSockets, slow cellular wake-up, or
 *    missing Google Play Services still enforce Force Update reliably, and
 * 4) A ConnectivityManager NetworkCallback that automatically rechecks as soon as internet returns.
 */
class ForceUpdateRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cache = ForceUpdateCache(appContext)
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.UpToDate)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val isListening = AtomicBoolean(false)
    private val isRestFetchInFlight = AtomicBoolean(false)
    private val hasVerifiedServerResponse = AtomicBoolean(false)
    private val lastRestSuccessElapsedMs = AtomicLong(0L)

    private var activeRef: DatabaseReference? = null
    private var activeListener: ValueEventListener? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var lastManualFetchElapsedMs: Long = 0L

    init {
        val installed = readInstalledVersion()
        Log.i(
            TAG,
            "Init ForceUpdateRepository | package=${appContext.packageName} | " +
                "installedVersionName='${installed.versionName}' | installedVersionCode=${installed.versionCode} | " +
                "device=${Build.MANUFACTURER} ${Build.MODEL} (SDK ${Build.VERSION.SDK_INT})"
        )
        logGoogleServicesDiagnostics()
        logConnectivityDiagnostics("init")
        evaluateCachedPolicy(isOfflineFallback = false)
    }

    fun startListening() {
        val installed = readInstalledVersion()
        Log.i(
            TAG,
            "startListening() | installedVersionName='${installed.versionName}' | " +
                "installedVersionCode=${installed.versionCode}"
        )
        logConnectivityDiagnostics("startListening")
        registerNetworkCallbackIfNeeded()

        val resolvedDbUrl = resolveDatabaseUrl()
        Log.i(TAG, "Resolved Firebase Database URL='$resolvedDbUrl' | target path='$NODE_APP_UPDATE'")

        if (!isListening.compareAndSet(false, true)) {
            Log.d(TAG, "startListening(): SDK listener already active; verifying fresh fetch")
            if (!hasVerifiedServerResponse.get() && !resolvedDbUrl.isNullOrBlank()) {
                fetchViaRestWithRetry(resolvedDbUrl, reason = "start_retry")
            }
            return
        }

        // Kick off direct HTTPS REST fetch with retry immediately so Force Update appears fast
        // on real devices even if RTDB WebSockets stall or cellular network is waking up.
        if (!resolvedDbUrl.isNullOrBlank()) {
            fetchViaRestWithRetry(resolvedDbUrl, reason = "app_launch")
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
                    fetchViaRestWithRetry(resolvedDbUrl, reason = "listener_cancelled")
                } else {
                    enforceCachedIfUnsupported()
                }
            }
        }

        activeRef = ref
        activeListener = listener
        try {
            ref.addValueEventListener(listener)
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
                    Log.w(TAG, "Launch ref.get() failed: ${err.javaClass.simpleName}: ${err.message}")
                    if (!resolvedDbUrl.isNullOrBlank()) {
                        fetchViaRestWithRetry(resolvedDbUrl, reason = "launch_get_failed")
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
                fetchViaRestWithRetry(resolvedDbUrl, reason = "attach_exception")
            } else {
                enforceCachedIfUnsupported()
            }
        }
    }

    fun stopListening() {
        Log.i(TAG, "stopListening() removing Firebase listener, network callback, and cancelling scope")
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
        unregisterNetworkCallback()
        repoScope.cancel()
    }

    /**
     * Re-verifies the currently installed app version and fetches fresh Firebase data
     * (e.g., on app launch, returning from the update website, network restoration, or "Check Again").
     */
    fun recheckNow(forceFetch: Boolean = false) {
        val installed = readInstalledVersion()
        Log.i(
            TAG,
            "recheckNow(forceFetch=$forceFetch) | installedVersionName='${installed.versionName}' | " +
                "installedVersionCode=${installed.versionCode} | hasVerifiedServer=${hasVerifiedServerResponse.get()}"
        )
        logConnectivityDiagnostics("recheckNow")

        // Immediately re-evaluate current installed version against cached policy.
        // If user already installed the new version, this unlocks right away.
        evaluateCachedPolicy(isOfflineFallback = false)

        if (!isListening.get()) {
            startListening()
        }

        val now = SystemClock.elapsedRealtime()
        val shouldBypassThrottle = forceFetch || !hasVerifiedServerResponse.get()
        if (!shouldBypassThrottle && (now - lastManualFetchElapsedMs) < MIN_RECHECK_INTERVAL_MS) {
            Log.d(TAG, "recheckNow() throttled (${now - lastManualFetchElapsedMs}ms since last fetch)")
            return
        }
        lastManualFetchElapsedMs = now

        val resolvedDbUrl = resolveDatabaseUrl()
        if (!resolvedDbUrl.isNullOrBlank()) {
            fetchViaRestWithRetry(
                resolvedDbUrl,
                reason = if (forceFetch) "manual_recheck" else "resume_recheck"
            )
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
                    Log.w(TAG, "Firebase appUpdate manual fetch failed: ${err.javaClass.simpleName}: ${err.message}")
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
        applyVerifiedConfig(config, installed, source, fromRest = false)
    }

    private fun fetchViaRestWithRetry(databaseUrl: String, reason: String) {
        if (!isRestFetchInFlight.compareAndSet(false, true)) {
            Log.d(TAG, "REST fetch skipped (already in-flight) | reason=$reason")
            return
        }

        val cleanBase = databaseUrl.trim().trimEnd('/')
        val restUrl = "$cleanBase/$NODE_APP_UPDATE.json"
        Log.i(TAG, "[REST:$reason] Starting direct HTTPS GET to '$restUrl'")

        repoScope.launch {
            try {
                val backoffDelaysMs = longArrayOf(0L, 1_500L, 3_500L)
                for (attempt in backoffDelaysMs.indices) {
                    val waitMs = backoffDelaysMs[attempt]
                    if (waitMs > 0L) {
                        Log.i(TAG, "[REST:$reason] Retrying attempt ${attempt + 1}/${backoffDelaysMs.size} after ${waitMs}ms")
                        delay(waitMs)
                    }
                    if (attempt > 0 && hasVerifiedServerResponse.get()) {
                        Log.d(TAG, "[REST:$reason] Skipping retry because fresh server config already arrived")
                        return@launch
                    }

                    val succeeded = executeSingleRestRequest(restUrl, "$reason#${attempt + 1}")
                    if (succeeded) {
                        return@launch
                    }
                }
                Log.w(TAG, "[REST:$reason] All ${backoffDelaysMs.size} REST attempts failed; checking cached policy")
                _isChecking.value = false
                enforceCachedIfUnsupported()
            } finally {
                isRestFetchInFlight.set(false)
            }
        }
    }

    private fun executeSingleRestRequest(restUrl: String, tagReason: String): Boolean {
        return try {
            val request = Request.Builder()
                .url(restUrl)
                .get()
                .cacheControl(CacheControl.FORCE_NETWORK)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache, no-store")
                .build()

            httpClient.newCall(request).execute().use { response ->
                val code = response.code
                val body = response.body?.string()?.trim().orEmpty()
                Log.i(TAG, "[REST:$tagReason] HTTP $code | body=$body")

                if (code == 401 || code == 403) {
                    Log.e(
                        TAG,
                        "[REST:$tagReason] PERMISSION DENIED (HTTP $code)! Verify Firebase Realtime Database Rules allow public .read on 'appUpdate'."
                    )
                    return true // Do not retry permission error
                }

                if (!response.isSuccessful || body.isEmpty() || body == "null") {
                    Log.w(TAG, "[REST:$tagReason] Unsuccessful or empty Firebase REST response (HTTP $code)")
                    return false
                }

                val config = parseJsonConfig(body)
                if (config == null) {
                    Log.w(TAG, "[REST:$tagReason] Failed to parse JSON body into AppUpdateConfig")
                    return false
                }

                val installed = readInstalledVersion()
                _isChecking.value = false
                lastRestSuccessElapsedMs.set(SystemClock.elapsedRealtime())
                applyVerifiedConfig(config, installed, source = "RTDB_REST_$tagReason", fromRest = true)
                true
            }
        } catch (t: Throwable) {
            Log.w(TAG, "[REST:$tagReason] Network/REST fetch failed: ${t.javaClass.simpleName}: ${t.message}")
            false
        }
    }

    private fun applyVerifiedConfig(
        config: AppUpdateConfig,
        installed: InstalledAppVersion,
        source: String,
        fromRest: Boolean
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

        // Prevent a stale local RTDB SDK cache event within 2s of a fresh FORCE_NETWORK REST fetch
        // from temporarily downgrading a newly received ForceUpdate state.
        if (!fromRest) {
            val restAgeMs = SystemClock.elapsedRealtime() - lastRestSuccessElapsedMs.get()
            val current = _updateState.value
            if (lastRestSuccessElapsedMs.get() > 0L && restAgeMs in 0L..2_000L && current is UpdateUiState.ForceUpdate) {
                val candidate = UpdatePolicyEvaluator.evaluate(config, installed, false)
                if (candidate !is UpdateUiState.ForceUpdate && config.latestVersionCode < current.config.latestVersionCode) {
                    Log.w(
                        TAG,
                        "[$source] Ignoring stale SDK snapshot (latest=${config.latestVersionCode}) " +
                            "because fresh REST fetch ${restAgeMs}ms ago returned newer ForceUpdate (latest=${current.config.latestVersionCode})"
                    )
                    return
                }
            }
        }

        hasVerifiedServerResponse.set(true)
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

    private fun registerNetworkCallbackIfNeeded() {
        if (networkCallback != null) return
        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    Log.i(TAG, "NetworkCallback.onAvailable -> checking update if needed (hasVerified=${hasVerifiedServerResponse.get()})")
                    if (!hasVerifiedServerResponse.get()) {
                        recheckNow(forceFetch = true)
                    }
                }

                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    if (validated && !hasVerifiedServerResponse.get()) {
                        Log.i(TAG, "NetworkCallback.onCapabilitiesChanged (VALIDATED internet gained) -> triggering update check")
                        recheckNow(forceFetch = true)
                    }
                }
            }
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, callback)
            networkCallback = callback
            Log.d(TAG, "Registered ConnectivityManager.NetworkCallback for automatic internet recovery")
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to register NetworkCallback: ${t.message}")
        }
    }

    private fun unregisterNetworkCallback() {
        val cb = networkCallback ?: return
        networkCallback = null
        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.unregisterNetworkCallback(cb)
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to unregister NetworkCallback: ${t.message}")
        }
    }

    private fun logGoogleServicesDiagnostics() {
        val appId = readStringResource("google_app_id")
        val projectId = readStringResource("project_id")
        val dbUrlRes = readStringResource("firebase_database_url")
        val firebaseApps = try {
            FirebaseApp.getApps(appContext)
        } catch (_: Throwable) {
            emptyList()
        }
        Log.i(
            TAG,
            "google-services.json check -> " +
                "google_app_id_present=${!appId.isNullOrBlank()}, " +
                "project_id='${projectId.orEmpty()}', " +
                "firebase_database_url_res='${dbUrlRes.orEmpty()}', " +
                "initializedFirebaseApps=${firebaseApps.size}"
        )
        if (appId.isNullOrBlank() && firebaseApps.isEmpty()) {
            Log.e(
                TAG,
                "CRITICAL: google_app_id resource is missing and FirebaseApp is empty! " +
                    "This APK was built WITHOUT app/google-services.json."
            )
        }
    }

    private fun logConnectivityDiagnostics(stage: String) {
        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (cm == null) {
                Log.w(TAG, "[$stage] ConnectivityManager unavailable")
                return
            }
            val active = cm.activeNetwork
            val caps = if (active != null) cm.getNetworkCapabilities(active) else null
            val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            val isValidated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
            val transport = when {
                caps == null -> "NONE"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "OTHER"
            }
            Log.i(TAG, "[$stage] Connectivity -> transport=$transport, hasInternet=$hasInternet, validated=$isValidated")
        } catch (t: Throwable) {
            Log.w(TAG, "[$stage] Connectivity diagnostics error: ${t.message}")
        }
    }

    private fun readStringResource(name: String): String? {
        return try {
            val resId = appContext.resources.getIdentifier(name, "string", appContext.packageName)
            if (resId != 0) appContext.getString(resId).trim().takeIf { it.isNotEmpty() } else null
        } catch (_: Throwable) {
            null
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
            val fromRes = readStringResource("firebase_database_url")
            if (!fromRes.isNullOrBlank()) {
                Log.d(TAG, "Database URL resolved from R.string.firebase_database_url: $fromRes")
                return fromRes
            }

            // Fallback from FirebaseOptions.projectId or project_id resource if google-services.json omitted firebase_url
            val projectId = app?.options?.projectId?.trim()?.takeIf { it.isNotEmpty() }
                ?: readStringResource("project_id")
            if (!projectId.isNullOrBlank()) {
                val derived = "https://$projectId-default-rtdb.firebaseio.com"
                Log.d(TAG, "Database URL derived from projectId='$projectId': $derived")
                return derived
            }

            Log.w(
                TAG,
                "google-services.json resources missing in this APK; falling back to default Firebase RTDB URL for Force Update REST check"
            )
            DEFAULT_FIREBASE_DATABASE_URL
        } catch (t: Throwable) {
            Log.w(TAG, "Error resolving Firebase Database URL: ${t.message}; using default fallback")
            DEFAULT_FIREBASE_DATABASE_URL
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
            try {
                database.goOnline()
            } catch (_: Throwable) {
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
        private const val DEFAULT_FIREBASE_DATABASE_URL = "https://local-cast-d990c-default-rtdb.firebaseio.com"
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

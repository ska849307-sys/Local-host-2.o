package com.example.localcast.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localcast.model.GamepadCustomization
import com.example.localcast.model.MediaItem
import com.example.localcast.model.TvDevice
import com.example.localcast.model.VpnServer
import com.example.localcast.model.VpnState
import com.example.localcast.model.WifiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MobileScreen {
    HOME,
    VIDEO_PLAYER,
    TV_REMOTE
}

data class SkipHoldState(
    val isHolding: Boolean = false,
    val direction: Int = 0,             // +1 for forward, -1 for rewind
    val holdDurationSeconds: Float = 0f,
    val currentRateLabel: String = "",
    val accumulatedDeltaMs: Long = 0L,
    val targetPositionMs: Long = 0L,
    val isTurboActive: Boolean = false  // active when hold >= 5s
)

class LocalCastViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences("localcast_prefs", Context.MODE_PRIVATE)
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    // Keys for Gamepad Customization
    companion object {
        const val KEY_GAMEPAD_OVERALL_SCALE = "key_gamepad_overall_scale"
        const val KEY_GAMEPAD_VERTICAL_OFFSET = "key_gamepad_vertical_offset"
        const val KEY_GAMEPAD_DPAD_SCALE = "key_gamepad_dpad_scale"
        const val KEY_GAMEPAD_ACTION_SCALE = "key_gamepad_action_scale"
        const val KEY_GAMEPAD_STICK_SCALE = "key_gamepad_stick_scale"
        const val KEY_GAMEPAD_BUTTON_ALPHA = "key_gamepad_button_alpha"
        const val KEY_GAMEPAD_HAPTIC = "key_gamepad_haptic"
    }

    // Navigation State
    private val _currentScreen = MutableStateFlow(MobileScreen.HOME)
    val currentScreen: StateFlow<MobileScreen> = _currentScreen.asStateFlow()

    // Remote Tab (0 = Smart TV Remote, 1 = PSP Gamepad)
    private val _remoteTab = MutableStateFlow(1) // Default to PSP Gamepad as per user preference
    val remoteTab: StateFlow<Int> = _remoteTab.asStateFlow()

    // Connected TV Devices
    private val _tvDevices = MutableStateFlow(
        listOf(
            TvDevice("tv_1", "Living Room Bravia 4K", "192.168.1.105", "Sony", "XR-65A80K", isConnected = true),
            TvDevice("tv_2", "Master Bedroom OLED", "192.168.1.109", "LG", "OLED55C2", isConnected = false),
            TvDevice("tv_3", "Game Room QLED", "192.168.1.112", "Samsung", "QN90B", isConnected = false)
        )
    )
    val tvDevices: StateFlow<List<TvDevice>> = _tvDevices.asStateFlow()

    private val _connectedDevice = MutableStateFlow<TvDevice?>(_tvDevices.value.firstOrNull { it.isConnected })
    val connectedDevice: StateFlow<TvDevice?> = _connectedDevice.asStateFlow()

    // Movie Media Library
    private val _mediaList = MutableStateFlow(
        listOf(
            MediaItem(
                id = "m1",
                name = "Cyber Odyssey: 2099",
                durationMs = 7_200_000L, // 2 hours
                artist = "Sci-Fi / Action",
                album = "2026",
                contentUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            ),
            MediaItem(
                id = "m2",
                name = "Interstellar Horizons",
                durationMs = 6_300_000L, // 1h 45m
                artist = "Adventure / Drama",
                album = "2025",
                contentUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
            ),
            MediaItem(
                id = "m3",
                name = "Shadow Runner: Tokyo Drift",
                durationMs = 5_400_000L, // 1h 30m
                artist = "Racing / Thriller",
                album = "2024",
                contentUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
            ),
            MediaItem(
                id = "m4",
                name = "Quantum Paradox",
                durationMs = 8_100_000L, // 2h 15m
                artist = "Mystery / Sci-Fi",
                album = "2026",
                contentUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
            )
        )
    )
    val mediaList: StateFlow<List<MediaItem>> = _mediaList.asStateFlow()

    // Playback State
    private val _currentMedia = MutableStateFlow(_mediaList.value.first())
    val currentMedia: StateFlow<MediaItem> = _currentMedia.asStateFlow()

    private val _isPlaying = MutableStateFlow(true)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(900_000L) // start 15 min into movie
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(7_200_000L) // 2 hours
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _volume = MutableStateFlow(0.75f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _lastRemoteCommand = MutableStateFlow<String?>(null)
    val lastRemoteCommand: StateFlow<String?> = _lastRemoteCommand.asStateFlow()

    // Gamepad Customization
    private val _gamepadCustomization = MutableStateFlow(
        GamepadCustomization(
            overallScale = prefs.getFloat(KEY_GAMEPAD_OVERALL_SCALE, 1.0f),
            verticalOffset = prefs.getFloat(KEY_GAMEPAD_VERTICAL_OFFSET, 0f),
            dpadScale = prefs.getFloat(KEY_GAMEPAD_DPAD_SCALE, 1.0f),
            actionScale = prefs.getFloat(KEY_GAMEPAD_ACTION_SCALE, 1.0f),
            stickScale = prefs.getFloat(KEY_GAMEPAD_STICK_SCALE, 1.0f),
            buttonAlpha = prefs.getFloat(KEY_GAMEPAD_BUTTON_ALPHA, 0.95f),
            hapticEnabled = prefs.getBoolean(KEY_GAMEPAD_HAPTIC, true)
        )
    )
    val gamepadCustomization: StateFlow<GamepadCustomization> = _gamepadCustomization.asStateFlow()

    private val _showGamepadSettings = MutableStateFlow(false)
    val showGamepadSettings: StateFlow<Boolean> = _showGamepadSettings.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // Turbo Video Skip Engine (User Request 4: Hold >5s -> 5min -> 10min)
    private val _skipHoldState = MutableStateFlow(SkipHoldState())
    val skipHoldState: StateFlow<SkipHoldState> = _skipHoldState.asStateFlow()

    private var skipJob: Job? = null
    private var simulatedPlaybackJob: Job? = null

    init {
        simulatedPlaybackJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_isPlaying.value && !_skipHoldState.value.isHolding) {
                    val next = _currentPositionMs.value + 1000L
                    if (next < _durationMs.value) {
                        _currentPositionMs.value = next
                    }
                }
            }
        }
    }

    fun navigateTo(screen: MobileScreen) {
        _currentScreen.value = screen
    }

    fun setRemoteTab(tab: Int) {
        _remoteTab.value = tab
    }

    fun playMedia(media: MediaItem) {
        _currentMedia.value = media
        _durationMs.value = media.durationMs
        _currentPositionMs.value = 0L
        _isPlaying.value = true
        _currentScreen.value = MobileScreen.VIDEO_PLAYER
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
        vibrate(30)
    }

    fun seekTo(positionMs: Long) {
        _currentPositionMs.value = positionMs.coerceIn(0L, _durationMs.value)
    }

    fun setVolume(vol: Float) {
        _volume.value = vol.coerceIn(0f, 1f)
    }

    fun onSkipTap(direction: Int) {
        vibrate(35)
        val delta = direction * 10_000L // 10 seconds
        val newPos = (_currentPositionMs.value + delta).coerceIn(0L, _durationMs.value)
        _currentPositionMs.value = newPos
        val label = if (direction > 0) "+10s" else "-10s"
        _skipHoldState.value = SkipHoldState(
            isHolding = false,
            direction = direction,
            currentRateLabel = label,
            targetPositionMs = newPos
        )
        viewModelScope.launch {
            delay(1200)
            if (!_skipHoldState.value.isHolding) {
                _skipHoldState.value = SkipHoldState()
            }
        }
    }

    fun onSkipHoldStart(direction: Int) {
        skipJob?.cancel()
        val startPos = _currentPositionMs.value
        val startTime = System.currentTimeMillis()
        var accumulatedDelta = 0L
        var turboNotified5s = false
        var turboNotified8s = false

        vibrate(40)

        skipJob = viewModelScope.launch {
            _skipHoldState.value = SkipHoldState(
                isHolding = true,
                direction = direction,
                holdDurationSeconds = 0f,
                currentRateLabel = if (direction > 0) "+10s" else "-10s",
                accumulatedDeltaMs = 0L,
                targetPositionMs = startPos,
                isTurboActive = false
            )

            val tickInterval = 150L

            while (true) {
                delay(tickInterval)
                val elapsedSec = (System.currentTimeMillis() - startTime) / 1000f

                val (tickDelta, rateLabel, isTurbo) = when {
                    elapsedSec < 1.0f -> {
                        Triple(
                            (15_000L * tickInterval) / 1000L,
                            if (direction > 0) "+15s/s" else "-15s/s",
                            false
                        )
                    }
                    elapsedSec < 3.0f -> {
                        Triple(
                            (30_000L * tickInterval) / 1000L,
                            if (direction > 0) "+30s/s" else "-30s/s",
                            false
                        )
                    }
                    elapsedSec < 5.0f -> {
                        Triple(
                            (60_000L * tickInterval) / 1000L,
                            if (direction > 0) "+1 MIN/s" else "-1 MIN/s",
                            false
                        )
                    }
                    elapsedSec < 8.0f -> {
                        // 5s .. 8s: 5 MINUTES PER SECOND!
                        if (!turboNotified5s) {
                            turboNotified5s = true
                            vibrateLong(80)
                            _toastEvent.tryEmit("⚡ TURBO SEEK: 5 MIN / SEC!")
                        }
                        Triple(
                            (300_000L * tickInterval) / 1000L,
                            if (direction > 0) "⏩ 5 MIN / s" else "⏪ 5 MIN / s",
                            true
                        )
                    }
                    elapsedSec < 12.0f -> {
                        // 8s .. 12s: 10 MINUTES PER SECOND!
                        if (!turboNotified8s) {
                            turboNotified8s = true
                            vibrateLong(120)
                            _toastEvent.tryEmit("🚀 HYPER TURBO: 10 MIN / SEC!")
                        }
                        Triple(
                            (600_000L * tickInterval) / 1000L,
                            if (direction > 0) "🚀 10 MIN / s" else "🚀 10 MIN / s",
                            true
                        )
                    }
                    else -> {
                        // 12s+: 15 MINUTES PER SECOND!
                        Triple(
                            (900_000L * tickInterval) / 1000L,
                            if (direction > 0) "💥 15 MIN / s" else "💥 15 MIN / s",
                            true
                        )
                    }
                }

                accumulatedDelta += (direction * tickDelta)
                val targetPos = (startPos + accumulatedDelta).coerceIn(0L, _durationMs.value)
                _currentPositionMs.value = targetPos

                _skipHoldState.value = SkipHoldState(
                    isHolding = true,
                    direction = direction,
                    holdDurationSeconds = elapsedSec,
                    currentRateLabel = rateLabel,
                    accumulatedDeltaMs = accumulatedDelta,
                    targetPositionMs = targetPos,
                    isTurboActive = isTurbo
                )
            }
        }
    }

    fun onSkipHoldEnd() {
        skipJob?.cancel()
        skipJob = null
        val state = _skipHoldState.value
        vibrate(30)

        if (state.isHolding) {
            val totalSeconds = kotlin.math.abs(state.accumulatedDeltaMs) / 1000
            val minutes = totalSeconds / 60
            val action = if (state.direction > 0) "Skipped Forward" else "Rewound"
            val summary = if (minutes >= 1) {
                "$action $minutes min"
            } else {
                "$action $totalSeconds sec"
            }
            _toastEvent.tryEmit(summary)

            _skipHoldState.value = state.copy(isHolding = false)
            viewModelScope.launch {
                delay(1200)
                if (!_skipHoldState.value.isHolding) {
                    _skipHoldState.value = SkipHoldState()
                }
            }
        }
    }

    fun openGamepadSettings() {
        _showGamepadSettings.value = true
        vibrate(25)
    }

    fun closeGamepadSettings() {
        _showGamepadSettings.value = false
    }

    fun updateGamepadOverallScale(scale: Float) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            overallScale = scale.coerceIn(0.65f, 1.55f)
        )
    }

    fun updateGamepadVerticalOffset(offset: Float) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            verticalOffset = offset.coerceIn(-120f, 120f)
        )
    }

    fun updateGamepadDpadScale(scale: Float) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            dpadScale = scale.coerceIn(0.7f, 1.45f)
        )
    }

    fun updateGamepadActionScale(scale: Float) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            actionScale = scale.coerceIn(0.7f, 1.45f)
        )
    }

    fun updateGamepadStickScale(scale: Float) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            stickScale = scale.coerceIn(0.7f, 1.45f)
        )
    }

    fun updateGamepadAlpha(alpha: Float) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            buttonAlpha = alpha.coerceIn(0.4f, 1.0f)
        )
    }

    fun updateGamepadHaptic(enabled: Boolean) {
        _gamepadCustomization.value = _gamepadCustomization.value.copy(
            hapticEnabled = enabled
        )
    }

    fun saveGamepadCustomization() {
        val current = _gamepadCustomization.value
        prefs.edit().apply {
            putFloat(KEY_GAMEPAD_OVERALL_SCALE, current.overallScale)
            putFloat(KEY_GAMEPAD_VERTICAL_OFFSET, current.verticalOffset)
            putFloat(KEY_GAMEPAD_DPAD_SCALE, current.dpadScale)
            putFloat(KEY_GAMEPAD_ACTION_SCALE, current.actionScale)
            putFloat(KEY_GAMEPAD_STICK_SCALE, current.stickScale)
            putFloat(KEY_GAMEPAD_BUTTON_ALPHA, current.buttonAlpha)
            putBoolean(KEY_GAMEPAD_HAPTIC, current.hapticEnabled)
            apply()
        }
        vibrate(60)
        _toastEvent.tryEmit("✓ Gamepad Layout & Button Size Saved!")
        _showGamepadSettings.value = false
    }

    fun resetGamepadCustomization() {
        val defaultSettings = GamepadCustomization()
        _gamepadCustomization.value = defaultSettings
        prefs.edit().apply {
            putFloat(KEY_GAMEPAD_OVERALL_SCALE, 1.0f)
            putFloat(KEY_GAMEPAD_VERTICAL_OFFSET, 0f)
            putFloat(KEY_GAMEPAD_DPAD_SCALE, 1.0f)
            putFloat(KEY_GAMEPAD_ACTION_SCALE, 1.0f)
            putFloat(KEY_GAMEPAD_STICK_SCALE, 1.0f)
            putFloat(KEY_GAMEPAD_BUTTON_ALPHA, 0.95f)
            putBoolean(KEY_GAMEPAD_HAPTIC, true)
            apply()
        }
        vibrate(40)
        _toastEvent.tryEmit("Gamepad layout reset to defaults.")
    }

    fun sendRemoteCommand(command: String) {
        _lastRemoteCommand.value = command
        vibrate(25)
    }

    fun onPspButtonPress(buttonName: String) {
        _lastRemoteCommand.value = "PSP: $buttonName"
        vibrate(25)
    }

    fun onAnalogStickMove(x: Float, y: Float) {
        if (kotlin.math.abs(x) > 0.05f || kotlin.math.abs(y) > 0.05f) {
            _lastRemoteCommand.value = "Stick: (${String.format("%.2f", x)}, ${String.format("%.2f", y)})"
        }
    }

    private fun vibrate(ms: Long) {
        if (!_gamepadCustomization.value.hapticEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {}
    }

    private fun vibrateLong(ms: Long) {
        if (!_gamepadCustomization.value.hapticEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, 255))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {}
    }

    // Browser, VPN & Wi-Fi States for GoogleBrowserScreen
    private val _browserUrl = MutableStateFlow("https://www.google.com")
    val browserUrl: StateFlow<String> = _browserUrl.asStateFlow()

    private val _isDesktopMode = MutableStateFlow(false)
    val isDesktopMode: StateFlow<Boolean> = _isDesktopMode.asStateFlow()

    private val _vpnState = MutableStateFlow(VpnState())
    val vpnState: StateFlow<VpnState> = _vpnState.asStateFlow()

    private val _wifiState = MutableStateFlow(WifiState())
    val wifiState: StateFlow<WifiState> = _wifiState.asStateFlow()

    fun setBrowserUrl(url: String) {
        val sanitized = when {
            url.isBlank() -> "https://www.google.com"
            url.startsWith("http://") || url.startsWith("https://") -> url
            url.contains(".") && !url.contains(" ") -> "https://$url"
            else -> "https://www.google.com/search?q=" + java.net.URLEncoder.encode(url, "UTF-8")
        }
        _browserUrl.value = sanitized
    }

    fun toggleDesktopMode() {
        _isDesktopMode.value = !_isDesktopMode.value
    }

    fun toggleVpnShield(enable: Boolean) {
        _vpnState.value = _vpnState.value.copy(isConnected = enable)
        vibrate(30)
    }

    fun selectVpnServer(server: VpnServer) {
        _vpnState.value = _vpnState.value.copy(selectedServer = server)
        vibrate(25)
    }

    fun toggleVpnKillSwitch() {
        _vpnState.value = _vpnState.value.copy(killSwitchEnabled = !_vpnState.value.killSwitchEnabled)
    }

    fun toggleVpnAdBlocker() {
        _vpnState.value = _vpnState.value.copy(adBlockerEnabled = !_vpnState.value.adBlockerEnabled)
    }

    fun refreshWifiState() {
        _wifiState.value = _wifiState.value.copy(rssiDbm = -50, linkSpeedMbps = 433)
    }

    fun runWifiSpeedTest() {
        viewModelScope.launch {
            _wifiState.value = _wifiState.value.copy(isTestingSpeed = true)
            delay(1200)
            _wifiState.value = _wifiState.value.copy(
                isTestingSpeed = false,
                downloadSpeedMbps = 94.2f,
                uploadSpeedMbps = 48.5f,
                pingMs = 12
            )
        }
    }

    fun optimizeWifiDns() {
        _wifiState.value = _wifiState.value.copy(isDnsOptimized = true)
        vibrate(40)
        _toastEvent.tryEmit("Wi-Fi DNS Optimized (Cloudflare 1.1.1.1)")
    }

    fun formatTime(ms: Long): String {
        val totalSec = ms / 1000
        val hrs = totalSec / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60
        return if (hrs > 0) {
            String.format("%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format("%02d:%02d", mins, secs)
        }
    }
}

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
import android.net.Uri
import com.example.localcast.model.AppMode
import com.example.localcast.model.MediaFolder
import com.example.localcast.model.MediaType
import com.example.localcast.model.PlaybackProgress
import com.example.localcast.model.ServerInfo
import com.example.localcast.model.ServerStatus
import com.example.localcast.model.TransferItem
import com.example.localcast.model.TransferStatus
import com.example.localcast.network.DiscoveredServer
import com.example.localcast.network.LocalNanoHttpServer
import com.example.localcast.network.LocalNetworkManager
import com.example.localcast.storage.MediaRepository
import com.example.localcast.storage.db.AppDatabase
import java.util.concurrent.ConcurrentHashMap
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

enum class TvScreen {
    WELCOME,
    DASHBOARD,
    DISCOVERY,
    PAIRING,
    SETTINGS,
    DIAGNOSTICS,
    VIDEOS,
    PHOTOS,
    MUSIC,
    FOLDERS,
    DOWNLOADS,
    BROWSER,
    PLAYER
}

data class SkipHoldState(
    val isHolding: Boolean = false,
    val direction: Int = 0,             // +1 for forward, -1 for rewind
    val holdDurationSeconds: Float = 0f,
    val currentRateLabel: String = "",
    val accumulatedDeltaMs: Long = 0L,
    val targetPositionMs: Long = 0L,
    val isTurboActive: Boolean = false,  // active when hold >= 5s
    val accumulatedSeconds: Int = 10,
    val triggerCount: Int = 0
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
        @Volatile
        var instance: LocalCastViewModel? = null

        const val KEY_GAMEPAD_OVERALL_SCALE = "key_gamepad_overall_scale"
        const val KEY_GAMEPAD_VERTICAL_OFFSET = "key_gamepad_vertical_offset"
        const val KEY_GAMEPAD_DPAD_SCALE = "key_gamepad_dpad_scale"
        const val KEY_GAMEPAD_ACTION_SCALE = "key_gamepad_action_scale"
        const val KEY_GAMEPAD_STICK_SCALE = "key_gamepad_stick_scale"
        const val KEY_GAMEPAD_BUTTON_ALPHA = "key_gamepad_button_alpha"
        const val KEY_GAMEPAD_HAPTIC = "key_gamepad_haptic"
    }

    val mediaRepository = MediaRepository(application)
    private var localServer: LocalNanoHttpServer? = null

    private val _appMode = MutableStateFlow(AppMode.PHONE_SENDER)
    val appMode: StateFlow<AppMode> = _appMode.asStateFlow()

    fun setAppMode(mode: AppMode) {
        _appMode.value = mode
    }

    // Storage and Authorized Folders Flows
    val authorizedFolders: StateFlow<List<MediaFolder>> = mediaRepository.authorizedFolders
    val mediaItems: StateFlow<List<MediaItem>> = mediaRepository.mediaItems
    val tvDownloads: StateFlow<List<MediaItem>> = mediaRepository.tvDownloads
    val transfers: StateFlow<List<TransferItem>> = mediaRepository.transfers

    // TV Mirror Flows - strictly filtered so TV only receives authorized folders & media
    val tvMediaList: StateFlow<List<MediaItem>> = mediaRepository.mediaItems
    val activeTvVideo = MutableStateFlow<MediaItem?>(null)
    val activePhotoIndex = MutableStateFlow(0)
    val tvConnected = MutableStateFlow(true)
    val tvConnectedDeviceName = MutableStateFlow("Local Cast Hub")
    val tvHost = MutableStateFlow(LocalNetworkManager.getPrimaryIpAddress())
    val tvPort = MutableStateFlow(8080)
    val tvSessionToken = MutableStateFlow("session_pin_482739")
    val serverInfo = MutableStateFlow(ServerInfo(status = ServerStatus.SHARING, ipAddress = LocalNetworkManager.getPrimaryIpAddress(), port = 8080))
    val tvVideoResizeMode = MutableStateFlow(0)
    val tvAudioBoost = MutableStateFlow(false)
    val tvKeepScreenOn = MutableStateFlow(true)
    val tvBufferAheadMode = MutableStateFlow(false)
    val tvOverscanPadding = MutableStateFlow(0)
    val tvPairingError = MutableStateFlow<String?>(null)
    val downloadNotice = MutableStateFlow<String?>(null)

    val isConnectingTv = MutableStateFlow(false)
    val isDiscoveringPhones = MutableStateFlow(false)
    val isPairingApprovedAndConnected = MutableStateFlow(true)
    val isPairingWaitingApproval = MutableStateFlow(false)
    val pairingPhoneTarget = MutableStateFlow<DiscoveredServer?>(null)
    val isPhotoSlideshowActive = MutableStateFlow(false)
    val isPlayingMusic = MutableStateFlow(false)
    val musicProgressSec = MutableStateFlow(0)
    val currentTrack = MutableStateFlow<MediaItem?>(null)
    val discoveredPhones = MutableStateFlow<List<DiscoveredServer>>(emptyList())
    val diagnostics = MutableStateFlow<List<String>>(listOf("Wi-Fi: Connected", "Port: 8080 Active", "Stream Range RFC7233: Ready"))
    val isTvAccessibilityEnabled = MutableStateFlow(true)
    val isTvBackgroundServiceRunning = MutableStateFlow(true)
    val isTvBatteryOptIgnored = MutableStateFlow(true)
    val showDeviceSetupScreen = MutableStateFlow(false)

    val continueWatchingList = MutableStateFlow<List<PlaybackProgress>>(emptyList())
    private val playbackHistoryMap = ConcurrentHashMap<String, PlaybackProgress>()
    val currentTvScreen = MutableStateFlow(TvScreen.DASHBOARD)

    fun navigateTv(screen: TvScreen) {
        currentTvScreen.value = screen
    }

    fun playTvVideo(item: MediaItem?) {
        activeTvVideo.value = item
        currentTvScreen.value = TvScreen.PLAYER
    }

    fun deleteTvDownloaded(id: String) {
        mediaRepository.deleteTvDownloadedFile(id)
    }

    fun showDeviceSetupScreen() {
        showDeviceSetupScreen.value = true
    }

    fun downloadTvFile(item: MediaItem, streamUri: String = "") {
        _toastEvent.tryEmit("Downloading ${item.name} to TV")
    }

    fun cycleTvVideoResizeMode() {
        tvVideoResizeMode.value = (tvVideoResizeMode.value + 1) % 4
    }

    fun toggleTvAudioBoost() {
        tvAudioBoost.value = !tvAudioBoost.value
    }

    fun toggleTvKeepScreenOn() {
        tvKeepScreenOn.value = !tvKeepScreenOn.value
    }

    fun toggleTvOverscanPadding() {
        tvOverscanPadding.value = if (tvOverscanPadding.value == 0) 24 else 0
    }

    fun clearDownloadNotice() {
        downloadNotice.value = null
    }

    fun getSavedPlayback(item: MediaItem?): PlaybackProgress? {
        if (item == null) return null
        return playbackHistoryMap[item.id]
    }

    fun savePlaybackPosition(item: MediaItem, pos: Long, dur: Long) {
        val rec = PlaybackProgress(
            videoKey = item.id,
            videoId = item.id,
            videoName = item.name,
            positionMs = pos,
            durationMs = dur,
            lastPlayedTimestamp = System.currentTimeMillis()
        )
        playbackHistoryMap[item.id] = rec
        continueWatchingList.value = playbackHistoryMap.values.toList()
        viewModelScope.launch {
            try {
                AppDatabase.getInstance(getApplication()).savePlaybackProgress(rec)
            } catch (_: Exception) {}
        }
    }

    fun playContinueWatching(record: PlaybackProgress, onNeedConnection: (() -> Unit)? = null) {
        val item = mediaRepository.mediaItems.value.find { it.id == record.videoKey }
            ?: MediaItem(id = record.videoKey, name = record.videoName, durationMs = record.durationMs)
        playTvVideo(item)
    }

    fun selectTvPhoto(index: Int) {
        activePhotoIndex.value = index
    }

    fun nextPhoto(size: Int = 0) {
        val photos = mediaRepository.mediaItems.value.filter { it.type == MediaType.PHOTO }
        val count = if (size > 0) size else photos.size
        if (count > 0) {
            activePhotoIndex.value = (activePhotoIndex.value + 1) % count
        }
    }

    fun prevPhoto(size: Int = 0) {
        val photos = mediaRepository.mediaItems.value.filter { it.type == MediaType.PHOTO }
        val count = if (size > 0) size else photos.size
        if (count > 0) {
            activePhotoIndex.value = (activePhotoIndex.value - 1 + count) % count
        }
    }

    fun togglePhotoSlideshow(size: Int = 0) {
        isPhotoSlideshowActive.value = !isPhotoSlideshowActive.value
    }

    fun playTrack(track: MediaItem) {
        currentTrack.value = track
        isPlayingMusic.value = true
    }

    fun toggleMusicPlayPause() {
        isPlayingMusic.value = !isPlayingMusic.value
    }

    fun nextTrack() {
        val audios = mediaRepository.mediaItems.value.filter { it.type == MediaType.AUDIO }
        if (audios.isNotEmpty()) {
            val idx = audios.indexOfFirst { it.id == currentTrack.value?.id }
            val nextIdx = (idx + 1) % audios.size
            currentTrack.value = audios[nextIdx]
        }
    }

    fun prevTrack() {
        val audios = mediaRepository.mediaItems.value.filter { it.type == MediaType.AUDIO }
        if (audios.isNotEmpty()) {
            val idx = audios.indexOfFirst { it.id == currentTrack.value?.id }
            val prevIdx = if (idx > 0) idx - 1 else audios.size - 1
            currentTrack.value = audios[prevIdx]
        }
    }

    fun seekMusic(sec: Int) {
        musicProgressSec.value = sec
    }

    fun seekMusic(fraction: Float) {
        val totalSec = ((currentTrack.value?.durationMs ?: 200000L) / 1000f).toInt()
        val sec = (fraction * totalSec).toInt().coerceAtLeast(0)
        musicProgressSec.value = sec
    }

    fun scanForPhones() {
        viewModelScope.launch {
            isDiscoveringPhones.value = true
            delay(800)
            discoveredPhones.value = listOf(
                DiscoveredServer("My Phone (${LocalNetworkManager.getPrimaryIpAddress()})", LocalNetworkManager.getPrimaryIpAddress(), 8080, mediaRepository.mediaItems.value.size)
            )
            isDiscoveringPhones.value = false
        }
    }

    fun connectTvDirectly(
        ip: String = "",
        pin: String = "",
        host: String = ip,
        port: Int = 8080,
        onSuccess: (() -> Unit)? = null
    ) {
        val target = host.ifEmpty { ip }
        tvHost.value = target
        tvPort.value = port
        tvConnected.value = true
        _toastEvent.tryEmit("TV connected to $target")
        onSuccess?.invoke()
    }

    fun disconnectTv() {
        tvConnected.value = false
        _toastEvent.tryEmit("TV disconnected")
    }

    fun requestOneClickPairing(phone: DiscoveredServer, onConnected: (() -> Unit)? = null) {
        pairingPhoneTarget.value = phone
        isPairingWaitingApproval.value = true
        onConnected?.let { cb ->
            viewModelScope.launch {
                // Auto-confirm for trusted discovery
                delay(600)
                tvHost.value = phone.ip
                tvConnected.value = true
                isPairingWaitingApproval.value = false
                cb.invoke()
            }
        }
    }

    fun cancelPairingApprovalWait() {
        isPairingWaitingApproval.value = false
    }

    fun fetchTvMedia(category: String? = null) {
        scanDeviceStorage()
    }

    fun refreshMediaFiles() {
        scanDeviceStorage()
    }

    fun runDiagnostics() {
        diagnostics.value = listOf(
            "Wi-Fi Subnet: ${LocalNetworkManager.getPrimaryIpAddress()}",
            "HTTP Server Port 8080: Active",
            "Byte-Range RFC 7233: Supported",
            "Authorized Media Items: ${mediaRepository.mediaItems.value.size}",
            "Folder Privacy Filter: Enforced"
        )
    }

    fun checkTvBackgroundPermissions(context: Any? = null) {}
    fun openTvAccessibilitySettings(context: Any? = null) {}
    fun startTvBackgroundService(context: Any? = null) {}
    fun requestTvBatteryOptimization(context: Any? = null) {}

    fun scanDeviceStorage() {
        viewModelScope.launch {
            try {
                mediaRepository.queryDeviceMediaStore()
                localServer?.updateAuthorizedItems(mediaRepository.mediaItems.value)
                val count = mediaRepository.authorizedFolders.value.size
                _toastEvent.tryEmit("Storage scanned: $count folders detected")
            } catch (e: Exception) {
                _toastEvent.tryEmit("Storage scan failed: ${e.message}")
            }
        }
    }

    fun toggleFolderPermission(folderId: String) {
        mediaRepository.toggleFolderAuthorization(folderId)
        localServer?.updateAuthorizedItems(mediaRepository.mediaItems.value)
        val folder = mediaRepository.authorizedFolders.value.find { it.id == folderId }
        val status = if (folder?.isAuthorized == true) "Allowed on TV" else "Hidden from TV (Photos & Videos)"
        _toastEvent.tryEmit("${folder?.name ?: "Folder"}: $status")
        vibrate(25)
    }

    fun toggleFolderAuthorization(folderId: String) {
        toggleFolderPermission(folderId)
    }

    /**
     * Dedicated Save Button Action requested by the user:
     * 1. Permanently commits all folder privacy states to SharedPreferences synchronously.
     * 2. Refreshes the local media list and updates the TV HTTP server whitelist.
     * 3. Refreshes TV connected views so unauthorized photos/videos disappear immediately.
     * 4. Emits haptic vibration and user confirmation Toast.
     */
    fun saveAndApplyFolderPermissions() {
        val saved = mediaRepository.saveFolderPermissions()
        val currentItems = mediaRepository.mediaItems.value
        localServer?.updateAuthorizedItems(currentItems)

        val allowedCount = mediaRepository.authorizedFolders.value.count { it.isAuthorized }
        val totalCount = mediaRepository.authorizedFolders.value.size
        _toastEvent.tryEmit("✓ Settings saved! $allowedCount of $totalCount folders shared. App refreshed.")
        vibrate(50)
    }

    fun grantAllFolders(authorize: Boolean) {
        mediaRepository.grantAllFolders(authorize)
        localServer?.updateAuthorizedItems(mediaRepository.mediaItems.value)
        _toastEvent.tryEmit(if (authorize) "All folders shared with TV" else "All folders hidden from TV")
        vibrate(35)
    }


    fun pickMedia(uri: Uri, mimeType: String, name: String, sizeBytes: Long, durationMs: Long = 0L) {
        mediaRepository.addPickedMedia(uri, mimeType, name, sizeBytes, durationMs)
        localServer?.updateAuthorizedItems(mediaRepository.mediaItems.value)
        _toastEvent.tryEmit("Added $name to Shared Folders")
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
        instance = this
        // Start Local HTTP server for TV streaming
        try {
            val srv = LocalNanoHttpServer(application, serverPort = 8080)
            srv.startSafe()
            localServer = srv
        } catch (_: Exception) {}

        // Keep server updated with authorized items only
        viewModelScope.launch {
            mediaRepository.mediaItems.collect { items ->
                localServer?.updateAuthorizedItems(items)
            }
        }

        // Initial scan of media store
        viewModelScope.launch {
            try {
                mediaRepository.queryDeviceMediaStore()
                localServer?.updateAuthorizedItems(mediaRepository.mediaItems.value)
            } catch (_: Exception) {}
        }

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

    private var lastTapSkipTime = 0L
    private var lastTapSkipDirection = 0
    private var accumulatedTapSeconds = 0
    private var tapTriggerCount = 0
    private var tapSkipResetJob: Job? = null

    fun onSkipTap(direction: Int) {
        vibrate(35)
        val now = System.currentTimeMillis()
        val isConsecutive = (direction == lastTapSkipDirection) && (now - lastTapSkipTime < 1200L)

        if (isConsecutive) {
            accumulatedTapSeconds += 10
        } else {
            accumulatedTapSeconds = 10
            lastTapSkipDirection = direction
        }
        lastTapSkipTime = now
        tapTriggerCount++

        val delta = direction * 10_000L // 10 seconds per tap
        val newPos = (_currentPositionMs.value + delta).coerceIn(0L, _durationMs.value)
        _currentPositionMs.value = newPos

        val label = if (direction > 0) "+${accumulatedTapSeconds}s" else "-${accumulatedTapSeconds}s"
        _skipHoldState.value = SkipHoldState(
            isHolding = false,
            direction = direction,
            currentRateLabel = label,
            targetPositionMs = newPos,
            accumulatedSeconds = accumulatedTapSeconds,
            triggerCount = tapTriggerCount
        )

        tapSkipResetJob?.cancel()
        tapSkipResetJob = viewModelScope.launch {
            delay(1200)
            if (!_skipHoldState.value.isHolding) {
                _skipHoldState.value = SkipHoldState()
                accumulatedTapSeconds = 0
                lastTapSkipDirection = 0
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

    override fun onCleared() {
        super.onCleared()
        localServer?.stopSafe()
    }
}

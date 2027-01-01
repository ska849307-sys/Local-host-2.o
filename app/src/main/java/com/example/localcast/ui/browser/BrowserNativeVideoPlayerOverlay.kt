package com.example.localcast.ui.browser

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.SystemClock
import android.view.KeyEvent
import android.view.ViewGroup
import android.webkit.CookieManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale

data class BrowserVideoLaunchRequest(
    val url: String,
    val title: String = "Video",
    val referer: String = "",
    val origin: String = "",
    val userAgent: String = "",
    val startPositionMs: Long = 0L
)

private data class PlayerHoverTarget(
    val id: String,
    val bounds: Rect,
    val onClickAt: (x: Float, y: Float) -> Unit
)

private val VIDEO_EXT_REGEX = Regex(
    "\\.(mp4|m3u8|webm|mkv|mov|mpd)([?#/]|$)",
    RegexOption.IGNORE_CASE
)

private val NON_VIDEO_EXT_REGEX = Regex(
    "\\.(ts|m4s|vtt|srt|ass|ssa|jpg|jpeg|png|gif|webp|svg|ico|css|js|woff2?|ttf|json|xml|html?|txt)([?#]|$)",
    RegexOption.IGNORE_CASE
)

private val AD_OR_SEGMENT_BLACKLIST = listOf(
    "doubleclick", "googlesyndication", "googleadservices", "adservice",
    "analytics", "imasdk", "vast", "vpaid", "adsystem", "preview.mp4",
    "trailer_thumb", "sprite"
)

fun isDirectPlayableMediaUrl(rawUrl: String?): Boolean {
    if (rawUrl.isNullOrBlank()) return false
    val url = rawUrl.trim()
    if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
        return false
    }
    val lower = url.lowercase(Locale.US)
    if (AD_OR_SEGMENT_BLACKLIST.any { lower.contains(it) }) return false
    val pathOnly = lower.substringBefore('?').substringBefore('#')
    if (NON_VIDEO_EXT_REGEX.containsMatchIn(pathOnly) && !lower.contains("m3u8") && !lower.contains("mime=video")) {
        return false
    }
    if (pathOnly.endsWith(".ts") || pathOnly.endsWith(".m4s") || pathOnly.endsWith(".vtt") || pathOnly.endsWith(".srt")) {
        return false
    }
    return VIDEO_EXT_REGEX.containsMatchIn(lower) ||
        lower.contains("/hls/") ||
        lower.contains("master.m3u8") ||
        lower.contains("index.m3u8") ||
        lower.contains("playlist.m3u8") ||
        lower.contains("format=m3u8") ||
        lower.contains("type=m3u8") ||
        lower.contains("format=hls") ||
        lower.contains("videoplayback") ||
        lower.contains("mime=video") ||
        lower.contains("mime_type=video")
}

fun mediaUrlPriority(rawUrl: String?): Int {
    if (rawUrl.isNullOrBlank()) return 0
    val lower = rawUrl.lowercase(Locale.US)
    return when {
        lower.contains("master.m3u8") -> 100
        lower.contains("index.m3u8") || lower.contains("playlist.m3u8") -> 90
        lower.contains(".m3u8") || lower.contains("/hls/") || lower.contains("format=m3u8") || lower.contains("format=hls") -> 80
        lower.contains(".mpd") -> 75
        lower.contains(".mp4") || lower.contains(".mkv") || lower.contains(".webm") || lower.contains(".mov") -> 70
        lower.contains("videoplayback") || lower.contains("mime=video") || lower.contains("mime_type=video") -> 60
        else -> 40
    }
}

private fun formatPlayerTime(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
}

private fun findHostActivity(ctx: Context): Activity? {
    var cur: Context? = ctx
    while (cur is ContextWrapper) {
        if (cur is Activity) return cur
        cur = cur.baseContext
    }
    return null
}

private fun launchExternalVideoPlayer(context: Context, request: BrowserVideoLaunchRequest): Boolean {
    return try {
        val uri = Uri.parse(request.url)
        val mime = when {
            request.url.contains("m3u8", ignoreCase = true) || request.url.contains("/hls/", ignoreCase = true) -> "application/x-mpegURL"
            request.url.contains(".mpd", ignoreCase = true) -> "application/dash+xml"
            request.url.contains(".webm", ignoreCase = true) -> "video/webm"
            else -> "video/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (request.referer.isNotBlank()) {
                putExtra("Referer", request.referer)
            }
            if (request.title.isNotBlank()) {
                putExtra("title", request.title)
            }
        }
        val chooser = Intent.createChooser(intent, "Play Video In...").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    } catch (_: Exception) {
        false
    }
}

/**
 * TV Bro-style dedicated fullscreen video player overlay with built-in smooth 60fps TV Mouse Pointer!
 * Users on Android TV can glide the arrow over Back, Aspect Ratio, VLC/App, Seek Timeline Slider
 * (click exact timestamp to jump!), -10s, Play/Pause, +10s, and Error buttons.
 */
@OptIn(UnstableApi::class)
@Composable
fun BrowserNativeVideoPlayerOverlay(
    request: BrowserVideoLaunchRequest,
    isTv: Boolean,
    onClose: () -> Unit,
    onFallbackToWebFullscreen: () -> Unit
) {
    val context = LocalContext.current
    val rootFocusRequester = remember { FocusRequester() }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var showControls by remember { mutableStateOf(true) }
    var lastInteractionTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var retryCounter by remember { mutableIntStateOf(0) }

    // Smooth TV Virtual Mouse Pointer state inside the fullscreen video player
    var isMouseMode by remember { mutableStateOf(isTv) }
    var playerWidthPx by remember { mutableFloatStateOf(1920f) }
    var playerHeightPx by remember { mutableFloatStateOf(1080f) }
    var cursorX by remember { mutableFloatStateOf(640f) }
    var cursorY by remember { mutableFloatStateOf(360f) }
    var cursorInitialized by remember { mutableStateOf(false) }
    var isClicking by remember { mutableStateOf(false) }
    var isUpHeld by remember { mutableStateOf(false) }
    var isDownHeld by remember { mutableStateOf(false) }
    var isLeftHeld by remember { mutableStateOf(false) }
    var isRightHeld by remember { mutableStateOf(false) }
    var lastKeyDownUptime by remember { mutableLongStateOf(0L) }
    var playerRootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val hoverTargets = remember { mutableStateMapOf<String, PlayerHoverTarget>() }
    var hoveredId by remember { mutableStateOf<String?>(null) }

    fun Modifier.trackPlayerHover(
        id: String,
        pad: Float = 12f,
        onClickAt: (Float, Float) -> Unit
    ): Modifier = this.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            val root = playerRootCoords
            val r = if (root != null && root.isAttached) {
                root.localBoundingBoxOf(coords)
            } else {
                coords.boundsInRoot()
            }
            hoverTargets[id] = PlayerHoverTarget(
                id = id,
                bounds = Rect(r.left - pad, r.top - pad, r.right + pad, r.bottom + pad),
                onClickAt = onClickAt
            )
        }
    }

    fun resolveHover(x: Float, y: Float): String? {
        if (!isMouseMode) return null
        val pt = Offset(x, y)
        return when {
            errorMessage != null -> hoverTargets.values
                .firstOrNull { it.id.startsWith("err_") && it.bounds.contains(pt) }
                ?.id
            showControls -> hoverTargets.values
                .firstOrNull { !it.id.startsWith("err_") && it.bounds.contains(pt) }
                ?.id
            else -> null
        }
    }

    val resizeLabel = when (resizeMode) {
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "Zoom"
        AspectRatioFrameLayout.RESIZE_MODE_FILL -> "Stretch"
        else -> "Fit"
    }

    val exoPlayer = remember(request.url, retryCounter) {
        val cookie = runCatching {
            CookieManager.getInstance().getCookie(request.url)
                ?: if (request.referer.isNotBlank()) CookieManager.getInstance().getCookie(request.referer) else null
        }.getOrNull()

        val headers = buildMap<String, String> {
            if (request.referer.isNotBlank()) put("Referer", request.referer)
            if (request.origin.isNotBlank()) put("Origin", request.origin)
            if (!cookie.isNullOrBlank()) put("Cookie", cookie)
        }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
            .setAllowCrossProtocolRedirects(true)
            .apply {
                if (request.userAgent.isNotBlank()) setUserAgent(request.userAgent)
                if (headers.isNotEmpty()) setDefaultRequestProperties(headers)
            }

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 60_000, 1_500, 3_000)
            .setBackBuffer(20_000, true)
            .build()

        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)

        val mediaItemBuilder = MediaItem.Builder()
            .setUri(request.url)
        val lowerUrl = request.url.lowercase(Locale.US)
        when {
            lowerUrl.contains(".m3u8") || lowerUrl.contains("m3u8") || lowerUrl.contains("/hls/") || lowerUrl.contains("format=hls") ->
                mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            lowerUrl.contains(".mpd") ->
                mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
            lowerUrl.contains(".webm") ->
                mediaItemBuilder.setMimeType(MimeTypes.VIDEO_WEBM)
        }

        ExoPlayer.Builder(context, renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            .build()
            .apply {
                setMediaItem(mediaItemBuilder.build())
                if (request.startPositionMs > 1_000L) {
                    seekTo(request.startPositionMs)
                }
                playWhenReady = true
                prepare()
            }
    }

    // Lock landscape on phones & keep screen immersive while native player is open
    DisposableEffect(Unit) {
        val activity = findHostActivity(context)
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (!isTv && activity != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        activity?.window?.let { window ->
            try {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } catch (_: Throwable) {}
        }
        onDispose {
            if (!isTv && activity != null) {
                activity.requestedOrientation = prevOrientation
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    errorMessage = null
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                errorMessage = "Could not play stream directly (${error.errorCodeName}). Try External Player (VLC) or Web Player."
                showControls = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Poll timeline position smoothly while playing
    LaunchedEffect(exoPlayer) {
        while (true) {
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (exoPlayer.duration > 0L) durationMs = exoPlayer.duration
            delay(500L)
        }
    }

    // Auto-hide OSD controls & mouse arrow after 5 seconds of inactivity during active playback
    LaunchedEffect(showControls, isPlaying, lastInteractionTick, errorMessage) {
        if (showControls && isPlaying && errorMessage == null) {
            delay(5_000L)
            showControls = false
            isUpHeld = false
            isDownHeld = false
            isLeftHeld = false
            isRightHeld = false
            hoveredId = null
        }
    }

    // Clear click ripple shortly after click
    LaunchedEffect(isClicking) {
        if (isClicking) {
            delay(180L)
            isClicking = false
        }
    }

    // Reset stale hover targets when OSD hides
    LaunchedEffect(showControls, errorMessage) {
        if (!showControls && errorMessage == null) {
            hoveredId = null
        }
    }

    // Smooth 60fps cursor glide engine inside fullscreen video player
    LaunchedEffect(isMouseMode, isUpHeld, isDownHeld, isLeftHeld, isRightHeld, showControls, errorMessage) {
        if (!isMouseMode || (!isUpHeld && !isDownHeld && !isLeftHeld && !isRightHeld)) {
            return@LaunchedEffect
        }
        var lastNanos = System.nanoTime()
        var currentSpeed = 540f
        val maxSpeed = 1350f
        val accelRate = 1700f

        while (isActive && (isUpHeld || isDownHeld || isLeftHeld || isRightHeld)) {
            withFrameNanos { nowNanos ->
                val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = nowNanos
                if (SystemClock.uptimeMillis() - lastKeyDownUptime > 260L) {
                    isUpHeld = false
                    isDownHeld = false
                    isLeftHeld = false
                    isRightHeld = false
                    return@withFrameNanos
                }
                currentSpeed = (currentSpeed + accelRate * dt).coerceAtMost(maxSpeed)
                var vx = 0f
                var vy = 0f
                if (isLeftHeld) vx -= 1f
                if (isRightHeld) vx += 1f
                if (isUpHeld) vy -= 1f
                if (isDownHeld) vy += 1f
                if (vx != 0f && vy != 0f) {
                    vx *= 0.7071f
                    vy *= 0.7071f
                }
                cursorX = (cursorX + vx * currentSpeed * dt).coerceIn(0f, (playerWidthPx - 6f).coerceAtLeast(10f))
                cursorY = (cursorY + vy * currentSpeed * dt).coerceIn(0f, (playerHeightPx - 6f).coerceAtLeast(10f))
                hoveredId = resolveHover(cursorX, cursorY)
                lastInteractionTick = System.currentTimeMillis()
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(80L)
        try {
            rootFocusRequester.requestFocus()
        } catch (_: Throwable) {}
    }

    fun bumpControls() {
        showControls = true
        lastInteractionTick = System.currentTimeMillis()
    }

    fun seekBy(deltaMs: Long) {
        val target = (exoPlayer.currentPosition + deltaMs).coerceIn(
            0L,
            if (exoPlayer.duration > 0L) exoPlayer.duration else Long.MAX_VALUE
        )
        exoPlayer.seekTo(target)
        currentPositionMs = target
        bumpControls()
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
        bumpControls()
    }

    BackHandler(enabled = true) {
        onClose()
    }

    val showMouseCursor = isMouseMode && (showControls || errorMessage != null)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onGloballyPositioned { playerRootCoords = it }
            .onSizeChanged { sz ->
                playerWidthPx = sz.width.toFloat()
                playerHeightPx = sz.height.toFloat()
                if (!cursorInitialized && sz.width > 0 && sz.height > 0) {
                    cursorX = sz.width / 2f
                    cursorY = sz.height * 0.78f
                    cursorInitialized = true
                }
            }
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                val code = native.keyCode
                if (native.action == KeyEvent.ACTION_UP) {
                    when (code) {
                        KeyEvent.KEYCODE_DPAD_UP -> { isUpHeld = false; return@onPreviewKeyEvent isMouseMode }
                        KeyEvent.KEYCODE_DPAD_DOWN -> { isDownHeld = false; return@onPreviewKeyEvent isMouseMode }
                        KeyEvent.KEYCODE_DPAD_LEFT -> { isLeftHeld = false; return@onPreviewKeyEvent isMouseMode }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> { isRightHeld = false; return@onPreviewKeyEvent isMouseMode }
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER -> { isClicking = false; return@onPreviewKeyEvent isMouseMode }
                    }
                    return@onPreviewKeyEvent false
                }
                if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false

                when (code) {
                    KeyEvent.KEYCODE_MEDIA_PLAY -> {
                        exoPlayer.play()
                        bumpControls()
                        true
                    }
                    KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                        exoPlayer.pause()
                        bumpControls()
                        true
                    }
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        togglePlayPause()
                        true
                    }
                    KeyEvent.KEYCODE_MEDIA_REWIND -> {
                        seekBy(-10_000L)
                        true
                    }
                    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                        seekBy(10_000L)
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        if (isMouseMode) {
                            bumpControls()
                            lastKeyDownUptime = SystemClock.uptimeMillis()
                            isUpHeld = true
                            if (native.repeatCount == 0) {
                                cursorY = (cursorY - 16f).coerceAtLeast(4f)
                                hoveredId = resolveHover(cursorX, cursorY)
                            }
                            true
                        } else {
                            bumpControls()
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (isMouseMode) {
                            bumpControls()
                            lastKeyDownUptime = SystemClock.uptimeMillis()
                            isDownHeld = true
                            if (native.repeatCount == 0) {
                                cursorY = (cursorY + 16f).coerceAtMost((playerHeightPx - 8f).coerceAtLeast(10f))
                                hoveredId = resolveHover(cursorX, cursorY)
                            }
                            true
                        } else {
                            bumpControls()
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (isMouseMode) {
                            bumpControls()
                            lastKeyDownUptime = SystemClock.uptimeMillis()
                            isLeftHeld = true
                            if (native.repeatCount == 0) {
                                cursorX = (cursorX - 16f).coerceAtLeast(4f)
                                hoveredId = resolveHover(cursorX, cursorY)
                            }
                            true
                        } else if (!showControls) {
                            seekBy(-10_000L)
                            true
                        } else {
                            bumpControls()
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (isMouseMode) {
                            bumpControls()
                            lastKeyDownUptime = SystemClock.uptimeMillis()
                            isRightHeld = true
                            if (native.repeatCount == 0) {
                                cursorX = (cursorX + 16f).coerceAtMost((playerWidthPx - 8f).coerceAtLeast(10f))
                                hoveredId = resolveHover(cursorX, cursorY)
                            }
                            true
                        } else if (!showControls) {
                            seekBy(10_000L)
                            true
                        } else {
                            bumpControls()
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        if (isMouseMode) {
                            if (native.repeatCount > 0) return@onPreviewKeyEvent true
                            isClicking = true
                            if (!showControls && errorMessage == null) {
                                // First OK wakes up controls + mouse pointer cleanly
                                bumpControls()
                                hoveredId = resolveHover(cursorX, cursorY)
                            } else {
                                val targetId = hoveredId ?: resolveHover(cursorX, cursorY)
                                val target = targetId?.let { hoverTargets[it] }
                                if (target != null) {
                                    target.onClickAt(cursorX, cursorY)
                                    bumpControls()
                                } else {
                                    togglePlayPause()
                                }
                            }
                            true
                        } else {
                            if (!showControls) {
                                togglePlayPause()
                                true
                            } else {
                                bumpControls()
                                false
                            }
                        }
                    }
                    else -> false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (showControls) showControls = false else bumpControls()
            }
            .testTag("browser_native_video_player")
    ) {
        // 100% Edge-to-Edge ExoPlayer Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = false
                    keepScreenOn = true
                    this.resizeMode = resizeMode
                    player = exoPlayer
                    setBackgroundColor(android.graphics.Color.BLACK)
                }
            },
            update = { pv ->
                if (pv.player !== exoPlayer) pv.player = exoPlayer
                pv.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering spinner
        if (isBuffering && errorMessage == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(36.dp))
            }
        }

        // Error Fallback Overlay (Retry / Web Player / External Player VLC) — clickable via Mouse too!
        errorMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSurface.copy(alpha = 0.96f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 460.dp)
                    .padding(24.dp)
                    .border(1.5.dp, CoralWarning, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CoralWarning, modifier = Modifier.size(32.dp))
                    Text("Direct Playback Failed", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                    Text(msg, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val onRetry: () -> Unit = {
                            errorMessage = null
                            isBuffering = true
                            retryCounter++
                        }
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .border(
                                    width = if (hoveredId == "err_retry") 2.dp else 0.dp,
                                    color = if (hoveredId == "err_retry") Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .trackPlayerHover("err_retry") { _, _ -> onRetry() }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        val onExt = { launchExternalVideoPlayer(context, request); Unit }
                        Button(
                            onClick = onExt,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .border(
                                    width = if (hoveredId == "err_vlc") 2.dp else 0.dp,
                                    color = if (hoveredId == "err_vlc") Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .trackPlayerHover("err_vlc") { _, _ -> onExt() }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("VLC / Other App", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onFallbackToWebFullscreen,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .border(
                                    width = if (hoveredId == "err_web") 2.dp else 0.dp,
                                    color = if (hoveredId == "err_web") TvFocusBorder else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .trackPlayerHover("err_web") { _, _ -> onFallbackToWebFullscreen() }
                        ) {
                            Text("Web Player", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Top & Bottom TV Bro-style OSD Controls (all hoverable & clickable with TV Mouse arrow!)
        AnimatedVisibility(
            visible = showControls && errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NativePlayerControlButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        label = "Back",
                        isHovered = hoveredId == "p_back",
                        onClick = onClose,
                        modifier = Modifier.trackPlayerHover("p_back") { _, _ -> onClose() },
                        testTag = "native_player_back_btn"
                    )
                    Text(
                        request.title.ifBlank { "Fullscreen Video" },
                        color = Color.White,
                        fontSize = if (isTv) 16.sp else 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    val onToggleMouse = {
                        isMouseMode = !isMouseMode
                        hoveredId = null
                        bumpControls()
                    }
                    NativePlayerControlButton(
                        icon = Icons.Default.Mouse,
                        label = if (isMouseMode) "Mouse ON" else "Mouse OFF",
                        isHovered = hoveredId == "p_mouse",
                        accent = isMouseMode,
                        onClick = onToggleMouse,
                        modifier = Modifier.trackPlayerHover("p_mouse") { _, _ -> onToggleMouse() },
                        testTag = "native_player_mouse_btn"
                    )
                    val onCycleAspect = {
                        resizeMode = when (resizeMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                        bumpControls()
                    }
                    NativePlayerControlButton(
                        icon = Icons.Default.AspectRatio,
                        label = resizeLabel,
                        isHovered = hoveredId == "p_aspect",
                        onClick = onCycleAspect,
                        modifier = Modifier.trackPlayerHover("p_aspect") { _, _ -> onCycleAspect() },
                        testTag = "native_player_aspect_btn"
                    )
                    val onExternal = { launchExternalVideoPlayer(context, request); bumpControls() }
                    NativePlayerControlButton(
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        label = "VLC / App",
                        isHovered = hoveredId == "p_ext",
                        onClick = onExternal,
                        modifier = Modifier.trackPlayerHover("p_ext") { _, _ -> onExternal() },
                        testTag = "native_player_external_btn"
                    )
                }

                // Bottom Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (durationMs > 0L) {
                        var sliderLeftPx by remember { mutableFloatStateOf(0f) }
                        var sliderWidthPx by remember { mutableFloatStateOf(1f) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(formatPlayerTime(currentPositionMs), color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (hoveredId == "p_slider") 1.5.dp else 0.dp,
                                        color = if (hoveredId == "p_slider") TvFocusBorder else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .onGloballyPositioned { coords ->
                                        if (coords.isAttached) {
                                            val root = playerRootCoords
                                            val r = if (root != null && root.isAttached) {
                                                root.localBoundingBoxOf(coords)
                                            } else {
                                                coords.boundsInRoot()
                                            }
                                            sliderLeftPx = r.left
                                            sliderWidthPx = r.width.coerceAtLeast(1f)
                                            hoverTargets["p_slider"] = PlayerHoverTarget(
                                                id = "p_slider",
                                                bounds = Rect(r.left, r.top - 16f, r.right, r.bottom + 16f),
                                                onClickAt = { clickX, _ ->
                                                    val fraction = ((clickX - sliderLeftPx) / sliderWidthPx).coerceIn(0f, 1f)
                                                    val targetMs = (fraction * durationMs.toFloat()).toLong()
                                                    exoPlayer.seekTo(targetMs)
                                                    currentPositionMs = targetMs
                                                    bumpControls()
                                                }
                                            )
                                        }
                                    }
                                    .padding(horizontal = 4.dp)
                                    .testTag("native_player_seek_slider")
                            ) {
                                Slider(
                                    value = currentPositionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                    valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                                    onValueChange = { pos ->
                                        currentPositionMs = pos.toLong()
                                        exoPlayer.seekTo(pos.toLong())
                                        bumpControls()
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (hoveredId == "p_slider") Color.White else CyanAccent,
                                        activeTrackColor = CyanAccent,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(formatPlayerTime(durationMs), color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val onRew = { seekBy(-10_000L) }
                        NativePlayerControlButton(
                            icon = Icons.Default.Replay10,
                            label = "-10s",
                            isHovered = hoveredId == "p_rew",
                            onClick = onRew,
                            modifier = Modifier.trackPlayerHover("p_rew") { _, _ -> onRew() },
                            testTag = "native_player_rew_btn"
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        val onPlayPause = { togglePlayPause() }
                        NativePlayerControlButton(
                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            label = if (isPlaying) "Pause" else "Play",
                            isHovered = hoveredId == "p_play",
                            onClick = onPlayPause,
                            accent = true,
                            modifier = Modifier.trackPlayerHover("p_play") { _, _ -> onPlayPause() },
                            testTag = "native_player_play_pause_btn"
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        val onFwd = { seekBy(10_000L) }
                        NativePlayerControlButton(
                            icon = Icons.Default.Forward10,
                            label = "+10s",
                            isHovered = hoveredId == "p_fwd",
                            onClick = onFwd,
                            modifier = Modifier.trackPlayerHover("p_fwd") { _, _ -> onFwd() },
                            testTag = "native_player_fwd_btn"
                        )
                        Spacer(modifier = Modifier.width(18.dp))
                        Text(
                            if (isTv) {
                                if (isMouseMode) "Arrow Mouse: Aim & OK on buttons or timeline • Back exit"
                                else "Remote: Left/Right seek • OK play/pause • Back exit"
                            } else {
                                "Tap screen to hide controls"
                            },
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Crisp TV Mouse Arrow Pointer overlay inside the fullscreen video player!
        if (showMouseCursor) {
            TvMouseCursorOverlay(
                cursorXProvider = { cursorX },
                cursorYProvider = { cursorY },
                isClicking = isClicking
            )
        }
    }
}

@Composable
private fun NativePlayerControlButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHovered: Boolean = false,
    accent: Boolean = false,
    testTag: String = ""
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val active = focused || isHovered
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    active -> TvCardFocused
                    accent -> CyanAccent
                    else -> DarkSurfaceCard.copy(alpha = 0.85f)
                }
            )
            .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) TvFocusBorder else if (accent) CyanAccent else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(interactionSource = interaction)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (accent && !active) Color.Black else if (active) CyanAccent else Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            label,
            color = if (accent && !active) Color.Black else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

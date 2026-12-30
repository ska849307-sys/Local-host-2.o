package com.example.localcast.ui.browser

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward10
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
import com.example.ui.theme.AmberPending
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
import java.util.Locale

data class BrowserVideoLaunchRequest(
    val url: String,
    val title: String = "Video",
    val referer: String = "",
    val origin: String = "",
    val userAgent: String = "",
    val startPositionMs: Long = 0L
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
    // Reject obvious segment/image/static assets (unless query explicitly carries m3u8 manifest)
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
 * TV Bro-style dedicated fullscreen video player overlay.
 * Launches completely separate from the WebView page with crisp 100% edge-to-edge scaling,
 * forwarded Referer/Origin/Cookie/UA headers, HLS (.m3u8) + MP4 support, D-Pad seeking,
 * aspect ratio toggle (Fit / Zoom / Fill), and External Player (VLC/MX) launch.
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

    // Auto-hide OSD controls after 4 seconds during active playback
    LaunchedEffect(showControls, isPlaying, lastInteractionTick, errorMessage) {
        if (showControls && isPlaying && errorMessage == null) {
            delay(4_000L)
            showControls = false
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false
                when (native.keyCode) {
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        if (!showControls) {
                            togglePlayPause()
                            true
                        } else {
                            // Let focused OSD buttons handle Enter when controls are visible
                            bumpControls()
                            false
                        }
                    }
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
                    KeyEvent.KEYCODE_DPAD_LEFT,
                    KeyEvent.KEYCODE_MEDIA_REWIND -> {
                        if (!showControls || native.keyCode == KeyEvent.KEYCODE_MEDIA_REWIND) {
                            seekBy(-10_000L)
                            true
                        } else {
                            bumpControls()
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT,
                    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                        if (!showControls || native.keyCode == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD) {
                            seekBy(10_000L)
                            true
                        } else {
                            bumpControls()
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (!showControls) {
                            bumpControls()
                            true
                        } else {
                            bumpControls()
                            false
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

        // Error Fallback Overlay (Retry / Web Player / External Player VLC)
        errorMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSurface.copy(alpha = 0.96f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .border(1.5.dp, CoralWarning, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = CoralWarning, modifier = Modifier.size(36.dp))
                    Text("Direct Playback Failed", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(msg, color = TextSecondary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                errorMessage = null
                                isBuffering = true
                                retryCounter++
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { launchExternalVideoPlayer(context, request) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("VLC / Other App", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onFallbackToWebFullscreen,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Web Player", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Top & Bottom TV Bro-style OSD Controls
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
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NativePlayerControlButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        label = "Back",
                        onClick = onClose,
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
                    NativePlayerControlButton(
                        icon = Icons.Default.AspectRatio,
                        label = resizeLabel,
                        onClick = {
                            resizeMode = when (resizeMode) {
                                AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                            bumpControls()
                        },
                        testTag = "native_player_aspect_btn"
                    )
                    NativePlayerControlButton(
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        label = "VLC / App",
                        onClick = { launchExternalVideoPlayer(context, request) },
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
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (durationMs > 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(formatPlayerTime(currentPositionMs), color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Slider(
                                value = currentPositionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                                valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                                onValueChange = { pos ->
                                    currentPositionMs = pos.toLong()
                                    exoPlayer.seekTo(pos.toLong())
                                    bumpControls()
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = CyanAccent,
                                    activeTrackColor = CyanAccent,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(formatPlayerTime(durationMs), color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NativePlayerControlButton(
                            icon = Icons.Default.Replay10,
                            label = "-10s",
                            onClick = { seekBy(-10_000L) },
                            testTag = "native_player_rew_btn"
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        NativePlayerControlButton(
                            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            label = if (isPlaying) "Pause" else "Play",
                            onClick = { togglePlayPause() },
                            accent = true,
                            testTag = "native_player_play_pause_btn"
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        NativePlayerControlButton(
                            icon = Icons.Default.Forward10,
                            label = "+10s",
                            onClick = { seekBy(10_000L) },
                            testTag = "native_player_fwd_btn"
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Text(
                            if (isTv) "Remote: Left/Right seek • OK play/pause • Back exit" else "Tap screen to hide controls",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativePlayerControlButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    testTag: String = ""
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    focused -> TvCardFocused
                    accent -> CyanAccent
                    else -> DarkSurfaceCard.copy(alpha = 0.85f)
                }
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) TvFocusBorder else if (accent) CyanAccent else DarkBorder,
                shape = RoundedCornerShape(10.dp)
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
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (accent && !focused) Color.Black else if (focused) CyanAccent else Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            label,
            color = if (accent && !focused) Color.Black else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

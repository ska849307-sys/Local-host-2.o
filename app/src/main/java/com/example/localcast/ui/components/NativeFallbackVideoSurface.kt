package com.example.localcast.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.TextureView
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import kotlinx.coroutines.delay

/**
 * Controller handle exposed by [NativeFallbackVideoSurface] so Phone and TV players
 * can seamlessly play/pause, seek/skip, and inspect duration/position when ExoPlayer
 * falls back to Android's native OEM MediaPlayer (Stagefright) engine.
 */
class NativePlayerHandle {
    internal var mediaPlayer: MediaPlayer? = null
    internal var isPrepared: Boolean = false
    internal var isSeeking: Boolean = false
    internal var pendingSeekTargetMs: Long = -1L

    val isPlaying: Boolean
        get() = try {
            isPrepared && (mediaPlayer?.isPlaying == true)
        } catch (_: Exception) {
            false
        }

    val currentPosition: Long
        get() = try {
            if (!isPrepared) {
                0L
            } else if (isSeeking && pendingSeekTargetMs >= 0L) {
                pendingSeekTargetMs
            } else {
                (mediaPlayer?.currentPosition ?: 0).toLong().coerceAtLeast(0L)
            }
        } catch (_: Exception) {
            0L
        }

    val duration: Long
        get() = try {
            if (isPrepared) (mediaPlayer?.duration ?: 0).toLong().coerceAtLeast(0L) else 0L
        } catch (_: Exception) {
            0L
        }

    fun play() {
        try {
            if (isPrepared && mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } catch (_: Exception) {}
    }

    fun pause() {
        try {
            if (isPrepared && mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {}
    }

    fun seekTo(positionMs: Long) {
        try {
            if (!isPrepared) return
            val mp = mediaPlayer ?: return
            val clamped = positionMs.coerceAtLeast(0L)
            isSeeking = true
            pendingSeekTargetMs = clamped
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mp.seekTo(clamped, MediaPlayer.SEEK_CLOSEST_SYNC)
            } else {
                mp.seekTo(clamped.toInt())
            }
        } catch (_: Exception) {
            isSeeking = false
            pendingSeekTargetMs = -1L
        }
    }
}

/**
 * Seamless native Android MediaPlayer fallback surface.
 *
 * Uses a hardware [SurfaceView] by default ([useSurfaceView] = true) on Android TV
 * so HEVC/10-bit/HDR/1080p/4K episodes render via the TV's dedicated video overlay
 * plane instead of showing a black screen under TextureView.
 *
 * Also waits for [MediaPlayer.OnSeekCompleteListener] before calling `start()` when
 * resuming from [startPositionMs] so OEM Stagefright builds never drop the seek and
 * restart playback at 0:00.
 */
@OptIn(UnstableApi::class)
@Composable
fun NativeFallbackVideoSurface(
    uri: String,
    startPositionMs: Long,
    keepScreenOn: Boolean,
    resizeModeIndex: Int = 0, // 0 = FIT, 1 = ZOOM, 2 = FILL
    useSurfaceView: Boolean = true,
    handle: NativePlayerHandle,
    onPrepared: (durationMs: Long) -> Unit,
    onPlayingChanged: (Boolean) -> Unit,
    onBufferingChanged: (Boolean) -> Unit,
    onVideoFrameRendered: () -> Unit = {},
    onCompleted: () -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var surfaceRef by remember(useSurfaceView) { mutableStateOf<Surface?>(null) }
    var surfaceHolderRef by remember(useSurfaceView) { mutableStateOf<SurfaceHolder?>(null) }
    var textureViewRef by remember(useSurfaceView) { mutableStateOf<TextureView?>(null) }
    var aspectFrameRef by remember(useSurfaceView) { mutableStateOf<AspectRatioFrameLayout?>(null) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }
    var viewWidth by remember { mutableIntStateOf(0) }
    var viewHeight by remember { mutableIntStateOf(0) }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    fun applyAspectRatioTransform(tv: TextureView?) {
        if (tv == null || videoWidth <= 0 || videoHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) return
        val matrix = Matrix()
        val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
        val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
        val (scaleX, scaleY) = when (resizeModeIndex) {
            2 -> 1f to 1f // Stretch / FILL
            1 -> { // Crop / ZOOM
                if (videoRatio > viewRatio) (videoRatio / viewRatio) to 1f
                else 1f to (viewRatio / videoRatio)
            }
            else -> { // FIT
                if (videoRatio > viewRatio) 1f to (viewRatio / videoRatio)
                else (videoRatio / viewRatio) to 1f
            }
        }
        matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
        tv.setTransform(matrix)
    }

    LaunchedEffect(videoWidth, videoHeight, viewWidth, viewHeight, resizeModeIndex, useSurfaceView) {
        if (useSurfaceView) {
            aspectFrameRef?.let { frame ->
                frame.resizeMode = when (resizeModeIndex) {
                    1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                if (videoWidth > 0 && videoHeight > 0) {
                    frame.setAspectRatio(videoWidth.toFloat() / videoHeight.toFloat())
                }
            }
        } else {
            applyAspectRatioTransform(textureViewRef)
        }
    }

    DisposableEffect(uri, useSurfaceView, surfaceRef, surfaceHolderRef) {
        val activeSurface = surfaceRef
        val activeHolder = surfaceHolderRef
        val isSurfaceReady = if (useSurfaceView) activeHolder != null else activeSurface != null
        if (uri.isBlank() || !isSurfaceReady) {
            return@DisposableEffect onDispose {}
        }

        onBufferingChanged(true)
        handle.isPrepared = false
        handle.isSeeking = false
        handle.pendingSeekTargetMs = -1L
        val mp = MediaPlayer()
        handle.mediaPlayer = mp
        var startAfterInitialSeekPending = false
        var startGuardRunnable: Runnable? = null

        fun startPlaybackSafely() {
            startGuardRunnable?.let { mainHandler.removeCallbacks(it) }
            startGuardRunnable = null
            if (!handle.isPrepared || handle.mediaPlayer !== mp) return
            try {
                if (!mp.isPlaying) {
                    mp.start()
                }
                onBufferingChanged(false)
                onPlayingChanged(true)
            } catch (_: Exception) {}
        }

        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build()
            )
            if (useSurfaceView && activeHolder != null) {
                mp.setDisplay(activeHolder)
            } else if (activeSurface != null) {
                mp.setSurface(activeSurface)
            }
            mp.setScreenOnWhilePlaying(keepScreenOn)

            val parsedUri = Uri.parse(uri)
            if (uri.startsWith("http://") || uri.startsWith("https://")) {
                mp.setDataSource(context, parsedUri, mapOf("Connection" to "close"))
            } else {
                mp.setDataSource(context, parsedUri)
            }

            mp.setOnVideoSizeChangedListener { _, w, h ->
                if (w > 0 && h > 0) {
                    videoWidth = w
                    videoHeight = h
                }
            }

            mp.setOnInfoListener { _, what, _ ->
                when (what) {
                    MediaPlayer.MEDIA_INFO_BUFFERING_START -> onBufferingChanged(true)
                    MediaPlayer.MEDIA_INFO_BUFFERING_END -> onBufferingChanged(false)
                    MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> {
                        onBufferingChanged(false)
                        onVideoFrameRendered()
                    }
                }
                false
            }

            mp.setOnSeekCompleteListener {
                handle.isSeeking = false
                handle.pendingSeekTargetMs = -1L
                if (startAfterInitialSeekPending) {
                    startAfterInitialSeekPending = false
                    startPlaybackSafely()
                } else {
                    onBufferingChanged(false)
                }
            }

            mp.setOnPreparedListener { preparedMp ->
                handle.isPrepared = true
                val dur = preparedMp.duration.toLong().coerceAtLeast(0L)
                if (preparedMp.videoWidth > 0 && preparedMp.videoHeight > 0) {
                    videoWidth = preparedMp.videoWidth
                    videoHeight = preparedMp.videoHeight
                }
                onPrepared(dur)

                val shouldResume = startPositionMs > 1500L && (dur <= 0L || startPositionMs < dur - 1500L)
                if (shouldResume) {
                    // Wait for OnSeekCompleteListener before calling start() so OEM TV Stagefright
                    // never drops the initial resume seek and restarts from 0:00.
                    startAfterInitialSeekPending = true
                    handle.seekTo(startPositionMs)
                    val guard = Runnable {
                        if (startAfterInitialSeekPending) {
                            startAfterInitialSeekPending = false
                            handle.isSeeking = false
                            handle.pendingSeekTargetMs = -1L
                            startPlaybackSafely()
                        }
                    }
                    startGuardRunnable = guard
                    mainHandler.postDelayed(guard, 2500L)
                } else {
                    startPlaybackSafely()
                }
            }

            mp.setOnCompletionListener {
                onPlayingChanged(false)
                onCompleted()
            }

            mp.setOnErrorListener { _, what, extra ->
                startGuardRunnable?.let { mainHandler.removeCallbacks(it) }
                startGuardRunnable = null
                handle.isPrepared = false
                handle.isSeeking = false
                handle.pendingSeekTargetMs = -1L
                onBufferingChanged(false)
                onPlayingChanged(false)
                val reason = when (what) {
                    MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "Media server died (extra $extra)"
                    MediaPlayer.MEDIA_ERROR_UNSUPPORTED -> "Unsupported media format (extra $extra)"
                    MediaPlayer.MEDIA_ERROR_MALFORMED -> "Malformed media stream (extra $extra)"
                    MediaPlayer.MEDIA_ERROR_IO -> "IO error reading video source (extra $extra)"
                    MediaPlayer.MEDIA_ERROR_TIMED_OUT -> "Media playback timed out (extra $extra)"
                    else -> "Native player error ($what / $extra)"
                }
                onError(reason)
                true
            }

            mp.prepareAsync()
        } catch (e: Exception) {
            startGuardRunnable?.let { mainHandler.removeCallbacks(it) }
            startGuardRunnable = null
            handle.isPrepared = false
            handle.isSeeking = false
            handle.pendingSeekTargetMs = -1L
            onBufferingChanged(false)
            onPlayingChanged(false)
            onError(e.localizedMessage ?: "Native player could not open video.")
        }

        onDispose {
            startGuardRunnable?.let { mainHandler.removeCallbacks(it) }
            startGuardRunnable = null
            handle.isPrepared = false
            handle.isSeeking = false
            handle.pendingSeekTargetMs = -1L
            if (handle.mediaPlayer === mp) {
                handle.mediaPlayer = null
            }
            try { mp.setOnPreparedListener(null) } catch (_: Exception) {}
            try { mp.setOnSeekCompleteListener(null) } catch (_: Exception) {}
            try { mp.setOnInfoListener(null) } catch (_: Exception) {}
            try { mp.setOnErrorListener(null) } catch (_: Exception) {}
            try { mp.setOnCompletionListener(null) } catch (_: Exception) {}
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {}
            try {
                mp.release()
            } catch (_: Exception) {}
        }
    }

    // Periodically sync playing state in case audio focus or system changed it
    LaunchedEffect(uri, useSurfaceView, surfaceRef, surfaceHolderRef) {
        while (true) {
            delay(500L)
            if (handle.isPrepared && !handle.isSeeking) {
                onPlayingChanged(handle.isPlaying)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            surfaceRef?.release()
            surfaceRef = null
            surfaceHolderRef = null
        }
    }

    if (useSurfaceView) {
        AndroidView(
            factory = { ctx ->
                AspectRatioFrameLayout(ctx).apply {
                    aspectFrameRef = this
                    resizeMode = when (resizeModeIndex) {
                        1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                    val sv = SurfaceView(ctx).apply {
                        this.keepScreenOn = keepScreenOn
                        holder.addCallback(object : SurfaceHolder.Callback {
                            override fun surfaceCreated(holder: SurfaceHolder) {
                                surfaceHolderRef = holder
                            }

                            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                                viewWidth = width
                                viewHeight = height
                                if (surfaceHolderRef !== holder) {
                                    surfaceHolderRef = holder
                                }
                            }

                            override fun surfaceDestroyed(holder: SurfaceHolder) {
                                if (surfaceHolderRef === holder) {
                                    surfaceHolderRef = null
                                }
                            }
                        })
                    }
                    addView(
                        sv,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            Gravity.CENTER
                        )
                    )
                }
            },
            update = { frame ->
                aspectFrameRef = frame
                frame.resizeMode = when (resizeModeIndex) {
                    1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                if (frame.childCount > 0) {
                    frame.getChildAt(0).keepScreenOn = keepScreenOn
                }
            },
            modifier = modifier.fillMaxSize()
        )
    } else {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    this.keepScreenOn = keepScreenOn
                    textureViewRef = this
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                            viewWidth = w
                            viewHeight = h
                            surfaceRef?.release()
                            surfaceRef = Surface(st)
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {
                            viewWidth = w
                            viewHeight = h
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            surfaceRef?.release()
                            surfaceRef = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                    }
                }
            },
            update = { tv ->
                tv.keepScreenOn = keepScreenOn
                textureViewRef = tv
            },
            modifier = modifier.fillMaxSize()
        )
    }
}

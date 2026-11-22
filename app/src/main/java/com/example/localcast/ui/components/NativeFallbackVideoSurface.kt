package com.example.localcast.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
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
import kotlinx.coroutines.delay

/**
 * Controller handle exposed by [NativeFallbackVideoSurface] so Phone and TV players
 * can seamlessly play/pause, seek/skip, and inspect duration/position when ExoPlayer
 * falls back to Android's native OEM MediaPlayer (Stagefright) engine.
 */
class NativePlayerHandle {
    internal var mediaPlayer: MediaPlayer? = null
    internal var isPrepared: Boolean = false

    val isPlaying: Boolean
        get() = try {
            isPrepared && (mediaPlayer?.isPlaying == true)
        } catch (_: Exception) {
            false
        }

    val currentPosition: Long
        get() = try {
            if (isPrepared) (mediaPlayer?.currentPosition ?: 0).toLong().coerceAtLeast(0L) else 0L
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                mp.seekTo(clamped, MediaPlayer.SEEK_CLOSEST_SYNC)
            } else {
                mp.seekTo(clamped.toInt())
            }
        } catch (_: Exception) {}
    }
}

/**
 * Seamless native Android MediaPlayer fallback surface rendered via TextureView.
 * Activates automatically if ExoPlayer rejects a non-standard container/codec
 * (e.g., OEM-supported AVI/MKV/TS/MP4 variants that play in MX Player / system player).
 */
@Composable
fun NativeFallbackVideoSurface(
    uri: String,
    startPositionMs: Long,
    keepScreenOn: Boolean,
    resizeModeIndex: Int = 0, // 0 = FIT, 1 = ZOOM, 2 = FILL
    handle: NativePlayerHandle,
    onPrepared: (durationMs: Long) -> Unit,
    onPlayingChanged: (Boolean) -> Unit,
    onBufferingChanged: (Boolean) -> Unit,
    onCompleted: () -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }
    var viewWidth by remember { mutableIntStateOf(0) }
    var viewHeight by remember { mutableIntStateOf(0) }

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

    LaunchedEffect(videoWidth, videoHeight, viewWidth, viewHeight, resizeModeIndex) {
        applyAspectRatioTransform(textureViewRef)
    }

    DisposableEffect(uri, surfaceRef) {
        val activeSurface = surfaceRef
        if (uri.isBlank() || activeSurface == null) {
            return@DisposableEffect onDispose {}
        }

        onBufferingChanged(true)
        handle.isPrepared = false
        val mp = MediaPlayer()
        handle.mediaPlayer = mp

        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build()
            )
            mp.setSurface(activeSurface)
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
                    MediaPlayer.MEDIA_INFO_BUFFERING_END,
                    MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> onBufferingChanged(false)
                }
                false
            }

            mp.setOnPreparedListener { preparedMp ->
                handle.isPrepared = true
                onBufferingChanged(false)
                val dur = preparedMp.duration.toLong().coerceAtLeast(0L)
                if (preparedMp.videoWidth > 0 && preparedMp.videoHeight > 0) {
                    videoWidth = preparedMp.videoWidth
                    videoHeight = preparedMp.videoHeight
                }
                onPrepared(dur)
                if (startPositionMs > 1500L && (dur <= 0L || startPositionMs < dur - 1500L)) {
                    handle.seekTo(startPositionMs)
                }
                preparedMp.start()
                onPlayingChanged(true)
            }

            mp.setOnCompletionListener {
                onPlayingChanged(false)
                onCompleted()
            }

            mp.setOnErrorListener { _, what, extra ->
                handle.isPrepared = false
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
            handle.isPrepared = false
            onBufferingChanged(false)
            onPlayingChanged(false)
            onError(e.localizedMessage ?: "Native player could not open video.")
        }

        onDispose {
            handle.isPrepared = false
            if (handle.mediaPlayer === mp) {
                handle.mediaPlayer = null
            }
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {}
            try {
                mp.release()
            } catch (_: Exception) {}
        }
    }

    // Periodically sync playing state in case audio focus or system changed it
    LaunchedEffect(uri, surfaceRef) {
        while (true) {
            delay(500L)
            if (handle.isPrepared) {
                onPlayingChanged(handle.isPlaying)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            surfaceRef?.release()
            surfaceRef = null
        }
    }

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

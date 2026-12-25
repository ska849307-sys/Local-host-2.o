package com.example.localcast.util

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mp4.FragmentedMp4Extractor
import androidx.media3.extractor.mp4.Mp4Extractor
import androidx.media3.extractor.ts.AdtsExtractor
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import java.io.File
import java.io.IOException

/**
 * Shared ExoPlayer builder and diagnostic/recovery utilities for both Phone and TV players.
 * Configured for:
 * - Maximum container/codec tolerance (MP4, MKV, TS, AVI, FLV, software decoder fallback)
 * - Long-running local Wi-Fi stability (Connection: close to avoid stale sockets, generous IO retries)
 * - Fast smooth keyframe seeking (30s back-buffer + 60s forward buffer + CLOSEST_SYNC)
 */
object PlayerFactoryHelper {

    @OptIn(UnstableApi::class)
    fun createExoPlayer(context: Context, preferHindiAudio: Boolean = true): ExoPlayer {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                30_000, // minBufferMs (keeps a solid 30s cushion buffered during streaming)
                90_000, // maxBufferMs (keeps 90s ahead in RAM for smooth HD/4K playback & instant skips)
                1_500,  // bufferForPlaybackMs (smooth startup without immediate stutter)
                4_000   // bufferForPlaybackAfterRebufferMs (wait 4s buffered after stall to prevent rebuffer loops)
            )
            .setBackBuffer(30_000, true) // 30s back-buffer for instant backward skips
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(45_000)
            .setAllowCrossProtocolRedirects(true)
            // Prevent Android HttpURLConnection from reusing half-closed NanoHTTPD keep-alive sockets mid-movie
            .setDefaultRequestProperties(mapOf("Connection" to "close"))

        val extractorsFactory = DefaultExtractorsFactory()
            .setConstantBitrateSeekingEnabled(true)
            .setConstantBitrateSeekingAlwaysEnabled(true)
            .setMp4ExtractorFlags(Mp4Extractor.FLAG_WORKAROUND_IGNORE_EDIT_LISTS)
            .setFragmentedMp4ExtractorFlags(FragmentedMp4Extractor.FLAG_WORKAROUND_IGNORE_EDIT_LISTS)
            .setTsExtractorFlags(
                DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES or
                    DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS
            )
            // 2 MB TS search window handles high-bitrate 1080p MPEG-TS files renamed to .mp4
            .setTsExtractorTimestampSearchBytes(2 * 1024 * 1024)
            .setAdtsExtractorFlags(AdtsExtractor.FLAG_ENABLE_CONSTANT_BITRATE_SEEKING)

        val loadErrorPolicy = object : DefaultLoadErrorHandlingPolicy(6) {
            override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                val exception = loadErrorInfo.exception
                // Fail fast on container/parser format errors so Native MediaPlayer fallback engages immediately
                if (exception is androidx.media3.common.ParserException ||
                    exception is androidx.media3.exoplayer.source.UnrecognizedInputFormatException
                ) {
                    return C.TIME_UNSET
                }
                if (exception is IOException) {
                    // Quick retries with gentle backoff for transient Wi-Fi / socket hiccups
                    return (loadErrorInfo.errorCount.toLong() * 800L).coerceAtMost(3_500L)
                }
                return super.getRetryDelayMsFor(loadErrorInfo)
            }
        }

        val mediaSourceFactory = DefaultMediaSourceFactory(context, extractorsFactory)
            .setDataSourceFactory(DefaultDataSource.Factory(context, httpDataSourceFactory))
            .setLoadErrorHandlingPolicy(loadErrorPolicy)

        // Enable software codec fallback when hardware decoders reject 10-bit / high-profile / exotic streams
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        return ExoPlayer.Builder(context, renderersFactory)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttributes, true)
            .build()
            .apply {
                playWhenReady = true
                setWakeMode(C.WAKE_MODE_NETWORK)
                volume = 1.0f
                setSeekParameters(SeekParameters.CLOSEST_SYNC)
                if (preferHindiAudio) {
                    trackSelectionParameters = trackSelectionParameters
                        .buildUpon()
                        .setPreferredAudioLanguage("hi")
                        .build()
                }
            }
    }

    /**
     * Checks whether the PlaybackException looks like a container/codec/format error that
     * Android's native Stagefright/OEM MediaPlayer may be able to play instead.
     */
    fun shouldTryNativeMediaPlayerFallback(error: PlaybackException): Boolean =
        shouldTryNativeMediaPlayerFallback(error.errorCode, error.cause)

    fun shouldTryNativeMediaPlayerFallback(errorCode: Int, cause: Throwable? = null): Boolean {
        return when (errorCode) {
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
            PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED,
            PlaybackException.ERROR_CODE_AUDIO_TRACK_WRITE_FAILED,
            PlaybackException.ERROR_CODE_IO_UNSPECIFIED -> true
            else -> {
                val causeName = cause?.javaClass?.simpleName.orEmpty()
                causeName.contains("UnrecognizedInputFormat", ignoreCase = true) ||
                    causeName.contains("ParserException", ignoreCase = true) ||
                    causeName.contains("Decoder", ignoreCase = true)
            }
        }
    }

    /**
     * Checks whether the PlaybackException is a transient network/stream interruption that
     * should trigger silent auto-reconnection on TV.
     */
    fun isNetworkOrIoError(error: PlaybackException): Boolean =
        isNetworkOrIoError(error.errorCode, error.cause)

    fun isNetworkOrIoError(errorCode: Int, cause: Throwable? = null): Boolean {
        return when (errorCode) {
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
            PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE,
            PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED,
            PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
            PlaybackException.ERROR_CODE_TIMEOUT -> true
            else -> cause is IOException
        }
    }

    /**
     * Produces a clear, helpful message instead of Media3's generic "Source error".
     */
    fun formatPlaybackError(error: PlaybackException): String =
        formatPlaybackError(
            errorCode = error.errorCode,
            errorCodeName = error.errorCodeName,
            localizedMessage = error.localizedMessage,
            cause = error.cause
        )

    fun formatPlaybackError(
        errorCode: Int,
        errorCodeName: String = PlaybackException.getErrorCodeName(errorCode),
        localizedMessage: String? = null,
        cause: Throwable? = null
    ): String {
        val rootCause = generateSequence(cause) { it.cause }.lastOrNull()
        val causeClass = rootCause?.javaClass?.simpleName.orEmpty()
        val causeMsg = rootCause?.localizedMessage?.takeIf { it.isNotBlank() }

        return when {
            causeClass.contains("UnrecognizedInputFormat", ignoreCase = true) ||
                errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ->
                "Unsupported video container format (${causeMsg ?: errorCodeName}). Try External Player if needed."
            errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED ->
                "Video header/container is non-standard or incomplete (${causeMsg ?: errorCodeName})."
            errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                "Video file not found on storage (it may have been moved or renamed)."
            errorCode == PlaybackException.ERROR_CODE_IO_NO_PERMISSION ->
                "Storage permission denied for this video. Tap Scan Media or Pick File again."
            errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                "Connection to phone interrupted (${causeMsg ?: "Wi-Fi timeout"}). Check that both devices stay on the same Wi-Fi."
            errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ->
                "Phone stream rejected request (${causeMsg ?: "HTTP error"}). Re-open LocalCast on phone if needed."
            errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ->
                "Device video/audio codec unsupported (${causeMsg ?: errorCodeName})."
            causeMsg != null ->
                "$errorCodeName: $causeMsg"
            else ->
                "${localizedMessage ?: "Playback failed"} ($errorCodeName)"
        }
    }

    /**
     * Resolves a fresh playable local URI if the cached content:// or file:// URI became stale
     * (e.g. file finished downloading, MediaStore ID changed, or temporary SAF grant expired).
     */
    fun resolveFreshLocalUri(context: Context, contentUri: String?, displayName: String?): String? {
        if (!contentUri.isNullOrBlank()) {
            if (isLocalUriReadable(context, contentUri)) {
                return contentUri
            }
        }

        if (displayName.isNullOrBlank()) return contentUri

        // Query MediaStore by exact DISPLAY_NAME to find fresh content:// URI
        try {
            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.SIZE
            )
            val selection = "${MediaStore.Video.Media.DISPLAY_NAME} = ?"
            val args = arrayOf(displayName)
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                args,
                "${MediaStore.Video.Media.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.Video.Media._ID)
                while (cursor.moveToNext()) {
                    if (idCol >= 0) {
                        val id = cursor.getLong(idCol)
                        val freshUri = ContentUris.withAppendedId(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            id
                        ).toString()
                        if (isLocalUriReadable(context, freshUri)) {
                            return freshUri
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        return contentUri
    }

    /**
     * Summary of video tracks inside the active MediaItem so the TV player can detect
     * "audio plays, black screen because video codec is unsupported / unselected" cases.
     */
    data class VideoTrackStatus(
        val hasVideoTrack: Boolean,
        val hasSupportedVideoTrack: Boolean,
        val hasSelectedVideoTrack: Boolean,
        val videoCodecSummary: String
    )

    @OptIn(UnstableApi::class)
    fun inspectVideoTrackStatus(tracks: androidx.media3.common.Tracks): VideoTrackStatus {
        var hasVideo = false
        var hasSupported = false
        var hasSelected = false
        val details = mutableListOf<String>()

        for (group in tracks.groups) {
            if (group.type != C.TRACK_TYPE_VIDEO) continue
            hasVideo = true
            if (group.isSupported) hasSupported = true
            if (group.isSelected) hasSelected = true
            for (i in 0 until group.length) {
                val fmt = group.getTrackFormat(i)
                val mime = fmt.sampleMimeType.orEmpty().ifBlank { "unknown" }
                val codec = fmt.codecs?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                val res = if (fmt.width > 0 && fmt.height > 0) " ${fmt.width}x${fmt.height}" else ""
                val sup = if (group.isTrackSupported(i)) "OK" else "UNSUPPORTED"
                details.add("$mime$codec$res [$sup]")
            }
        }

        return VideoTrackStatus(
            hasVideoTrack = hasVideo,
            hasSupportedVideoTrack = hasSupported,
            hasSelectedVideoTrack = hasSelected,
            videoCodecSummary = details.joinToString(", ")
        )
    }

    fun isLocalUriReadable(context: Context, uriStr: String): Boolean {
        return try {
            when {
                uriStr.startsWith("content://") -> {
                    val uri = Uri.parse(uriStr)
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        pfd.statSize != 0L
                    } ?: false
                }
                uriStr.startsWith("file://") || uriStr.startsWith("/") -> {
                    val path = if (uriStr.startsWith("file://")) Uri.parse(uriStr).path.orEmpty() else uriStr
                    val file = File(path)
                    file.exists() && file.canRead() && file.length() > 0L
                }
                uriStr.startsWith("http://") || uriStr.startsWith("https://") -> true
                else -> false
            }
        } catch (_: Exception) {
            false
        }
    }
}

package com.example.localcast.ui.mobile

import android.app.Activity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.localcast.ui.components.TurboSkipIndicator
import com.example.localcast.ui.components.YouTubeSkipOverlay
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.MobileScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    val currentMedia by viewModel.currentMedia.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosMs by viewModel.currentPositionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val connectedTv by viewModel.connectedDevice.collectAsState()
    val skipHoldState by viewModel.skipHoldState.collectAsState()
    val skipTapEventId by viewModel.skipTapEventId.collectAsState()
    val skipTapSeconds by viewModel.skipTapSeconds.collectAsState()

    var showControls by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(false) }
    var playerErrorMessage by remember { mutableStateOf<String?>(null) }
    var retryAttemptCount by remember { mutableIntStateOf(0) }
    var lastStablePositionMs by remember { mutableLongStateOf(0L) }
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    val streamUri = remember(currentMedia.id, currentMedia.contentUri) {
        currentMedia.contentUri.orEmpty()
    }
    val latestStreamUri by rememberUpdatedState(streamUri)

    // Build resilient ExoPlayer with network wake lock, generous HTTP timeouts, and audio focus
    val exoPlayer = remember {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
            .setAllowCrossProtocolRedirects(true)
            .setUserAgent("LocalCast-Player/1.0")

        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(DefaultLoadErrorHandlingPolicy(6))

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 60_000, 500, 1_500)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setSeekParameters(SeekParameters.CLOSEST_SYNC)
            .build().apply {
                setAudioAttributes(audioAttrs, true)
                setHandleAudioBecomingNoisy(true)
                setWakeMode(C.WAKE_MODE_NETWORK)
                playWhenReady = true
            }
    }

    // Keep screen awake during active video playback or buffering so screen timeout never causes black screen
    DisposableEffect(isPlaying, isBuffering) {
        val window = (context as? Activity)?.window
        if (isPlaying || isBuffering) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Attach Player.Listener and release ExoPlayer ONLY when VideoPlayerScreen leaves composition
    DisposableEffect(exoPlayer) {
        viewModel.setExternalPlayerAttached(true)
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_BUFFERING -> {
                        isBuffering = true
                    }
                    Player.STATE_READY -> {
                        isBuffering = false
                        playerErrorMessage = null
                        retryAttemptCount = 0
                        val dur = exoPlayer.duration
                        if (dur > 0L) {
                            viewModel.syncFromPlayer(exoPlayer.currentPosition, dur, exoPlayer.playWhenReady)
                        }
                    }
                    Player.STATE_ENDED -> {
                        isBuffering = false
                        exoPlayer.playWhenReady = false
                        viewModel.syncFromPlayer(exoPlayer.duration.coerceAtLeast(0L), exoPlayer.duration, false)
                    }
                    Player.STATE_IDLE -> {
                        isBuffering = false
                    }
                }
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                val activePlaying = playWhenReady && exoPlayer.playbackState != Player.STATE_ENDED
                viewModel.syncFromPlayer(exoPlayer.currentPosition, exoPlayer.duration, activePlaying)
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                val activeUri = latestStreamUri
                val resumePos = exoPlayer.currentPosition.coerceAtLeast(lastStablePositionMs)
                if (retryAttemptCount < 3 && activeUri.isNotEmpty()) {
                    retryAttemptCount++
                    coroutineScope.launch {
                        delay(800L * retryAttemptCount)
                        exoPlayer.setMediaItem(ExoMediaItem.fromUri(activeUri))
                        exoPlayer.prepare()
                        if (resumePos > 0L) exoPlayer.seekTo(resumePos)
                        exoPlayer.playWhenReady = true
                    }
                } else {
                    playerErrorMessage = "Stream interrupted: ${error.localizedMessage ?: "Connection lost"}. Tap Retry to resume."
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            viewModel.setExternalPlayerAttached(false)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Handle Android lifecycle (pause/resume surface cleanly to prevent black SurfaceView on resume)
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    lastStablePositionMs = exoPlayer.currentPosition.coerceAtLeast(lastStablePositionMs)
                    playerViewRef?.onPause()
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    playerViewRef?.onResume()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Load media whenever streamUri changes (without releasing ExoPlayer!)
    LaunchedEffect(streamUri) {
        if (streamUri.isNotEmpty()) {
            playerErrorMessage = null
            retryAttemptCount = 0
            isBuffering = true
            exoPlayer.setMediaItem(ExoMediaItem.fromUri(streamUri))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } else {
            isBuffering = false
        }
    }

    // Sync Play/Pause state from ViewModel controls into ExoPlayer
    LaunchedEffect(isPlaying) {
        if (streamUri.isNotEmpty()) {
            if (isPlaying && !exoPlayer.playWhenReady) {
                exoPlayer.play()
            } else if (!isPlaying && exoPlayer.playWhenReady) {
                exoPlayer.pause()
            }
        }
    }

    // Apply seek commands from ViewModel (Slider, Skip taps, Turbo hold end) directly to ExoPlayer
    LaunchedEffect(Unit) {
        viewModel.seekCommand.collect { targetMs ->
            if (latestStreamUri.isNotEmpty()) {
                val clamped = if (exoPlayer.duration > 0L) {
                    targetMs.coerceIn(0L, exoPlayer.duration)
                } else {
                    targetMs.coerceAtLeast(0L)
                }
                lastStablePositionMs = clamped
                exoPlayer.seekTo(clamped)
            }
        }
    }

    // Poll real player position smoothly while playing
    LaunchedEffect(exoPlayer, streamUri) {
        while (true) {
            if (streamUri.isNotEmpty() && exoPlayer.playbackState != Player.STATE_IDLE) {
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                if (pos > 0L) lastStablePositionMs = pos
                val dur = exoPlayer.duration
                val activePlaying = exoPlayer.playWhenReady && exoPlayer.playbackState != Player.STATE_ENDED
                if (!skipHoldState.isHolding) {
                    viewModel.syncFromPlayer(pos, dur, activePlaying)
                }
            }
            delay(400)
        }
    }

    // Auto-hide controls after 4s while playing
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying && playerErrorMessage == null) {
            delay(4000)
            showControls = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .testTag("video_player_screen")
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { showControls = !showControls },
                    onDoubleTap = { offset ->
                        val screenWidth = size.width
                        if (offset.x < screenWidth * 0.4f) {
                            viewModel.onSkipTap(-1)
                        } else if (offset.x > screenWidth * 0.6f) {
                            viewModel.onSkipTap(1)
                        } else {
                            viewModel.togglePlayPause()
                        }
                    }
                )
            }
    ) {
        if (streamUri.isNotEmpty()) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        keepScreenOn = true
                        setKeepContentOnPlayerReset(true)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        playerViewRef = this
                    }
                },
                update = { view ->
                    view.keepScreenOn = isPlaying || isBuffering
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF131D30), Color(0xFF090E17), PureBlack)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentMedia.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        // Buffering spinner so network buffering never looks like a frozen black screen
        if (isBuffering && playerErrorMessage == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PureBlack.copy(alpha = 0.72f))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    color = CyanAccent,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "Streaming...",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Stream error recovery overlay with Retry button
        if (playerErrorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard.copy(alpha = 0.95f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .border(1.5.dp, ElectricYellow.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = ElectricYellow,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = playerErrorMessage ?: "Stream error",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            playerErrorMessage = null
                            retryAttemptCount = 0
                            isBuffering = true
                            exoPlayer.setMediaItem(ExoMediaItem.fromUri(streamUri))
                            exoPlayer.prepare()
                            if (lastStablePositionMs > 0L) exoPlayer.seekTo(lastStablePositionMs)
                            exoPlayer.playWhenReady = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = PureBlack),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry Stream", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // YouTube-style left/right skip ripple + triple chevron animation for 10s/20s/30s taps
        YouTubeSkipOverlay(
            visible = !skipHoldState.isHolding && skipTapSeconds > 0 && skipHoldState.currentRateLabel.isNotEmpty(),
            isForward = skipHoldState.direction >= 0,
            accumulatedSeconds = skipTapSeconds,
            triggerId = skipTapEventId,
            modifier = Modifier.fillMaxSize()
        )

        // Turbo Hold Skip HUD (only shown when holding >5s turbo skip)
        if (skipHoldState.isHolding) {
            TurboSkipIndicator(
                skipState = skipHoldState,
                currentPosMs = currentPosMs,
                durationMs = durationMs,
                formatTime = { viewModel.formatTime(it) },
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 60.dp)
            )
        }

        AnimatedVisibility(
            visible = showControls && playerErrorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                PureBlack.copy(alpha = 0.72f),
                                PureBlack.copy(alpha = 0.25f),
                                PureBlack.copy(alpha = 0.78f)
                            )
                        )
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .testTag("video_back_button")
                                .clip(CircleShape)
                                .background(DarkSurfaceCard.copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentMedia.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (connectedTv != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(NeonGreen)
                                    )
                                    Text(
                                        text = "Casting to ${connectedTv?.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            viewModel.setRemoteTab(1)
                            viewModel.navigateTo(MobileScreen.TV_REMOTE)
                        },
                        modifier = Modifier
                            .testTag("open_gamepad_from_player")
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.2f))
                            .border(1.dp, CyanAccent, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "Gamepad Remote",
                            tint = CyanAccent
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.onSkipTap(-1) },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceCard.copy(alpha = 0.8f))
                    ) {
                        Icon(Icons.Default.Replay10, contentDescription = "-10s", tint = TextPrimary, modifier = Modifier.size(30.dp))
                    }

                    Box(
                        modifier = Modifier
                            .testTag("player_play_pause_button")
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(CyanAccent, Color(0xFF007580))))
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = { viewModel.togglePlayPause() })
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = PureBlack,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.onSkipTap(1) },
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceCard.copy(alpha = 0.8f))
                    ) {
                        Icon(Icons.Default.Forward10, contentDescription = "+10s", tint = TextPrimary, modifier = Modifier.size(30.dp))
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val progress = if (durationMs > 0) {
                        (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Slider(
                        value = progress,
                        onValueChange = { frac ->
                            viewModel.seekTo((frac * durationMs).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = CyanAccent,
                            activeTrackColor = CyanAccent,
                            inactiveTrackColor = Color(0xFF2C394E)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("video_seek_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = viewModel.formatTime(currentPosMs),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent
                        )
                        Text(
                            text = "Double-tap left/right to skip • Hold >5s for Turbo",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricYellow,
                            fontSize = 11.sp
                        )
                        Text(
                            text = viewModel.formatTime(durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureBlack.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .testTag("player_hold_rewind")
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(DarkSurfaceCard)
                                        .border(1.5.dp, CyanAccent.copy(alpha = 0.5f), CircleShape)
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onTap = { viewModel.onSkipTap(-1) },
                                                onPress = {
                                                    viewModel.onSkipHoldStart(-1)
                                                    tryAwaitRelease()
                                                    viewModel.onSkipHoldEnd()
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FastRewind,
                                        contentDescription = "Hold to Turbo Rewind",
                                        tint = CyanAccent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "Hold for Turbo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "MOVIE SKIP ACCELERATOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "5s Hold: 5 min/s | 8s Hold: 10 min/s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanAccent,
                                    fontSize = 10.sp
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .testTag("player_hold_forward")
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(DarkSurfaceCard)
                                        .border(1.5.dp, CyanAccent.copy(alpha = 0.5f), CircleShape)
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onTap = { viewModel.onSkipTap(1) },
                                                onPress = {
                                                    viewModel.onSkipHoldStart(1)
                                                    tryAwaitRelease()
                                                    viewModel.onSkipHoldEnd()
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FastForward,
                                        contentDescription = "Hold to Turbo Forward",
                                        tint = CyanAccent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = "Hold for Turbo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

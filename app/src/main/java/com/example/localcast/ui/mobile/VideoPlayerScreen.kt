package com.example.localcast.ui.mobile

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
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.ui.components.TurboSkipIndicator
import com.example.localcast.ui.components.YouTubeSkipRippleOverlay
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.MobileScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PureBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VideoPlayerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val currentMedia by viewModel.currentMedia.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosMs by viewModel.currentPositionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val connectedTv by viewModel.connectedDevice.collectAsState()
    val skipHoldState by viewModel.skipHoldState.collectAsState()

    val context = LocalContext.current
    val currentView = LocalView.current

    DisposableEffect(Unit) {
        currentView.keepScreenOn = true
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            currentView.keepScreenOn = false
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var showControls by remember { mutableStateOf(true) }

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF131D30),
                            Color(0xFF090E17),
                            PureBlack
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(CyanAccent.copy(alpha = 0.25f), Color.Transparent))
                        )
                        .border(1.5.dp, CyanAccent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Tv else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = currentMedia.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = currentMedia.genre, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(text = "•", color = TextMuted)
                    Text(text = currentMedia.year, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(text = "•", color = TextMuted)
                    Text(text = currentMedia.rating, style = MaterialTheme.typography.bodySmall, color = ElectricYellow)
                }

                if (connectedTv != null) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        modifier = Modifier.border(1.dp, NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NeonGreen))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "STREAMING TO ${connectedTv?.name?.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeonGreen
                            )
                        }
                    }
                }
            }
        }

        val isDoubleTapSkip = !skipHoldState.isHolding && skipHoldState.currentRateLabel.isNotEmpty()

        // Authentic YouTube-Style Skip Ripple Overlay on Double Tap (Left for Rewind, Right for Forward)
        YouTubeSkipRippleOverlay(
            visible = isDoubleTapSkip,
            isForward = skipHoldState.direction > 0,
            accumulatedSeconds = skipHoldState.accumulatedSeconds,
            triggerCount = skipHoldState.triggerCount,
            modifier = Modifier.align(if (skipHoldState.direction > 0) Alignment.CenterEnd else Alignment.CenterStart)
        )

        // Turbo Hold Indicator (shown only during continuous 5s+ long hold seek)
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
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureBlack.copy(alpha = 0.55f))
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .testTag("video_back_button")
                            .clip(CircleShape)
                            .background(DarkSurfaceCard)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.onSkipTap(-1) },
                        modifier = Modifier
                            .size(52.dp)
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
                            .size(52.dp)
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
                            text = "💡 Hold skip button >5s to jump 5min ➔ 10min",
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
                        colors = CardDefaults.cardColors(containerColor = PureBlack),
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

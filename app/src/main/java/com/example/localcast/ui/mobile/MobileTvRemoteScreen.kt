package com.example.localcast.ui.mobile

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.localcast.model.GamepadCustomization
import com.example.localcast.ui.components.AnalogJoystick
import com.example.localcast.ui.components.GamepadSettingsDialog
import com.example.localcast.ui.components.PspActionCluster
import com.example.localcast.ui.components.PspDpad
import com.example.localcast.ui.components.PspPillButton
import com.example.localcast.ui.components.PspShoulderTrigger
import com.example.localcast.ui.components.TurboSkipIndicator
import com.example.localcast.ui.components.YouTubeSkipOverlay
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
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileTvRemoteScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val context = LocalContext.current

    val selectedTab by viewModel.remoteTab.collectAsState()
    val connectedTv by viewModel.connectedDevice.collectAsState()
    val lastCommand by viewModel.lastRemoteCommand.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosMs by viewModel.currentPositionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val skipHoldState by viewModel.skipHoldState.collectAsState()
    val skipTapEventId by viewModel.skipTapEventId.collectAsState()
    val skipTapSeconds by viewModel.skipTapSeconds.collectAsState()
    val customization by viewModel.gamepadCustomization.collectAsState()
    val showSettings by viewModel.showGamepadSettings.collectAsState()

    // Immersive Mode Management for Landscape Gamepad
    DisposableEffect(isLandscape, selectedTab) {
        val window = (context as? Activity)?.window
        if (window != null && isLandscape && selectedTab == 1) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            val win = (context as? Activity)?.window
            if (win != null) {
                val insetsController = WindowCompat.getInsetsController(win, win.decorView)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Gamepad Settings Dialog
    if (showSettings) {
        GamepadSettingsDialog(
            customization = customization,
            onOverallScaleChange = { viewModel.updateGamepadOverallScale(it) },
            onVerticalOffsetChange = { viewModel.updateGamepadVerticalOffset(it) },
            onDpadScaleChange = { viewModel.updateGamepadDpadScale(it) },
            onActionScaleChange = { viewModel.updateGamepadActionScale(it) },
            onStickScaleChange = { viewModel.updateGamepadStickScale(it) },
            onHapticChange = { viewModel.updateGamepadHaptic(it) },
            onSave = { viewModel.saveGamepadCustomization() },
            onReset = { viewModel.resetGamepadCustomization() },
            onDismiss = { viewModel.closeGamepadSettings() }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = PureBlack,
        topBar = {
            if (!isLandscape) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = if (selectedTab == 1) "PSP Controller" else "Smart TV Remote",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = connectedTv?.name ?: "No TV Connected",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (connectedTv != null) NeonGreen else TextMuted
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("remote_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    },
                    actions = {
                        if (selectedTab == 1) {
                            IconButton(
                                onClick = { viewModel.openGamepadSettings() },
                                modifier = Modifier.testTag("gamepad_settings_top_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Gamepad Settings",
                                    tint = CyanAccent
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PureBlack,
                        navigationIconContentColor = TextPrimary,
                        titleContentColor = TextPrimary
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PureBlack)
        ) {
            // Tab Selector (Only in portrait mode)
            if (!isLandscape) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PureBlack,
                    contentColor = CyanAccent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = CyanAccent,
                            height = 3.dp
                        )
                    },
                    divider = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(DarkBorder)
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { viewModel.setRemoteTab(0) },
                        text = {
                            Text(
                                "TV Remote",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 0) CyanAccent else TextMuted
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = null,
                                tint = if (selectedTab == 0) CyanAccent else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { viewModel.setRemoteTab(1) },
                        text = {
                            Text(
                                "PSP Gamepad",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 1) CyanAccent else TextMuted
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = if (selectedTab == 1) CyanAccent else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureBlack)
            ) {
                if (selectedTab == 0 && !isLandscape) {
                    TvRemoteTab(viewModel = viewModel)
                } else {
                    PspGamepadTab(
                        viewModel = viewModel,
                        isLandscape = isLandscape,
                        customization = customization,
                        isPlaying = isPlaying,
                        currentPosMs = currentPosMs,
                        durationMs = durationMs,
                        skipState = skipHoldState,
                        lastCommand = lastCommand,
                        onOpenSettings = { viewModel.openGamepadSettings() },
                        onBack = onBack
                    )
                }

                // YouTube-style curved skip ripple + triple chevron animation for 10s/20s/30s taps
                YouTubeSkipOverlay(
                    visible = !skipHoldState.isHolding && skipTapSeconds > 0 && skipHoldState.currentRateLabel.isNotEmpty(),
                    isForward = skipHoldState.direction >= 0,
                    accumulatedSeconds = skipTapSeconds,
                    triggerId = skipTapEventId,
                    modifier = Modifier.fillMaxSize()
                )

                // Turbo Skip HUD Indicator Overlay (only when holding >5s turbo skip)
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
            }
        }
    }
}

@Composable
private fun PspGamepadTab(
    viewModel: LocalCastViewModel,
    isLandscape: Boolean,
    customization: GamepadCustomization,
    isPlaying: Boolean,
    currentPosMs: Long,
    durationMs: Long,
    skipState: com.example.localcast.viewmodel.SkipHoldState,
    lastCommand: String?,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val overallScale = customization.overallScale
    val verticalOffsetDp = customization.verticalOffset.dp
    val dpadScale = customization.dpadScale * overallScale
    val actionScale = customization.actionScale * overallScale
    val stickScale = customization.stickScale * overallScale
    val alpha = customization.buttonAlpha

    if (isLandscape) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
                .testTag("psp_gamepad_horizontal_fullscreen")
        ) {
            // TOP BAR: L Trigger, Exit/Back, Settings Button (Right Corner), R Trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PspShoulderTrigger(
                    label = "L TRIGGER",
                    onClick = { viewModel.onPspButtonPress("L_TRIGGER") },
                    modifier = Modifier.testTag("btn_psp_l_trigger")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceCard)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Exit Gamepad",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        modifier = Modifier.border(0.5.dp, DarkBorder, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lastCommand ?: "PSP LINK ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .testTag("gamepad_settings_corner_button")
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.15f))
                            .border(1.dp, CyanAccent.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Gamepad Settings",
                            tint = CyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                PspShoulderTrigger(
                    label = "R TRIGGER",
                    onClick = { viewModel.onPspButtonPress("R_TRIGGER") },
                    modifier = Modifier.testTag("btn_psp_r_trigger")
                )
            }

            // MAIN CONTROLLER BODY
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 44.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
                    .offset(y = verticalOffsetDp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT WING
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(180.dp)
                        .background(PureBlack)
                ) {
                    PspDpad(
                        scale = dpadScale,
                        alpha = alpha,
                        onDirectionPress = { viewModel.onPspButtonPress(it) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AnalogJoystick(
                        scale = stickScale,
                        alpha = alpha,
                        onMove = { x, y -> viewModel.onAnalogStickMove(x, y) }
                    )
                }

                // CENTER CONSOLE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp)
                        .background(PureBlack)
                ) {
                    Spacer(modifier = Modifier.height(2.dp))

                    MediaControlBar(
                        viewModel = viewModel,
                        isPlaying = isPlaying,
                        currentPosMs = currentPosMs,
                        durationMs = durationMs
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        PspPillButton(
                            label = "SELECT",
                            onClick = { viewModel.onPspButtonPress("SELECT") },
                            modifier = Modifier.testTag("btn_psp_select")
                        )

                        IconButton(
                            onClick = { viewModel.sendRemoteCommand("HOME") },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceCard)
                                .border(1.dp, DarkBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home",
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        PspPillButton(
                            label = "START",
                            onClick = { viewModel.onPspButtonPress("START") },
                            modifier = Modifier.testTag("btn_psp_start")
                        )
                    }
                }

                // RIGHT WING
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(180.dp)
                        .background(PureBlack)
                ) {
                    PspActionCluster(
                        scale = actionScale,
                        alpha = alpha,
                        onButtonPress = { viewModel.onPspButtonPress(it) }
                    )
                }
            }
        }
    } else {
        // PORTRAIT PSP GAMEPAD
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Brush.horizontalGradient(listOf(CyanAccent, DarkBorder)), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ScreenRotation,
                                contentDescription = "Rotate",
                                tint = ElectricYellow,
                                modifier = Modifier.size(26.dp)
                            )
                            Column {
                                Text(
                                    text = "Landscape Fullscreen Gamepad",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Rotate phone for 100% fullscreen PSP emulator layout",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .testTag("portrait_settings_button")
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = CyanAccent
                            )
                        }
                    }
                }
            }

            item {
                MediaControlBar(
                    viewModel = viewModel,
                    isPlaying = isPlaying,
                    currentPosMs = currentPosMs,
                    durationMs = durationMs
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PspShoulderTrigger(
                        label = "L TRIGGER",
                        onClick = { viewModel.onPspButtonPress("L_TRIGGER") }
                    )
                    PspShoulderTrigger(
                        label = "R TRIGGER",
                        onClick = { viewModel.onPspButtonPress("R_TRIGGER") }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = verticalOffsetDp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PspDpad(
                        scale = dpadScale,
                        alpha = alpha,
                        onDirectionPress = { viewModel.onPspButtonPress(it) }
                    )

                    PspActionCluster(
                        scale = actionScale,
                        alpha = alpha,
                        onButtonPress = { viewModel.onPspButtonPress(it) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnalogJoystick(
                        scale = stickScale,
                        alpha = alpha,
                        onMove = { x, y -> viewModel.onAnalogStickMove(x, y) }
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PspPillButton(
                            label = "SELECT",
                            onClick = { viewModel.onPspButtonPress("SELECT") }
                        )
                        PspPillButton(
                            label = "START",
                            onClick = { viewModel.onPspButtonPress("START") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaControlBar(
    viewModel: LocalCastViewModel,
    isPlaying: Boolean,
    currentPosMs: Long,
    durationMs: Long
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureBlack),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = viewModel.formatTime(currentPosMs),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
                Text(
                    text = "Hold skip >5s for Turbo (5m ➔ 10m)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Text(
                    text = viewModel.formatTime(durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // REWIND BUTTON (Continuous Hold Support)
                Box(
                    modifier = Modifier
                        .testTag("skip_rewind_button")
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceCard)
                        .border(1.dp, DarkBorder, CircleShape)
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
                        contentDescription = "Rewind",
                        tint = CyanAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // PLAY / PAUSE BUTTON
                Box(
                    modifier = Modifier
                        .testTag("play_pause_button")
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(CyanAccent, Color(0xFF00838F)))
                        )
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { viewModel.togglePlayPause() })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = PureBlack,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // FAST FORWARD BUTTON (Continuous Hold: 5s -> 5min -> 10min)
                Box(
                    modifier = Modifier
                        .testTag("skip_forward_button")
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceCard)
                        .border(1.dp, DarkBorder, CircleShape)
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
                        contentDescription = "Fast Forward",
                        tint = CyanAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TvRemoteTab(viewModel: LocalCastViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.sendRemoteCommand("POWER") },
                    modifier = Modifier
                        .testTag("remote_btn_power")
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF33141E))
                        .border(1.dp, NeonPink, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Power",
                        tint = NeonPink
                    )
                }

                IconButton(
                    onClick = { viewModel.sendRemoteCommand("INPUT_SOURCE") },
                    modifier = Modifier
                        .testTag("remote_btn_cast")
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceCard)
                        .border(1.dp, DarkBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cast,
                        contentDescription = "Source",
                        tint = CyanAccent
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceCard)
                    .border(1.5.dp, DarkBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = { viewModel.sendRemoteCommand("UP") },
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = TextPrimary, modifier = Modifier.size(32.dp))
                }

                IconButton(
                    onClick = { viewModel.sendRemoteCommand("DOWN") },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = TextPrimary, modifier = Modifier.size(32.dp))
                }

                IconButton(
                    onClick = { viewModel.sendRemoteCommand("LEFT") },
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Left", tint = TextPrimary, modifier = Modifier.size(32.dp))
                }

                IconButton(
                    onClick = { viewModel.sendRemoteCommand("RIGHT") },
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Right", tint = TextPrimary, modifier = Modifier.size(32.dp))
                }

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF263346), Color(0xFF131A26)))
                        )
                        .border(1.dp, CyanAccent.copy(alpha = 0.5f), CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { viewModel.sendRemoteCommand("OK") })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("OK", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RemoteCircleButton(icon = Icons.AutoMirrored.Filled.ArrowBack, label = "BACK") {
                    viewModel.sendRemoteCommand("BACK")
                }
                RemoteCircleButton(icon = Icons.Default.Home, label = "HOME") {
                    viewModel.sendRemoteCommand("HOME")
                }
                RemoteCircleButton(icon = Icons.Default.Menu, label = "MENU") {
                    viewModel.sendRemoteCommand("MENU")
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.sendRemoteCommand("VOL_DOWN") }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeDown, contentDescription = "Vol -", tint = TextPrimary)
                    }
                    Text("VOLUME", fontWeight = FontWeight.Bold, color = TextMuted, fontSize = 12.sp)
                    IconButton(onClick = { viewModel.sendRemoteCommand("VOL_UP") }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Vol +", tint = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(DarkSurfaceCard)
                .border(1.dp, DarkBorder, CircleShape)
        ) {
            Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(20.dp))
        }
        Text(label, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

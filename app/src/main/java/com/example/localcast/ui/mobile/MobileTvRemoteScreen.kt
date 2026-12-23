package com.example.localcast.ui.mobile

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import com.example.localcast.remote.BtHidMode
import com.example.localcast.remote.LocalCastBluetoothGamepad
import com.example.localcast.remote.TvRemoteAction
import com.example.localcast.remote.TvRemoteEventType
import com.example.localcast.viewmodel.GamepadCustomization
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.PspCircleRed
import com.example.ui.theme.PspCrossBlue
import com.example.ui.theme.PspDpadPressed
import com.example.ui.theme.PspDpadSlate
import com.example.ui.theme.PspSquarePink
import com.example.ui.theme.PspTriangleGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private fun triggerHapticTap(context: Context, strong: Boolean = false) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(
                    VibrationEffect.createOneShot(
                        if (strong) 28L else 14L,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(if (strong) 28L else 14L)
            }
        }
    } catch (_: Exception) {
    }
}

@Composable
fun MobileTvRemoteScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val targetTvIp by viewModel.targetTvIp.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val serverInfo by viewModel.serverInfo.collectAsState()
    val latency by viewModel.remoteLatency.collectAsState()
    val remoteErrorMessage by viewModel.remoteErrorMessage.collectAsState()
    val tvStatus by viewModel.tvStatusInfo.collectAsState()
    val isScanningTvs by viewModel.isScanningTvs.collectAsState()
    val discoveredTvs by viewModel.discoveredTvReceivers.collectAsState()
    val gamepadCustom by viewModel.gamepadCustomization.collectAsState()
    val pspHudState by viewModel.pspHudState.collectAsState()
    val btGamepadState by LocalCastBluetoothGamepad.state.collectAsState()

    val firstConnectedIp = serverInfo.connectedClients.firstOrNull()?.ipAddress.orEmpty()
    val effectiveIp = remember(targetTvIp, tvHost, firstConnectedIp) {
        targetTvIp.ifBlank { firstConnectedIp }.ifBlank { tvHost }.ifBlank { "127.0.0.1" }
    }

    var ipDraft by remember { mutableStateOf(if (effectiveIp == "127.0.0.1" && targetTvIp.isBlank()) "" else effectiveIp) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var isPspFullScreen by remember { mutableStateOf(false) }
    var startInHudEditMode by remember { mutableStateOf(false) }
    var showBtGamepadDialog by remember { mutableStateOf(false) }

    val ipv4Regex = remember { Regex("^((25[0-5]|2[0-4]\\d|1?\\d?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1?\\d?\\d)$") }

    // Keep ipDraft synced when a TV auto-connects or is discovered on Wi-Fi
    LaunchedEffect(targetTvIp, firstConnectedIp) {
        val candidate = targetTvIp.ifBlank { firstConnectedIp }
        if (candidate.isNotBlank() && candidate != "127.0.0.1" && ipDraft.isBlank()) {
            ipDraft = candidate
        }
    }

    LaunchedEffect(discoveredTvs) {
        val best = discoveredTvs.firstOrNull()
        if (best != null && (targetTvIp.isBlank() || remoteErrorMessage != null)) {
            ipDraft = best.ipAddress
            viewModel.setTargetTvIp(best.ipAddress)
            viewModel.pingConnectedTv(best.ipAddress)
            viewModel.checkTvStatus(best.ipAddress)
        }
    }

    LaunchedEffect(effectiveIp) {
        if (effectiveIp.isNotBlank() && effectiveIp != "127.0.0.1" && ipv4Regex.matches(effectiveIp)) {
            viewModel.checkTvStatus(effectiveIp)
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) {
            LocalCastBluetoothGamepad.refreshState(context)
            if (LocalCastBluetoothGamepad.hasBluetoothPermissions(context)) {
                LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context)
            }
        }
    }

    fun send(
        action: TvRemoteAction,
        eventType: TvRemoteEventType = TvRemoteEventType.TAP,
        param: String = "",
        dx: Float = 0f,
        dy: Float = 0f,
        x: Float = 0f,
        y: Float = 0f,
        text: String = "",
        strong: Boolean = false,
        haptic: Boolean = true
    ) {
        if (action == TvRemoteAction.GAME_RELEASE_ALL) {
            LocalCastBluetoothGamepad.releaseAllInputs()
        }
        if (haptic && eventType != TvRemoteEventType.UP) {
            triggerHapticTap(context, strong)
        }
        val destination = ipDraft.trim().ifBlank { effectiveIp }
        viewModel.sendRemoteCommand(
            tvIp = destination,
            action = action,
            eventType = eventType,
            param = param,
            dx = dx,
            dy = dy,
            x = x,
            y = y,
            text = text
        )
    }

    fun sendPspKey(action: TvRemoteAction, eventType: TvRemoteEventType, haptic: Boolean = true) {
        if (haptic && eventType != TvRemoteEventType.UP) {
            triggerHapticTap(context, false)
        }
        // Primary path: Hardware Bluetooth HID Gamepad (100% native PPSSPP Control Mapping & Gameplay!)
        val btBroken = btGamepadState.packetsSent == 0L && btGamepadState.packetsFailed >= 2L
        if (!btBroken && LocalCastBluetoothGamepad.handlePspAction(action, eventType)) {
            return
        }
        // Fallback path when Bluetooth Gamepad isn't connected yet or TX is failing: Wi-Fi remote
        send(
            action = action,
            eventType = eventType,
            param = "psp",
            haptic = false
        )
    }

    fun sendPspAnalog(normX: Float, normY: Float) {
        LocalCastBluetoothGamepad.sendAnalogAxes(normX, normY)
    }

    val isWifiTvConnected = latency != null || tvStatus != null

    if (showBtGamepadDialog) {
        BluetoothGamepadConnectDialog(
            isWifiTvConnected = isWifiTvConnected,
            onOpenTvBluetoothSettings = {
                send(TvRemoteAction.LAUNCH_APP, param = "bluetooth_settings", strong = true)
            },
            onDismiss = { showBtGamepadDialog = false }
        )
    }

    if (isPspFullScreen && selectedTab == 1) {
        val btModeShort = if (btGamepadState.hidMode == BtHidMode.KEYBOARD) "BT Keyboard" else "BT Gamepad"
        val statusSubtitle = when {
            btGamepadState.isConnected -> "$btModeShort: ${btGamepadState.connectedDeviceName}"
            tvStatus != null -> tvStatus?.deviceName.orEmpty().ifBlank { effectiveIp }
            latency != null -> "${latency}ms • $effectiveIp"
            else -> effectiveIp
        }
        FullScreenHorizontalPspGamepad(
            hudState = pspHudState,
            initialEditMode = startInHudEditMode,
            statusSubtitle = statusSubtitle,
            isConnected = isWifiTvConnected,
            isBtGamepadConnected = btGamepadState.isConnected,
            btDeviceName = btGamepadState.connectedDeviceName,
            btHidModeLabel = btModeShort,
            btPacketsSent = btGamepadState.packetsSent,
            onOpenBtGamepadDialog = { showBtGamepadDialog = true },
            isGamepadImeSelected = tvStatus?.isGamepadImeSelected == true,
            isGamepadImeEnabled = tvStatus?.isGamepadImeEnabled == true,
            onSetupGamepadImeOnTv = {
                val target = if (tvStatus?.isGamepadImeEnabled == true) "ime_picker" else "ime_settings"
                send(TvRemoteAction.LAUNCH_APP, param = target, strong = true)
            },
            onSelectPreset = { preset -> viewModel.selectPspHudPreset(preset) },
            onSaveHudState = { updatedState -> viewModel.savePspHudState(updatedState) },
            onExitFullScreen = {
                isPspFullScreen = false
                startInHudEditMode = false
                val dest = ipDraft.trim().ifBlank { effectiveIp }
                if (dest.isNotBlank() && dest != "127.0.0.1") {
                    viewModel.checkTvStatus(dest)
                }
            },
            onAction = { act -> send(act) },
            onGamepadKeyEvent = { act, ev -> sendPspKey(act, ev, haptic = true) },
            onJoystickKeyEvent = { act, ev -> sendPspKey(act, ev, haptic = false) },
            onAnalogMove = { nx, ny -> sendPspAnalog(nx, ny) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Column {
                    Text(
                        text = "TV Remote & PSP Gamepad",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    val statusSubtitle = when {
                        tvStatus != null -> {
                            val modeTag = if (tvStatus?.isAccessibilityEnabled == true) "All Apps ✓" else "LocalCast Only"
                            "${tvStatus?.deviceName} • ${tvStatus?.activeAppOrScreen} • $modeTag"
                        }
                        latency != null -> "Connected (${latency}ms) • $effectiveIp"
                        else -> "Target: $effectiveIp:8088"
                    }
                    Text(
                        text = statusSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tvStatus?.isAccessibilityEnabled == true) NeonEmerald
                        else if (latency != null || tvStatus != null) AmberPending
                        else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (selectedTab == 1) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            startInHudEditMode = false
                            isPspFullScreen = true
                        },
                        modifier = Modifier.testTag("gamepad_header_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Full Screen Horizontal Gamepad",
                            tint = CyanAccent
                        )
                    }
                    IconButton(
                        onClick = {
                            startInHudEditMode = true
                            isPspFullScreen = true
                        },
                        modifier = Modifier.testTag("gamepad_customize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Open Advanced HUD Editor",
                            tint = AmberPending
                        )
                    }
                }
            } else {
                IconButton(
                    onClick = { send(TvRemoteAction.POWER, strong = true) },
                    modifier = Modifier.testTag("remote_power_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Power",
                        tint = CoralWarning
                    )
                }
            }
        }

        // Target TV IP Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Tv, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                OutlinedTextField(
                    value = ipDraft,
                    onValueChange = {
                        ipDraft = it
                        val trimmed = it.trim()
                        if (trimmed.isEmpty() || ipv4Regex.matches(trimmed)) {
                            viewModel.setTargetTvIp(trimmed)
                        }
                    },
                    placeholder = { Text("TV IP (e.g. 192.168.1.50)", color = TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("remote_tv_ip_input")
                )
                Button(
                    onClick = {
                        val dest = ipDraft.trim().ifBlank { effectiveIp }
                        viewModel.setTargetTvIp(dest)
                        viewModel.pingConnectedTv(dest)
                        viewModel.checkTvStatus(dest)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("remote_ping_button")
                ) {
                    Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (latency != null) "${latency}ms" else "Ping", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Real-time TV Unreachable Banner with 1-tap Auto-Find TV scan
        if (remoteErrorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CoralWarning.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .border(1.dp, CoralWarning.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TV Remote Not Connected",
                            color = CoralWarning,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = remoteErrorMessage.orEmpty(),
                            color = TextSecondary,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { viewModel.scanForTvReceivers() },
                        enabled = !isScanningTvs,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("remote_autofind_tv_button")
                    ) {
                        Text(
                            text = if (isScanningTvs) "Scanning..." else "Auto-Find TV",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 1-Tap Universal All-App TV Remote Helper (shown when TV Accessibility Service is OFF)
        if (tvStatus != null && tvStatus?.isAccessibilityEnabled == false) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AmberPending.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .border(1.dp, AmberPending.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TV All-App Remote OFF",
                            color = AmberPending,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enable LocalCast in TV Accessibility Settings to control TV Home, YouTube & all apps.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                    Button(
                        onClick = {
                            send(TvRemoteAction.LAUNCH_APP, param = "accessibility", strong = true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPending),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("remote_enable_all_app_tv_button")
                    ) {
                        Text("Enable on TV", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Hardware Bluetooth HID Gamepad Banner (makes ALL PSP buttons work natively in PPSSPP!)
        if (selectedTab == 1) {
            if (!btGamepadState.isConnected) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberPending.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .border(1.dp, AmberPending.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = "Bluetooth Gamepad",
                            tint = AmberPending,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Wi-Fi Only (TV UI only — NOT PPSSPP)",
                                color = AmberPending,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "PPSSPP me sab buttons chalane ke liye Connect BT karein (Default: ${btGamepadState.hidMode.label}). Pehle se paired ho to TV se 1 baar Forget/Unpair karke dubara pair karein.",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                        Button(
                            onClick = { showBtGamepadDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("psp_connect_bt_gamepad_button")
                        ) {
                            Text("Connect BT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    }
                }
            } else {
                val hasTxFailure = btGamepadState.lastReportOk == false
                val stripColor = if (hasTxFailure) CoralWarning else NeonEmerald
                val modeTag = if (btGamepadState.hidMode == BtHidMode.KEYBOARD) "Keyboard" else "Gamepad"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(stripColor.copy(alpha = 0.14f))
                        .border(1.dp, stripColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .clickable { showBtGamepadDialog = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("psp_bt_connected_strip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BluetoothConnected,
                            contentDescription = "Bluetooth Connected",
                            tint = stripColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (hasTxFailure) {
                                "BT $modeTag • TX Failed (${btGamepadState.packetsFailed}) — Tap to test/switch"
                            } else {
                                "BT $modeTag ✓ ${btGamepadState.connectedDeviceName} • TX OK: ${btGamepadState.packetsSent}"
                            },
                            color = stripColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Manage",
                        color = CyanAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Tabs: D-Pad | PSP Gamepad | Apps & Text
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = CyanAccent,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = CyanAccent
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("D-Pad", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                icon = { Icon(Icons.Default.SettingsRemote, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    val dest = ipDraft.trim().ifBlank { effectiveIp }
                    if (dest.isNotBlank() && dest != "127.0.0.1") {
                        viewModel.checkTvStatus(dest)
                    }
                },
                text = { Text("PSP Gamepad", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                icon = { Icon(Icons.Default.Gamepad, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Apps & Text", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                icon = { Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                0 -> RemoteDpadTab(onAction = { act -> send(act) })
                1 -> RemotePspGamepadTab(
                    custom = gamepadCustom,
                    activePresetLabel = pspHudState.activePreset.label,
                    isBtGamepadConnected = btGamepadState.isConnected,
                    onCyclePreset = { viewModel.selectPspHudPreset(pspHudState.activePreset.next()) },
                    onOpenHudEditor = {
                        startInHudEditMode = true
                        isPspFullScreen = true
                    },
                    onEnterFullScreen = {
                        startInHudEditMode = false
                        isPspFullScreen = true
                    },
                    onAction = { act -> send(act) },
                    onGamepadKeyEvent = { act, ev -> sendPspKey(act, ev, haptic = true) },
                    onJoystickKeyEvent = { act, ev -> sendPspKey(act, ev, haptic = false) },
                    onAnalogMove = { nx, ny -> sendPspAnalog(nx, ny) }
                )
                else -> RemoteAppsAndTextTab(
                    onAction = { act, param, dx, dy, txt ->
                        send(act, param = param, dx = dx, dy = dy, text = txt)
                    }
                )
            }
        }
    }
}

@Composable
private fun RemoteDpadTab(
    onAction: (TvRemoteAction) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circular D-Pad
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkBorder, RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RemoteCircleButton(
                        icon = Icons.Default.KeyboardArrowUp,
                        label = "Up",
                        onClick = { onAction(TvRemoteAction.DPAD_UP) },
                        testTag = "dpad_up"
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RemoteCircleButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            label = "Left",
                            onClick = { onAction(TvRemoteAction.DPAD_LEFT) },
                            testTag = "dpad_left"
                        )
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(ElectricBlue, Color(0xFF1543B5))
                                    )
                                )
                                .border(2.dp, CyanAccent, CircleShape)
                                .clickable { onAction(TvRemoteAction.DPAD_OK) }
                                .testTag("dpad_ok"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "OK",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                        RemoteCircleButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            label = "Right",
                            onClick = { onAction(TvRemoteAction.DPAD_RIGHT) },
                            testTag = "dpad_right"
                        )
                    }
                    RemoteCircleButton(
                        icon = Icons.Default.KeyboardArrowDown,
                        label = "Down",
                        onClick = { onAction(TvRemoteAction.DPAD_DOWN) },
                        testTag = "dpad_down"
                    )
                }
            }
        }

        // System Nav Row: Back | Home | Menu
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RemotePillButton(
                    title = "Back",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = { onAction(TvRemoteAction.BACK) },
                    modifier = Modifier.weight(1f).testTag("remote_back_nav")
                )
                RemotePillButton(
                    title = "Home",
                    icon = Icons.Default.Home,
                    onClick = { onAction(TvRemoteAction.HOME) },
                    highlighted = true,
                    modifier = Modifier.weight(1f).testTag("remote_home_nav")
                )
                RemotePillButton(
                    title = "Menu",
                    icon = Icons.Default.Menu,
                    onClick = { onAction(TvRemoteAction.MENU) },
                    modifier = Modifier.weight(1f).testTag("remote_menu_nav")
                )
            }
        }

        // Volume Rocker + Playback Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RemoteRockerColumn(
                    title = "VOLUME",
                    topIcon = Icons.Default.Add,
                    bottomIcon = Icons.Default.Remove,
                    onTop = { onAction(TvRemoteAction.VOLUME_UP) },
                    onBottom = { onAction(TvRemoteAction.VOLUME_DOWN) },
                    modifier = Modifier.weight(1f)
                )
                Column(
                    modifier = Modifier.weight(2f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RemoteSmallButton(
                            icon = Icons.Default.FastRewind,
                            label = "Rewind",
                            onClick = { onAction(TvRemoteAction.SEEK_BACKWARD) },
                            modifier = Modifier.weight(1f)
                        )
                        RemoteSmallButton(
                            icon = Icons.Default.PlayArrow,
                            label = "Play/Pause",
                            onClick = { onAction(TvRemoteAction.PLAY_PAUSE) },
                            modifier = Modifier.weight(1f),
                            tint = CyanAccent
                        )
                        RemoteSmallButton(
                            icon = Icons.Default.FastForward,
                            label = "Forward",
                            onClick = { onAction(TvRemoteAction.SEEK_FORWARD) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RemoteSmallButton(
                            icon = Icons.AutoMirrored.Filled.VolumeOff,
                            label = "Mute",
                            onClick = { onAction(TvRemoteAction.MUTE) },
                            modifier = Modifier.weight(1f),
                            tint = AmberPending
                        )
                        RemoteSmallButton(
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            label = "Ch/Pg +",
                            onClick = { onAction(TvRemoteAction.DPAD_UP) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RemotePspGamepadTab(
    custom: GamepadCustomization,
    activePresetLabel: String,
    isBtGamepadConnected: Boolean = false,
    onCyclePreset: () -> Unit,
    onOpenHudEditor: () -> Unit,
    onEnterFullScreen: () -> Unit,
    onAction: (TvRemoteAction) -> Unit,
    onGamepadKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit,
    onJoystickKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit = onGamepadKeyEvent,
    onAnalogMove: (Float, Float) -> Unit = { _, _ -> }
) {
    DisposableEffect(Unit) {
        onDispose {
            onAction(TvRemoteAction.GAME_RELEASE_ALL)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isShortViewport = maxHeight < 340.dp
        val bodyScrollModifier = if (isShortViewport) {
            Modifier.verticalScroll(rememberScrollState())
        } else {
            Modifier
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(bodyScrollModifier)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .offset(y = custom.verticalOffset.dp)
                .scale(custom.overallScale),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // L1 / Full Screen + HUD Editor / R1 Shoulder Triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PspShoulderButton(
                    label = "L1",
                    onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_L1, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_L1, TvRemoteEventType.UP) },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onEnterFullScreen,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanAccent.copy(alpha = 0.2f),
                        contentColor = CyanAccent
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .border(1.dp, CyanAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .testTag("gamepad_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Full Screen Horizontal",
                        modifier = Modifier.size(18.dp),
                        tint = CyanAccent
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Full Screen", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyanAccent, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenHudEditor,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("gamepad_hud_editor_button")
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "HUD Editor", modifier = Modifier.size(16.dp), tint = AmberPending)
                    Spacer(Modifier.width(4.dp))
                    Text("HUD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AmberPending, maxLines = 1)
                }
                PspShoulderButton(
                    label = "R1",
                    onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_R1, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_R1, TvRemoteEventType.UP) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(6.dp))

            // L2 / Preset Quick Switcher / R2 Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PspShoulderButton(
                    label = "L2",
                    onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_L2, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_L2, TvRemoteEventType.UP) },
                    modifier = Modifier.weight(1f).height(34.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AmberPending.copy(alpha = 0.14f))
                        .border(1.dp, AmberPending.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onCyclePreset)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("gamepad_portrait_preset_pill"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$activePresetLabel ▸",
                        color = AmberPending,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                PspShoulderButton(
                    label = "R2",
                    onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_R2, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_R2, TvRemoteEventType.UP) },
                    modifier = Modifier.weight(1f).height(34.dp)
                )
            }

            // Main PSP Console Body
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isShortViewport) Modifier.height(280.dp) else Modifier.weight(1f))
                    .padding(vertical = 8.dp)
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Wing: D-Pad + Analog Stick
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.weight(1f)
                        ) {
                            PspDpadControl(
                                scale = custom.dpadScale,
                                onKeyEvent = onGamepadKeyEvent
                            )
                            Spacer(Modifier.height(14.dp))
                            PspAnalogJoystick(
                                scale = custom.stickScale,
                                isBtGamepadConnected = isBtGamepadConnected,
                                onKeyEvent = onJoystickKeyEvent,
                                onAnalogMove = onAnalogMove
                            )
                        }

                        // Center mini OK + PPSSPP Skip (Fast-Forward) pills
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            var okPressed by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(if (okPressed) CyanAccent.copy(alpha = 0.3f) else DarkSurfaceVariant)
                                    .border(1.dp, CyanAccent.copy(alpha = if (okPressed) 1f else 0.6f), CircleShape)
                                    .pspHoldGesture(
                                        enabled = true,
                                        onPressedChange = { okPressed = it },
                                        onDown = { onGamepadKeyEvent(TvRemoteAction.DPAD_OK, TvRemoteEventType.DOWN) },
                                        onUp = { onGamepadKeyEvent(TvRemoteAction.DPAD_OK, TvRemoteEventType.UP) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("OK", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            var skipPressed by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (skipPressed) AmberPending.copy(alpha = 0.36f) else PspDpadSlate)
                                    .border(
                                        width = if (skipPressed) 2.dp else 1.2.dp,
                                        color = AmberPending.copy(alpha = if (skipPressed) 1f else 0.7f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .pspHoldGesture(
                                        enabled = true,
                                        onPressedChange = { skipPressed = it },
                                        onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_SKIP, TvRemoteEventType.DOWN) },
                                        onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_SKIP, TvRemoteEventType.UP) }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("psp_portrait_skip_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "SKIP »»",
                                    color = if (skipPressed) Color.White else AmberPending,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Right Wing: Triangle / Circle / Cross / Square
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            PspActionCluster(
                                scale = custom.actionScale,
                                onKeyEvent = onGamepadKeyEvent
                            )
                        }
                    }

                    // Bottom Ribbon: SELECT | HOME | START
                    PspBottomRibbon(
                        onGamepadKeyEvent = onGamepadKeyEvent,
                        onHome = { onAction(TvRemoteAction.HOME) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PspShoulderButton(
    label: String,
    onDown: () -> Unit,
    onUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isPressed) CyanAccent.copy(alpha = 0.32f) else PspDpadSlate)
            .border(1.dp, if (isPressed) CyanAccent else DarkBorder, RoundedCornerShape(14.dp))
            .pspHoldGesture(
                enabled = true,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
        )
    }
}

@Composable
private fun PspDpadControl(
    scale: Float,
    onKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.scale(scale)
    ) {
        PspSmallDirBtn(
            label = "▲",
            onDown = { onKeyEvent(TvRemoteAction.DPAD_UP, TvRemoteEventType.DOWN) },
            onUp = { onKeyEvent(TvRemoteAction.DPAD_UP, TvRemoteEventType.UP) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            PspSmallDirBtn(
                label = "◀",
                onDown = { onKeyEvent(TvRemoteAction.DPAD_LEFT, TvRemoteEventType.DOWN) },
                onUp = { onKeyEvent(TvRemoteAction.DPAD_LEFT, TvRemoteEventType.UP) }
            )
            PspSmallDirBtn(
                label = "▶",
                onDown = { onKeyEvent(TvRemoteAction.DPAD_RIGHT, TvRemoteEventType.DOWN) },
                onUp = { onKeyEvent(TvRemoteAction.DPAD_RIGHT, TvRemoteEventType.UP) }
            )
        }
        PspSmallDirBtn(
            label = "▼",
            onDown = { onKeyEvent(TvRemoteAction.DPAD_DOWN, TvRemoteEventType.DOWN) },
            onUp = { onKeyEvent(TvRemoteAction.DPAD_DOWN, TvRemoteEventType.UP) }
        )
    }
}

@Composable
private fun PspSmallDirBtn(label: String, onDown: () -> Unit, onUp: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isPressed) CyanAccent.copy(alpha = 0.35f) else PspDpadSlate)
            .border(1.dp, if (isPressed) CyanAccent else PspDpadPressed, RoundedCornerShape(10.dp))
            .pspHoldGesture(
                enabled = true,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PspAnalogJoystick(
    scale: Float,
    isBtGamepadConnected: Boolean = false,
    onKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit,
    onAnalogMove: (Float, Float) -> Unit = { _, _ -> }
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var activeDirs by remember { mutableStateOf<Set<TvRemoteAction>>(emptySet()) }
    var isStickEngaged by remember { mutableStateOf(false) }
    val latestOnKeyEvent by rememberUpdatedState(onKeyEvent)
    val latestOnAnalogMove by rememberUpdatedState(onAnalogMove)
    val latestIsBtConnected by rememberUpdatedState(isBtGamepadConnected)

    fun syncDirections(nextDirs: Set<TvRemoteAction>) {
        val prev = activeDirs
        if (prev == nextDirs) return
        for (dir in prev - nextDirs) {
            latestOnKeyEvent(dir, TvRemoteEventType.UP)
        }
        for (dir in nextDirs - prev) {
            latestOnKeyEvent(dir, TvRemoteEventType.DOWN)
        }
        activeDirs = nextDirs
    }

    DisposableEffect(Unit) {
        onDispose {
            for (dir in activeDirs) {
                latestOnKeyEvent(dir, TvRemoteEventType.UP)
            }
            if (latestIsBtConnected) {
                latestOnAnalogMove(0f, 0f)
            }
        }
    }

    Box(
        modifier = Modifier
            .size(82.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(DarkBackground)
            .border(
                width = if (isStickEngaged || activeDirs.isNotEmpty()) 2.dp else 1.5.dp,
                color = if (isStickEngaged || activeDirs.isNotEmpty()) CyanAccent.copy(alpha = 0.85f) else DarkBorder,
                shape = CircleShape
            )
            .pointerInput(Unit) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = 26.dp.toPx().coerceAtLeast(1f)
                val deadZone = maxRadius * 0.34f

                fun updateFromPosition(pos: Offset) {
                    val delta = pos - center
                    val dist = hypot(delta.x, delta.y)
                    val clamped = if (dist > maxRadius && dist > 0f) {
                        Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                    } else {
                        delta
                    }
                    knobOffset = clamped
                    val normX = (clamped.x / maxRadius).coerceIn(-1f, 1f)
                    val normY = (clamped.y / maxRadius).coerceIn(-1f, 1f)
                    val radialMag = hypot(normX, normY)
                    isStickEngaged = radialMag > 0.12f

                    if (latestIsBtConnected) {
                        if (radialMag > 0.12f) {
                            latestOnAnalogMove(normX, normY)
                        } else {
                            latestOnAnalogMove(0f, 0f)
                        }
                    } else {
                        val next = buildSet {
                            if (clamped.x > deadZone) add(TvRemoteAction.ANALOG_RIGHT)
                            else if (clamped.x < -deadZone) add(TvRemoteAction.ANALOG_LEFT)
                            if (clamped.y > deadZone) add(TvRemoteAction.ANALOG_DOWN)
                            else if (clamped.y < -deadZone) add(TvRemoteAction.ANALOG_UP)
                        }
                        syncDirections(next)
                    }
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    updateFromPosition(down.position)
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                break
                            }
                            change.consume()
                            updateFromPosition(change.position)
                        }
                    } finally {
                        knobOffset = Offset.Zero
                        isStickEngaged = false
                        syncDirections(emptySet())
                        if (latestIsBtConnected) {
                            latestOnAnalogMove(0f, 0f)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(42.dp)
                .clip(CircleShape)
                .background(if (isStickEngaged || activeDirs.isNotEmpty()) CyanAccent.copy(alpha = 0.35f) else PspDpadPressed)
                .border(1.5.dp, CyanAccent, CircleShape)
        )
    }
}

@Composable
private fun PspActionCluster(
    scale: Float,
    onKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.scale(scale)
    ) {
        PspActionButton(
            symbol = "△",
            color = PspTriangleGreen,
            onDown = { onKeyEvent(TvRemoteAction.GAME_TRIANGLE, TvRemoteEventType.DOWN) },
            onUp = { onKeyEvent(TvRemoteAction.GAME_TRIANGLE, TvRemoteEventType.UP) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            PspActionButton(
                symbol = "□",
                color = PspSquarePink,
                onDown = { onKeyEvent(TvRemoteAction.GAME_SQUARE, TvRemoteEventType.DOWN) },
                onUp = { onKeyEvent(TvRemoteAction.GAME_SQUARE, TvRemoteEventType.UP) }
            )
            PspActionButton(
                symbol = "○",
                color = PspCircleRed,
                onDown = { onKeyEvent(TvRemoteAction.GAME_CIRCLE, TvRemoteEventType.DOWN) },
                onUp = { onKeyEvent(TvRemoteAction.GAME_CIRCLE, TvRemoteEventType.UP) }
            )
        }
        PspActionButton(
            symbol = "✕",
            color = PspCrossBlue,
            onDown = { onKeyEvent(TvRemoteAction.GAME_CROSS, TvRemoteEventType.DOWN) },
            onUp = { onKeyEvent(TvRemoteAction.GAME_CROSS, TvRemoteEventType.UP) }
        )
    }
}

@Composable
private fun PspActionButton(symbol: String, color: Color, onDown: () -> Unit, onUp: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (isPressed) color.copy(alpha = 0.34f) else DarkBackground)
            .border(if (isPressed) 3.dp else 2.dp, color, CircleShape)
            .pspHoldGesture(
                enabled = true,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (isPressed) Color.White else color,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun PspBottomRibbon(
    onGamepadKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit,
    onHome: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        PspBottomButton(
            label = "SELECT",
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_SELECT, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_SELECT, TvRemoteEventType.UP) }
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(PspDpadSlate)
                .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                .clickable(onClick = onHome)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("HOME", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        PspBottomButton(
            label = "START",
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_START, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_START, TvRemoteEventType.UP) }
        )
    }
}

@Composable
private fun PspBottomButton(label: String, onDown: () -> Unit, onUp: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPressed) CyanAccent.copy(alpha = 0.28f) else PspDpadSlate)
            .border(1.dp, if (isPressed) CyanAccent else DarkBorder, RoundedCornerShape(12.dp))
            .pspHoldGesture(
                enabled = true,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (isPressed) TextPrimary else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RemoteAppsAndTextTab(
    onAction: (TvRemoteAction, String, Float, Float, String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick TV Text Input
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Send Text / Search to TV",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyanAccent
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text("Type movie name or URL...", color = TextMuted) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        Button(
                            onClick = {
                                if (textInput.isNotBlank()) {
                                    onAction(TvRemoteAction.INPUT_TEXT, "", 0f, 0f, textInput.trim())
                                    textInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                        }
                    }
                }
            }
        }

        // Air Mouse Touchpad
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .border(1.dp, CyanAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onAction(TvRemoteAction.MOUSE_MOVE, "", dragAmount.x, dragAmount.y, "")
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onAction(TvRemoteAction.MOUSE_CLICK, "", 0f, 0f, "") }
                        )
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Mouse, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("TV Air Mouse Touchpad", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Slide finger to move pointer • Tap to click", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Launch TV Apps
        item {
            Text(
                text = "Launch TV Apps",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            val apps = listOf(
                "YouTube" to "com.google.android.youtube.tv",
                "Netflix" to "com.netflix.ninja",
                "Prime Video" to "com.amazon.amazonvideo.livingroom",
                "Hotstar" to "in.startv.hotstar"
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                apps.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (title, pkg) ->
                            AppLaunchCard(
                                title = title,
                                onClick = { onAction(TvRemoteAction.LAUNCH_APP, pkg, 0f, 0f, "") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLaunchCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Apps, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RemoteCircleButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(DarkSurfaceVariant)
            .border(1.dp, DarkBorder, CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = TextPrimary, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun RemoteRockerColumn(
    title: String,
    topIcon: ImageVector,
    bottomIcon: ImageVector,
    onTop: () -> Unit,
    onBottom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier.border(1.dp, DarkBorder, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onTop) {
                Icon(topIcon, contentDescription = "$title Up", tint = TextPrimary)
            }
            Text(title, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onBottom) {
                Icon(bottomIcon, contentDescription = "$title Down", tint = TextPrimary)
            }
        }
    }
}

@Composable
private fun RemotePillButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) ElectricBlue.copy(alpha = 0.28f) else DarkSurfaceCard
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, if (highlighted) CyanAccent else DarkBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = if (highlighted) CyanAccent else TextPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun RemoteSmallButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(2.dp))
            Text(label, color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

@Composable
fun GamepadSettingsDialog(
    initialSettings: GamepadCustomization,
    onDismiss: () -> Unit,
    onSave: (GamepadCustomization) -> Unit,
    onReset: () -> Unit
) {
    var overall by remember { mutableFloatStateOf(initialSettings.overallScale) }
    var verticalOffset by remember { mutableFloatStateOf(initialSettings.verticalOffset) }
    var dpadScale by remember { mutableFloatStateOf(initialSettings.dpadScale) }
    var actionScale by remember { mutableFloatStateOf(initialSettings.actionScale) }
    var stickScale by remember { mutableFloatStateOf(initialSettings.stickScale) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCard,
        title = { Text("Customize PSP Gamepad", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Overall Size: ${(overall * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                Slider(
                    value = overall,
                    onValueChange = { overall = it },
                    valueRange = 0.7f..1.3f,
                    colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = ElectricBlue)
                )
                Text("Vertical Position: ${verticalOffset.toInt()} dp", color = TextSecondary, fontSize = 12.sp)
                Slider(
                    value = verticalOffset,
                    onValueChange = { verticalOffset = it },
                    valueRange = -40f..40f,
                    colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = ElectricBlue)
                )
                Text("D-Pad Size: ${(dpadScale * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                Slider(
                    value = dpadScale,
                    onValueChange = { dpadScale = it },
                    valueRange = 0.7f..1.4f,
                    colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = ElectricBlue)
                )
                Text("Action Buttons Size: ${(actionScale * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                Slider(
                    value = actionScale,
                    onValueChange = { actionScale = it },
                    valueRange = 0.7f..1.4f,
                    colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = ElectricBlue)
                )
                Text("Analog Stick Size: ${(stickScale * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                Slider(
                    value = stickScale,
                    onValueChange = { stickScale = it },
                    valueRange = 0.7f..1.4f,
                    colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = ElectricBlue)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        GamepadCustomization(
                            overallScale = overall,
                            verticalOffset = verticalOffset,
                            dpadScale = dpadScale,
                            actionScale = actionScale,
                            stickScale = stickScale
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onReset()
                    overall = 1.0f
                    verticalOffset = 0f
                    dpadScale = 1.0f
                    actionScale = 1.0f
                    stickScale = 1.0f
                }) {
                    Text("Reset", color = AmberPending)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        }
    )
}

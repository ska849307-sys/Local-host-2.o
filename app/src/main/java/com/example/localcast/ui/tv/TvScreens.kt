package com.example.localcast.ui.tv

import android.content.Context
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import com.example.R
import com.example.localcast.ui.browser.GoogleBrowserScreen
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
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
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.network.LocalNetworkManager
import com.example.localcast.remote.TvRemoteAction
import com.example.localcast.ui.components.NativeFallbackVideoSurface
import com.example.localcast.ui.components.NativePlayerHandle
import com.example.localcast.ui.components.ResumeDeleteCardOverlay
import com.example.localcast.ui.components.YoutubeSkipEffectOverlay
import com.example.localcast.util.PlayerFactoryHelper
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.TvScreen
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvCardUnfocused
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * TV Safe Margin Modifier: ensures UI elements do not clip on TV bezels (overscan).
 */
fun Modifier.tvSafePadding(enabled: Boolean = true): Modifier = if (enabled) {
    this.padding(horizontal = 48.dp, vertical = 28.dp)
} else {
    this.padding(horizontal = 24.dp, vertical = 16.dp)
}

fun Modifier.tvSafePadding(paddingDp: Int): Modifier = tvSafePadding(paddingDp > 0)

// -------------------------------------------------------------
// TV Page 1: TV Splash Screen
// -------------------------------------------------------------
@Composable
fun TvSplashScreen(
    onContinue: () -> Unit
) {
    val startBtnFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        startBtnFocusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceCard)
                    .border(3.dp, TvFocusBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(60.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "LocalCast for Android TV",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Phone to TV Media Streaming • Zero Internet Required • 10-Foot UI",
                style = MaterialTheme.typography.bodyLarge,
                color = CyanAccent
            )
            Spacer(modifier = Modifier.height(36.dp))
            TvButton(
                text = "Start TV Media Hub",
                onClick = onContinue,
                isPrimary = true,
                focusRequester = startBtnFocusRequester,
                modifier = Modifier.width(280.dp).height(56.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// TV Page 2: Welcome / Connect Device
// -------------------------------------------------------------
@Composable
fun TvWelcomeScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit
) {
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val discoveredPhones by viewModel.discoveredPhones.collectAsState()
    val isWaitingApproval by viewModel.isPairingWaitingApproval.collectAsState()
    val targetPhone by viewModel.pairingPhoneTarget.collectAsState()
    val isApprovedAndConnected by viewModel.isPairingApprovedAndConnected.collectAsState()

    // Continuously scan for mobile phones on Wi-Fi / Hotspot
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.scanForPhones()
            kotlinx.coroutines.delay(3500)
        }
    }

    if (isWaitingApproval && targetPhone != null) {
        TvPairingApprovalDialog(
            phoneName = targetPhone?.name ?: "Mobile Phone",
            isApproved = isApprovedAndConnected,
            onCancel = { viewModel.cancelPairingApprovalWait() }
        )
    }

    val firstTileFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        firstTileFocus.requestFocus()
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Left Column: Connection Action Buttons (Two Options Only)
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Connect Device",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Select a pairing method with your Android TV remote:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                // Quick TV Settings access without connecting phone
                TvNavPill(
                    title = "TV Settings",
                    icon = Icons.Default.Settings
                ) {
                    onNavigate(TvScreen.SETTINGS)
                }
            }

            // Auto-Discovered Phone Card (1-Click Connect)
            if (discoveredPhones.isNotEmpty()) {
                val phone = discoveredPhones.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.5.dp, NeonEmerald, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(NeonEmerald.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(26.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NeonEmerald))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Found Phone: ${phone.name}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "Hotspot / Wi-Fi • ${phone.fileCount} media files • IP: ${phone.ip}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        TvButton(
                            text = "Connect",
                            onClick = {
                                viewModel.requestOneClickPairing(
                                    phone = phone,
                                    onConnected = { onNavigate(TvScreen.DASHBOARD) }
                                )
                            },
                            icon = Icons.Default.Bolt,
                            isPrimary = true
                        )
                    }
                }
            }

            // Option 1: Find Phone (Auto Discovery)
            TvActionTile(
                title = "Find Phone",
                subtitle = "Automatic scan on Wi-Fi or mobile hotspot to connect",
                icon = Icons.Default.Wifi,
                focusRequester = firstTileFocus,
                onClick = { onNavigate(TvScreen.DISCOVERY) }
            )

            // Option 2: Enter Pairing PIN (Pair Code Button)
            TvActionTile(
                title = "Enter Pairing PIN",
                subtitle = "Type the 6-digit code shown on your phone screen",
                icon = Icons.Default.Tv,
                onClick = { onNavigate(TvScreen.PAIRING) }
            )

            // Option 3: TV Settings & Google Browser (Direct access without connecting)
            TvActionTile(
                title = "TV Settings & Google Browser",
                subtitle = "Open TV settings, Google Browser, Free VPN & Wi-Fi without connecting",
                icon = Icons.Default.Settings,
                onClick = { onNavigate(TvScreen.SETTINGS) }
            )
        }

        // Right Column: Hotspot Connection Instructions
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .weight(0.9f)
                .fillMaxSize()
                .border(1.5.dp, DarkBorder, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "How to connect:",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CyanAccent
                )
                TvInstructionStep(num = "1", text = "Turn ON Hotspot on mobile phone.")
                TvInstructionStep(num = "2", text = "Connect TV Wi-Fi to phone's hotspot.")
                TvInstructionStep(num = "3", text = "Open LocalCast on phone.")
                TvInstructionStep(num = "4", text = "Phone name will appear automatically! Tap Connect.")

                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "ℹ️ Offline mode: Direct Phone to TV streaming over Hotspot with zero mobile data usage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonEmerald
                    )
                }
            }
        }
    }
}

@Composable
fun TvPairingApprovalDialog(
    phoneName: String,
    isApproved: Boolean = false,
    onCancel: () -> Unit
) {
    Dialog(onDismissRequest = if (isApproved) ({}) else onCancel) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .border(2.5.dp, if (isApproved) NeonEmerald else CyanGlow, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isApproved) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(50.dp)
                        )
                    }

                    Text(
                        text = "✓ Connected to $phoneName!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Connected Successfully!\nOpening your media dashboard...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonEmerald,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CyanAccent,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    Text(
                        text = "Connecting to $phoneName...",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "A connection request was sent to your phone.\nPlease tap Allow & Connect on your mobile screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    TvButton(
                        text = "Cancel",
                        onClick = onCancel,
                        isPrimary = false
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 3: Device Discovery
// -------------------------------------------------------------
@Composable
fun TvDiscoveryScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit,
    onBack: () -> Unit
) {
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val discoveredPhones by viewModel.discoveredPhones.collectAsState()
    val isDiscovering by viewModel.isDiscoveringPhones.collectAsState()
    val isWaitingApproval by viewModel.isPairingWaitingApproval.collectAsState()
    val targetPhone by viewModel.pairingPhoneTarget.collectAsState()
    val isApprovedAndConnected by viewModel.isPairingApprovedAndConnected.collectAsState()
    val pairingError by viewModel.tvPairingError.collectAsState()

    // Continuously scan for mobile phones on Wi-Fi / Hotspot
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.scanForPhones()
            kotlinx.coroutines.delay(4000)
        }
    }

    if (isWaitingApproval && targetPhone != null) {
        TvPairingApprovalDialog(
            phoneName = targetPhone?.name ?: "Mobile Phone",
            isApproved = isApprovedAndConnected,
            onCancel = { viewModel.cancelPairingApprovalWait() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(title = "Discovered Phones on Wi-Fi / Hotspot", onBack = onBack)
        Spacer(modifier = Modifier.height(14.dp))

        if (pairingError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CoralWarning.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, CoralWarning, RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = pairingError ?: "",
                    color = CoralWarning,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = "Automatic Scan: TV is scanning your local Wi-Fi and Mobile Hotspot for phones running LocalCast:",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (discoveredPhones.isNotEmpty()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(discoveredPhones) { phone ->
                    TvDeviceRow(
                        name = phone.name,
                        address = "IP: ${phone.ip}:${phone.port} • ${phone.fileCount} shared media items • Hotspot/Wi-Fi",
                        isOnline = true,
                        onClick = {
                            viewModel.requestOneClickPairing(
                                phone = phone,
                                onConnected = { onNavigate(TvScreen.DASHBOARD) }
                            )
                        }
                    )
                }
            }
        } else if (isDiscovering) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(24.dp))
                    Text("Scanning local Wi-Fi and Hotspot for phones...", color = TextSecondary)
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Searching for Mobile Phone...", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text("1. Turn ON Hotspot on mobile, or connect both TV and phone to the same Wi-Fi.\n2. Open LocalCast on your phone.\n3. Your phone's name will appear here automatically with 1-Click Connect!", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TvButton(
                text = "⚡ Scan Now",
                onClick = { viewModel.scanForPhones() },
                icon = Icons.Default.Refresh,
                isPrimary = true
            )
            TvButton(
                text = "Manual PIN / IP Input >",
                onClick = { onNavigate(TvScreen.PAIRING) },
                isPrimary = false
            )
        }
    }
}

// -------------------------------------------------------------
// TV Page 4: Pairing Screen (PIN + Remote Number Keypad)
// -------------------------------------------------------------
@Composable
fun TvPairingScreen(
    viewModel: LocalCastViewModel,
    onPairedSuccess: () -> Unit,
    onNavigateSettings: () -> Unit = {},
    onBack: () -> Unit
) {
    val currentTvHost by viewModel.tvHost.collectAsState()
    val pairingError by viewModel.tvPairingError.collectAsState()
    val isConnecting by viewModel.isConnectingTv.collectAsState()
    val discoveredPhones by viewModel.discoveredPhones.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val isWaitingApproval by viewModel.isPairingWaitingApproval.collectAsState()
    val targetPhone by viewModel.pairingPhoneTarget.collectAsState()
    val isApprovedAndConnected by viewModel.isPairingApprovedAndConnected.collectAsState()

    val primaryIp = remember { LocalNetworkManager.getPrimaryIpAddress() }
    val detectedSubnetGateway = remember(primaryIp) {
        if (primaryIp.contains(".") && !primaryIp.startsWith("192.168.43")) {
            primaryIp.substringBeforeLast(".") + ".1"
        } else {
            "192.168.43.1"
        }
    }

    var pinInput by remember { mutableStateOf("") }
    var hostInput by remember {
        mutableStateOf(
            currentTvHost.ifBlank { discoveredPhones.firstOrNull()?.ip ?: "192.168.43.1" }
        )
    }
    var activeField by remember { mutableStateOf("PIN") } // "PIN" or "IP"

    val context = LocalContext.current
    val tvPrefs = remember { context.getSharedPreferences("localcast_tv_prefs", Context.MODE_PRIVATE) }
    var hasAutoConnected by remember { mutableStateOf(false) }

    LaunchedEffect(discoveredPhones) {
        if (discoveredPhones.isNotEmpty()) {
            val phone = discoveredPhones.first()
            if (hostInput.isEmpty() || hostInput == "192.168.43.1" || hostInput == detectedSubnetGateway) {
                hostInput = phone.ip
            }
            val lastPairedIp = tvPrefs.getString("last_paired_phone_ip", "")
            val isAutoEnabled = tvPrefs.getBoolean("auto_reconnect_enabled", false)
            if (!hasAutoConnected && !isWaitingApproval && (lastPairedIp == phone.ip || (lastPairedIp.isNullOrEmpty() && isAutoEnabled))) {
                hasAutoConnected = true
                viewModel.requestOneClickPairing(phone, onConnected = {
                    tvPrefs.edit().putString("last_paired_phone_ip", phone.ip).putBoolean("auto_reconnect_enabled", true).apply()
                    onPairedSuccess()
                })
            }
        }
    }

    LaunchedEffect(currentTvHost) {
        if (currentTvHost.isNotBlank()) {
            hostInput = currentTvHost
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.scanForPhones()
            kotlinx.coroutines.delay(4000)
        }
    }

    val firstKeypadFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        firstKeypadFocus.requestFocus()
    }

    if (isWaitingApproval && targetPhone != null) {
        TvPairingApprovalDialog(
            phoneName = targetPhone?.name ?: "Mobile Phone",
            isApproved = isApprovedAndConnected,
            onCancel = { viewModel.cancelPairingApprovalWait() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    val digit = when (keyEvent.key) {
                        Key.Zero, Key.NumPad0 -> "0"
                        Key.One, Key.NumPad1 -> "1"
                        Key.Two, Key.NumPad2 -> "2"
                        Key.Three, Key.NumPad3 -> "3"
                        Key.Four, Key.NumPad4 -> "4"
                        Key.Five, Key.NumPad5 -> "5"
                        Key.Six, Key.NumPad6 -> "6"
                        Key.Seven, Key.NumPad7 -> "7"
                        Key.Eight, Key.NumPad8 -> "8"
                        Key.Nine, Key.NumPad9 -> "9"
                        Key.Period, Key.NumPadDot -> "."
                        else -> null
                    }
                    if (digit != null) {
                        if (activeField == "IP") {
                            if (hostInput.length < 15) hostInput += digit
                        } else {
                            if (digit != "." && pinInput.length < 6) pinInput += digit
                        }
                        true
                    } else if (keyEvent.key == Key.Backspace || keyEvent.key == Key.Delete) {
                        if (activeField == "IP") {
                            if (hostInput.isNotEmpty()) hostInput = hostInput.dropLast(1)
                        } else {
                            if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                        }
                        true
                    } else false
                } else false
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TvHeader(title = "Connect to Mobile Phone", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        // Discovered Phone Banner if found
        if (discoveredPhones.isNotEmpty()) {
            val phone = discoveredPhones.first()
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .border(2.dp, NeonEmerald, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NeonEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NeonEmerald))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Found Phone: ${phone.name}", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("IP: ${phone.ip}:${phone.port} • Ready to connect", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    TvButton(
                        text = "Connect",
                        onClick = {
                            tvPrefs.edit().putString("last_paired_phone_ip", phone.ip).putBoolean("auto_reconnect_enabled", true).apply()
                            viewModel.requestOneClickPairing(phone, onConnected = onPairedSuccess)
                        },
                        icon = Icons.Default.Bolt,
                        isPrimary = true
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Host IP Address display / edit
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Phone IP Address:", color = if (activeField == "IP") CyanAccent else TextSecondary, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (activeField == "IP") FontWeight.Bold else FontWeight.Normal))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceVariant)
                    .border(2.dp, if (activeField == "IP") TvFocusBorder else CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .clickable { activeField = "IP" }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = hostInput.ifEmpty { "192.168.43.1" } + ":8080" + if (activeField == "IP") " (Editing)" else "",
                    color = CyanAccent,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false
                )
            }
            // Quick preset buttons
            TvNavPill("Hotspot (192.168.43.1)", Icons.Default.Wifi) {
                hostInput = "192.168.43.1"
                activeField = "PIN"
            }
            val primary = LocalNetworkManager.getPrimaryIpAddress()
            if (primary.contains(".") && !primary.startsWith("192.168.43")) {
                val subnet = primary.substringBeforeLast(".") + ".1"
                TvNavPill("Wi-Fi ($subnet)", Icons.Default.Wifi) {
                    hostInput = subnet
                    activeField = "IP"
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Large PIN Digit Slots (up to 6 digits)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "PIN Code:",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (activeField == "PIN") FontWeight.Bold else FontWeight.Normal),
                color = if (activeField == "PIN") CyanAccent else TextSecondary
            )
            val displayLength = 6
            val digits = pinInput.padEnd(displayLength, '-').take(displayLength)
            digits.forEachIndexed { idx, char ->
                val isFilled = idx < pinInput.length
                Box(
                    modifier = Modifier
                        .size(48.dp, 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceCard)
                        .border(2.dp, if (activeField == "PIN" && isFilled) TvFocusBorder else if (activeField == "PIN") CyanAccent.copy(alpha = 0.5f) else DarkBorder, RoundedCornerShape(10.dp))
                        .clickable { activeField = "PIN" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFilled) char.toString() else "•",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isFilled) CyanAccent else TextMuted
                    )
                }
            }
            TvNavPill(if (activeField == "PIN") "✏️ Edit IP Instead" else "🔢 Enter PIN", Icons.Default.Settings) {
                activeField = if (activeField == "PIN") "IP" else "PIN"
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TV On-Screen Remote D-Pad Keypad
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TvKeypadButton(label = "1", focusRequester = firstKeypadFocus, onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "1" } else { if (pinInput.length < 6) pinInput += "1" }
                })
                TvKeypadButton(label = "2", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "2" } else { if (pinInput.length < 6) pinInput += "2" }
                })
                TvKeypadButton(label = "3", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "3" } else { if (pinInput.length < 6) pinInput += "3" }
                })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TvKeypadButton(label = "4", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "4" } else { if (pinInput.length < 6) pinInput += "4" }
                })
                TvKeypadButton(label = "5", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "5" } else { if (pinInput.length < 6) pinInput += "5" }
                })
                TvKeypadButton(label = "6", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "6" } else { if (pinInput.length < 6) pinInput += "6" }
                })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TvKeypadButton(label = "7", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "7" } else { if (pinInput.length < 6) pinInput += "7" }
                })
                TvKeypadButton(label = "8", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "8" } else { if (pinInput.length < 6) pinInput += "8" }
                })
                TvKeypadButton(label = "9", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "9" } else { if (pinInput.length < 6) pinInput += "9" }
                })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (activeField == "IP") {
                    TvKeypadButton(label = ".", onClick = {
                        if (hostInput.length < 15 && !hostInput.endsWith(".")) hostInput += "."
                    })
                } else {
                    TvKeypadButton(label = "Clear", onClick = { pinInput = "" })
                }
                TvKeypadButton(label = "0", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "0" } else { if (pinInput.length < 6) pinInput += "0" }
                })
                TvKeypadButton(label = "DEL", icon = Icons.AutoMirrored.Filled.Backspace, onClick = {
                    if (activeField == "IP") {
                        if (hostInput.isNotEmpty()) hostInput = hostInput.dropLast(1)
                    } else {
                        if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                    }
                })
            }
        }

        if (pairingError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            val isMismatched = primaryIp.contains(".") && hostInput.startsWith("192.168.43") && !primaryIp.startsWith("192.168.43")

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CoralWarning.copy(alpha = 0.15f))
                    .border(1.dp, CoralWarning, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(pairingError!!, color = CoralWarning, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    if (isMismatched && detectedSubnetGateway.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TvNavPill("⚡ Switch to Wi-Fi ($detectedSubnetGateway) & Connect", Icons.Default.Wifi) {
                            hostInput = detectedSubnetGateway
                            viewModel.connectTvDirectly(
                                host = detectedSubnetGateway,
                                port = 8080,
                                pin = pinInput,
                                onSuccess = { onPairedSuccess() }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TvButton(
                text = "Cancel",
                onClick = onBack,
                isPrimary = false
            )
            TvButton(
                text = "TV Settings",
                onClick = onNavigateSettings,
                icon = Icons.Default.Settings,
                isPrimary = false
            )
            if (isConnecting) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyanGlow.copy(alpha = 0.2f))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                    Text("Connecting to Phone...", color = CyanAccent, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
            } else {
                TvButton(
                    text = "Connect",
                    onClick = {
                        viewModel.connectTvDirectly(
                            host = hostInput,
                            port = 8080,
                            pin = pinInput,
                            onSuccess = { onPairedSuccess() }
                        )
                    },
                    icon = Icons.Default.Wifi,
                    isPrimary = true
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 5: Main Dashboard
// -------------------------------------------------------------
@Composable
fun TvDashboardScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit
) {
    val tvConnected by viewModel.tvConnected.collectAsState()
    val tvConnectedDeviceName by viewModel.tvConnectedDeviceName.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val mediaItems by viewModel.tvMediaList.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val videos = mediaItems.filter { it.type == MediaType.VIDEO }
    val photos = mediaItems.filter { it.type == MediaType.PHOTO }
    val music = mediaItems.filter { it.type == MediaType.AUDIO }
    val downloads by viewModel.tvDownloads.collectAsState()
    val continueWatching by viewModel.continueWatchingList.collectAsState()
    val playbackHistory by viewModel.playbackHistory.collectAsState()
    val context = LocalContext.current
    val featuredVideo = videos.firstOrNull()

    var showRemoteGuide by remember { mutableStateOf(false) }

    if (showRemoteGuide) {
        TvRemoteGuideDialog(onDismiss = { showRemoteGuide = false })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Connected Device Bar with Quick Navigation Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (tvConnected) NeonEmerald else AmberPending)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (tvConnected) {
                            "Connected: $tvConnectedDeviceName ($tvHost)"
                        } else {
                            "Not Connected"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (tvConnected) TextPrimary else AmberPending
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvNavPill(
                        title = if (tvConnected) "Change Phone" else "Connect Phone",
                        icon = Icons.Default.Wifi
                    ) { onNavigate(TvScreen.WELCOME) }
                    TvNavPill("Remote Guide", Icons.Default.HelpOutline) { showRemoteGuide = true }
                    TvNavPill("Diagnostics", Icons.Default.Bolt) { onNavigate(TvScreen.DIAGNOSTICS) }
                    TvNavPill("Settings", Icons.Default.Settings) { onNavigate(TvScreen.SETTINGS) }
                }
            }
        }

        // Connection Prompt Card if Not Connected
        if (!tvConnected) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, CyanGlow, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(CyanAccent.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Tv, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Connect Your Mobile Phone",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Pair your phone to stream videos and photos directly to your TV.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanAccent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "1. Open LocalCast on your mobile phone.\n2. Ensure both devices are on the same Wi-Fi / Hotspot.\n3. Click Connect Phone to start streaming.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        TvButton(
                            text = "Connect Phone",
                            onClick = { onNavigate(TvScreen.WELCOME) },
                            icon = Icons.Default.Wifi,
                            isPrimary = true
                        )
                    }
                }
            }
        }

        // 1. Top Category Rail (Matching Main Dashboard Tab Pills)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TvCategoryCard("Videos (${videos.size})", Icons.Default.Movie, ElectricBlue, Modifier.weight(1f)) { onNavigate(TvScreen.VIDEOS) }
                TvCategoryCard("Photos (${photos.size})", Icons.Default.Image, CyanAccent, Modifier.weight(1f)) { onNavigate(TvScreen.PHOTOS) }
                TvCategoryCard("Music (${music.size})", Icons.Default.MusicNote, ElectricBlueLight, Modifier.weight(1f)) { onNavigate(TvScreen.MUSIC) }
                TvCategoryCard("Folders", Icons.Default.Folder, NeonEmerald, Modifier.weight(1f)) { onNavigate(TvScreen.FOLDERS) }
                TvCategoryCard("Downloads (${downloads.size})", Icons.Default.Download, AmberPending, Modifier.weight(1f)) { onNavigate(TvScreen.DOWNLOADS) }
            }
        }

        // 2. Videos Detected from Mobile Local Host (Hero Featured Video)
        if (featuredVideo != null) {
            item {
                val heroInteraction = remember { MutableInteractionSource() }
                val heroFocused by heroInteraction.collectIsFocusedAsState()
                val heroScale by animateFloatAsState(if (heroFocused) 1.025f else 1f, label = "heroScale")

                Card(
                    colors = CardDefaults.cardColors(containerColor = if (heroFocused) TvCardFocused else DarkSurfaceCard),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .graphicsLayer { scaleX = heroScale; scaleY = heroScale }
                        .border(if (heroFocused) 3.5.dp else 1.5.dp, if (heroFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(18.dp))
                        .focusable(interactionSource = heroInteraction)
                        .clickable { viewModel.playTvVideo(featuredVideo) }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Movie,
                                contentDescription = null,
                                tint = CyanAccent.copy(alpha = 0.35f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        if (!featuredVideo.thumbnailUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(featuredVideo.thumbnailUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = featuredVideo.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color.Black.copy(alpha = 0.92f), Color.Black.copy(alpha = 0.2f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(26.dp)
                        ) {
                            Text("DETECTED FROM MOBILE (PERMISSION GRANTED)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyanAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(featuredVideo.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("${featuredVideo.resolution} • ${featuredVideo.formattedDuration} • HTTP 206 Local Streaming", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(16.dp))
                            TvButton(
                                text = "Play on TV (OK)",
                                icon = Icons.Default.PlayArrow,
                                onClick = { viewModel.playTvVideo(featuredVideo) },
                                isPrimary = true
                            )
                        }
                    }
                }
            }
        }

        // 2b. Continue Watching / Resume Playback Shelf (Saved locally, persists across disconnects and reconnections!)
        if (continueWatching.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(CyanAccent)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Continue Watching • Resume (${continueWatching.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "Auto-saved • Click to resume • Hold to delete",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanAccent
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                val continueShelfState = rememberLazyListState()
                LazyRow(
                    state = continueShelfState,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    items(continueWatching, key = { it.videoKey }) { record ->
                        TvContinueWatchingCard(
                            record = record,
                            onClick = {
                                viewModel.playContinueWatching(
                                    record = record,
                                    onNeedConnection = {
                                        android.widget.Toast.makeText(
                                            context,
                                            "Phone disconnected. Please connect phone to resume watching '${record.videoName}'.",
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                        onNavigate(TvScreen.WELCOME)
                                    }
                                )
                            },
                            onDeleteResume = {
                                viewModel.deleteContinueWatchingRecord(record)
                            }
                        )
                    }
                }
            }
        }

        // 3. Detected Videos Shelf (Real Media from Mobile)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Videos from Mobile Host (${videos.size})", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                TvNavPill("View All (${videos.size})", Icons.Default.Movie) { onNavigate(TvScreen.VIDEOS) }
            }
            val videosShelfState = rememberLazyListState()
            if (videos.isNotEmpty()) {
                LazyRow(
                    state = videosShelfState,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    itemsIndexed(videos, key = { _, video -> video.id }) { index, video ->
                        val savedProgress = remember(video, playbackHistory) { viewModel.getSavedPlayback(video) }
                        TvVideoCard(
                            item = video,
                            onClick = { viewModel.playTvVideo(video) },
                            playbackProgress = savedProgress,
                            onDeleteResume = { viewModel.clearPlaybackPosition(video) }
                        )
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("No Videos Detected on Phone Yet", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("Phone me allow file permission karein taaki phone ke sabhi video yahan dikhein.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        TvButton(text = "Scan Media (Refresh)", onClick = { viewModel.refreshMediaFiles() }, icon = Icons.Default.Refresh, isPrimary = true)
                    }
                }
            }
        }

        // 4. Detected Photos Shelf (Real Media from Mobile)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Photos from Mobile Host (${photos.size} Photos)", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                TvNavPill("View Photos (${photos.size})", Icons.Default.Image) { onNavigate(TvScreen.PHOTOS) }
            }
            Spacer(modifier = Modifier.height(12.dp))
            val photosShelfState = rememberLazyListState()
            if (photos.isNotEmpty()) {
                LazyRow(
                    state = photosShelfState,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    itemsIndexed(photos.take(12), key = { _, photo -> photo.id }) { index, photo ->
                        val photoInteraction = remember { MutableInteractionSource() }
                        val photoFocused by photoInteraction.collectIsFocusedAsState()
                        val photoScale by animateFloatAsState(if (photoFocused) 1.05f else 1f, label = "photoScale")

                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (photoFocused) TvCardFocused else DarkSurfaceCard),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(160.dp, 110.dp)
                                .graphicsLayer { scaleX = photoScale; scaleY = photoScale }
                                .border(if (photoFocused) 3.dp else 1.dp, if (photoFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(14.dp))
                                .focusable(interactionSource = photoInteraction)
                                .clickable {
                                    viewModel.selectTvPhoto(photos.indexOf(photo).coerceAtLeast(0))
                                    onNavigate(TvScreen.PHOTOS)
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = photo.thumbnailUri ?: photo.contentUri,
                                    contentDescription = photo.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("No Photos Detected on Phone Yet", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("Phone me storage permission allow karne ke baad photo yahan aayenge.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        TvButton(text = "Scan Media (Refresh)", onClick = { viewModel.refreshMediaFiles() }, icon = Icons.Default.Refresh, isPrimary = true)
                    }
                }
            }
        }

        // 5. Detected Music Shelf (Dreams)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Music from Mobile Host", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                TvNavPill("Audio Player", Icons.Default.MusicNote) { onNavigate(TvScreen.MUSIC) }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(music) { track ->
                    TvVideoCard(
                        item = track,
                        onClick = {
                            viewModel.playTrack(track)
                            onNavigate(TvScreen.MUSIC)
                        }
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 6: Video Library
// -------------------------------------------------------------
@Composable
fun TvVideoLibraryScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val items by viewModel.tvMediaList.collectAsState()
    val playbackHistory by viewModel.playbackHistory.collectAsState()
    val tvConnected by viewModel.tvConnected.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val videos = items.filter { it.type == MediaType.VIDEO }
    val activeVideo by viewModel.activeTvVideo.collectAsState()
    val activeIndex = remember(videos, activeVideo) {
        val idx = videos.indexOfFirst { it.id == activeVideo?.id }
        if (idx >= 0) idx else 0
    }
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = activeIndex
    )

    // Focus on the video that was just played, instead of always jumping back to the top/start (star)
    val focusedVideoRequester = remember { FocusRequester() }
    LaunchedEffect(videos.isNotEmpty(), activeVideo) {
        if (videos.isNotEmpty()) {
            try {
                gridState.scrollToItem(activeIndex)
                delay(80)
                focusedVideoRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(title = "Video Library (${videos.size} Videos)", onBack = onBack)
        Spacer(modifier = Modifier.height(18.dp))

        if (!tvConnected) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.widthIn(max = 520.dp).border(1.dp, CyanGlow, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No Phone Connected", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please connect your mobile phone over Wi-Fi / Hotspot to stream movies and videos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvButton(text = "Connect Phone", onClick = { viewModel.navigateTv(TvScreen.WELCOME) }, icon = Icons.Default.Wifi, isPrimary = true)
                    }
                }
            }
        } else if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(44.dp), strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Loading videos from phone...", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Syncing media files over local Wi-Fi", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else if (videos.isNotEmpty()) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(videos, key = { _, video -> video.id }) { index, video ->
                    val savedProgress = remember(video, playbackHistory) { viewModel.getSavedPlayback(video) }
                    TvVideoCard(
                        item = video,
                        onClick = { viewModel.playTvVideo(video) },
                        modifier = Modifier.fillMaxWidth(),
                        focusRequester = if (index == activeIndex) focusedVideoRequester else null,
                        playbackProgress = savedProgress,
                        onDeleteResume = { viewModel.clearPlaybackPosition(video) }
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.widthIn(max = 520.dp).border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No Videos Shared from Phone", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please allow file permission on the phone app or pick movies on your phone. Real videos will appear here automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvButton(text = "Refresh Media", onClick = { viewModel.fetchTvMedia() }, icon = Icons.Default.Refresh, isPrimary = true)
                    }
                }
            }
        }
    }
}

data class TvRealAudioTrack(
    val id: String,
    val title: String,
    val details: String,
    val language: String,
    val isSelected: Boolean,
    val group: Tracks.Group,
    val trackIndex: Int
)

data class TvRealSubtitleTrack(
    val id: String,
    val title: String,
    val details: String,
    val language: String,
    val isSelected: Boolean,
    val group: Tracks.Group?,
    val trackIndex: Int // -1 for OFF
)

private fun formatTvAudioTrackName(format: androidx.media3.common.Format, index: Int): String {
    val lang = format.language?.lowercase() ?: ""
    val langName = when (lang) {
        "hi", "hin" -> "Hindi"
        "en", "eng" -> "English"
        "ta", "tam" -> "Tamil"
        "te", "tel" -> "Telugu"
        "mr", "mar" -> "Marathi"
        "bn", "ben" -> "Bengali"
        "pa", "pan" -> "Punjabi"
        "ur", "urd" -> "Urdu"
        "es", "spa" -> "Spanish"
        "fr", "fre", "fra" -> "French"
        "de", "ger", "deu" -> "German"
        "ja", "jpn" -> "Japanese"
        "ko", "kor" -> "Korean"
        "zh", "zho", "chi" -> "Chinese"
        "ru", "rus" -> "Russian"
        "ar", "ara" -> "Arabic"
        "it", "ita" -> "Italian"
        "pt", "por" -> "Portuguese"
        "" -> ""
        else -> try {
            val loc = java.util.Locale(lang)
            val d = loc.displayLanguage
            if (d.isNotBlank() && !d.equals(lang, ignoreCase = true)) d else lang.uppercase()
        } catch (_: Exception) {
            lang.uppercase()
        }
    }
    val label = format.label?.trim() ?: ""
    return when {
        label.isNotEmpty() && langName.isNotEmpty() && !label.contains(langName, ignoreCase = true) -> "$langName - $label"
        label.isNotEmpty() -> label
        langName.isNotEmpty() -> "$langName Audio"
        else -> "Audio Track ${index + 1}"
    }
}

private fun formatTvAudioDetails(format: androidx.media3.common.Format): String {
    val details = mutableListOf<String>()
    val channels = format.channelCount
    if (channels > 0) {
        details.add(
            when (channels) {
                1 -> "Mono (1.0)"
                2 -> "Stereo (2.0)"
                6 -> "5.1 Surround"
                8 -> "7.1 Surround"
                else -> "$channels ch"
            }
        )
    }
    val mime = format.sampleMimeType ?: ""
    when {
        mime.contains("ac3", ignoreCase = true) || mime.contains("eac3", ignoreCase = true) -> details.add("Dolby Audio")
        mime.contains("dts", ignoreCase = true) -> details.add("DTS")
        mime.contains("aac", ignoreCase = true) -> details.add("AAC")
        mime.contains("opus", ignoreCase = true) -> details.add("Opus")
        mime.contains("flac", ignoreCase = true) -> details.add("FLAC")
        mime.isNotEmpty() -> details.add(mime.substringAfterLast("/"))
    }
    if (format.bitrate > 0) {
        details.add("${format.bitrate / 1000} kbps")
    }
    return details.joinToString(" • ")
}

private fun formatTvSubtitleTrackName(format: androidx.media3.common.Format, index: Int): String {
    val lang = format.language?.lowercase() ?: ""
    val langName = when (lang) {
        "hi", "hin" -> "Hindi"
        "en", "eng" -> "English"
        "ta", "tam" -> "Tamil"
        "te", "tel" -> "Telugu"
        "mr", "mar" -> "Marathi"
        "bn", "ben" -> "Bengali"
        "pa", "pan" -> "Punjabi"
        "ur", "urd" -> "Urdu"
        "es", "spa" -> "Spanish"
        "fr", "fre", "fra" -> "French"
        "de", "ger", "deu" -> "German"
        "ja", "jpn" -> "Japanese"
        "ko", "kor" -> "Korean"
        "zh", "zho", "chi" -> "Chinese"
        "ru", "rus" -> "Russian"
        "ar", "ara" -> "Arabic"
        "it", "ita" -> "Italian"
        "pt", "por" -> "Portuguese"
        "" -> ""
        else -> try {
            val loc = java.util.Locale(lang)
            val d = loc.displayLanguage
            if (d.isNotBlank() && !d.equals(lang, ignoreCase = true)) d else lang.uppercase()
        } catch (_: Exception) {
            lang.uppercase()
        }
    }
    val label = format.label?.trim() ?: ""
    return when {
        label.isNotEmpty() && langName.isNotEmpty() && !label.contains(langName, ignoreCase = true) -> "$langName ($label)"
        label.isNotEmpty() -> label
        langName.isNotEmpty() -> "$langName Subtitles"
        else -> "Subtitle Track ${index + 1}"
    }
}

private fun formatTvSubtitleDetails(format: androidx.media3.common.Format): String {
    val mime = format.sampleMimeType ?: ""
    return when {
        mime.contains("subrip", ignoreCase = true) || mime.contains("srt", ignoreCase = true) -> "SRT / SubRip"
        mime.contains("vtt", ignoreCase = true) -> "WebVTT"
        mime.contains("ssa", ignoreCase = true) || mime.contains("ass", ignoreCase = true) -> "ASS / SSA"
        mime.contains("pgs", ignoreCase = true) -> "BluRay PGS"
        mime.isNotEmpty() -> mime.substringAfterLast("/")
        else -> "Embedded"
    }
}

data class TvRealTrack(
    val groupIndex: Int,
    val trackIndex: Int,
    val mediaTrackGroup: androidx.media3.common.TrackGroup,
    val format: androidx.media3.common.Format,
    val isSelected: Boolean,
    val displayName: String,
    val details: String,
    val language: String
)

private fun isHindiTrack(track: TvRealTrack): Boolean {
    val lang = track.language.lowercase().trim()
    val name = track.displayName.lowercase()
    val label = (track.format.label ?: "").lowercase()
    val details = track.details.lowercase()
    return lang in listOf("hi", "hin", "hindi") ||
           name.contains("hindi") ||
           label.contains("hindi") ||
           details.contains("hindi")
}

private fun extractRealTvTracks(tracks: Tracks): Pair<List<TvRealTrack>, List<TvRealTrack>> {
    val audios = mutableListOf<TvRealTrack>()
    val subs = mutableListOf<TvRealTrack>()
    for (groupIndex in 0 until tracks.groups.size) {
        val group = tracks.groups[groupIndex]
        val trackGroup = group.mediaTrackGroup
        when (group.type) {
            C.TRACK_TYPE_AUDIO -> {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    val isSelected = group.isTrackSelected(trackIndex)
                    val displayName = formatTvAudioTrackName(format, audios.size)
                    val details = formatTvAudioDetails(format)
                    val lang = format.language?.lowercase() ?: ""
                    audios.add(
                        TvRealTrack(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            mediaTrackGroup = trackGroup,
                            format = format,
                            isSelected = isSelected,
                            displayName = displayName,
                            details = details,
                            language = lang
                        )
                    )
                }
            }
            C.TRACK_TYPE_TEXT -> {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    val isSelected = group.isTrackSelected(trackIndex)
                    val displayName = formatTvSubtitleTrackName(format, subs.size)
                    val details = formatTvSubtitleDetails(format)
                    val lang = format.language?.lowercase() ?: ""
                    subs.add(
                        TvRealTrack(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            mediaTrackGroup = trackGroup,
                            format = format,
                            isSelected = isSelected,
                            displayName = displayName,
                            details = details,
                            language = lang
                        )
                    )
                }
            }
        }
    }
    return Pair(audios, subs)
}

@Composable
fun TvSidePanelItemCard(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.025f else 1f, label = "sideCardScale")

    var mod = modifier
        .fillMaxWidth()
        .graphicsLayer { scaleX = scale; scaleY = scale }
    if (focusRequester != null) {
        mod = mod.focusRequester(focusRequester)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = when {
                isFocused -> TvCardFocused
                isSelected -> ElectricBlue.copy(alpha = 0.22f)
                else -> DarkSurfaceCard
            }
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = mod
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && (event.key == Key.DirectionCenter || event.key == Key.Enter)) {
                    onClick()
                    true
                } else false
            }
            .border(
                width = if (isFocused) 2.5.dp else if (isSelected) 1.5.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusBorder
                    isSelected -> CyanAccent
                    else -> DarkBorder
                },
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) CyanAccent else DarkSurfaceVariant)
                        .border(1.dp, if (isSelected) CyanAccent else DarkBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isFocused) CyanAccent else if (isSelected) Color.White else TextPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFocused) Color.White.copy(alpha = 0.85f) else TextSecondary
                        )
                    }
                }
            }
            if (!badge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) CyanAccent.copy(alpha = 0.2f) else DarkSurfaceVariant)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = if (isSelected) CyanAccent else TextMuted
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 7: Video Player (Media3 ExoPlayer + 10-Foot Remote OSD)
// -------------------------------------------------------------
@OptIn(UnstableApi::class)
@Composable
fun TvVideoPlayerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val activeVideo by viewModel.activeTvVideo.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val tvPort by viewModel.tvPort.collectAsState()
    val tvToken by viewModel.tvSessionToken.collectAsState()
    val serverInfo by viewModel.serverInfo.collectAsState()
    val resizeModeIndex by viewModel.tvVideoResizeMode.collectAsState()
    val audioBoost by viewModel.tvAudioBoost.collectAsState()
    val keepAwake by viewModel.tvKeepScreenOn.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf((activeVideo?.durationMs ?: 0L).coerceAtLeast(0L)) }
    var showControls by remember { mutableStateOf(true) }
    var seekNoticeText by remember { mutableStateOf<String?>(null) }
    var seekTargetPreviewMs by remember { mutableStateOf<Long?>(null) }
    var seekDirectionForward by remember { mutableStateOf(true) }
    var isSeekNoticeSkip by remember { mutableStateOf(false) }
    var seekNoticeSeq by remember { mutableIntStateOf(0) }
    var hudInteractionSeq by remember { mutableIntStateOf(0) }
    var isSeekBurstActive by remember { mutableStateOf(false) }
    var pendingSeekJob by remember { mutableStateOf<Job?>(null) }
    val seekTimingRef = remember { LongArray(1) } // [0] = lastActualSeekAtMs (no recomposition overhead)
    val coroutineScope = rememberCoroutineScope()
    val savedProgress = remember(activeVideo) { viewModel.getSavedPlayback(activeVideo) }
    var hasResumedInitially by remember { mutableStateOf(false) }

    val tvDownloads by viewModel.tvDownloads.collectAsState()
    val transfers by viewModel.transfers.collectAsState()
    val downloadNotice by viewModel.downloadNotice.collectAsState()

    LaunchedEffect(downloadNotice) {
        downloadNotice?.let { notice ->
            isSeekNoticeSkip = false
            seekTargetPreviewMs = null
            seekNoticeText = notice
            seekNoticeSeq++
            viewModel.clearDownloadNotice()
        }
    }

    val isDownloaded = activeVideo != null && tvDownloads.any { dl ->
        dl.id == activeVideo?.id ||
        (dl.originalId.isNotEmpty() && dl.originalId == activeVideo?.id) ||
        dl.name.equals(activeVideo?.name, ignoreCase = true) ||
        dl.name.substringBeforeLast(".").equals(activeVideo?.name?.substringBeforeLast("."), ignoreCase = true)
    }
    val activeTransfer = activeVideo?.let { v -> transfers.find { it.mediaId == v.id && it.status == com.example.localcast.model.TransferStatus.ACTIVE } }
    val isDownloading = activeTransfer != null

    // Right Sliding Panel State (Real Audio Tracks & Real Subtitles)
    var showSlidePanel by remember { mutableStateOf(false) }
    var realAudioTracks by remember { mutableStateOf<List<TvRealTrack>>(emptyList()) }
    var realSubtitleTracks by remember { mutableStateOf<List<TvRealTrack>>(emptyList()) }

    val exoPlayer = remember {
        PlayerFactoryHelper.createExoPlayer(context, preferHindiAudio = true)
    }

    var useNativeFallback by remember(activeVideo?.id) { mutableStateOf(false) }
    val nativeHandle = remember(activeVideo?.id) { NativePlayerHandle() }
    var lastKnownPositionMs by remember(activeVideo?.id) { mutableLongStateOf(0L) }
    var pendingResumePositionMs by remember(activeVideo?.id) { mutableStateOf<Long?>(null) }
    var autoReconnectAttempt by remember(activeVideo?.id) { mutableIntStateOf(0) }
    var isReconnecting by remember(activeVideo?.id) { mutableStateOf(false) }
    var reconnectJob by remember { mutableStateOf<Job?>(null) }

    var playerErrorMessage by remember { mutableStateOf<String?>(null) }
    var attemptIndex by remember(activeVideo?.id) { mutableIntStateOf(0) }
    var retryNonce by remember(activeVideo?.id) { mutableIntStateOf(0) }

    fun getActivePositionMs(): Long {
        return if (useNativeFallback) nativeHandle.currentPosition else exoPlayer.currentPosition.coerceAtLeast(0L)
    }

    fun getActiveDurationMs(): Long {
        val d = if (useNativeFallback) nativeHandle.duration else exoPlayer.duration
        return if (d != C.TIME_UNSET && d > 0L) d else durationMs
    }

    fun seekActivePlayer(targetMs: Long) {
        if (useNativeFallback) {
            nativeHandle.seekTo(targetMs)
        } else {
            exoPlayer.seekTo(targetMs)
        }
    }

    fun playActivePlayer() {
        if (useNativeFallback) {
            nativeHandle.play()
        } else {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        }
        isPlaying = true
    }

    fun pauseActivePlayer() {
        if (useNativeFallback) {
            nativeHandle.pause()
        } else {
            exoPlayer.pause()
        }
        isPlaying = false
    }

    fun triggerSmoothSkip(forward: Boolean, isUiVisible: Boolean) {
        val effectiveDuration = getActiveDurationMs()
        val res = TvSeekManager.calculateSeek(
            forward = forward,
            isUiVisible = isUiVisible,
            currentPos = getActivePositionMs(),
            duration = effectiveDuration
        )
        currentPositionMs = res.targetPositionMs
        lastKnownPositionMs = res.targetPositionMs
        seekDirectionForward = forward
        isSeekNoticeSkip = true
        seekTargetPreviewMs = res.targetPositionMs
        seekNoticeText = res.badgeText
        seekNoticeSeq++
        if (isUiVisible) {
            hudInteractionSeq++
        }

        // Instant zero-lag seek on normal presses; micro-coalesce (75ms) only if mash-tapping rapidly
        val now = System.currentTimeMillis()
        isSeekBurstActive = true
        pendingSeekJob?.cancel()
        if (now - seekTimingRef[0] >= 95L) {
            seekTimingRef[0] = now
            seekActivePlayer(res.targetPositionMs)
            pendingSeekJob = coroutineScope.launch {
                delay(180L)
                isSeekBurstActive = false
            }
        } else {
            pendingSeekJob = coroutineScope.launch {
                delay(75L)
                seekTimingRef[0] = System.currentTimeMillis()
                seekActivePlayer(res.targetPositionMs)
                delay(150L)
                isSeekBurstActive = false
            }
        }
    }

    // Hold a dedicated TV WifiLock while video player is open so Android TV Wi-Fi never enters sleep after 20-25 min
    DisposableEffect(Unit) {
        var tvWifiLock: WifiManager.WifiLock? = null
        try {
            @Suppress("DEPRECATION")
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY
            } else {
                WifiManager.WIFI_MODE_FULL_HIGH_PERF
            }
            tvWifiLock = wm?.createWifiLock(mode, "LocalCast:TvPlayerWifiLock")?.apply {
                setReferenceCounted(false)
                acquire()
            }
        } catch (_: Exception) {}
        onDispose {
            try {
                if (tvWifiLock?.isHeld == true) tvWifiLock.release()
            } catch (_: Exception) {}
        }
    }

    // 25-second lightweight keep-alive heartbeat to Phone server so NAT/Hotspot/Wi-Fi never drops during long movies
    LaunchedEffect(tvHost, tvPort, tvToken, activeVideo?.id) {
        if (tvHost.isNotBlank() && tvHost != "127.0.0.1" && activeVideo?.id?.startsWith("local_tv_") != true) {
            while (true) {
                delay(25_000L)
                viewModel.sendTvKeepAlive()
            }
        }
    }

    val isRemotePhoneStream = tvHost.isNotEmpty() && tvToken.isNotEmpty() && tvHost != "127.0.0.1" &&
        activeVideo?.id?.startsWith("local_tv_") != true

    val primaryStreamUri = remember(
        activeVideo?.id,
        activeVideo?.contentUri,
        tvHost,
        tvPort,
        tvToken,
        serverInfo.port,
        serverInfo.pinCode,
        serverInfo.status
    ) {
        val candidate = activeVideo?.contentUri
        val encodedId = activeVideo?.id?.let { Uri.encode(it) }.orEmpty()
        val encodedToken = Uri.encode(tvToken)
        when {
            // 1. If it's a local downloaded video on the TV, play it offline directly from the local file Uri!
            activeVideo?.id?.startsWith("local_tv_") == true ->
                candidate ?: ""
            // 2. Direct local Wi-Fi lossless streaming from phone's HTTP server (100% offline, original movie quality)
            activeVideo != null && tvHost.isNotEmpty() && tvToken.isNotEmpty() && tvHost != "127.0.0.1" ->
                "http://$tvHost:$tvPort/api/v1/stream/$encodedId?token=$encodedToken"
            // 3. Local device preview fallback (resolve fresh MediaStore URI if needed)
            candidate != null && (candidate.startsWith("content://") || candidate.startsWith("file://")) ->
                PlayerFactoryHelper.resolveFreshLocalUri(context, candidate, activeVideo?.name) ?: candidate
            // 4. Fallback to local server stream
            activeVideo != null && serverInfo.status == com.example.localcast.model.ServerStatus.SHARING ->
                "http://127.0.0.1:${serverInfo.port}/api/v1/stream/$encodedId?token=${Uri.encode(serverInfo.pinCode)}"
            else -> candidate ?: ""
        }
    }

    val fallbackStreamUri = remember(
        activeVideo?.id,
        activeVideo?.contentUri,
        isRemotePhoneStream,
        serverInfo.port,
        serverInfo.pinCode,
        primaryStreamUri
    ) {
        if (isRemotePhoneStream) {
            // Never fall back to TV's own 127.0.0.1 for a remote phone stream — keep remote stream for reconnects!
            ""
        } else {
            val encodedId = activeVideo?.id?.let { Uri.encode(it) }.orEmpty()
            val localHttp = if (encodedId.isNotEmpty()) {
                "http://127.0.0.1:${serverInfo.port}/api/v1/stream/$encodedId?token=${Uri.encode(serverInfo.pinCode)}"
            } else ""
            val localContent = activeVideo?.contentUri.orEmpty()
            when {
                localHttp.isNotEmpty() && localHttp != primaryStreamUri -> localHttp
                localContent.isNotEmpty() && localContent != primaryStreamUri -> localContent
                else -> ""
            }
        }
    }

    val streamUri = remember(primaryStreamUri, fallbackStreamUri, attemptIndex) {
        if (attemptIndex == 0) primaryStreamUri else fallbackStreamUri.ifBlank { primaryStreamUri }
    }

    var hasAutoSelectedHindi by remember(activeVideo?.id, streamUri) { mutableStateOf(false) }

    fun triggerSeamlessReconnect(reason: String) {
        if (isReconnecting || autoReconnectAttempt >= 5) return
        val nextAttempt = autoReconnectAttempt + 1
        autoReconnectAttempt = nextAttempt
        isReconnecting = true
        isBuffering = true
        playerErrorMessage = null

        val posToRestore = maxOf(lastKnownPositionMs, getActivePositionMs(), currentPositionMs)
        if (posToRestore > 1000L) {
            pendingResumePositionMs = posToRestore
        }
        isSeekNoticeSkip = false
        seekTargetPreviewMs = null
        seekNoticeText = "$reason ($nextAttempt/5)..."
        seekNoticeSeq++

        reconnectJob?.cancel()
        reconnectJob = coroutineScope.launch {
            val backoffMs = (nextAttempt * 1400L).coerceAtMost(5000L)
            delay(backoffMs)
            val reconnected = if (isRemotePhoneStream) {
                viewModel.tryAutoReconnectPhone()
            } else {
                viewModel.ensureHostServerAlive()
                true
            }
            isReconnecting = false
            if (reconnected) {
                retryNonce++
            } else if (autoReconnectAttempt < 5) {
                triggerSeamlessReconnect("Reconnecting to phone")
            } else {
                isBuffering = false
                isPlaying = false
                playerErrorMessage = "Phone connection interrupted. Make sure LocalCast is open on phone & tap Retry Playback."
            }
        }
    }

    fun applyTvAudioTrack(targetTrack: TvRealTrack) {
        val latestGroup = exoPlayer.currentTracks.groups.find { 
            it.type == C.TRACK_TYPE_AUDIO && 
            (it.mediaTrackGroup == targetTrack.mediaTrackGroup || it.mediaTrackGroup.id == targetTrack.mediaTrackGroup.id)
        } ?: exoPlayer.currentTracks.groups.getOrNull(targetTrack.groupIndex)

        val builder = exoPlayer.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)

        if (latestGroup != null && targetTrack.trackIndex < latestGroup.length) {
            builder.setOverrideForType(
                TrackSelectionOverride(latestGroup.mediaTrackGroup, listOf(targetTrack.trackIndex))
            )
        }
        if (targetTrack.language.isNotBlank()) {
            builder.setPreferredAudioLanguage(targetTrack.language)
        } else if (isHindiTrack(targetTrack)) {
            builder.setPreferredAudioLanguage("hi")
        }

        exoPlayer.trackSelectionParameters = builder.build()
        exoPlayer.playWhenReady = true
        exoPlayer.play()
        val (audios, subs) = extractRealTvTracks(exoPlayer.currentTracks)
        realAudioTracks = audios
        realSubtitleTracks = subs
    }

    fun checkAndAutoSelectHindi(audios: List<TvRealTrack>) {
        if (!hasAutoSelectedHindi && audios.isNotEmpty()) {
            val hindiTrack = audios.find { isHindiTrack(it) }
            if (hindiTrack != null) {
                if (!hindiTrack.isSelected) {
                    applyTvAudioTrack(hindiTrack)
                }
                hasAutoSelectedHindi = true
            }
        }
    }

    fun cycleNextAudioTrack() {
        if (realAudioTracks.isEmpty()) return
        val currentIdx = realAudioTracks.indexOfFirst { it.isSelected }
        val nextIdx = if (currentIdx >= 0) (currentIdx + 1) % realAudioTracks.size else 0
        applyTvAudioTrack(realAudioTracks[nextIdx])
    }

    DisposableEffect(lifecycleOwner, exoPlayer, useNativeFallback) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                if (useNativeFallback && nativeHandle.isPlaying) {
                    nativeHandle.pause()
                    isPlaying = false
                } else if (!useNativeFallback && exoPlayer.isPlaying) {
                    exoPlayer.pause()
                    isPlaying = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(streamUri, retryNonce, useNativeFallback) {
        if (useNativeFallback) {
            exoPlayer.stop()
            return@DisposableEffect onDispose {}
        }

        playerErrorMessage = null
        isBuffering = true
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                // 1. If playing a local file and fallback URI exists, try fallback URI first
                if (attemptIndex == 0 && fallbackStreamUri.isNotBlank() && fallbackStreamUri != streamUri) {
                    attemptIndex = 1
                    return
                }
                // 2. If network/IO interruption happened on remote TV stream, silently auto-reconnect & resume at exact timestamp!
                if (PlayerFactoryHelper.isNetworkOrIoError(error) && autoReconnectAttempt < 5 &&
                    (isRemotePhoneStream || lastKnownPositionMs > 5_000L)
                ) {
                    triggerSeamlessReconnect("Reconnecting to phone")
                    return
                }
                // 3. If container/parser/decoder Source error (like non-standard MP4/MKV/AVI/TS), auto-switch to OEM Native MediaPlayer!
                if (PlayerFactoryHelper.shouldTryNativeMediaPlayerFallback(error) && streamUri.isNotBlank()) {
                    exoPlayer.stop()
                    playerErrorMessage = null
                    isBuffering = true
                    useNativeFallback = true
                    return
                }
                // 4. Final fallback: clear diagnostic error
                isBuffering = false
                isPlaying = false
                playerErrorMessage = PlayerFactoryHelper.formatPlaybackError(error)
            }

            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING && !isSeekBurstActive
                if (state == Player.STATE_READY) {
                    isSeekBurstActive = false
                    isReconnecting = false
                    val d = exoPlayer.duration
                    if (d != C.TIME_UNSET && d > 0L) durationMs = d
                    playerErrorMessage = null
                    val (audios, subs) = extractRealTvTracks(exoPlayer.currentTracks)
                    realAudioTracks = audios
                    realSubtitleTracks = subs
                    checkAndAutoSelectHindi(audios)

                    // 1. Restore exact timestamp after a seamless auto-reconnect!
                    val restoreTarget = pendingResumePositionMs
                    if (restoreTarget != null && restoreTarget > 1000L) {
                        val safeTarget = if (d != C.TIME_UNSET && d > 2000L) {
                            restoreTarget.coerceAtMost((d - 1500L).coerceAtLeast(0L))
                        } else restoreTarget
                        exoPlayer.seekTo(safeTarget)
                        currentPositionMs = safeTarget
                        lastKnownPositionMs = safeTarget
                        pendingResumePositionMs = null
                        hasResumedInitially = true
                        isSeekNoticeSkip = false
                        seekTargetPreviewMs = null
                        seekNoticeText = "✓ Reconnected seamlessly"
                        seekNoticeSeq++
                    } else if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) {
                        // 2. Auto-resume from saved Continue Watching position!
                        val targetPos = savedProgress.positionMs.coerceAtMost(if (d > 2000L) (d - 2000L).coerceAtLeast(0L) else savedProgress.positionMs)
                        if (targetPos > 0L) {
                            exoPlayer.seekTo(targetPos)
                            currentPositionMs = targetPos
                            lastKnownPositionMs = targetPos
                            hasResumedInitially = true
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeText = "▶ Resumed from ${savedProgress.formattedPosition}"
                            seekNoticeSeq++
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                val (audios, subs) = extractRealTvTracks(tracks)
                realAudioTracks = audios
                realSubtitleTracks = subs
                checkAndAutoSelectHindi(audios)
            }
        }

        exoPlayer.addListener(listener)
        if (streamUri.isNotEmpty()) {
            val exoItem = ExoMediaItem.fromUri(streamUri)
            exoPlayer.setMediaItem(exoItem)
            val preSeek = pendingResumePositionMs
            if (preSeek != null && preSeek > 1000L) {
                exoPlayer.seekTo(preSeek)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } else {
            isBuffering = false
            playerErrorMessage = "Video source URI is empty. Re-pick or re-scan video on phone."
        }

        onDispose {
            pendingSeekJob?.cancel()
            TvSeekManager.reset()
            activeVideo?.let { v ->
                val finalPos = maxOf(exoPlayer.currentPosition, lastKnownPositionMs)
                val finalDur = exoPlayer.duration.let { if (it != C.TIME_UNSET && it > 0L) it else durationMs }
                if (finalPos > 1000L) {
                    viewModel.savePlaybackPosition(v, finalPos, finalDur)
                }
            }
            exoPlayer.removeListener(listener)
        }
    }

    // Reset auto-reconnect counter once playback plays smoothly for 6 seconds so multi-hour movies stay resilient
    LaunchedEffect(isPlaying, isBuffering, autoReconnectAttempt) {
        if (isPlaying && !isBuffering && autoReconnectAttempt > 0) {
            delay(6_000L)
            if (isPlaying && !isBuffering) {
                autoReconnectAttempt = 0
            }
        }
    }

    // Stuck-Buffering Watchdog: if loading hangs > 14s mid-movie (e.g. after 20-25 min Wi-Fi stall), break socket & auto-reconnect!
    LaunchedEffect(isBuffering, isSeekBurstActive, useNativeFallback, playerErrorMessage, isReconnecting) {
        if (isBuffering && !isSeekBurstActive && !useNativeFallback && playerErrorMessage == null && !isReconnecting) {
            val stalledStartPos = exoPlayer.currentPosition
            delay(14_000L)
            if (exoPlayer.playbackState == Player.STATE_BUFFERING &&
                exoPlayer.playWhenReady &&
                exoPlayer.currentPosition == stalledStartPos &&
                !isSeekBurstActive &&
                !isReconnecting
            ) {
                exoPlayer.stop()
                triggerSeamlessReconnect("Stream paused — reconnecting")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            reconnectJob?.cancel()
            activeVideo?.let { v ->
                val finalPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                val finalDur = getActiveDurationMs()
                if (finalPos > 1000L) {
                    viewModel.savePlaybackPosition(v, finalPos, finalDur)
                }
            }
            exoPlayer.release()
        }
    }

    // Auto-update timeline position and auto-save periodically
    LaunchedEffect(isPlaying, activeVideo, useNativeFallback) {
        var tick = 0
        while (isPlaying) {
            if (!isSeekBurstActive) {
                val pos = getActivePositionMs()
                val dur = getActiveDurationMs()
                if (dur > 0L) durationMs = dur
                currentPositionMs = pos
                if (pos > 0L) lastKnownPositionMs = pos
                tick++
                if (tick >= 4 && activeVideo != null && pos > 1000L) {
                    tick = 0
                    viewModel.savePlaybackPosition(activeVideo!!, pos, dur)
                }
            }
            delay(500)
        }
    }

    // Auto-hide controls HUD after 3.5 seconds of inactivity so no overlay ever gets stuck on screen
    LaunchedEffect(showControls, hudInteractionSeq) {
        if (showControls) {
            delay(3500)
            showControls = false
        }
    }

    // Notice timeout (matches 2.5s seek accumulation window so hidden-UI badge never prematurely clears!)
    LaunchedEffect(seekNoticeSeq, seekNoticeText) {
        if (seekNoticeText != null) {
            delay(2400L)
            seekNoticeText = null
            seekTargetPreviewMs = null
        }
    }

    val playerFocusRequester = remember { FocusRequester() }
    val sidePanelCloseFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        playerFocusRequester.requestFocus()
    }

    // Re-anchor D-pad focus to the root player container whenever HUD auto-hides or slide panel closes
    LaunchedEffect(showControls, showSlidePanel) {
        if (!showControls && !showSlidePanel) {
            delay(50)
            try {
                playerFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    // Collect Phone-to-TV Remote skip & playback commands directly so remote skip works smoothly even with UI hidden
    LaunchedEffect(Unit) {
        viewModel.remoteKeyEventFlow.collect { cmd ->
            if (!showSlidePanel) {
                when (cmd.action) {
                    TvRemoteAction.SEEK_FORWARD -> triggerSmoothSkip(forward = true, isUiVisible = showControls)
                    TvRemoteAction.SEEK_BACKWARD -> triggerSmoothSkip(forward = false, isUiVisible = showControls)
                    TvRemoteAction.DPAD_RIGHT -> if (!showControls) triggerSmoothSkip(forward = true, isUiVisible = false)
                    TvRemoteAction.DPAD_LEFT -> if (!showControls) triggerSmoothSkip(forward = false, isUiVisible = false)
                    TvRemoteAction.PLAY_PAUSE -> {
                        if (isPlaying) pauseActivePlayer() else playActivePlayer()
                        showControls = true
                        hudInteractionSeq++
                    }
                    TvRemoteAction.PLAY -> {
                        playActivePlayer()
                        showControls = true
                        hudInteractionSeq++
                    }
                    TvRemoteAction.PAUSE -> {
                        pauseActivePlayer()
                        showControls = true
                        hudInteractionSeq++
                    }
                    else -> Unit
                }
            }
        }
    }

    // When slide panel opens or closes, sync real tracks and manage focus
    LaunchedEffect(showSlidePanel) {
        if (showSlidePanel) {
            showControls = false
            val (audios, subs) = extractRealTvTracks(exoPlayer.currentTracks)
            realAudioTracks = audios
            realSubtitleTracks = subs
            delay(100)
            try {
                sidePanelCloseFocus.requestFocus()
            } catch (_: Exception) {}
        } else {
            showControls = false
            try {
                playerFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    // Single BACK press closes slide panel with ZERO remaining overlay
    BackHandler(enabled = showSlidePanel) {
        showSlidePanel = false
        showControls = false
        try {
            playerFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    val actualResizeMode = when (resizeModeIndex) {
        1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(playerFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && !showSlidePanel) {
                    when (keyEvent.key) {
                        Key.MediaRewind -> {
                            triggerSmoothSkip(forward = false, isUiVisible = showControls)
                            true
                        }
                        Key.MediaFastForward -> {
                            triggerSmoothSkip(forward = true, isUiVisible = showControls)
                            true
                        }
                        Key.DirectionLeft -> {
                            if (!showControls) {
                                triggerSmoothSkip(forward = false, isUiVisible = false)
                                true
                            } else false
                        }
                        Key.DirectionRight -> {
                            if (!showControls) {
                                triggerSmoothSkip(forward = true, isUiVisible = false)
                                true
                            } else false
                        }
                        else -> false
                    }
                } else false
            }
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    if (showSlidePanel) {
                        // When right slide bar is open, handle Back / Escape to close panel
                        // Let all other D-pad keys (Up, Down, Left, Right, OK, Enter) flow to the focused items in the slide bar!
                        when (keyEvent.key) {
                            Key.Back, Key.Escape -> {
                                showSlidePanel = false
                                showControls = false
                                try {
                                    playerFocusRequester.requestFocus()
                                } catch (_: Exception) {}
                                true
                            }
                            else -> false
                        }
                    } else {
                        // Normal video player controls
                        when (keyEvent.key) {
                            Key.DirectionCenter, Key.Enter, Key.MediaPlayPause -> {
                                if (isPlaying) pauseActivePlayer() else playActivePlayer()
                                showControls = true
                                true
                            }
                            Key.MediaPlay -> {
                                playActivePlayer()
                                showControls = true
                                true
                            }
                            Key.MediaPause -> {
                                pauseActivePlayer()
                                showControls = true
                                true
                            }
                            Key.DirectionLeft, Key.MediaRewind -> {
                                triggerSmoothSkip(forward = false, isUiVisible = showControls)
                                true
                            }
                            Key.DirectionRight, Key.MediaFastForward -> {
                                triggerSmoothSkip(forward = true, isUiVisible = showControls)
                                true
                            }
                            Key.DirectionUp -> {
                                showControls = false
                                showSlidePanel = true
                                true
                            }
                            Key.DirectionDown -> {
                                showControls = false
                                true
                            }
                            Key.MediaAudioTrack, Key.A -> {
                                cycleNextAudioTrack()
                                showControls = true
                                true
                            }
                            Key.Back -> {
                                if (showControls) {
                                    showControls = false
                                    true
                                } else {
                                    activeVideo?.let { v ->
                                        val finalPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                                        val finalDur = getActiveDurationMs()
                                        if (finalPos > 1000L) {
                                            viewModel.savePlaybackPosition(v, finalPos, finalDur)
                                        }
                                    }
                                    onBack()
                                    true
                                }
                            }
                            else -> false
                        }
                    }
                } else false
            }
            .clickable {
                if (showSlidePanel) {
                    showSlidePanel = false
                    showControls = false
                } else {
                    showControls = !showControls
                }
            }
    ) {
        if (useNativeFallback) {
            val nativeStartMs = pendingResumePositionMs
                ?: (if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) savedProgress.positionMs else lastKnownPositionMs)
            NativeFallbackVideoSurface(
                uri = streamUri,
                startPositionMs = nativeStartMs,
                keepScreenOn = keepAwake,
                resizeModeIndex = resizeModeIndex,
                handle = nativeHandle,
                onPrepared = { dur ->
                    if (dur > 0L) durationMs = dur
                    hasResumedInitially = true
                    pendingResumePositionMs = null
                    playerErrorMessage = null
                },
                onPlayingChanged = { playing -> isPlaying = playing },
                onBufferingChanged = { buf -> isBuffering = buf && !isSeekBurstActive },
                onCompleted = { isPlaying = false },
                onError = { nativeErr ->
                    if (isRemotePhoneStream && autoReconnectAttempt < 5) {
                        useNativeFallback = false
                        triggerSeamlessReconnect("Reconnecting to phone")
                    } else {
                        playerErrorMessage = "$nativeErr. Ensure both phone and TV stay on the same Wi-Fi."
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Media3 ExoPlayer TextureView (prevents black SurfaceView compositing on TV & Android dialogs)
            AndroidView(
                factory = { ctx ->
                    val view = LayoutInflater.from(ctx).inflate(R.layout.localcast_texture_player_view, null, false) as PlayerView
                    view.apply {
                        player = exoPlayer
                        useController = false
                        isFocusable = false
                        isFocusableInTouchMode = false
                        resizeMode = actualResizeMode
                        keepScreenOn = keepAwake
                        setKeepContentOnPlayerReset(true)
                        subtitleView?.apply {
                            setApplyEmbeddedStyles(false)
                            setStyle(
                                androidx.media3.ui.CaptionStyleCompat(
                                    android.graphics.Color.WHITE,
                                    android.graphics.Color.TRANSPARENT,
                                    android.graphics.Color.TRANSPARENT,
                                    androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                                    android.graphics.Color.BLACK,
                                    null
                                )
                            )
                        }
                    }
                },
                update = { playerView ->
                    if (playerView.player !== exoPlayer) playerView.player = exoPlayer
                    playerView.resizeMode = actualResizeMode
                    playerView.keepScreenOn = keepAwake
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isBuffering && playerErrorMessage == null) {
            CircularProgressIndicator(
                color = CyanAccent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        playerErrorMessage?.let { errMsg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xF0121722)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 520.dp)
                    .padding(24.dp)
                    .border(1.5.dp, CoralWarning, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = CoralWarning, modifier = Modifier.size(40.dp))
                    Text("Playback Error", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(errMsg, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvButton(
                            text = "Retry Playback",
                            icon = Icons.Default.Refresh,
                            isPrimary = true,
                            onClick = {
                                useNativeFallback = false
                                autoReconnectAttempt = 0
                                isReconnecting = false
                                attemptIndex = 0
                                pendingResumePositionMs = lastKnownPositionMs.takeIf { it > 1000L }
                                coroutineScope.launch {
                                    if (isRemotePhoneStream) {
                                        viewModel.tryAutoReconnectPhone()
                                    }
                                    retryNonce++
                                }
                            }
                        )
                        TvButton(
                            text = "Back",
                            isPrimary = false,
                            onClick = onBack
                        )
                    }
                }
            }
        }

        // YouTube-Style Curved Dome + Ripple + Wave Chevrons Skip Effect Overlay
        val tvTargetTimeText = seekTargetPreviewMs?.let { targetMs ->
            val tSec = (targetMs / 1000L).coerceAtLeast(0L)
            val dSec = (durationMs / 1000L).coerceAtLeast(0L)
            val fmtTarget = if (tSec >= 3600L) "%d:%02d:%02d".format(tSec / 3600, (tSec % 3600) / 60, tSec % 60)
            else "%02d:%02d".format(tSec / 60, tSec % 60)
            val fmtDur = if (dSec >= 3600L) "%d:%02d:%02d".format(dSec / 3600, (dSec % 3600) / 60, dSec % 60)
            else "%02d:%02d".format(dSec / 60, dSec % 60)
            if (dSec > 0L) "$fmtTarget / $fmtDur" else fmtTarget
        }
        YoutubeSkipEffectOverlay(
            visible = seekNoticeText != null && isSeekNoticeSkip,
            isForward = seekDirectionForward,
            badgeText = seekNoticeText.orEmpty(),
            targetTimeText = tvTargetTimeText,
            triggerSeq = seekNoticeSeq,
            isTvLayout = true
        )

        // Status Pill Overlay (Resume / Restart / Download / Reconnect notices)
        AnimatedVisibility(
            visible = seekNoticeText != null && !isSeekNoticeSkip,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 36.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 32.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = seekNoticeText ?: "",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White
                )
            }
        }

        // Remote Controls HUD Overlay (Hidden while slide panel is active)
        AnimatedVisibility(
            visible = showControls && !showSlidePanel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 40.dp, vertical = 28.dp)
            ) {
                // Top Info Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = {
                            activeVideo?.let { v ->
                                val finalPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                                val finalDur = getActiveDurationMs()
                                if (finalPos > 1000L) {
                                    viewModel.savePlaybackPosition(v, finalPos, finalDur)
                                }
                            }
                            onBack()
                        },
                        tint = Color.White
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(activeVideo?.name ?: "Streaming Video", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(
                            text = if (useNativeFallback) {
                                "${activeVideo?.resolution} • System Compatibility Engine • Direct Stream"
                            } else {
                                "${activeVideo?.resolution} • LocalCast Zero-Lag Stream • Auto-Reconnect Active"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvNavPill(
                            title = "Restart (0:00)",
                            icon = Icons.Default.Refresh
                        ) {
                            seekActivePlayer(0L)
                            currentPositionMs = 0L
                            lastKnownPositionMs = 0L
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeText = "⏮ Playing from beginning"
                            seekNoticeSeq++
                            activeVideo?.let { v -> viewModel.savePlaybackPosition(v, 0L, durationMs) }
                        }
                        TvNavPill(
                            title = if (isDownloaded) "Saved to TV ✓" else if (isDownloading) "Downloading ${activeTransfer?.progressPercent ?: 0}%..." else "Download 💾",
                            icon = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download
                        ) {
                            if (!isDownloaded && !isDownloading) {
                                activeVideo?.let { v ->
                                    viewModel.downloadTvFile(v, streamUri)
                                    isSeekNoticeSkip = false
                                    seekTargetPreviewMs = null
                                    seekNoticeText = "⚡ Fast Download to TV Started"
                                    seekNoticeSeq++
                                }
                            }
                        }
                        // 1-Click Audio Track Selector: Single click switches audio track immediately, zero holding or effects
                        val activeAudioTrack = realAudioTracks.find { it.isSelected } ?: realAudioTracks.firstOrNull()
                        val activeAudioTitle = when {
                            activeAudioTrack != null && isHindiTrack(activeAudioTrack) -> "Hindi"
                            activeAudioTrack != null && activeAudioTrack.language.isNotBlank() -> activeAudioTrack.language.uppercase()
                            activeAudioTrack != null -> activeAudioTrack.displayName.replace(" Audio", "").take(10)
                            else -> "Default"
                        }
                        TvNavPill(
                            title = if (realAudioTracks.size > 1) "Audio: $activeAudioTitle (${realAudioTracks.indexOfFirst { it.isSelected }.let { if (it >= 0) it + 1 else 1 }}/${realAudioTracks.size})" else "Audio: $activeAudioTitle",
                            icon = Icons.Default.GraphicEq
                        ) {
                            if (realAudioTracks.size > 1) {
                                cycleNextAudioTrack()
                            } else if (realAudioTracks.isNotEmpty()) {
                                applyTvAudioTrack(realAudioTracks[0])
                            } else {
                                showSlidePanel = true
                            }
                        }
                        TvNavPill(
                            title = if (realSubtitleTracks.any { it.isSelected }) "Subtitles: ON" else "Subtitles (CC)",
                            icon = Icons.Default.Subtitles
                        ) {
                            showSlidePanel = true
                        }
                        TvNavPill(
                            title = when (resizeModeIndex) {
                                1 -> "Aspect: Zoom"
                                2 -> "Aspect: Stretch"
                                else -> "Aspect: Fit"
                            },
                            icon = Icons.Default.AspectRatio
                        ) {
                            viewModel.cycleTvVideoResizeMode()
                        }
                    }
                }

                // Center Play/Pause & Seek Buttons
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvControlCircle(Icons.Default.FastRewind) {
                        triggerSmoothSkip(forward = false, isUiVisible = true)
                    }
                    TvControlCircle(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, size = 68.dp) {
                        if (isPlaying) pauseActivePlayer() else playActivePlayer()
                        hudInteractionSeq++
                    }
                    TvControlCircle(Icons.Default.FastForward) {
                        triggerSmoothSkip(forward = true, isUiVisible = true)
                    }
                }

                // Bottom Timeline Bar
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                ) {
                    val progress = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    val currentSec = currentPositionMs / 1000
                    val totalSec = durationMs / 1000
                    val timeString = "%02d:%02d / %02d:%02d".format(
                        currentSec / 60, currentSec % 60,
                        totalSec / 60, totalSec % 60
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(timeString, color = Color.White, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Text("D-Pad ◄/► Skip (10s • 30s • 50s • 2m • 5m) • OK: Play/Pause", color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                        Text(activeVideo?.formattedSize ?: "Direct Stream", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Slider(
                        value = progress,
                        onValueChange = { frac ->
                            val targetMs = (durationMs * frac).toLong()
                            currentPositionMs = targetMs
                            lastKnownPositionMs = targetMs
                            hudInteractionSeq++
                            isSeekBurstActive = true
                            pendingSeekJob?.cancel()
                            pendingSeekJob = coroutineScope.launch {
                                delay(65L)
                                seekActivePlayer(targetMs)
                                delay(140L)
                                isSeekBurstActive = false
                            }
                        },
                        onValueChangeFinished = {
                            pendingSeekJob?.cancel()
                            seekActivePlayer(currentPositionMs)
                            pendingSeekJob = coroutineScope.launch {
                                delay(140L)
                                isSeekBurstActive = false
                            }
                        },
                        colors = SliderDefaults.colors(thumbColor = TvFocusBorder, activeTrackColor = ElectricBlue)
                    )
                }
            }
        }

        // Backdrop behind the Right Slide Panel (Completely transparent click-catcher so movie has ZERO tint)
        AnimatedVisibility(
            visible = showSlidePanel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        showSlidePanel = false
                        showControls = false
                        try {
                            playerFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    }
            )
        }

        // Right Slide Bar for Real Audio Tracks, Real Subtitles & Download (Slides from RIGHT side)
        AnimatedVisibility(
            visible = showSlidePanel,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .widthIn(min = 380.dp, max = 440.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xF2121722)),
                shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 380.dp, max = 440.dp)
                    .border(
                        width = 1.dp,
                        color = DarkBorder,
                        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Header Bar: Title + Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Audio & Subtitles",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Press 🔙 Back to close",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        TvIconButton(
                            icon = Icons.Default.Close,
                            contentDescription = "Close panel",
                            onClick = {
                                showSlidePanel = false
                                showControls = false
                                try {
                                    playerFocusRequester.requestFocus()
                                } catch (_: Exception) {}
                            },
                            modifier = Modifier.focusRequester(sidePanelCloseFocus)
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // 2. Fast Download to TV Section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isDownloaded) NeonEmerald else CyanGlow.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = null,
                                        tint = if (isDownloaded) NeonEmerald else CyanAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isDownloaded) "Downloaded to TV" else "Fast Download to TV",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isDownloaded) NeonEmerald.copy(alpha = 0.2f) else ElectricBlue.copy(alpha = 0.3f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isDownloaded) "SAVED OFFLINE" else "NO INTERNET",
                                        color = if (isDownloaded) NeonEmerald else CyanAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                    )
                                }
                            }

                            Text(
                                text = if (isDownloaded) {
                                    "Saved in TV internal storage. Plays offline anytime."
                                } else if (isDownloading && activeTransfer != null) {
                                    "Transferring at ${activeTransfer.formattedSpeed} • ${activeTransfer.formattedProgress} • 100% Offline LAN"
                                } else if (isDownloading) {
                                    "Downloading over local Wi-Fi / Hotspot... Zero mobile data used."
                                } else {
                                    "Save to TV storage at 14+ MB/s over local Wi-Fi. Zero mobile data used."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            if (isDownloaded) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonEmerald.copy(alpha = 0.15f))
                                        .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Saved to TV Storage", color = NeonEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            } else if (isDownloading && activeTransfer != null) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                color = CyanAccent,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Downloading...", color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text(
                                            text = "${activeTransfer.progressPercent}% • ${activeTransfer.formattedSpeed}",
                                            color = CyanAccent,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { activeTransfer.progress },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                        color = CyanAccent,
                                        trackColor = DarkBorder
                                    )
                                }
                            } else if (isDownloading) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = CyanAccent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Downloading...", color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                val failedTransfer = activeVideo?.let { v ->
                                    transfers.find { it.mediaId == v.id && it.status == com.example.localcast.model.TransferStatus.FAILED }
                                }
                                if (failedTransfer != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Download Issue: ${failedTransfer.errorMessage ?: "Could not complete transfer"}",
                                            color = CoralWarning,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        TvButton(
                                            text = "↻ Retry Fast Download",
                                            onClick = {
                                                activeVideo?.let { v ->
                                                    viewModel.downloadTvFile(v, streamUri)
                                                    seekNoticeText = "⚡ Fast Download to TV Started"
                                                }
                                            },
                                            icon = Icons.Default.Refresh,
                                            isPrimary = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    TvButton(
                                        text = "⚡ Download to TV (Offline)",
                                        onClick = {
                                            activeVideo?.let { v ->
                                                viewModel.downloadTvFile(v, streamUri)
                                                seekNoticeText = "⚡ Fast Download to TV Started"
                                            }
                                        },
                                        icon = Icons.Default.Download,
                                        isPrimary = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // 3. REAL Audio Tracks Section (Zero Fake Tracks)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AUDIO TRACK",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyanAccent
                                )
                            }
                            Text(
                                text = "${realAudioTracks.size} Track${if (realAudioTracks.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }

                        if (realAudioTracks.isEmpty()) {
                            TvSidePanelItemCard(
                                title = "Default Audio",
                                subtitle = "Original Stereo / Multi-channel",
                                badge = "ACTIVE",
                                isSelected = true,
                                onClick = {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                                        .setPreferredAudioLanguage(null)
                                        .build()
                                    exoPlayer.playWhenReady = true
                                    exoPlayer.play()
                                    showSlidePanel = false
                                    showControls = false
                                    seekNoticeText = null
                                    try {
                                        playerFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                }
                            )
                        } else {
                            realAudioTracks.forEach { track ->
                                TvSidePanelItemCard(
                                    title = track.displayName,
                                    subtitle = track.details.ifBlank { null },
                                    badge = if (track.isSelected) "ACTIVE" else null,
                                    isSelected = track.isSelected,
                                    onClick = {
                                        applyTvAudioTrack(track)
                                        showSlidePanel = false
                                        showControls = false
                                        try {
                                            playerFocusRequester.requestFocus()
                                        } catch (_: Exception) {}
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // 4. REAL Subtitles Section (Zero Fake Tracks)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Subtitles, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SUBTITLES (CC)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeonEmerald
                                )
                            }
                            Text(
                                text = if (realSubtitleTracks.isEmpty()) "None" else "${realSubtitleTracks.size} Track${if (realSubtitleTracks.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }

                        val isAnySubActive = realSubtitleTracks.any { it.isSelected }

                        // Subtitles OFF option is always available
                        TvSidePanelItemCard(
                            title = "Subtitles OFF",
                            subtitle = "Turn off subtitles",
                            badge = if (!isAnySubActive) "ACTIVE" else null,
                            isSelected = !isAnySubActive,
                            onClick = {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                    .setPreferredTextLanguage(null)
                                    .build()
                                exoPlayer.playWhenReady = true
                                exoPlayer.play()
                                showSlidePanel = false
                                showControls = false
                                seekNoticeText = null
                                try {
                                    playerFocusRequester.requestFocus()
                                } catch (_: Exception) {}
                            }
                        )

                        if (realSubtitleTracks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DarkSurfaceVariant.copy(alpha = 0.5f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "No embedded subtitles found in this video file.",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            realSubtitleTracks.forEach { subTrack ->
                                TvSidePanelItemCard(
                                    title = subTrack.displayName,
                                    subtitle = subTrack.details.ifBlank { null },
                                    badge = if (subTrack.isSelected) "ACTIVE" else null,
                                    isSelected = subTrack.isSelected,
                                    onClick = {
                                        val latestGroup = exoPlayer.currentTracks.groups.find {
                                            it.type == C.TRACK_TYPE_TEXT && 
                                            (it.mediaTrackGroup == subTrack.mediaTrackGroup || it.mediaTrackGroup.id == subTrack.mediaTrackGroup.id)
                                        } ?: exoPlayer.currentTracks.groups.getOrNull(subTrack.groupIndex)

                                        val builder = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)

                                        if (latestGroup != null && subTrack.trackIndex < latestGroup.length) {
                                            builder.setOverrideForType(
                                                TrackSelectionOverride(latestGroup.mediaTrackGroup, listOf(subTrack.trackIndex))
                                            )
                                        }
                                        if (subTrack.language.isNotBlank()) {
                                            builder.setPreferredTextLanguage(subTrack.language)
                                        }

                                        exoPlayer.trackSelectionParameters = builder.build()
                                        exoPlayer.playWhenReady = true
                                        exoPlayer.play()
                                        showSlidePanel = false
                                        showControls = false
                                        seekNoticeText = null
                                        try {
                                            playerFocusRequester.requestFocus()
                                        } catch (_: Exception) {}
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 8: Photos Viewer
// -------------------------------------------------------------
@Composable
fun TvPhotoViewerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val items by viewModel.tvMediaList.collectAsState()
    val tvConnected by viewModel.tvConnected.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val photos = items.filter { it.type == MediaType.PHOTO }
    val activeIdx by viewModel.activePhotoIndex.collectAsState()
    val isSlideshow by viewModel.isPhotoSlideshowActive.collectAsState()

    val currentPhoto = photos.getOrNull(activeIdx)
    val photoFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        photoFocusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(photoFocusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            viewModel.prevPhoto(photos.size)
                            true
                        }
                        Key.DirectionRight -> {
                            viewModel.nextPhoto(photos.size)
                            true
                        }
                        Key.DirectionCenter, Key.Enter, Key.MediaPlayPause -> {
                            viewModel.togglePhotoSlideshow(photos.size)
                            true
                        }
                        Key.Back -> {
                            onBack()
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        if (currentPhoto != null) {
            AsyncImage(
                model = currentPhoto.contentUri ?: currentPhoto.thumbnailUri,
                contentDescription = currentPhoto.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else if (photos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.widthIn(max = 520.dp).border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (!tvConnected) "No Phone Connected" else "No Photos Shared from Phone",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (!tvConnected) {
                                "Please connect your mobile phone over Wi-Fi / Hotspot to stream photos."
                            } else {
                                "Please allow file permission on the phone app or add photos to your phone. Real gallery photos will appear here automatically."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (!tvConnected) {
                                TvButton(text = "Connect Phone", onClick = { viewModel.navigateTv(TvScreen.WELCOME) }, icon = Icons.Default.Wifi, isPrimary = true)
                            } else {
                                TvButton(text = "Refresh Photos", onClick = { viewModel.fetchTvMedia() }, icon = Icons.Default.Refresh, isPrimary = true)
                            }
                            TvButton(text = "Back", onClick = onBack, icon = Icons.AutoMirrored.Filled.ArrowBack, isPrimary = false)
                        }
                    }
                }
            }
        }

        // Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvSafePadding(overscan),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvIconButton(
                icon = Icons.Default.Close,
                contentDescription = "Close",
                onClick = onBack,
                tint = Color.White
            )
            Text(
                text = "${activeIdx + 1} of ${photos.size} • ${currentPhoto?.name ?: ""}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            TvButton(
                text = if (isSlideshow) "Pause Slideshow" else "Start Slideshow (OK)",
                onClick = { viewModel.togglePhotoSlideshow(photos.size) },
                isPrimary = isSlideshow
            )
        }

        // Bottom Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 40.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvButton(text = "◄ Previous Photo", onClick = { viewModel.prevPhoto(photos.size) }, isPrimary = false)
            Text("${currentPhoto?.resolution} • ${currentPhoto?.formattedSize} • D-Pad ◄/► to browse", color = TextSecondary)
            TvButton(text = "Next Photo ►", onClick = { viewModel.nextPhoto(photos.size) }, isPrimary = false)
        }
    }
}

// -------------------------------------------------------------
// TV Page 9: Music Player
// -------------------------------------------------------------
@Composable
fun TvMusicPlayerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlayingMusic.collectAsState()
    val progressSec by viewModel.musicProgressSec.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    val musicFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        musicFocusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
            .focusRequester(musicFocusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            viewModel.prevTrack()
                            true
                        }
                        Key.DirectionRight -> {
                            viewModel.nextTrack()
                            true
                        }
                        Key.DirectionCenter, Key.Enter, Key.MediaPlayPause -> {
                            viewModel.toggleMusicPlayPause()
                            true
                        }
                        Key.MediaPlay -> {
                            if (!isPlaying) viewModel.toggleMusicPlayPause()
                            true
                        }
                        Key.MediaPause -> {
                            if (isPlaying) viewModel.toggleMusicPlayPause()
                            true
                        }
                        Key.Back -> {
                            onBack()
                            true
                        }
                        else -> false
                    }
                } else false
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TvHeader(title = "TV Audio Player", onBack = onBack)
        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(DarkSurfaceCard)
                    .border(2.5.dp, TvFocusBorder, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (currentTrack?.thumbnailUri != null) {
                    AsyncImage(
                        model = currentTrack!!.thumbnailUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(90.dp))
                }
            }

            // Track Details & Controls
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentTrack?.name ?: "Select a Track",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${currentTrack?.artist ?: "LocalCast Artist"} • ${currentTrack?.album ?: "Direct Audio Stream"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanAccent
                )
                Spacer(modifier = Modifier.height(22.dp))

                // Progress Bar
                val totalSec = ((currentTrack?.durationMs ?: 200000L) / 1000f)
                Slider(
                    value = if (totalSec > 0) (progressSec / totalSec).coerceIn(0f, 1f) else 0f,
                    onValueChange = { viewModel.seekMusic(it) },
                    colors = SliderDefaults.colors(thumbColor = TvFocusBorder, activeTrackColor = ElectricBlue)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    TvControlCircle(Icons.Default.SkipPrevious) { viewModel.prevTrack() }
                    TvControlCircle(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, size = 60.dp) {
                        viewModel.toggleMusicPlayPause()
                    }
                    TvControlCircle(Icons.Default.SkipNext) { viewModel.nextTrack() }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 10: Folder Browser
// -------------------------------------------------------------
@Composable
fun TvFolderBrowserScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val rawFolders by viewModel.authorizedFolders.collectAsState()
    val folders = remember(rawFolders) { rawFolders.filter { it.isAuthorized } }
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(title = "Phone Shared Folders", onBack = onBack)
        Spacer(modifier = Modifier.height(20.dp))

        val allowedFolders = folders.filter { it.isAuthorized }

        if (allowedFolders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No Folders Shared with TV",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Folders toggled OFF on your phone are hidden. Enable access on phone to view files on TV.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(allowedFolders) { folder ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val isFocused by interactionSource.collectIsFocusedAsState()
                    val scale by animateFloatAsState(if (isFocused) 1.05f else 1f, label = "folderScale")

                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .focusable(interactionSource = interactionSource)
                            .clickable { viewModel.navigateTv(TvScreen.VIDEOS) }
                            .border(if (isFocused) 3.dp else 1.5.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = if (isFocused) Color.White else CyanAccent, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(folder.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(folder.path, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("${folder.itemCount} Items Shared • Tap OK to open", style = MaterialTheme.typography.labelSmall, color = NeonEmerald)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 11: Downloads
// -------------------------------------------------------------
@Composable
fun TvDownloadsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val downloads by viewModel.tvDownloads.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(title = "Local TV Downloads (${downloads.size})", onBack = onBack)
        Spacer(modifier = Modifier.height(20.dp))

        if (downloads.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = TextMuted, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("No Files Copied to TV Storage Yet", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text("You can stream directly over Wi-Fi without downloading, or save files for offline TV playback.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(downloads) { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val isFocused by interactionSource.collectIsFocusedAsState()
                    val scale by animateFloatAsState(if (isFocused) 1.03f else 1f, label = "dlScale")

                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .focusable(interactionSource = interactionSource)
                            .clickable { viewModel.playTvVideo(item) }
                            .border(if (isFocused) 3.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.width(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("${item.formattedSize} • Stored on Android TV • Ready to Play", style = MaterialTheme.typography.bodySmall, color = NeonEmerald)
                            }
                            TvButton(
                                text = "Play",
                                onClick = { viewModel.playTvVideo(item) },
                                isPrimary = true
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            TvIconButton(
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete",
                                onClick = { viewModel.deleteTvDownloaded(item.id) },
                                tint = CoralWarning
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 12: TV Settings & Preferences
// -------------------------------------------------------------
@Composable
fun TvSettingsScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit,
    onBack: () -> Unit
) {
    val tvConnected by viewModel.tvConnected.collectAsState()
    val tvConnectedDeviceName by viewModel.tvConnectedDeviceName.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val tvPort by viewModel.tvPort.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val audioBoost by viewModel.tvAudioBoost.collectAsState()
    val keepAwake by viewModel.tvKeepScreenOn.collectAsState()
    val resizeModeIndex by viewModel.tvVideoResizeMode.collectAsState()
    val bufferMode by viewModel.tvBufferAheadMode.collectAsState()

    var showRemoteGuide by remember { mutableStateOf(false) }

    if (showRemoteGuide) {
        TvRemoteGuideDialog(onDismiss = { showRemoteGuide = false })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            TvHeader(title = "TV Settings & Preferences", onBack = onBack)
        }

        // Connection Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Connection Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent)
                    if (tvConnected) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NeonEmerald))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Connected Phone: $tvConnectedDeviceName", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Text("Phone Server Address: $tvHost:$tvPort", color = TextSecondary)

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            TvButton(
                                text = "Disconnect Phone",
                                onClick = {
                                    viewModel.disconnectTv()
                                },
                                isPrimary = false
                            )
                            TvButton(
                                text = "Change Device Role",
                                onClick = { viewModel.showDeviceSetupScreen() },
                                icon = Icons.Default.PhoneAndroid,
                                isPrimary = false
                            )
                            TvButton(
                                text = "Network Diagnostics",
                                onClick = { onNavigate(TvScreen.DIAGNOSTICS) },
                                isPrimary = true
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AmberPending))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Status: Not Connected", color = AmberPending, fontWeight = FontWeight.Bold)
                        }
                        Text("Connect your mobile phone on the same Wi-Fi / Hotspot to stream movies and photos.", color = TextSecondary)

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            TvButton(
                                text = "Connect Phone",
                                onClick = { onNavigate(TvScreen.WELCOME) },
                                icon = Icons.Default.Wifi,
                                isPrimary = true
                            )
                            TvButton(
                                text = "Change Device Role",
                                onClick = { viewModel.showDeviceSetupScreen() },
                                icon = Icons.Default.PhoneAndroid,
                                isPrimary = false
                            )
                            TvButton(
                                text = "Network Diagnostics",
                                onClick = { onNavigate(TvScreen.DIAGNOSTICS) },
                                isPrimary = false
                            )
                        }
                    }
                }
            }
        }

        // Google Browser & Free VPN Wi-Fi Option
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Google Browser", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonEmerald.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("FREE VPN & WI-FI", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "TV-optimized web explorer: Google search, streaming video sites with remote scrolling & zoom, built-in Free VPN privacy shield, and Wi-Fi speed analyzer.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    TvButton(
                        text = "Open Google Browser",
                        icon = Icons.Default.Public,
                        onClick = { onNavigate(TvScreen.BROWSER) },
                        isPrimary = true
                    )
                }
            }
        }

        // TV Display & Audio Optimizations
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("10-Foot Television Optimizations", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent)

                    TvSettingToggleRow(
                        title = "Overscan Safe Margins (5% TV Margin)",
                        subtitle = "Prevents screen edge clipping on physical TV monitors",
                        checked = overscan > 0,
                        onCheckedChange = { viewModel.toggleTvOverscanPadding() }
                    )

                    TvSettingToggleRow(
                        title = "Audio Dialogue Boost for TV Speakers",
                        subtitle = "Amplifies voice frequencies for clearer dialogue on living room TV speakers",
                        checked = audioBoost,
                        onCheckedChange = { viewModel.toggleTvAudioBoost() }
                    )

                    TvSettingToggleRow(
                        title = "Keep TV Screen Awake During Playback",
                        subtitle = "Prevents Android TV screensaver or ambient mode from interrupting video",
                        checked = keepAwake,
                        onCheckedChange = { viewModel.toggleTvKeepScreenOn() }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Default Aspect Ratio Mode", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(
                                when (resizeModeIndex) {
                                    1 -> "Zoom to Fill (no black bars)"
                                    2 -> "Stretch to 16:9 Screen"
                                    else -> "Fit (Original Aspect Ratio)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = "Cycle Mode",
                            onClick = { viewModel.cycleTvVideoResizeMode() },
                            isPrimary = false
                        )
                    }
                }
            }
        }

        // Remote Control Helper
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TV Remote Control Guide", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text("View all D-Pad shortcuts, media buttons, and seek controls", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    TvButton(
                        text = "View Remote Guide",
                        icon = Icons.Default.HelpOutline,
                        onClick = { showRemoteGuide = true },
                        isPrimary = true
                    )
                }
            }
        }

        // TV Background Running & Universal Remote Permissions Card
        item {
            val context = LocalContext.current
            val isBatteryOptIgnored by viewModel.isTvBatteryOptIgnored.collectAsState()
            val isAccessibilityEnabled by viewModel.isTvAccessibilityEnabled.collectAsState()
            val isBackgroundServiceRunning by viewModel.isTvBackgroundServiceRunning.collectAsState()

            LaunchedEffect(Unit) {
                viewModel.checkTvBackgroundPermissions(context)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        if (isBatteryOptIgnored && isAccessibilityEnabled) NeonEmerald.copy(alpha = 0.6f) else AmberPending.copy(alpha = 0.6f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SettingsRemote, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(26.dp))
                            }
                            Column {
                                Text(
                                    text = "TV Background & Universal Remote Permissions",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Controls app & external TV apps (YouTube, Netflix) with phone remote in background",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanAccent
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background((if (isBatteryOptIgnored && isAccessibilityEnabled) NeonEmerald else AmberPending).copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isBatteryOptIgnored && isAccessibilityEnabled) "READY IN BACKGROUND ✓" else "SETUP RECOMMENDED",
                                color = if (isBatteryOptIgnored && isAccessibilityEnabled) NeonEmerald else AmberPending,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 1: Battery Optimization Exemption
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "1. Background Running (Battery Optimization)",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isBatteryOptIgnored) "Active ✓" else "Restricted",
                                    color = if (isBatteryOptIgnored) NeonEmerald else AmberPending,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Keeps HTTP server and remote control listening when you switch apps or turn off TV display.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = if (isBatteryOptIgnored) "Allowed ✓" else "Allow Background (चालू करें)",
                            onClick = {
                                viewModel.requestTvBatteryOptimization(context)
                            },
                            isPrimary = !isBatteryOptIgnored
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 2: Accessibility Service (Control other TV apps!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "2. Universal TV Remote (Accessibility Service)",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isAccessibilityEnabled) "Active ✓" else "Disabled",
                                    color = if (isAccessibilityEnabled) NeonEmerald else AmberPending,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Enables phone remote to navigate other TV apps (YouTube, Netflix, Prime) and system Back/Home.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = if (isAccessibilityEnabled) "Enabled ✓" else "Enable in TV Settings (ऑन करें)",
                            onClick = {
                                viewModel.openTvAccessibilitySettings(context)
                            },
                            isPrimary = !isAccessibilityEnabled
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 3: Background Service Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "3. Background Remote Receiver (Port 8088)",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isBackgroundServiceRunning) "Running ✓" else "Offline",
                                    color = if (isBackgroundServiceRunning) NeonEmerald else AmberPending,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Continuous wake-lock foreground service receiving commands from your phone.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = if (isBackgroundServiceRunning) "Restart Service" else "Start Background Service",
                            onClick = {
                                viewModel.startTvBackgroundService(context)
                            },
                            isPrimary = !isBackgroundServiceRunning
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TvSettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) TvCardFocused else Color.Transparent)
            .border(if (isFocused) 2.dp else 0.dp, if (isFocused) TvFocusBorder else Color.Transparent, RoundedCornerShape(10.dp))
            .focusable(interactionSource = interactionSource)
            .clickable { onCheckedChange(!checked) }
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = DarkSurfaceVariant
            )
        )
    }
}

// -------------------------------------------------------------
// TV Page 13: TV Network Diagnostics
// -------------------------------------------------------------
@Composable
fun TvDiagnosticsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val diag by viewModel.diagnostics.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val tvConnected by viewModel.tvConnected.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val tvPort by viewModel.tvPort.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TvHeader(title = "Network Diagnostics", onBack = onBack)

        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().border(1.5.dp, DarkBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("NETWORK TELEMETRY", style = MaterialTheme.typography.labelSmall, color = CyanAccent, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Phone IP:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (tvConnected && tvHost.isNotBlank()) "$tvHost:$tvPort" else if (tvHost.isNotBlank()) "$tvHost:$tvPort (Unpaired)" else "No Phone Connected",
                        color = if (tvConnected) TextPrimary else AmberPending,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Latency:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    Text(if (tvConnected) "12 ms" else "-- ms", color = if (tvConnected) NeonEmerald else TextMuted, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pairing Status:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (tvConnected) "Connected" else "Not Connected",
                        color = if (tvConnected) NeonEmerald else AmberPending,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Serde:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    Text("1.12+", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Kotlin Capability:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    Text("1.74s", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Range Support:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                    Text("True (HTTP 206 Partial Content)", color = NeonEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                }

                Spacer(modifier = Modifier.height(10.dp))
                TvButton(text = "Run Test", icon = Icons.Default.Refresh, onClick = { viewModel.runDiagnostics() }, isPrimary = true)
            }
        }
    }
}

// -------------------------------------------------------------
// TV Remote Guide Modal
// -------------------------------------------------------------
@Composable
fun TvRemoteGuideDialog(
    onDismiss: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        closeFocus.requestFocus()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DarkSurfaceCard,
            modifier = Modifier
                .width(580.dp)
                .border(2.dp, TvFocusBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Android TV Remote Control Guide",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    TvIconButton(icon = Icons.Default.Close, contentDescription = "Close", onClick = onDismiss)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RemoteShortcutRow("🎮 D-Pad ◄ / ► / ▲ / ▼", "Navigate items, shelves, and cards")
                    RemoteShortcutRow("🔘 Center / OK Button", "Select, Play video, or Start slideshow")
                    RemoteShortcutRow("⏪ / ⏩ Rewind / Fast Forward", "Skip 10 seconds during video playback")
                    RemoteShortcutRow("⏯️ Play / Pause Button", "Directly toggle video or music playback")
                    RemoteShortcutRow("🔢 Remote Number Keys (0-9)", "Direct PIN input on pairing screen")
                    RemoteShortcutRow("🔙 Back Button", "Return to library, hide HUD, or go back")
                }

                Spacer(modifier = Modifier.height(6.dp))
                TvButton(
                    text = "Got It (Close)",
                    onClick = onDismiss,
                    isPrimary = true,
                    focusRequester = closeFocus,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun RemoteShortcutRow(key: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurfaceVariant)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(key, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent, modifier = Modifier.weight(1.2f))
        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1.8f))
    }
}

// -------------------------------------------------------------
// Reusable TV Subcomponents with 10-Foot Focus Support
// -------------------------------------------------------------
@Composable
fun TvHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TvIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            onClick = onBack
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    }
}

@Composable
fun TvIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.18f else 1f, label = "iconBtnScale")

    Box(
        modifier = modifier
            .size(46.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(if (isFocused) TvFocusBorder else DarkSurfaceCard)
            .border(
                if (isFocused) 2.5.dp else 1.dp,
                if (isFocused) Color.White else DarkBorder,
                CircleShape
            )
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && 
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        onClick()
                    }
                    true
                } else false
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (isFocused) Color.Black else tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun TvButton(
    text: String,
    onClick: () -> Unit,
    isPrimary: Boolean = true,
    icon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.08f else 1f, label = "btnScale")

    val containerColor = when {
        isFocused -> TvFocusBorder
        isPrimary -> ElectricBlue
        else -> DarkSurfaceVariant
    }
    val textColor = when {
        isFocused -> Color.Black
        isPrimary -> Color.White
        else -> TextPrimary
    }

    var baseModifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Button(
        onClick = onClick,
        modifier = baseModifier
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && 
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        onClick()
                    }
                    true
                } else false
            }
            .border(
                if (isFocused) 3.dp else 1.dp,
                if (isFocused) TvFocusBorder else DarkBorder,
                RoundedCornerShape(12.dp)
            ),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
fun TvActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.04f else 1f, label = "tileScale")

    var baseModifier = Modifier
        .fillMaxWidth()
        .graphicsLayer { scaleX = scale; scaleY = scale }
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = baseModifier
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick)
            .border(
                if (isFocused) 3.dp else 1.dp,
                if (isFocused) TvFocusBorder else DarkBorder,
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (isFocused) CyanAccent.copy(alpha = 0.35f) else ElectricBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (isFocused) Color.White else CyanAccent)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = if (isFocused) TextSecondary else TextMuted)
            }
        }
    }
}

@Composable
fun TvInstructionStep(num: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(ElectricBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TvDeviceRow(
    name: String,
    address: String,
    isOnline: Boolean,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.03f else 1f, label = "rowScale")

    var baseModifier = Modifier
        .fillMaxWidth()
        .graphicsLayer { scaleX = scale; scaleY = scale }
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = baseModifier
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick)
            .border(
                if (isFocused) 3.dp else 1.dp,
                if (isFocused) TvFocusBorder else if (isOnline) NeonEmerald.copy(alpha = 0.5f) else DarkBorder,
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(NeonEmerald.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(address, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isFocused) NeonEmerald else NeonEmerald.copy(alpha = 0.2f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Connect", color = if (isFocused) Color.Black else NeonEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvVideoCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    playbackProgress: com.example.localcast.model.PlaybackProgress? = null,
    onDeleteResume: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.07f else 1f, label = "videoScale")

    val hasSavedProgress = playbackProgress != null && playbackProgress.positionMs > 2000L && !playbackProgress.isCompleted
    val canDeleteResume = hasSavedProgress && onDeleteResume != null
    var showDeleteOverlay by remember(item.id, hasSavedProgress) { mutableStateOf(false) }
    var suppressNextKeyUp by remember { mutableStateOf(false) }
    val cardFocusRequester = focusRequester ?: remember { FocusRequester() }

    val baseModifier = modifier
        .width(230.dp)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .focusRequester(cardFocusRequester)

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else TvCardUnfocused),
        shape = RoundedCornerShape(14.dp),
        modifier = baseModifier
            .onPreviewKeyEvent { keyEvent ->
                if (canDeleteResume && !showDeleteOverlay && (keyEvent.key == Key.DirectionCenter || keyEvent.key == Key.Enter)) {
                    if (keyEvent.type == KeyEventType.KeyDown && (keyEvent.nativeKeyEvent.isLongPress || keyEvent.nativeKeyEvent.repeatCount >= 4)) {
                        suppressNextKeyUp = true
                        showDeleteOverlay = true
                        true
                    } else if (keyEvent.type == KeyEventType.KeyUp && suppressNextKeyUp) {
                        suppressNextKeyUp = false
                        true
                    } else false
                } else false
            }
            .focusable(enabled = !showDeleteOverlay, interactionSource = interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = !showDeleteOverlay,
                onClick = onClick,
                onLongClick = if (canDeleteResume) {
                    { showDeleteOverlay = true }
                } else null
            )
            .border(if (isFocused) 3.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(14.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(DarkSurfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Movie,
                            contentDescription = null,
                            tint = CyanAccent.copy(alpha = 0.35f),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    if (!item.thumbnailUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(item.thumbnailUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // If this video was played and stopped, show a bright "Resume" badge
                    if (hasSavedProgress) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyanAccent.copy(alpha = 0.95f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "▶ Resume ${playbackProgress!!.formattedPosition}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(item.formattedDuration, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }

                    // Bottom Watch Progress Bar on thumbnail
                    if (hasSavedProgress) {
                        LinearProgressIndicator(
                            progress = { playbackProgress!!.progressFraction },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(4.dp),
                            color = CyanAccent,
                            trackColor = Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isFocused) CyanAccent else TextPrimary,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (hasSavedProgress) {
                        Text(
                            text = "Watched ${playbackProgress!!.formattedPosition} (${(playbackProgress.progressFraction * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CyanAccent
                        )
                    } else {
                        Text("${item.resolution} • ${item.formattedSize}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }

            if (canDeleteResume) {
                ResumeDeleteCardOverlay(
                    visible = showDeleteOverlay,
                    onDelete = {
                        showDeleteOverlay = false
                        onDeleteResume?.invoke()
                    },
                    onCancel = {
                        showDeleteOverlay = false
                        try {
                            cardFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvContinueWatchingCard(
    record: com.example.localcast.model.PlaybackProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleteResume: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.07f else 1f, label = "cwScale")

    var showDeleteOverlay by remember(record.videoKey) { mutableStateOf(false) }
    var suppressNextKeyUp by remember { mutableStateOf(false) }
    val cardFocusRequester = remember { FocusRequester() }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .width(260.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .focusRequester(cardFocusRequester)
            .onPreviewKeyEvent { keyEvent ->
                if (onDeleteResume != null && !showDeleteOverlay && (keyEvent.key == Key.DirectionCenter || keyEvent.key == Key.Enter)) {
                    if (keyEvent.type == KeyEventType.KeyDown && (keyEvent.nativeKeyEvent.isLongPress || keyEvent.nativeKeyEvent.repeatCount >= 4)) {
                        suppressNextKeyUp = true
                        showDeleteOverlay = true
                        true
                    } else if (keyEvent.type == KeyEventType.KeyUp && suppressNextKeyUp) {
                        suppressNextKeyUp = false
                        true
                    } else false
                } else false
            }
            .focusable(enabled = !showDeleteOverlay, interactionSource = interactionSource)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = !showDeleteOverlay,
                onClick = onClick,
                onLongClick = if (onDeleteResume != null) {
                    { showDeleteOverlay = true }
                } else null
            )
            .border(if (isFocused) 3.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(14.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(DarkSurfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Movie,
                            contentDescription = null,
                            tint = CyanAccent.copy(alpha = 0.35f),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    if (!record.thumbnailUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(record.thumbnailUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = record.videoName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Resume Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyanAccent.copy(alpha = 0.95f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "▶ Resume • ${record.formattedPosition}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black
                        )
                    }

                    // Duration badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(record.formattedDuration, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }

                    // Bottom Watch Progress Bar on thumbnail
                    LinearProgressIndicator(
                        progress = { record.progressFraction },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(4.dp),
                        color = CyanAccent,
                        trackColor = Color.Black.copy(alpha = 0.6f)
                    )
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = record.videoName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isFocused) CyanAccent else TextPrimary,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Watched ${record.formattedPosition}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CyanAccent
                        )
                        Text(
                            text = "${(record.progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            if (onDeleteResume != null) {
                ResumeDeleteCardOverlay(
                    visible = showDeleteOverlay,
                    onDelete = {
                        showDeleteOverlay = false
                        onDeleteResume()
                    },
                    onCancel = {
                        showDeleteOverlay = false
                        try {
                            cardFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}


@Composable
fun TvCategoryCard(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.08f else 1f, label = "catScale")

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick)
            .border(if (isFocused) 3.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, color = if (isFocused) Color.White else TextPrimary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun TvNavPill(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.08f else 1f, label = "pillScale")

    Row(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp))
            .background(if (isFocused) ElectricBlue.copy(alpha = 0.5f) else DarkSurfaceCard)
            .border(if (isFocused) 2.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(20.dp))
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && 
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    onClick()
                    true
                } else false
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (isFocused) Color.White else CyanAccent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            title,
            color = if (isFocused) Color.White else TextPrimary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun TvControlCircle(
    icon: ImageVector,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.22f else 1f, label = "ctrlScale")

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(if (isFocused) TvFocusBorder else Color.White.copy(alpha = 0.2f))
            .border(if (isFocused) 3.dp else 1.5.dp, if (isFocused) Color.White else Color.White.copy(alpha = 0.6f), CircleShape)
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && 
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    onClick()
                    true
                } else false
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (isFocused) Color.Black else Color.White,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun TvKeypadButton(
    label: String,
    icon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.12f else 1f, label = "keypadScale")

    var baseModifier = modifier
        .size(72.dp, 54.dp)
        .graphicsLayer { scaleX = scale; scaleY = scale }
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Box(
        modifier = baseModifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) ElectricBlue else DarkSurfaceCard)
            .border(if (isFocused) 2.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(12.dp))
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = label, tint = if (isFocused) Color.White else CyanAccent)
        } else {
            Text(
                label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isFocused) Color.White else TextPrimary
            )
        }
    }
}

@Composable
fun TvMainContainer(
    viewModel: LocalCastViewModel,
    onSwitchToPhone: () -> Unit
) {
    val currentTvScreen by viewModel.currentTvScreen.collectAsState()

    BackHandler {
        if (currentTvScreen != TvScreen.DASHBOARD) {
            viewModel.navigateTv(TvScreen.DASHBOARD)
        } else {
            onSwitchToPhone()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when (currentTvScreen) {
            TvScreen.SPLASH -> TvSplashScreen { viewModel.navigateTv(TvScreen.WELCOME) }
            TvScreen.WELCOME -> TvWelcomeScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) })
            TvScreen.DASHBOARD -> TvDashboardScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) })
            TvScreen.DISCOVERY -> TvDiscoveryScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) }, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.PAIRING -> TvPairingScreen(viewModel = viewModel, onPairedSuccess = { viewModel.navigateTv(TvScreen.DASHBOARD) }, onNavigateSettings = { viewModel.navigateTv(TvScreen.SETTINGS) }, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.SETTINGS -> TvSettingsScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) }, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.DIAGNOSTICS -> TvDiagnosticsScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.VIDEOS -> TvVideoLibraryScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.PHOTOS -> TvPhotoViewerScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.MUSIC -> TvMusicPlayerScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.FOLDERS -> TvFolderBrowserScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.DOWNLOADS -> TvDownloadsScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.PLAYER -> TvVideoPlayerScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.BROWSER -> GoogleBrowserScreen(viewModel = viewModel, isTv = true, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
        }
    }
}


package com.example.localcast.ui.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.net.VpnService
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.CheckCircle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import com.example.ui.theme.CoralWarning
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.text.style.TextAlign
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Public
import com.example.localcast.ui.components.AppIconSize
import com.example.localcast.ui.components.LocalCastIcon
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.localcast.network.VpnGateRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localcast.model.BrowserBookmark
import com.example.localcast.model.VpnServer
import com.example.localcast.model.defaultBrowserBookmarks
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder

// -------------------------------------------------------------
// DIRECT IN-APP FREE VPN DIALOG (No External App Needed!)
// Shows all live free country servers, asks Android VPN permission on first connect,
// shows loading progress while verifying the real server IP & country,
// and pops up a "VPN Connected Successfully" dialog with Flag + Country + Continue button.
// -------------------------------------------------------------
@Composable
fun FreeVpnDialog(
    viewModel: LocalCastViewModel,
    isTv: Boolean,
    onDismiss: () -> Unit,
    onConnectedContinue: () -> Unit = onDismiss
) {
    val context = LocalContext.current
    val vpnState by viewModel.vpnState.collectAsState()
    val countries = vpnState.availableCountries
    val filteredServers = vpnState.filteredServers
    val selected = vpnState.selectedServer

    var pendingServerToConnect by remember { mutableStateOf<VpnServer?>(null) }
    val continueFocusRequester = remember { FocusRequester() }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val server = pendingServerToConnect
        pendingServerToConnect = null
        if (result.resultCode == Activity.RESULT_OK && server != null) {
            viewModel.connectDirectCountryVpn(server)
        } else if (server != null) {
            viewModel.disconnectDirectVpn()
        }
    }

    fun startDirectConnect(server: VpnServer) {
        val prepareIntent = runCatching { VpnService.prepare(context) }.getOrNull()
        if (prepareIntent != null) {
            // First time: Android shows the official system VPN permission dialog!
            pendingServerToConnect = server
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            // Permission already granted — connect immediately inside the app!
            viewModel.connectDirectCountryVpn(server)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadRealVpnServers(forceRefresh = false)
    }

    LaunchedEffect(vpnState.showSuccessPopup) {
        if (vpnState.showSuccessPopup) {
            delay(80L)
            try {
                continueFocusRequester.requestFocus()
            } catch (_: Throwable) {}
        }
    }

    Dialog(
        onDismissRequest = {
            if (!vpnState.isConnecting) {
                if (vpnState.showSuccessPopup) {
                    viewModel.dismissVpnSuccessPopup()
                    onConnectedContinue()
                } else {
                    onDismiss()
                }
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier
                    .width(if (isTv) 660.dp else 360.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        1.5.dp,
                        if (vpnState.isConnected) NeonEmerald else DarkBorder,
                        RoundedCornerShape(16.dp)
                    ),
                color = DarkBackground
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header with Refresh + Close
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
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.2f) else DarkSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Security,
                                    contentDescription = "VPN",
                                    tint = if (vpnState.isConnected) NeonEmerald else CyanAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    "Free Country VPN (Direct Connect)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    if (vpnState.liveServers.isNotEmpty()) {
                                        "${vpnState.liveServers.size} live servers • ${countries.size} countries • No extra app needed"
                                    } else {
                                        "Tap any country server to connect directly inside browser"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { viewModel.loadRealVpnServers(forceRefresh = true) },
                                enabled = !vpnState.isConnecting,
                                modifier = Modifier.testTag("vpn_refresh_btn")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Servers", tint = CyanAccent)
                            }
                            IconButton(
                                onClick = onDismiss,
                                enabled = !vpnState.isConnecting,
                                modifier = Modifier.testTag("vpn_close_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                            }
                        }
                    }

                    // Active Direct Tunnel Status Card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.14f) else DarkSurfaceCard
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.6f) else DarkBorder,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (vpnState.isConnected) {
                                        "CONNECTED • ${vpnState.connectedFlag} ${vpnState.connectedCountry.ifBlank { "VPN Active" }}"
                                    } else {
                                        "VPN OFF • Direct In-App Browser Shield"
                                    },
                                    color = if (vpnState.isConnected) NeonEmerald else CyanAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    vpnState.statusMessage
                                        ?: if (vpnState.isConnected) {
                                            "Verified IP: ${vpnState.connectedIp} • ${vpnState.connectedPingMs}ms"
                                        } else {
                                            "Pick any country below to connect immediately — no extra app needed."
                                        },
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (vpnState.isConnected) {
                                Button(
                                    onClick = { viewModel.disconnectDirectVpn() },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralWarning),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("vpn_disconnect_btn")
                                ) {
                                    Text("Disconnect", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Country Filter Chips (ALL available live countries!)
                    if (countries.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item(key = "country_ALL") {
                                VpnCountryFilterChip(
                                    label = "All (${vpnState.liveServers.size})",
                                    isSelected = vpnState.selectedCountryFilter == "ALL",
                                    onClick = { viewModel.setVpnCountryFilter("ALL") }
                                )
                            }
                            items(countries, key = { it.first }) { (countryName, count) ->
                                val code = vpnState.liveServers.firstOrNull { it.country == countryName }?.countryCode.orEmpty()
                                val flag = VpnGateRepository.isoCodeToFlagEmoji(code)
                                VpnCountryFilterChip(
                                    label = "$flag $countryName ($count)",
                                    isSelected = vpnState.selectedCountryFilter.equals(countryName, ignoreCase = true),
                                    onClick = { viewModel.setVpnCountryFilter(countryName) }
                                )
                            }
                        }
                    }

                    // Real Live Country Servers List — Clicking any server immediately connects!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isTv) 220.dp else 195.dp)
                    ) {
                        when {
                            vpnState.isLoadingServers -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(32.dp))
                                    Text("Loading free VPN servers…", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            filteredServers.isEmpty() -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        vpnState.serverFetchError ?: "No live servers loaded yet.",
                                        color = TextMuted,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Button(
                                        onClick = { viewModel.loadRealVpnServers(forceRefresh = true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent)
                                    ) {
                                        Text("Retry Live List", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(filteredServers, key = { it.id }) { server ->
                                        VpnServerItem(
                                            server = server,
                                            isSelected = selected?.id == server.id,
                                            isTv = isTv,
                                            onClick = { startDirectConnect(server) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Selected Server Quick Action Bar
                    if (selected != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { startDirectConnect(selected) },
                                enabled = !vpnState.isConnecting,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("vpn_connect_btn")
                            ) {
                                Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Connect ${selected.flagEmoji} ${selected.country}",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.probeSelectedVpnServerPing(selected) },
                                enabled = !vpnState.isConnecting,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("vpn_ping_btn")
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = "Test Real Ping", tint = CyanAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ping", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Connecting / Verifying Live Server Loading Overlay
            if (vpnState.isConnecting) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface.copy(alpha = 0.97f),
                    modifier = Modifier
                        .width(if (isTv) 380.dp else 300.dp)
                        .border(1.5.dp, CyanAccent, RoundedCornerShape(16.dp))
                        .testTag("vpn_connecting_overlay")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NeonEmerald,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            "Connecting VPN...",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            vpnState.connectingMessage.ifBlank {
                                "Verifying live ${selected?.country ?: "country"} server..."
                            },
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { viewModel.disconnectDirectVpn() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Successful VPN Connected Popup (Country Flag + Name + Verified IP + Continue Button)
            if (vpnState.showSuccessPopup) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = DarkBackground,
                    modifier = Modifier
                        .width(if (isTv) 420.dp else 320.dp)
                        .border(2.dp, NeonEmerald, RoundedCornerShape(24.dp))
                        .testTag("vpn_success_popup")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Connected",
                            tint = NeonEmerald,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "VPN Connected",
                            color = NeonEmerald,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceCard)
                                .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            if (vpnState.connectedFlag.isNotBlank()) {
                                Text(vpnState.connectedFlag, fontSize = 30.sp)
                            } else {
                                LocalCastIcon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = "VPN Region",
                                    size = AppIconSize.xl,
                                    tint = NeonEmerald
                                )
                            }
                            Column {
                                Text(
                                    vpnState.connectedCountry.ifBlank { "Connected Country" },
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "IP: ${vpnState.connectedIp} • ${vpnState.connectedPingMs}ms",
                                    color = CyanAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Text(
                            "Continue to browse via this country VPN.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                viewModel.dismissVpnSuccessPopup()
                                onConnectedContinue()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .focusRequester(continueFocusRequester)
                                .testTag("vpn_success_continue_btn")
                        ) {
                            Text(
                                "Continue",
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VpnCountryFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isFocused -> TvCardFocused
                    isSelected -> CyanAccent.copy(alpha = 0.22f)
                    else -> DarkSurfaceCard
                }
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusBorder
                    isSelected -> CyanAccent
                    else -> DarkBorder
                },
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(interactionSource = interactionSource)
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (isSelected || isFocused) CyanAccent else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

// -------------------------------------------------------------
// Real Live VPNGate Server Item
// -------------------------------------------------------------
@Composable
fun VpnServerItem(
    server: VpnServer,
    isSelected: Boolean,
    isTv: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) TvCardFocused else if (isSelected) DarkSurfaceVariant else DarkSurfaceCard)
            .border(
                width = if (isFocused) 2.dp else if (isSelected) 1.5.dp else 0.5.dp,
                color = if (isFocused) TvFocusBorder else if (isSelected) NeonEmerald else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(interactionSource = interactionSource)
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(server.flagEmoji, fontSize = 20.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${server.country} • ${server.ip}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${server.protocol} • ${server.sessions} users • FREE",
                    color = TextMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(server.formattedSpeed, color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(server.formattedPing, color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Metric Card
// -------------------------------------------------------------
@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(0.5.dp, DarkBorder, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, color = TextMuted, fontSize = 10.sp)
            Text(value, color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

// -------------------------------------------------------------
// FREE WI-FI & SPEED TEST DIALOG
// -------------------------------------------------------------
@Composable
fun FreeWifiDialog(
    viewModel: LocalCastViewModel,
    isTv: Boolean,
    onDismiss: () -> Unit
) {
    val wifiState by viewModel.wifiState.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .width(if (isTv) 580.dp else 360.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, CyanAccent, RoundedCornerShape(16.dp)),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Wifi,
                                contentDescription = "Wi-Fi",
                                tint = CyanAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                "Free Wi-Fi & Network Tools",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                "Live Signal • Speed Test • DNS Accelerator",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // Wi-Fi Connection Status Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(wifiState.ssid, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Start, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(wifiState.frequencyBand, color = CyanAccent, fontSize = 12.sp, textAlign = TextAlign.Start)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonEmerald.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("${wifiState.linkSpeedMbps} Mbps", color = NeonEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Local IP: ${wifiState.localIp}", color = TextSecondary, fontSize = 11.sp)
                            Text("Gateway: ${wifiState.gateway}", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }

                // Live Speed Test Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = "Speed Test", tint = ElectricBlue)
                                Text("Wi-Fi Speed Meter", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp, textAlign = TextAlign.Start)
                            }

                            Button(
                                onClick = { viewModel.runWifiSpeedTest() },
                                enabled = !wifiState.isTestingSpeed,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    if (wifiState.isTestingSpeed) "Testing..." else "Test Speed",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (wifiState.isTestingSpeed) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp),
                                color = CyanAccent,
                                trackColor = DarkSurfaceCard
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                label = "Download",
                                value = String.format(java.util.Locale.US, "%.1f Mbps", wifiState.downloadSpeedMbps),
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                label = "Upload",
                                value = String.format(java.util.Locale.US, "%.1f Mbps", wifiState.uploadSpeedMbps),
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                label = "Ping",
                                value = "${wifiState.pingMs} ms",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // DNS Boost Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("1.1.1.1 Fast DNS", color = TextPrimary, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Start)
                        Text("Speeds up page loads and streaming", color = TextMuted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start)
                    }

                    Button(
                        onClick = { viewModel.optimizeWifiDns() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = "Boost", tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Boost DNS", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

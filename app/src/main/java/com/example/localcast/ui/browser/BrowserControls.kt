package com.example.localcast.ui.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.InputDevice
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
import androidx.activity.compose.BackHandler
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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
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
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.localcast.ui.components.AppIconSize
import com.example.localcast.ui.components.LocalCastIcon
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder

// -------------------------------------------------------------
// Interactive Bar Button with TV Remote Support
// -------------------------------------------------------------
@Composable
fun BrowserBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isTv: Boolean = false,
    isHovered: Boolean = false,
    tint: Color = TextPrimary,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isFocused || isHovered

    val size = if (isTv) 44.dp else 36.dp
    val iconSize = if (isTv) 22.dp else 18.dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    !enabled -> DarkSurface.copy(alpha = 0.45f)
                    isActive -> TvCardFocused
                    else -> DarkSurfaceVariant.copy(alpha = 0.85f)
                }
            )
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = when {
                    !enabled -> BorderSubtle
                    isActive -> TvFocusBorder
                    else -> BorderStrong.copy(alpha = 0.7f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(enabled = enabled, interactionSource = interactionSource)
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
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) (if (isActive) CyanAccent else tint) else TextDisabled,
            modifier = Modifier.size(iconSize)
        )
    }
}

// -------------------------------------------------------------
// FREE VPN Header Badge
// -------------------------------------------------------------
@Composable
fun BrowserVpnBadge(
    vpnState: com.example.localcast.model.VpnState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTv: Boolean,
    isHovered: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isFocused || isHovered

    val badgeColor = when {
        vpnState.isConnecting -> AmberPending
        vpnState.isConnected -> NeonEmerald
        else -> TextMuted
    }

    Row(
        modifier = modifier
            .height(if (isTv) 44.dp else 36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else badgeColor.copy(alpha = 0.5f),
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
            .padding(horizontal = 12.dp)
            .testTag("browser_vpn_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.Default.Security,
            contentDescription = "VPN Shield",
            tint = if (isActive) CyanAccent else badgeColor,
            modifier = Modifier.size(if (isTv) 20.dp else 16.dp)
        )
        Text(
            when {
                vpnState.isConnecting -> "Connecting..."
                vpnState.isConnected -> {
                    val flag = vpnState.connectedFlag.ifBlank { vpnState.selectedServer?.flagEmoji ?: "🛡️" }
                    val code = vpnState.connectedCountryCode.ifBlank { vpnState.selectedServer?.countryCode.orEmpty() }
                    if (code.isNotBlank()) "VPN $flag $code" else "VPN $flag ON"
                }
                vpnState.isLoadingServers -> "VPN ..."
                else -> "VPN OFF"
            },
            color = if (vpnState.isConnected) NeonEmerald else if (vpnState.isConnecting) AmberPending else TextSecondary,
            fontSize = if (isTv) 12.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// -------------------------------------------------------------
// Brave-Style Ad Blocker ON/OFF Header Badge (beside Home button)
// -------------------------------------------------------------
@Composable
fun BrowserAdBlockerBadge(
    isEnabled: Boolean,
    blockedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTv: Boolean,
    isHovered: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isFocused || isHovered

    val accentColor = if (isEnabled) NeonEmerald else CoralWarning
    val labelText = when {
        isTv && isEnabled && blockedCount > 0 -> "AdBlock $blockedCount"
        isTv && isEnabled -> "AdBlock ON"
        isTv -> "AdBlock OFF"
        isEnabled && blockedCount > 0 -> "$blockedCount"
        isEnabled -> "ON"
        else -> "OFF"
    }

    Row(
        modifier = modifier
            .height(if (isTv) 44.dp else 36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isActive -> TvCardFocused
                    isEnabled -> NeonEmerald.copy(alpha = 0.14f)
                    else -> DarkSurfaceVariant.copy(alpha = 0.9f)
                }
            )
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else accentColor.copy(alpha = if (isEnabled) 0.75f else 0.45f),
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
            .padding(horizontal = if (isTv) 10.dp else 8.dp)
            .testTag("browser_adblock_btn"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            Icons.Default.Security,
            contentDescription = if (isEnabled) "Ad Blocker ON (click to turn OFF)" else "Ad Blocker OFF (click to turn ON)",
            tint = if (isActive) CyanAccent else accentColor,
            modifier = Modifier.size(if (isTv) 18.dp else 15.dp)
        )
        Text(
            text = labelText,
            color = if (isActive) Color.White else if (isEnabled) NeonEmerald else TextSecondary,
            fontSize = if (isTv) 12.sp else 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// -------------------------------------------------------------
// FREE WI-FI Header Badge
// -------------------------------------------------------------
@Composable
fun BrowserWifiBadge(
    wifiState: com.example.localcast.model.WifiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTv: Boolean,
    isHovered: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isFocused || isHovered

    Row(
        modifier = modifier
            .height(if (isTv) 44.dp else 36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else CyanAccent.copy(alpha = 0.4f),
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
            .padding(horizontal = 12.dp)
            .testTag("browser_wifi_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.Default.Wifi,
            contentDescription = "Wi-Fi Status",
            tint = if (isActive) CyanGlow else CyanAccent,
            modifier = Modifier.size(if (isTv) 20.dp else 16.dp)
        )
        Text(
            "${wifiState.linkSpeedMbps}M",
            color = CyanAccent,
            fontSize = if (isTv) 12.sp else 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// -------------------------------------------------------------
// Bookmark Chip
// -------------------------------------------------------------
@Composable
fun BookmarkChip(
    bookmark: BrowserBookmark,
    isTv: Boolean,
    modifier: Modifier = Modifier,
    isHovered: Boolean = false,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isFocused || isHovered

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceCard)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else DarkBorder,
                shape = RoundedCornerShape(8.dp)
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
            .padding(horizontal = 12.dp, vertical = if (isTv) 6.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isActive) CyanAccent else ElectricBlue)
        )
        Text(
            bookmark.title,
            color = if (isActive) Color.White else TextPrimary,
            fontSize = if (isTv) 12.sp else 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
        )
        if (bookmark.badge.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(CyanAccent.copy(alpha = 0.2f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    bookmark.badge,
                    color = CyanAccent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Fullscreen Bottom "Show Panel" Bar (mouse-clickable + D-Pad/touch friendly)
// Clicking "Show Panel" hides the mouse pointer & opens the top panel for Left/Right D-Pad navigation.
// -------------------------------------------------------------
@Composable
fun TvFullscreenBottomPanelBar(
    isTv: Boolean,
    hoveredTargetId: String?,
    hoverTargets: MutableMap<String, BrowserHoverTarget>,
    isVideoExpanded: Boolean = false,
    hasCapturedStream: Boolean = false,
    onHideBar: () -> Unit = {},
    onToggleVideoFullscreen: () -> Unit = {},
    onShowPanel: () -> Unit,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit,
    onHome: () -> Unit
) {
    DisposableEffect(Unit) {
        onDispose {
            hoverTargets.remove("fs_btn_hide_bar")
            hoverTargets.remove("fs_btn_show_panel")
            hoverTargets.remove("fs_btn_video_fs")
            hoverTargets.remove("fs_btn_scroll_up")
            hoverTargets.remove("fs_btn_scroll_down")
            hoverTargets.remove("fs_btn_home")
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.border(1.5.dp, TvFocusBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hide Bar button (left of Show Panel) — collapses bar into dimmed top-left TV app icon
            val isHideHovered = hoveredTargetId == "fs_btn_hide_bar"
            val hideInteraction = remember { MutableInteractionSource() }
            val isHideFocused by hideInteraction.collectIsFocusedAsState()
            val hideActive = isHideHovered || isHideFocused

            Row(
                modifier = Modifier
                    .height(if (isTv) 40.dp else 36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hideActive) CyanAccent else DarkSurfaceVariant.copy(alpha = 0.92f))
                    .border(
                        width = if (hideActive) 2.dp else 1.dp,
                        color = if (hideActive) Color.White else DarkBorder.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .trackHover("fs_btn_hide_bar", hoverTargets, onHideBar)
                    .focusable(interactionSource = hideInteraction)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                        ) {
                            onHideBar()
                            true
                        } else {
                            false
                        }
                    }
                    .clickable(onClick = onHideBar)
                    .padding(horizontal = 12.dp)
                    .testTag("browser_hide_bar_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.VisibilityOff,
                    contentDescription = "Hide Bar",
                    tint = if (hideActive) Color.Black else TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "Hide Bar",
                    color = if (hideActive) Color.Black else TextPrimary,
                    fontSize = if (isTv) 12.sp else 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            val isPanelHovered = hoveredTargetId == "fs_btn_show_panel"
            val panelInteraction = remember { MutableInteractionSource() }
            val isPanelFocused by panelInteraction.collectIsFocusedAsState()
            val panelActive = isPanelHovered || isPanelFocused

            Row(
                modifier = Modifier
                    .height(if (isTv) 40.dp else 36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (panelActive) CyanAccent else ElectricBlue.copy(alpha = 0.85f))
                    .border(
                        width = if (panelActive) 2.dp else 1.dp,
                        color = if (panelActive) Color.White else CyanAccent.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .trackHover("fs_btn_show_panel", hoverTargets, onShowPanel)
                    .focusable(interactionSource = panelInteraction)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                        ) {
                            onShowPanel()
                            true
                        } else {
                            false
                        }
                    }
                    .clickable(onClick = onShowPanel)
                    .padding(horizontal = 12.dp)
                    .testTag("browser_show_panel_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = "Show Panel",
                    tint = if (panelActive) Color.Black else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    "Show Panel",
                    color = if (panelActive) Color.Black else Color.White,
                    fontSize = if (isTv) 13.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            // Prominent TV Bro-style TV Player / Full Video button
            val isVideoFsHovered = hoveredTargetId == "fs_btn_video_fs"
            val videoFsInteraction = remember { MutableInteractionSource() }
            val isVideoFsFocused by videoFsInteraction.collectIsFocusedAsState()
            val videoFsActive = isVideoFsHovered || isVideoFsFocused
            val videoFsBg = when {
                videoFsActive -> CyanAccent
                isVideoExpanded -> AmberPending
                hasCapturedStream -> NeonEmerald
                else -> DarkSurfaceCard
            }
            val videoFsFg = if (videoFsActive || isVideoExpanded || hasCapturedStream) Color.Black else NeonEmerald
            Row(
                modifier = Modifier
                    .height(if (isTv) 40.dp else 36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(videoFsBg)
                    .border(
                        width = if (videoFsActive) 2.dp else 1.dp,
                        color = if (videoFsActive) Color.White else if (isVideoExpanded) AmberPending else NeonEmerald.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .trackHover("fs_btn_video_fs", hoverTargets, onToggleVideoFullscreen)
                    .focusable(interactionSource = videoFsInteraction)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                        ) {
                            onToggleVideoFullscreen()
                            true
                        } else {
                            false
                        }
                    }
                    .clickable(onClick = onToggleVideoFullscreen)
                    .padding(horizontal = 12.dp)
                    .testTag("fs_video_fullscreen_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    if (isVideoExpanded) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = if (isVideoExpanded) "Exit Video Fullscreen" else if (hasCapturedStream) "Play in Fullscreen TV Player" else "Expand Video Fullscreen",
                    tint = videoFsFg,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when {
                        isVideoExpanded -> "Exit FS"
                        hasCapturedStream -> "TV Player"
                        else -> "Full Video"
                    },
                    color = videoFsFg,
                    fontSize = if (isTv) 12.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            BrowserBarIconButton(
                icon = Icons.Default.KeyboardArrowUp,
                contentDescription = "Scroll Up",
                onClick = onScrollUp,
                modifier = Modifier.trackHover("fs_btn_scroll_up", hoverTargets, onScrollUp),
                isTv = false,
                isHovered = hoveredTargetId == "fs_btn_scroll_up",
                testTag = "fs_scroll_up_btn"
            )
            BrowserBarIconButton(
                icon = Icons.Default.KeyboardArrowDown,
                contentDescription = "Scroll Down",
                onClick = onScrollDown,
                modifier = Modifier.trackHover("fs_btn_scroll_down", hoverTargets, onScrollDown),
                isTv = false,
                isHovered = hoveredTargetId == "fs_btn_scroll_down",
                testTag = "fs_scroll_down_btn"
            )
            BrowserBarIconButton(
                icon = Icons.Default.Home,
                contentDescription = "Google Home",
                onClick = onHome,
                modifier = Modifier.trackHover("fs_btn_home", hoverTargets, onHome),
                isTv = false,
                isHovered = hoveredTargetId == "fs_btn_home",
                tint = CyanAccent,
                testTag = "fs_home_btn"
            )
        }
    }
}

// -------------------------------------------------------------
// Minimized Top-Left Floating TV App Icon (dimmed until hovered/focused)
// Clicking restores TvFullscreenBottomPanelBar so video subtitles stay completely clear.
// -------------------------------------------------------------
@Composable
fun TvMinimizedBarIcon(
    isTv: Boolean,
    hoveredTargetId: String?,
    hoverTargets: MutableMap<String, BrowserHoverTarget>,
    onRestoreBar: () -> Unit
) {
    DisposableEffect(Unit) {
        onDispose {
            hoverTargets.remove("fs_btn_restore_bar")
        }
    }

    val isHovered = hoveredTargetId == "fs_btn_restore_bar"
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isHovered || isFocused

    val iconAlpha by animateFloatAsState(
        targetValue = if (isActive) 0.96f else 0.44f,
        animationSpec = tween(durationMillis = 180),
        label = "minimized_bar_icon_alpha"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isActive) 1.08f else 1.0f,
        animationSpec = tween(durationMillis = 180),
        label = "minimized_bar_icon_scale"
    )

    val visualSize = if (isTv) 42.dp else 38.dp
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .size(48.dp)
            .trackHover("fs_btn_restore_bar", hoverTargets, onRestoreBar)
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onRestoreBar()
                    true
                } else {
                    false
                }
            }
            .clickable(onClick = onRestoreBar)
            .testTag("browser_restore_bar_icon"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .graphicsLayer {
                    alpha = iconAlpha
                    scaleX = iconScale
                    scaleY = iconScale
                }
                .clip(shape)
                .background(DarkSurface)
                .border(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) CyanAccent else Color.White.copy(alpha = 0.28f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_localcast_1794569933578),
                contentDescription = "Show browser bar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// -------------------------------------------------------------
// Dispatch simulated trusted touch click event to WebView
// Uses SOURCE_TOUCHSCREEN + TOOL_TYPE_FINGER so Chromium accepts
// user-activation APIs like requestFullscreen() and video play().
// -------------------------------------------------------------
fun dispatchMouseClick(view: View?, x: Float, y: Float) {
    if (view == null) return
    val clampedX = x.coerceIn(0f, (view.width - 1).coerceAtLeast(0).toFloat())
    val clampedY = y.coerceIn(0f, (view.height - 1).coerceAtLeast(0).toFloat())
    val downTime = SystemClock.uptimeMillis()

    val props = arrayOf(
        MotionEvent.PointerProperties().apply {
            id = 0
            toolType = MotionEvent.TOOL_TYPE_FINGER
        }
    )
    val coords = arrayOf(
        MotionEvent.PointerCoords().apply {
            this.x = clampedX
            this.y = clampedY
            pressure = 1f
            size = 1f
        }
    )

    val downEvent = MotionEvent.obtain(
        downTime,
        downTime,
        MotionEvent.ACTION_DOWN,
        1,
        props,
        coords,
        0,
        0,
        1f,
        1f,
        0,
        0,
        InputDevice.SOURCE_TOUCHSCREEN,
        0
    )
    view.dispatchTouchEvent(downEvent)
    downEvent.recycle()

    view.postDelayed({
        val upTime = SystemClock.uptimeMillis()
        val upEvent = MotionEvent.obtain(
            downTime,
            upTime,
            MotionEvent.ACTION_UP,
            1,
            props,
            coords,
            0,
            0,
            1f,
            1f,
            0,
            0,
            InputDevice.SOURCE_TOUCHSCREEN,
            0
        )
        view.dispatchTouchEvent(upEvent)
        upEvent.recycle()
    }, 20L)
}

// -------------------------------------------------------------
// TV Mouse Cursor Overlay (Iconic PC Arrow Pointer)
// -------------------------------------------------------------
@Composable
fun TvMouseCursorOverlay(
    cursorXProvider: () -> Float,
    cursorYProvider: () -> Float,
    isClicking: Boolean,
    modifier: Modifier = Modifier
) {
    val arrowPath = remember { Path() }
    val shadowPath = remember { Path() }
    val lastPathWidth = remember { FloatArray(1) { -1f } }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Visual click ripple circle at hotspot (GPU-translated, zero relayout)
        if (isClicking) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = cursorXProvider() - 22.dp.toPx()
                        translationY = cursorYProvider() - 22.dp.toPx()
                    }
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CyanAccent.copy(alpha = 0.4f))
                    .border(2.dp, CyanGlow, CircleShape)
            )
        }

        // PC-style Mouse Pointer Arrow Canvas (GPU-translated with cached Path geometry)
        Canvas(
            modifier = Modifier
                .graphicsLayer {
                    translationX = cursorXProvider()
                    translationY = cursorYProvider()
                }
                .size(34.dp)
        ) {
            val scale = size.width / 32f
            if (lastPathWidth[0] != size.width) {
                lastPathWidth[0] = size.width
                arrowPath.reset()
                arrowPath.moveTo(0f * scale, 0f * scale)
                arrowPath.lineTo(0f * scale, 25f * scale)
                arrowPath.lineTo(6.5f * scale, 19f * scale)
                arrowPath.lineTo(11f * scale, 29f * scale)
                arrowPath.lineTo(15.5f * scale, 27f * scale)
                arrowPath.lineTo(11f * scale, 17f * scale)
                arrowPath.lineTo(19f * scale, 17f * scale)
                arrowPath.close()

                shadowPath.reset()
                shadowPath.moveTo(1.5f * scale, 1.5f * scale)
                shadowPath.lineTo(1.5f * scale, 26.5f * scale)
                shadowPath.lineTo(8f * scale, 20.5f * scale)
                shadowPath.lineTo(12.5f * scale, 30.5f * scale)
                shadowPath.lineTo(17f * scale, 28.5f * scale)
                shadowPath.lineTo(12.5f * scale, 18.5f * scale)
                shadowPath.lineTo(20.5f * scale, 18.5f * scale)
                shadowPath.close()
            }

            // Drop shadow for visibility on light websites
            drawPath(
                path = shadowPath,
                color = Color.Black.copy(alpha = 0.6f),
                style = Fill
            )

            // Outer dark bold border
            drawPath(
                path = arrowPath,
                color = Color.Black,
                style = Stroke(
                    width = 4.5f * scale,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Cyan accent outline for high TV visibility
            drawPath(
                path = arrowPath,
                color = TvFocusBorder,
                style = Stroke(
                    width = 2.5f * scale,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Crisp white inner fill
            drawPath(
                path = arrowPath,
                color = Color.White,
                style = Fill
            )

            // Small red/cyan hotspot at click tip
            drawCircle(
                color = CoralWarning,
                radius = 2.5f * scale,
                center = Offset(2f * scale, 2f * scale)
            )
        }
    }
}

// -------------------------------------------------------------
// Header Badge for TV Mouse Pointer
// -------------------------------------------------------------
@Composable
fun BrowserMousePointerBadge(
    isMousePointerMode: Boolean,
    cursorSpeedMultiplier: Float,
    onToggle: () -> Unit,
    onCycleSpeed: () -> Unit,
    modifier: Modifier = Modifier,
    isTv: Boolean,
    isHovered: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isActive = isFocused || isHovered

    Row(
        modifier = modifier
            .height(if (isTv) 44.dp else 36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else if (isMousePointerMode) CyanAccent.copy(alpha = 0.6f) else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                ) {
                    onToggle()
                    true
                } else {
                    false
                }
            }
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LocalCastIcon(
            imageVector = Icons.Default.Mouse,
            contentDescription = null,
            size = if (isTv) AppIconSize.sm else AppIconSize.xs,
            tint = if (isMousePointerMode) CyanAccent else TextSecondary
        )
        Text(
            if (isMousePointerMode) "MOUSE ARROW: ON" else "MOUSE: OFF",
            color = if (isMousePointerMode) CyanAccent else TextSecondary,
            fontSize = if (isTv) 12.sp else 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// -------------------------------------------------------------
// TV Pointer Helper Bar at Bottom
// -------------------------------------------------------------
@Composable
fun TvPointerHelperBar(
    cursorSpeed: String,
    onCycleSpeed: () -> Unit,
    onCenterCursor: () -> Unit,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .border(1.5.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("↖", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "Remote D-Pad: Smooth Arrow • OK: Click Link & Top Buttons (VPN, Back, etc.)",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                    .clickable(onClick = onCycleSpeed)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "Speed: $cursorSpeed",
                    color = CyanAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                    .clickable(onClick = onCenterCursor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "Center Arrow",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                    .clickable(onClick = onScrollUp)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "▲ Scroll Up",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                    .clickable(onClick = onScrollDown)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "▼ Scroll Down",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

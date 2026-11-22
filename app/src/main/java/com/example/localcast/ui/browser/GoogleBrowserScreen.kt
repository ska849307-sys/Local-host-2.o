package com.example.localcast.ui.browser

import android.annotation.SuppressLint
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
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import com.example.localcast.model.defaultVpnServers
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
// Custom TV Pointer WebView to intercept TV remote DPAD keys
// before Chromium internal spatial navigation can jump to links
// -------------------------------------------------------------
class TvPointerWebView(context: android.content.Context) : WebView(context) {
    var isMouseMode: Boolean = true
    var onDpadKey: ((keyCode: Int, event: KeyEvent) -> Boolean)? = null

    init {
        // Full GPU hardware acceleration for silky-smooth 60fps web browsing and scrolling
        try {
            setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
        } catch (_: Throwable) {}
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (isMouseMode && onDpadKey != null) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    val handled = onDpadKey?.invoke(event.keyCode, event) ?: false
                    if (handled) {
                        return true // Consumed: halts Chromium spatial navigation link jumping!
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}

// -------------------------------------------------------------
// Target registration for buttons reachable by the TV arrow cursor
// -------------------------------------------------------------
data class BrowserHoverTarget(
    val id: String,
    val bounds: Rect,
    val onClick: () -> Unit
)

var currentRootLayoutCoords: LayoutCoordinates? = null

fun Modifier.trackHover(
    id: String,
    targets: MutableMap<String, BrowserHoverTarget>,
    onClick: () -> Unit
): Modifier = this.onGloballyPositioned { coordinates ->
    if (coordinates.isAttached) {
        val root = currentRootLayoutCoords
        val localRect = if (root != null && root.isAttached) {
            root.localBoundingBoxOf(coordinates)
        } else {
            coordinates.boundsInRoot()
        }
        val padded = Rect(
            left = localRect.left - 20f,
            top = localRect.top - 20f,
            right = localRect.right + 20f,
            bottom = localRect.bottom + 20f
        )
        targets[id] = BrowserHoverTarget(id, padded, onClick)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GoogleBrowserScreen(
    viewModel: LocalCastViewModel,
    isTv: Boolean,
    onBack: () -> Unit
) {
    val browserUrl by viewModel.browserUrl.collectAsState()
    val isDesktopMode by viewModel.isDesktopMode.collectAsState()
    val vpnState by viewModel.vpnState.collectAsState()
    val wifiState by viewModel.wifiState.collectAsState()

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var currentUrlInput by remember { mutableStateOf(browserUrl) }
    var pageTitle by remember { mutableStateOf("Google") }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    var isFullscreen by remember { mutableStateOf(false) }
    var showVpnDialog by remember { mutableStateOf(false) }
    var showWifiDialog by remember { mutableStateOf(false) }
    var showBookmarksRow by remember { mutableStateOf(true) }
    var customViewContainer by remember { mutableStateOf<FrameLayout?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    var isMousePointerMode by remember { mutableStateOf(isTv) }
    var cursorX by remember { mutableFloatStateOf(640f) }
    var cursorY by remember { mutableFloatStateOf(360f) }
    var cursorInitialized by remember { mutableStateOf(false) }
    var isClickingAnimation by remember { mutableStateOf(false) }
    var cursorSpeedMultiplier by remember { mutableFloatStateOf(1.0f) }

    // Screen and component dimensions in root coordinates
    var screenWidthPx by remember { mutableFloatStateOf(1920f) }
    var screenHeightPx by remember { mutableFloatStateOf(1080f) }
    var webViewLeftX by remember { mutableFloatStateOf(0f) }
    var webViewTopY by remember { mutableFloatStateOf(120f) }

    // Directional keys held state for continuous 60fps smooth glide (eliminates OS key repeat stutter!)
    var isUpHeld by remember { mutableStateOf(false) }
    var isDownHeld by remember { mutableStateOf(false) }
    var isLeftHeld by remember { mutableStateOf(false) }
    var isRightHeld by remember { mutableStateOf(false) }
    var lastKeyDownUptime by remember { mutableLongStateOf(0L) }

    // Hover targets registry for all top header buttons & bookmarks
    val hoverTargets = remember { mutableStateMapOf<String, BrowserHoverTarget>() }
    var hoveredTargetId by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val urlInputFocusRequester = remember { FocusRequester() }
    val webViewFocusRequester = remember { FocusRequester() }

    // Back handler: navigate back within WebView history first, then close screen
    BackHandler(enabled = true) {
        if (showVpnDialog) {
            showVpnDialog = false
        } else if (showWifiDialog) {
            showWifiDialog = false
        } else if (isFullscreen) {
            isFullscreen = false
        } else if (webViewInstance?.canGoBack() == true) {
            webViewInstance?.goBack()
        } else {
            onBack()
        }
    }

    // Buttery-smooth 60fps continuous cursor glide engine
    LaunchedEffect(isUpHeld, isDownHeld, isLeftHeld, isRightHeld, cursorSpeedMultiplier) {
        if (!isUpHeld && !isDownHeld && !isLeftHeld && !isRightHeld) {
            return@LaunchedEffect
        }
        var lastNanos = System.nanoTime()
        var currentSpeed = 520f * cursorSpeedMultiplier
        val maxSpeed = 1400f * cursorSpeedMultiplier
        val accelRate = 1600f * cursorSpeedMultiplier

        while (isActive && (isUpHeld || isDownHeld || isLeftHeld || isRightHeld)) {
            withFrameNanos { nowNanos ->
                val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = nowNanos

                // Remote watchdog: stop gracefully if remote dropped ACTION_UP
                if (SystemClock.uptimeMillis() - lastKeyDownUptime > 250L) {
                    isUpHeld = false
                    isDownHeld = false
                    isLeftHeld = false
                    isRightHeld = false
                    return@withFrameNanos
                }

                currentSpeed = (currentSpeed + accelRate * dt).coerceAtMost(maxSpeed)

                var vx = 0f
                if (isLeftHeld) vx -= 1f
                if (isRightHeld) vx += 1f

                var vy = 0f
                if (isUpHeld) vy -= 1f
                if (isDownHeld) vy += 1f

                if (vx != 0f && vy != 0f) {
                    vx *= 0.7071f
                    vy *= 0.7071f
                }

                val moveX = vx * currentSpeed * dt
                val moveY = vy * currentSpeed * dt

                val maxW = (screenWidthPx - 4f).coerceAtLeast(10f)
                val maxH = (screenHeightPx - 4f).coerceAtLeast(10f)

                cursorX = (cursorX + moveX).coerceIn(0f, maxW)
                cursorY = (cursorY + moveY).coerceIn(0f, maxH)

                // Update hovered target among top buttons & bookmarks
                val point = Offset(cursorX, cursorY)
                val found = hoverTargets.values.firstOrNull { it.bounds.contains(point) }
                val newHoverId = found?.id
                if (hoveredTargetId != newHoverId) {
                    hoveredTargetId = newHoverId
                }

                // Smooth scrolling when cursor reaches bottom of webview area
                if (cursorY >= webViewTopY && isDownHeld && cursorY >= (screenHeightPx - 70f)) {
                    webViewInstance?.scrollBy(0, (450f * dt).toInt().coerceAtLeast(1))
                }
            }
        }
    }

    fun handlePointerDpad(keyCode: Int, event: KeyEvent): Boolean {
        if (!isMousePointerMode) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> { webViewInstance?.scrollBy(0, -220); return true }
                    KeyEvent.KEYCODE_DPAD_DOWN -> { webViewInstance?.scrollBy(0, 220); return true }
                    KeyEvent.KEYCODE_PAGE_UP -> { webViewInstance?.pageUp(false); return true }
                    KeyEvent.KEYCODE_PAGE_DOWN -> { webViewInstance?.pageDown(false); return true }
                    else -> return false
                }
            }
            return false
        }

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    lastKeyDownUptime = SystemClock.uptimeMillis()
                    isUpHeld = true
                    if (event.repeatCount == 0) {
                        cursorY = (cursorY - 14f).coerceAtLeast(4f)
                        val point = Offset(cursorX, cursorY)
                        hoveredTargetId = hoverTargets.values.firstOrNull { it.bounds.contains(point) }?.id
                    }
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isUpHeld = false
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    lastKeyDownUptime = SystemClock.uptimeMillis()
                    isDownHeld = true
                    if (event.repeatCount == 0) {
                        cursorY = (cursorY + 14f).coerceAtMost((screenHeightPx - 10f).coerceAtLeast(10f))
                        val point = Offset(cursorX, cursorY)
                        hoveredTargetId = hoverTargets.values.firstOrNull { it.bounds.contains(point) }?.id
                    }
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isDownHeld = false
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    lastKeyDownUptime = SystemClock.uptimeMillis()
                    isLeftHeld = true
                    if (event.repeatCount == 0) {
                        cursorX = (cursorX - 14f).coerceAtLeast(4f)
                        val point = Offset(cursorX, cursorY)
                        hoveredTargetId = hoverTargets.values.firstOrNull { it.bounds.contains(point) }?.id
                    }
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isLeftHeld = false
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    lastKeyDownUptime = SystemClock.uptimeMillis()
                    isRightHeld = true
                    if (event.repeatCount == 0) {
                        cursorX = (cursorX + 14f).coerceAtMost((screenWidthPx - 10f).coerceAtLeast(10f))
                        val point = Offset(cursorX, cursorY)
                        hoveredTargetId = hoverTargets.values.firstOrNull { it.bounds.contains(point) }?.id
                    }
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isRightHeld = false
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    isClickingAnimation = true
                    if (event.repeatCount == 0) {
                        val target = hoveredTargetId?.let { hoverTargets[it] }
                        if (target != null) {
                            target.onClick()
                        } else if (cursorY >= webViewTopY) {
                            dispatchMouseClick(webViewInstance, cursorX - webViewLeftX, cursorY - webViewTopY)
                        }
                        webViewInstance?.postDelayed({ isClickingAnimation = false }, 180L)
                    }
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isClickingAnimation = false
                }
                return true
            }
            KeyEvent.KEYCODE_PAGE_UP -> {
                if (event.action == KeyEvent.ACTION_DOWN) webViewInstance?.pageUp(false)
                return true
            }
            KeyEvent.KEYCODE_PAGE_DOWN -> {
                if (event.action == KeyEvent.ACTION_DOWN) webViewInstance?.pageDown(false)
                return true
            }
            else -> return false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .onGloballyPositioned { currentRootLayoutCoords = it }
            .onSizeChanged { size ->
                screenWidthPx = size.width.toFloat()
                screenHeightPx = size.height.toFloat()
                if (!cursorInitialized && size.width > 0 && size.height > 0) {
                    cursorX = size.width / 2f
                    cursorY = size.height / 2f
                    cursorInitialized = true
                }
            }
            .testTag("google_browser_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top Header: Navigation, URL / Search Bar, VPN & Wi-Fi badges, TV remote controls
            if (!isFullscreen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface)
                        .padding(horizontal = if (isTv) 16.dp else 8.dp, vertical = if (isTv) 10.dp else 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Exit / Back Button
                        val onBackAction: () -> Unit = {
                            if (webViewInstance?.canGoBack() == true) {
                                webViewInstance?.goBack()
                            } else {
                                onBack()
                            }
                        }
                        BrowserBarIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBackAction,
                            modifier = Modifier.trackHover("btn_back", hoverTargets, onBackAction),
                            enabled = true,
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_back",
                            testTag = "browser_back_btn"
                        )

                        // Forward Button
                        val onForwardAction: () -> Unit = { webViewInstance?.goForward() }
                        BrowserBarIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            onClick = onForwardAction,
                            modifier = Modifier.trackHover("btn_forward", hoverTargets, onForwardAction),
                            enabled = canGoForward,
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_forward",
                            testTag = "browser_forward_btn"
                        )

                        // Refresh Button
                        val onRefreshAction: () -> Unit = { webViewInstance?.reload() }
                        BrowserBarIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            onClick = onRefreshAction,
                            modifier = Modifier.trackHover("btn_refresh", hoverTargets, onRefreshAction),
                            enabled = true,
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_refresh",
                            testTag = "browser_refresh_btn"
                        )

                        // Home (Google) Button
                        val onHomeAction: () -> Unit = {
                            currentUrlInput = "https://www.google.com"
                            viewModel.setBrowserUrl("https://www.google.com")
                            webViewInstance?.loadUrl("https://www.google.com")
                        }
                        BrowserBarIconButton(
                            icon = Icons.Default.Home,
                            contentDescription = "Google Home",
                            onClick = onHomeAction,
                            modifier = Modifier.trackHover("btn_home", hoverTargets, onHomeAction),
                            enabled = true,
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_home",
                            tint = CyanAccent,
                            testTag = "browser_home_btn"
                        )

                        // Address / Search Input Field
                        val onUrlClickAction: () -> Unit = {
                            urlInputFocusRequester.requestFocus()
                        }
                        OutlinedTextField(
                            value = currentUrlInput,
                            onValueChange = { currentUrlInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .height(if (isTv) 52.dp else 44.dp)
                                .focusRequester(urlInputFocusRequester)
                                .trackHover("btn_url_input", hoverTargets, onUrlClickAction)
                                .testTag("browser_url_input"),
                            placeholder = {
                                Text(
                                    "Search Google or type web address (e.g. google.com)",
                                    fontSize = if (isTv) 13.sp else 12.sp,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = CyanAccent,
                                    modifier = Modifier.size(if (isTv) 22.dp else 18.dp)
                                )
                            },
                            trailingIcon = {
                                if (currentUrlInput.isNotEmpty()) {
                                    IconButton(onClick = { currentUrlInput = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                    }
                                }
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = TextPrimary,
                                fontSize = if (isTv) 14.sp else 13.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkSurfaceCard,
                                unfocusedContainerColor = DarkSurfaceVariant,
                                focusedBorderColor = if (isTv) TvFocusBorder else CyanAccent,
                                unfocusedBorderColor = if (hoveredTargetId == "btn_url_input") TvFocusBorder else DarkBorder,
                                cursorColor = CyanAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    focusManager.clearFocus()
                                    viewModel.setBrowserUrl(currentUrlInput)
                                    val target = viewModel.browserUrl.value
                                    currentUrlInput = target
                                    webViewInstance?.loadUrl(target)
                                }
                            )
                        )

                        // Go / Search Button
                        val onGoAction: () -> Unit = {
                            focusManager.clearFocus()
                            viewModel.setBrowserUrl(currentUrlInput)
                            val target = viewModel.browserUrl.value
                            currentUrlInput = target
                            webViewInstance?.loadUrl(target)
                        }
                        BrowserBarIconButton(
                            icon = Icons.Default.Public,
                            contentDescription = "Go",
                            onClick = onGoAction,
                            modifier = Modifier.trackHover("btn_go", hoverTargets, onGoAction),
                            enabled = true,
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_go",
                            tint = ElectricBlue,
                            testTag = "browser_go_btn"
                        )

                        // FREE VPN Badge Button
                        val onVpnClickAction: () -> Unit = { showVpnDialog = true }
                        BrowserVpnBadge(
                            vpnState = vpnState,
                            onClick = onVpnClickAction,
                            modifier = Modifier.trackHover("btn_vpn", hoverTargets, onVpnClickAction),
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_vpn"
                        )

                        // FREE WI-FI & Speed Test Badge Button
                        val onWifiClickAction: () -> Unit = {
                            viewModel.refreshWifiState()
                            showWifiDialog = true
                        }
                        BrowserWifiBadge(
                            wifiState = wifiState,
                            onClick = onWifiClickAction,
                            modifier = Modifier.trackHover("btn_wifi", hoverTargets, onWifiClickAction),
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_wifi"
                        )

                        // TV Virtual Mouse Pointer Mode Toggle Badge
                        val onTogglePointerAction: () -> Unit = { isMousePointerMode = !isMousePointerMode }
                        BrowserMousePointerBadge(
                            isMousePointerMode = isMousePointerMode,
                            cursorSpeedMultiplier = cursorSpeedMultiplier,
                            onToggle = onTogglePointerAction,
                            onCycleSpeed = {
                                cursorSpeedMultiplier = if (cursorSpeedMultiplier == 1.0f) 1.8f else 1.0f
                            },
                            modifier = Modifier.trackHover("btn_pointer", hoverTargets, onTogglePointerAction),
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_pointer"
                        )

                        // TV Remote Specific Controls: Scroll Up, Scroll Down, Zoom In, Zoom Out, Fullscreen
                        if (isTv) {
                            val onScrollUpAction: () -> Unit = { webViewInstance?.scrollBy(0, -350) }
                            BrowserBarIconButton(
                                icon = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Scroll Up",
                                onClick = onScrollUpAction,
                                modifier = Modifier.trackHover("btn_scroll_up", hoverTargets, onScrollUpAction),
                                isTv = true,
                                isHovered = hoveredTargetId == "btn_scroll_up",
                                testTag = "tv_scroll_up_btn"
                            )

                            val onScrollDownAction: () -> Unit = { webViewInstance?.scrollBy(0, 350) }
                            BrowserBarIconButton(
                                icon = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Scroll Down",
                                onClick = onScrollDownAction,
                                modifier = Modifier.trackHover("btn_scroll_down", hoverTargets, onScrollDownAction),
                                isTv = true,
                                isHovered = hoveredTargetId == "btn_scroll_down",
                                testTag = "tv_scroll_down_btn"
                            )

                            val onZoomInAction: () -> Unit = { webViewInstance?.zoomIn() }
                            BrowserBarIconButton(
                                icon = Icons.Default.ZoomIn,
                                contentDescription = "Zoom In",
                                onClick = onZoomInAction,
                                modifier = Modifier.trackHover("btn_zoom_in", hoverTargets, onZoomInAction),
                                isTv = true,
                                isHovered = hoveredTargetId == "btn_zoom_in",
                                testTag = "tv_zoom_in_btn"
                            )

                            val onZoomOutAction: () -> Unit = { webViewInstance?.zoomOut() }
                            BrowserBarIconButton(
                                icon = Icons.Default.ZoomOut,
                                contentDescription = "Zoom Out",
                                onClick = onZoomOutAction,
                                modifier = Modifier.trackHover("btn_zoom_out", hoverTargets, onZoomOutAction),
                                isTv = true,
                                isHovered = hoveredTargetId == "btn_zoom_out",
                                testTag = "tv_zoom_out_btn"
                            )
                        }

                        // Fullscreen Toggle
                        val onFullscreenAction: () -> Unit = { isFullscreen = !isFullscreen }
                        BrowserBarIconButton(
                            icon = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Toggle Fullscreen",
                            onClick = onFullscreenAction,
                            modifier = Modifier.trackHover("btn_fullscreen", hoverTargets, onFullscreenAction),
                            isTv = isTv,
                            isHovered = hoveredTargetId == "btn_fullscreen",
                            testTag = "browser_fullscreen_btn"
                        )
                    }

                    // Quick Bookmarks / TV Favorites Bar
                    if (showBookmarksRow) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(defaultBrowserBookmarks) { bookmark ->
                                val bookmarkId = "bm_${bookmark.title}"
                                val onBookmarkClickAction: () -> Unit = {
                                    currentUrlInput = bookmark.url
                                    viewModel.setBrowserUrl(bookmark.url)
                                    webViewInstance?.loadUrl(bookmark.url)
                                }
                                BookmarkChip(
                                    bookmark = bookmark,
                                    isTv = isTv,
                                    modifier = Modifier.trackHover(bookmarkId, hoverTargets, onBookmarkClickAction),
                                    isHovered = hoveredTargetId == bookmarkId,
                                    onClick = onBookmarkClickAction
                                )
                            }
                        }
                    }
                }

                // Loading progress indicator
                if (isLoading && loadProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = CyanAccent,
                        trackColor = DarkSurfaceVariant
                    )
                }
            }

            // WebView Container with TV Pointer Support
            androidx.compose.runtime.LaunchedEffect(Unit) {
                webViewFocusRequester.requestFocus()
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(Color.White)
                    .onGloballyPositioned { coordinates ->
                        if (coordinates.isAttached) {
                            val r = coordinates.boundsInRoot()
                            webViewLeftX = r.left
                            webViewTopY = r.top
                        }
                    }
                    .focusRequester(webViewFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { keyEvent ->
                        handlePointerDpad(keyEvent.nativeKeyEvent.keyCode, keyEvent.nativeKeyEvent)
                    }
                    .clickable {
                        webViewFocusRequester.requestFocus()
                        webViewInstance?.requestFocus()
                    }
            ) {
                AndroidView(
                    factory = { context ->
                        TvPointerWebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )

                            isFocusable = true
                            isFocusableInTouchMode = true
                            isMouseMode = isMousePointerMode
                            onDpadKey = { k, e -> handlePointerDpad(k, e) }
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                            requestFocus()

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                setSupportZoom(true)
                                builtInZoomControls = true
                                displayZoomControls = false
                                allowFileAccess = true
                                allowContentAccess = true
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    safeBrowsingEnabled = false
                                }
                                if (isDesktopMode || isTv) {
                                    userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    url?.let { currentUrlInput = it }
                                    canGoBack = canGoBack()
                                    canGoForward = canGoForward()
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    url?.let { currentUrlInput = it }
                                    pageTitle = title ?: "Google Browser"
                                    canGoBack = canGoBack()
                                    canGoForward = canGoForward()
                                    // Suppress spatial link focus jumps in DOM
                                    view?.evaluateJavascript(
                                        """
                                        (function() {
                                            window.addEventListener('keydown', function(e) {
                                                if ([37, 38, 39, 40, 13].indexOf(e.keyCode) > -1) {
                                                    e.stopImmediatePropagation();
                                                }
                                            }, true);
                                        })();
                                        """.trimIndent(), null
                                    )
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val uri = request?.url ?: return false
                                    val scheme = uri.scheme?.lowercase() ?: ""
                                    if (scheme == "http" || scheme == "https") {
                                        return false
                                    }
                                    return true
                                }

                                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                    }
                                }

                                override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                                    try {
                                        view?.let {
                                            (it.parent as? ViewGroup)?.removeView(it)
                                            it.destroy()
                                        }
                                    } catch (_: Throwable) {}
                                    webViewInstance = null
                                    return true
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    loadProgress = newProgress
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    super.onReceivedTitle(view, title)
                                    title?.let { pageTitle = it }
                                }
                            }

                            // Touch tracking for touchscreen / mouse emulator support
                            setOnTouchListener { view, motionEvent ->
                                if (motionEvent.action == MotionEvent.ACTION_DOWN || motionEvent.action == MotionEvent.ACTION_MOVE) {
                                    cursorX = motionEvent.x + webViewLeftX
                                    cursorY = motionEvent.y + webViewTopY
                                } else if (motionEvent.action == MotionEvent.ACTION_UP) {
                                    view.performClick()
                                }
                                false
                            }

                            loadUrl(browserUrl)
                            webViewInstance = this
                        }
                    },
                    update = { view ->
                        webViewInstance = view
                        (view as? TvPointerWebView)?.apply {
                            isMouseMode = isMousePointerMode
                            onDpadKey = { k, e -> handlePointerDpad(k, e) }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // TV Floating On-Screen Remote Bar when in Fullscreen mode
                if (isFullscreen && isTv) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                    ) {
                        TvFloatingRemoteControls(
                            onScrollUp = { webViewInstance?.scrollBy(0, -350) },
                            onScrollDown = { webViewInstance?.scrollBy(0, 350) },
                            onExitFullscreen = { isFullscreen = false },
                            onHome = { webViewInstance?.loadUrl("https://www.google.com") },
                            onCenterCursor = {
                                cursorX = screenWidthPx / 2f
                                cursorY = screenHeightPx / 2f
                            }
                        )
                    }
                }

                // TV Pointer Helper Bar at bottom of screen
                if (isTv && isMousePointerMode && !isFullscreen) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        TvPointerHelperBar(
                            cursorSpeed = if (cursorSpeedMultiplier > 1f) "2x Fast" else "1x Normal",
                            onCycleSpeed = {
                                cursorSpeedMultiplier = if (cursorSpeedMultiplier == 1f) 1.8f else 1f
                            },
                            onCenterCursor = {
                                cursorX = screenWidthPx / 2f
                                cursorY = screenHeightPx / 2f
                            },
                            onScrollUp = { webViewInstance?.scrollBy(0, -320) },
                            onScrollDown = { webViewInstance?.scrollBy(0, 320) }
                        )
                    }
                }
            }
        }

        // TV Virtual Mouse Pointer Cursor Overlay (PC-Style Arrow)
        // Rendered at the ROOT level on top of the entire screen so it smoothly reaches ALL top buttons!
        if (isMousePointerMode) {
            TvMouseCursorOverlay(
                cursorXProvider = { cursorX },
                cursorYProvider = { cursorY },
                isClicking = isClickingAnimation
            )
        }

        // FREE VPN Modal / Dialog
        if (showVpnDialog) {
            FreeVpnDialog(
                viewModel = viewModel,
                isTv = isTv,
                onDismiss = { showVpnDialog = false }
            )
        }

        // FREE WI-FI & Speed Test Modal / Dialog
        if (showWifiDialog) {
            FreeWifiDialog(
                viewModel = viewModel,
                isTv = isTv,
                onDismiss = { showWifiDialog = false }
            )
        }
    }
}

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
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant.copy(alpha = if (enabled) 0.8f else 0.4f))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else DarkBorder.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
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
            tint = if (enabled) (if (isActive) CyanAccent else tint) else TextMuted,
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else badgeColor.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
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
            .padding(horizontal = 10.dp)
            .testTag("browser_vpn_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            Icons.Default.Security,
            contentDescription = "VPN Shield",
            tint = if (isActive) CyanAccent else badgeColor,
            modifier = Modifier.size(if (isTv) 20.dp else 16.dp)
        )
        Text(
            if (vpnState.isConnected) "VPN ON (${vpnState.selectedServer.flagEmoji})" else if (vpnState.isConnecting) "CONNECTING" else "VPN OFF",
            color = if (vpnState.isConnected) NeonEmerald else TextSecondary,
            fontSize = if (isTv) 12.sp else 11.sp,
            fontWeight = FontWeight.Bold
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else CyanAccent.copy(alpha = 0.4f),
                shape = RoundedCornerShape(10.dp)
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
            .padding(horizontal = 10.dp)
            .testTag("browser_wifi_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
            .padding(horizontal = 10.dp, vertical = if (isTv) 6.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
// TV Floating Remote Control Overlay
// -------------------------------------------------------------
@Composable
fun TvFloatingRemoteControls(
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit,
    onExitFullscreen: () -> Unit,
    onHome: () -> Unit,
    onCenterCursor: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.border(1.5.dp, TvFocusBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrowserBarIconButton(
                icon = Icons.Default.KeyboardArrowUp,
                contentDescription = "Scroll Up",
                onClick = onScrollUp,
                isTv = true
            )
            BrowserBarIconButton(
                icon = Icons.Default.KeyboardArrowDown,
                contentDescription = "Scroll Down",
                onClick = onScrollDown,
                isTv = true
            )
            BrowserBarIconButton(
                icon = Icons.Default.Home,
                contentDescription = "Google Home",
                onClick = onHome,
                isTv = true,
                tint = CyanAccent
            )
            BrowserBarIconButton(
                icon = Icons.Default.FullscreenExit,
                contentDescription = "Exit Fullscreen",
                onClick = onExitFullscreen,
                isTv = true
            )
        }
    }
}

// -------------------------------------------------------------
// Dispatch simulated mouse click event to WebView
// -------------------------------------------------------------
fun dispatchMouseClick(view: View?, x: Float, y: Float) {
    if (view == null) return
    val clampedX = x.coerceIn(0f, (view.width - 1).coerceAtLeast(0).toFloat())
    val clampedY = y.coerceIn(0f, (view.height - 1).coerceAtLeast(0).toFloat())
    val downTime = SystemClock.uptimeMillis()
    val eventTime = SystemClock.uptimeMillis()

    val downEvent = MotionEvent.obtain(
        downTime,
        eventTime,
        MotionEvent.ACTION_DOWN,
        clampedX,
        clampedY,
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
            clampedX,
            clampedY,
            0
        )
        view.dispatchTouchEvent(upEvent)
        upEvent.recycle()
    }, 45L)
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
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Visual click ripple circle at hotspot
        if (isClicking) {
            Box(
                modifier = Modifier
                    .offset { IntOffset((cursorXProvider() - 22f).toInt(), (cursorYProvider() - 22f).toInt()) }
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CyanAccent.copy(alpha = 0.4f))
                    .border(2.dp, CyanGlow, CircleShape)
            )
        }

        // PC-style Mouse Pointer Arrow Canvas
        Canvas(
            modifier = Modifier
                .offset { IntOffset(cursorXProvider().toInt(), cursorYProvider().toInt()) }
                .size(34.dp)
        ) {
            val scale = size.width / 32f

            // Precise arrow cursor geometry
            val path = Path().apply {
                moveTo(0f * scale, 0f * scale)
                lineTo(0f * scale, 25f * scale)
                lineTo(6.5f * scale, 19f * scale)
                lineTo(11f * scale, 29f * scale)
                lineTo(15.5f * scale, 27f * scale)
                lineTo(11f * scale, 17f * scale)
                lineTo(19f * scale, 17f * scale)
                close()
            }

            // Drop shadow for visibility on light websites
            val shadowPath = Path().apply {
                moveTo(1.5f * scale, 1.5f * scale)
                lineTo(1.5f * scale, 26.5f * scale)
                lineTo(8f * scale, 20.5f * scale)
                lineTo(12.5f * scale, 30.5f * scale)
                lineTo(17f * scale, 28.5f * scale)
                lineTo(12.5f * scale, 18.5f * scale)
                lineTo(20.5f * scale, 18.5f * scale)
                close()
            }
            drawPath(
                path = shadowPath,
                color = Color.Black.copy(alpha = 0.6f),
                style = Fill
            )

            // Outer dark bold border
            drawPath(
                path = path,
                color = Color.Black,
                style = Stroke(
                    width = 4.5f * scale,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Cyan accent outline for high TV visibility
            drawPath(
                path = path,
                color = TvFocusBorder,
                style = Stroke(
                    width = 2.5f * scale,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Crisp white inner fill
            drawPath(
                path = path,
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) TvCardFocused else DarkSurfaceVariant)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TvFocusBorder else if (isMousePointerMode) CyanAccent.copy(alpha = 0.6f) else DarkBorder,
                shape = RoundedCornerShape(10.dp)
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
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("🖱️", fontSize = if (isTv) 14.sp else 12.sp)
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
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .border(1.5.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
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

// -------------------------------------------------------------
// FREE VPN DIALOG
// -------------------------------------------------------------
@Composable
fun FreeVpnDialog(
    viewModel: LocalCastViewModel,
    isTv: Boolean,
    onDismiss: () -> Unit
) {
    val vpnState by viewModel.vpnState.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .width(if (isTv) 580.dp else 360.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, if (vpnState.isConnected) NeonEmerald else DarkBorder, RoundedCornerShape(20.dp)),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title and Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.2f) else DarkSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = "VPN",
                                tint = if (vpnState.isConnected) NeonEmerald else TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                "Free VPN & Privacy Shield",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                "Zero Logs • Encrypted Web Tunnel • Free & Unlimited",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // VPN Master Toggle Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.12f) else DarkSurfaceCard
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.5f) else DarkBorder,
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (vpnState.isConnected) "VPN CONNECTED • SECURE" else if (vpnState.isConnecting) "CONNECTING TUNNEL..." else "VPN DISCONNECTED",
                                color = if (vpnState.isConnected) NeonEmerald else if (vpnState.isConnecting) AmberPending else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                if (vpnState.isConnected) "All browser and streaming traffic is encrypted with AES-256." else "Enable VPN to bypass restrictions and browse privately.",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        Switch(
                            checked = vpnState.isConnected,
                            onCheckedChange = { viewModel.toggleVpnShield(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = NeonEmerald,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = DarkSurfaceVariant
                            )
                        )
                    }
                }

                // Live Metrics
                if (vpnState.isConnected) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            label = "Encrypted IP",
                            value = vpnState.selectedServer.ip,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = "Latency",
                            value = "${vpnState.selectedServer.latencyMs} ms",
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = "Data Saved",
                            value = vpnState.formattedData,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Server Locations List
                Text(
                    "Select High-Speed VPN Location",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CyanAccent
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTv) 200.dp else 160.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(defaultVpnServers) { server ->
                        VpnServerItem(
                            server = server,
                            isSelected = vpnState.selectedServer.id == server.id,
                            isTv = isTv,
                            onClick = { viewModel.selectVpnServer(server) }
                        )
                    }
                }

                // Security Features
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Kill Switch & Anti-Leak", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Block unencrypted data if connection drops", color = TextMuted, fontSize = 10.sp)
                    }
                    Switch(
                        checked = vpnState.killSwitchEnabled,
                        onCheckedChange = { viewModel.toggleVpnKillSwitch() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricBlue)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Web AdBlock & Tracker Shield", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Block invasive ads, popups & miners", color = TextMuted, fontSize = 10.sp)
                    }
                    Switch(
                        checked = vpnState.adBlockerEnabled,
                        onCheckedChange = { viewModel.toggleVpnAdBlocker() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricBlue)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// VPN Server Item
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) TvCardFocused else if (isSelected) DarkSurfaceVariant else DarkSurfaceCard)
            .border(
                width = if (isFocused) 2.dp else if (isSelected) 1.dp else 0.5.dp,
                color = if (isFocused) TvFocusBorder else if (isSelected) NeonEmerald else DarkBorder,
                shape = RoundedCornerShape(10.dp)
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
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(server.flagEmoji, fontSize = 20.sp)
            Column {
                Text(server.country, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(server.city, color = TextMuted, fontSize = 11.sp)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("${server.latencyMs}ms", color = NeonEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NeonEmerald)
                )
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
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.border(0.5.dp, DarkBorder, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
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
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, CyanAccent, RoundedCornerShape(20.dp)),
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(wifiState.ssid, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(wifiState.frequencyBand, color = CyanAccent, fontSize = 12.sp)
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = "Speed Test", tint = ElectricBlue)
                                Text("Wi-Fi Speed Meter", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ultra-Fast 1.1.1.1 DNS Boost", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Accelerates web page loading and streaming", color = TextMuted, fontSize = 10.sp)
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

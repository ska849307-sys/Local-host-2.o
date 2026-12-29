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
    val context = LocalContext.current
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
    // When true, the top panel is open for direct D-Pad Left/Right navigation and the mouse arrow is hidden.
    var isPanelDpadMode by remember { mutableStateOf(false) }
    var showVpnDialog by remember { mutableStateOf(false) }
    var showWifiDialog by remember { mutableStateOf(false) }
    var showBookmarksRow by remember { mutableStateOf(true) }
    var customVideoView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    var isMousePointerMode by remember { mutableStateOf(isTv) }
    var cursorX by remember { mutableFloatStateOf(640f) }
    var cursorY by remember { mutableFloatStateOf(360f) }
    var savedCursorX by remember { mutableFloatStateOf(640f) }
    var savedCursorY by remember { mutableFloatStateOf(360f) }
    var cursorInitialized by remember { mutableStateOf(false) }
    var isClickingAnimation by remember { mutableStateOf(false) }
    var cursorSpeedMultiplier by remember { mutableFloatStateOf(1.0f) }

    val showPointerOverlay = isMousePointerMode && !isPanelDpadMode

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

    // Hover targets registry for all top header buttons, bottom fullscreen bar & bookmarks
    val hoverTargets = remember { mutableStateMapOf<String, BrowserHoverTarget>() }
    var hoveredTargetId by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val urlInputFocusRequester = remember { FocusRequester() }
    val webViewFocusRequester = remember { FocusRequester() }
    val panelBackFocusRequester = remember { FocusRequester() }

    // Refresh real system VPN status on launch and whenever returning from OpenVPN app
    LaunchedEffect(Unit) {
        viewModel.refreshRealVpnStatus()
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshRealVpnStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun openPanelForDpad() {
        savedCursorX = cursorX
        savedCursorY = cursorY
        isUpHeld = false
        isDownHeld = false
        isLeftHeld = false
        isRightHeld = false
        hoveredTargetId = null
        isFullscreen = false
        isPanelDpadMode = true
    }

    fun enterFullscreenRestoreMouse() {
        isFullscreen = true
        isPanelDpadMode = false
        isUpHeld = false
        isDownHeld = false
        isLeftHeld = false
        isRightHeld = false
        hoveredTargetId = null
        if (isTv) {
            isMousePointerMode = true
        }
        cursorX = savedCursorX.coerceIn(0f, (screenWidthPx - 4f).coerceAtLeast(10f))
        cursorY = savedCursorY.coerceIn(0f, (screenHeightPx - 4f).coerceAtLeast(10f))
    }

    fun findActivity(ctx: Context): Activity? {
        var cur: Context? = ctx
        while (cur is ContextWrapper) {
            if (cur is Activity) return cur
            cur = cur.baseContext
        }
        return null
    }

    fun setSystemBarsHidden(hidden: Boolean) {
        val window = findActivity(context)?.window ?: return
        try {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (hidden) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        } catch (_: Throwable) {}
    }

    fun exitHtml5Fullscreen() {
        val cb = customViewCallback
        customViewCallback = null
        customVideoView = null
        isFullscreen = false
        try {
            cb?.onCustomViewHidden()
        } catch (_: Throwable) {}
        setSystemBarsHidden(false)
        webViewInstance?.requestFocus()
    }

    fun scrollBrowserVertically(deltaPx: Int) {
        val wv = webViewInstance ?: return
        val dir = if (deltaPx > 0) 1 else -1
        if (wv.canScrollVertically(dir)) {
            wv.scrollBy(0, deltaPx)
        } else {
            // Fallback for modern video websites that scroll inside an inner overflow-y container
            wv.evaluateJavascript(
                """
                (function() {
                    var dy = $deltaPx;
                    var prev = window.pageYOffset || document.documentElement.scrollTop || 0;
                    window.scrollBy(0, dy);
                    var after = window.pageYOffset || document.documentElement.scrollTop || 0;
                    if (Math.abs(after - prev) < 1) {
                        var nodes = document.querySelectorAll('div, main, section, article');
                        for (var i = 0; i < nodes.length; i++) {
                            var el = nodes[i];
                            if (el.scrollHeight > el.clientHeight + 20) {
                                var st = window.getComputedStyle(el);
                                if (st.overflowY === 'auto' || st.overflowY === 'scroll') {
                                    el.scrollTop += dy;
                                    break;
                                }
                            }
                        }
                    }
                })();
                """.trimIndent(),
                null
            )
        }
    }

    fun resolveHoverTargetAt(x: Float, y: Float): String? {
        // Never hover/steal clicks when pointer is hidden in panel D-Pad mode or inside HTML5 fullscreen video
        if (isPanelDpadMode || customVideoView != null) return null
        val point = Offset(x, y)
        if (isFullscreen) {
            // In fullscreen, only allow hovering bottom overlay controls (Show Panel, Scroll, Home, etc.)
            return hoverTargets.values
                .firstOrNull { it.id.startsWith("fs_") && it.bounds.contains(point) }
                ?.id
        }
        // In normal window mode, never hover top toolbar buttons while pointer is inside the webpage
        if (y >= webViewTopY) return null
        return hoverTargets.values
            .firstOrNull { !it.id.startsWith("fs_") && it.bounds.contains(point) }
            ?.id
    }

    LaunchedEffect(isPanelDpadMode, isFullscreen) {
        if (isPanelDpadMode && !isFullscreen) {
            // Let Compose lay out the top panel before focusing Back button for Left/Right D-Pad nav
            delay(80L)
            try {
                panelBackFocusRequester.requestFocus()
            } catch (_: Throwable) {}
        } else if (isFullscreen && !isPanelDpadMode) {
            delay(50L)
            try {
                webViewFocusRequester.requestFocus()
            } catch (_: Throwable) {}
        }
    }

    LaunchedEffect(isFullscreen, customVideoView) {
        setSystemBarsHidden(isFullscreen || customVideoView != null)
        if (customVideoView != null) {
            hoveredTargetId = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                customViewCallback?.onCustomViewHidden()
            } catch (_: Throwable) {}
            customViewCallback = null
            customVideoView = null
            setSystemBarsHidden(false)
        }
    }

    // Back handler: dialogs -> HTML5 video fullscreen -> return to fullscreen from panel D-Pad mode -> browser history -> close
    BackHandler(enabled = true) {
        if (showVpnDialog) {
            showVpnDialog = false
        } else if (showWifiDialog) {
            showWifiDialog = false
        } else if (customVideoView != null) {
            exitHtml5Fullscreen()
        } else if (isPanelDpadMode) {
            enterFullscreenRestoreMouse()
        } else if (isFullscreen) {
            openPanelForDpad()
        } else if (webViewInstance?.canGoBack() == true) {
            webViewInstance?.goBack()
        } else {
            onBack()
        }
    }

    // Buttery-smooth 60fps continuous cursor glide engine with smart edge scrolling (UP & DOWN)
    LaunchedEffect(isUpHeld, isDownHeld, isLeftHeld, isRightHeld, cursorSpeedMultiplier, webViewTopY, isFullscreen, isPanelDpadMode) {
        if (isPanelDpadMode || (!isUpHeld && !isDownHeld && !isLeftHeld && !isRightHeld)) {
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
                val effectiveTopY = if (isFullscreen || customVideoView != null) 0f else webViewTopY
                val upEdgeThreshold = effectiveTopY + 56f
                val downEdgeThreshold = screenHeightPx - 80f
                val canScrollUp = customVideoView == null && (webViewInstance?.canScrollVertically(-1) == true)
                val canScrollDown = customVideoView == null && (webViewInstance?.canScrollVertically(1) == true)

                cursorX = (cursorX + moveX).coerceIn(0f, maxW)

                val proposedY = cursorY + moveY
                if (isUpHeld && cursorY >= effectiveTopY && proposedY <= upEdgeThreshold && canScrollUp) {
                    // Hold cursor inside the webpage & scroll UP instead of jumping onto top toolbar buttons!
                    cursorY = upEdgeThreshold.coerceAtMost(maxH)
                    hoveredTargetId = null
                    scrollBrowserVertically((-(650f * cursorSpeedMultiplier * dt)).toInt().coerceAtMost(-4))
                } else if (isDownHeld && cursorY >= effectiveTopY && proposedY >= downEdgeThreshold && canScrollDown) {
                    cursorY = downEdgeThreshold.coerceAtLeast(effectiveTopY)
                    hoveredTargetId = null
                    scrollBrowserVertically((650f * cursorSpeedMultiplier * dt).toInt().coerceAtLeast(4))
                } else {
                    cursorY = proposedY.coerceIn(0f, maxH)
                    hoveredTargetId = resolveHoverTargetAt(cursorX, cursorY)
                }
            }
        }
    }

    fun handlePointerDpad(keyCode: Int, event: KeyEvent): Boolean {
        // Hardware MENU key toggles directly between Fullscreen Mouse mode & Panel D-Pad mode
        if (isTv && keyCode == KeyEvent.KEYCODE_MENU && event.action == KeyEvent.ACTION_DOWN && customVideoView == null) {
            if (isPanelDpadMode) {
                enterFullscreenRestoreMouse()
            } else {
                openPanelForDpad()
            }
            return true
        }

        // When Panel D-Pad Mode is active, NEVER intercept D-Pad so native Compose focus navigates Left/Right cleanly!
        if (isPanelDpadMode) {
            return false
        }

        if (!isMousePointerMode) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> { scrollBrowserVertically(-260); return true }
                    KeyEvent.KEYCODE_DPAD_DOWN -> { scrollBrowserVertically(260); return true }
                    KeyEvent.KEYCODE_PAGE_UP -> { webViewInstance?.pageUp(false); return true }
                    KeyEvent.KEYCODE_PAGE_DOWN -> { webViewInstance?.pageDown(false); return true }
                    else -> return false
                }
            }
            return false
        }

        val effectiveTopY = if (isFullscreen || customVideoView != null) 0f else webViewTopY
        val upEdgeThreshold = effectiveTopY + 56f
        val downEdgeThreshold = screenHeightPx - 80f

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    lastKeyDownUptime = SystemClock.uptimeMillis()
                    isUpHeld = true
                    if (event.repeatCount == 0) {
                        val canScrollUp = customVideoView == null && (webViewInstance?.canScrollVertically(-1) == true)
                        if (cursorY >= effectiveTopY && (cursorY - 14f) <= upEdgeThreshold && canScrollUp) {
                            cursorY = upEdgeThreshold
                            hoveredTargetId = null
                            scrollBrowserVertically(-180)
                        } else {
                            cursorY = (cursorY - 14f).coerceAtLeast(4f)
                            hoveredTargetId = resolveHoverTargetAt(cursorX, cursorY)
                        }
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
                        val canScrollDown = customVideoView == null && (webViewInstance?.canScrollVertically(1) == true)
                        if (cursorY >= effectiveTopY && (cursorY + 14f) >= downEdgeThreshold && canScrollDown) {
                            cursorY = downEdgeThreshold
                            hoveredTargetId = null
                            scrollBrowserVertically(180)
                        } else {
                            cursorY = (cursorY + 14f).coerceAtMost((screenHeightPx - 10f).coerceAtLeast(10f))
                            hoveredTargetId = resolveHoverTargetAt(cursorX, cursorY)
                        }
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
                        hoveredTargetId = resolveHoverTargetAt(cursorX, cursorY)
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
                        hoveredTargetId = resolveHoverTargetAt(cursorX, cursorY)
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
                        val target = hoveredTargetId?.let { id ->
                            val candidate = hoverTargets[id]
                            when {
                                customVideoView != null -> null
                                isFullscreen && id.startsWith("fs_") -> candidate
                                !isFullscreen && cursorY < webViewTopY && !id.startsWith("fs_") -> candidate
                                else -> null
                            }
                        }
                        if (target != null) {
                            target.onClick()
                        } else if (customVideoView != null) {
                            dispatchMouseClick(customVideoView, cursorX, cursorY)
                        } else if (isFullscreen || cursorY >= webViewTopY) {
                            dispatchMouseClick(webViewInstance, cursorX - webViewLeftX, cursorY - effectiveTopY)
                        }
                        webViewInstance?.postDelayed({ isClickingAnimation = false }, 180L)
                    }
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isClickingAnimation = false
                }
                return true
            }
            KeyEvent.KEYCODE_PAGE_UP -> {
                if (event.action == KeyEvent.ACTION_DOWN) scrollBrowserVertically(-500)
                return true
            }
            KeyEvent.KEYCODE_PAGE_DOWN -> {
                if (event.action == KeyEvent.ACTION_DOWN) scrollBrowserVertically(500)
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
                    savedCursorX = cursorX
                    savedCursorY = cursorY
                    cursorInitialized = true
                }
            }
            .testTag("google_browser_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Clean 2-Row Compact Top Header (zero overlap on all TV/phone widths!)
            if (!isFullscreen && customVideoView == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface)
                        .padding(horizontal = if (isTv) 12.dp else 8.dp, vertical = if (isTv) 6.dp else 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Row 1: Navigation + Wide URL/Search Input + Go + Fullscreen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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
                            modifier = Modifier
                                .focusRequester(panelBackFocusRequester)
                                .trackHover("btn_back", hoverTargets, onBackAction),
                            enabled = true,
                            isTv = isTv,
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_back",
                            testTag = "browser_back_btn"
                        )

                        val onForwardAction: () -> Unit = { webViewInstance?.goForward() }
                        BrowserBarIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            onClick = onForwardAction,
                            modifier = Modifier.trackHover("btn_forward", hoverTargets, onForwardAction),
                            enabled = canGoForward,
                            isTv = isTv,
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_forward",
                            testTag = "browser_forward_btn"
                        )

                        val onRefreshAction: () -> Unit = { webViewInstance?.reload() }
                        BrowserBarIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            onClick = onRefreshAction,
                            modifier = Modifier.trackHover("btn_refresh", hoverTargets, onRefreshAction),
                            enabled = true,
                            isTv = isTv,
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_refresh",
                            testTag = "browser_refresh_btn"
                        )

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
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_home",
                            tint = CyanAccent,
                            testTag = "browser_home_btn"
                        )

                        val onUrlClickAction: () -> Unit = {
                            urlInputFocusRequester.requestFocus()
                        }
                        OutlinedTextField(
                            value = currentUrlInput,
                            onValueChange = { currentUrlInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 120.dp)
                                .height(if (isTv) 44.dp else 40.dp)
                                .focusRequester(urlInputFocusRequester)
                                .trackHover("btn_url_input", hoverTargets, onUrlClickAction)
                                .testTag("browser_url_input"),
                            placeholder = {
                                Text(
                                    "Search Google or type URL",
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
                                    modifier = Modifier.size(if (isTv) 20.dp else 18.dp)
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
                                fontSize = if (isTv) 14.sp else 12.sp
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkSurfaceCard,
                                unfocusedContainerColor = DarkSurfaceVariant,
                                focusedBorderColor = if (isTv) TvFocusBorder else CyanAccent,
                                unfocusedBorderColor = if (!isPanelDpadMode && hoveredTargetId == "btn_url_input") TvFocusBorder else DarkBorder,
                                cursorColor = CyanAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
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
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_go",
                            tint = ElectricBlue,
                            testTag = "browser_go_btn"
                        )

                        // Fullscreen button — closes panel and restores mouse pointer right where it left off!
                        val onFullscreenAction: () -> Unit = {
                            if (customVideoView != null) {
                                exitHtml5Fullscreen()
                            } else {
                                enterFullscreenRestoreMouse()
                            }
                        }
                        BrowserBarIconButton(
                            icon = Icons.Default.Fullscreen,
                            contentDescription = "Fullscreen (Hide Panel & Restore Mouse)",
                            onClick = onFullscreenAction,
                            modifier = Modifier.trackHover("btn_fullscreen", hoverTargets, onFullscreenAction),
                            isTv = isTv,
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_fullscreen",
                            tint = NeonEmerald,
                            testTag = "browser_fullscreen_btn"
                        )
                    }

                    // Row 2: Scrollable Tools Bar (VPN, Wi-Fi, Mouse, Scroll, Zoom, Bookmarks) — never clips or overlaps!
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "tool_vpn") {
                            val onVpnClickAction: () -> Unit = {
                                viewModel.loadRealVpnServers()
                                showVpnDialog = true
                            }
                            BrowserVpnBadge(
                                vpnState = vpnState,
                                onClick = onVpnClickAction,
                                modifier = Modifier.trackHover("btn_vpn", hoverTargets, onVpnClickAction),
                                isTv = isTv,
                                isHovered = !isPanelDpadMode && hoveredTargetId == "btn_vpn"
                            )
                        }

                        item(key = "tool_wifi") {
                            val onWifiClickAction: () -> Unit = {
                                viewModel.refreshWifiState()
                                showWifiDialog = true
                            }
                            BrowserWifiBadge(
                                wifiState = wifiState,
                                onClick = onWifiClickAction,
                                modifier = Modifier.trackHover("btn_wifi", hoverTargets, onWifiClickAction),
                                isTv = isTv,
                                isHovered = !isPanelDpadMode && hoveredTargetId == "btn_wifi"
                            )
                        }

                        item(key = "tool_pointer") {
                            val onTogglePointerAction: () -> Unit = {
                                isMousePointerMode = !isMousePointerMode
                                if (isMousePointerMode && isPanelDpadMode) {
                                    enterFullscreenRestoreMouse()
                                }
                            }
                            BrowserMousePointerBadge(
                                isMousePointerMode = showPointerOverlay,
                                cursorSpeedMultiplier = cursorSpeedMultiplier,
                                onToggle = onTogglePointerAction,
                                onCycleSpeed = {
                                    cursorSpeedMultiplier = if (cursorSpeedMultiplier == 1.0f) 1.8f else 1.0f
                                },
                                modifier = Modifier.trackHover("btn_pointer", hoverTargets, onTogglePointerAction),
                                isTv = isTv,
                                isHovered = !isPanelDpadMode && hoveredTargetId == "btn_pointer"
                            )
                        }

                        if (isTv) {
                            item(key = "tool_scroll_up") {
                                val onScrollUpAction: () -> Unit = { scrollBrowserVertically(-350) }
                                BrowserBarIconButton(
                                    icon = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Scroll Up",
                                    onClick = onScrollUpAction,
                                    modifier = Modifier.trackHover("btn_scroll_up", hoverTargets, onScrollUpAction),
                                    isTv = true,
                                    isHovered = !isPanelDpadMode && hoveredTargetId == "btn_scroll_up",
                                    testTag = "tv_scroll_up_btn"
                                )
                            }
                            item(key = "tool_scroll_down") {
                                val onScrollDownAction: () -> Unit = { scrollBrowserVertically(350) }
                                BrowserBarIconButton(
                                    icon = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Scroll Down",
                                    onClick = onScrollDownAction,
                                    modifier = Modifier.trackHover("btn_scroll_down", hoverTargets, onScrollDownAction),
                                    isTv = true,
                                    isHovered = !isPanelDpadMode && hoveredTargetId == "btn_scroll_down",
                                    testTag = "tv_scroll_down_btn"
                                )
                            }
                            item(key = "tool_zoom_in") {
                                val onZoomInAction: () -> Unit = { webViewInstance?.zoomIn() }
                                BrowserBarIconButton(
                                    icon = Icons.Default.ZoomIn,
                                    contentDescription = "Zoom In",
                                    onClick = onZoomInAction,
                                    modifier = Modifier.trackHover("btn_zoom_in", hoverTargets, onZoomInAction),
                                    isTv = true,
                                    isHovered = !isPanelDpadMode && hoveredTargetId == "btn_zoom_in",
                                    testTag = "tv_zoom_in_btn"
                                )
                            }
                            item(key = "tool_zoom_out") {
                                val onZoomOutAction: () -> Unit = { webViewInstance?.zoomOut() }
                                BrowserBarIconButton(
                                    icon = Icons.Default.ZoomOut,
                                    contentDescription = "Zoom Out",
                                    onClick = onZoomOutAction,
                                    modifier = Modifier.trackHover("btn_zoom_out", hoverTargets, onZoomOutAction),
                                    isTv = true,
                                    isHovered = !isPanelDpadMode && hoveredTargetId == "btn_zoom_out",
                                    testTag = "tv_zoom_out_btn"
                                )
                            }
                        }

                        item(key = "tool_bookmarks") {
                            val onToggleBookmarksAction: () -> Unit = { showBookmarksRow = !showBookmarksRow }
                            BrowserBarIconButton(
                                icon = Icons.Default.Bookmark,
                                contentDescription = "Bookmarks",
                                onClick = onToggleBookmarksAction,
                                modifier = Modifier.trackHover("btn_bookmarks", hoverTargets, onToggleBookmarksAction),
                                isTv = isTv,
                                isHovered = !isPanelDpadMode && hoveredTargetId == "btn_bookmarks",
                                tint = if (showBookmarksRow) CyanAccent else TextSecondary,
                                testTag = "browser_bookmarks_btn"
                            )
                        }

                        if (isPanelDpadMode) {
                            item(key = "tool_dpad_hint") {
                                Text(
                                    "D-Pad Left/Right to navigate • Select Fullscreen to resume mouse",
                                    color = CyanAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }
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
                            isMouseMode = showPointerOverlay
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
                                textZoom = 100
                                layoutAlgorithm = WebSettings.LayoutAlgorithm.NORMAL
                                javaScriptCanOpenWindowsAutomatically = false
                                setSupportMultipleWindows(false)
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    safeBrowsingEnabled = false
                                }
                                if (isDesktopMode || isTv) {
                                    userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                                }
                            }
                            setInitialScale(0)
                            setBackgroundColor(android.graphics.Color.BLACK)

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    url?.let {
                                        currentUrlInput = it
                                        // Auto-hide bookmarks bar on external sites to give videos full TV height
                                        if (isTv && !it.contains("google.com", ignoreCase = true)) {
                                            showBookmarksRow = false
                                        }
                                    }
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
                                    // Optimize page viewport & HTML5 video sizing for full TV screen + suppress link focus jumps
                                    view?.evaluateJavascript(
                                        """
                                        (function() {
                                            try {
                                                if (!window.__localcastKeyHook) {
                                                    window.__localcastKeyHook = true;
                                                    window.addEventListener('keydown', function(e) {
                                                        if ([37, 38, 39, 40, 13].indexOf(e.keyCode) > -1) {
                                                            e.stopImmediatePropagation();
                                                        }
                                                    }, true);
                                                }
                                                var vp = document.querySelector('meta[name="viewport"]');
                                                if (!vp) {
                                                    vp = document.createElement('meta');
                                                    vp.name = 'viewport';
                                                    vp.content = 'width=device-width, initial-scale=1.0, maximum-scale=5.0, viewport-fit=cover';
                                                    document.head.appendChild(vp);
                                                }
                                                if (!document.getElementById('localcast-tv-opt')) {
                                                    var st = document.createElement('style');
                                                    st.id = 'localcast-tv-opt';
                                                    st.innerHTML =
                                                        'html, body { max-width: 100vw !important; overflow-x: hidden !important; }' +
                                                        'video { max-width: 100% !important; max-height: 92vh !important; object-fit: contain !important; background: #000 !important; }' +
                                                        'iframe { max-width: 100% !important; }' +
                                                        ':fullscreen, :-webkit-full-screen, video:fullscreen, video:-webkit-full-screen {' +
                                                        '  width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important;' +
                                                        '  object-fit: contain !important; background: #000 !important; position: fixed !important; inset: 0 !important; z-index: 2147483647 !important;' +
                                                        '}';
                                                    document.head.appendChild(st);
                                                }
                                            } catch (err) {}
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

                                override fun getDefaultVideoPoster(): Bitmap {
                                    return Bitmap.createBitmap(1, 1, Bitmap.Config.RGB_565).apply {
                                        eraseColor(android.graphics.Color.BLACK)
                                    }
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (view == null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    if (customVideoView != null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    customViewCallback = callback
                                    customVideoView = view
                                    isFullscreen = true
                                    hoveredTargetId = null
                                    setSystemBarsHidden(true)
                                }

                                override fun onHideCustomView() {
                                    exitHtml5Fullscreen()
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
                            isMouseMode = showPointerOverlay
                            onDpadKey = { k, e -> handlePointerDpad(k, e) }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Bottom "Show Panel" Bar in Fullscreen mode:
                // Click with mouse (or touch/MENU key) to open the top panel with mouse hidden & D-Pad Left/Right active!
                if (isFullscreen && customVideoView == null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (isTv) 14.dp else 10.dp)
                    ) {
                        val onShowPanelClick: () -> Unit = { openPanelForDpad() }
                        val onFsScrollUp: () -> Unit = { scrollBrowserVertically(-380) }
                        val onFsScrollDown: () -> Unit = { scrollBrowserVertically(380) }
                        val onFsHome: () -> Unit = {
                            currentUrlInput = "https://www.google.com"
                            viewModel.setBrowserUrl("https://www.google.com")
                            webViewInstance?.loadUrl("https://www.google.com")
                        }
                        TvFullscreenBottomPanelBar(
                            isTv = isTv,
                            hoveredTargetId = hoveredTargetId,
                            hoverTargets = hoverTargets,
                            onShowPanel = onShowPanelClick,
                            onScrollUp = onFsScrollUp,
                            onScrollDown = onFsScrollDown,
                            onHome = onFsHome
                        )
                    }
                }

                // Compact TV Pointer Helper Bar at bottom when top panel is visible in Mouse mode
                if (isTv && showPointerOverlay && !isFullscreen && customVideoView == null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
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
                            onScrollUp = { scrollBrowserVertically(-380) },
                            onScrollDown = { scrollBrowserVertically(380) }
                        )
                    }
                }
            }
        }

        // True HTML5 Video Fullscreen Container (handles website video player's own Fullscreen button!)
        customVideoView?.let { fsView ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .onPreviewKeyEvent { keyEvent ->
                        handlePointerDpad(keyEvent.nativeKeyEvent.keyCode, keyEvent.nativeKeyEvent)
                    }
                    .testTag("browser_html5_fullscreen_container")
            ) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            setBackgroundColor(android.graphics.Color.BLACK)
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            (fsView.parent as? ViewGroup)?.removeView(fsView)
                            addView(
                                fsView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    update = { container ->
                        if (fsView.parent !== container) {
                            (fsView.parent as? ViewGroup)?.removeView(fsView)
                            container.removeAllViews()
                            container.addView(
                                fsView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // TV Virtual Mouse Pointer Cursor Overlay (PC-Style Arrow)
        // Automatically hidden when navigating the top panel with D-Pad Left/Right!
        if (showPointerOverlay) {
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
            when {
                vpnState.isConnected -> "VPN ON ${vpnState.selectedServer?.flagEmoji ?: "🛡️"}"
                vpnState.isLoadingServers -> "VPN ..."
                else -> "VPN OFF"
            },
            color = if (vpnState.isConnected) NeonEmerald else TextSecondary,
            fontSize = if (isTv) 12.sp else 11.sp,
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
// Fullscreen Bottom "Show Panel" Bar (mouse-clickable + D-Pad/touch friendly)
// Clicking "Show Panel" hides the mouse pointer & opens the top panel for Left/Right D-Pad navigation.
// -------------------------------------------------------------
@Composable
fun TvFullscreenBottomPanelBar(
    isTv: Boolean,
    hoveredTargetId: String?,
    hoverTargets: MutableMap<String, BrowserHoverTarget>,
    onShowPanel: () -> Unit,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit,
    onHome: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.border(1.5.dp, TvFocusBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                    .padding(horizontal = 14.dp)
                    .testTag("browser_show_panel_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
// REAL FREE VPN DIALOG (Live VPNGate Public Servers — All Countries + OpenVPN Launch)
// -------------------------------------------------------------
@Composable
fun FreeVpnDialog(
    viewModel: LocalCastViewModel,
    isTv: Boolean,
    onDismiss: () -> Unit
) {
    val vpnState by viewModel.vpnState.collectAsState()
    val countries = vpnState.availableCountries
    val filteredServers = vpnState.filteredServers
    val selected = vpnState.selectedServer

    LaunchedEffect(Unit) {
        viewModel.loadRealVpnServers(forceRefresh = false)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .width(if (isTv) 660.dp else 360.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, if (vpnState.isConnected) NeonEmerald else DarkBorder, RoundedCornerShape(20.dp)),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.2f) else DarkSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = "VPN",
                                tint = if (vpnState.isConnected) NeonEmerald else CyanAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                "Free Real VPN Servers (VPNGate)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (vpnState.liveServers.isNotEmpty()) {
                                    "${vpnState.liveServers.size} live servers • ${countries.size} countries • OpenVPN"
                                } else {
                                    "Public volunteer OpenVPN servers worldwide"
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
                            modifier = Modifier.testTag("vpn_refresh_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Servers", tint = CyanAccent)
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("vpn_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }
                }

                // Real Android System Tunnel Status Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.14f) else DarkSurfaceCard
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (vpnState.isConnected) NeonEmerald.copy(alpha = 0.6f) else DarkBorder,
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (vpnState.isConnected) {
                                    "TUNNEL ACTIVE (${vpnState.activeVpnInterfaceName ?: "tun0"})"
                                } else {
                                    "TUNNEL OFF • ${if (vpnState.openVpnInstalled) "${vpnState.openVpnAppName} Ready" else "OpenVPN App Needed"}"
                                },
                                color = if (vpnState.isConnected) NeonEmerald else AmberPending,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                vpnState.statusMessage
                                    ?: if (vpnState.isConnected) "Real Android system VPN tunnel is running."
                                    else "Pick any country server below & connect via OpenVPN.",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!vpnState.openVpnInstalled) {
                            Button(
                                onClick = { viewModel.openOpenVpnInstallPage() },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberPending),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("vpn_install_openvpn_btn")
                            ) {
                                Text("Install Free", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Country Filter Chips (ALL available live countries!)
                if (countries.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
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

                // Real Live Servers List
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTv) 210.dp else 190.dp)
                ) {
                    when {
                        vpnState.isLoadingServers -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(32.dp))
                                Text("Fetching live free servers from VPNGate...", color = TextSecondary, fontSize = 12.sp)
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
                                    fontSize = 12.sp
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
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(filteredServers, key = { it.id }) { server ->
                                    VpnServerItem(
                                        server = server,
                                        isSelected = selected?.id == server.id,
                                        isTv = isTv,
                                        onClick = { viewModel.selectVpnServer(server) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Server Real Action Bar (Connect / Real Ping / Export .ovpn)
                if (selected != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.connectRealVpn(selected) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                            shape = RoundedCornerShape(10.dp),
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("vpn_ping_btn")
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = "Test Real Ping", tint = CyanAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ping", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.shareSelectedVpnProfile(selected) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("vpn_share_ovpn_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share .ovpn", tint = TextPrimary, modifier = Modifier.size(16.dp))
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
            .clip(RoundedCornerShape(10.dp))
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
            .padding(horizontal = 10.dp, vertical = 6.dp),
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) TvCardFocused else if (isSelected) DarkSurfaceVariant else DarkSurfaceCard)
            .border(
                width = if (isFocused) 2.dp else if (isSelected) 1.5.dp else 0.5.dp,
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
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

package com.example.localcast.ui.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs
import kotlin.math.exp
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
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.TransformOrigin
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
import androidx.compose.runtime.key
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
import androidx.webkit.ScriptHandler
import androidx.webkit.ServiceWorkerClientCompat
import androidx.webkit.ServiceWorkerControllerCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
        // Chromium WebView is already GPU-accelerated under android:hardwareAccelerated="true".
        // Avoid forcing an extra LAYER_TYPE_HARDWARE offscreen texture that doubles VRAM on low-RAM Android TVs.
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
        isNestedScrollingEnabled = false
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Never hijack soft-keyboard Search/Enter events so on-screen TV keyboard immediately submits forms!
        val isSoftKeyboardEvent = (event.flags and KeyEvent.FLAG_SOFT_KEYBOARD) != 0
        if (isSoftKeyboardEvent || event.keyCode == KeyEvent.KEYCODE_SEARCH) {
            return super.dispatchKeyEvent(event)
        }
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
    // When true in fullscreen, the bottom bar shrinks into a dimmed top-left TV app icon so subtitles stay clear.
    var isBottomBarHidden by remember { mutableStateOf(false) }
    // When true, the top panel is open for direct D-Pad Left/Right navigation and the mouse arrow is hidden.
    var isPanelDpadMode by remember { mutableStateOf(false) }
    // True when our smart JS Video Fullscreen expands the active <video> or <iframe> edge-to-edge
    var isVideoExpanded by remember { mutableStateOf(false) }
    // TV Bro-style dedicated fullscreen ExoPlayer video request (launched on fullscreen click!)
    var activeNativeVideo by remember { mutableStateOf<BrowserVideoLaunchRequest?>(null) }
    // Thread-safe last captured real .m3u8/.mp4/.webm stream URL (also catches cross-origin <iframe> streams!)
    val capturedStreamRef = remember { AtomicReference<BrowserVideoLaunchRequest?>(null) }
    var hasCapturedStream by remember { mutableStateOf(false) }
    // Brave-style Ad Blocker state (thread-safe refs for shouldInterceptRequest on IO threads)
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val adBlockerEnabledRef = remember { AtomicBoolean(vpnState.adBlockerEnabled) }
    val blockedAdsCounterRef = remember { AtomicInteger(0) }
    val blockedUiFlushPending = remember { AtomicBoolean(false) }
    val isWebViewDestroyed = remember { AtomicBoolean(false) }
    val shieldStageThisLoad = remember { AtomicInteger(0) }
    val videoOptInjectedThisLoad = remember { AtomicBoolean(false) }
    val shieldScriptHandlerRef = remember { AtomicReference<ScriptHandler?>(null) }
    var webViewCrashKey by remember { mutableIntStateOf(0) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var blockedAdsCount by remember { mutableIntStateOf(0) }
    var blockedPopupToast by remember { mutableStateOf<String?>(null) }
    val capturedPageUrlRef = remember { AtomicReference(browserUrl) }
    val capturedPageTitleRef = remember { AtomicReference("Video") }

    fun safeEvaluateJs(wv: WebView?, js: String, callback: ((String?) -> Unit)? = null) {
        if (wv == null || isWebViewDestroyed.get()) return
        try {
            wv.evaluateJavascript(js, callback)
        } catch (_: Throwable) {}
    }

    fun scheduleBlockedAdsFlush() {
        if (blockedUiFlushPending.compareAndSet(false, true)) {
            mainHandler.postDelayed({
                blockedUiFlushPending.set(false)
                if (!isWebViewDestroyed.get()) {
                    blockedAdsCount = blockedAdsCounterRef.get()
                }
            }, 250L)
        }
    }

    fun destroyWebViewSafely(wv: WebView?) {
        try {
            shieldScriptHandlerRef.getAndSet(null)?.remove()
        } catch (_: Throwable) {}
        if (wv == null) return
        try {
            wv.stopLoading()
            wv.onPause()
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.removeAllViews()
            wv.destroy()
        } catch (_: Throwable) {}
    }

    fun recoverFromRendererCrash(targetUrl: String? = null) {
        val urlToLoad = targetUrl?.takeIf { it.isNotBlank() }
            ?: capturedPageUrlRef.get()?.takeIf { it.isNotBlank() }
            ?: currentUrlInput.ifBlank { "https://www.google.com" }
        BrowserAdBlocker.allowUserTypedUrl(urlToLoad)
        viewModel.setBrowserUrl(urlToLoad)
        currentUrlInput = urlToLoad
        capturedPageUrlRef.set(urlToLoad)
        isWebViewDestroyed.set(false)
        shieldStageThisLoad.set(0)
        videoOptInjectedThisLoad.set(false)
        rendererCrashed = false
        isLoading = true
        webViewInstance = null
        webViewCrashKey++
    }

    fun attachOrDetachDocumentStartShield(wv: WebView?, enabled: Boolean) {
        if (wv == null || isWebViewDestroyed.get()) return
        try {
            shieldScriptHandlerRef.getAndSet(null)?.remove()
            if (enabled && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                val handler = WebViewCompat.addDocumentStartJavaScript(
                    wv,
                    BrowserAdBlocker.BRAVE_SHIELD_JS,
                    setOf("*")
                )
                shieldScriptHandlerRef.set(handler)
            }
        } catch (_: Throwable) {}
    }

    fun recordBlockedPopup(hostLabel: String, wv: WebView? = webViewInstance) {
        blockedAdsCounterRef.incrementAndGet()
        val label = hostLabel.ifBlank { "popup" }.take(30)
        mainHandler.post {
            blockedAdsCount = blockedAdsCounterRef.get()
            blockedPopupToast = label
        }
    }

    // Load live community ad/tracker/popup filter lists in the background (cached 24h)
    LaunchedEffect(Unit) {
        BrowserAdBlocker.ensureFilterListsLoaded(context)
    }

    LaunchedEffect(blockedPopupToast) {
        if (blockedPopupToast != null) {
            delay(1800L)
            blockedPopupToast = null
        }
    }

    LaunchedEffect(vpnState.adBlockerEnabled) {
        adBlockerEnabledRef.set(vpnState.adBlockerEnabled)
    }
    var showVpnDialog by remember { mutableStateOf(false) }
    var showWifiDialog by remember { mutableStateOf(false) }
    var showBookmarksRow by remember { mutableStateOf(true) }
    var customVideoView by remember { mutableStateOf<View?>(null) }
    var customVideoDecorContainer by remember { mutableStateOf<FrameLayout?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    var isMousePointerMode by remember { mutableStateOf(isTv) }
    var cursorX by remember { mutableFloatStateOf(640f) }
    var cursorY by remember { mutableFloatStateOf(360f) }
    var savedCursorX by remember { mutableFloatStateOf(640f) }
    var savedCursorY by remember { mutableFloatStateOf(360f) }
    var cursorInitialized by remember { mutableStateOf(false) }
    var isClickingAnimation by remember { mutableStateOf(false) }
    var cursorSpeedMultiplier by remember { mutableFloatStateOf(1.0f) }

    val showPointerOverlay = isMousePointerMode && !isPanelDpadMode && activeNativeVideo == null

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
    var isScrollUpHeld by remember { mutableStateOf(false) }
    var isScrollDownHeld by remember { mutableStateOf(false) }
    var lastKeyDownUptime by remember { mutableLongStateOf(0L) }

    // Ultra-smooth 60fps momentum scroll engine state (zero allocations during scroll)
    val smoothScrollPendingPx = remember { floatArrayOf(0f) }
    val smoothScrollSubPx = remember { floatArrayOf(0f) }
    val edgeScrollSubPx = remember { floatArrayOf(0f) }
    val pendingJsScrollDelta = remember { floatArrayOf(0f) }
    val lastJsScrollUptimeMs = remember { longArrayOf(0L) }
    var scrollAnimWakeToken by remember { mutableIntStateOf(0) }

    // Hover targets registry for all top header buttons, bottom fullscreen bar & bookmarks
    val hoverTargets = remember { mutableStateMapOf<String, BrowserHoverTarget>() }
    var hoveredTargetId by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val urlInputFocusRequester = remember { FocusRequester() }
    val webViewFocusRequester = remember { FocusRequester() }
    val panelBackFocusRequester = remember { FocusRequester() }
    var isUrlFieldFocused by remember { mutableStateOf(false) }

    fun submitBrowserSearch(rawInput: String = currentUrlInput) {
        val cleaned = rawInput.replace("\n", "").replace("\r", "").trim()
        if (cleaned.isEmpty()) return
        keyboardController?.hide()
        focusManager.clearFocus()
        isUrlFieldFocused = false
        viewModel.setBrowserUrl(cleaned)
        val target = viewModel.browserUrl.value
        BrowserAdBlocker.allowUserTypedUrl(target)
        currentUrlInput = target
        capturedPageUrlRef.set(target)
        if (rendererCrashed || isWebViewDestroyed.get() || webViewInstance == null) {
            recoverFromRendererCrash(target)
        } else {
            try {
                webViewInstance?.loadUrl(target)
                webViewInstance?.requestFocus()
            } catch (_: Throwable) {
                recoverFromRendererCrash(target)
            }
        }
        try {
            webViewFocusRequester.requestFocus()
        } catch (_: Throwable) {}
    }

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
        isBottomBarHidden = false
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

    fun toggleForceVideoFullscreen(expand: Boolean) {
        val wv = webViewInstance ?: return
        isVideoExpanded = expand
        if (expand) {
            isFullscreen = true
            isPanelDpadMode = false
            setSystemBarsHidden(true)
            wv.evaluateJavascript(
                """
                (function() {
                    try {
                        var existing = document.getElementById('localcast-force-fs-style');
                        if (!existing) {
                            var st = document.createElement('style');
                            st.id = 'localcast-force-fs-style';
                            st.innerHTML =
                                'body.localcast-fs-active { overflow: hidden !important; background: #000 !important; }' +
                                '.localcast-fs-el {' +
                                '  position: fixed !important; top: 0 !important; left: 0 !important;' +
                                '  right: 0 !important; bottom: 0 !important;' +
                                '  width: 100vw !important; height: 100vh !important;' +
                                '  max-width: 100vw !important; max-height: 100vh !important;' +
                                '  margin: 0 !important; padding: 0 !important; border: none !important;' +
                                '  z-index: 2147483647 !important; background: #000 !important;' +
                                '  object-fit: contain !important; transform: none !important;' +
                                '}';
                            document.head && document.head.appendChild(st);
                        }
                        var best = null;
                        var bestArea = 0;
                        var candidates = document.querySelectorAll('video, iframe');
                        for (var i = 0; i < candidates.length; i++) {
                            var el = candidates[i];
                            var r = el.getBoundingClientRect();
                            var area = r.width * r.height;
                            if (el.tagName === 'VIDEO' && area > 10000) area *= 1.3;
                            if (area > bestArea) {
                                bestArea = area;
                                best = el;
                            }
                        }
                        if (best) {
                            // Unclip ancestor containers with overflow/transform so fixed covers full viewport
                            var p = best.parentElement;
                            while (p && p !== document.body && p !== document.documentElement) {
                                p.dataset.lcOldOverflow = p.style.overflow || '';
                                p.dataset.lcOldTransform = p.style.transform || '';
                                p.dataset.lcOldZ = p.style.zIndex || '';
                                p.style.setProperty('overflow', 'visible', 'important');
                                p.style.setProperty('transform', 'none', 'important');
                                p.style.setProperty('z-index', '2147483647', 'important');
                                p = p.parentElement;
                            }
                            document.querySelectorAll('.localcast-fs-el').forEach(function(e){ e.classList.remove('localcast-fs-el'); });
                            best.classList.add('localcast-fs-el');
                            if (best.tagName === 'IFRAME') {
                                best.setAttribute('allowfullscreen', 'true');
                                best.setAttribute('webkitallowfullscreen', 'true');
                                best.setAttribute('allow', 'fullscreen *; autoplay *; encrypted-media *; picture-in-picture *');
                            }
                            document.body.classList.add('localcast-fs-active');
                            // Also attempt native HTML5 fullscreen if supported by player
                            try {
                                if (best.requestFullscreen) best.requestFullscreen();
                                else if (best.webkitRequestFullscreen) best.webkitRequestFullscreen();
                            } catch (_) {}
                            window.dispatchEvent(new Event('resize'));
                        }
                    } catch (e) {}
                })();
                """.trimIndent(),
                null
            )
        } else {
            wv.evaluateJavascript(
                """
                (function() {
                    try {
                        document.body.classList.remove('localcast-fs-active');
                        var els = document.querySelectorAll('.localcast-fs-el');
                        for (var i = 0; i < els.length; i++) {
                            var p = els[i].parentElement;
                            while (p && p !== document.body && p !== document.documentElement) {
                                if (p.dataset.lcOldOverflow !== undefined) { p.style.overflow = p.dataset.lcOldOverflow; delete p.dataset.lcOldOverflow; }
                                if (p.dataset.lcOldTransform !== undefined) { p.style.transform = p.dataset.lcOldTransform; delete p.dataset.lcOldTransform; }
                                if (p.dataset.lcOldZ !== undefined) { p.style.zIndex = p.dataset.lcOldZ; delete p.dataset.lcOldZ; }
                                p = p.parentElement;
                            }
                            els[i].classList.remove('localcast-fs-el');
                        }
                        if (document.fullscreenElement && document.exitFullscreen) {
                            document.exitFullscreen();
                        }
                        window.dispatchEvent(new Event('resize'));
                    } catch (e) {}
                })();
                """.trimIndent(),
                null
            )
        }
    }

    fun captureStreamIfBetter(candidate: BrowserVideoLaunchRequest, hostView: WebView?) {
        if (!isDirectPlayableMediaUrl(candidate.url)) return
        val existing = capturedStreamRef.get()
        val newPrio = mediaUrlPriority(candidate.url)
        val oldPrio = mediaUrlPriority(existing?.url)
        // Always accept a high-priority stream (new episode / master.m3u8 / .mp4),
        // and never let a generic low-priority match overwrite a known playlist/master.
        if (existing == null || newPrio >= oldPrio || (newPrio >= 70 && candidate.url != existing.url)) {
            capturedStreamRef.set(candidate)
            if (hostView != null) {
                hostView.post { hasCapturedStream = true }
            } else {
                hasCapturedStream = true
            }
        }
    }

    fun exitHtml5Fullscreen() {
        val cb = customViewCallback
        val fsContainer = customVideoDecorContainer
        val fsView = customVideoView
        customViewCallback = null
        customVideoDecorContainer = null
        customVideoView = null
        isVideoExpanded = false
        try {
            if (fsView != null && fsView.parent is ViewGroup) {
                (fsView.parent as ViewGroup).removeView(fsView)
            }
            if (fsContainer != null && fsContainer.parent is ViewGroup) {
                (fsContainer.parent as ViewGroup).removeView(fsContainer)
            }
        } catch (_: Throwable) {}
        try {
            cb?.onCustomViewHidden()
        } catch (_: Throwable) {}
        setSystemBarsHidden(isFullscreen)
        if (!isTv) {
            findActivity(context)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        webViewInstance?.evaluateJavascript("window.dispatchEvent(new Event('resize'));", null)
        webViewInstance?.requestFocus()
    }

    fun openNativeFullscreenPlayer(req: BrowserVideoLaunchRequest) {
        if (!isDirectPlayableMediaUrl(req.url)) return
        savedCursorX = cursorX
        savedCursorY = cursorY
        isUpHeld = false
        isDownHeld = false
        isLeftHeld = false
        isRightHeld = false
        hoveredTargetId = null
        // Dismiss WebView's tiny inline video / customView so audio doesn't play twice
        if (customVideoView != null || customViewCallback != null || customVideoDecorContainer != null) {
            exitHtml5Fullscreen()
        }
        webViewInstance?.evaluateJavascript(
            "(function(){try{document.querySelectorAll('video').forEach(function(v){v.pause();});}catch(_){}})();",
            null
        )
        activeNativeVideo = req.copy(
            title = req.title.ifBlank { pageTitle.ifBlank { "Fullscreen Video" } },
            referer = req.referer.ifBlank { currentUrlInput },
            userAgent = req.userAgent.ifBlank { webViewInstance?.settings?.userAgentString.orEmpty() }
        )
    }

    fun launchBestFullscreenVideo() {
        val wv = webViewInstance
        if (wv == null) {
            val captured = capturedStreamRef.get()
            if (captured != null) openNativeFullscreenPlayer(captured)
            return
        }
        // First ask DOM for active <video> src + playback position; if absent (e.g. cross-origin <iframe>),
        // fall back to capturedStreamRef from shouldInterceptRequest, then CSS fullscreen!
        wv.evaluateJavascript(
            """
            (function() {
                try {
                    var best = null, bestScore = -1;
                    var vids = document.querySelectorAll('video');
                    for (var i = 0; i < vids.length; i++) {
                        var v = vids[i];
                        var src = v.currentSrc || v.src || '';
                        if (!src) {
                            var s = v.querySelector('source[src]');
                            if (s) src = s.src || '';
                        }
                        if (src && /^https?:\/\//i.test(src)) {
                            var sc = (v.paused ? 0 : 1000) + (v.clientWidth * v.clientHeight) / 1000;
                            if (sc > bestScore) { bestScore = sc; best = { url: src, pos: Math.floor((v.currentTime || 0) * 1000) }; }
                        }
                    }
                    return best ? JSON.stringify(best) : '';
                } catch (e) { return ''; }
            })();
            """.trimIndent()
        ) { raw ->
            val cleaned = raw?.trim()?.removePrefix("\"")?.removeSuffix("\"")
                ?.replace("\\\"", "\"")?.replace("\\\\", "\\").orEmpty()
            val domUrl = Regex("\"url\"\\s*:\\s*\"([^\"]+)\"").find(cleaned)?.groupValues?.getOrNull(1)
            val domPos = Regex("\"pos\"\\s*:\\s*(\\d+)").find(cleaned)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
            val capturedNow = capturedStreamRef.get()
            when {
                !domUrl.isNullOrBlank() && isDirectPlayableMediaUrl(domUrl) -> {
                    val pageUrl = runCatching { wv.url }.getOrNull() ?: currentUrlInput
                    openNativeFullscreenPlayer(
                        BrowserVideoLaunchRequest(
                            url = domUrl,
                            title = pageTitle,
                            referer = pageUrl,
                            origin = runCatching {
                                val u = android.net.Uri.parse(pageUrl)
                                "${u.scheme}://${u.host}"
                            }.getOrDefault(""),
                            userAgent = runCatching { wv.settings.userAgentString.orEmpty() }.getOrDefault(""),
                            startPositionMs = domPos
                        )
                    )
                }
                capturedNow != null -> {
                    openNativeFullscreenPlayer(capturedNow)
                }
                else -> {
                    toggleForceVideoFullscreen(!isVideoExpanded)
                }
            }
        }
    }

    fun scrollBrowserVertically(deltaPx: Int) {
        val wv = webViewInstance ?: return
        if (deltaPx == 0 || isWebViewDestroyed.get()) return
        val dir = if (deltaPx > 0) 1 else -1
        if (wv.canScrollVertically(dir)) {
            pendingJsScrollDelta[0] = 0f
            wv.scrollBy(0, deltaPx)
        } else {
            // Batch and throttle inner-container JS scrolling so SPA/video sites never choke TV frames!
            pendingJsScrollDelta[0] += deltaPx.toFloat()
            val now = SystemClock.uptimeMillis()
            if (now - lastJsScrollUptimeMs[0] < 28L) return
            val batch = pendingJsScrollDelta[0].toInt()
            if (batch == 0) return
            pendingJsScrollDelta[0] = 0f
            lastJsScrollUptimeMs[0] = now
            safeEvaluateJs(
                wv,
                """
                (function() {
                    var dy = $batch;
                    var prev = window.pageYOffset || document.documentElement.scrollTop || 0;
                    window.scrollBy(0, dy);
                    var after = window.pageYOffset || document.documentElement.scrollTop || 0;
                    if (Math.abs(after - prev) >= 1) return;
                    var cached = window.__lcScrollEl;
                    if (cached && cached.isConnected && cached.scrollHeight > cached.clientHeight + 20) {
                        cached.scrollTop += dy;
                        return;
                    }
                    window.__lcScrollEl = null;
                    var nodes = document.querySelectorAll('main, [role="main"], section, article, div');
                    var maxN = Math.min(nodes.length, 100);
                    for (var i = 0; i < maxN; i++) {
                        var el = nodes[i];
                        if (el.scrollHeight > el.clientHeight + 40 && el.clientHeight > 120) {
                            var st = window.getComputedStyle(el);
                            if (st.overflowY === 'auto' || st.overflowY === 'scroll') {
                                window.__lcScrollEl = el;
                                el.scrollTop += dy;
                                break;
                            }
                        }
                    }
                })();
                """.trimIndent()
            )
        }
    }

    fun enqueueSmoothScroll(deltaPx: Float) {
        // Flip direction cleanly when user reverses scroll; stack momentum smoothly in same direction
        if ((deltaPx > 0f && smoothScrollPendingPx[0] < 0f) || (deltaPx < 0f && smoothScrollPendingPx[0] > 0f)) {
            smoothScrollPendingPx[0] = 0f
            smoothScrollSubPx[0] = 0f
        }
        smoothScrollPendingPx[0] = (smoothScrollPendingPx[0] + deltaPx).coerceIn(-2400f, 2400f)
        scrollAnimWakeToken++
    }

    fun resolveHoverTargetAt(x: Float, y: Float): String? {
        // Never hover/steal clicks when pointer is hidden in panel D-Pad mode or inside HTML5 fullscreen video
        if (isPanelDpadMode || customVideoView != null) return null
        val point = Offset(x, y)
        if (isFullscreen) {
            // When collapsed, only allow hovering the top-left dimmed TV app icon; otherwise only bottom bar controls.
            return hoverTargets.values
                .firstOrNull { target ->
                    val allowed = if (isBottomBarHidden) {
                        target.id == "fs_btn_restore_bar"
                    } else {
                        target.id.startsWith("fs_") && target.id != "fs_btn_restore_bar"
                    }
                    allowed && target.bounds.contains(point)
                }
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
            isWebViewDestroyed.set(true)
            smoothScrollPendingPx[0] = 0f
            smoothScrollSubPx[0] = 0f
            edgeScrollSubPx[0] = 0f
            pendingJsScrollDelta[0] = 0f
            mainHandler.removeCallbacksAndMessages(null)
            try {
                customVideoDecorContainer?.let { container ->
                    (container.parent as? ViewGroup)?.removeView(container)
                }
                customViewCallback?.onCustomViewHidden()
            } catch (_: Throwable) {}
            customViewCallback = null
            customVideoDecorContainer = null
            customVideoView = null
            destroyWebViewSafely(webViewInstance)
            webViewInstance = null
            setSystemBarsHidden(false)
        }
    }

    // Back handler: dialogs -> HTML5 video fullscreen -> expanded video -> panel D-Pad mode -> browser history -> close
    BackHandler(enabled = true) {
        if (showVpnDialog) {
            showVpnDialog = false
        } else if (showWifiDialog) {
            showWifiDialog = false
        } else if (customVideoView != null) {
            exitHtml5Fullscreen()
        } else if (isVideoExpanded) {
            toggleForceVideoFullscreen(false)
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

    // Ultra-smooth 60fps momentum / inertia scroll loop (runs only while actively scrolling!)
    LaunchedEffect(scrollAnimWakeToken, isScrollUpHeld, isScrollDownHeld) {
        if (!isScrollUpHeld && !isScrollDownHeld && abs(smoothScrollPendingPx[0]) < 0.5f) {
            return@LaunchedEffect
        }
        var lastNanos = System.nanoTime()
        var holdSpeed = 720f * cursorSpeedMultiplier
        val maxHoldSpeed = 1650f * cursorSpeedMultiplier
        val holdAccel = 2100f * cursorSpeedMultiplier

        while (isActive && (isScrollUpHeld || isScrollDownHeld || abs(smoothScrollPendingPx[0]) >= 0.5f)) {
            withFrameNanos { nowNanos ->
                val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                lastNanos = nowNanos

                if ((isScrollUpHeld || isScrollDownHeld) && SystemClock.uptimeMillis() - lastKeyDownUptime > 250L) {
                    isScrollUpHeld = false
                    isScrollDownHeld = false
                }

                var frameDelta = 0f
                if (isScrollUpHeld || isScrollDownHeld) {
                    holdSpeed = (holdSpeed + holdAccel * dt).coerceAtMost(maxHoldSpeed)
                    val dir = if (isScrollDownHeld) 1f else -1f
                    frameDelta += dir * holdSpeed * dt
                } else if (abs(smoothScrollPendingPx[0]) >= 0.5f) {
                    // Exponential ease-out glide: buttery launch & crisp deceleration
                    val remaining = smoothScrollPendingPx[0]
                    val factor = 1f - exp(-11.5f * dt)
                    val step = remaining * factor
                    frameDelta += step
                    smoothScrollPendingPx[0] = remaining - step
                    if (abs(smoothScrollPendingPx[0]) < 0.5f) {
                        frameDelta += smoothScrollPendingPx[0]
                        smoothScrollPendingPx[0] = 0f
                    }
                }

                val total = frameDelta + smoothScrollSubPx[0]
                val intStep = total.toInt()
                smoothScrollSubPx[0] = total - intStep
                if (intStep != 0) {
                    scrollBrowserVertically(intStep)
                }
            }
        }
        smoothScrollSubPx[0] = 0f
    }

    // Buttery-smooth 60fps continuous cursor glide engine with smart edge scrolling (UP & DOWN)
    LaunchedEffect(isUpHeld, isDownHeld, isLeftHeld, isRightHeld, cursorSpeedMultiplier, webViewTopY, isFullscreen, isPanelDpadMode) {
        if (isPanelDpadMode || (!isUpHeld && !isDownHeld && !isLeftHeld && !isRightHeld)) {
            edgeScrollSubPx[0] = 0f
            return@LaunchedEffect
        }
        var lastNanos = System.nanoTime()
        var currentSpeed = 560f * cursorSpeedMultiplier
        val maxSpeed = 1480f * cursorSpeedMultiplier
        val accelRate = 1750f * cursorSpeedMultiplier
        var edgeScrollSpeed = 820f * cursorSpeedMultiplier
        val maxEdgeScrollSpeed = 1650f * cursorSpeedMultiplier

        while (isActive && (isUpHeld || isDownHeld || isLeftHeld || isRightHeld)) {
            withFrameNanos { nowNanos ->
                val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                lastNanos = nowNanos

                // Remote watchdog: stop gracefully if remote dropped ACTION_UP
                if (SystemClock.uptimeMillis() - lastKeyDownUptime > 250L) {
                    isUpHeld = false
                    isDownHeld = false
                    isLeftHeld = false
                    isRightHeld = false
                    edgeScrollSubPx[0] = 0f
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

                cursorX = (cursorX + moveX).coerceIn(0f, maxW)

                val proposedY = cursorY + moveY
                val atUpEdge = isUpHeld && cursorY >= effectiveTopY && proposedY <= upEdgeThreshold
                val atDownEdge = isDownHeld && cursorY >= effectiveTopY && proposedY >= downEdgeThreshold

                if (atUpEdge && customVideoView == null && (webViewInstance?.canScrollVertically(-1) == true)) {
                    // Hold cursor inside the webpage & glide-scroll UP with sub-pixel precision!
                    cursorY = upEdgeThreshold.coerceAtMost(maxH)
                    if (hoveredTargetId != null) hoveredTargetId = null
                    edgeScrollSpeed = (edgeScrollSpeed + 1400f * cursorSpeedMultiplier * dt).coerceAtMost(maxEdgeScrollSpeed)
                    val total = -(edgeScrollSpeed * dt) + edgeScrollSubPx[0]
                    val intStep = total.toInt()
                    edgeScrollSubPx[0] = total - intStep
                    if (intStep != 0) scrollBrowserVertically(intStep)
                } else if (atDownEdge && customVideoView == null && (webViewInstance?.canScrollVertically(1) == true)) {
                    cursorY = downEdgeThreshold.coerceAtLeast(effectiveTopY)
                    if (hoveredTargetId != null) hoveredTargetId = null
                    edgeScrollSpeed = (edgeScrollSpeed + 1400f * cursorSpeedMultiplier * dt).coerceAtMost(maxEdgeScrollSpeed)
                    val total = (edgeScrollSpeed * dt) + edgeScrollSubPx[0]
                    val intStep = total.toInt()
                    edgeScrollSubPx[0] = total - intStep
                    if (intStep != 0) scrollBrowserVertically(intStep)
                } else {
                    edgeScrollSpeed = 820f * cursorSpeedMultiplier
                    edgeScrollSubPx[0] = 0f
                    cursorY = proposedY.coerceIn(0f, maxH)
                    val canPossiblyHover = if (isFullscreen) {
                        isBottomBarHidden || cursorY >= screenHeightPx - 140f
                    } else {
                        cursorY < webViewTopY
                    }
                    val nextHover = if (canPossiblyHover) resolveHoverTargetAt(cursorX, cursorY) else null
                    if (nextHover != hoveredTargetId) {
                        hoveredTargetId = nextHover
                    }
                }
            }
        }
    }

    fun handlePointerDpad(keyCode: Int, event: KeyEvent): Boolean {
        if (activeNativeVideo != null || isUrlFieldFocused) {
            return false
        }
        if ((event.flags and KeyEvent.FLAG_SOFT_KEYBOARD) != 0 || keyCode == KeyEvent.KEYCODE_SEARCH) {
            return false
        }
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
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    if (event.action == KeyEvent.ACTION_DOWN) {
                        lastKeyDownUptime = SystemClock.uptimeMillis()
                        isScrollUpHeld = true
                        if (event.repeatCount == 0) enqueueSmoothScroll(-320f)
                    } else if (event.action == KeyEvent.ACTION_UP) {
                        isScrollUpHeld = false
                    }
                    return true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    if (event.action == KeyEvent.ACTION_DOWN) {
                        lastKeyDownUptime = SystemClock.uptimeMillis()
                        isScrollDownHeld = true
                        if (event.repeatCount == 0) enqueueSmoothScroll(320f)
                    } else if (event.action == KeyEvent.ACTION_UP) {
                        isScrollDownHeld = false
                    }
                    return true
                }
                KeyEvent.KEYCODE_PAGE_UP -> {
                    if (event.action == KeyEvent.ACTION_DOWN) enqueueSmoothScroll(-620f)
                    return true
                }
                KeyEvent.KEYCODE_PAGE_DOWN -> {
                    if (event.action == KeyEvent.ACTION_DOWN) enqueueSmoothScroll(620f)
                    return true
                }
                else -> return false
            }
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
                            enqueueSmoothScroll(-280f)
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
                            enqueueSmoothScroll(280f)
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
                                isFullscreen && isBottomBarHidden && id == "fs_btn_restore_bar" -> candidate
                                isFullscreen && !isBottomBarHidden && id.startsWith("fs_") && id != "fs_btn_restore_bar" -> candidate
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
                if (event.action == KeyEvent.ACTION_DOWN) enqueueSmoothScroll(-620f)
                return true
            }
            KeyEvent.KEYCODE_PAGE_DOWN -> {
                if (event.action == KeyEvent.ACTION_DOWN) enqueueSmoothScroll(620f)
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Row 1: Navigation + Wide URL/Search Input + Go + Fullscreen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                        val onRefreshAction: () -> Unit = {
                            if (rendererCrashed || isWebViewDestroyed.get() || webViewInstance == null) {
                                recoverFromRendererCrash()
                            } else {
                                try { webViewInstance?.reload() } catch (_: Throwable) { recoverFromRendererCrash() }
                            }
                        }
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
                            capturedPageUrlRef.set("https://www.google.com")
                            if (rendererCrashed || isWebViewDestroyed.get() || webViewInstance == null) {
                                recoverFromRendererCrash("https://www.google.com")
                            } else {
                                try { webViewInstance?.loadUrl("https://www.google.com") } catch (_: Throwable) { recoverFromRendererCrash("https://www.google.com") }
                            }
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

                        // Brave-style Ad Blocker ON/OFF button right next to Home button
                        val onAdBlockToggleAction: () -> Unit = {
                            val willEnable = !vpnState.adBlockerEnabled
                            adBlockerEnabledRef.set(willEnable)
                            viewModel.toggleVpnAdBlocker()
                            blockedAdsCounterRef.set(0)
                            blockedAdsCount = 0
                            blockedPopupToast = null
                            webViewInstance?.let { wv ->
                                attachOrDetachDocumentStartShield(wv, willEnable)
                                if (willEnable) {
                                    wv.evaluateJavascript(BrowserAdBlocker.BRAVE_SHIELD_JS, null)
                                } else {
                                    wv.evaluateJavascript(BrowserAdBlocker.REMOVE_BRAVE_SHIELD_JS, null)
                                }
                                wv.reload()
                            }
                        }
                        BrowserAdBlockerBadge(
                            isEnabled = vpnState.adBlockerEnabled,
                            blockedCount = blockedAdsCount,
                            onClick = onAdBlockToggleAction,
                            modifier = Modifier.trackHover("btn_adblock", hoverTargets, onAdBlockToggleAction),
                            isTv = isTv,
                            isHovered = !isPanelDpadMode && hoveredTargetId == "btn_adblock"
                        )

                        val onUrlClickAction: () -> Unit = {
                            urlInputFocusRequester.requestFocus()
                            keyboardController?.show()
                        }
                        OutlinedTextField(
                            value = currentUrlInput,
                            onValueChange = { updated ->
                                // Some Android TV keyboards insert '\n' or '\r' when pressing Search/Enter
                                if (updated.contains('\n') || updated.contains('\r')) {
                                    submitBrowserSearch(updated)
                                } else {
                                    currentUrlInput = updated
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 120.dp)
                                .height(if (isTv) 44.dp else 40.dp)
                                .focusRequester(urlInputFocusRequester)
                                .onFocusChanged { focusState ->
                                    isUrlFieldFocused = focusState.isFocused
                                }
                                .onPreviewKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown &&
                                        (keyEvent.key == Key.Enter ||
                                            keyEvent.key == Key.NumPadEnter ||
                                            keyEvent.key == Key.Search)
                                    ) {
                                        submitBrowserSearch()
                                        true
                                    } else {
                                        false
                                    }
                                }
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
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { submitBrowserSearch() },
                                onGo = { submitBrowserSearch() },
                                onDone = { submitBrowserSearch() },
                                onSend = { submitBrowserSearch() },
                                onNext = { submitBrowserSearch() }
                            )
                        )

                        val onGoAction: () -> Unit = { submitBrowserSearch() }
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

                        item(key = "tool_tv_player") {
                            val onTvPlayerClickAction: () -> Unit = {
                                if (isVideoExpanded) {
                                    toggleForceVideoFullscreen(false)
                                } else {
                                    launchBestFullscreenVideo()
                                }
                            }
                            val tvPlayerInteraction = remember { MutableInteractionSource() }
                            val isTvPlayerFocused by tvPlayerInteraction.collectIsFocusedAsState()
                            val isTvPlayerActive = isTvPlayerFocused || (!isPanelDpadMode && hoveredTargetId == "btn_tv_player")
                            Row(
                                modifier = Modifier
                                    .height(if (isTv) 44.dp else 36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isTvPlayerActive -> CyanAccent
                                            hasCapturedStream -> NeonEmerald
                                            else -> DarkSurfaceVariant
                                        }
                                    )
                                    .border(
                                        width = if (isTvPlayerActive) 2.dp else 1.dp,
                                        color = if (isTvPlayerActive) Color.White else NeonEmerald.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .trackHover("btn_tv_player", hoverTargets, onTvPlayerClickAction)
                                    .focusable(interactionSource = tvPlayerInteraction)
                                    .onKeyEvent { event ->
                                        if (event.type == KeyEventType.KeyDown &&
                                            (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
                                        ) {
                                            onTvPlayerClickAction()
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    .clickable(onClick = onTvPlayerClickAction)
                                    .padding(horizontal = 12.dp)
                                    .testTag("browser_tv_player_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    if (isVideoExpanded) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = if (hasCapturedStream) "Play Video in Fullscreen TV Player" else "Expand Video Fullscreen",
                                    tint = if (isTvPlayerActive || hasCapturedStream) Color.Black else NeonEmerald,
                                    modifier = Modifier.size(if (isTv) 18.dp else 16.dp)
                                )
                                Text(
                                    if (hasCapturedStream) "TV Player Ready" else "Full Video",
                                    color = if (isTvPlayerActive || hasCapturedStream) Color.Black else NeonEmerald,
                                    fontSize = if (isTv) 12.sp else 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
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
                                val onScrollUpAction: () -> Unit = { enqueueSmoothScroll(-420f) }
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
                                val onScrollDownAction: () -> Unit = { enqueueSmoothScroll(420f) }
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
                                    modifier = Modifier.padding(horizontal = 8.dp)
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
                                    BrowserAdBlocker.allowUserTypedUrl(bookmark.url)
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
                    .background(Color.Black)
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
                key(webViewCrashKey) {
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
                                requestFocus()

                                // TV Bro-style JS bridge: catches site's own fullscreen button & <video> playback
                                addJavascriptInterface(
                                    object {
                                        @JavascriptInterface
                                        fun hasCapturedStream(): Boolean {
                                            return capturedStreamRef.get() != null
                                        }

                                        @JavascriptInterface
                                        fun openVideoIfPossible(rawUrl: String?, posMs: Long) {
                                            if (isWebViewDestroyed.get()) return
                                            mainHandler.post {
                                                if (isWebViewDestroyed.get()) return@post
                                                val cleanRaw = rawUrl?.trim().orEmpty()
                                                val capturedNow = capturedStreamRef.get()
                                                val page = runCatching { url }.getOrNull() ?: currentUrlInput
                                                val candidate = when {
                                                    cleanRaw.isNotEmpty() && isDirectPlayableMediaUrl(cleanRaw) -> BrowserVideoLaunchRequest(
                                                        url = cleanRaw,
                                                        title = pageTitle,
                                                        referer = page,
                                                        origin = runCatching {
                                                            val u = android.net.Uri.parse(page)
                                                            "${u.scheme}://${u.host}"
                                                        }.getOrDefault(""),
                                                        userAgent = runCatching { settings.userAgentString.orEmpty() }.getOrDefault(""),
                                                        startPositionMs = posMs.coerceAtLeast(0L)
                                                    )
                                                    capturedNow != null -> capturedNow.copy(
                                                        startPositionMs = if (posMs > 1_000L) posMs else capturedNow.startPositionMs
                                                    )
                                                    else -> null
                                                }
                                                if (candidate != null) {
                                                    openNativeFullscreenPlayer(candidate)
                                                } else {
                                                    toggleForceVideoFullscreen(true)
                                                }
                                            }
                                        }

                                        @JavascriptInterface
                                        fun reportVideoUrl(rawUrl: String?) {
                                            if (isWebViewDestroyed.get()) return
                                            val clean = rawUrl?.trim().orEmpty()
                                            if (clean.isEmpty() || !isDirectPlayableMediaUrl(clean)) return
                                            val page = capturedPageUrlRef.get().orEmpty()
                                            captureStreamIfBetter(
                                                BrowserVideoLaunchRequest(
                                                    url = clean,
                                                    title = capturedPageTitleRef.get().orEmpty().ifBlank { "Video" },
                                                    referer = page,
                                                    origin = runCatching {
                                                        val u = android.net.Uri.parse(page)
                                                        "${u.scheme}://${u.host}"
                                                    }.getOrDefault(""),
                                                    userAgent = ""
                                                ),
                                                this@apply
                                            )
                                        }

                                        @JavascriptInterface
                                        fun reportBlockedAd() {
                                            if (!adBlockerEnabledRef.get() || isWebViewDestroyed.get()) return
                                            blockedAdsCounterRef.incrementAndGet()
                                            scheduleBlockedAdsFlush()
                                        }

                                        @JavascriptInterface
                                        fun reportBlockedPopup(label: String?) {
                                            if (!adBlockerEnabledRef.get() || isWebViewDestroyed.get()) return
                                            recordBlockedPopup(label.orEmpty(), this@apply)
                                        }
                                    },
                                    "LocalCastVideoBridge"
                                )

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
                                layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING
                                javaScriptCanOpenWindowsAutomatically = false
                                // CRITICAL: true forces target="_blank" & window.open() popups through onCreateWindow()
                                // so Brave Shields can block them instead of letting them hijack the current tab!
                                setSupportMultipleWindows(true)
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                cacheMode = WebSettings.LOAD_DEFAULT
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    safeBrowsingEnabled = false
                                }
                                val isLowRam = runCatching {
                                    (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
                                }.getOrDefault(false)
                                if (!isLowRam && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                    // Pre-rasterize upcoming scroll tiles offscreen so TV scrolling shows crisp frames with zero stutter!
                                    offscreenPreRaster = true
                                }
                                // Strip "; wv" so streaming players allow fullscreen & serve responsive full-screen UI
                                // instead of fixed 1280px+ desktop layouts that get cropped in half on TV!
                                userAgentString = if (isDesktopMode) {
                                    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                                } else {
                                    userAgentString
                                        ?.replace("; wv", "")
                                        ?.replace(Regex("Version/\\d+\\.\\d+\\s*"), "")
                                        ?: "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                                }
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                runCatching {
                                    // Keep the TV browser renderer at top CPU priority so scrolling stays silky smooth
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
                                }
                            }
                            setInitialScale(0)
                            setBackgroundColor(android.graphics.Color.BLACK)

                            val videoOptJs = """
                                (function() {
                                    try {
                                        if (!window.__localcastKeyHook) {
                                            window.__localcastKeyHook = true;
                                            window.addEventListener('keydown', function(e) {
                                                var t = e.target;
                                                var tag = (t && t.tagName) ? t.tagName.toUpperCase() : '';
                                                var isEditable = tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || (t && t.isContentEditable);
                                                if (isEditable || e.keyCode === 13) return;
                                                if ([37, 38, 39, 40].indexOf(e.keyCode) > -1) {
                                                    e.stopImmediatePropagation();
                                                }
                                            }, true);
                                        }
                                        function lcGetVideoUrl(el) {
                                            try {
                                                var v = (el && el.tagName === 'VIDEO') ? el : (el && el.querySelector ? el.querySelector('video') : null);
                                                if (!v) v = document.querySelector('video');
                                                if (!v) return { url: '', pos: 0 };
                                                var src = v.currentSrc || v.src || '';
                                                if (!src) { var s = v.querySelector('source[src]'); if (s) src = s.src || ''; }
                                                return { url: src, pos: Math.floor((v.currentTime || 0) * 1000) };
                                            } catch (_) { return { url: '', pos: 0 }; }
                                        }
                                        function lcTryOpenNative(el) {
                                            if (!window.LocalCastVideoBridge) return false;
                                            var info = lcGetVideoUrl(el);
                                            if (info.url && /^https?:\/\//i.test(info.url)) {
                                                window.LocalCastVideoBridge.openVideoIfPossible(info.url, info.pos);
                                                return true;
                                            }
                                            if (window.LocalCastVideoBridge.hasCapturedStream && window.LocalCastVideoBridge.hasCapturedStream()) {
                                                window.LocalCastVideoBridge.openVideoIfPossible('', info.pos);
                                                return true;
                                            }
                                            return false;
                                        }
                                        if (HTMLVideoElement && HTMLVideoElement.prototype && !HTMLVideoElement.prototype.__lcFsPatched) {
                                            HTMLVideoElement.prototype.__lcFsPatched = true;
                                            HTMLVideoElement.prototype.webkitEnterFullscreen = function() {
                                                if (lcTryOpenNative(this)) return;
                                            };
                                            document.addEventListener('play', function(e) {
                                                var info = lcGetVideoUrl(e.target);
                                                if (window.LocalCastVideoBridge && info.url) {
                                                    window.LocalCastVideoBridge.reportVideoUrl(info.url);
                                                }
                                            }, true);
                                        }
                                        if (Element && Element.prototype && !Element.prototype.__lcAllFsPatched) {
                                            Element.prototype.__lcAllFsPatched = true;
                                            ['requestFullscreen', 'webkitRequestFullscreen', 'mozRequestFullScreen', 'msRequestFullscreen'].forEach(function(fn) {
                                                var orig = Element.prototype[fn];
                                                if (typeof orig === 'function') {
                                                    Element.prototype[fn] = function() {
                                                        if (lcTryOpenNative(this)) {
                                                            return (fn === 'requestFullscreen' && window.Promise) ? Promise.resolve() : undefined;
                                                        }
                                                        return orig.apply(this, arguments);
                                                    };
                                                }
                                            });
                                        }
                                        if (!window.__lcFsChangeHooked) {
                                            window.__lcFsChangeHooked = true;
                                            ['fullscreenchange', 'webkitfullscreenchange', 'mozfullscreenchange'].forEach(function(ev) {
                                                document.addEventListener(ev, function() {
                                                    var fsEl = document.fullscreenElement || document.webkitFullscreenElement || document.mozFullScreenElement;
                                                    if (fsEl && lcTryOpenNative(fsEl)) {
                                                        try {
                                                            if (document.exitFullscreen) document.exitFullscreen();
                                                            else if (document.webkitExitFullscreen) document.webkitExitFullscreen();
                                                        } catch (_) {}
                                                    }
                                                }, true);
                                            });
                                        }
                                        function fixIframes() {
                                            var ifs = document.querySelectorAll('iframe');
                                            var maxIf = Math.min(ifs.length, 40);
                                            for (var i = 0; i < maxIf; i++) {
                                                var f = ifs[i];
                                                if (f.getAttribute('allowfullscreen') !== 'true') {
                                                    f.setAttribute('allowfullscreen', 'true');
                                                }
                                                if (f.getAttribute('webkitallowfullscreen') !== 'true') {
                                                    f.setAttribute('webkitallowfullscreen', 'true');
                                                }
                                                if (f.getAttribute('mozallowfullscreen') !== 'true') {
                                                    f.setAttribute('mozallowfullscreen', 'true');
                                                }
                                                var allowVal = 'fullscreen *; autoplay *; encrypted-media *; picture-in-picture *';
                                                if (f.getAttribute('allow') !== allowVal) {
                                                    f.setAttribute('allow', allowVal);
                                                }
                                            }
                                        }
                                        fixIframes();
                                        if (!window.__localcastIfObs && window.MutationObserver && document.documentElement) {
                                            window.__localcastIfObs = new MutationObserver(function() {
                                                if (window.__localcastIfTimer) return;
                                                window.__localcastIfTimer = setTimeout(function() {
                                                    window.__localcastIfTimer = null;
                                                    fixIframes();
                                                }, 400);
                                            });
                                            window.__localcastIfObs.observe(document.documentElement, { childList: true, subtree: true });
                                        }
                                        function applyResponsiveViewport() {
                                            var vp = document.querySelector('meta[name="viewport"]');
                                            var sw = Math.max(
                                                document.documentElement ? document.documentElement.scrollWidth : 0,
                                                document.body ? document.body.scrollWidth : 0
                                            );
                                            var iw = window.innerWidth || screen.width || 1280;
                                            var content = 'width=device-width, initial-scale=1.0, minimum-scale=0.35, maximum-scale=5.0, viewport-fit=cover';
                                            if (!vp) {
                                                vp = document.createElement('meta');
                                                vp.name = 'viewport';
                                                vp.content = content;
                                                document.head && document.head.appendChild(vp);
                                            } else if (/width=\s*\d{3,}/i.test(vp.content || '') || sw > iw + 40) {
                                                var fitScale = Math.max(0.35, Math.min(1.0, iw / Math.max(sw, 1))).toFixed(3);
                                                vp.content = 'width=device-width, initial-scale=' + fitScale + ', minimum-scale=0.35, maximum-scale=5.0, viewport-fit=cover';
                                            }
                                        }
                                        applyResponsiveViewport();
                                        setTimeout(applyResponsiveViewport, 900);
                                        if (!document.getElementById('localcast-tv-opt')) {
                                            var st = document.createElement('style');
                                            st.id = 'localcast-tv-opt';
                                            st.innerHTML =
                                                'html, body { overscroll-behavior: none !important; }' +
                                                'video { width: 100% !important; height: auto !important; max-width: 100vw !important; max-height: 100vh !important; object-fit: contain !important; background: #000 !important; }' +
                                                'iframe { max-width: 100vw !important; }' +
                                                ':fullscreen, :-webkit-full-screen, video:fullscreen, video:-webkit-full-screen, iframe:fullscreen, iframe:-webkit-full-screen {' +
                                                '  width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important;' +
                                                '  object-fit: contain !important; background: #000 !important; position: fixed !important;' +
                                                '  top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; z-index: 2147483647 !important;' +
                                                '}';
                                            document.head && document.head.appendChild(st);
                                        }
                                    } catch (err) {}
                                })();
                            """.trimIndent()

                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    return try {
                                        if (isWebViewDestroyed.get()) return null
                                        val reqUrl = request?.url?.toString()
                                        if (adBlockerEnabledRef.get() &&
                                            BrowserAdBlocker.shouldBlockRequest(reqUrl, request?.isForMainFrame == true)
                                        ) {
                                            blockedAdsCounterRef.incrementAndGet()
                                            scheduleBlockedAdsFlush()
                                            return if (request?.isForMainFrame == true) {
                                                recordBlockedPopup(
                                                    runCatching { request.url?.host.orEmpty() }.getOrDefault("ad page"),
                                                    view
                                                )
                                                BrowserAdBlocker.buildBlockedMainFrameResponse(reqUrl)
                                            } else {
                                                BrowserAdBlocker.buildBlockedResponse(reqUrl)
                                            }
                                        }
                                        if (!reqUrl.isNullOrBlank() && isDirectPlayableMediaUrl(reqUrl)) {
                                            val hdrs = request?.requestHeaders.orEmpty()
                                            val ref = hdrs["Referer"] ?: hdrs["referer"] ?: capturedPageUrlRef.get().orEmpty()
                                            val org = hdrs["Origin"] ?: hdrs["origin"] ?: runCatching {
                                                val u = android.net.Uri.parse(ref)
                                                "${u.scheme}://${u.host}"
                                            }.getOrDefault("")
                                            val ua = hdrs["User-Agent"] ?: hdrs["user-agent"] ?: ""
                                            captureStreamIfBetter(
                                                BrowserVideoLaunchRequest(
                                                    url = reqUrl,
                                                    title = capturedPageTitleRef.get().orEmpty().ifBlank { "Video" },
                                                    referer = ref,
                                                    origin = org,
                                                    userAgent = ua
                                                ),
                                                view
                                            )
                                        }
                                        super.shouldInterceptRequest(view, request)
                                    } catch (_: Throwable) {
                                        null
                                    }
                                }

                                override fun onLoadResource(view: WebView?, url: String?) {
                                    try {
                                        super.onLoadResource(view, url)
                                        if (!isWebViewDestroyed.get() && !url.isNullOrBlank() && isDirectPlayableMediaUrl(url)) {
                                            val page = capturedPageUrlRef.get().orEmpty()
                                            captureStreamIfBetter(
                                                BrowserVideoLaunchRequest(
                                                    url = url,
                                                    title = capturedPageTitleRef.get().orEmpty().ifBlank { "Video" },
                                                    referer = page,
                                                    origin = runCatching {
                                                        val u = android.net.Uri.parse(page)
                                                        "${u.scheme}://${u.host}"
                                                    }.getOrDefault(""),
                                                    userAgent = runCatching { view?.settings?.userAgentString.orEmpty() }.getOrDefault("")
                                                ),
                                                view
                                            )
                                        }
                                    } catch (_: Throwable) {}
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    if (isWebViewDestroyed.get()) return
                                    isLoading = true
                                    rendererCrashed = false
                                    isVideoExpanded = false
                                    smoothScrollPendingPx[0] = 0f
                                    smoothScrollSubPx[0] = 0f
                                    pendingJsScrollDelta[0] = 0f
                                    capturedStreamRef.set(null)
                                    hasCapturedStream = false
                                    blockedAdsCounterRef.set(0)
                                    blockedAdsCount = 0
                                    shieldStageThisLoad.set(0)
                                    videoOptInjectedThisLoad.set(false)
                                    url?.let {
                                        currentUrlInput = it
                                        capturedPageUrlRef.set(it)
                                        // Auto-hide bookmarks bar on external sites to give videos full TV height
                                        if (isTv && !it.contains("google.com", ignoreCase = true)) {
                                            showBookmarksRow = false
                                        }
                                    }
                                    if (adBlockerEnabledRef.get()) {
                                        safeEvaluateJs(view, BrowserAdBlocker.BRAVE_SHIELD_JS)
                                    }
                                    canGoBack = runCatching { canGoBack() }.getOrDefault(false)
                                    canGoForward = runCatching { canGoForward() }.getOrDefault(false)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    if (isWebViewDestroyed.get()) return
                                    isLoading = false
                                    url?.let {
                                        currentUrlInput = it
                                        capturedPageUrlRef.set(it)
                                    }
                                    pageTitle = runCatching { title }.getOrNull() ?: "Google Browser"
                                    capturedPageTitleRef.set(pageTitle)
                                    canGoBack = runCatching { canGoBack() }.getOrDefault(false)
                                    canGoForward = runCatching { canGoForward() }.getOrDefault(false)
                                    view?.let { wv ->
                                        if (adBlockerEnabledRef.get()) {
                                            blockedAdsCount = blockedAdsCounterRef.get()
                                            safeEvaluateJs(wv, BrowserAdBlocker.BRAVE_SHIELD_JS)
                                            mainHandler.postDelayed({
                                                if (!isWebViewDestroyed.get() && adBlockerEnabledRef.get()) {
                                                    safeEvaluateJs(wv, BrowserAdBlocker.BRAVE_SHIELD_JS)
                                                    blockedAdsCount = blockedAdsCounterRef.get()
                                                }
                                            }, 1000L)
                                        }
                                        safeEvaluateJs(wv, videoOptJs)
                                        mainHandler.postDelayed({
                                            if (!isWebViewDestroyed.get()) safeEvaluateJs(wv, videoOptJs)
                                        }, 1400L)
                                    }
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    return try {
                                        val uri = request?.url ?: return false
                                        val scheme = uri.scheme?.lowercase() ?: ""
                                        if (scheme == "http" || scheme == "https") {
                                            if (adBlockerEnabledRef.get()) {
                                                val blockedHost = BrowserAdBlocker.shouldBlockNavigation(
                                                    targetUrl = uri.toString(),
                                                    currentPageUrl = capturedPageUrlRef.get(),
                                                    hasGesture = request.hasGesture(),
                                                    isRedirect = request.isRedirect
                                                )
                                                if (blockedHost != null) {
                                                    recordBlockedPopup(blockedHost, view)
                                                    return true
                                                }
                                            }
                                            false
                                        } else {
                                            if (adBlockerEnabledRef.get() && scheme.isNotEmpty()) {
                                                recordBlockedPopup("$scheme redirect", view)
                                            }
                                            true
                                        }
                                    } catch (_: Throwable) {
                                        true
                                    }
                                }

                                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                    }
                                }

                                override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                                    isWebViewDestroyed.set(true)
                                    destroyWebViewSafely(view)
                                    mainHandler.post {
                                        webViewInstance = null
                                        isLoading = false
                                        rendererCrashed = true
                                    }
                                    return true
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onCreateWindow(
                                    view: WebView?,
                                    isDialog: Boolean,
                                    isUserGesture: Boolean,
                                    resultMsg: android.os.Message?
                                ): Boolean {
                                    return try {
                                        if (adBlockerEnabledRef.get()) {
                                            recordBlockedPopup("popup", view)
                                            return false
                                        }
                                        // NEVER assign transport.webView = view (the same WebView) — Chromium crashes natively!
                                        // Use a lightweight throwaway WebView to catch the target URL and open it safely in the main tab.
                                        val transport = resultMsg?.obj as? WebView.WebViewTransport
                                        if (transport != null && view != null && !isWebViewDestroyed.get()) {
                                            val tempWebView = WebView(view.context).apply {
                                                settings.javaScriptEnabled = false
                                                val cleaned = AtomicBoolean(false)
                                                fun cleanupTemp() {
                                                    if (cleaned.compareAndSet(false, true)) {
                                                        try {
                                                            stopLoading()
                                                            destroy()
                                                        } catch (_: Throwable) {}
                                                    }
                                                }
                                                webViewClient = object : WebViewClient() {
                                                    override fun shouldOverrideUrlLoading(
                                                        tempView: WebView?,
                                                        request: WebResourceRequest?
                                                    ): Boolean {
                                                        val target = request?.url?.toString()
                                                        if (!target.isNullOrBlank() && !isWebViewDestroyed.get()) {
                                                            val scheme = request.url?.scheme?.lowercase()
                                                            if (scheme == "http" || scheme == "https") {
                                                                mainHandler.post {
                                                                    if (!isWebViewDestroyed.get()) {
                                                                        try { view.loadUrl(target) } catch (_: Throwable) {}
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        mainHandler.post { cleanupTemp() }
                                                        return true
                                                    }
                                                }
                                                mainHandler.postDelayed({ cleanupTemp() }, 3000L)
                                            }
                                            transport.webView = tempWebView
                                            resultMsg.sendToTarget()
                                            true
                                        } else {
                                            false
                                        }
                                    } catch (_: Throwable) {
                                        false
                                    }
                                }

                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    if (isWebViewDestroyed.get()) return
                                    loadProgress = newProgress
                                    if (adBlockerEnabledRef.get()) {
                                        val nextStage = when {
                                            newProgress >= 85 -> 4
                                            newProgress >= 55 -> 3
                                            newProgress >= 25 -> 2
                                            newProgress >= 5 -> 1
                                            else -> 0
                                        }
                                        val prevStage = shieldStageThisLoad.get()
                                        if (nextStage > prevStage && shieldStageThisLoad.compareAndSet(prevStage, nextStage)) {
                                            safeEvaluateJs(view, BrowserAdBlocker.BRAVE_SHIELD_JS)
                                        }
                                    }
                                    if (newProgress >= 75 && videoOptInjectedThisLoad.compareAndSet(false, true)) {
                                        safeEvaluateJs(view, videoOptJs)
                                    }
                                }

                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    super.onReceivedTitle(view, title)
                                    if (isWebViewDestroyed.get()) return
                                    title?.let {
                                        pageTitle = it
                                        capturedPageTitleRef.set(it)
                                    }
                                }

                                override fun getDefaultVideoPoster(): Bitmap? {
                                    return try {
                                        Bitmap.createBitmap(1, 1, Bitmap.Config.RGB_565).apply {
                                            eraseColor(android.graphics.Color.BLACK)
                                        }
                                    } catch (_: Throwable) {
                                        null
                                    }
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (view == null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    // TV Bro behavior: if we captured the real .m3u8/.mp4 stream URL,
                                    // launch our crisp dedicated fullscreen ExoPlayer instead of the cramped WebView player!
                                    val captured = capturedStreamRef.get()
                                    if (captured != null && isDirectPlayableMediaUrl(captured.url)) {
                                        try { callback?.onCustomViewHidden() } catch (_: Throwable) {}
                                        openNativeFullscreenPlayer(captured)
                                        return
                                    }
                                    if (customVideoView != null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    view.keepScreenOn = true
                                    view.layoutParams = FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    customViewCallback = callback
                                    customVideoView = view
                                    isFullscreen = true
                                    isPanelDpadMode = false
                                    hoveredTargetId = null
                                    val hostActivity = findActivity(context)
                                    if (!isTv) {
                                        hostActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    }
                                    // Attach directly to window.decorView (official Chromium Android WebView fullscreen pattern)
                                    // so hardware SurfaceView/TextureView fills 100% of the TV screen cleanly without Compose clipping!
                                    val decor = hostActivity?.window?.decorView as? FrameLayout
                                    if (decor != null) {
                                        val container = FrameLayout(hostActivity).apply {
                                            setBackgroundColor(android.graphics.Color.BLACK)
                                            keepScreenOn = true
                                            layoutParams = FrameLayout.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                            (view.parent as? ViewGroup)?.removeView(view)
                                            addView(
                                                view,
                                                FrameLayout.LayoutParams(
                                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                                    ViewGroup.LayoutParams.MATCH_PARENT
                                                )
                                            )
                                            // Subtle floating Exit FS pill for touchscreens & clarity
                                            val exitPill = TextView(hostActivity).apply {
                                                text = "✕ Exit FS"
                                                setTextColor(android.graphics.Color.WHITE)
                                                textSize = 12f
                                                setPadding(28, 14, 28, 14)
                                                background = GradientDrawable().apply {
                                                    setColor(android.graphics.Color.argb(170, 15, 23, 42))
                                                    cornerRadius = 40f
                                                    setStroke(2, android.graphics.Color.argb(150, 56, 189, 248))
                                                }
                                                setOnClickListener { exitHtml5Fullscreen() }
                                            }
                                            addView(
                                                exitPill,
                                                FrameLayout.LayoutParams(
                                                    ViewGroup.LayoutParams.WRAP_CONTENT,
                                                    ViewGroup.LayoutParams.WRAP_CONTENT,
                                                    Gravity.TOP or Gravity.END
                                                ).apply {
                                                    topMargin = 32
                                                    rightMargin = 32
                                                }
                                            )
                                        }
                                        decor.addView(container)
                                        customVideoDecorContainer = container
                                    }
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

                        // Intercept Service Worker requests too (stops ads & video ads that bypass WebViewClient!)
                        try {
                            if (WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_BASIC_USAGE) &&
                                WebViewFeature.isFeatureSupported(WebViewFeature.SERVICE_WORKER_SHOULD_INTERCEPT_REQUEST)
                            ) {
                                ServiceWorkerControllerCompat.getInstance().setServiceWorkerClient(
                                    object : ServiceWorkerClientCompat() {
                                        override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse? {
                                            return try {
                                                val reqUrl = request.url?.toString()
                                                if (adBlockerEnabledRef.get() &&
                                                    BrowserAdBlocker.shouldBlockRequest(reqUrl, false)
                                                ) {
                                                    blockedAdsCounterRef.incrementAndGet()
                                                    scheduleBlockedAdsFlush()
                                                    BrowserAdBlocker.buildBlockedResponse(reqUrl)
                                                } else {
                                                    null
                                                }
                                            } catch (_: Throwable) {
                                                null
                                            }
                                        }
                                    }
                                )
                            }
                        } catch (_: Throwable) {}

                        attachOrDetachDocumentStartShield(this, adBlockerEnabledRef.get())
                        BrowserAdBlocker.allowUserTypedUrl(browserUrl)
                        loadUrl(browserUrl)
                        webViewInstance = this
                    }
                },
                update = { view ->
                    if (!isWebViewDestroyed.get()) {
                        webViewInstance = view
                        (view as? TvPointerWebView)?.apply {
                            isMouseMode = showPointerOverlay
                            onDpadKey = { k, e -> handlePointerDpad(k, e) }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            }

            if (rendererCrashed) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "This page ran out of memory on TV",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tap Reload to restore the browser safely.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { recoverFromRendererCrash() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = Color.Black),
                            modifier = Modifier.testTag("browser_crash_reload_btn")
                        ) {
                            Text("Reload page", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

                // Bottom "Show Panel" Bar in Fullscreen mode:
                // Click "Hide Bar" (left of "Show Panel") to shrink it into a dimmed top-left TV app icon so subtitles stay clear.
                val showFullBottomBar = isFullscreen && customVideoView == null && !isBottomBarHidden
                val showMinimizedCornerIcon = isFullscreen && customVideoView == null && isBottomBarHidden

                androidx.compose.animation.AnimatedVisibility(
                    visible = showFullBottomBar,
                    enter = fadeIn(tween(220)) +
                        scaleIn(initialScale = 0.25f, transformOrigin = TransformOrigin(0f, 0f), animationSpec = tween(220)) +
                        slideInVertically(animationSpec = tween(220)) { -it / 2 },
                    exit = fadeOut(tween(200)) +
                        scaleOut(targetScale = 0.18f, transformOrigin = TransformOrigin(0f, 0f), animationSpec = tween(200)) +
                        slideOutVertically(animationSpec = tween(200)) { -it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (isTv) 14.dp else 10.dp)
                ) {
                    val onHideBarClick: () -> Unit = {
                        hoveredTargetId = null
                        isBottomBarHidden = true
                    }
                    val onShowPanelClick: () -> Unit = { openPanelForDpad() }
                    val onFsScrollUp: () -> Unit = { enqueueSmoothScroll(-460f) }
                    val onFsScrollDown: () -> Unit = { enqueueSmoothScroll(460f) }
                    val onFsHome: () -> Unit = {
                        currentUrlInput = "https://www.google.com"
                        viewModel.setBrowserUrl("https://www.google.com")
                        webViewInstance?.loadUrl("https://www.google.com")
                    }
                    TvFullscreenBottomPanelBar(
                        isTv = isTv,
                        hoveredTargetId = hoveredTargetId,
                        hoverTargets = hoverTargets,
                        isVideoExpanded = isVideoExpanded,
                        hasCapturedStream = hasCapturedStream,
                        onHideBar = onHideBarClick,
                        onToggleVideoFullscreen = {
                            if (isVideoExpanded) {
                                toggleForceVideoFullscreen(false)
                            } else {
                                launchBestFullscreenVideo()
                            }
                        },
                        onShowPanel = onShowPanelClick,
                        onScrollUp = onFsScrollUp,
                        onScrollDown = onFsScrollDown,
                        onHome = onFsHome
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showMinimizedCornerIcon,
                    enter = fadeIn(tween(220)) +
                        scaleIn(initialScale = 1.55f, transformOrigin = TransformOrigin(0f, 0f), animationSpec = tween(220)),
                    exit = fadeOut(tween(160)) +
                        scaleOut(targetScale = 0.6f, transformOrigin = TransformOrigin(0f, 0f), animationSpec = tween(160)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = if (isTv) 12.dp else 8.dp, top = if (isTv) 10.dp else 8.dp)
                ) {
                    TvMinimizedBarIcon(
                        isTv = isTv,
                        hoveredTargetId = hoveredTargetId,
                        hoverTargets = hoverTargets,
                        onRestoreBar = {
                            hoveredTargetId = null
                            isBottomBarHidden = false
                        }
                    )
                }

                // Subtle auto-fading chip confirming Brave Shields blocked a popup or betting redirect
                androidx.compose.animation.AnimatedVisibility(
                    visible = blockedPopupToast != null,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(260)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = if (isTv) 12.dp else 8.dp, end = if (isTv) 14.dp else 10.dp)
                ) {
                    Surface(
                        color = DarkSurface.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.border(1.dp, NeonEmerald.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Blocked: ${blockedPopupToast.orEmpty()}",
                                color = TextPrimary,
                                fontSize = if (isTv) 11.sp else 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                            onScrollUp = { enqueueSmoothScroll(-460f) },
                            onScrollDown = { enqueueSmoothScroll(460f) }
                        )
                    }
                }
            }
        }

        // Fallback HTML5 Video Fullscreen Container (only used if decorView attachment was unavailable)
        val fallbackFsView = customVideoView
        if (fallbackFsView != null && customVideoDecorContainer == null) {
            val fsView = fallbackFsView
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

        // TV Bro-style Dedicated Fullscreen ExoPlayer Overlay
        activeNativeVideo?.let { videoReq ->
            BrowserNativeVideoPlayerOverlay(
                request = videoReq,
                isTv = isTv,
                onClose = {
                    activeNativeVideo = null
                    setSystemBarsHidden(isFullscreen)
                    if (isFullscreen && !isPanelDpadMode) {
                        webViewInstance?.requestFocus()
                    }
                },
                onFallbackToWebFullscreen = {
                    activeNativeVideo = null
                    toggleForceVideoFullscreen(true)
                }
            )
        }

        // TV Virtual Mouse Pointer Cursor Overlay (PC-Style Arrow)
        // Automatically hidden when navigating the top panel with D-Pad Left/Right or playing native fullscreen video!
        if (showPointerOverlay) {
            TvMouseCursorOverlay(
                cursorXProvider = { cursorX },
                cursorYProvider = { cursorY },
                isClicking = isClickingAnimation
            )
        }

        // FREE VPN Modal / Dialog (Direct In-App Connect — No External App Required!)
        if (showVpnDialog) {
            FreeVpnDialog(
                viewModel = viewModel,
                isTv = isTv,
                onDismiss = { showVpnDialog = false },
                onConnectedContinue = {
                    showVpnDialog = false
                    // Automatically reload the currently open website through the newly connected country VPN!
                    webViewInstance?.reload()
                    webViewInstance?.requestFocus()
                    try {
                        webViewFocusRequester.requestFocus()
                    } catch (_: Throwable) {}
                }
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

package com.example.localcast.remote

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

enum class DpadDispatchResult {
    HANDLED_BY_GLOBAL_KEY,
    HANDLED_BY_NODE_OR_GESTURE,
    NOT_HANDLED
}

class LocalCastTvAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var currentForegroundPackage: String = ""

    @Volatile
    private var lastFocusedBounds: Rect? = null

    @Volatile
    private var virtualCursorX: Float = -1f

    @Volatile
    private var virtualCursorY: Float = -1f

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isServiceActive.value = true
        Log.i(TAG, "LocalCastTvAccessibilityService connected and ready to control TV system.")
        // Ensure persistent TV Remote HTTP receiver stays active across all apps & TV Home
        if (!LocalCastTvBackgroundService.isRemoteServerAlive) {
            TvBackgroundPermissionManager.startTvBackgroundService(applicationContext)
        }
    }

    @Volatile
    private var lastBlockedNoticeAtMs: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString()?.trim().orEmpty()
            if (pkg.isNotEmpty() && pkg != "com.android.systemui") {
                val shouldBlock = com.example.localcast.admin.TvAppHiderManager.onForegroundPackageChanged(
                    applicationContext,
                    pkg
                )
                if (shouldBlock) {
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    val now = System.currentTimeMillis()
                    if (now - lastBlockedNoticeAtMs > 1800L) {
                        lastBlockedNoticeAtMs = now
                        mainHandler.post {
                            android.widget.Toast.makeText(
                                applicationContext,
                                "This app is hidden in LocalCast",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    return
                }
                if (pkg != currentForegroundPackage) {
                    currentForegroundPackage = pkg
                    lastFocusedBounds = null
                }
            }
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "LocalCastTvAccessibilityService interrupted.")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
        _isServiceActive.value = false
        Log.i(TAG, "LocalCastTvAccessibilityService destroyed.")
    }

    fun isPackageInForeground(packageName: String): Boolean {
        val activePkg = currentForegroundPackage.ifBlank {
            runOnMainSync(200L) {
                getActiveAppRoot()?.packageName?.toString().orEmpty()
            }.orEmpty()
        }
        return activePkg == packageName
    }

    fun getForegroundAppLabel(): String {
        val pkg = currentForegroundPackage.ifBlank {
            runOnMainSync(200L) {
                getActiveAppRoot()?.packageName?.toString().orEmpty()
            }.orEmpty()
        }
        if (pkg.isBlank()) return "Android TV"
        return try {
            val appInfo = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(appInfo)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
        } catch (_: Exception) {
            pkg.substringAfterLast('.')
        }
    }

    fun dispatchBack(): Boolean = runOnMainSync {
        performGlobalAction(GLOBAL_ACTION_BACK)
    } ?: false

    fun dispatchHome(): Boolean = runOnMainSync {
        lastFocusedBounds = null
        performGlobalAction(GLOBAL_ACTION_HOME)
    } ?: false

    fun dispatchRecents(): Boolean = runOnMainSync {
        performGlobalAction(GLOBAL_ACTION_RECENTS)
    } ?: false

    fun dispatchMenu(): Boolean = runOnMainSync {
        if (!performGlobalAction(GLOBAL_ACTION_RECENTS)) {
            performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
        } else {
            true
        }
    } ?: false

    fun dispatchNotifications(): Boolean = runOnMainSync {
        performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
    } ?: false

    fun dispatchPowerDialog(): Boolean = runOnMainSync {
        performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
    } ?: false

    fun dispatchTap(x: Float, y: Float): Boolean = runOnMainSync {
        dispatchTapOnMain(x, y)
    } ?: false

    fun dispatchSwipe(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        durationMs: Long = 180L
    ): Boolean = runOnMainSync {
        dispatchSwipeOnMain(startX, startY, endX, endY, durationMs)
    } ?: false

    fun dispatchMouseMove(dx: Float, dy: Float): Boolean = runOnMainSync {
        val dm = resources.displayMetrics
        if (virtualCursorX < 0f || virtualCursorY < 0f) {
            virtualCursorX = dm.widthPixels / 2f
            virtualCursorY = dm.heightPixels / 2f
        }
        virtualCursorX = (virtualCursorX + dx * 2.2f).coerceIn(10f, (dm.widthPixels - 10).toFloat())
        virtualCursorY = (virtualCursorY + dy * 2.2f).coerceIn(10f, (dm.heightPixels - 10).toFloat())
        true
    } ?: false

    fun dispatchMouseClick(x: Float, y: Float): Boolean = runOnMainSync {
        val targetX = when {
            x > 0f -> x
            virtualCursorX > 0f -> virtualCursorX
            else -> -1f
        }
        val targetY = when {
            y > 0f -> y
            virtualCursorY > 0f -> virtualCursorY
            else -> -1f
        }
        if (targetX > 0f && targetY > 0f) {
            dispatchTapOnMain(targetX, targetY)
        } else {
            dispatchDpadOnMain(TvRemoteAction.DPAD_OK) != DpadDispatchResult.NOT_HANDLED
        }
    } ?: false

    fun dispatchMouseScroll(dx: Float, dy: Float): Boolean = runOnMainSync {
        val dm = resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val cy = dm.heightPixels / 2f
        val stepY = (dm.heightPixels * 0.28f).coerceAtLeast(160f)
        val stepX = (dm.widthPixels * 0.28f).coerceAtLeast(160f)
        when {
            abs(dy) >= abs(dx) && dy > 0f -> dispatchSwipeOnMain(cx, cy + stepY / 2f, cx, cy - stepY / 2f, 180L)
            abs(dy) >= abs(dx) && dy < 0f -> dispatchSwipeOnMain(cx, cy - stepY / 2f, cx, cy + stepY / 2f, 180L)
            dx > 0f -> dispatchSwipeOnMain(cx + stepX / 2f, cy, cx - stepX / 2f, cy, 180L)
            dx < 0f -> dispatchSwipeOnMain(cx - stepX / 2f, cy, cx + stepX / 2f, cy, 180L)
            else -> false
        }
    } ?: false

    /**
     * Universal system-wide Android TV D-Pad navigation across TV Home, Settings,
     * YouTube, Netflix, Prime Video, Browser, and all installed apps:
     * 1. On Android 13+ (API 33+): uses native system GLOBAL_ACTION_DPAD_* (real hardware-equivalent TV D-Pad!).
     * 2. On Android 7-12 (or if global action isn't supported on a custom TV ROM):
     *    a. Multi-window active root lookup (handles TV Home, dialogs, Leanback drawers)
     *    b. Native View focusSearch(FOCUS_UP/DOWN/LEFT/RIGHT)
     *    c. Geometric AOSP-style spatial focus traversal across all visible focusable/clickable tiles
     *    d. Directional scrollable container scrolling (ACTION_SCROLL_UP/DOWN/LEFT/RIGHT & FORWARD/BACKWARD)
     *    e. Click / exact-bounds tap for OK, and gesture swipe fallback for non-accessibility Canvas/WebView apps.
     */
    fun dispatchDpad(direction: TvRemoteAction): DpadDispatchResult {
        return runOnMainSync(700L) {
            dispatchDpadOnMain(direction)
        } ?: DpadDispatchResult.NOT_HANDLED
    }

    private fun dispatchDpadOnMain(direction: TvRemoteAction): DpadDispatchResult {
        // 1. Android 13+ (API 33+) native system D-Pad global actions (works in 100% of TV apps & TV Home!)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val globalAction = when (direction) {
                TvRemoteAction.DPAD_UP -> GLOBAL_ACTION_DPAD_UP
                TvRemoteAction.DPAD_DOWN -> GLOBAL_ACTION_DPAD_DOWN
                TvRemoteAction.DPAD_LEFT -> GLOBAL_ACTION_DPAD_LEFT
                TvRemoteAction.DPAD_RIGHT -> GLOBAL_ACTION_DPAD_RIGHT
                TvRemoteAction.DPAD_OK -> GLOBAL_ACTION_DPAD_CENTER
                else -> -1
            }
            if (globalAction != -1 && performGlobalAction(globalAction)) {
                return DpadDispatchResult.HANDLED_BY_GLOBAL_KEY
            }
        }

        // 2. Smart multi-window node traversal + geometric TV focus finder
        var interactiveCount = 0
        try {
            val root = getActiveAppRoot()
            if (root != null) {
                val allInteractive = mutableListOf<AccessibilityNodeInfo>()
                collectInteractiveNodes(root, allInteractive, maxNodes = 250)
                interactiveCount = allInteractive.size

                val focused = findCurrentFocusedNode(root, allInteractive)

                if (direction == TvRemoteAction.DPAD_OK) {
                    if (focused != null) {
                        if (clickNodeOrParent(focused)) {
                            return DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE
                        }
                        val rect = Rect()
                        focused.getBoundsInScreen(rect)
                        if (!rect.isEmpty && rect.width() > 0 && rect.height() > 0) {
                            if (dispatchTapOnMain(rect.centerX().toFloat(), rect.centerY().toFloat())) {
                                return DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE
                            }
                        }
                    }
                    val dm = resources.displayMetrics
                    val tapOk = dispatchTapOnMain(dm.widthPixels / 2f, dm.heightPixels / 2f)
                    return if (tapOk) DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE else DpadDispatchResult.NOT_HANDLED
                }

                val viewDirection = when (direction) {
                    TvRemoteAction.DPAD_UP -> View.FOCUS_UP
                    TvRemoteAction.DPAD_DOWN -> View.FOCUS_DOWN
                    TvRemoteAction.DPAD_LEFT -> View.FOCUS_LEFT
                    TvRemoteAction.DPAD_RIGHT -> View.FOCUS_RIGHT
                    else -> 0
                }

                if (viewDirection != 0) {
                    // 2a. Try native Android focusSearch first
                    if (focused != null) {
                        val nativeNext = try {
                            focused.focusSearch(viewDirection)
                        } catch (_: Exception) {
                            null
                        }
                        if (nativeNext != null && nativeNext != focused && nativeNext.isVisibleToUser) {
                            if (applyFocusToNode(nativeNext)) {
                                return DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE
                            }
                        }
                    }

                    // 2b. Geometric directional TV focus finder (works on Android TV Home, Leanback, Compose, RecyclerView)
                    if (allInteractive.isNotEmpty()) {
                        val currentRect = Rect()
                        val hasCurrent = if (focused != null) {
                            focused.getBoundsInScreen(currentRect)
                            !currentRect.isEmpty
                        } else if (lastFocusedBounds != null) {
                            currentRect.set(lastFocusedBounds!!)
                            !currentRect.isEmpty
                        } else {
                            false
                        }

                        if (!hasCurrent) {
                            val firstTarget = allInteractive.firstOrNull { it.isFocusable } ?: allInteractive.first()
                            if (applyFocusToNode(firstTarget)) {
                                return DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE
                            }
                        } else {
                            val bestNext = findBestNodeInDirection(currentRect, focused, allInteractive, direction)
                            if (bestNext != null && applyFocusToNode(bestNext)) {
                                return DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE
                            }
                        }
                    }

                    // 2c. Reached viewport edge: scroll the nearest scrollable shelf/list in the requested direction
                    val scrollAnchor = focused ?: root
                    if (tryDirectionalScroll(scrollAnchor, root, direction)) {
                        return DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error in TV accessibility navigation: ${e.message}")
        }

        // 3. Gesture swipe fallback ONLY for Canvas/Cobalt/WebView/Game apps with minimal accessibility nodes
        if (interactiveCount <= 2) {
            val dm = resources.displayMetrics
            val cx = dm.widthPixels / 2f
            val cy = dm.heightPixels / 2f
            val deltaY = (dm.heightPixels * 0.32f).coerceAtLeast(180f)
            val deltaX = (dm.widthPixels * 0.32f).coerceAtLeast(180f)
            val ok = when (direction) {
                TvRemoteAction.DPAD_UP -> dispatchSwipeOnMain(cx, cy - deltaY / 2f, cx, cy + deltaY / 2f, 180L)
                TvRemoteAction.DPAD_DOWN -> dispatchSwipeOnMain(cx, cy + deltaY / 2f, cx, cy - deltaY / 2f, 180L)
                TvRemoteAction.DPAD_LEFT -> dispatchSwipeOnMain(cx - deltaX / 2f, cy, cx + deltaX / 2f, cy, 180L)
                TvRemoteAction.DPAD_RIGHT -> dispatchSwipeOnMain(cx + deltaX / 2f, cy, cx - deltaX / 2f, cy, 180L)
                TvRemoteAction.DPAD_OK -> dispatchTapOnMain(cx, cy)
                else -> false
            }
            return if (ok) DpadDispatchResult.HANDLED_BY_NODE_OR_GESTURE else DpadDispatchResult.NOT_HANDLED
        }

        return DpadDispatchResult.NOT_HANDLED
    }

    /**
     * Injects text directly into currently focused editable field on TV (YouTube search, Play Store, Browser, etc.)
     */
    fun setInputText(text: String): Boolean = runOnMainSync {
        try {
            val root = getActiveAppRoot() ?: return@runOnMainSync false
            val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
                ?: root.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
                ?: findEditableNode(root)
            if (focused != null && focused.isEditable) {
                val args = Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                }
                return@runOnMainSync focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set input text via a11y: ${e.message}")
        }
        false
    } ?: false

    private fun getActiveAppRoot(): AccessibilityNodeInfo? {
        try {
            val windowList = windows
            if (!windowList.isNullOrEmpty()) {
                val focusedAppWindow = windowList.firstOrNull {
                    it.type == AccessibilityWindowInfo.TYPE_APPLICATION && it.isFocused && it.root != null
                }
                if (focusedAppWindow?.root != null) return focusedAppWindow.root

                val activeAppWindow = windowList.firstOrNull {
                    it.type == AccessibilityWindowInfo.TYPE_APPLICATION && it.isActive && it.root != null
                }
                if (activeAppWindow?.root != null) return activeAppWindow.root
            }
        } catch (_: Exception) {
        }
        return rootInActiveWindow
    }

    private fun findCurrentFocusedNode(
        root: AccessibilityNodeInfo,
        allInteractive: List<AccessibilityNodeInfo>
    ): AccessibilityNodeInfo? {
        root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.let { if (it.isVisibleToUser) return it }
        root.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)?.let { if (it.isVisibleToUser) return it }

        // Match last tracked focused tile by screen bounds if app doesn't expose FOCUS_INPUT
        val prevRect = lastFocusedBounds
        if (prevRect != null) {
            val rect = Rect()
            val matched = allInteractive.firstOrNull { node ->
                node.getBoundsInScreen(rect)
                rect == prevRect
            }
            if (matched != null) return matched
        }

        return allInteractive.firstOrNull { it.isFocused }
    }

    private fun collectInteractiveNodes(
        node: AccessibilityNodeInfo,
        out: MutableList<AccessibilityNodeInfo>,
        maxNodes: Int
    ) {
        if (out.size >= maxNodes) return
        if (!node.isVisibleToUser || !node.isEnabled) return

        val rect = Rect()
        node.getBoundsInScreen(rect)
        val hasValidSize = !rect.isEmpty && rect.width() >= 16 && rect.height() >= 16

        if (hasValidSize && (node.isFocusable || node.isClickable) && !node.isScrollable) {
            out.add(node)
        }

        for (i in 0 until node.childCount) {
            if (out.size >= maxNodes) return
            val child = node.getChild(i) ?: continue
            collectInteractiveNodes(child, out, maxNodes)
        }
    }

    private fun findBestNodeInDirection(
        currentRect: Rect,
        currentNode: AccessibilityNodeInfo?,
        candidates: List<AccessibilityNodeInfo>,
        direction: TvRemoteAction
    ): AccessibilityNodeInfo? {
        val curCx = currentRect.centerX()
        val curCy = currentRect.centerY()
        var bestNode: AccessibilityNodeInfo? = null
        var bestScore = Double.MAX_VALUE
        val rect = Rect()

        for (cand in candidates) {
            if (cand == currentNode) continue
            cand.getBoundsInScreen(rect)
            if (rect.isEmpty || rect == currentRect) continue

            val cx = rect.centerX()
            val cy = rect.centerY()
            val dx = cx - curCx
            val dy = cy - curCy

            val inDirection = when (direction) {
                TvRemoteAction.DPAD_UP -> dy < -12
                TvRemoteAction.DPAD_DOWN -> dy > 12
                TvRemoteAction.DPAD_LEFT -> dx < -12
                TvRemoteAction.DPAD_RIGHT -> dx > 12
                else -> false
            }
            if (!inDirection) continue

            val primaryDist: Double
            val crossDist: Double
            val hasCrossOverlap: Boolean

            when (direction) {
                TvRemoteAction.DPAD_UP, TvRemoteAction.DPAD_DOWN -> {
                    primaryDist = abs(dy).toDouble()
                    crossDist = abs(dx).toDouble()
                    hasCrossOverlap = rect.right > currentRect.left && rect.left < currentRect.right
                }
                else -> {
                    primaryDist = abs(dx).toDouble()
                    crossDist = abs(dy).toDouble()
                    hasCrossOverlap = rect.bottom > currentRect.top && rect.top < currentRect.bottom
                }
            }

            // Strongly prefer items aligned in the same TV row/column, matching Android FocusFinder
            val crossWeight = if (hasCrossOverlap) 0.5 else 3.5
            val score = primaryDist + crossDist * crossWeight
            if (score < bestScore) {
                bestScore = score
                bestNode = cand
            }
        }
        return bestNode
    }

    private fun applyFocusToNode(node: AccessibilityNodeInfo): Boolean {
        val rect = Rect()
        node.getBoundsInScreen(rect)
        val focused = node.performAction(AccessibilityNodeInfo.ACTION_FOCUS) ||
            node.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS) ||
            node.performAction(AccessibilityNodeInfo.ACTION_SELECT)
        if (focused && !rect.isEmpty) {
            lastFocusedBounds = Rect(rect)
        }
        return focused
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo): Boolean {
        var cur: AccessibilityNodeInfo? = node
        var depth = 0
        while (cur != null && depth < 6) {
            if (cur.isClickable && cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                return true
            }
            cur = cur.parent
            depth++
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun tryDirectionalScroll(
        anchor: AccessibilityNodeInfo,
        root: AccessibilityNodeInfo,
        direction: TvRemoteAction
    ): Boolean {
        val scrollable = findScrollableParent(anchor) ?: findFirstScrollable(root) ?: return false
        val directionalAction = when (direction) {
            TvRemoteAction.DPAD_UP -> AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_UP.id
            TvRemoteAction.DPAD_DOWN -> AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_DOWN.id
            TvRemoteAction.DPAD_LEFT -> AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_LEFT.id
            TvRemoteAction.DPAD_RIGHT -> AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_RIGHT.id
            else -> 0
        }
        if (directionalAction != 0 && scrollable.performAction(directionalAction)) {
            return true
        }
        val fallbackAction = when (direction) {
            TvRemoteAction.DPAD_UP, TvRemoteAction.DPAD_LEFT -> AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            TvRemoteAction.DPAD_DOWN, TvRemoteAction.DPAD_RIGHT -> AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
            else -> 0
        }
        return fallbackAction != 0 && scrollable.performAction(fallbackAction)
    }

    private fun dispatchTapOnMain(x: Float, y: Float): Boolean {
        return try {
            val path = Path().apply {
                moveTo(x.coerceAtLeast(0f), y.coerceAtLeast(0f))
            }
            val stroke = GestureDescription.StrokeDescription(path, 0L, 50L)
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            dispatchGesture(gesture, null, null)
        } catch (_: Exception) {
            false
        }
    }

    private fun dispatchSwipeOnMain(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        durationMs: Long
    ): Boolean {
        return try {
            val path = Path().apply {
                moveTo(startX, startY)
                lineTo(endX, endY)
            }
            val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs.coerceAtLeast(50L))
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            dispatchGesture(gesture, null, null)
        } catch (_: Exception) {
            false
        }
    }

    private fun findEditableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable && node.isVisibleToUser) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findEditableNode(child)
            if (found != null) return found
        }
        return null
    }

    private fun findScrollableParent(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isScrollable) return current
            current = current.parent
        }
        return null
    }

    private fun findFirstScrollable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isScrollable && node.isVisibleToUser) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findFirstScrollable(child)
            if (found != null) return found
        }
        return null
    }

    private fun <T> runOnMainSync(timeoutMs: Long = 500L, block: () -> T): T? {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            return try {
                block()
            } catch (_: Exception) {
                null
            }
        }
        val result = AtomicReference<T?>(null)
        val latch = CountDownLatch(1)
        mainHandler.post {
            try {
                result.set(block())
            } catch (e: Exception) {
                Log.w(TAG, "Main thread a11y action failed: ${e.message}")
            } finally {
                latch.countDown()
            }
        }
        latch.await(timeoutMs, TimeUnit.MILLISECONDS)
        return result.get()
    }

    companion object {
        private const val TAG = "TvAccessibilityService"
        var instance: LocalCastTvAccessibilityService? = null
            private set

        private val _isServiceActive = MutableStateFlow(false)
        val isServiceActive = _isServiceActive.asStateFlow()

        val isRunning: Boolean
            get() = instance != null
    }
}

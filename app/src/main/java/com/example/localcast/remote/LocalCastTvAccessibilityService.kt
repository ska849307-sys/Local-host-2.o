package com.example.localcast.remote

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalCastTvAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isServiceActive.value = true
        Log.i(TAG, "LocalCastTvAccessibilityService connected and ready to control TV system.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Window state monitoring if needed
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

    fun dispatchBack(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    fun dispatchHome(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }

    fun dispatchRecents(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_RECENTS)
    }

    fun dispatchNotifications(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
    }

    fun dispatchPowerDialog(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_POWER_DIALOG)
    }

    fun dispatchTap(x: Float, y: Float): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val path = Path().apply {
            moveTo(x.coerceAtLeast(0f), y.coerceAtLeast(0f))
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 50L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun dispatchSwipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long = 180L): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs.coerceAtLeast(50L))
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    /**
     * Universal D-Pad navigation for Android TV & apps (YouTube, Netflix, Browser, etc.)
     * 1. First tries AccessibilityNodeInfo focus traversal & click
     * 2. Tries scroll action on scrollable parents
     * 3. Falls back to screen coordinates tap or smooth directional gesture swipe
     */
    fun dispatchDpad(direction: TvRemoteAction): Boolean {
        try {
            val root = rootInActiveWindow
            if (root != null) {
                val focused = root.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT)
                    ?: root.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
                    ?: findInteractiveNode(root)

                when (direction) {
                    TvRemoteAction.DPAD_OK -> {
                        if (focused != null) {
                            if (focused.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK)) {
                                return true
                            }
                            val rect = android.graphics.Rect()
                            focused.getBoundsInScreen(rect)
                            if (!rect.isEmpty && rect.width() > 0 && rect.height() > 0) {
                                return dispatchTap(rect.centerX().toFloat(), rect.centerY().toFloat())
                            }
                        }
                        val dm = resources.displayMetrics
                        return dispatchTap(dm.widthPixels / 2f, dm.heightPixels / 2f)
                    }

                    TvRemoteAction.DPAD_UP -> {
                        if (focused != null) {
                            val next = focused.focusSearch(android.view.View.FOCUS_UP)
                            if (next != null && next != focused) {
                                if (next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_FOCUS) ||
                                    next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)) {
                                    return true
                                }
                            }
                            if (focused.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
                                return true
                            }
                            findScrollableParent(focused)?.let {
                                if (it.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
                                    return true
                                }
                            }
                        }
                    }

                    TvRemoteAction.DPAD_DOWN -> {
                        if (focused != null) {
                            val next = focused.focusSearch(android.view.View.FOCUS_DOWN)
                            if (next != null && next != focused) {
                                if (next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_FOCUS) ||
                                    next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)) {
                                    return true
                                }
                            }
                            if (focused.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) {
                                return true
                            }
                            findScrollableParent(focused)?.let {
                                if (it.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) {
                                    return true
                                }
                            }
                        }
                    }

                    TvRemoteAction.DPAD_LEFT -> {
                        if (focused != null) {
                            val next = focused.focusSearch(android.view.View.FOCUS_LEFT)
                            if (next != null && next != focused) {
                                if (next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_FOCUS) ||
                                    next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)) {
                                    return true
                                }
                            }
                        }
                    }

                    TvRemoteAction.DPAD_RIGHT -> {
                        if (focused != null) {
                            val next = focused.focusSearch(android.view.View.FOCUS_RIGHT)
                            if (next != null && next != focused) {
                                if (next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_FOCUS) ||
                                    next.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)) {
                                    return true
                                }
                            }
                        }
                    }

                    else -> {}
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error in node traversal: ${e.message}")
        }

        // Gesture swipe fallback for directional movement across any TV app or web view
        val dm = resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val cy = dm.heightPixels / 2f
        val deltaY = (dm.heightPixels * 0.35f).coerceAtLeast(200f)
        val deltaX = (dm.widthPixels * 0.35f).coerceAtLeast(200f)

        return when (direction) {
            TvRemoteAction.DPAD_UP -> dispatchSwipe(cx, cy - deltaY / 2, cx, cy + deltaY / 2, 180L)
            TvRemoteAction.DPAD_DOWN -> dispatchSwipe(cx, cy + deltaY / 2, cx, cy - deltaY / 2, 180L)
            TvRemoteAction.DPAD_LEFT -> dispatchSwipe(cx - deltaX / 2, cy, cx + deltaX / 2, cy, 180L)
            TvRemoteAction.DPAD_RIGHT -> dispatchSwipe(cx + deltaX / 2, cy, cx - deltaX / 2, cy, 180L)
            TvRemoteAction.DPAD_OK -> dispatchTap(cx, cy)
            else -> false
        }
    }

    fun dispatchDpadKeySwipe(direction: TvRemoteAction, screenW: Float = 1920f, screenH: Float = 1080f): Boolean {
        return dispatchDpad(direction)
    }

    /**
     * Injects text directly into currently focused editable field on TV
     */
    fun setInputText(text: String): Boolean {
        try {
            val root = rootInActiveWindow ?: return false
            val focused = root.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT)
                ?: root.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
            if (focused != null && focused.isEditable) {
                val args = android.os.Bundle().apply {
                    putCharSequence(android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                }
                return focused.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set input text via a11y: ${e.message}")
        }
        return false
    }

    private fun findInteractiveNode(node: android.view.accessibility.AccessibilityNodeInfo): android.view.accessibility.AccessibilityNodeInfo? {
        if (node.isClickable || node.isFocusable) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findInteractiveNode(child)
            if (found != null) return found
        }
        return null
    }

    private fun findScrollableParent(node: android.view.accessibility.AccessibilityNodeInfo): android.view.accessibility.AccessibilityNodeInfo? {
        var current: android.view.accessibility.AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isScrollable) return current
            current = current.parent
        }
        return null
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

package com.example.localcast.remote

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Virtual PSP / Gamepad InputMethodService for Android TV.
 *
 * On non-rooted Android TV devices, `InputMethodService.currentInputConnection.sendKeyEvent()`
 * is the official Android SDK mechanism that delivers real `KeyEvent.ACTION_DOWN` and
 * `KeyEvent.ACTION_UP` gamepad & keyboard keycodes (`KEYCODE_BUTTON_A/B/X/Y/L1/R1/L2/R2/SELECT/START`,
 * `KEYCODE_DPAD_*`, `KEYCODE_W/A/S/D`) directly into foreground apps such as PPSSPP Emulator
 * (both during Control Mapping and live gameplay) without needing root or `INJECT_EVENTS`.
 */
class LocalCastGamepadImeService : InputMethodService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val activeDownTimes = HashMap<Int, Long>()
    private val activeSources = HashMap<Int, Int>()

    override fun onCreate() {
        super.onCreate()
        instance = this
        _isImeRunning.value = true
        Log.i(TAG, "LocalCastGamepadImeService created and ready for PPSSPP/TV Gamepad input.")
        if (!LocalCastTvBackgroundService.isRemoteServerAlive) {
            TvBackgroundPermissionManager.startTvBackgroundService(applicationContext)
        }
    }

    override fun onBindInput() {
        super.onBindInput()
        instance = this
        _isImeRunning.value = true
        Log.d(TAG, "LocalCastGamepadImeService bound to window input.")
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        instance = this
        _isImeRunning.value = true
        _hasInputConnection.value = currentInputConnection != null
        Log.d(
            TAG,
            "onStartInput: pkg=${attribute?.packageName ?: "unknown"}, inputType=${attribute?.inputType ?: 0}, hasIC=${currentInputConnection != null}"
        )
    }

    override fun onFinishInput() {
        releaseAllHeldKeysOnMain()
        _hasInputConnection.value = false
        super.onFinishInput()
    }

    override fun onDestroy() {
        releaseAllHeldKeysOnMain()
        if (instance === this) {
            instance = null
        }
        _isImeRunning.value = false
        _hasInputConnection.value = false
        Log.i(TAG, "LocalCastGamepadImeService destroyed.")
        super.onDestroy()
    }

    /**
     * Never display a soft keyboard overlay over Android TV games / PPSSPP.
     */
    override fun onEvaluateInputViewShown(): Boolean {
        return false
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        return false
    }

    override fun onCreateInputView(): View? {
        return null
    }

    fun isReadyForKeyEvents(): Boolean {
        return runOnMainSync(250L) {
            currentInputConnection != null
        }
    }

    /**
     * Dispatches a real Android KeyEvent (`DOWN`, `UP`, or `TAP`) to the active foreground app (e.g. PPSSPP).
     * Returns true if delivered to a live InputConnection.
     */
    fun dispatchGamepadKey(
        keyCode: Int,
        eventType: TvRemoteEventType = TvRemoteEventType.TAP,
        source: Int = InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_KEYBOARD
    ): Boolean {
        return runOnMainSync(350L) {
            val ic = currentInputConnection
            if (ic == null) {
                Log.w(TAG, "Cannot dispatch keyCode=$keyCode ($eventType): currentInputConnection is null")
                _hasInputConnection.value = false
                return@runOnMainSync false
            }
            _hasInputConnection.value = true

            when (eventType) {
                TvRemoteEventType.DOWN -> sendKeyDownOnMain(ic, keyCode, source)
                TvRemoteEventType.UP -> sendKeyUpOnMain(ic, keyCode, source)
                TvRemoteEventType.TAP -> {
                    val downOk = sendKeyDownOnMain(ic, keyCode, source)
                    // Hold for 48ms (~3 frames at 60fps) so emulators like PPSSPP never miss quick taps
                    mainHandler.postDelayed({
                        val upIc = currentInputConnection ?: ic
                        sendKeyUpOnMain(upIc, keyCode, source)
                    }, TAP_HOLD_DURATION_MS)
                    downOk
                }
            }
        }
    }

    fun releaseAllHeldKeys(): Boolean {
        return runOnMainSync(250L) {
            releaseAllHeldKeysOnMain()
            true
        }
    }

    fun commitInputText(text: String): Boolean {
        if (text.isEmpty()) return false
        return runOnMainSync(300L) {
            val ic = currentInputConnection ?: return@runOnMainSync false
            ic.commitText(text, 1)
        }
    }

    private fun sendKeyDownOnMain(
        ic: android.view.inputmethod.InputConnection,
        keyCode: Int,
        source: Int
    ): Boolean {
        val now = SystemClock.uptimeMillis()
        val existingDown = activeDownTimes[keyCode]
        val downTime = existingDown ?: now
        val repeatCount = if (existingDown != null) 1 else 0
        activeDownTimes[keyCode] = downTime
        activeSources[keyCode] = source

        val event = KeyEvent(
            downTime,
            now,
            KeyEvent.ACTION_DOWN,
            keyCode,
            repeatCount,
            0,
            KeyCharacterMap.VIRTUAL_KEYBOARD,
            0,
            KeyEvent.FLAG_KEEP_TOUCH_MODE,
            source
        )
        val sent = try {
            ic.sendKeyEvent(event)
        } catch (e: Exception) {
            Log.w(TAG, "sendKeyEvent(DOWN, $keyCode) failed: ${e.message}")
            false
        }
        Log.d(TAG, "Gamepad IME DOWN keyCode=$keyCode (${KeyEvent.keyCodeToString(keyCode)}) sent=$sent")
        return sent
    }

    private fun sendKeyUpOnMain(
        ic: android.view.inputmethod.InputConnection,
        keyCode: Int,
        source: Int
    ): Boolean {
        val now = SystemClock.uptimeMillis()
        val downTime = activeDownTimes.remove(keyCode) ?: now
        val effectiveSource = activeSources.remove(keyCode) ?: source

        val event = KeyEvent(
            downTime,
            now,
            KeyEvent.ACTION_UP,
            keyCode,
            0,
            0,
            KeyCharacterMap.VIRTUAL_KEYBOARD,
            0,
            KeyEvent.FLAG_KEEP_TOUCH_MODE,
            effectiveSource
        )
        val sent = try {
            ic.sendKeyEvent(event)
        } catch (e: Exception) {
            Log.w(TAG, "sendKeyEvent(UP, $keyCode) failed: ${e.message}")
            false
        }
        Log.d(TAG, "Gamepad IME UP keyCode=$keyCode (${KeyEvent.keyCodeToString(keyCode)}) sent=$sent")
        return sent
    }

    private fun releaseAllHeldKeysOnMain() {
        val ic = currentInputConnection
        if (ic != null && activeDownTimes.isNotEmpty()) {
            val keysToRelease = activeDownTimes.keys.toList()
            for (keyCode in keysToRelease) {
                val src = activeSources[keyCode] ?: (InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_KEYBOARD)
                sendKeyUpOnMain(ic, keyCode, src)
            }
        }
        activeDownTimes.clear()
        activeSources.clear()
    }

    private fun runOnMainSync(timeoutMs: Long, block: () -> Boolean): Boolean {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            return try {
                block()
            } catch (e: Exception) {
                Log.w(TAG, "Main thread gamepad IME op failed: ${e.message}")
                false
            }
        }
        val result = AtomicBoolean(false)
        val latch = CountDownLatch(1)
        mainHandler.post {
            try {
                result.set(block())
            } catch (e: Exception) {
                Log.w(TAG, "Posted gamepad IME op failed: ${e.message}")
            } finally {
                latch.countDown()
            }
        }
        latch.await(timeoutMs, TimeUnit.MILLISECONDS)
        return result.get()
    }

    companion object {
        private const val TAG = "LocalCastGamepadIme"
        private const val TAP_HOLD_DURATION_MS = 48L

        @Volatile
        var instance: LocalCastGamepadImeService? = null
            private set

        private val _isImeRunning = MutableStateFlow(false)
        val isImeRunning = _isImeRunning.asStateFlow()

        private val _hasInputConnection = MutableStateFlow(false)
        val hasInputConnection = _hasInputConnection.asStateFlow()

        val isRunning: Boolean
            get() = instance != null
    }
}

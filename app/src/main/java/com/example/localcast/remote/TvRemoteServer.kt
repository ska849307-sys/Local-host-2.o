package com.example.localcast.remote

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.localcast.transfer.TvFileTransferHub
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder

import android.view.InputDevice
import android.view.KeyEvent

class TvRemoteServer(
    private val context: Context,
    port: Int = 8088,
    private val onCommandReceived: ((TvRemoteCommand) -> Unit)? = null
) : NanoHTTPD("0.0.0.0", port) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val serverScope = CoroutineScope(Dispatchers.Default)

    init {
        setServerSocketFactory {
            java.net.ServerSocket().apply {
                try {
                    reuseAddress = true
                    receiveBufferSize = 1024 * 1024
                } catch (_: Exception) {}
            }
        }
    }

    private fun dispatchGamepadKeyViaIme(
        keyCode: Int,
        cmd: TvRemoteCommand,
        source: Int = InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_KEYBOARD
    ): Boolean {
        val ime = LocalCastGamepadImeService.instance ?: return false
        return ime.dispatchGamepadKey(keyCode, cmd.eventType, source)
    }

    private val _lastReceivedCommand = MutableStateFlow<TvRemoteCommand?>(null)
    val lastReceivedCommand = _lastReceivedCommand.asStateFlow()

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val method = session.method

        if (method == Method.OPTIONS) {
            val resp = newFixedLengthResponse(Response.Status.OK, "text/plain", "")
            addCors(resp)
            return resp
        }

        return when {
            uri == "/api/v1/tv/ping" -> {
                val resp = newFixedLengthResponse(
                    Response.Status.OK,
                    "application/json",
                    """{"pong":true,"time":${System.currentTimeMillis()},"device":"${Build.MODEL}"}"""
                )
                resp.setKeepAlive(false)
                resp.addHeader("Connection", "close")
                addCors(resp)
                resp
            }

            uri == "/api/v1/tv/status" -> {
                val currentVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
                val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
                val volPercent = if (maxVol > 0) (currentVol * 100) / maxVol else 50

                val a11y = LocalCastTvAccessibilityService.instance
                val imeEnabled = TvBackgroundPermissionManager.isGamepadImeEnabled(context)
                val imeSelected = TvBackgroundPermissionManager.isGamepadImeSelected(context)
                val json = JSONObject().apply {
                    put("deviceName", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
                    put("model", Build.MODEL)
                    put("isBackgroundServiceRunning", LocalCastTvBackgroundService.isRemoteServerAlive)
                    put("isAccessibilityEnabled", LocalCastTvAccessibilityService.isRunning || TvBackgroundPermissionManager.isAccessibilityServiceEnabled(context))
                    put("isAccessibilityServiceRunning", LocalCastTvAccessibilityService.isRunning)
                    put("isBatteryOptimizationIgnored", TvBackgroundPermissionManager.isBatteryOptimizationIgnored(context))
                    put("isGamepadImeEnabled", imeEnabled)
                    put("isGamepadImeSelected", imeSelected)
                    put("hasGamepadInputConnection", LocalCastGamepadImeService.hasInputConnection.value)
                    put("activeApp", a11y?.getForegroundAppLabel() ?: "LocalCast")
                    put("volumePercent", volPercent)
                    put("apiLevel", Build.VERSION.SDK_INT)
                }
                val resp = newFixedLengthResponse(Response.Status.OK, "application/json", json.toString())
                resp.setKeepAlive(false)
                resp.addHeader("Connection", "close")
                addCors(resp)
                resp
            }

            uri == "/api/v1/tv/remote" && method == Method.POST -> {
                val body = HashMap<String, String>()
                try {
                    session.parseBody(body)
                } catch (e: Exception) {
                    Log.w(TAG, "Error parsing body: ${e.message}")
                }
                val postData = body["postData"] ?: ""
                val cmd = TvRemoteCommand.fromJson(postData)
                if (cmd != null) {
                    _lastReceivedCommand.value = cmd
                    executeCommand(cmd)
                    val resp = newFixedLengthResponse(
                        Response.Status.OK,
                        "application/json",
                        """{"success":true,"action":"${cmd.action.code}","eventType":"${cmd.eventType.code}"}"""
                    )
                    resp.setKeepAlive(false)
                    resp.addHeader("Connection", "close")
                    addCors(resp)
                    resp
                } else {
                    Log.w(TAG, "Invalid remote payload received (len=${postData.length})")
                    val resp = newFixedLengthResponse(
                        Response.Status.BAD_REQUEST,
                        "application/json",
                        """{"success":false,"error":"Invalid command payload"}"""
                    )
                    resp.setKeepAlive(false)
                    resp.addHeader("Connection", "close")
                    addCors(resp)
                    resp
                }
            }

            uri == "/api/v1/tv/receive-file" && method == Method.POST -> {
                handleReceiveSharedFile(session)
            }

            uri == "/api/v1/tv/received-files" && method == Method.GET -> {
                val files = TvFileTransferHub.loadReceivedFiles(context)
                val arr = JSONArray()
                files.forEach { f ->
                    arr.put(JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("sizeBytes", f.sizeBytes)
                        put("category", f.category.name)
                        put("savedLocation", f.savedLocationLabel)
                        put("receivedAt", f.receivedAt)
                    })
                }
                val resp = newFixedLengthResponse(Response.Status.OK, "application/json", arr.toString())
                addCors(resp)
                resp
            }

            else -> {
                val resp = newFixedLengthResponse(Response.Status.NOT_FOUND, "application/json", """{"error":"Not Found"}""")
                addCors(resp)
                resp
            }
        }
    }

    private fun handleReceiveSharedFile(session: IHTTPSession): Response {
        val headers = session.headers
        val rawName = headers["x-file-name"] ?: session.parms["name"] ?: "SharedFile_${System.currentTimeMillis()}"
        val decodedName = try {
            URLDecoder.decode(rawName, "UTF-8")
        } catch (_: Exception) {
            rawName
        }
        val rawSender = headers["x-sender-name"] ?: "Mobile Phone"
        val decodedSender = try {
            URLDecoder.decode(rawSender, "UTF-8")
        } catch (_: Exception) {
            rawSender
        }
        val mimeType = headers["x-file-mime"] ?: headers["content-type"] ?: "application/octet-stream"
        val expectedSize = headers["content-length"]?.toLongOrNull()
            ?: headers["x-file-size"]?.toLongOrNull()
            ?: -1L

        val result = TvFileTransferHub.receiveIncomingStream(
            context = context,
            inputStream = session.inputStream,
            rawFileName = decodedName,
            expectedSizeBytes = expectedSize,
            mimeType = mimeType,
            senderName = decodedSender
        )

        val resp = result.fold(
            onSuccess = { saved ->
                val json = JSONObject().apply {
                    put("success", true)
                    put("id", saved.id)
                    put("fileName", saved.name)
                    put("sizeBytes", saved.sizeBytes)
                    put("category", saved.category.name)
                    put("savedLocation", "${saved.savedLocationLabel}/${saved.name}")
                }
                newFixedLengthResponse(Response.Status.OK, "application/json", json.toString())
            },
            onFailure = { err ->
                val json = JSONObject().apply {
                    put("success", false)
                    put("error", err.message ?: "Failed to save file on TV")
                }
                newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json", json.toString())
            }
        )
        resp.setKeepAlive(result.isSuccess && expectedSize > 0L)
        addCors(resp)
        return resp
    }

    private fun executeCommand(cmd: TvRemoteCommand) {
        val a11y = LocalCastTvAccessibilityService.instance

        when (cmd.action) {
            TvRemoteAction.BACK -> {
                val handled = a11y?.dispatchBack() ?: false
                if (!handled) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.HOME -> {
                val handled = a11y?.dispatchHome() ?: false
                if (!handled) {
                    try {
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(homeIntent)
                    } catch (_: Exception) {}
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.RECENTS -> {
                a11y?.dispatchRecents()
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.MENU -> {
                val handled = a11y?.dispatchMenu() ?: false
                if (!handled) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.POWER, TvRemoteAction.SLEEP -> {
                a11y?.dispatchPowerDialog()
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.VOLUME_UP -> {
                audioManager?.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_RAISE,
                    AudioManager.FLAG_SHOW_UI
                )
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.VOLUME_DOWN -> {
                audioManager?.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI
                )
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.MUTE -> {
                audioManager?.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_TOGGLE_MUTE,
                    AudioManager.FLAG_SHOW_UI
                )
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.PLAY_PAUSE -> {
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.PLAY -> {
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY))
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY))
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.PAUSE -> {
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE))
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE))
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.STOP -> {
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_STOP))
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_STOP))
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.SEEK_FORWARD -> {
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD))
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD))
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.SEEK_BACKWARD -> {
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_REWIND))
                audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_REWIND))
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.DPAD_UP,
            TvRemoteAction.DPAD_DOWN,
            TvRemoteAction.DPAD_LEFT,
            TvRemoteAction.DPAD_RIGHT,
            TvRemoteAction.DPAD_OK -> {
                val dpadKeyCode = when (cmd.action) {
                    TvRemoteAction.DPAD_UP -> KeyEvent.KEYCODE_DPAD_UP
                    TvRemoteAction.DPAD_DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
                    TvRemoteAction.DPAD_LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
                    TvRemoteAction.DPAD_RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
                    else -> KeyEvent.KEYCODE_DPAD_CENTER
                }
                val isPspSource = cmd.param.equals("psp", ignoreCase = true)
                if (isPspSource) {
                    val imeHandled = dispatchGamepadKeyViaIme(
                        keyCode = dpadKeyCode,
                        cmd = cmd,
                        source = InputDevice.SOURCE_DPAD or InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_KEYBOARD
                    )
                    if (imeHandled) return
                }
                // Fallback for standard TV remote or when Gamepad IME is not active (skip UP to avoid double taps)
                if (cmd.eventType != TvRemoteEventType.UP) {
                    val a11yResult = a11y?.dispatchDpad(cmd.action) ?: DpadDispatchResult.NOT_HANDLED
                    if (a11yResult == DpadDispatchResult.NOT_HANDLED && !isPspSource) {
                        if (dispatchGamepadKeyViaIme(dpadKeyCode, cmd, InputDevice.SOURCE_DPAD or InputDevice.SOURCE_KEYBOARD)) {
                            return
                        }
                    }
                    if (a11yResult != DpadDispatchResult.HANDLED_BY_GLOBAL_KEY) {
                        if (a11y == null || a11y.isPackageInForeground(context.packageName)) {
                            onCommandReceived?.invoke(cmd)
                        }
                    }
                }
            }

            TvRemoteAction.ANALOG_UP,
            TvRemoteAction.ANALOG_DOWN,
            TvRemoteAction.ANALOG_LEFT,
            TvRemoteAction.ANALOG_RIGHT -> {
                // Dedicated WASD keys so PPSSPP Control Mapping binds Analog Stick separately from D-Pad
                val analogKeyCode = when (cmd.action) {
                    TvRemoteAction.ANALOG_UP -> KeyEvent.KEYCODE_W
                    TvRemoteAction.ANALOG_DOWN -> KeyEvent.KEYCODE_S
                    TvRemoteAction.ANALOG_LEFT -> KeyEvent.KEYCODE_A
                    else -> KeyEvent.KEYCODE_D
                }
                val imeHandled = dispatchGamepadKeyViaIme(
                    keyCode = analogKeyCode,
                    cmd = cmd,
                    source = InputDevice.SOURCE_KEYBOARD
                )
                if (!imeHandled && cmd.eventType != TvRemoteEventType.UP) {
                    // Fallback to TV D-Pad navigation when Gamepad IME isn't active yet
                    val fallbackDir = when (cmd.action) {
                        TvRemoteAction.ANALOG_UP -> TvRemoteAction.DPAD_UP
                        TvRemoteAction.ANALOG_DOWN -> TvRemoteAction.DPAD_DOWN
                        TvRemoteAction.ANALOG_LEFT -> TvRemoteAction.DPAD_LEFT
                        else -> TvRemoteAction.DPAD_RIGHT
                    }
                    val a11yResult = a11y?.dispatchDpad(fallbackDir) ?: DpadDispatchResult.NOT_HANDLED
                    if (a11yResult != DpadDispatchResult.HANDLED_BY_GLOBAL_KEY) {
                        onCommandReceived?.invoke(cmd.copy(action = fallbackDir))
                    }
                }
            }

            TvRemoteAction.GAME_CROSS -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_A, cmd)) {
                    if (cmd.eventType != TvRemoteEventType.UP) {
                        val a11yResult = a11y?.dispatchDpad(TvRemoteAction.DPAD_OK) ?: DpadDispatchResult.NOT_HANDLED
                        if (a11yResult != DpadDispatchResult.HANDLED_BY_GLOBAL_KEY) {
                            onCommandReceived?.invoke(cmd)
                        }
                    }
                }
            }

            TvRemoteAction.GAME_CIRCLE -> {
                // Critical: When Gamepad IME is active (PPSSPP), send real KEYCODE_BUTTON_B instead of System Back!
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_B, cmd)) {
                    if (cmd.eventType != TvRemoteEventType.UP) {
                        val handled = a11y?.dispatchBack() ?: false
                        if (!handled) {
                            onCommandReceived?.invoke(cmd)
                        }
                    }
                }
            }

            TvRemoteAction.GAME_SQUARE -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_X, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_TRIANGLE -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_Y, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_L1 -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_L1, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_R1 -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_R1, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_L2 -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_L2, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_R2 -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_R2, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_SELECT -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_SELECT, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_START -> {
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_BUTTON_START, cmd) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_SKIP -> {
                // KEYCODE_TAB is PPSSPP's built-in Fast-Forward / Skip key and also binds cleanly in Control Mapping as kbd.Tab
                if (!dispatchGamepadKeyViaIme(KeyEvent.KEYCODE_TAB, cmd, InputDevice.SOURCE_KEYBOARD) && cmd.eventType != TvRemoteEventType.UP) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_RELEASE_ALL -> {
                LocalCastGamepadImeService.instance?.releaseAllHeldKeys()
            }

            TvRemoteAction.MOUSE_CLICK -> {
                val handled = a11y?.dispatchMouseClick(cmd.x, cmd.y) ?: false
                if (!handled) {
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.MOUSE_MOVE -> {
                a11y?.dispatchMouseMove(cmd.dx, cmd.dy)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.MOUSE_SCROLL -> {
                a11y?.dispatchMouseScroll(cmd.dx, cmd.dy)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.INPUT_TEXT -> {
                if (cmd.text.isNotEmpty()) {
                    val committedByIme = LocalCastGamepadImeService.instance?.commitInputText(cmd.text) == true
                    if (!committedByIme) {
                        a11y?.setInputText(cmd.text)
                    }
                }
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.LAUNCH_APP -> {
                launchTvApp(cmd.param)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.NAVIGATE_SCREEN -> {
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.NUM_0, TvRemoteAction.NUM_1, TvRemoteAction.NUM_2,
            TvRemoteAction.NUM_3, TvRemoteAction.NUM_4, TvRemoteAction.NUM_5,
            TvRemoteAction.NUM_6, TvRemoteAction.NUM_7, TvRemoteAction.NUM_8,
            TvRemoteAction.NUM_9 -> {
                onCommandReceived?.invoke(cmd)
            }

            else -> {
                onCommandReceived?.invoke(cmd)
            }
        }
    }

    private fun launchTvApp(target: String) {
        try {
            when (target.lowercase()) {
                "youtube" -> {
                    val pkg = listOf("com.google.android.youtube.tv", "com.google.android.youtube")
                        .firstOrNull { isPackageInstalled(it) } ?: "com.google.android.youtube.tv"
                    val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                        ?: Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com"))
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }

                "netflix" -> {
                    val pkg = listOf("com.netflix.ninja", "com.netflix.mediaclient").firstOrNull { isPackageInstalled(it) }
                    val intent = if (pkg != null) {
                        context.packageManager.getLaunchIntentForPackage(pkg)
                    } else {
                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.netflix.com"))
                    }
                    intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (intent != null) context.startActivity(intent)
                }

                "prime", "primevideo" -> {
                    val pkg = listOf("com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient").firstOrNull { isPackageInstalled(it) }
                    val intent = if (pkg != null) {
                        context.packageManager.getLaunchIntentForPackage(pkg)
                    } else {
                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.primevideo.com"))
                    }
                    intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (intent != null) context.startActivity(intent)
                }

                "hotstar", "disney" -> {
                    val pkg = listOf("in.startv.hotstar", "com.disney.disneyplus").firstOrNull { isPackageInstalled(it) }
                    val intent = if (pkg != null) {
                        context.packageManager.getLaunchIntentForPackage(pkg)
                    } else {
                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.hotstar.com"))
                    }
                    intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (intent != null) context.startActivity(intent)
                }

                "settings" -> {
                    val intent = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }

                "bluetooth", "bluetooth_settings" -> {
                    val btIntent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(btIntent)
                    } catch (_: Exception) {
                        val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(fallback)
                    }
                }

                "accessibility", "accessibility_settings" -> {
                    TvBackgroundPermissionManager.openAccessibilitySettings(context)
                }

                "ime_settings", "gamepad_ime", "keyboard_settings" -> {
                    TvBackgroundPermissionManager.openInputMethodSettings(context)
                }

                "ime_picker", "select_gamepad_ime" -> {
                    TvBackgroundPermissionManager.showInputMethodPicker(context)
                }

                "ppsspp" -> {
                    val pkg = listOf("org.ppsspp.ppssppgold", "org.ppsspp.ppsspp")
                        .firstOrNull { isPackageInstalled(it) }
                    if (pkg != null) {
                        val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                        intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        if (intent != null) context.startActivity(intent)
                    }
                }

                "battery", "battery_settings" -> {
                    TvBackgroundPermissionManager.requestIgnoreBatteryOptimization(context)
                }

                "localcast", "app" -> {
                    val intent = Intent(context, com.example.MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    context.startActivity(intent)
                }

                else -> {
                    // Try launching by package name directly
                    val intent = context.packageManager.getLaunchIntentForPackage(target)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch app $target: ${e.message}")
        }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun addCors(response: Response) {
        response.addHeader("Access-Control-Allow-Origin", "*")
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
        response.addHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-File-Name, X-File-Size, X-File-Mime, X-Sender-Name")
    }

    companion object {
        private const val TAG = "TvRemoteServer"
    }
}

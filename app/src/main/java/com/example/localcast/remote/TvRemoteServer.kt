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

    private fun dispatchSystemKeyEvent(keyCode: Int) {
        serverScope.launch(Dispatchers.IO) {
            try {
                Runtime.getRuntime().exec(arrayOf("input", "keyevent", keyCode.toString()))
            } catch (_: Exception) {}
        }
        try {
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        } catch (_: Exception) {}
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
                addCors(resp)
                resp
            }

            uri == "/api/v1/tv/status" -> {
                val currentVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
                val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
                val volPercent = if (maxVol > 0) (currentVol * 100) / maxVol else 50

                val a11y = LocalCastTvAccessibilityService.instance
                val json = JSONObject().apply {
                    put("deviceName", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
                    put("model", Build.MODEL)
                    put("isAccessibilityEnabled", LocalCastTvAccessibilityService.isRunning || TvBackgroundPermissionManager.isAccessibilityServiceEnabled(context))
                    put("isBatteryOptimizationIgnored", TvBackgroundPermissionManager.isBatteryOptimizationIgnored(context))
                    put("activeApp", a11y?.getForegroundAppLabel() ?: "LocalCast")
                    put("volumePercent", volPercent)
                    put("apiLevel", Build.VERSION.SDK_INT)
                }
                val resp = newFixedLengthResponse(Response.Status.OK, "application/json", json.toString())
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
                        """{"success":true,"action":"${cmd.action.code}"}"""
                    )
                    addCors(resp)
                    resp
                } else {
                    val resp = newFixedLengthResponse(
                        Response.Status.BAD_REQUEST,
                        "application/json",
                        """{"success":false,"error":"Invalid command payload"}"""
                    )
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
                val a11yResult = a11y?.dispatchDpad(cmd.action) ?: DpadDispatchResult.NOT_HANDLED
                // If native GLOBAL_ACTION_DPAD_* handled it on API 33+, the active app (including LocalCast)
                // already received the real system D-Pad key event — skip duplicate in-app event.
                if (a11yResult != DpadDispatchResult.HANDLED_BY_GLOBAL_KEY) {
                    if (a11y == null || a11y.isPackageInForeground(context.packageName)) {
                        onCommandReceived?.invoke(cmd)
                    }
                }
            }

            TvRemoteAction.GAME_CROSS -> {
                val a11yResult = a11y?.dispatchDpad(TvRemoteAction.DPAD_OK) ?: DpadDispatchResult.NOT_HANDLED
                if (a11yResult != DpadDispatchResult.HANDLED_BY_GLOBAL_KEY) {
                    dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_A)
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_CIRCLE -> {
                val handled = a11y?.dispatchBack() ?: false
                if (!handled) {
                    dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_B)
                    onCommandReceived?.invoke(cmd)
                }
            }

            TvRemoteAction.GAME_SQUARE -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_X)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_TRIANGLE -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_Y)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_L1 -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_L1)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_R1 -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_R1)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_L2 -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_L2)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_R2 -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_R2)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_SELECT -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_SELECT)
                onCommandReceived?.invoke(cmd)
            }

            TvRemoteAction.GAME_START -> {
                dispatchSystemKeyEvent(KeyEvent.KEYCODE_BUTTON_START)
                onCommandReceived?.invoke(cmd)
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
                    a11y?.setInputText(cmd.text)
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

                "accessibility", "accessibility_settings" -> {
                    TvBackgroundPermissionManager.openAccessibilitySettings(context)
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

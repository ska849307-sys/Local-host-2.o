package com.example.localcast.remote

import org.json.JSONObject

enum class TvRemoteAction(val code: String) {
    // D-Pad Navigation
    DPAD_UP("DPAD_UP"),
    DPAD_DOWN("DPAD_DOWN"),
    DPAD_LEFT("DPAD_LEFT"),
    DPAD_RIGHT("DPAD_RIGHT"),
    DPAD_OK("DPAD_OK"),

    // System Navigation
    BACK("BACK"),
    HOME("HOME"),
    MENU("MENU"),
    RECENTS("RECENTS"),

    // Volume & Audio
    VOLUME_UP("VOLUME_UP"),
    VOLUME_DOWN("VOLUME_DOWN"),
    MUTE("MUTE"),

    // Media Playback
    PLAY_PAUSE("PLAY_PAUSE"),
    PLAY("PLAY"),
    PAUSE("PAUSE"),
    SEEK_FORWARD("SEEK_FORWARD"),
    SEEK_BACKWARD("SEEK_BACKWARD"),
    STOP("STOP"),

    // Pure Gamepad (PPSSPP & Android Gaming)
    GAME_CROSS("GAME_CROSS"),
    GAME_CIRCLE("GAME_CIRCLE"),
    GAME_SQUARE("GAME_SQUARE"),
    GAME_TRIANGLE("GAME_TRIANGLE"),
    GAME_L1("GAME_L1"),
    GAME_R1("GAME_R1"),
    GAME_L2("GAME_L2"),
    GAME_R2("GAME_R2"),
    GAME_SELECT("GAME_SELECT"),
    GAME_START("GAME_START"),
    GAME_SKIP("GAME_SKIP"),
    GAME_RELEASE_ALL("GAME_RELEASE_ALL"),

    // Dedicated PSP Analog Stick Directions (independent from D-Pad for PPSSPP Control Mapping)
    ANALOG_UP("ANALOG_UP"),
    ANALOG_DOWN("ANALOG_DOWN"),
    ANALOG_LEFT("ANALOG_LEFT"),
    ANALOG_RIGHT("ANALOG_RIGHT"),

    // Air Mouse / Touchpad
    MOUSE_MOVE("MOUSE_MOVE"),
    MOUSE_CLICK("MOUSE_CLICK"),
    MOUSE_SCROLL("MOUSE_SCROLL"),

    // Power & Display
    POWER("POWER"),
    SLEEP("SLEEP"),

    // Input & Quick Actions
    INPUT_TEXT("INPUT_TEXT"),
    LAUNCH_APP("LAUNCH_APP"),
    NAVIGATE_SCREEN("NAVIGATE_SCREEN"),

    // Number Pad
    NUM_0("NUM_0"),
    NUM_1("NUM_1"),
    NUM_2("NUM_2"),
    NUM_3("NUM_3"),
    NUM_4("NUM_4"),
    NUM_5("NUM_5"),
    NUM_6("NUM_6"),
    NUM_7("NUM_7"),
    NUM_8("NUM_8"),
    NUM_9("NUM_9")
}

enum class TvRemoteEventType(val code: String) {
    TAP("TAP"),
    DOWN("DOWN"),
    UP("UP");

    companion object {
        fun fromCode(code: String?): TvRemoteEventType {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TAP
        }
    }
}

data class TvRemoteCommand(
    val action: TvRemoteAction,
    val eventType: TvRemoteEventType = TvRemoteEventType.TAP,
    val param: String = "",
    val dx: Float = 0f,
    val dy: Float = 0f,
    val x: Float = 0f,
    val y: Float = 0f,
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toJson(): String {
        return JSONObject().apply {
            put("action", action.code)
            put("eventType", eventType.code)
            put("param", param)
            put("dx", dx.toDouble())
            put("dy", dy.toDouble())
            put("x", x.toDouble())
            put("y", y.toDouble())
            put("text", text)
            put("timestamp", timestamp)
        }.toString()
    }

    companion object {
        fun fromJson(jsonStr: String): TvRemoteCommand? {
            return try {
                val json = JSONObject(jsonStr)
                val actionCode = json.optString("action", "")
                val action = TvRemoteAction.entries.firstOrNull { it.code == actionCode } ?: return null
                TvRemoteCommand(
                    action = action,
                    eventType = TvRemoteEventType.fromCode(json.optString("eventType", "TAP")),
                    param = json.optString("param", ""),
                    dx = json.optDouble("dx", 0.0).toFloat(),
                    dy = json.optDouble("dy", 0.0).toFloat(),
                    x = json.optDouble("x", 0.0).toFloat(),
                    y = json.optDouble("y", 0.0).toFloat(),
                    text = json.optString("text", ""),
                    timestamp = json.optLong("timestamp", System.currentTimeMillis())
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

data class TvStatusInfo(
    val deviceName: String = "Android TV",
    val ipAddress: String = "",
    val isBackgroundActive: Boolean = false,
    val isAccessibilityEnabled: Boolean = false,
    val isAccessibilityServiceRunning: Boolean = false,
    val isBatteryOptimizationIgnored: Boolean = false,
    val isGamepadImeEnabled: Boolean = false,
    val isGamepadImeSelected: Boolean = false,
    val hasGamepadInputConnection: Boolean = false,
    val activeAppOrScreen: String = "LocalCast",
    val volumeLevel: Int = 50,
    val isMuted: Boolean = false
)

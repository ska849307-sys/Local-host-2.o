package com.example.localcast.remote

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.roundToInt

enum class BtGamepadConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

/**
 * HID Profile Mode:
 * - [KEYBOARD] (Default, recommended for PPSSPP on Android TV):
 *   Registers a standard 8-byte USB Boot Keyboard (`SUBCLASS1_KEYBOARD`, Report ID 0).
 *   Supported by 100% of Android phones & 100% of Android TV kernels with zero Hat-Switch
 *   or `Generic.kl` axis quirks. Uses PPSSPP's built-in default keys (`Arrows`, `Z/X/A/S`,
 *   `Q/W`, `V`, `Space`, `Tab`, `I/J/K/L`) so BOTH gameplay AND Control Mapping work!
 * - [GAMEPAD]:
 *   Registers a standard 7-byte USB Gamepad (`SUBCLASS2_GAMEPAD`, Report ID 0) with
 *   13 buttons (`BUTTON_A..MODE`), 8-way Hat Switch D-Pad, and smooth 360° X/Y analog axes.
 */
enum class BtHidMode(val prefValue: String, val label: String) {
    KEYBOARD("keyboard", "PPSSPP Keyboard"),
    GAMEPAD("gamepad", "Gamepad Joystick");

    companion object {
        fun fromPref(value: String?): BtHidMode =
            entries.firstOrNull { it.prefValue.equals(value, ignoreCase = true) } ?: KEYBOARD
    }
}

data class BtPairedDeviceInfo(
    val name: String,
    val address: String,
    val isLikelyTv: Boolean,
    val isConnected: Boolean
)

data class BtGamepadState(
    val isSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P,
    val isBluetoothEnabled: Boolean = false,
    val hasPermission: Boolean = false,
    val isAppRegistered: Boolean = false,
    val hidMode: BtHidMode = BtHidMode.KEYBOARD,
    val connectionState: BtGamepadConnectionState = BtGamepadConnectionState.DISCONNECTED,
    val connectedDeviceName: String = "",
    val connectedDeviceAddress: String = "",
    val pairedDevices: List<BtPairedDeviceInfo> = emptyList(),
    val statusMessage: String = "",
    val packetsSent: Long = 0L,
    val packetsFailed: Long = 0L,
    val lastReportOk: Boolean? = null,
    val lastSentLabel: String = ""
) {
    val isConnected: Boolean
        get() = connectionState == BtGamepadConnectionState.CONNECTED && connectedDeviceAddress.isNotBlank()
}

/**
 * Hardware-level Bluetooth HID controller engine (Android 9+ / API 28+).
 *
 * Uses zero-Report-ID descriptors (`reportId = 0`) and `inQos = null, outQos = null`
 * for maximum compatibility across Samsung, Xiaomi, Realme, Oppo, Vivo, Pixel, and
 * Android TV vendor Bluetooth stacks.
 */
object LocalCastBluetoothGamepad {

    private const val TAG = "LocalCastBtGamepad"
    private const val PREFS_NAME = "localcast_bt_hid_prefs"
    private const val KEY_HID_MODE = "bt_hid_mode"
    private const val REPORT_ID_NONE = 0
    private const val TAP_HOLD_MS = 65L
    private const val POST_CONNECT_SETTLE_MS = 350L
    private const val MIN_ANALOG_REPORT_INTERVAL_MS = 16L

    // --- Gamepad Mode button bit masks (Linux BTN_GAMEPAD 304 + bit -> Android Generic.kl) ---
    private const val BIT_CROSS_A = 1 shl 0      // 304 -> KEYCODE_BUTTON_A
    private const val BIT_CIRCLE_B = 1 shl 1     // 305 -> KEYCODE_BUTTON_B
    private const val BIT_OK_C = 1 shl 2         // 306 -> KEYCODE_BUTTON_C
    private const val BIT_SQUARE_X = 1 shl 3     // 307 -> KEYCODE_BUTTON_X
    private const val BIT_TRIANGLE_Y = 1 shl 4   // 308 -> KEYCODE_BUTTON_Y
    private const val BIT_SKIP_Z = 1 shl 5       // 309 -> KEYCODE_BUTTON_Z
    private const val BIT_L1 = 1 shl 6           // 310 -> KEYCODE_BUTTON_L1
    private const val BIT_R1 = 1 shl 7           // 311 -> KEYCODE_BUTTON_R1
    private const val BIT_L2 = 1 shl 8           // 312 -> KEYCODE_BUTTON_L2
    private const val BIT_R2 = 1 shl 9           // 313 -> KEYCODE_BUTTON_R2
    private const val BIT_SELECT = 1 shl 10      // 314 -> KEYCODE_BUTTON_SELECT
    private const val BIT_START = 1 shl 11       // 315 -> KEYCODE_BUTTON_START
    private const val BIT_MODE_HOME = 1 shl 12   // 316 -> KEYCODE_BUTTON_MODE

    private const val HAT_CENTER: Byte = 0x08

    // --- Keyboard Mode USB HID Usage IDs (Page 0x07) matching PPSSPP defaults ---
    private const val KBD_NONE: Byte = 0x00
    private const val KBD_A: Byte = 0x04        // Square □
    private const val KBD_E: Byte = 0x08        // L2
    private const val KBD_I: Byte = 0x0C        // Analog Up
    private const val KBD_J: Byte = 0x0D        // Analog Left
    private const val KBD_K: Byte = 0x0E        // Analog Down
    private const val KBD_L: Byte = 0x0F        // Analog Right
    private const val KBD_Q: Byte = 0x14        // L1
    private const val KBD_R: Byte = 0x15        // R2
    private const val KBD_S: Byte = 0x16        // Triangle △
    private const val KBD_V: Byte = 0x19        // SELECT
    private const val KBD_W: Byte = 0x1A        // R1
    private const val KBD_X: Byte = 0x1B        // Circle ○
    private const val KBD_Z: Byte = 0x1D        // Cross ✕
    private const val KBD_ENTER: Byte = 0x28    // OK
    private const val KBD_TAB: Byte = 0x2B      // PPSSPP Fast-Forward / Skip »»
    private const val KBD_SPACE: Byte = 0x2C    // START
    private const val KBD_RIGHT: Byte = 0x4F    // D-Pad Right
    private const val KBD_LEFT: Byte = 0x50     // D-Pad Left
    private const val KBD_DOWN: Byte = 0x51     // D-Pad Down
    private const val KBD_UP: Byte = 0x52       // D-Pad Up

    /**
     * Standard 8-byte USB Boot Keyboard Report Descriptor (Report ID 0):
     * - Byte 0: Modifier keys (8 bits)
     * - Byte 1: Reserved (0x00)
     * - Bytes 2..7: Up to 6 simultaneous pressed keycodes (6-key rollover)
     */
    private val KEYBOARD_REPORT_DESCRIPTOR = byteArrayOf(
        0x05.toByte(), 0x01.toByte(), // Usage Page (Generic Desktop Ctrls)
        0x09.toByte(), 0x06.toByte(), // Usage (Keyboard)
        0xA1.toByte(), 0x01.toByte(), // Collection (Application)

        // Modifier byte (bits 0..7: E0..E7)
        0x05.toByte(), 0x07.toByte(), //   Usage Page (Kbrd/Keypad)
        0x19.toByte(), 0xE0.toByte(), //   Usage Minimum (0xE0)
        0x29.toByte(), 0xE7.toByte(), //   Usage Maximum (0xE7)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(), //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(), //   Report Size (1)
        0x95.toByte(), 0x08.toByte(), //   Report Count (8)
        0x81.toByte(), 0x02.toByte(), //   Input (Data,Var,Abs)

        // Reserved byte
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x81.toByte(), 0x01.toByte(), //   Input (Const,Array,Abs)

        // LED Output report (5 bits + 3 bits padding) for standard boot-keyboard compliance
        0x95.toByte(), 0x05.toByte(), //   Report Count (5)
        0x75.toByte(), 0x01.toByte(), //   Report Size (1)
        0x05.toByte(), 0x08.toByte(), //   Usage Page (LEDs)
        0x19.toByte(), 0x01.toByte(), //   Usage Minimum (Num Lock)
        0x29.toByte(), 0x05.toByte(), //   Usage Maximum (Kana)
        0x91.toByte(), 0x02.toByte(), //   Output (Data,Var,Abs)
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x75.toByte(), 0x03.toByte(), //   Report Size (3)
        0x91.toByte(), 0x01.toByte(), //   Output (Const,Array,Abs)

        // 6-key rollover array
        0x95.toByte(), 0x06.toByte(), //   Report Count (6)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x65.toByte(), //   Logical Maximum (101)
        0x05.toByte(), 0x07.toByte(), //   Usage Page (Kbrd/Keypad)
        0x19.toByte(), 0x00.toByte(), //   Usage Minimum (0x00)
        0x29.toByte(), 0x65.toByte(), //   Usage Maximum (0x65)
        0x81.toByte(), 0x00.toByte(), //   Input (Data,Array,Abs)

        0xC0.toByte()                 // End Collection
    )

    /**
     * Standard 7-byte HID Gamepad Report Descriptor (Report ID 0 — no Report ID byte on wire):
     * - Bytes 0..1: 16 buttons (2 bytes)
     * - Byte 2: 4-bit Hat Switch (0..7 = 0°..315°, 8 = null/center) + 4-bit padding
     * - Bytes 3..6: 4 signed 8-bit axes X, Y, Z, Rz (-127..127)
     */
    private val GAMEPAD_REPORT_DESCRIPTOR = byteArrayOf(
        0x05.toByte(), 0x01.toByte(),             // Usage Page (Generic Desktop Ctrls)
        0x09.toByte(), 0x05.toByte(),             // Usage (Game Pad)
        0xA1.toByte(), 0x01.toByte(),             // Collection (Application)

        // 16 Buttons (2 bytes)
        0x05.toByte(), 0x09.toByte(),             //   Usage Page (Button)
        0x19.toByte(), 0x01.toByte(),             //   Usage Minimum (Button 1)
        0x29.toByte(), 0x10.toByte(),             //   Usage Maximum (Button 16)
        0x15.toByte(), 0x00.toByte(),             //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(),             //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(),             //   Report Size (1)
        0x95.toByte(), 0x10.toByte(),             //   Report Count (16)
        0x81.toByte(), 0x02.toByte(),             //   Input (Data,Var,Abs)

        // Hat Switch D-Pad (4 bits) + 4-bit padding (1 byte)
        0x05.toByte(), 0x01.toByte(),             //   Usage Page (Generic Desktop Ctrls)
        0x09.toByte(), 0x39.toByte(),             //   Usage (Hat switch)
        0x15.toByte(), 0x00.toByte(),             //   Logical Minimum (0)
        0x25.toByte(), 0x07.toByte(),             //   Logical Maximum (7)
        0x35.toByte(), 0x00.toByte(),             //   Physical Minimum (0)
        0x46.toByte(), 0x3B.toByte(), 0x01.toByte(), // Physical Maximum (315)
        0x65.toByte(), 0x14.toByte(),             //   Unit (Degrees)
        0x75.toByte(), 0x04.toByte(),             //   Report Size (4)
        0x95.toByte(), 0x01.toByte(),             //   Report Count (1)
        0x81.toByte(), 0x42.toByte(),             //   Input (Data,Var,Abs,Null State)
        0x75.toByte(), 0x04.toByte(),             //   Report Size (4)
        0x95.toByte(), 0x01.toByte(),             //   Report Count (1)
        0x81.toByte(), 0x03.toByte(),             //   Input (Const,Var,Abs)

        // Left Stick (X, Y) + Right Stick (Z, Rz): 4 signed bytes (-127..127)
        0x05.toByte(), 0x01.toByte(),             //   Usage Page (Generic Desktop Ctrls)
        0x09.toByte(), 0x30.toByte(),             //   Usage (X)
        0x09.toByte(), 0x31.toByte(),             //   Usage (Y)
        0x09.toByte(), 0x32.toByte(),             //   Usage (Z)
        0x09.toByte(), 0x35.toByte(),             //   Usage (Rz)
        0x15.toByte(), 0x81.toByte(),             //   Logical Minimum (-127)
        0x25.toByte(), 0x7F.toByte(),             //   Logical Maximum (127)
        0x35.toByte(), 0x00.toByte(),             //   Physical Minimum (0)
        0x45.toByte(), 0x00.toByte(),             //   Physical Maximum (0)
        0x65.toByte(), 0x00.toByte(),             //   Unit (None)
        0x75.toByte(), 0x08.toByte(),             //   Report Size (8)
        0x95.toByte(), 0x04.toByte(),             //   Report Count (4)
        0x81.toByte(), 0x02.toByte(),             //   Input (Data,Var,Abs)

        0xC0.toByte()                             // End Collection
    )

    private val _state = MutableStateFlow(BtGamepadState())
    val state: StateFlow<BtGamepadState> = _state.asStateFlow()

    private val hidExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "LocalCast-BtHid").apply {
            priority = Thread.MAX_PRIORITY
            isDaemon = true
        }
    }
    private val mainHandler = Handler(Looper.getMainLooper())

    private val reportLock = Any()

    // Gamepad state
    private var buttonsMask: Int = 0
    private var dpadUp: Boolean = false
    private var dpadDown: Boolean = false
    private var dpadLeft: Boolean = false
    private var dpadRight: Boolean = false
    private var leftStickX: Int = 0
    private var leftStickY: Int = 0

    // Keyboard state (active USB HID usages, up to 6 sent at once)
    private val pressedKeyboardKeys = LinkedHashSet<Byte>()
    private val analogKeyboardKeys = HashSet<Byte>()

    private var lastSentReport: ByteArray? = null
    private var lastAnalogReportAtMs: Long = 0L

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var bluetoothAdapter: BluetoothAdapter? = null

    @Volatile
    private var hidDeviceProxy: Any? = null

    @Volatile
    private var connectedHost: BluetoothDevice? = null

    @Volatile
    private var pendingConnectAddress: String? = null

    @Volatile
    private var proxyRequested: Boolean = false

    @Volatile
    private var prefsLoaded: Boolean = false

    @Volatile
    private var registeredMode: BtHidMode? = null

    @Volatile
    private var pendingReRegisterForModeSwitch: Boolean = false

    @Volatile
    private var consecutiveFailures: Int = 0

    val isConnected: Boolean
        get() = _state.value.isConnected && connectedHost != null && hidDeviceProxy != null

    val currentMode: BtHidMode
        get() = _state.value.hidMode

    fun requiredBluetoothPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            emptyArray()
        }
    }

    fun hasBluetoothPermissions(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun loadSavedModeIfNeeded(ctx: Context) {
        if (prefsLoaded) return
        prefsLoaded = true
        val saved = try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_HID_MODE, BtHidMode.KEYBOARD.prefValue)
        } catch (_: Exception) {
            BtHidMode.KEYBOARD.prefValue
        }
        val mode = BtHidMode.fromPref(saved)
        _state.update { it.copy(hidMode = mode) }
    }

    private fun saveMode(ctx: Context, mode: BtHidMode) {
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_HID_MODE, mode.prefValue)
                .apply()
        } catch (_: Exception) {}
    }

    private fun resolveAdapter(context: Context): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    fun refreshState(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        loadSavedModeIfNeeded(ctx)

        val adapter = resolveAdapter(ctx)
        bluetoothAdapter = adapter
        val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && adapter != null
        val hasPerm = hasBluetoothPermissions(ctx)
        val btOn = try {
            adapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }
        val paired = if (supported && hasPerm && btOn) loadPairedDevices(adapter!!) else emptyList()

        _state.update {
            it.copy(
                isSupported = supported,
                isBluetoothEnabled = btOn,
                hasPermission = hasPerm,
                pairedDevices = paired
            )
        }

        if (supported && hasPerm && btOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val hid = hidDeviceProxy as? BluetoothHidDevice
            if (hid != null && _state.value.isAppRegistered) {
                syncAlreadyConnectedHostApi28(hid)
            }
        }
    }

    fun setHidMode(context: Context, mode: BtHidMode) {
        val ctx = context.applicationContext
        appContext = ctx
        loadSavedModeIfNeeded(ctx)

        val previousHostAddress = connectedHost?.address ?: _state.value.connectedDeviceAddress.takeIf { it.isNotBlank() }
        saveMode(ctx, mode)

        if (_state.value.hidMode == mode && registeredMode == mode && _state.value.isAppRegistered) {
            return
        }

        synchronized(reportLock) {
            resetLocalInputsLocked()
            lastSentReport = null
        }

        _state.update {
            it.copy(
                hidMode = mode,
                packetsSent = 0L,
                packetsFailed = 0L,
                lastReportOk = null,
                lastSentLabel = "",
                statusMessage = "Switching Bluetooth mode to ${mode.label}..."
            )
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDeviceProxy as? BluetoothHidDevice
        if (hid == null) {
            pendingConnectAddress = previousHostAddress
            ensureInitializedAndRegistered(ctx)
            return
        }

        pendingConnectAddress = previousHostAddress
        pendingReRegisterForModeSwitch = true
        reRegisterForModeApi28(hid, mode)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun reRegisterForModeApi28(hid: BluetoothHidDevice, targetMode: BtHidMode) {
        val oldHost = connectedHost
        connectedHost = null
        _state.update {
            it.copy(
                isAppRegistered = false,
                connectionState = BtGamepadConnectionState.DISCONNECTED,
                connectedDeviceName = "",
                connectedDeviceAddress = ""
            )
        }
        hidExecutor.execute {
            try {
                if (oldHost != null) {
                    try { hid.disconnect(oldHost) } catch (_: Exception) {}
                }
                val unregistered = try { hid.unregisterApp() } catch (_: Exception) { false }
                Log.i(TAG, "unregisterApp() for mode switch to $targetMode -> $unregistered")
                if (!unregistered) {
                    pendingReRegisterForModeSwitch = false
                    mainHandler.postDelayed({ registerHidAppApi28(hid, targetMode) }, 180L)
                }
            } catch (e: Exception) {
                pendingReRegisterForModeSwitch = false
                Log.w(TAG, "reRegisterForModeApi28 error: ${e.message}")
                mainHandler.postDelayed({ registerHidAppApi28(hid, targetMode) }, 200L)
            }
        }
    }

    fun ensureInitializedAndRegistered(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        refreshState(ctx)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _state.update { it.copy(statusMessage = "Bluetooth HID requires Android 9+") }
            return
        }
        val adapter = bluetoothAdapter
        if (adapter == null) {
            _state.update { it.copy(statusMessage = "Bluetooth hardware unavailable on this device") }
            return
        }
        if (!hasBluetoothPermissions(ctx)) {
            _state.update { it.copy(statusMessage = "Bluetooth permission required") }
            return
        }
        if (!adapter.isEnabled) {
            _state.update { it.copy(statusMessage = "Turn ON Bluetooth on your phone first") }
            return
        }

        if (hidDeviceProxy != null) {
            val hid = hidDeviceProxy as BluetoothHidDevice
            val desiredMode = _state.value.hidMode
            if (!_state.value.isAppRegistered || registeredMode != desiredMode) {
                registerHidAppApi28(hid, desiredMode)
            } else {
                syncAlreadyConnectedHostApi28(hid)
            }
            return
        }

        if (!proxyRequested) {
            proxyRequested = true
            requestHidProxyApi28(ctx, adapter)
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun requestHidProxyApi28(ctx: Context, adapter: BluetoothAdapter) {
        val listener = object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                if (profile != BluetoothProfile.HID_DEVICE) return
                val hid = proxy as? BluetoothHidDevice ?: return
                hidDeviceProxy = hid
                Log.i(TAG, "BluetoothHidDevice profile proxy connected.")
                registerHidAppApi28(hid, _state.value.hidMode)
            }

            override fun onServiceDisconnected(profile: Int) {
                if (profile != BluetoothProfile.HID_DEVICE) return
                Log.w(TAG, "BluetoothHidDevice profile proxy disconnected.")
                hidDeviceProxy = null
                connectedHost = null
                registeredMode = null
                proxyRequested = false
                _state.update {
                    it.copy(
                        isAppRegistered = false,
                        connectionState = BtGamepadConnectionState.DISCONNECTED,
                        connectedDeviceName = "",
                        connectedDeviceAddress = "",
                        statusMessage = "Bluetooth HID service disconnected"
                    )
                }
            }
        }
        try {
            val ok = adapter.getProfileProxy(ctx, listener, BluetoothProfile.HID_DEVICE)
            if (!ok) {
                proxyRequested = false
                _state.update { it.copy(statusMessage = "This phone does not support Bluetooth HID profile") }
            }
        } catch (e: Exception) {
            proxyRequested = false
            Log.e(TAG, "getProfileProxy(HID_DEVICE) failed: ${e.message}")
            _state.update { it.copy(statusMessage = "Bluetooth HID init failed: ${e.message}") }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun registerHidAppApi28(hid: BluetoothHidDevice, mode: BtHidMode) {
        val sdp = when (mode) {
            BtHidMode.KEYBOARD -> BluetoothHidDeviceAppSdpSettings(
                "LocalCast PSP Keyboard",
                "Wireless PPSSPP Keyboard for Android TV",
                "LocalCast",
                BluetoothHidDevice.SUBCLASS1_KEYBOARD,
                KEYBOARD_REPORT_DESCRIPTOR
            )
            BtHidMode.GAMEPAD -> BluetoothHidDeviceAppSdpSettings(
                "LocalCast PSP Controller",
                "Wireless PSP Gamepad for Android TV & PPSSPP",
                "LocalCast",
                BluetoothHidDevice.SUBCLASS2_GAMEPAD,
                GAMEPAD_REPORT_DESCRIPTOR
            )
        }

        val callback = object : BluetoothHidDevice.Callback() {
            override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                Log.i(TAG, "HID onAppStatusChanged: mode=$mode, registered=$registered, plugged=${pluggedDevice?.address}")

                if (!registered && pendingReRegisterForModeSwitch) {
                    pendingReRegisterForModeSwitch = false
                    val nextMode = _state.value.hidMode
                    mainHandler.postDelayed({
                        registerHidAppApi28(hid, nextMode)
                    }, 180L)
                    return
                }

                if (registered) {
                    registeredMode = mode
                }

                _state.update {
                    it.copy(
                        isAppRegistered = registered,
                        statusMessage = if (registered) {
                            "${mode.label} ready — tap your Android TV below to connect"
                        } else {
                            "Bluetooth HID unregistered"
                        }
                    )
                }

                if (registered) {
                    val pendingAddr = pendingConnectAddress
                    if (pendingAddr != null) {
                        pendingConnectAddress = null
                        mainHandler.postDelayed({
                            connectByAddressInternalApi28(hid, pendingAddr)
                        }, 180L)
                    } else if (pluggedDevice != null) {
                        try {
                            hid.connect(pluggedDevice)
                        } catch (_: Exception) {}
                    } else {
                        syncAlreadyConnectedHostApi28(hid)
                    }
                }
            }

            override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
                val devName = safeDeviceName(device)
                val devAddr = device?.address.orEmpty()
                Log.i(TAG, "HID onConnectionStateChanged: mode=$mode, device=$devName ($devAddr), state=$state")
                when (state) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        connectedHost = device
                        synchronized(reportLock) {
                            resetLocalInputsLocked()
                            lastSentReport = null
                        }
                        _state.update {
                            it.copy(
                                connectionState = BtGamepadConnectionState.CONNECTED,
                                connectedDeviceName = devName,
                                connectedDeviceAddress = devAddr,
                                packetsSent = 0L,
                                packetsFailed = 0L,
                                lastReportOk = null,
                                lastSentLabel = "",
                                statusMessage = "Connected (${mode.label}) to $devName — Ready for PPSSPP!"
                            )
                        }
                        // Give Android TV's Bluetooth stack a moment to finish uhid setup before sending neutral report
                        mainHandler.postDelayed({
                            if (connectedHost?.address == devAddr) {
                                releaseAllInputs()
                            }
                        }, POST_CONNECT_SETTLE_MS)
                        appContext?.let { refreshState(it) }
                    }

                    BluetoothProfile.STATE_CONNECTING -> {
                        _state.update {
                            it.copy(
                                connectionState = BtGamepadConnectionState.CONNECTING,
                                connectedDeviceName = devName,
                                connectedDeviceAddress = devAddr,
                                statusMessage = "Connecting to $devName..."
                            )
                        }
                    }

                    BluetoothProfile.STATE_DISCONNECTED -> {
                        if (connectedHost?.address == devAddr || devAddr.isEmpty()) {
                            connectedHost = null
                        }
                        synchronized(reportLock) {
                            resetLocalInputsLocked()
                            lastSentReport = null
                        }
                        _state.update {
                            it.copy(
                                connectionState = BtGamepadConnectionState.DISCONNECTED,
                                connectedDeviceName = "",
                                connectedDeviceAddress = "",
                                statusMessage = "Disconnected from $devName"
                            )
                        }
                        appContext?.let { refreshState(it) }
                    }
                }
            }

            override fun onGetReport(device: BluetoothDevice?, type: Byte, id: Byte, bufferSize: Int) {
                if (device == null) return
                try {
                    val report = synchronized(reportLock) { buildReportBytesLocked(mode) }
                    hid.replyReport(device, type, id, report)
                } catch (e: Exception) {
                    Log.w(TAG, "onGetReport reply failed: ${e.message}")
                }
            }

            override fun onSetReport(device: BluetoothDevice?, type: Byte, id: Byte, data: ByteArray?) {
                if (device == null) return
                try {
                    hid.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
                } catch (_: Exception) {}
            }

            override fun onSetProtocol(device: BluetoothDevice?, protocol: Byte) {
                if (device == null) return
                try {
                    hid.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
                } catch (_: Exception) {}
            }
        }

        try {
            // Pass null QoS for maximum cross-vendor compatibility on phones & Android TVs
            val started = hid.registerApp(sdp, null, null, hidExecutor, callback)
            Log.i(TAG, "hid.registerApp(mode=$mode) returned $started")
            if (!started) {
                _state.update {
                    it.copy(statusMessage = "Could not register Bluetooth HID. Toggle Phone Bluetooth OFF/ON & try again.")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "registerApp failed: ${e.message}")
            _state.update { it.copy(statusMessage = "Bluetooth HID register failed: ${e.message}") }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun syncAlreadyConnectedHostApi28(hid: BluetoothHidDevice) {
        try {
            val host = hid.connectedDevices.firstOrNull()
            if (host != null) {
                connectedHost = host
                val devName = safeDeviceName(host)
                val mode = _state.value.hidMode
                _state.update {
                    it.copy(
                        connectionState = BtGamepadConnectionState.CONNECTED,
                        connectedDeviceName = devName,
                        connectedDeviceAddress = host.address.orEmpty(),
                        statusMessage = if (it.packetsSent > 0L) it.statusMessage else "Connected (${mode.label}) to $devName — Ready for PPSSPP!"
                    )
                }
            } else if (_state.value.connectionState == BtGamepadConnectionState.CONNECTED) {
                connectedHost = null
                _state.update {
                    it.copy(
                        connectionState = BtGamepadConnectionState.DISCONNECTED,
                        connectedDeviceName = "",
                        connectedDeviceAddress = ""
                    )
                }
            }
        } catch (_: Exception) {}
    }

    fun connectToDevice(context: Context, address: String) {
        val ctx = context.applicationContext
        appContext = ctx
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        if (!hasBluetoothPermissions(ctx)) {
            _state.update { it.copy(statusMessage = "Grant Bluetooth permission first") }
            return
        }
        val hid = hidDeviceProxy as? BluetoothHidDevice
        if (hid == null || !_state.value.isAppRegistered || registeredMode != _state.value.hidMode) {
            pendingConnectAddress = address
            _state.update {
                it.copy(
                    connectionState = BtGamepadConnectionState.CONNECTING,
                    statusMessage = "Initializing ${_state.value.hidMode.label}..."
                )
            }
            ensureInitializedAndRegistered(ctx)
            return
        }
        connectByAddressInternalApi28(hid, address)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun connectByAddressInternalApi28(hid: BluetoothHidDevice, address: String) {
        val adapter = bluetoothAdapter ?: return
        val device = try {
            adapter.bondedDevices?.firstOrNull { it.address.equals(address, ignoreCase = true) }
                ?: adapter.getRemoteDevice(address)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to find device $address: ${e.message}")
            null
        } ?: return

        val devName = safeDeviceName(device)
        _state.update {
            it.copy(
                connectionState = BtGamepadConnectionState.CONNECTING,
                connectedDeviceName = devName,
                connectedDeviceAddress = device.address.orEmpty(),
                statusMessage = "Connecting to $devName..."
            )
        }

        hidExecutor.execute {
            try {
                val prev = connectedHost
                if (prev != null && !prev.address.equals(device.address, ignoreCase = true)) {
                    try { hid.disconnect(prev) } catch (_: Exception) {}
                }
                val ok = hid.connect(device)
                Log.i(TAG, "hid.connect($devName) -> $ok")
                if (!ok) {
                    _state.update {
                        it.copy(
                            connectionState = BtGamepadConnectionState.DISCONNECTED,
                            statusMessage = "TV did not accept HID. Unpair & re-pair TV once while this screen is open, then tap TV name."
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "hid.connect error: ${e.message}")
                _state.update {
                    it.copy(
                        connectionState = BtGamepadConnectionState.DISCONNECTED,
                        statusMessage = "Connect failed: ${e.message}"
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDeviceProxy as? BluetoothHidDevice ?: return
        val host = connectedHost
        pendingConnectAddress = null
        releaseAllInputs()
        if (host != null) {
            hidExecutor.execute {
                try { hid.disconnect(host) } catch (_: Exception) {}
            }
        }
        connectedHost = null
        _state.update {
            it.copy(
                connectionState = BtGamepadConnectionState.DISCONNECTED,
                connectedDeviceName = "",
                connectedDeviceAddress = "",
                statusMessage = "Disconnected"
            )
        }
        appContext?.let { refreshState(it) }
    }

    /**
     * Dispatches any PSP button or D-Pad event over Bluetooth HID when connected.
     * Note: `HOME` is intentionally NOT swallowed here so TV Home keeps working reliably over Wi-Fi/A11y.
     */
    @SuppressLint("MissingPermission")
    fun handlePspAction(action: TvRemoteAction, eventType: TvRemoteEventType): Boolean {
        if (!isConnected) return false
        if (action == TvRemoteAction.HOME) return false

        // Guard against stale connectedHost where Android already tore down the HID L2CAP channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val hid = hidDeviceProxy as? BluetoothHidDevice
            val host = connectedHost
            if (hid != null && host != null) {
                val liveState = try {
                    hid.getConnectionState(host)
                } catch (_: Exception) {
                    BluetoothProfile.STATE_CONNECTED
                }
                if (liveState != BluetoothProfile.STATE_CONNECTED) {
                    Log.w(TAG, "HID host no longer connected (state=$liveState); resetting state.")
                    connectedHost = null
                    _state.update {
                        it.copy(
                            connectionState = BtGamepadConnectionState.DISCONNECTED,
                            connectedDeviceName = "",
                            connectedDeviceAddress = "",
                            statusMessage = "Bluetooth HID disconnected — tap TV name to reconnect"
                        )
                    }
                    return false
                }
            }
        }

        if (action == TvRemoteAction.GAME_RELEASE_ALL) {
            releaseAllInputs()
            return true
        }

        if (eventType == TvRemoteEventType.TAP) {
            val ok = applyActionState(action, pressed = true)
            mainHandler.postDelayed({
                applyActionState(action, pressed = false)
            }, TAP_HOLD_MS)
            return ok
        }

        return applyActionState(action, pressed = (eventType == TvRemoteEventType.DOWN))
    }

    fun sendTestPulse(): Boolean {
        if (!isConnected) return false
        val ok = applyActionState(TvRemoteAction.GAME_CROSS, pressed = true)
        mainHandler.postDelayed({
            applyActionState(TvRemoteAction.GAME_CROSS, pressed = false)
        }, 120L)
        return ok
    }

    fun sendTestDpadDown(): Boolean {
        if (!isConnected) return false
        val ok = applyActionState(TvRemoteAction.DPAD_DOWN, pressed = true)
        mainHandler.postDelayed({
            applyActionState(TvRemoteAction.DPAD_DOWN, pressed = false)
        }, 120L)
        return ok
    }

    /**
     * Sends smooth 360° analog stick coordinates (`normX`, `normY` in `-1f..+1f`).
     * - In [BtHidMode.GAMEPAD]: updates hardware `AXIS_X` and `AXIS_Y` (`-127..127`).
     * - In [BtHidMode.KEYBOARD]: updates PPSSPP's built-in analog keys (`I / K / J / L`, 8-way).
     */
    fun sendAnalogAxes(normX: Float, normY: Float): Boolean {
        if (!isConnected) return false
        val mode = _state.value.hidMode
        if (mode == BtHidMode.KEYBOARD) {
            val nextAnalog = buildSet {
                if (normX > 0.34f) add(KBD_L)
                else if (normX < -0.34f) add(KBD_J)
                if (normY > 0.34f) add(KBD_K)
                else if (normY < -0.34f) add(KBD_I)
            }
            val report = synchronized(reportLock) {
                if (nextAnalog == analogKeyboardKeys) return true
                for (oldKey in analogKeyboardKeys - nextAnalog) {
                    pressedKeyboardKeys.remove(oldKey)
                }
                for (newKey in nextAnalog - analogKeyboardKeys) {
                    pressedKeyboardKeys.add(newKey)
                }
                analogKeyboardKeys.clear()
                analogKeyboardKeys.addAll(nextAnalog)
                buildIfChangedLocked(mode, force = nextAnalog.isEmpty())
            }
            if (report != null) {
                val label = if (nextAnalog.isEmpty()) "Analog Center" else "Analog (IJKL)"
                transmitReport(report, label)
            }
            return true
        }

        val now = System.currentTimeMillis()
        val targetX = (normX.coerceIn(-1f, 1f) * 127f).roundToInt().coerceIn(-127, 127)
        val targetY = (normY.coerceIn(-1f, 1f) * 127f).roundToInt().coerceIn(-127, 127)

        val reportToSend: ByteArray? = synchronized(reportLock) {
            val isSnappingToCenter = targetX == 0 && targetY == 0 && (leftStickX != 0 || leftStickY != 0)
            if (!isSnappingToCenter && (now - lastAnalogReportAtMs) < MIN_ANALOG_REPORT_INTERVAL_MS) {
                return true
            }
            val deltaX = abs(targetX - leftStickX)
            val deltaY = abs(targetY - leftStickY)
            if (!isSnappingToCenter && deltaX < 2 && deltaY < 2) {
                return true
            }
            leftStickX = targetX
            leftStickY = targetY
            lastAnalogReportAtMs = now
            buildIfChangedLocked(mode, force = isSnappingToCenter)
        }
        if (reportToSend != null) {
            transmitReport(reportToSend, if (targetX == 0 && targetY == 0) "Analog Center" else "Analog ($targetX,$targetY)")
        }
        return true
    }

    fun releaseAllInputs() {
        val mode = _state.value.hidMode
        val report = synchronized(reportLock) {
            resetLocalInputsLocked()
            buildIfChangedLocked(mode, force = true)
        }
        if (report != null) {
            transmitReport(report, "Neutral")
        }
    }

    private fun applyActionState(action: TvRemoteAction, pressed: Boolean): Boolean {
        val mode = _state.value.hidMode
        val reportToSend: ByteArray? = synchronized(reportLock) {
            if (mode == BtHidMode.KEYBOARD) {
                val usage = keyboardUsageFor(action)
                if (usage == KBD_NONE) return false
                if (pressed) {
                    pressedKeyboardKeys.add(usage)
                } else {
                    pressedKeyboardKeys.remove(usage)
                }
            } else {
                when (action) {
                    TvRemoteAction.DPAD_UP -> dpadUp = pressed
                    TvRemoteAction.DPAD_DOWN -> dpadDown = pressed
                    TvRemoteAction.DPAD_LEFT -> dpadLeft = pressed
                    TvRemoteAction.DPAD_RIGHT -> dpadRight = pressed
                    TvRemoteAction.DPAD_OK -> setButtonBitLocked(BIT_OK_C, pressed)
                    TvRemoteAction.GAME_CROSS -> setButtonBitLocked(BIT_CROSS_A, pressed)
                    TvRemoteAction.GAME_CIRCLE -> setButtonBitLocked(BIT_CIRCLE_B, pressed)
                    TvRemoteAction.GAME_SQUARE -> setButtonBitLocked(BIT_SQUARE_X, pressed)
                    TvRemoteAction.GAME_TRIANGLE -> setButtonBitLocked(BIT_TRIANGLE_Y, pressed)
                    TvRemoteAction.GAME_SKIP -> setButtonBitLocked(BIT_SKIP_Z, pressed)
                    TvRemoteAction.GAME_L1 -> setButtonBitLocked(BIT_L1, pressed)
                    TvRemoteAction.GAME_R1 -> setButtonBitLocked(BIT_R1, pressed)
                    TvRemoteAction.GAME_L2 -> setButtonBitLocked(BIT_L2, pressed)
                    TvRemoteAction.GAME_R2 -> setButtonBitLocked(BIT_R2, pressed)
                    TvRemoteAction.GAME_SELECT -> setButtonBitLocked(BIT_SELECT, pressed)
                    TvRemoteAction.GAME_START -> setButtonBitLocked(BIT_START, pressed)
                    TvRemoteAction.ANALOG_UP -> leftStickY = if (pressed) -127 else if (leftStickY < 0) 0 else leftStickY
                    TvRemoteAction.ANALOG_DOWN -> leftStickY = if (pressed) 127 else if (leftStickY > 0) 0 else leftStickY
                    TvRemoteAction.ANALOG_LEFT -> leftStickX = if (pressed) -127 else if (leftStickX < 0) 0 else leftStickX
                    TvRemoteAction.ANALOG_RIGHT -> leftStickX = if (pressed) 127 else if (leftStickX > 0) 0 else leftStickX
                    else -> return false
                }
            }
            buildIfChangedLocked(mode, force = false)
        }

        if (reportToSend != null) {
            val label = if (pressed) labelFor(action, mode) else "${labelFor(action, mode)} up"
            transmitReport(reportToSend, label)
        }
        return true
    }

    private fun keyboardUsageFor(action: TvRemoteAction): Byte = when (action) {
        TvRemoteAction.DPAD_UP -> KBD_UP
        TvRemoteAction.DPAD_DOWN -> KBD_DOWN
        TvRemoteAction.DPAD_LEFT -> KBD_LEFT
        TvRemoteAction.DPAD_RIGHT -> KBD_RIGHT
        TvRemoteAction.DPAD_OK -> KBD_ENTER
        TvRemoteAction.GAME_CROSS -> KBD_Z
        TvRemoteAction.GAME_CIRCLE -> KBD_X
        TvRemoteAction.GAME_SQUARE -> KBD_A
        TvRemoteAction.GAME_TRIANGLE -> KBD_S
        TvRemoteAction.GAME_L1 -> KBD_Q
        TvRemoteAction.GAME_R1 -> KBD_W
        TvRemoteAction.GAME_L2 -> KBD_E
        TvRemoteAction.GAME_R2 -> KBD_R
        TvRemoteAction.GAME_SELECT -> KBD_V
        TvRemoteAction.GAME_START -> KBD_SPACE
        TvRemoteAction.GAME_SKIP -> KBD_TAB
        TvRemoteAction.ANALOG_UP -> KBD_I
        TvRemoteAction.ANALOG_DOWN -> KBD_K
        TvRemoteAction.ANALOG_LEFT -> KBD_J
        TvRemoteAction.ANALOG_RIGHT -> KBD_L
        else -> KBD_NONE
    }

    private fun labelFor(action: TvRemoteAction, mode: BtHidMode): String {
        val isKbd = mode == BtHidMode.KEYBOARD
        return when (action) {
            TvRemoteAction.GAME_CROSS -> if (isKbd) "✕ (Z)" else "✕ (BTN_A)"
            TvRemoteAction.GAME_CIRCLE -> if (isKbd) "○ (X)" else "○ (BTN_B)"
            TvRemoteAction.GAME_SQUARE -> if (isKbd) "□ (A)" else "□ (BTN_X)"
            TvRemoteAction.GAME_TRIANGLE -> if (isKbd) "△ (S)" else "△ (BTN_Y)"
            TvRemoteAction.GAME_L1 -> if (isKbd) "L1 (Q)" else "L1"
            TvRemoteAction.GAME_R1 -> if (isKbd) "R1 (W)" else "R1"
            TvRemoteAction.GAME_L2 -> if (isKbd) "L2 (E)" else "L2"
            TvRemoteAction.GAME_R2 -> if (isKbd) "R2 (R)" else "R2"
            TvRemoteAction.GAME_SELECT -> if (isKbd) "SELECT (V)" else "SELECT"
            TvRemoteAction.GAME_START -> if (isKbd) "START (Space)" else "START"
            TvRemoteAction.GAME_SKIP -> if (isKbd) "SKIP (Tab)" else "SKIP"
            TvRemoteAction.DPAD_UP -> "UP"
            TvRemoteAction.DPAD_DOWN -> "DOWN"
            TvRemoteAction.DPAD_LEFT -> "LEFT"
            TvRemoteAction.DPAD_RIGHT -> "RIGHT"
            TvRemoteAction.DPAD_OK -> if (isKbd) "OK (Enter)" else "OK"
            TvRemoteAction.ANALOG_UP -> if (isKbd) "Analog ▲ (I)" else "Analog ▲"
            TvRemoteAction.ANALOG_DOWN -> if (isKbd) "Analog ▼ (K)" else "Analog ▼"
            TvRemoteAction.ANALOG_LEFT -> if (isKbd) "Analog ◀ (J)" else "Analog ◀"
            TvRemoteAction.ANALOG_RIGHT -> if (isKbd) "Analog ▶ (L)" else "Analog ▶"
            else -> action.code
        }
    }

    private fun setButtonBitLocked(bitMask: Int, pressed: Boolean) {
        buttonsMask = if (pressed) {
            buttonsMask or bitMask
        } else {
            buttonsMask and bitMask.inv()
        }
    }

    private fun resetLocalInputsLocked() {
        buttonsMask = 0
        dpadUp = false
        dpadDown = false
        dpadLeft = false
        dpadRight = false
        leftStickX = 0
        leftStickY = 0
        pressedKeyboardKeys.clear()
        analogKeyboardKeys.clear()
    }

    private fun computeHatSwitchLocked(): Byte {
        val up = dpadUp && !dpadDown
        val down = dpadDown && !dpadUp
        val left = dpadLeft && !dpadRight
        val right = dpadRight && !dpadLeft
        return when {
            up && right -> 0x01
            up && left -> 0x07
            down && right -> 0x03
            down && left -> 0x05
            up -> 0x00
            right -> 0x02
            down -> 0x04
            left -> 0x06
            else -> HAT_CENTER
        }
    }

    private fun buildReportBytesLocked(mode: BtHidMode): ByteArray {
        return when (mode) {
            BtHidMode.KEYBOARD -> {
                val report = ByteArray(8)
                var slot = 2
                for (key in pressedKeyboardKeys) {
                    if (slot >= 8) break
                    report[slot++] = key
                }
                report
            }
            BtHidMode.GAMEPAD -> byteArrayOf(
                (buttonsMask and 0xFF).toByte(),
                ((buttonsMask ushr 8) and 0xFF).toByte(),
                computeHatSwitchLocked(),
                leftStickX.toByte(),
                leftStickY.toByte(),
                0x00,
                0x00
            )
        }
    }

    private fun buildIfChangedLocked(mode: BtHidMode, force: Boolean): ByteArray? {
        val next = buildReportBytesLocked(mode)
        val prev = lastSentReport
        if (!force && prev != null && prev.contentEquals(next)) {
            return null
        }
        lastSentReport = next.copyOf()
        return next
    }

    @SuppressLint("MissingPermission")
    private fun transmitReport(report: ByteArray, label: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDeviceProxy as? BluetoothHidDevice ?: return
        val host = connectedHost ?: return
        hidExecutor.execute {
            val ok = try {
                hid.sendReport(host, REPORT_ID_NONE, report)
            } catch (e: Exception) {
                Log.w(TAG, "sendReport($label) threw: ${e.message}")
                false
            }
            if (!ok) {
                consecutiveFailures++
                Log.w(TAG, "sendReport($label, mode=${_state.value.hidMode}, len=${report.size}) returned FALSE (streak=$consecutiveFailures)")
            } else {
                consecutiveFailures = 0
            }
            val streak = consecutiveFailures
            _state.update {
                it.copy(
                    packetsSent = if (ok) it.packetsSent + 1L else it.packetsSent,
                    packetsFailed = if (!ok) it.packetsFailed + 1L else it.packetsFailed,
                    lastReportOk = ok,
                    lastSentLabel = label,
                    statusMessage = if (!ok && streak >= 2) {
                        "TX Failed ($streak)! TV Bluetooth me Phone ko 1 baar Unpair/Forget karke dubara pair karein (${it.hidMode.label})."
                    } else if (ok && it.packetsSent == 0L) {
                        "TX Working ✓ (${it.hidMode.label}) — Ready for TV UI & PPSSPP!"
                    } else {
                        it.statusMessage
                    }
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun loadPairedDevices(adapter: BluetoothAdapter): List<BtPairedDeviceInfo> {
        val activeAddr = connectedHost?.address.orEmpty()
        return try {
            adapter.bondedDevices.orEmpty().map { dev ->
                val name = safeDeviceName(dev)
                val majorClass = try {
                    dev.bluetoothClass?.majorDeviceClass ?: 0
                } catch (_: Exception) {
                    0
                }
                val lower = name.lowercase()
                val isTv = majorClass == BluetoothClass.Device.Major.AUDIO_VIDEO ||
                    lower.contains("tv") ||
                    lower.contains("bravia") ||
                    lower.contains("android") ||
                    lower.contains("shield") ||
                    lower.contains("mi box") ||
                    lower.contains("mibox") ||
                    lower.contains("fire") ||
                    lower.contains("google") ||
                    lower.contains("tcl") ||
                    lower.contains("xiaomi") ||
                    lower.contains("oneplus") ||
                    lower.contains("samsung") ||
                    lower.contains("lg") ||
                    lower.contains("hisense") ||
                    lower.contains("sony") ||
                    lower.contains("realme") ||
                    lower.contains("vu") ||
                    lower.contains("acer")
                BtPairedDeviceInfo(
                    name = name,
                    address = dev.address.orEmpty(),
                    isLikelyTv = isTv,
                    isConnected = activeAddr.isNotEmpty() && activeAddr.equals(dev.address, ignoreCase = true)
                )
            }.sortedWith(
                compareByDescending<BtPairedDeviceInfo> { it.isConnected }
                    .thenByDescending { it.isLikelyTv }
                    .thenBy { it.name.lowercase() }
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read bonded Bluetooth devices: ${e.message}")
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeDeviceName(device: BluetoothDevice?): String {
        if (device == null) return "Android TV"
        return try {
            device.name?.takeIf { it.isNotBlank() } ?: device.address ?: "Android TV"
        } catch (_: Exception) {
            device.address ?: "Android TV"
        }
    }
}

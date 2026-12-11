package com.example.localcast.remote

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppQosSettings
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
    val connectionState: BtGamepadConnectionState = BtGamepadConnectionState.DISCONNECTED,
    val connectedDeviceName: String = "",
    val connectedDeviceAddress: String = "",
    val pairedDevices: List<BtPairedDeviceInfo> = emptyList(),
    val statusMessage: String = ""
) {
    val isConnected: Boolean
        get() = connectionState == BtGamepadConnectionState.CONNECTED && connectedDeviceAddress.isNotBlank()
}

/**
 * Hardware-level Bluetooth HID Gamepad engine (Android 9+ / API 28+).
 *
 * Registers this Android Phone as a genuine physical Bluetooth Gamepad
 * (`BluetoothProfile.HID_DEVICE`) using a standard USB/Bluetooth HID Gamepad
 * Report Descriptor mapped 1:1 to Linux `hid-input.c` (`HID_GD_GAMEPAD` -> `BTN_GAMEPAD`)
 * and Android's `/system/usr/keylayout/Generic.kl`:
 *
 * - Button 1  (Bit 0)  -> KEYCODE_BUTTON_A      (PSP Cross ✕)
 * - Button 2  (Bit 1)  -> KEYCODE_BUTTON_B      (PSP Circle ○)
 * - Button 3  (Bit 2)  -> KEYCODE_BUTTON_C      (Center OK)
 * - Button 4  (Bit 3)  -> KEYCODE_BUTTON_X      (PSP Square □)
 * - Button 5  (Bit 4)  -> KEYCODE_BUTTON_Y      (PSP Triangle △)
 * - Button 6  (Bit 5)  -> KEYCODE_BUTTON_Z      (PPSSPP Skip / Fast-Forward »»)
 * - Button 7  (Bit 6)  -> KEYCODE_BUTTON_L1     (PSP L1)
 * - Button 8  (Bit 7)  -> KEYCODE_BUTTON_R1     (PSP R1)
 * - Button 9  (Bit 8)  -> KEYCODE_BUTTON_L2     (PSP L2)
 * - Button 10 (Bit 9)  -> KEYCODE_BUTTON_R2     (PSP R2)
 * - Button 11 (Bit 10) -> KEYCODE_BUTTON_SELECT (PSP SELECT)
 * - Button 12 (Bit 11) -> KEYCODE_BUTTON_START  (PSP START)
 * - Button 13 (Bit 12) -> KEYCODE_BUTTON_MODE   (Home / Menu)
 * - Hat Switch         -> AXIS_HAT_X / AXIS_HAT_Y + DPAD_UP/DOWN/LEFT/RIGHT (8-way)
 * - Left Stick X / Y   -> AXIS_X / AXIS_Y (-127..+127 smooth 360° analog!)
 *
 * Because Android TV's kernel recognizes the phone as a real physical Bluetooth
 * controller, PPSSPP Control Mapping & gameplay receive every single button and
 * analog axis directly with ~5-10ms latency — no root, no ADB, and no IME/SurfaceView
 * InputConnection limitations.
 */
object LocalCastBluetoothGamepad {

    private const val TAG = "LocalCastBtGamepad"
    private const val REPORT_ID_GAMEPAD: Byte = 0x01
    private const val TAP_HOLD_MS = 55L

    // Bit masks matching Linux BTN_GAMEPAD (304 + bit) -> Android Generic.kl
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

    /**
     * Standard 7-byte HID Gamepad Report Descriptor (Report ID 1):
     * - Bytes 0..1: 16 buttons (2 bytes)
     * - Byte 2: 4-bit Hat Switch (0..7 = 0°..315°, 8 = null/center) + 4-bit padding
     * - Bytes 3..6: 4 signed 8-bit axes X, Y, Z, Rz (-127..127)
     */
    private val GAMEPAD_REPORT_DESCRIPTOR = byteArrayOf(
        0x05.toByte(), 0x01.toByte(),             // Usage Page (Generic Desktop Ctrls)
        0x09.toByte(), 0x05.toByte(),             // Usage (Game Pad)
        0xA1.toByte(), 0x01.toByte(),             // Collection (Application)
        0x85.toByte(), REPORT_ID_GAMEPAD,         //   Report ID (1)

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
        0x65.toByte(), 0x14.toByte(),             //   Unit (System: English Rotation, Degrees)
        0x75.toByte(), 0x04.toByte(),             //   Report Size (4)
        0x95.toByte(), 0x01.toByte(),             //   Report Count (1)
        0x81.toByte(), 0x42.toByte(),             //   Input (Data,Var,Abs,Null State)
        0x75.toByte(), 0x04.toByte(),             //   Report Size (4)
        0x95.toByte(), 0x01.toByte(),             //   Report Count (1)
        0x81.toByte(), 0x03.toByte(),             //   Input (Const,Var,Abs)

        // Left Stick (X, Y) + Right Stick (Z, Rz): 4 signed bytes (-127..127)
        // Reset global Physical Min/Max and Unit after Hat Switch!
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
        Thread(runnable, "LocalCast-BtHidGamepad").apply {
            priority = Thread.MAX_PRIORITY
            isDaemon = true
        }
    }
    private val mainHandler = Handler(Looper.getMainLooper())

    private val reportLock = Any()
    private var buttonsMask: Int = 0
    private var dpadUp: Boolean = false
    private var dpadDown: Boolean = false
    private var dpadLeft: Boolean = false
    private var dpadRight: Boolean = false
    private var leftStickX: Int = 0
    private var leftStickY: Int = 0
    private var lastSentReport: ByteArray? = null

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var bluetoothAdapter: BluetoothAdapter? = null

    @Volatile
    private var hidDeviceProxy: Any? = null // BluetoothHidDevice on API 28+

    @Volatile
    private var connectedHost: BluetoothDevice? = null

    @Volatile
    private var pendingConnectAddress: String? = null

    @Volatile
    private var proxyRequested: Boolean = false

    val isConnected: Boolean
        get() = _state.value.isConnected && connectedHost != null && hidDeviceProxy != null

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

    private fun resolveAdapter(context: Context): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    fun refreshState(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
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
    }

    fun ensureInitializedAndRegistered(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        refreshState(ctx)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _state.update { it.copy(statusMessage = "Bluetooth HID Gamepad requires Android 9+") }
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
            if (!_state.value.isAppRegistered) {
                registerHidAppApi28(hidDeviceProxy as BluetoothHidDevice)
            } else {
                syncAlreadyConnectedHostApi28(hidDeviceProxy as BluetoothHidDevice)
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
                registerHidAppApi28(hid)
            }

            override fun onServiceDisconnected(profile: Int) {
                if (profile != BluetoothProfile.HID_DEVICE) return
                Log.w(TAG, "BluetoothHidDevice profile proxy disconnected.")
                hidDeviceProxy = null
                connectedHost = null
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
                _state.update { it.copy(statusMessage = "This phone does not support Bluetooth HID Gamepad profile") }
            }
        } catch (e: Exception) {
            proxyRequested = false
            Log.e(TAG, "getProfileProxy(HID_DEVICE) failed: ${e.message}")
            _state.update { it.copy(statusMessage = "Bluetooth HID init failed: ${e.message}") }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun registerHidAppApi28(hid: BluetoothHidDevice) {
        val sdp = BluetoothHidDeviceAppSdpSettings(
            "LocalCast PSP Controller",
            "Wireless PSP Gamepad for Android TV & PPSSPP",
            "LocalCast",
            BluetoothHidDevice.SUBCLASS2_GAMEPAD,
            GAMEPAD_REPORT_DESCRIPTOR
        )
        val outQos = BluetoothHidDeviceAppQosSettings(
            BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
            800,
            9,
            0,
            11250,
            BluetoothHidDeviceAppQosSettings.MAX
        )

        val callback = object : BluetoothHidDevice.Callback() {
            override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                Log.i(TAG, "HID onAppStatusChanged: registered=$registered, plugged=${pluggedDevice?.address}")
                _state.update {
                    it.copy(
                        isAppRegistered = registered,
                        statusMessage = if (registered) {
                            "Gamepad ready — tap your Android TV below to connect"
                        } else {
                            "Gamepad unregistered"
                        }
                    )
                }
                if (registered) {
                    val pendingAddr = pendingConnectAddress
                    if (pendingAddr != null) {
                        pendingConnectAddress = null
                        connectByAddressInternalApi28(hid, pendingAddr)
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
                Log.i(TAG, "HID onConnectionStateChanged: device=$devName ($devAddr), state=$state")
                when (state) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        connectedHost = device
                        synchronized(reportLock) {
                            lastSentReport = null
                        }
                        _state.update {
                            it.copy(
                                connectionState = BtGamepadConnectionState.CONNECTED,
                                connectedDeviceName = devName,
                                connectedDeviceAddress = devAddr,
                                statusMessage = "Connected to $devName — Ready for PPSSPP!"
                            )
                        }
                        // Send initial neutral report so Android TV registers controller immediately
                        releaseAllInputs()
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
                    val report = synchronized(reportLock) { buildReportBytesLocked() }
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
            val started = hid.registerApp(sdp, null, outQos, hidExecutor, callback)
            Log.i(TAG, "hid.registerApp() returned $started")
            if (!started) {
                _state.update { it.copy(statusMessage = "Could not register Bluetooth Gamepad. Try toggling Bluetooth OFF/ON.") }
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
            val connected = hid.connectedDevices
            val host = connected.firstOrNull()
            if (host != null) {
                connectedHost = host
                val devName = safeDeviceName(host)
                _state.update {
                    it.copy(
                        connectionState = BtGamepadConnectionState.CONNECTED,
                        connectedDeviceName = devName,
                        connectedDeviceAddress = host.address.orEmpty(),
                        statusMessage = "Connected to $devName — Ready for PPSSPP!"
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
        if (hid == null || !_state.value.isAppRegistered) {
            pendingConnectAddress = address
            _state.update {
                it.copy(
                    connectionState = BtGamepadConnectionState.CONNECTING,
                    statusMessage = "Initializing Bluetooth Gamepad..."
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
                // Disconnect any previous host cleanly first
                val prev = connectedHost
                if (prev != null && !prev.address.equals(device.address, ignoreCase = true)) {
                    try {
                        hid.disconnect(prev)
                    } catch (_: Exception) {}
                }
                val ok = hid.connect(device)
                Log.i(TAG, "hid.connect($devName) -> $ok")
                if (!ok) {
                    _state.update {
                        it.copy(
                            connectionState = BtGamepadConnectionState.DISCONNECTED,
                            statusMessage = "TV did not accept HID yet. On TV open Bluetooth Settings & tap your phone name."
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
                try {
                    hid.disconnect(host)
                } catch (_: Exception) {}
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
     * Returns true if delivered via Bluetooth HID, false if not connected (caller can fallback to Wi-Fi).
     */
    fun handlePspAction(action: TvRemoteAction, eventType: TvRemoteEventType): Boolean {
        if (!isConnected) return false

        if (action == TvRemoteAction.GAME_RELEASE_ALL) {
            releaseAllInputs()
            return true
        }

        if (eventType == TvRemoteEventType.TAP) {
            applyActionState(action, pressed = true)
            mainHandler.postDelayed({
                applyActionState(action, pressed = false)
            }, TAP_HOLD_MS)
            return true
        }

        return applyActionState(action, pressed = (eventType == TvRemoteEventType.DOWN))
    }

    /**
     * Sends smooth 360° analog stick coordinates (`normX`, `normY` in `-1f..+1f`)
     * directly to Android TV's hardware `AXIS_X` and `AXIS_Y`.
     */
    fun sendAnalogAxes(normX: Float, normY: Float): Boolean {
        if (!isConnected) return false
        val targetX = (normX.coerceIn(-1f, 1f) * 127f).roundToInt().coerceIn(-127, 127)
        val targetY = (normY.coerceIn(-1f, 1f) * 127f).roundToInt().coerceIn(-127, 127)

        val reportToSend: ByteArray? = synchronized(reportLock) {
            val isSnappingToCenter = targetX == 0 && targetY == 0 && (leftStickX != 0 || leftStickY != 0)
            val deltaX = abs(targetX - leftStickX)
            val deltaY = abs(targetY - leftStickY)
            if (!isSnappingToCenter && deltaX < 2 && deltaY < 2) {
                return true
            }
            leftStickX = targetX
            leftStickY = targetY
            buildIfChangedLocked(force = isSnappingToCenter)
        }
        if (reportToSend != null) {
            transmitReport(reportToSend)
        }
        return true
    }

    fun releaseAllInputs() {
        val report = synchronized(reportLock) {
            resetLocalInputsLocked()
            buildIfChangedLocked(force = true)
        }
        if (report != null) {
            transmitReport(report)
        }
    }

    private fun applyActionState(action: TvRemoteAction, pressed: Boolean): Boolean {
        val reportToSend: ByteArray? = synchronized(reportLock) {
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
                TvRemoteAction.HOME -> setButtonBitLocked(BIT_MODE_HOME, pressed)
                TvRemoteAction.ANALOG_UP -> leftStickY = if (pressed) -127 else if (leftStickY < 0) 0 else leftStickY
                TvRemoteAction.ANALOG_DOWN -> leftStickY = if (pressed) 127 else if (leftStickY > 0) 0 else leftStickY
                TvRemoteAction.ANALOG_LEFT -> leftStickX = if (pressed) -127 else if (leftStickX < 0) 0 else leftStickX
                TvRemoteAction.ANALOG_RIGHT -> leftStickX = if (pressed) 127 else if (leftStickX > 0) 0 else leftStickX
                else -> return false
            }
            buildIfChangedLocked(force = false)
        }

        if (reportToSend != null) {
            transmitReport(reportToSend)
        }
        return true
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

    private fun buildReportBytesLocked(): ByteArray {
        return byteArrayOf(
            (buttonsMask and 0xFF).toByte(),
            ((buttonsMask ushr 8) and 0xFF).toByte(),
            computeHatSwitchLocked(),
            leftStickX.toByte(),
            leftStickY.toByte(),
            0x00,
            0x00
        )
    }

    private fun buildIfChangedLocked(force: Boolean): ByteArray? {
        val next = buildReportBytesLocked()
        val prev = lastSentReport
        if (!force && prev != null && prev.contentEquals(next)) {
            return null
        }
        lastSentReport = next.copyOf()
        return next
    }

    @SuppressLint("MissingPermission")
    private fun transmitReport(report: ByteArray) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDeviceProxy as? BluetoothHidDevice ?: return
        val host = connectedHost ?: return
        hidExecutor.execute {
            try {
                hid.sendReport(host, REPORT_ID_GAMEPAD.toInt(), report)
            } catch (e: Exception) {
                Log.w(TAG, "sendReport failed: ${e.message}")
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

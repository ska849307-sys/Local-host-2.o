package com.example.localcast.ui.mobile

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localcast.remote.BtGamepadConnectionState
import com.example.localcast.remote.LocalCastBluetoothGamepad
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BluetoothGamepadConnectDialog(
    isWifiTvConnected: Boolean,
    onOpenTvBluetoothSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val btState by LocalCastBluetoothGamepad.state.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context)
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context)
    }

    LaunchedEffect(Unit) {
        if (LocalCastBluetoothGamepad.hasBluetoothPermissions(context)) {
            LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context)
        } else {
            LocalCastBluetoothGamepad.refreshState(context)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurface)
                .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
                .testTag("bt_gamepad_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (btState.isConnected) NeonEmerald.copy(alpha = 0.18f)
                                else CyanAccent.copy(alpha = 0.16f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (btState.isConnected) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                            contentDescription = "Bluetooth Gamepad",
                            tint = if (btState.isConnected) NeonEmerald else CyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "PPSSPP Bluetooth Gamepad",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                btState.isConnected -> "Connected: ${btState.connectedDeviceName}"
                                btState.connectionState == BtGamepadConnectionState.CONNECTING -> "Connecting..."
                                !btState.isSupported -> "Requires Android 9+"
                                else -> "Real hardware controller for Android TV & PPSSPP"
                            },
                            color = if (btState.isConnected) NeonEmerald else TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = { LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context) },
                    modifier = Modifier.size(36.dp).testTag("bt_gamepad_refresh_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = CyanAccent, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp).testTag("bt_gamepad_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }

            // Status / Permission / Bluetooth Enable Banner
            if (!btState.isSupported) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CoralWarning.copy(alpha = 0.14f))
                        .border(1.dp, CoralWarning.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Bluetooth HID Gamepad requires Android 9 or newer.",
                        color = CoralWarning,
                        fontSize = 12.sp
                    )
                }
            } else if (!btState.hasPermission) {
                Button(
                    onClick = {
                        val perms = LocalCastBluetoothGamepad.requiredBluetoothPermissions()
                        if (perms.isNotEmpty()) {
                            permissionLauncher.launch(perms)
                        } else {
                            LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPending),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("bt_gamepad_grant_permission_button")
                ) {
                    Text("Allow Bluetooth Permission", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            } else if (!btState.isBluetoothEnabled) {
                Button(
                    onClick = {
                        try {
                            enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                        } catch (_: Exception) {
                            try {
                                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                            } catch (_: Exception) {}
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("bt_gamepad_turn_on_bt_button")
                ) {
                    Text("Turn ON Phone Bluetooth", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            } else if (btState.isConnected) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonEmerald.copy(alpha = 0.14f))
                        .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connected as Hardware PSP Controller",
                            color = NeonEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "PPSSPP Control Mapping me ab ✕ ○ □ △ L1 R1 L2 R2 SELECT START SKIP, D-Pad & 360° Analog sab kam karenge.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { LocalCastBluetoothGamepad.disconnect() },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("bt_gamepad_disconnect_button")
                    ) {
                        Text("Disconnect", color = CoralWarning, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Quick pairing instructions + 1-tap actions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceCard)
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "PPSSPP Control Mapping Fix (2 Steps):",
                        color = CyanAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1. Agar Phone & TV pehle se Bluetooth paired nahi hain, to 'Make Phone Visible' dabakar TV Bluetooth Settings me apna Phone pair karein.\n2. Niche apna Android TV tap karein — Phone real hardware PSP Gamepad ban jayega!",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                LocalCastBluetoothGamepad.ensureInitializedAndRegistered(context)
                                try {
                                    val discoverable = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                        putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 180)
                                    }
                                    context.startActivity(discoverable)
                                } catch (_: Exception) {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                                    } catch (_: Exception) {}
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("bt_gamepad_make_visible_button")
                        ) {
                            Text("Make Phone Visible", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        if (isWifiTvConnected) {
                            OutlinedButton(
                                onClick = onOpenTvBluetoothSettings,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("bt_gamepad_open_tv_bt_button")
                            ) {
                                Text("Open TV Bluetooth", color = AmberPending, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                                    } catch (_: Exception) {}
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).testTag("bt_gamepad_phone_bt_settings_button")
                            ) {
                                Text("Phone BT Settings", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (btState.statusMessage.isNotBlank()) {
                Text(
                    text = btState.statusMessage,
                    color = if (btState.isConnected) NeonEmerald else AmberPending,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Paired Bluetooth Devices List
            if (btState.isSupported && btState.hasPermission && btState.isBluetoothEnabled) {
                Text(
                    text = "Paired Bluetooth Devices (Tap Android TV to Connect)",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (btState.pairedDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkBackground)
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No paired Bluetooth devices found. Pair your Android TV in Bluetooth Settings first, then tap Refresh.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 210.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(btState.pairedDevices, key = { it.address }) { dev ->
                            val isThisConnected = btState.isConnected && btState.connectedDeviceAddress.equals(dev.address, ignoreCase = true)
                            val isThisConnecting = btState.connectionState == BtGamepadConnectionState.CONNECTING &&
                                btState.connectedDeviceAddress.equals(dev.address, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isThisConnected) NeonEmerald.copy(alpha = 0.14f) else DarkSurfaceCard)
                                    .border(
                                        1.dp,
                                        when {
                                            isThisConnected -> NeonEmerald
                                            dev.isLikelyTv -> CyanAccent.copy(alpha = 0.55f)
                                            else -> DarkBorder
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (isThisConnected) {
                                            LocalCastBluetoothGamepad.disconnect()
                                        } else {
                                            LocalCastBluetoothGamepad.connectToDevice(context, dev.address)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("bt_device_item_${dev.address}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (dev.isLikelyTv) Icons.Default.Tv else Icons.Default.Bluetooth,
                                        contentDescription = null,
                                        tint = if (isThisConnected) NeonEmerald else if (dev.isLikelyTv) CyanAccent else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = dev.name,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (dev.isLikelyTv) "Android TV • ${dev.address}" else dev.address,
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isThisConnected -> NeonEmerald.copy(alpha = 0.22f)
                                                isThisConnecting -> AmberPending.copy(alpha = 0.22f)
                                                else -> DarkSurfaceVariant
                                            }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isThisConnected -> "Connected ✓"
                                            isThisConnecting -> "Connecting..."
                                            else -> "Connect"
                                        },
                                        color = when {
                                            isThisConnected -> NeonEmerald
                                            isThisConnecting -> AmberPending
                                            else -> CyanAccent
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

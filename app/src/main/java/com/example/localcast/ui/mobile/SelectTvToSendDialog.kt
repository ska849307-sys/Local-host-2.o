package com.example.localcast.ui.mobile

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WifiFind
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localcast.model.ConnectedClient
import com.example.localcast.remote.TvStatusInfo
import com.example.localcast.transfer.DiscoveredTvReceiver
import com.example.localcast.transfer.QueuedSendFile
import com.example.localcast.transfer.formatFileSizeBytes
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class TvTargetCandidate(
    val ipAddress: String,
    val deviceName: String,
    val latencyMs: Long? = null,
    val isVerifiedReady: Boolean = false
)

@Composable
fun SelectTvToSendDialog(
    filesToSend: List<QueuedSendFile>,
    tvIpInput: String,
    onTvIpInputChange: (String) -> Unit,
    tvStatus: TvStatusInfo?,
    latencyMs: Long?,
    discoveredTvs: List<DiscoveredTvReceiver>,
    pairedClients: List<ConnectedClient>,
    isScanningTvs: Boolean,
    onScanTv: () -> Unit,
    onCheckTv: (String) -> Unit,
    onConfirmSendToIp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val totalBytes = remember(filesToSend) { filesToSend.sumOf { it.sizeBytes } }

    // Auto-scan and verify existing TV IP as soon as the dialog opens after clicking Send
    LaunchedEffect(Unit) {
        if (tvIpInput.isNotBlank()) {
            onCheckTv(tvIpInput.trim())
        }
        if (!isScanningTvs) {
            onScanTv()
        }
    }

    val tvCandidates = remember(discoveredTvs, pairedClients, tvStatus, latencyMs) {
        val map = linkedMapOf<String, TvTargetCandidate>()
        tvStatus?.let { st ->
            if (st.ipAddress.isNotBlank()) {
                map[st.ipAddress] = TvTargetCandidate(
                    ipAddress = st.ipAddress,
                    deviceName = st.deviceName.ifBlank { "Android TV" },
                    latencyMs = latencyMs,
                    isVerifiedReady = true
                )
            }
        }
        discoveredTvs.forEach { tv ->
            val existing = map[tv.ipAddress]
            if (existing == null) {
                map[tv.ipAddress] = TvTargetCandidate(
                    ipAddress = tv.ipAddress,
                    deviceName = tv.deviceName.ifBlank { "Android TV" },
                    latencyMs = tv.latencyMs,
                    isVerifiedReady = true
                )
            }
        }
        pairedClients.forEach { client ->
            if (client.ipAddress.isNotBlank() && !map.containsKey(client.ipAddress)) {
                map[client.ipAddress] = TvTargetCandidate(
                    ipAddress = client.ipAddress,
                    deviceName = client.name.ifBlank { "Paired TV" },
                    latencyMs = null,
                    isVerifiedReady = false
                )
            }
        }
        map.values.toList()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                .testTag("select_tv_send_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (tvCandidates.isNotEmpty()) NeonEmerald else AmberPending)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Select or Scan Android TV",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp).testTag("select_tv_dialog_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Summary of selected files to send
                val summarySize = if (totalBytes > 0L) " • ${formatFileSizeBytes(totalBytes)}" else ""
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonEmerald.copy(alpha = 0.12f))
                        .border(1.dp, NeonEmerald.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = if (filesToSend.size == 1) {
                            "Sending: ${filesToSend.first().name}$summarySize"
                        } else {
                            "Sending ${filesToSend.size} files$summarySize"
                        },
                        color = NeonEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Scan TV row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isScanningTvs) "Scanning Wi-Fi for Android TV..." else "Available Android TVs",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = onScanTv,
                        enabled = !isScanningTvs,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("share_scan_tv_btn")
                    ) {
                        if (isScanningTvs) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = CyanAccent
                            )
                        } else {
                            Icon(
                                Icons.Default.WifiFind,
                                contentDescription = "Scan TV",
                                tint = CyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isScanningTvs) "Scanning..." else "Scan TV",
                            color = CyanAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Discovered TV list — 1 tap immediately starts sending
                if (tvCandidates.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 210.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tvCandidates, key = { it.ipAddress }) { tv ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (tv.isVerifiedReady) NeonEmerald.copy(alpha = 0.55f) else DarkBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onTvIpInputChange(tv.ipAddress)
                                        onConfirmSendToIp(tv.ipAddress)
                                    }
                                    .testTag("tv_target_card_${tv.ipAddress}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(NeonEmerald.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Tv,
                                            contentDescription = tv.deviceName,
                                            tint = NeonEmerald,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tv.deviceName,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val pingTxt = tv.latencyMs?.let { " • ${it}ms" } ?: ""
                                        Text(
                                            text = "${tv.ipAddress}$pingTxt",
                                            color = if (tv.isVerifiedReady) NeonEmerald else TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(NeonEmerald)
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "Send",
                                            color = Color.Black,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (!isScanningTvs) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "No TV auto-detected yet. Open LocalCast on your Android TV (same Wi-Fi/Hotspot) and tap Scan TV, or enter TV IP below.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                HorizontalDivider(color = DarkBorder)

                // Manual TV IP entry + direct Send button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = tvIpInput,
                        onValueChange = onTvIpInputChange,
                        placeholder = { Text("TV IP (e.g. 192.168.1.12)", color = TextMuted, fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_tv_ip_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Button(
                        onClick = {
                            val clean = tvIpInput.trim()
                            if (clean.isNotBlank()) {
                                onConfirmSendToIp(clean)
                            }
                        },
                        enabled = tvIpInput.trim().isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("share_verify_tv_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Send", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

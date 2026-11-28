package com.example.localcast.ui.mobile

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WifiFind
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.model.TransferStatus
import com.example.localcast.transfer.FileShareTransferTask
import com.example.localcast.transfer.QueuedSendFile
import com.example.localcast.transfer.SharedFileCategory
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private fun extractQueuedFileFromUri(
    context: Context,
    uri: Uri,
    fallbackMime: String = "application/octet-stream"
): QueuedSendFile {
    var name = uri.lastPathSegment?.substringAfterLast('/') ?: "Shared_File"
    var sizeBytes = 0L
    try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nIdx >= 0) cursor.getString(nIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                if (sIdx >= 0 && !cursor.isNull(sIdx)) sizeBytes = cursor.getLong(sIdx)
            }
        }
    } catch (_: Exception) {}

    val mime = context.contentResolver.getType(uri)?.takeIf { it.isNotBlank() } ?: fallbackMime
    return QueuedSendFile(
        uri = uri,
        name = name,
        sizeBytes = sizeBytes,
        mimeType = mime,
        category = SharedFileCategory.detect(name, mime)
    )
}

private fun categoryAccentColor(category: SharedFileCategory): Color = when (category) {
    SharedFileCategory.APK -> NeonEmerald
    SharedFileCategory.VIDEO -> ElectricBlue
    SharedFileCategory.PHOTO -> CyanAccent
    SharedFileCategory.AUDIO -> Color(0xFFB388FF)
    SharedFileCategory.DOCUMENT -> AmberPending
}

private fun categoryIcon(category: SharedFileCategory): ImageVector = when (category) {
    SharedFileCategory.APK -> Icons.Default.Android
    SharedFileCategory.VIDEO -> Icons.Default.Movie
    SharedFileCategory.PHOTO -> Icons.Default.Image
    SharedFileCategory.AUDIO -> Icons.Default.MusicNote
    SharedFileCategory.DOCUMENT -> Icons.AutoMirrored.Filled.InsertDriveFile
}

@Composable
fun MobileShareFileScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val serverInfo by viewModel.serverInfo.collectAsState()
    val targetTvIp by viewModel.targetTvIp.collectAsState()
    val tvStatus by viewModel.tvStatusInfo.collectAsState()
    val latency by viewModel.remoteLatency.collectAsState()
    val discoveredTvs by viewModel.discoveredTvReceivers.collectAsState()
    val isScanningTvs by viewModel.isScanningTvs.collectAsState()
    val shareTransfers by viewModel.shareTransfers.collectAsState()
    val mediaItems by viewModel.mediaItems.collectAsState()
    val pendingExternalFiles by viewModel.pendingExternalShareFiles.collectAsState()
    val externalShareBanner by viewModel.externalShareStatusBanner.collectAsState()

    val firstPairedClientIp = serverInfo.connectedClients.firstOrNull()?.ipAddress.orEmpty()
    val initialIp = remember(targetTvIp, firstPairedClientIp) {
        targetTvIp.ifBlank { firstPairedClientIp }
    }
    var tvIpInput by remember(initialIp) { mutableStateOf(initialIp) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var mediaFilter by remember { mutableStateOf("VIDEOS") }
    var mediaQuery by remember { mutableStateOf("") }
    val selectedQueue = remember { mutableStateListOf<QueuedSendFile>() }

    // Keep combined queue (manually picked + shared from Android Share Sheet)
    val combinedQueue = remember(selectedQueue.toList(), pendingExternalFiles) {
        (pendingExternalFiles + selectedQueue).distinctBy { "${it.uri}_${it.name}" }
    }

    // Probe connected TV or auto-scan on first open (skip duplicate scan if external share is already scanning)
    LaunchedEffect(Unit) {
        if (tvIpInput.isNotBlank()) {
            viewModel.checkTvStatus(tvIpInput)
            viewModel.pingConnectedTv(tvIpInput)
        } else if (!isScanningTvs && pendingExternalFiles.isEmpty()) {
            viewModel.scanForTvReceivers()
        }
    }

    // Auto-select first discovered TV if input is empty
    LaunchedEffect(discoveredTvs) {
        if (tvIpInput.isBlank() && discoveredTvs.isNotEmpty()) {
            val first = discoveredTvs.first()
            tvIpInput = first.ipAddress
            viewModel.setTargetTvIp(first.ipAddress)
            viewModel.checkTvStatus(first.ipAddress)
        }
    }

    fun addPickedUris(uris: List<Uri>, fallbackMime: String) {
        if (uris.isEmpty()) return
        var added = 0
        uris.forEach { uri ->
            val q = extractQueuedFileFromUri(context, uri, fallbackMime)
            if (selectedQueue.none { it.uri == q.uri && it.name == q.name }) {
                selectedQueue.add(q)
                added++
            }
        }
        if (added > 0) {
            Toast.makeText(context, "$added file(s) ready to send", Toast.LENGTH_SHORT).show()
        }
    }

    // Zero-permission SAF multi-file pickers (Google Play compliant)
    val anyFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> addPickedUris(uris, "application/octet-stream") }

    val apkFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> addPickedUris(uris, "application/vnd.android.package-archive") }

    val videoFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> addPickedUris(uris, "video/mp4") }

    val photoAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> addPickedUris(uris, "image/*") }

    val activeUploads = remember(shareTransfers) {
        shareTransfers.filter { it.status == TransferStatus.ACTIVE || it.status == TransferStatus.PENDING }
    }

    fun startSendingQueue() {
        val cleanIp = tvIpInput.trim()
        if (cleanIp.isBlank()) {
            Toast.makeText(context, "Pehle TV scan karein ya TV IP address dalein", Toast.LENGTH_SHORT).show()
            viewModel.scanForTvReceivers()
            return
        }
        val toSend = combinedQueue
        if (toSend.isEmpty()) {
            Toast.makeText(context, "Koi file, video ya APK select karein", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.setTargetTvIp(cleanIp)
        viewModel.sendFilesToTv(cleanIp, toSend)
        selectedQueue.clear()
        viewModel.clearPendingExternalShareFiles()
        Toast.makeText(context, "TV par file bhejna start ho gaya!", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        ScreenHeader(
            title = "Share File to TV",
            onBack = onBack,
            trailing = {
                if (activeUploads.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyanAccent.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${activeUploads.size} Sending",
                            color = CyanAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        )

        // Target Android TV Connection Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .border(
                    1.dp,
                    if (tvStatus != null && tvStatus?.ipAddress == tvIpInput.trim()) NeonEmerald.copy(alpha = 0.55f) else DarkBorder,
                    RoundedCornerShape(18.dp)
                )
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (tvStatus != null && tvStatus?.ipAddress == tvIpInput.trim()) NeonEmerald else AmberPending
                                )
                        )
                        Spacer(Modifier.width(8.dp))
                        val statusLabel = if (tvStatus != null && tvStatus?.ipAddress == tvIpInput.trim()) {
                            val pingTxt = latency?.let { " • ${it}ms" } ?: ""
                            "${tvStatus?.deviceName ?: "Android TV"} Ready$pingTxt"
                        } else {
                            "Select or Scan Android TV"
                        }
                        Text(
                            text = statusLabel,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.scanForTvReceivers() },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = tvIpInput,
                        onValueChange = { tvIpInput = it },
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
                                viewModel.setTargetTvIp(clean)
                                viewModel.checkTvStatus(clean)
                                viewModel.pingConnectedTv(clean)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("share_verify_tv_btn")
                    ) {
                        Text("Connect", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // Discovered TV chips + already paired TV clients
                val quickTvList = remember(discoveredTvs, serverInfo.connectedClients) {
                    val map = linkedMapOf<String, String>()
                    discoveredTvs.forEach { map[it.ipAddress] = "${it.deviceName} (${it.ipAddress})" }
                    serverInfo.connectedClients.forEach { client ->
                        if (client.ipAddress.isNotBlank() && !map.containsKey(client.ipAddress)) {
                            map[client.ipAddress] = "${client.name} (${client.ipAddress})"
                        }
                    }
                    map.entries.toList()
                }

                AnimatedVisibility(visible = quickTvList.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickTvList, key = { it.key }) { (ip, label) ->
                            val isSelected = tvIpInput.trim() == ip
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    tvIpInput = ip
                                    viewModel.setTargetTvIp(ip)
                                    viewModel.checkTvStatus(ip)
                                    viewModel.pingConnectedTv(ip)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Tv,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonEmerald.copy(alpha = 0.22f),
                                    selectedLabelColor = NeonEmerald,
                                    selectedLeadingIconColor = NeonEmerald,
                                    containerColor = DarkSurface,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Tabs: Send Files | Phone Media | Transfers
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = CyanAccent,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CyanAccent
                    )
                }
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Pick & Send", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Phone Media", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = {
                    val countSuffix = if (shareTransfers.isNotEmpty()) " (${shareTransfers.size})" else ""
                    Text("History$countSuffix", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            )
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // External Share Sheet Auto-Send Status Banner
                    if (!externalShareBanner.isNullOrBlank()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NeonEmerald.copy(alpha = 0.14f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = externalShareBanner ?: "",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.dismissExternalShareStatusBanner() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Live Active Uploads right at the top
                    if (activeUploads.isNotEmpty()) {
                        item {
                            Text(
                                text = "Sending to TV Now",
                                color = CyanAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        items(activeUploads, key = { it.id }) { task ->
                            ShareTransferTaskCard(
                                task = task,
                                onCancel = { viewModel.cancelShareTransfer(task.id) },
                                onRetry = null
                            )
                        }
                    }

                    // 4 Big Quick-Pick File Tiles
                    item {
                        Text(
                            text = "Select Files to Send",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShareQuickPickTile(
                                    title = "APK File",
                                    subtitle = "Installable .apk apps",
                                    icon = Icons.Default.Android,
                                    accent = NeonEmerald,
                                    onClick = {
                                        apkFilePicker.launch(
                                            arrayOf("application/vnd.android.package-archive", "*/*")
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pick_apk_file_btn")
                                )
                                ShareQuickPickTile(
                                    title = "Any File",
                                    subtitle = "ZIP, PDF, Docs, All",
                                    icon = Icons.Default.UploadFile,
                                    accent = AmberPending,
                                    onClick = { anyFilePicker.launch(arrayOf("*/*")) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pick_any_file_btn")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShareQuickPickTile(
                                    title = "Video File",
                                    subtitle = "MP4, MKV, Movies",
                                    icon = Icons.Default.Movie,
                                    accent = ElectricBlue,
                                    onClick = { videoFilePicker.launch(arrayOf("video/*")) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pick_video_file_btn")
                                )
                                ShareQuickPickTile(
                                    title = "Photos & Audio",
                                    subtitle = "Images, MP3, Songs",
                                    icon = Icons.Default.Image,
                                    accent = CyanAccent,
                                    onClick = { photoAudioPicker.launch(arrayOf("image/*", "audio/*")) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pick_photo_audio_btn")
                                )
                            }
                        }
                    }

                    // Selected Queue (includes files shared directly via Android Share Sheet)
                    if (combinedQueue.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ready to Send (${combinedQueue.size})",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                TextButton(onClick = {
                                    selectedQueue.clear()
                                    viewModel.clearPendingExternalShareFiles()
                                }) {
                                    Text("Clear", color = CoralWarning, fontSize = 12.sp)
                                }
                            }
                        }

                        items(combinedQueue, key = { it.id }) { file ->
                            val accent = categoryAccentColor(file.category)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            categoryIcon(file.category),
                                            contentDescription = file.category.label(),
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = file.name,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${file.category.label()} • ${file.formattedSize}",
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                    IconButton(onClick = {
                                        selectedQueue.remove(file)
                                        viewModel.removePendingExternalShareFile(file.id)
                                    }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove file",
                                            tint = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { startSendingQueue() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("send_queue_to_tv_btn")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Send ${combinedQueue.size} File(s) to TV Now",
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    } else {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CyanAccent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "How to Send Files to TV",
                                        color = CyanAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "1. Open LocalCast on your Android TV (same Wi-Fi or Hotspot).",
                                        color = TextSecondary,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "2. Tap 'Scan TV' above or enter your TV IP address.",
                                        color = TextSecondary,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "3. Choose any APK, Video, Photo, ZIP, or Document — it saves straight into TV Downloads/LocalCast and shows up in TV Share Files!",
                                        color = TextSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Quick 1-Tap Send from Phone Media already indexed in LocalCast
                val filteredMedia = remember(mediaItems, mediaFilter, mediaQuery) {
                    mediaItems.filter { item ->
                        val typeOk = when (mediaFilter) {
                            "VIDEOS" -> item.type == MediaType.VIDEO
                            "PHOTOS" -> item.type == MediaType.PHOTO
                            "MUSIC" -> item.type == MediaType.AUDIO
                            else -> true
                        }
                        val queryOk = mediaQuery.isBlank() || item.name.contains(mediaQuery, ignoreCase = true)
                        typeOk && queryOk && !item.contentUri.isNullOrBlank()
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = mediaQuery,
                        onValueChange = { mediaQuery = it },
                        placeholder = { Text("Search phone videos, photos, music...", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf("VIDEOS" to "Videos", "PHOTOS" to "Photos", "MUSIC" to "Music", "ALL" to "All")
                        items(filters, key = { it.first }) { (key, label) ->
                            FilterChip(
                                selected = mediaFilter == key,
                                onClick = { mediaFilter = key },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    if (filteredMedia.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                                Text("No matching phone media found", color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    "Use the 'Pick & Send' tab to select any APK, video, or file directly from storage.",
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredMedia, key = { it.id }) { item ->
                                PhoneMediaSendRow(
                                    item = item,
                                    onSend = {
                                        val cleanIp = tvIpInput.trim()
                                        if (cleanIp.isBlank()) {
                                            Toast.makeText(context, "Pehle TV scan karein ya TV IP dalein", Toast.LENGTH_SHORT).show()
                                            viewModel.scanForTvReceivers()
                                        } else {
                                            viewModel.setTargetTvIp(cleanIp)
                                            viewModel.sendMediaItemToTv(cleanIp, item)
                                            Toast.makeText(context, "Sending '${item.name}' to TV...", Toast.LENGTH_SHORT).show()
                                            selectedTab = 2
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                // Transfers & History tab
                Column(modifier = Modifier.fillMaxSize()) {
                    if (shareTransfers.any { it.status == TransferStatus.COMPLETED || it.status == TransferStatus.FAILED }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { viewModel.clearCompletedShareTransfers() }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Clear Finished", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }

                    if (shareTransfers.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(54.dp))
                                Text("No Files Sent Yet", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "Files, videos, and APKs you send to Android TV will show live speed & status here.",
                                    color = TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(shareTransfers, key = { it.id }) { task ->
                                ShareTransferTaskCard(
                                    task = task,
                                    onCancel = if (task.status == TransferStatus.ACTIVE || task.status == TransferStatus.PENDING) {
                                        { viewModel.cancelShareTransfer(task.id) }
                                    } else null,
                                    onRetry = if (task.status == TransferStatus.FAILED && !task.sourceUri.isNullOrBlank()) {
                                        {
                                            val retryFile = QueuedSendFile(
                                                uri = Uri.parse(task.sourceUri),
                                                name = task.fileName,
                                                sizeBytes = task.totalBytes,
                                                mimeType = task.mimeType,
                                                category = task.category
                                            )
                                            viewModel.sendFilesToTv(tvIpInput.trim().ifBlank { task.targetTvIp }, listOf(retryFile))
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareQuickPickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
                }
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PhoneMediaSendRow(
    item: MediaItem,
    onSend: () -> Unit
) {
    val category = remember(item.name, item.mimeType, item.type) {
        when (item.type) {
            MediaType.VIDEO -> SharedFileCategory.VIDEO
            MediaType.PHOTO -> SharedFileCategory.PHOTO
            MediaType.AUDIO -> SharedFileCategory.AUDIO
            MediaType.DOCUMENT -> SharedFileCategory.detect(item.name, item.mimeType)
        }
    }
    val accent = categoryAccentColor(category)

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkBorder, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon(category), contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.formattedSize} • ${item.folderName}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSend,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to TV", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Send", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ShareTransferTaskCard(
    task: FileShareTransferTask,
    onCancel: (() -> Unit)?,
    onRetry: (() -> Unit)?
) {
    val accent = categoryAccentColor(task.category)
    val statusColor = when (task.status) {
        TransferStatus.COMPLETED -> NeonEmerald
        TransferStatus.FAILED -> CoralWarning
        TransferStatus.ACTIVE -> CyanAccent
        else -> AmberPending
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(categoryIcon(task.category), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.fileName,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "TV: ${task.targetTvIp} • ${task.category.label()}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                when (task.status) {
                    TransferStatus.COMPLETED -> Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = NeonEmerald, modifier = Modifier.size(20.dp))
                    TransferStatus.FAILED -> Icon(Icons.Default.ErrorOutline, contentDescription = "Failed", tint = CoralWarning, modifier = Modifier.size(20.dp))
                    else -> Text("${task.progressPercent}%", color = CyanAccent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            }

            if (task.status == TransferStatus.ACTIVE || task.status == TransferStatus.PENDING) {
                LinearProgressIndicator(
                    progress = { task.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = CyanAccent,
                    trackColor = DarkBorder
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val infoText = when (task.status) {
                    TransferStatus.COMPLETED -> "Saved on TV: ${task.savedPathOnTv ?: "Downloads/LocalCast"}"
                    TransferStatus.FAILED -> task.errorMessage ?: "Transfer failed"
                    TransferStatus.ACTIVE -> "${task.formattedProgress} • ${task.formattedSpeed}"
                    else -> "Waiting in queue..."
                }
                Text(
                    text = infoText,
                    color = if (task.status == TransferStatus.FAILED) CoralWarning else TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (onCancel != null) {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Cancel, contentDescription = "Cancel", tint = CoralWarning, modifier = Modifier.size(20.dp))
                    }
                }
                if (onRetry != null) {
                    TextButton(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = CyanAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Retry", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

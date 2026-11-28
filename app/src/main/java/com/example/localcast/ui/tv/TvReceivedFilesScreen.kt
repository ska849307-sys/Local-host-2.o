package com.example.localcast.ui.tv

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.network.LocalNetworkManager
import com.example.localcast.transfer.SharedFileCategory
import com.example.localcast.transfer.TvFileTransferHub
import com.example.localcast.transfer.TvIncomingTransferProgress
import com.example.localcast.transfer.TvReceivedFile
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.delay

private fun tvCategoryColor(category: SharedFileCategory): Color = when (category) {
    SharedFileCategory.APK -> NeonEmerald
    SharedFileCategory.VIDEO -> ElectricBlue
    SharedFileCategory.PHOTO -> CyanAccent
    SharedFileCategory.AUDIO -> Color(0xFFB388FF)
    SharedFileCategory.DOCUMENT -> AmberPending
}

private fun tvCategoryIcon(category: SharedFileCategory): ImageVector = when (category) {
    SharedFileCategory.APK -> Icons.Default.Android
    SharedFileCategory.VIDEO -> Icons.Default.Movie
    SharedFileCategory.PHOTO -> Icons.Default.Image
    SharedFileCategory.AUDIO -> Icons.Default.MusicNote
    SharedFileCategory.DOCUMENT -> Icons.AutoMirrored.Filled.InsertDriveFile
}

@Composable
fun TvReceivedFilesScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val receivedFiles by viewModel.tvReceivedFiles.collectAsState()
    val incoming by viewModel.tvIncomingTransfer.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val tvIp = remember { LocalNetworkManager.getPrimaryIpAddress() }

    var selectedCategory by remember { mutableStateOf<SharedFileCategory?>(null) }
    var fileInfoDialogTarget by remember { mutableStateOf<TvReceivedFile?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshTvReceivedFiles()
    }

    val filteredFiles = remember(receivedFiles, selectedCategory) {
        if (selectedCategory == null) receivedFiles
        else receivedFiles.filter { it.category == selectedCategory }
    }

    fun handleOpenFile(file: TvReceivedFile) {
        when (file.category) {
            SharedFileCategory.VIDEO,
            SharedFileCategory.PHOTO,
            SharedFileCategory.AUDIO -> {
                viewModel.openTvReceivedMedia(file)
            }
            SharedFileCategory.APK,
            SharedFileCategory.DOCUMENT -> {
                val opened = TvFileTransferHub.openExternally(context, file)
                if (!opened) {
                    fileInfoDialogTarget = file
                }
            }
        }
    }

    fileInfoDialogTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { fileInfoDialogTarget = null },
            containerColor = DarkSurfaceCard,
            icon = {
                Icon(
                    imageVector = tvCategoryIcon(target.category),
                    contentDescription = null,
                    tint = tvCategoryColor(target.category),
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = target.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Saved safely on TV storage:",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${target.savedLocationLabel}/${target.name}",
                        color = NeonEmerald,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (target.category == SharedFileCategory.APK) {
                            "Open your TV Downloads or File Manager app and select this APK from Downloads/LocalCast to install it."
                        } else {
                            "Open your TV Downloads or File Manager app to view this file."
                        },
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TvButton(
                    text = "Open TV Downloads",
                    icon = Icons.Default.FolderOpen,
                    isPrimary = true,
                    onClick = {
                        fileInfoDialogTarget = null
                        val ok = TvFileTransferHub.openSystemDownloadsFolder(context)
                        if (!ok) {
                            Toast.makeText(
                                context,
                                "Saved in Downloads/LocalCast/${target.name}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            },
            dismissButton = {
                TvButton(
                    text = "Close",
                    isPrimary = false,
                    onClick = { fileInfoDialogTarget = null }
                )
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding((24 + overscan).dp)
    ) {
        // Header + TV IP pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                TvHeader(title = "Share Files (${receivedFiles.size})", onBack = onBack)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonEmerald.copy(alpha = 0.14f))
                        .border(1.dp, NeonEmerald.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "TV IP: $tvIp • Ready to Receive",
                        color = NeonEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                TvNavPill("Refresh", Icons.Default.Refresh) {
                    viewModel.refreshTvReceivedFiles()
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Category Filter Row (D-Pad friendly)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val filters: List<Pair<SharedFileCategory?, String>> = listOf(
                null to "All (${receivedFiles.size})",
                SharedFileCategory.APK to "APKs (${receivedFiles.count { it.category == SharedFileCategory.APK }})",
                SharedFileCategory.VIDEO to "Videos (${receivedFiles.count { it.category == SharedFileCategory.VIDEO }})",
                SharedFileCategory.PHOTO to "Photos (${receivedFiles.count { it.category == SharedFileCategory.PHOTO }})",
                SharedFileCategory.AUDIO to "Audio (${receivedFiles.count { it.category == SharedFileCategory.AUDIO }})",
                SharedFileCategory.DOCUMENT to "Files (${receivedFiles.count { it.category == SharedFileCategory.DOCUMENT }})"
            )
            items(filters, key = { it.second }) { (cat, label) ->
                val selected = selectedCategory == cat
                val interaction = remember { MutableInteractionSource() }
                val focused by interaction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                focused -> ElectricBlue
                                selected -> CyanAccent.copy(alpha = 0.22f)
                                else -> DarkSurfaceCard
                            }
                        )
                        .border(
                            width = if (focused) 2.5.dp else 1.dp,
                            color = when {
                                focused -> TvFocusBorder
                                selected -> CyanAccent
                                else -> DarkBorder
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current
                        ) { selectedCategory = cat }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = label,
                        color = if (focused) Color.White else if (selected) CyanAccent else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Active Incoming Transfer Progress Card
        incoming?.takeIf { !it.isCompleted && !it.isFailed }?.let { active ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .border(2.dp, CyanAccent, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Receiving from ${active.senderName}: ${active.fileName}",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${active.progressPercent}% • ${active.formattedSpeed}",
                            color = CyanAccent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    LinearProgressIndicator(
                        progress = { active.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = NeonEmerald,
                        trackColor = DarkBorder
                    )
                    Text(
                        text = active.formattedProgress,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (filteredFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .border(1.5.dp, CyanAccent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(36.dp))
                        }
                        Text(
                            text = "Ready to Receive Files from Phone",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Open LocalCast on your Mobile Phone -> Tap 'Share File to TV' -> Select any Video, APK, Photo, or File and send it to TV IP: $tvIp",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(filteredFiles, key = { it.id }) { file ->
                    val interaction = remember { MutableInteractionSource() }
                    val focused by interaction.collectIsFocusedAsState()
                    val accent = tvCategoryColor(file.category)

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (focused) TvCardFocused else DarkSurfaceCard
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                if (focused) 3.dp else 1.dp,
                                if (focused) TvFocusBorder else DarkBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = interaction,
                                indication = LocalIndication.current
                            ) { handleOpenFile(file) }
                            .testTag("tv_received_file_${file.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tvCategoryIcon(file.category),
                                    contentDescription = file.category.label(),
                                    tint = accent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = file.category.label().uppercase(),
                                            color = accent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${file.formattedSize} • From ${file.senderName} • Saved in ${file.savedLocationLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            val primaryLabel = when (file.category) {
                                SharedFileCategory.VIDEO, SharedFileCategory.AUDIO -> "Play"
                                SharedFileCategory.PHOTO -> "View"
                                SharedFileCategory.APK -> "Open APK"
                                SharedFileCategory.DOCUMENT -> "Open"
                            }
                            val primaryIcon = when (file.category) {
                                SharedFileCategory.VIDEO, SharedFileCategory.AUDIO -> Icons.Default.PlayArrow
                                else -> Icons.Default.OpenInNew
                            }

                            TvButton(
                                text = primaryLabel,
                                icon = primaryIcon,
                                isPrimary = true,
                                onClick = { handleOpenFile(file) }
                            )
                            Spacer(Modifier.width(10.dp))
                            TvIconButton(
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete received file",
                                onClick = { viewModel.deleteTvReceivedFile(file.id) },
                                tint = CoralWarning
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating live transfer overlay displayed in TvMainContainer whenever a phone pushes a file
 * to Android TV, so the user sees immediate progress and completion feedback on any TV screen.
 */
@Composable
fun TvIncomingTransferBanner(
    transfer: TvIncomingTransferProgress?,
    onOpenReceivedFiles: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Auto-dismiss completed banner after 6 seconds
    LaunchedEffect(transfer?.id, transfer?.isCompleted, transfer?.isFailed) {
        if (transfer != null && (transfer.isCompleted || transfer.isFailed)) {
            delay(6500L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = transfer != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        transfer?.let { t ->
            val borderColor = when {
                t.isCompleted -> NeonEmerald
                t.isFailed -> CoralWarning
                else -> CyanAccent
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard.copy(alpha = 0.96f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .widthIn(min = 320.dp, max = 460.dp)
                    .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                t.isCompleted -> Icons.Default.CheckCircle
                                t.isFailed -> Icons.Default.ErrorOutline
                                else -> Icons.Default.Download
                            },
                            contentDescription = null,
                            tint = borderColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    t.isCompleted -> "File Received on TV!"
                                    t.isFailed -> "File Receive Failed"
                                    else -> "Receiving from ${t.senderName}..."
                                },
                                color = borderColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = t.fileName,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!t.isCompleted && !t.isFailed) {
                            Text(
                                text = "${t.progressPercent}%",
                                color = CyanAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    if (!t.isCompleted && !t.isFailed) {
                        LinearProgressIndicator(
                            progress = { t.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyanAccent,
                            trackColor = DarkBorder
                        )
                        Text(
                            text = "${t.formattedProgress} • ${t.formattedSpeed}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    } else if (t.isCompleted) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Saved to Downloads/LocalCast",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            TvNavPill("Open Share Files", Icons.Default.FolderOpen) {
                                onDismiss()
                                onOpenReceivedFiles()
                            }
                        }
                    } else if (!t.errorMessage.isNullOrBlank()) {
                        Text(
                            text = t.errorMessage,
                            color = CoralWarning,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

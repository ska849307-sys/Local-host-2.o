package com.example.localcast.ui.mobile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.model.ServerStatus
import com.example.localcast.model.TransferStatus
import com.example.localcast.subtitle.ExternalSubtitleOverlay
import com.example.localcast.subtitle.LoadedExternalSubtitle
import com.example.localcast.subtitle.LocalSubtitleFile
import com.example.localcast.subtitle.MobileSubtitleManagerDialog
import com.example.localcast.subtitle.QuickSubtitleSyncBar
import com.example.localcast.subtitle.SubtitleManager
import com.example.localcast.subtitle.SubtitleParser
import com.example.localcast.ui.components.AppImageRatio
import com.example.localcast.ui.components.LocalCastMediaImage
import com.example.localcast.ui.components.NativeFallbackVideoSurface
import com.example.localcast.ui.components.NativePlayerHandle
import com.example.localcast.ui.components.QrCodeView
import com.example.localcast.ui.components.ResumeDeleteCardOverlay
import com.example.localcast.ui.components.YoutubeSkipEffectOverlay
import com.example.localcast.ui.tv.TvSeekManager
import com.example.localcast.util.PlayerFactoryHelper
import com.example.localcast.util.VideoLibrarySorter
import com.example.localcast.util.VideoSortOrder
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.MobileScreen
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// -------------------------------------------------------------
// Helper utilities
// -------------------------------------------------------------
private fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000
    val sec = totalSec % 60
    val min = (totalSec / 60) % 60
    val hr = totalSec / 3600
    return if (hr > 0) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", hr, min, sec)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", min, sec)
    }
}

private fun persistAndRegisterPickedUri(
    context: Context,
    uri: Uri,
    fallbackMime: String,
    viewModel: LocalCastViewModel
) {
    try {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    } catch (_: Exception) {
    }

    var name = uri.lastPathSegment ?: "Picked_File"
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
                if (nIdx >= 0) cursor.getString(nIdx)?.let { if (it.isNotBlank()) name = it }
                if (sIdx >= 0 && !cursor.isNull(sIdx)) sizeBytes = cursor.getLong(sIdx)
            }
        }
    } catch (_: Exception) {
    }

    val mime = context.contentResolver.getType(uri) ?: fallbackMime
    viewModel.addPickedFile(uri = uri, mimeType = mime, name = name, sizeBytes = sizeBytes)
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("screen_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing()
    }
}

@Composable
fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold) },
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = BorderStrong,
            selectedBorderColor = CyanAccent,
            selectedBorderWidth = 1.5.dp
        ),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ElectricBlue,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
            containerColor = DarkSurfaceCard,
            labelColor = TextSecondary
        )
    )
}

@Composable
fun DiagnosticRow(label: String, value: String, isHealthy: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = if (isHealthy) "Healthy" else "Attention",
                tint = if (isHealthy) StatusSuccess else AmberPending,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                color = if (isHealthy) StatusSuccess else AmberPending,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.End
            )
        }
    }
}

// -------------------------------------------------------------
// Splash & Onboarding
// -------------------------------------------------------------
@Composable
fun MobileSplashScreen(
    onContinue: () -> Unit,
    onSkipToDashboard: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ElectricBlue)
                .border(2.dp, CyanAccent, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Cast, contentDescription = "LocalCast", tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "LocalCast",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Private streaming over local Wi-Fi",
            style = MaterialTheme.typography.bodyLarge,
            color = CyanAccent,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(36.dp))
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Get Started", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onSkipToDashboard,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Skip to Dashboard", color = TextSecondary)
        }
    }
}

@Composable
fun MobileOnboardingScreen(
    onFinished: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Private Offline Casting",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary
            )
            OnboardingFeatureRow(
                icon = Icons.Default.WifiTethering,
                title = "Works Without Internet",
                desc = "Connect Phone & Android TV over the same Wi-Fi router or Phone Hotspot."
            )
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            OnboardingFeatureRow(
                icon = Icons.Default.Lock,
                title = "Folder-Level Privacy",
                desc = "Only folders and videos you allow are visible on your TV."
            )
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            OnboardingFeatureRow(
                icon = Icons.Default.SettingsRemote,
                title = "Built-in TV Remote & PSP Gamepad",
                desc = "Control TV D-Pad, YouTube, cursor touchpad, or play PPSSPP games."
            )
        }
        Button(
            onClick = onFinished,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text("Continue to Home", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun OnboardingFeatureRow(icon: ImageVector, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ElectricBlue.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = CyanAccent)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(desc, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// -------------------------------------------------------------
// Mobile Dashboard
// -------------------------------------------------------------
@Composable
fun MobileDashboardScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (MobileScreen) -> Unit
) {
    val serverInfo by viewModel.serverInfo.collectAsState()
    val items by viewModel.mediaItems.collectAsState()
    val videoCount = remember(items) { items.count { it.type == MediaType.VIDEO } }
    val photoCount = remember(items) { items.count { it.type == MediaType.PHOTO } }
    val musicCount = remember(items) { items.count { it.type == MediaType.AUDIO } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(DarkBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Local Server Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (serverInfo.status == ServerStatus.SHARING) NeonEmerald.copy(alpha = 0.5f) else DarkBorder,
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            val isSharing = serverInfo.status == ServerStatus.SHARING
                            Icon(
                                imageVector = if (isSharing) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                contentDescription = if (isSharing) "Active" else "Offline",
                                tint = if (isSharing) StatusSuccess else StatusError,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (serverInfo.status == ServerStatus.SHARING) "LocalCast Server Active" else "Server Offline",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                textAlign = TextAlign.Start,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElectricBlue.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("PIN ${serverInfo.pinCode}", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    Text(
                        text = "${serverInfo.ipAddress}:${serverInfo.port} • ${items.size} Shared Files",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { onNavigate(MobileScreen.CONNECT_TV) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier.weight(1f).testTag("dashboard_connect_tv_btn")
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Connect TV", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onNavigate(MobileScreen.TV_REMOTE) },
                            modifier = Modifier.weight(1f).testTag("dashboard_open_remote_btn")
                        ) {
                            Icon(Icons.Default.SettingsRemote, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("TV Remote", color = CyanAccent, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Media & Management Grid
        item {
            Text(
                text = "Media & Management",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardActionCard(
                        title = "Videos ($videoCount)",
                        subtitle = "Watch & Cast",
                        icon = Icons.Default.Movie,
                        accent = CyanAccent,
                        onClick = { onNavigate(MobileScreen.VIDEOS) },
                        modifier = Modifier.weight(1f).testTag("card_videos")
                    )
                    DashboardActionCard(
                        title = "Photos ($photoCount)",
                        subtitle = "TV Slideshow",
                        icon = Icons.Default.Image,
                        accent = ElectricBlue,
                        onClick = { onNavigate(MobileScreen.PHOTOS) },
                        modifier = Modifier.weight(1f).testTag("card_photos")
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardActionCard(
                        title = "Music ($musicCount)",
                        subtitle = "Audio Player",
                        icon = Icons.Default.MusicNote,
                        accent = NeonEmerald,
                        onClick = { onNavigate(MobileScreen.MUSIC) },
                        modifier = Modifier.weight(1f).testTag("card_music")
                    )
                    DashboardActionCard(
                        title = "All Files",
                        subtitle = "${items.size} items",
                        icon = Icons.Default.FolderOpen,
                        accent = AmberPending,
                        onClick = { onNavigate(MobileScreen.ALL_FILES) },
                        modifier = Modifier.weight(1f).testTag("card_all_files")
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardActionCard(
                        title = "File Access",
                        subtitle = "Folder Privacy",
                        icon = Icons.Default.Lock,
                        accent = CyanAccent,
                        onClick = { onNavigate(MobileScreen.FILE_ACCESS) },
                        modifier = Modifier.weight(1f).testTag("card_file_access")
                    )
                    DashboardActionCard(
                        title = "Connections",
                        subtitle = "${serverInfo.connectedClients.size} TV Active",
                        icon = Icons.Default.CastConnected,
                        accent = NeonEmerald,
                        onClick = { onNavigate(MobileScreen.CONNECTIONS) },
                        modifier = Modifier.weight(1f).testTag("card_connections")
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardActionCard(
                        title = "Share File",
                        subtitle = "APK, Video & Files",
                        icon = Icons.Default.Share,
                        accent = NeonEmerald,
                        onClick = { onNavigate(MobileScreen.SHARE_FILE) },
                        modifier = Modifier.weight(1f).testTag("card_share_file")
                    )
                    DashboardActionCard(
                        title = "Diagnostics",
                        subtitle = "Network Check",
                        icon = Icons.Default.NetworkCheck,
                        accent = AmberPending,
                        onClick = { onNavigate(MobileScreen.DIAGNOSTICS) },
                        modifier = Modifier.weight(1f).testTag("card_diagnostics")
                    )
                }
            }
        }

        // Google Browser & Free VPN Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyanAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { onNavigate(MobileScreen.BROWSER) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    ) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Google Browser • Free VPN", color = TextPrimary, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Start)
                            Text("Private browser & Wi-Fi speed test", color = TextSecondary, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start)
                        }
                    }
                    Button(
                        onClick = { onNavigate(MobileScreen.BROWSER) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Text("Open")
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardActionCard(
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
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// -------------------------------------------------------------
// Connect TV (QR + PIN + Hotspot Guide)
// -------------------------------------------------------------
@Composable
fun MobileConnectTvScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val serverInfo by viewModel.serverInfo.collectAsState()
    val qrPayload = "localcast://${serverInfo.ipAddress}:${serverInfo.port}?pin=${serverInfo.pinCode}"

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "Connect Android TV", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QrCodeView(content = qrPayload, size = 190.dp)
                        Text(
                            text = "${serverInfo.ipAddress}:${serverInfo.port}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = NeonEmerald
                        )
                        Text(
                            text = "Pairing PIN: ${serverInfo.pinCode}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp),
                            color = CyanAccent
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cb?.setPrimaryClip(ClipData.newPlainText("LocalCast PIN", serverInfo.pinCode))
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = CyanAccent)
                                Spacer(Modifier.width(6.dp))
                                Text("Copy PIN", color = CyanAccent)
                            }
                            Button(
                                onClick = { viewModel.regeneratePin() },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("New PIN")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("How to Connect Without Internet", color = CyanAccent, fontWeight = FontWeight.Bold)
                        Text("1. Turn ON Mobile Hotspot (data can be OFF).", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text("2. Connect your TV to this phone's Wi-Fi or Hotspot.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text("3. Open LocalCast on TV, or enter the IP and PIN above.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Folder Access & Privacy
// -------------------------------------------------------------
@Composable
fun MobileFileAccessScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val folders by viewModel.authorizedFolders.collectAsState()
    var savedNotice by remember { mutableStateOf(false) }

    val safFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        treeUri?.let { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val label = uri.lastPathSegment?.substringAfterLast(":")?.ifBlank { "Shared Folder" } ?: "Shared Folder"
            viewModel.addSafFolder(uri, label)
            savedNotice = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "Folder Access & Privacy", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { safFolderLauncher.launch(null) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Folder")
                    }
                    OutlinedButton(
                        onClick = { viewModel.grantAllFolders(true) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Allow All", color = NeonEmerald)
                    }
                    OutlinedButton(
                        onClick = { viewModel.grantAllFolders(false) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Hide All", color = CoralWarning)
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        viewModel.saveAndApplyFolderPermissions()
                        savedNotice = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                    modifier = Modifier.fillMaxWidth().testTag("save_access_settings_button")
                ) {
                    Text(
                        text = if (savedNotice) "✓ Saved & Synced to TV" else "✓ Save Access Settings & Refresh TV",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Text("Authorized Storage Locations", color = TextSecondary, style = MaterialTheme.typography.titleSmall)
            }

            items(folders, key = { it.id }) { folder ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = if (folder.isAuthorized) CyanAccent else TextMuted)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(folder.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${folder.itemCount} media items", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                        Switch(
                            checked = folder.isAuthorized,
                            onCheckedChange = {
                                viewModel.toggleFolderAuthorization(folder.id)
                                savedNotice = false
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = CyanAccent)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Videos Screen + FIXED Video Player Dialog
// -------------------------------------------------------------
@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun MobileVideosScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val items by viewModel.mediaItems.collectAsState()
    val serverInfo by viewModel.serverInfo.collectAsState()
    val history by viewModel.playbackHistory.collectAsState()
    val videoSortOrder by viewModel.videoSortOrder.collectAsState()

    val videos = remember(items) { items.filter { it.type == MediaType.VIDEO } }
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }
    var selectedVideo by remember { mutableStateOf<MediaItem?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            persistAndRegisterPickedUri(context, uri, "video/mp4", viewModel)
        }
    }

    val filtered = remember(videos, searchQuery, videoSortOrder) {
        val base = if (searchQuery.isBlank()) videos
        else videos.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
        VideoLibrarySorter.sort(base, videoSortOrder)
    }

    selectedVideo?.let { active ->
        MobileVideoPlayerDialog(
            video = active,
            viewModel = viewModel,
            onDismiss = { selectedVideo = null },
            onSwitchVideo = { nextItem -> selectedVideo = nextItem }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(
            title = "Videos (${filtered.size})",
            onBack = onBack,
            trailing = {
                Row {
                    IconButton(onClick = { viewModel.navigateMobile(MobileScreen.FILE_ACCESS) }) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Folders", tint = CyanAccent)
                    }
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = "Toggle Layout",
                            tint = CyanAccent
                        )
                    }
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
            placeholder = { Text("Search videos...", color = TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("video_search_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.refreshMediaFiles() },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Scan Media")
            }
            OutlinedButton(
                onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pick File", color = CyanAccent)
            }
        }

        // Smart A-to-Z (Season & Episode) Sort Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VideoSortOrder.entries.forEach { order ->
                val selected = videoSortOrder == order
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setVideoSortOrder(order) },
                    label = {
                        Text(
                            text = if (order == VideoSortOrder.A_TO_Z) "A-Z (S/Ep)" else order.shortLabel,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (order == VideoSortOrder.RECENT) Icons.Default.Refresh else Icons.Default.SortByAlpha,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanAccent.copy(alpha = 0.22f),
                        selectedLabelColor = CyanAccent,
                        selectedLeadingIconColor = CyanAccent,
                        containerColor = DarkSurfaceCard,
                        labelColor = TextSecondary,
                        iconColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("mobile_video_sort_${order.key}")
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.VideoFile, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(48.dp))
                    Text("No videos yet", color = TextPrimary, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text(
                        "Tap Pick File or allow folders in File Access.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { item ->
                    val saved = remember(item, history) { viewModel.getSavedPlayback(item) }
                    val hasResume = saved != null && saved.positionMs > 1000L && !saved.isCompleted
                    var showDeleteResumeOverlay by remember(item.id, hasResume) { mutableStateOf(false) }
                    val thumbUrl = remember(item.id, serverInfo.port, serverInfo.pinCode) {
                        "http://127.0.0.1:${serverInfo.port}/api/v1/thumbnail/${Uri.encode(item.id)}?token=${serverInfo.pinCode}"
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .border(1.dp, if (hasResume) CyanAccent.copy(alpha = 0.55f) else DarkBorder, RoundedCornerShape(12.dp))
                            .combinedClickable(
                                enabled = !showDeleteResumeOverlay,
                                onClick = { selectedVideo = item },
                                onLongClick = if (hasResume) {
                                    { showDeleteResumeOverlay = true }
                                } else null
                            )
                            .testTag("video_grid_card_${item.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(AppImageRatio.THUMBNAIL_WIDE)
                                        .background(DarkSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LocalCastMediaImage(
                                        data = thumbUrl,
                                        contentDescription = item.name,
                                        contentScale = ContentScale.Crop,
                                        placeholderIcon = Icons.Default.Movie,
                                        targetWidthPx = 480,
                                        targetHeightPx = 270,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (hasResume && saved != null) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(CyanAccent)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("▶ ${saved.formattedPosition}", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    val epBadge = remember(item.name) { VideoLibrarySorter.formatBadge(item.name) }
                                    if (epBadge != null) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(ElectricBlue.copy(alpha = 0.9f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(epBadge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(item.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${item.resolution} • ${item.formattedSize}",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (hasResume) {
                                ResumeDeleteCardOverlay(
                                    visible = showDeleteResumeOverlay,
                                    onDelete = {
                                        showDeleteResumeOverlay = false
                                        viewModel.clearPlaybackPosition(item)
                                    },
                                    onCancel = { showDeleteResumeOverlay = false },
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { item ->
                    val saved = remember(item, history) { viewModel.getSavedPlayback(item) }
                    val thumbUrl = remember(item.id, serverInfo.port, serverInfo.pinCode) {
                        "http://127.0.0.1:${serverInfo.port}/api/v1/thumbnail/${Uri.encode(item.id)}?token=${serverInfo.pinCode}"
                    }
                    val hasResume = saved != null && saved.positionMs > 1000L && !saved.isCompleted
                    var showDeleteResumeOverlay by remember(item.id, hasResume) { mutableStateOf(false) }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (hasResume) CyanAccent.copy(alpha = 0.6f) else DarkBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .combinedClickable(
                                enabled = !showDeleteResumeOverlay,
                                onClick = { selectedVideo = item },
                                onLongClick = if (hasResume) {
                                    { showDeleteResumeOverlay = true }
                                } else null
                            )
                            .testTag("video_list_card_${item.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(112.dp)
                                        .aspectRatio(AppImageRatio.THUMBNAIL_WIDE)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DarkSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LocalCastMediaImage(
                                        data = thumbUrl,
                                        contentDescription = item.name,
                                        contentScale = ContentScale.Crop,
                                        placeholderIcon = Icons.Default.Movie,
                                        targetWidthPx = 320,
                                        targetHeightPx = 180,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (hasResume && saved != null) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(4.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(CyanAccent)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("▶ ${saved.formattedPosition}", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = item.name,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (hasResume && saved != null) {
                                        val pct = (saved.progressFraction * 100f).toInt()
                                        Text(
                                            text = "Watched ${saved.formattedPosition} ($pct%)",
                                            color = CyanAccent,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    } else {
                                        Text(
                                            text = "${item.resolution} • ${item.formattedSize} • ${item.format}",
                                            color = TextSecondary,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2
                                        )
                                    }
                                }
                                if (item.formattedDuration.isNotBlank()) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = item.formattedDuration,
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                            if (hasResume) {
                                ResumeDeleteCardOverlay(
                                    visible = showDeleteResumeOverlay,
                                    onDelete = {
                                        showDeleteResumeOverlay = false
                                        viewModel.clearPlaybackPosition(item)
                                    },
                                    onCancel = { showDeleteResumeOverlay = false },
                                    compactRow = true,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun MobileVideoPlayerDialog(
    video: MediaItem,
    viewModel: LocalCastViewModel,
    onDismiss: () -> Unit,
    onSwitchVideo: ((MediaItem) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val serverInfo by viewModel.serverInfo.collectAsState()
    val allMobileMedia by viewModel.mediaItems.collectAsState()
    val videoSortOrder by viewModel.videoSortOrder.collectAsState()
    val savedProgress = remember(video) { viewModel.getSavedPlayback(video) }
    val prevVideo = remember(video.id, allMobileMedia, videoSortOrder) {
        viewModel.getAdjacentMobileVideo(video, -1)
    }
    val nextVideo = remember(video.id, allMobileMedia, videoSortOrder) {
        viewModel.getAdjacentMobileVideo(video, +1)
    }

    val resolvedLocalUri = remember(video.id, video.contentUri, video.name) {
        PlayerFactoryHelper.resolveFreshLocalUri(context, video.contentUri, video.name).orEmpty()
    }

    val primaryUri = remember(video.id, resolvedLocalUri, serverInfo.port, serverInfo.pinCode) {
        if (resolvedLocalUri.startsWith("content://") || resolvedLocalUri.startsWith("file://") ||
            resolvedLocalUri.startsWith("http://") || resolvedLocalUri.startsWith("https://")
        ) {
            resolvedLocalUri
        } else {
            "http://127.0.0.1:${serverInfo.port}/api/v1/stream/${Uri.encode(video.id)}?token=${Uri.encode(serverInfo.pinCode)}"
        }
    }

    val fallbackUri = remember(video.id, resolvedLocalUri, serverInfo.port, serverInfo.pinCode, primaryUri) {
        val localHttp = "http://127.0.0.1:${serverInfo.port}/api/v1/stream/${Uri.encode(video.id)}?token=${Uri.encode(serverInfo.pinCode)}"
        if (primaryUri != localHttp) localHttp else resolvedLocalUri
    }

    var attemptIndex by remember(video.id) { mutableIntStateOf(0) }
    var retryNonce by remember(video.id) { mutableIntStateOf(0) }
    var useNativeFallback by remember(video.id) { mutableStateOf(false) }
    val nativeHandle = remember(video.id) { NativePlayerHandle() }
    val activeUri = remember(primaryUri, fallbackUri, attemptIndex) {
        if (attemptIndex == 0) primaryUri else fallbackUri.ifBlank { primaryUri }
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var currentPosMs by remember(video.id) { mutableLongStateOf(0L) }
    var durationMs by remember(video.id) { mutableLongStateOf(video.durationMs.coerceAtLeast(0L)) }
    var showRemainingTime by remember { mutableStateOf(true) }
    var hasResumedInitially by remember(video.id) { mutableStateOf(false) }

    // Smooth skip & HUD auto-hide state (supports hidden-UI accumulated skips +10s/+20s/+30s...)
    var showControls by remember { mutableStateOf(true) }
    var hudInteractionSeq by remember { mutableIntStateOf(0) }
    var skipBadgeText by remember { mutableStateOf<String?>(null) }
    var skipTargetPreviewMs by remember { mutableStateOf<Long?>(null) }
    var skipDirectionForward by remember { mutableStateOf(true) }
    var skipNoticeSeq by remember { mutableIntStateOf(0) }
    var lastSkipTapOffset by remember { mutableStateOf<Offset?>(null) }
    var isSeekBurstActive by remember { mutableStateOf(false) }
    var pendingSeekJob by remember { mutableStateOf<Job?>(null) }
    val seekTimingRef = remember { LongArray(1) }
    var surfaceWidthPx by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    // External Subtitle & Real-Time Timing Sync State
    var loadedSubtitle by remember(video.id) { mutableStateOf<LoadedExternalSubtitle?>(null) }
    var isExternalSubEnabled by remember(video.id) { mutableStateOf(true) }
    var subtitleOffsetMs by remember(video.id) { mutableLongStateOf(0L) }
    var activeSubtitleText by remember(video.id) { mutableStateOf<String?>(null) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showQuickSyncBar by remember { mutableStateOf(false) }
    var isDownloadingSubUrl by remember { mutableStateOf(false) }
    var subtitleError by remember { mutableStateOf<String?>(null) }
    var localSubtitleFiles by remember { mutableStateOf<List<LocalSubtitleFile>>(emptyList()) }

    val exoPlayer = remember(video.id) {
        PlayerFactoryHelper.createExoPlayer(context, preferHindiAudio = true)
    }

    val subtitleFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                subtitleError = null
                val res = SubtitleManager.loadFromUri(context, uri, video.id)
                res.onSuccess { sub ->
                    loadedSubtitle = sub
                    subtitleOffsetMs = sub.offsetMs
                    isExternalSubEnabled = true
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .build()
                    Toast.makeText(context, "Subtitle added: ${sub.displayName}", Toast.LENGTH_SHORT).show()
                }.onFailure { err ->
                    subtitleError = err.message ?: "Could not load subtitle file"
                }
            }
        }
    }

    LaunchedEffect(video.id) {
        val restored = SubtitleManager.restoreSavedSubtitle(context, video.id)
        if (restored != null) {
            loadedSubtitle = restored
            subtitleOffsetMs = restored.offsetMs
            isExternalSubEnabled = true
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
        }
    }

    LaunchedEffect(showSubtitleDialog) {
        if (showSubtitleDialog) {
            localSubtitleFiles = SubtitleManager.scanLocalSubtitleFiles(context)
        }
    }

    fun getActivePositionMs(): Long {
        return if (useNativeFallback) nativeHandle.currentPosition else exoPlayer.currentPosition.coerceAtLeast(0L)
    }

    fun getActiveDurationMs(): Long {
        val d = if (useNativeFallback) nativeHandle.duration else exoPlayer.duration
        return if (d != C.TIME_UNSET && d > 0L) d else durationMs
    }

    fun seekActivePlayer(targetMs: Long) {
        if (useNativeFallback) {
            nativeHandle.seekTo(targetMs)
        } else {
            exoPlayer.seekTo(targetMs)
        }
    }

    fun toggleActivePlayPause() {
        if (useNativeFallback) {
            if (nativeHandle.isPlaying) {
                nativeHandle.pause()
                isPlaying = false
            } else {
                nativeHandle.play()
                isPlaying = true
            }
        } else {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
                isPlaying = false
            } else {
                exoPlayer.play()
                isPlaying = true
            }
        }
    }

    fun triggerPhoneSkip(forward: Boolean, fromHudButton: Boolean = false, tapOffset: Offset? = null) {
        val effectiveDur = getActiveDurationMs()
        val res = TvSeekManager.calculateSeek(
            forward = forward,
            isUiVisible = false, // Always accumulate +10s -> +20s -> +30s -> +40s... smoothly
            currentPos = getActivePositionMs(),
            duration = effectiveDur
        )
        currentPosMs = res.targetPositionMs
        skipBadgeText = res.badgeText
        skipTargetPreviewMs = res.targetPositionMs
        skipDirectionForward = forward
        lastSkipTapOffset = tapOffset
        skipNoticeSeq++
        if (fromHudButton) {
            hudInteractionSeq++
        }

        // Instant zero-lag seek on normal presses; micro-coalesce (75ms) only if mash-tapping rapidly
        val now = System.currentTimeMillis()
        isSeekBurstActive = true
        pendingSeekJob?.cancel()
        if (now - seekTimingRef[0] >= 95L) {
            seekTimingRef[0] = now
            seekActivePlayer(res.targetPositionMs)
            pendingSeekJob = coroutineScope.launch {
                delay(180L)
                isSeekBurstActive = false
            }
        } else {
            pendingSeekJob = coroutineScope.launch {
                delay(75L)
                seekTimingRef[0] = System.currentTimeMillis()
                seekActivePlayer(res.targetPositionMs)
                delay(150L)
                isSeekBurstActive = false
            }
        }
    }

    // Pause cleanly if app moves to background
    DisposableEffect(lifecycleOwner, exoPlayer, useNativeFallback) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                if (useNativeFallback && nativeHandle.isPlaying) {
                    nativeHandle.pause()
                    isPlaying = false
                } else if (!useNativeFallback && exoPlayer.isPlaying) {
                    exoPlayer.pause()
                    isPlaying = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(activeUri, retryNonce, useNativeFallback) {
        if (useNativeFallback) {
            exoPlayer.stop()
            return@DisposableEffect onDispose {}
        }

        playerError = null
        isBuffering = true
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                if (attemptIndex == 0 && fallbackUri.isNotBlank() && fallbackUri != activeUri) {
                    attemptIndex = 1
                } else if (PlayerFactoryHelper.shouldTryNativeMediaPlayerFallback(error) && primaryUri.isNotBlank()) {
                    // Automatically switch to Android OEM MediaPlayer (plays non-standard MP4/MKV/AVI/TS containers)
                    exoPlayer.stop()
                    playerError = null
                    isBuffering = true
                    useNativeFallback = true
                } else {
                    isBuffering = false
                    isPlaying = false
                    playerError = PlayerFactoryHelper.formatPlaybackError(error)
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING && !isSeekBurstActive
                if (state == Player.STATE_READY) {
                    isSeekBurstActive = false
                    playerError = null
                    val realDur = exoPlayer.duration
                    if (realDur != C.TIME_UNSET && realDur > 0L) {
                        durationMs = realDur
                    }
                    if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) {
                        val safeResume = if (realDur > 2000L) {
                            savedProgress.positionMs.coerceAtMost(realDur - 1500L)
                        } else {
                            savedProgress.positionMs
                        }
                        if (safeResume > 0L) {
                            exoPlayer.seekTo(safeResume)
                            currentPosMs = safeResume
                        }
                        hasResumedInitially = true
                    }
                } else if (state == Player.STATE_ENDED) {
                    isSeekBurstActive = false
                    isPlaying = false
                    if (durationMs > 0L) {
                        viewModel.savePlaybackPosition(video, durationMs, durationMs)
                    }
                    // Auto-play next episode of the same series in sorted A-to-Z Season/Episode order
                    if (onSwitchVideo != null && nextVideo != null) {
                        val curInfo = VideoLibrarySorter.extractSeriesInfo(video.name)
                        val nextInfo = VideoLibrarySorter.extractSeriesInfo(nextVideo.name)
                        if (curInfo.isEpisodic && nextInfo.isEpisodic &&
                            curInfo.normalizedSeriesTitle == nextInfo.normalizedSeriesTitle
                        ) {
                            Toast.makeText(
                                context,
                                "Next: ${nextInfo.badgeLabel ?: nextVideo.name}",
                                Toast.LENGTH_SHORT
                            ).show()
                            onSwitchVideo(nextVideo)
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        exoPlayer.addListener(listener)
        if (activeUri.isNotBlank()) {
            exoPlayer.setMediaItem(ExoMediaItem.fromUri(activeUri))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } else {
            isBuffering = false
            playerError = "Video URI is missing. Please re-pick or rescan this video."
        }
        onDispose {
            pendingSeekJob?.cancel()
            TvSeekManager.reset()
            val finalPos = exoPlayer.currentPosition
            val finalDur = exoPlayer.duration.let { if (it != C.TIME_UNSET && it > 0L) it else durationMs }
            if (finalPos > 1000L) {
                viewModel.savePlaybackPosition(video, finalPos, finalDur)
            }
            exoPlayer.removeListener(listener)
        }
    }

    // Release player once when dialog closes
    DisposableEffect(video.id) {
        onDispose {
            val pos = getActivePositionMs()
            val dur = getActiveDurationMs()
            if (pos > 1000L) {
                viewModel.savePlaybackPosition(video, pos, dur)
            }
            exoPlayer.release()
        }
    }

    // Auto-hide controls overlay after 4 seconds while playing
    LaunchedEffect(showControls, hudInteractionSeq, isPlaying, showSubtitleDialog, showQuickSyncBar) {
        if (showControls && isPlaying && playerError == null && !showSubtitleDialog && !showQuickSyncBar) {
            delay(4000L)
            showControls = false
        }
    }

    // Crisp 150ms real-time external subtitle cue tracker (reflects offset shifts immediately!)
    LaunchedEffect(loadedSubtitle, isExternalSubEnabled, subtitleOffsetMs, isPlaying, useNativeFallback) {
        val sub = loadedSubtitle
        if (sub == null || !isExternalSubEnabled) {
            activeSubtitleText = null
            return@LaunchedEffect
        }
        while (true) {
            val pos = getActivePositionMs()
            activeSubtitleText = SubtitleParser.findActiveSubtitleText(sub.cues, pos, subtitleOffsetMs)
            delay(if (isPlaying) 150L else 350L)
        }
    }

    // Auto-clear skip effect after ~1 second (850ms hold + 150ms fade-out)
    LaunchedEffect(skipNoticeSeq, skipBadgeText) {
        if (skipBadgeText != null) {
            delay(850L)
            skipBadgeText = null
            skipTargetPreviewMs = null
        }
    }

    // Update position & auto-save periodically (paused during active seek burst so slider never snaps back)
    LaunchedEffect(isPlaying, useNativeFallback) {
        var ticks = 0
        while (true) {
            if (!isSeekBurstActive) {
                val pos = getActivePositionMs()
                val rawDur = getActiveDurationMs()
                if (rawDur > 0L) {
                    durationMs = rawDur
                }
                currentPosMs = pos
                if (isPlaying && pos > 1000L) {
                    ticks++
                    if (ticks >= 4) {
                        ticks = 0
                        viewModel.savePlaybackPosition(video, pos, durationMs)
                    }
                }
            }
            delay(500L)
        }
    }

    Dialog(
        onDismissRequest = {
            val pos = getActivePositionMs()
            if (pos > 1000L) viewModel.savePlaybackPosition(video, pos, durationMs)
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
                .onSizeChanged { surfaceWidthPx = it.width }
                .pointerInput(surfaceWidthPx) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            val isRight = offset.x >= (surfaceWidthPx / 2f)
                            triggerPhoneSkip(forward = isRight, fromHudButton = false, tapOffset = offset)
                        },
                        onTap = { offset ->
                            // If a hidden-UI skip session is already active on that side, a quick follow-up tap also accumulates +10s!
                            if (skipBadgeText != null) {
                                val tapRight = offset.x >= (surfaceWidthPx / 2f)
                                if (tapRight == skipDirectionForward) {
                                    triggerPhoneSkip(forward = tapRight, fromHudButton = false, tapOffset = offset)
                                    return@detectTapGestures
                                }
                            }
                            showControls = !showControls
                            if (showControls) hudInteractionSeq++
                        }
                    )
                }
        ) {
            if (useNativeFallback) {
                val nativeResumeMs = if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) {
                    savedProgress.positionMs
                } else {
                    currentPosMs
                }
                NativeFallbackVideoSurface(
                    uri = primaryUri,
                    startPositionMs = nativeResumeMs,
                    keepScreenOn = true,
                    resizeModeIndex = 0,
                    handle = nativeHandle,
                    onPrepared = { dur ->
                        if (dur > 0L) durationMs = dur
                        hasResumedInitially = true
                        playerError = null
                    },
                    onPlayingChanged = { playing -> isPlaying = playing },
                    onBufferingChanged = { buf -> isBuffering = buf && !isSeekBurstActive },
                    onCompleted = { isPlaying = false },
                    onError = { nativeErr ->
                        playerError = "$nativeErr. This file uses an unsupported codec — try External Player (MX / VLC)."
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Full-bleed Video Surface using TextureView inside Compose Dialog (zero resize flicker when UI hides/shows)
                AndroidView(
                    factory = { ctx ->
                        val view = LayoutInflater.from(ctx).inflate(
                            R.layout.localcast_texture_player_view,
                            android.widget.FrameLayout(ctx),
                            false
                        ) as PlayerView
                        view.apply {
                            player = exoPlayer
                            useController = false
                            isFocusable = false
                            isFocusableInTouchMode = false
                            keepScreenOn = true
                            setKeepContentOnPlayerReset(true)
                        }
                    },
                    update = { pv ->
                        if (pv.player !== exoPlayer) pv.player = exoPlayer
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isBuffering && playerError == null) {
                CircularProgressIndicator(
                    color = CyanAccent,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (playerError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .border(1.dp, CoralWarning, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = CoralWarning, modifier = Modifier.size(32.dp))
                        Text("Playback Failed", color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(
                            text = playerError.orEmpty(),
                            color = TextSecondary,
                            textAlign = TextAlign.Start,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    useNativeFallback = false
                                    attemptIndex = 0
                                    retryNonce++
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Video")
                            }
                            if (primaryUri.startsWith("content://") || primaryUri.startsWith("http://")) {
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(Uri.parse(primaryUri), video.mimeType.ifBlank { "video/*" })
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(viewIntent, "Play video with"))
                                        } catch (_: Exception) {}
                                    }
                                ) {
                                    Text("External Player", color = CyanAccent, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // External Subtitle Overlay (renders cleanly over video & shifts above HUD when visible)
            ExternalSubtitleOverlay(
                text = activeSubtitleText,
                isTvLayout = false,
                bottomPadding = when {
                    showQuickSyncBar && showControls -> 208.dp
                    showControls -> 150.dp
                    showQuickSyncBar -> 82.dp
                    else -> 26.dp
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Live Quick Subtitle Sync Bar (adjust subtitle timing forward/backward while watching!)
            AnimatedVisibility(
                visible = showQuickSyncBar && loadedSubtitle != null && !showSubtitleDialog,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showControls) 144.dp else 18.dp)
            ) {
                QuickSubtitleSyncBar(
                    offsetMs = subtitleOffsetMs,
                    isTvLayout = false,
                    onAdjustDeltaMs = { delta ->
                        val next = (subtitleOffsetMs + delta).coerceIn(-60_000L, 60_000L)
                        subtitleOffsetMs = next
                        SubtitleManager.saveOffset(context, video.id, next)
                    },
                    onReset = {
                        subtitleOffsetMs = 0L
                        SubtitleManager.saveOffset(context, video.id, 0L)
                    },
                    onClose = { showQuickSyncBar = false }
                )
            }

            // YouTube-Style Curved Dome + Tap Ripple + Wave Chevrons Skip Effect Overlay
            val mobileTargetTimeText = skipTargetPreviewMs?.let { targetMs ->
                if (durationMs > 0L) "${formatDurationMs(targetMs)} / ${formatDurationMs(durationMs)}"
                else formatDurationMs(targetMs)
            }
            YoutubeSkipEffectOverlay(
                visible = skipBadgeText != null,
                isForward = skipDirectionForward,
                badgeText = skipBadgeText.orEmpty(),
                targetTimeText = mobileTargetTimeText,
                triggerSeq = skipNoticeSeq,
                tapOffset = lastSkipTapOffset,
                isTvLayout = false
            )

            // Top Bar Overlay (matching Screenshot 1)
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.94f))
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = {
                            val pos = getActivePositionMs()
                            if (pos > 1000L) viewModel.savePlaybackPosition(video, pos, durationMs)
                            onDismiss()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Player", tint = Color.White)
                        }
                        Column {
                            Text(
                                text = video.name.substringBeforeLast("."),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (useNativeFallback) "Auto-saved • System Compatibility Engine" else "Auto-saved playback progress",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanAccent
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    val hasActiveSub = loadedSubtitle != null && isExternalSubEnabled
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                hudInteractionSeq++
                                showSubtitleDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("player_subtitle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Subtitles,
                                contentDescription = "Subtitles",
                                tint = if (hasActiveSub) NeonEmerald else CyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (hasActiveSub) "CC ON" else "CC",
                                color = if (hasActiveSub) NeonEmerald else CyanAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                TvSeekManager.reset()
                                skipBadgeText = null
                                skipTargetPreviewMs = null
                                seekActivePlayer(0L)
                                currentPosMs = 0L
                                if (useNativeFallback) {
                                    nativeHandle.play()
                                } else {
                                    exoPlayer.playWhenReady = true
                                    exoPlayer.play()
                                }
                                isPlaying = true
                                hudInteractionSeq++
                                viewModel.savePlaybackPosition(video, 0L, durationMs)
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("player_restart_button")
                        ) {
                            Text("Restart", color = CyanAccent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Bottom Scrub + Controls Overlay
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.94f))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    val fraction = if (durationMs > 0L) (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    val remainingMs = (durationMs - currentPosMs).coerceAtLeast(0L)
                    val rightTimeLabel = if (showRemainingTime) {
                        "-${formatDurationMs(remainingMs)}"
                    } else {
                        formatDurationMs(durationMs)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = formatDurationMs(currentPosMs),
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1,
                            modifier = Modifier.testTag("player_elapsed_time")
                        )
                        Slider(
                            value = fraction,
                            onValueChange = { f ->
                                val target = (durationMs * f).toLong()
                                currentPosMs = target
                                hudInteractionSeq++
                                isSeekBurstActive = true
                                pendingSeekJob?.cancel()
                                pendingSeekJob = coroutineScope.launch {
                                    delay(65L)
                                    seekActivePlayer(target)
                                    delay(140L)
                                    isSeekBurstActive = false
                                }
                            },
                            onValueChangeFinished = {
                                pendingSeekJob?.cancel()
                                seekActivePlayer(currentPosMs)
                                pendingSeekJob = coroutineScope.launch {
                                    delay(140L)
                                    isSeekBurstActive = false
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = CyanAccent,
                                activeTrackColor = CyanAccent,
                                inactiveTrackColor = DarkBorder
                            )
                        )
                        Text(
                            text = rightTimeLabel,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    showRemainingTime = !showRemainingTime
                                    hudInteractionSeq++
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("player_remaining_time")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onSwitchVideo != null && prevVideo != null) {
                            IconButton(
                                onClick = {
                                    val pos = getActivePositionMs()
                                    if (pos > 1000L) viewModel.savePlaybackPosition(video, pos, durationMs)
                                    onSwitchVideo(prevVideo)
                                },
                                modifier = Modifier.testTag("player_prev_episode_button")
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous Episode", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                        IconButton(
                            onClick = { triggerPhoneSkip(forward = false, fromHudButton = true) },
                            modifier = Modifier.testTag("player_rewind_button")
                        ) {
                            Icon(Icons.Default.FastRewind, contentDescription = "Rewind 10s", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        IconButton(
                            onClick = {
                                hudInteractionSeq++
                                toggleActivePlayPause()
                            },
                            modifier = Modifier.testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = CyanAccent,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        IconButton(
                            onClick = { triggerPhoneSkip(forward = true, fromHudButton = true) },
                            modifier = Modifier.testTag("player_forward_button")
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = "Forward 10s", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        if (onSwitchVideo != null && nextVideo != null) {
                            IconButton(
                                onClick = {
                                    val pos = getActivePositionMs()
                                    if (pos > 1000L) viewModel.savePlaybackPosition(video, pos, durationMs)
                                    onSwitchVideo(nextVideo)
                                },
                                modifier = Modifier.testTag("player_next_episode_button")
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Next Episode", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                        if (loadedSubtitle != null) {
                            OutlinedButton(
                                onClick = {
                                    hudInteractionSeq++
                                    showQuickSyncBar = !showQuickSyncBar
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("player_quick_sync_toggle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Subtitle Sync",
                                    tint = if (showQuickSyncBar) NeonEmerald else CyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = SubtitleParser.formatOffsetMs(subtitleOffsetMs),
                                    color = if (showQuickSyncBar) NeonEmerald else CyanAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (showSubtitleDialog) {
                MobileSubtitleManagerDialog(
                    videoName = video.name,
                    loadedSubtitle = loadedSubtitle,
                    isExternalEnabled = isExternalSubEnabled,
                    offsetMs = subtitleOffsetMs,
                    isDownloadingUrl = isDownloadingSubUrl,
                    errorMessage = subtitleError,
                    localSubtitleFiles = localSubtitleFiles,
                    onPickFileFromDevice = {
                        try {
                            subtitleFilePicker.launch(arrayOf("*/*"))
                        } catch (_: Exception) {
                            subtitleError = "Could not open file picker on this device"
                        }
                    },
                    onLoadLocalFile = { subFile ->
                        coroutineScope.launch {
                            subtitleError = null
                            val res = SubtitleManager.loadFromFile(context, subFile.file, video.id)
                            res.onSuccess { sub ->
                                loadedSubtitle = sub
                                subtitleOffsetMs = sub.offsetMs
                                isExternalSubEnabled = true
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .build()
                                Toast.makeText(context, "Loaded: ${sub.displayName}", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                subtitleError = err.message ?: "Failed to load ${subFile.name}"
                            }
                        }
                    },
                    onDownloadFromUrl = { url ->
                        coroutineScope.launch {
                            subtitleError = null
                            isDownloadingSubUrl = true
                            val res = SubtitleManager.downloadFromUrl(context, url, video.id)
                            isDownloadingSubUrl = false
                            res.onSuccess { sub ->
                                loadedSubtitle = sub
                                subtitleOffsetMs = sub.offsetMs
                                isExternalSubEnabled = true
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .build()
                                Toast.makeText(context, "Downloaded: ${sub.displayName}", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                subtitleError = err.message ?: "Download failed"
                            }
                        }
                    },
                    onToggleExternalEnabled = { enabled ->
                        isExternalSubEnabled = enabled
                        if (!enabled) activeSubtitleText = null
                    },
                    onRemoveExternalSubtitle = {
                        SubtitleManager.clearSavedSubtitle(context, video.id)
                        loadedSubtitle = null
                        activeSubtitleText = null
                        subtitleOffsetMs = 0L
                        showQuickSyncBar = false
                    },
                    onAdjustDeltaMs = { delta ->
                        val next = (subtitleOffsetMs + delta).coerceIn(-60_000L, 60_000L)
                        subtitleOffsetMs = next
                        SubtitleManager.saveOffset(context, video.id, next)
                    },
                    onResetOffset = {
                        subtitleOffsetMs = 0L
                        SubtitleManager.saveOffset(context, video.id, 0L)
                    },
                    onRefreshLocalFiles = {
                        coroutineScope.launch {
                            localSubtitleFiles = SubtitleManager.scanLocalSubtitleFiles(context)
                        }
                    },
                    onDismiss = {
                        showSubtitleDialog = false
                        hudInteractionSeq++
                    }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Photos Screen
// -------------------------------------------------------------
@Composable
fun MobilePhotosScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val items by viewModel.mediaItems.collectAsState()
    val photos = remember(items) { items.filter { it.type == MediaType.PHOTO } }
    var activePhotoIdx by remember { mutableStateOf<Int?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        uris.forEach { uri ->
            persistAndRegisterPickedUri(context, uri, "image/jpeg", viewModel)
        }
    }

    activePhotoIdx?.let { idx ->
        val photo = photos.getOrNull(idx)
        if (photo != null) {
            Dialog(
                onDismissRequest = { activePhotoIdx = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Column(modifier = Modifier.fillMaxSize().background(Color.Black).statusBarsPadding().navigationBarsPadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { activePhotoIdx = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close", tint = Color.White)
                        }
                        Text(photo.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                        Text("${idx + 1}/${photos.size}", color = CyanAccent)
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LocalCastMediaImage(
                            data = photo.contentUri ?: photo.thumbnailUri,
                            contentDescription = photo.name,
                            contentScale = ContentScale.Fit,
                            placeholderIcon = Icons.Default.Image,
                            placeholderBackground = Color.Black,
                            targetWidthPx = 1920,
                            targetHeightPx = 1080,
                            crossfadeMs = 120,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(onClick = {
                            if (photos.isNotEmpty()) activePhotoIdx = (idx - 1 + photos.size) % photos.size
                        }) {
                            Text("Previous", color = Color.White)
                        }
                        Button(
                            onClick = {
                                if (photos.isNotEmpty()) activePhotoIdx = (idx + 1) % photos.size
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Text("Next")
                        }
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(
            title = "Photos (${photos.size})",
            onBack = onBack,
            trailing = {
                TextButton(onClick = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Text("Pick Photos", color = CyanAccent, fontWeight = FontWeight.Bold)
                }
            }
        )

        if (photos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(48.dp))
                    Text("No photos authorized", color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Button(onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Text("Pick Photos")
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(photos.size) { idx ->
                    val p = photos[idx]
                    Box(
                        modifier = Modifier
                            .aspectRatio(AppImageRatio.SQUARE)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceCard)
                            .clickable { activePhotoIdx = idx }
                    ) {
                        LocalCastMediaImage(
                            data = p.thumbnailUri ?: p.contentUri,
                            contentDescription = p.name,
                            contentScale = ContentScale.Crop,
                            placeholderIcon = Icons.Default.Image,
                            targetWidthPx = 360,
                            targetHeightPx = 360,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Music Screen (with Real ExoPlayer Audio Playback!)
// -------------------------------------------------------------
@Composable
fun MobileMusicScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val items by viewModel.mediaItems.collectAsState()
    val serverInfo by viewModel.serverInfo.collectAsState()
    val tracks = remember(items) { items.filter { it.type == MediaType.AUDIO } }
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlayingMusic.collectAsState()

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri -> persistAndRegisterPickedUri(context, uri, "audio/mpeg", viewModel) }
    }

    val musicPlayer = remember { ExoPlayer.Builder(context).build() }
    LaunchedEffect(currentTrack?.id) {
        val t = currentTrack ?: return@LaunchedEffect
        val uri = t.contentUri?.takeIf { it.isNotBlank() }
            ?: "http://127.0.0.1:${serverInfo.port}/api/v1/stream/${Uri.encode(t.id)}?token=${serverInfo.pinCode}"
        musicPlayer.setMediaItem(ExoMediaItem.fromUri(uri))
        musicPlayer.prepare()
        musicPlayer.playWhenReady = true
    }
    LaunchedEffect(isPlaying) {
        if (currentTrack != null) {
            if (isPlaying) musicPlayer.play() else musicPlayer.pause()
        }
    }
    DisposableEffect(Unit) {
        onDispose { musicPlayer.release() }
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(
            title = "Music (${tracks.size})",
            onBack = onBack,
            trailing = {
                TextButton(onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) }) {
                    Text("Pick File", color = CyanAccent, fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tracks.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(48.dp))
                            Text("No music files authorized", color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Button(onClick = { viewModel.refreshMediaFiles() }) {
                                Text("Scan Media")
                            }
                        }
                    }
                }
            } else {
                items(tracks, key = { it.id }) { track ->
                    val selected = track.id == currentTrack?.id
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (selected) ElectricBlue.copy(alpha = 0.18f) else DarkSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (selected) CyanAccent else DarkBorder, RoundedCornerShape(12.dp))
                            .clickable { viewModel.playTrack(track) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = if (selected) CyanAccent else TextSecondary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.name, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist.ifBlank { "Local Audio" }} • ${track.formattedSize}", color = TextSecondary, fontSize = 12.sp)
                            }
                            if (track.formattedDuration.isNotBlank()) {
                                Text(track.formattedDuration, color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        currentTrack?.let { playing ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playing.name, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(playing.artist.ifBlank { "Playing on Phone" }, color = CyanAccent, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.prevTrack() }) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Prev", tint = TextPrimary)
                        }
                        IconButton(onClick = { viewModel.toggleMusicPlayPause() }) {
                            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause", tint = CyanAccent)
                        }
                        IconButton(onClick = { viewModel.nextTrack() }) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// All Files Screen
// -------------------------------------------------------------
@Composable
fun MobileFilesScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val items by viewModel.mediaItems.collectAsState()
    var filterType by remember { mutableStateOf<MediaType?>(null) }
    var selectedVideo by remember { mutableStateOf<MediaItem?>(null) }

    val filtered = remember(items, filterType) {
        if (filterType == null) items else items.filter { it.type == filterType }
    }

    selectedVideo?.let { vid ->
        MobileVideoPlayerDialog(video = vid, viewModel = viewModel, onDismiss = { selectedVideo = null })
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "All Files (${filtered.size})", onBack = onBack)

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryFilterChip("All", filterType == null) { filterType = null }
            CategoryFilterChip("Videos", filterType == MediaType.VIDEO) { filterType = MediaType.VIDEO }
            CategoryFilterChip("Photos", filterType == MediaType.PHOTO) { filterType = MediaType.PHOTO }
            CategoryFilterChip("Audio", filterType == MediaType.AUDIO) { filterType = MediaType.AUDIO }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            when (item.type) {
                                MediaType.VIDEO -> selectedVideo = item
                                MediaType.AUDIO -> viewModel.playTrack(item)
                                else -> Unit
                            }
                        }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        val icon = when (item.type) {
                            MediaType.VIDEO -> Icons.Default.Movie
                            MediaType.PHOTO -> Icons.Default.Image
                            MediaType.AUDIO -> Icons.Default.MusicNote
                            MediaType.DOCUMENT -> Icons.AutoMirrored.Filled.InsertDriveFile
                        }
                        Icon(icon, contentDescription = null, tint = CyanAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${item.folderName} • ${item.formattedSize}", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Connections, Transfers, Settings & Diagnostics
// -------------------------------------------------------------
@Composable
fun MobileConnectionsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val serverInfo by viewModel.serverInfo.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "Connected Devices", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = { viewModel.navigateMobile(MobileScreen.TV_REMOTE) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.SettingsRemote, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open TV Remote (रिमोट खोलें)", fontWeight = FontWeight.Bold)
                }
            }

            if (serverInfo.connectedClients.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Tv, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(48.dp))
                            Text("No TV Connected Yet", color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Scan QR or enter PIN on your Android TV", color = TextSecondary, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(serverInfo.connectedClients, key = { it.id }) { client ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(client.name, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Start, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(client.ipAddress, color = NeonEmerald, fontSize = 12.sp, textAlign = TextAlign.Start)
                            }
                            OutlinedButton(onClick = { viewModel.disconnectTv() }) {
                                Text("Disconnect", color = CoralWarning)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MobileTransferScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val transfers by viewModel.transfers.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "Offline Transfers", onBack = onBack)

        if (transfers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(48.dp))
                    Text("No active transfers", color = TextPrimary, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text("Files sent to TV appear here.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(transfers, key = { it.id }) { t ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(t.fileName, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(t.status.name, color = if (t.status == TransferStatus.COMPLETED) NeonEmerald else CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { t.progress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = if (t.status == TransferStatus.FAILED) CoralWarning else CyanAccent,
                                trackColor = DarkBorder
                            )
                            Text("${t.formattedProgress} • ${t.formattedSpeed}", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MobileSettingsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val serverInfo by viewModel.serverInfo.collectAsState()
    var portInput by remember(serverInfo.port) { mutableStateOf(serverInfo.port.toString()) }
    val appVersionName = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.44"
        } catch (_: Exception) {
            "1.0.44"
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "Settings", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Local Server Port", color = CyanAccent, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = portInput,
                                onValueChange = { portInput = it.filter { ch -> ch.isDigit() } },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanAccent,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            Button(
                                onClick = {
                                    portInput.toIntOrNull()?.let { viewModel.setServerPort(it) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Text("Apply")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Keep Screen Awake", color = TextPrimary)
                            Switch(
                                checked = serverInfo.isScreenAwakeEnabled,
                                onCheckedChange = { viewModel.setScreenAwake(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = CyanAccent)
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                        Button(
                            onClick = { viewModel.navigateMobile(MobileScreen.BROWSER) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Open Google Browser")
                        }
                        OutlinedButton(
                            onClick = { viewModel.showDeviceSetupScreen() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Switch Phone / TV Device Role", color = CyanAccent)
                        }
                        OutlinedButton(
                            onClick = { viewModel.navigateMobile(MobileScreen.TRANSFER) },
                            modifier = Modifier.fillMaxWidth().testTag("settings_transfers_button")
                        ) {
                            Icon(Icons.Default.SwapVert, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Offline Transfers", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { viewModel.navigateMobile(MobileScreen.DIAGNOSTICS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Network Diagnostics", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { viewModel.clearAllPlaybackHistory() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = CoralWarning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Clear Watch History", color = CoralWarning)
                        }
                    }
            }

            item {
                Text(
                    text = "LocalCast v$appVersionName",
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun MobileDiagnosticsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val diag by viewModel.diagnostics.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.runDiagnostics()
    }

    Column(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        ScreenHeader(title = "Network Diagnostics", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    DiagnosticRow("Server Status", diag.serverStatus, diag.serverStatus == "SHARING")
                    HorizontalDivider(color = DarkBorder)
                    DiagnosticRow("Local Wi-Fi / Hotspot IP", diag.localIp, !diag.localIp.startsWith("127."))
                    HorizontalDivider(color = DarkBorder)
                    DiagnosticRow("Interface", diag.networkInterface, true)
                    HorizontalDivider(color = DarkBorder)
                    DiagnosticRow("Streaming Port", "${diag.port}", diag.isPortAvailable)
                    HorizontalDivider(color = DarkBorder)
                    DiagnosticRow("HTTP 206 Seek Range", if (diag.rangeSupportVerified) "Verified OK" else "Check", diag.rangeSupportVerified)
                    HorizontalDivider(color = DarkBorder)
                    DiagnosticRow("Loopback Latency", "${diag.latencyMs} ms", true)
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.runDiagnostics() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Run Network Test", fontWeight = FontWeight.Bold)
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = DarkBorder.copy(alpha = 0.7f))
                    Spacer(Modifier.height(4.dp))
                    Text("Troubleshooting", color = CyanAccent, style = MaterialTheme.typography.titleSmall)
                    Text("• Cellular IP (192.0.0.x)? Turn on Wi-Fi or Hotspot and tap Run Network Test.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    Text("• Video won't open? Re-pick it with Pick File to restore read access.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

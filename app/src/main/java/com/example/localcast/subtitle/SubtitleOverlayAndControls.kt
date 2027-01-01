package com.example.localcast.subtitle

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Subtitles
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.SurfaceOverlay
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder

/**
 * Cinema-grade external subtitle overlay rendered cleanly above the video surface.
 */
@Composable
fun ExternalSubtitleOverlay(
    text: String?,
    isTvLayout: Boolean,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    if (text.isNullOrBlank()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (isTvLayout) 56.dp else 18.dp,
                end = if (isTvLayout) 56.dp else 18.dp,
                bottom = bottomPadding
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = if (isTvLayout) 820.dp else 460.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(
                    horizontal = if (isTvLayout) 20.dp else 12.dp,
                    vertical = if (isTvLayout) 8.dp else 6.dp
                )
        ) {
            Text(
                text = text,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = if (isTvLayout) 24.sp else 16.sp,
                    lineHeight = if (isTvLayout) 32.sp else 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    shadow = Shadow(
                        color = Color.Black,
                        offset = Offset(1.5f, 1.5f),
                        blurRadius = 4f
                    )
                ),
                modifier = Modifier.testTag("external_subtitle_text")
            )
        }
    }
}

/**
 * Reusable Subtitle Timing Sync Adjuster placed directly below the subtitle selection controls.
 * Lets users nudge subtitle timing backward (earlier / piche) or forward (later / aage) in real time.
 */
@Composable
fun SubtitleTimingAdjusterCard(
    offsetMs: Long,
    hasLoadedSubtitle: Boolean,
    isTvLayout: Boolean,
    onAdjustDeltaMs: (Long) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val offsetFormatted = SubtitleParser.formatOffsetMs(offsetMs)
    val directionHint = when {
        offsetMs > 0L -> "Later (Aage)"
        offsetMs < 0L -> "Earlier (Piche)"
        else -> "Default Sync"
    }
    val badgeColor = when {
        offsetMs > 0L -> CyanAccent
        offsetMs < 0L -> AmberPending
        else -> NeonEmerald
    }

    Surface(
        color = DarkSurfaceVariant.copy(alpha = 0.78f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasLoadedSubtitle) CyanAccent.copy(alpha = 0.45f) else DarkBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("subtitle_timing_adjuster_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Subtitle Time Adjust",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Time aage (+) ya piche (-) adjust karein",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = badgeColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "$offsetFormatted • $directionHint",
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("subtitle_sync_offset_value")
                    )
                }
            }

            // Row 1: Backward (Piche) & Reset & Forward (Aage) fine buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SyncStepChip(
                    label = "-1.0s",
                    accent = AmberPending,
                    isTvLayout = isTvLayout,
                    onClick = { onAdjustDeltaMs(-1000L) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtitle_sync_minus_1s")
                )
                SyncStepChip(
                    label = "-0.5s",
                    accent = AmberPending,
                    isTvLayout = isTvLayout,
                    onClick = { onAdjustDeltaMs(-500L) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtitle_sync_minus_500ms")
                )
                SyncStepChip(
                    label = "-0.1s",
                    accent = AmberPending,
                    isTvLayout = isTvLayout,
                    onClick = { onAdjustDeltaMs(-100L) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtitle_sync_minus_100ms")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SyncStepChip(
                    label = "+0.1s",
                    accent = CyanAccent,
                    isTvLayout = isTvLayout,
                    onClick = { onAdjustDeltaMs(100L) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtitle_sync_plus_100ms")
                )
                SyncStepChip(
                    label = "+0.5s",
                    accent = CyanAccent,
                    isTvLayout = isTvLayout,
                    onClick = { onAdjustDeltaMs(500L) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtitle_sync_plus_500ms")
                )
                SyncStepChip(
                    label = "+1.0s",
                    accent = CyanAccent,
                    isTvLayout = isTvLayout,
                    onClick = { onAdjustDeltaMs(1000L) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtitle_sync_plus_1s")
                )
            }

            if (offsetMs != 0L) {
                SyncStepChip(
                    label = "Reset Sync (0.0s)",
                    accent = NeonEmerald,
                    isTvLayout = isTvLayout,
                    onClick = onReset,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subtitle_sync_reset_btn")
                )
            }
        }
    }
}

/**
 * Compact live floating bar over the video so the user can nudge subtitle timing while watching
 * the dialogue in real time.
 */
@Composable
fun QuickSubtitleSyncBar(
    offsetMs: Long,
    isTvLayout: Boolean,
    onAdjustDeltaMs: (Long) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceOverlay,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
        modifier = modifier
            .padding(horizontal = 12.dp)
            .testTag("quick_subtitle_sync_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Sub ${SubtitleParser.formatOffsetMs(offsetMs)}",
                color = CyanAccent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isTvLayout) 13.sp else 12.sp,
                modifier = Modifier.padding(end = 2.dp)
            )
            SyncStepChip("-0.5s", AmberPending, isTvLayout, { onAdjustDeltaMs(-500L) })
            SyncStepChip("-0.1s", AmberPending, isTvLayout, { onAdjustDeltaMs(-100L) })
            SyncStepChip("0s", NeonEmerald, isTvLayout, onReset)
            SyncStepChip("+0.1s", CyanAccent, isTvLayout, { onAdjustDeltaMs(100L) })
            SyncStepChip("+0.5s", CyanAccent, isTvLayout, { onAdjustDeltaMs(500L) })
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceVariant)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close quick sync",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SyncStepChip(
    label: String,
    accent: Color,
    isTvLayout: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Box(
        modifier = modifier
            .heightIn(min = if (isTvLayout) 40.dp else 38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) TvCardFocused else accent.copy(alpha = 0.14f))
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) TvFocusBorder else accent.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isFocused) Color.White else accent,
            fontWeight = FontWeight.Bold,
            fontSize = if (isTvLayout) 13.sp else 12.sp,
            maxLines = 1
        )
    }
}

/**
 * Mobile Video Player Subtitle Dialog:
 * - Add external subtitle file from device (.srt, .vtt, .ass, .zip)
 * - Download subtitles online (opens search for this video) or paste direct URL
 * - Pick recently downloaded subtitles from Downloads folder
 * - Toggle ON/OFF or remove loaded subtitle
 * - Adjust subtitle timing (Aage / Piche) directly below!
 */
@Composable
fun MobileSubtitleManagerDialog(
    videoName: String,
    loadedSubtitle: LoadedExternalSubtitle?,
    isExternalEnabled: Boolean,
    offsetMs: Long,
    isDownloadingUrl: Boolean,
    errorMessage: String?,
    localSubtitleFiles: List<LocalSubtitleFile>,
    onPickFileFromDevice: () -> Unit,
    onLoadLocalFile: (LocalSubtitleFile) -> Unit,
    onDownloadFromUrl: (String) -> Unit,
    onToggleExternalEnabled: (Boolean) -> Unit,
    onRemoveExternalSubtitle: () -> Unit,
    onAdjustDeltaMs: (Long) -> Unit,
    onResetOffset: () -> Unit,
    onRefreshLocalFiles: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showUrlInput by remember { mutableStateOf(false) }
    var urlDraft by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 500.dp)
                .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                .testTag("mobile_subtitle_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Subtitles (CC)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Add, download & sync subtitles",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = DarkBorder)

                // Active Loaded Subtitle Status Card
                if (loadedSubtitle != null) {
                    Surface(
                        color = NeonEmerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = loadedSubtitle.displayName,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${loadedSubtitle.cues.size} lines • ${if (isExternalEnabled) "Showing" else "Paused"}",
                                        color = NeonEmerald,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = isExternalEnabled,
                                    onCheckedChange = onToggleExternalEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.Black,
                                        checkedTrackColor = NeonEmerald
                                    )
                                )
                                IconButton(onClick = onRemoveExternalSubtitle) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove subtitle",
                                        tint = CoralWarning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = DarkSurfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No external subtitle added yet. Pick a downloaded .srt / .vtt / .ass / .zip file or download one online below.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Error notice if parsing/downloading failed
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = CoralWarning.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CoralWarning.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = CoralWarning,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Action Buttons: Choose File + Download Online
                Button(
                    onClick = onPickFileFromDevice,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("mobile_pick_subtitle_file_btn")
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Subtitle File (.srt / .vtt / .zip)", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val searchUrl = SubtitleManager.buildSubtitleSearchUrl(videoName)
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)).apply {
                                    addCategory(Intent.CATEGORY_BROWSABLE)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "No browser found to search subtitles", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp)
                            .testTag("mobile_download_subtitle_web_btn")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download Online", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { showUrlInput = !showUrlInput },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp)
                            .testTag("mobile_subtitle_url_toggle_btn")
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Paste Link", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }

                // Direct URL Download Input
                if (showUrlInput) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = urlDraft,
                            onValueChange = { urlDraft = it },
                            placeholder = { Text("https://.../movie.srt", fontSize = 12.sp, color = TextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onDownloadFromUrl(urlDraft) },
                            enabled = !isDownloadingUrl && urlDraft.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            if (isDownloadingUrl) {
                                CircularProgressIndicator(color = Color.Black, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.Download, contentDescription = "Load URL", tint = Color.Black, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Quick Pick from Downloads Folder (if any downloaded subtitle files exist)
                if (localSubtitleFiles.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Downloaded Subtitles (${localSubtitleFiles.size})",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onRefreshLocalFiles) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = CyanAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        localSubtitleFiles.take(5).forEach { subFile ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkSurfaceCard)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                                    .clickable { onLoadLocalFile(subFile) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text(
                                            text = subFile.name,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(subFile.folderLabel, color = TextMuted, fontSize = 10.sp)
                                    }
                                }
                                Text("Load", color = NeonEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Subtitle Timing Adjuster directly below!
                SubtitleTimingAdjusterCard(
                    offsetMs = offsetMs,
                    hasLoadedSubtitle = loadedSubtitle != null,
                    isTvLayout = false,
                    onAdjustDeltaMs = onAdjustDeltaMs,
                    onReset = onResetOffset
                )
            }
        }
    }
}

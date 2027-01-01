package com.example.localcast.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.model.TransferItem
import com.example.localcast.storage.DownloadStorageOption
import com.example.localcast.storage.DownloadStorageType
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder

/**
 * D-pad friendly TV storage destination picker shown every time Download is clicked
 * when a removable SD Card / external drive is mounted alongside TV Internal Storage.
 */
@Composable
fun TvDownloadStorageDialog(
    videoName: String,
    videoSizeBytes: Long,
    storageOptions: List<DownloadStorageOption>,
    onSelect: (DownloadStorageOption) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val firstOptionFocus = remember { FocusRequester() }
    LaunchedEffect(storageOptions) {
        try {
            firstOptionFocus.requestFocus()
        } catch (_: Exception) {}
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(AppSpacing.xl),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .widthIn(min = 320.dp, max = 560.dp)
                .fillMaxWidth()
                .border(1.5.dp, CyanAccent.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.dialogPadding),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.16f))
                            .border(1.dp, CyanAccent.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Save location",
                            tint = CyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Where to Save Video?",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        val sizeText = if (videoSizeBytes > 0L) {
                            " • ${DownloadStorageOption.formatStorageSize(videoSizeBytes)}"
                        } else ""
                        Text(
                            text = "$videoName$sizeText",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    storageOptions.forEachIndexed { index, option ->
                        val isSd = option.type == DownloadStorageType.SD_CARD
                        val accent = if (isSd) NeonEmerald else CyanAccent
                        val enoughSpace = option.hasEnoughSpace(videoSizeBytes)
                        val interactionSource = remember { MutableInteractionSource() }
                        val isFocused by interactionSource.collectIsFocusedAsState()
                        val scale by animateFloatAsState(if (isFocused) 1.03f else 1f, label = "storageScale")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .graphicsLayer { scaleX = scale; scaleY = scale }
                                .then(if (index == 0) Modifier.focusRequester(firstOptionFocus) else Modifier)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isFocused) TvCardFocused else DarkSurfaceVariant.copy(alpha = 0.85f))
                                .border(
                                    width = if (isFocused) 2.5.dp else 1.dp,
                                    color = if (isFocused) TvFocusBorder else accent.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .focusable(interactionSource = interactionSource)
                                .clickable(interactionSource = interactionSource, indication = null) {
                                    onSelect(option)
                                }
                                .testTag("download_storage_option_${option.id}")
                                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSd) Icons.Default.SdStorage else Icons.Default.Storage,
                                    contentDescription = option.label,
                                    tint = accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val spaceInfo = if (option.totalBytes > 0L) {
                                    "${option.formattedFreeSpace} free of ${option.formattedTotalSpace}"
                                } else {
                                    option.subtitle
                                }
                                Text(
                                    text = spaceInfo,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (enoughSpace) TextSecondary else CoralWarning
                                )
                                if (!enoughSpace) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Low storage",
                                            tint = CoralWarning,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Low free space for this video",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CoralWarning
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = if (isFocused) 0.30f else 0.16f))
                                    .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs)
                            ) {
                                Text(
                                    text = if (isSd) "SD CARD" else "INTERNAL",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = accent
                                )
                            }
                        }
                    }
                }

                // Cancel button
                val cancelInteraction = remember { MutableInteractionSource() }
                val cancelFocused by cancelInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (cancelFocused) DarkSurfaceVariant else Color.Transparent)
                        .border(
                            width = if (cancelFocused) 2.dp else 1.dp,
                            color = if (cancelFocused) TvFocusBorder else DarkBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .focusable(interactionSource = cancelInteraction)
                        .clickable(interactionSource = cancelInteraction, indication = null) { onDismiss() }
                        .testTag("download_storage_cancel_btn")
                        .padding(vertical = AppSpacing.sm),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel",
                            tint = if (cancelFocused) TextPrimary else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.xs))
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (cancelFocused) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact live download progress & real-time speed HUD badge displayed while a video is saving.
 */
@Composable
fun LiveDownloadSpeedBadge(
    transfer: TransferItem,
    modifier: Modifier = Modifier
) {
    val isSd = transfer.destinationLabel.contains("SD", ignoreCase = true)
    val accent = if (isSd) NeonEmerald else CyanAccent

    Column(
        modifier = modifier
            .widthIn(min = 210.dp, max = 290.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    color = accent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(AppSpacing.xs))
                Text(
                    text = "Saving to ${transfer.destinationLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${transfer.progressPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
        LinearProgressIndicator(
            progress = { transfer.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = accent,
            trackColor = ElectricBlue.copy(alpha = 0.25f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = transfer.formattedProgress,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = transfer.formattedSpeed,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
        }
    }
}

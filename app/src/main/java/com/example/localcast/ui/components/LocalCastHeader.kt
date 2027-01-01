package com.example.localcast.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.model.AppMode
import com.example.localcast.model.ServerStatus
import com.example.ui.theme.AppElevation
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.BorderDefault
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.OnBrandPrimary
import com.example.ui.theme.OnBrandSecondary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LocalCastHeader(
    currentMode: AppMode,
    onModeChanged: (AppMode) -> Unit,
    serverStatus: ServerStatus,
    ipAddress: String,
    port: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceElevated,
        modifier = modifier.fillMaxWidth(),
        tonalElevation = AppElevation.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = AppSpacing.screenMarginMobile,
                    end = AppSpacing.screenMarginMobile,
                    top = AppSpacing.xs,
                    bottom = AppSpacing.sm
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // App Branding with glowing icon
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandSecondary)
                            .border(1.dp, BrandPrimary.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cast,
                            contentDescription = "LocalCast",
                            tint = OnBrandSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(AppSpacing.sm))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LocalCast",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.xs))
                            // Non-color status indicator: paired icon + semantic color + label
                            val (statusColor, statusIcon, statusLabel) = when (serverStatus) {
                                ServerStatus.SHARING -> Triple(StatusSuccess, Icons.Default.CheckCircle, "Live")
                                ServerStatus.STARTING -> Triple(BrandPrimary, Icons.Default.Sync, "Starting")
                                ServerStatus.ERROR -> Triple(StatusError, Icons.Default.ErrorOutline, "Error")
                                ServerStatus.OFFLINE -> Triple(StatusOffline, Icons.Default.WifiOff, "Offline")
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(statusColor.copy(alpha = 0.14f))
                                    .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = AppSpacing.xxs, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = statusLabel,
                                    tint = statusColor,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = statusColor
                                )
                            }
                        }
                        Text(
                            text = if (serverStatus == ServerStatus.SHARING) "$ipAddress:$port" else "Private LAN",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = if (serverStatus == ServerStatus.SHARING) StatusSuccess else TextSecondary
                        )
                    }
                }

                // Instant Dual-Mode Switcher Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceCard)
                        .border(1.dp, BorderStrong, RoundedCornerShape(24.dp))
                        .padding(AppSpacing.xxs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModePillOption(
                        title = "Phone",
                        icon = Icons.Default.PhoneAndroid,
                        selected = currentMode == AppMode.PHONE_SENDER,
                        onClick = { onModeChanged(AppMode.PHONE_SENDER) }
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    ModePillOption(
                        title = "TV View",
                        icon = Icons.Default.Tv,
                        selected = currentMode == AppMode.TV_RECEIVER,
                        onClick = { onModeChanged(AppMode.TV_RECEIVER) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePillOption(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> BrandPrimary
            selected -> BrandSecondary
            else -> Color.Transparent
        },
        label = "pillBg"
    )
    val contentColor = when {
        isFocused -> OnBrandPrimary
        selected -> OnBrandSecondary
        else -> TextSecondary
    }

    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = when {
                    isFocused -> 2.dp
                    selected -> 1.dp
                    else -> 0.dp
                },
                color = when {
                    isFocused -> TextPrimary
                    selected -> BrandPrimary.copy(alpha = 0.65f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(16.dp)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick)
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) Icons.Default.Check else icon,
            contentDescription = title,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(AppSpacing.xxs))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium
            ),
            color = contentColor
        )
    }
}

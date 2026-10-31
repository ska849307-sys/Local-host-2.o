package com.example.localcast.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.viewmodel.SkipHoldState
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PureBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun TurboSkipIndicator(
    skipState: SkipHoldState,
    currentPosMs: Long,
    durationMs: Long,
    formatTime: (Long) -> String,
    modifier: Modifier = Modifier
) {
    val isVisible = skipState.currentRateLabel.isNotEmpty()

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (skipState.isTurboActive) 1.08f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (skipState.isTurboActive) 350 else 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut() + scaleOut(targetScale = 0.85f),
        modifier = modifier
    ) {
        val isForward = skipState.direction >= 0
        val isTurbo = skipState.isTurboActive

        val borderBrush = when {
            skipState.holdDurationSeconds >= 8.0f -> Brush.horizontalGradient(
                listOf(NeonPink, ElectricYellow, NeonPink)
            )
            isTurbo -> Brush.horizontalGradient(
                listOf(ElectricYellow, CyanAccent, ElectricYellow)
            )
            else -> Brush.horizontalGradient(
                listOf(CyanAccent.copy(alpha = 0.6f), CyanAccent.copy(alpha = 0.2f))
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureBlack.copy(alpha = 0.92f),
            shadowElevation = 16.dp,
            modifier = Modifier
                .testTag("turbo_skip_indicator")
                .scale(pulseScale)
                .border(2.dp, borderBrush, RoundedCornerShape(20.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header with glowing icon and speed label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isTurbo) ElectricYellow.copy(alpha = 0.2f)
                                else CyanAccent.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isTurbo -> Icons.Default.FlashOn
                                isForward -> Icons.Default.FastForward
                                else -> Icons.Default.FastRewind
                            },
                            contentDescription = "Skip status",
                            tint = if (isTurbo) ElectricYellow else CyanAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = when {
                            skipState.holdDurationSeconds >= 8.0f -> "🚀 HYPER TURBO: 10 MIN / s"
                            skipState.holdDurationSeconds >= 5.0f -> "⚡ TURBO SEEK: 5 MIN / s"
                            else -> if (isForward) "FAST FORWARD ${skipState.currentRateLabel}"
                            else "REWIND ${skipState.currentRateLabel}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            skipState.holdDurationSeconds >= 8.0f -> NeonPink
                            isTurbo -> ElectricYellow
                            else -> CyanAccent
                        },
                        letterSpacing = 0.5.sp
                    )
                }

                // Accumulated delta
                val totalSec = kotlin.math.abs(skipState.accumulatedDeltaMs) / 1000
                val mins = totalSec / 60
                val secs = totalSec % 60
                val deltaFormatted = if (mins > 0) {
                    "${if (isForward) "+" else "-"} $mins min ${if (secs > 0) "$secs s" else ""}"
                } else {
                    "${if (isForward) "+" else "-"} $secs sec"
                }

                Text(
                    text = deltaFormatted,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )

                // Timestamp Transition
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatTime(currentPosMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Text(
                        text = "➔",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isTurbo) ElectricYellow else CyanAccent
                    )
                    Text(
                        text = formatTime(skipState.targetPositionMs),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isTurbo) ElectricYellow else CyanAccent
                    )
                    Text(
                        text = "/ ${formatTime(durationMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                // Progress Bar
                val progress = if (durationMs > 0) {
                    (skipState.targetPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (isTurbo) ElectricYellow else CyanAccent,
                    trackColor = Color(0xFF222B3A)
                )

                // Subtitle Hint
                if (skipState.isHolding && !isTurbo) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        val remainingSec = (5.0f - skipState.holdDurationSeconds).coerceAtLeast(0f)
                        Text(
                            text = "Hold 5s for Turbo (${String.format("%.1f", remainingSec)}s left)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

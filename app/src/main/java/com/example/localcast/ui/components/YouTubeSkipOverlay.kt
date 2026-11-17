package com.example.localcast.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanAccent

/**
 * YouTube-style left/right curved skip ripple overlay with sequentially animated triple chevrons
 * and spring-bouncing skip duration label (e.g. "+10 seconds", "+20 seconds", "-10 seconds").
 */
@Composable
fun YouTubeSkipOverlay(
    visible: Boolean,
    isForward: Boolean,
    accumulatedSeconds: Int,
    triggerId: Int,
    modifier: Modifier = Modifier
) {
    val rippleProgress = remember { Animatable(0f) }
    val textBounceScale = remember { Animatable(1f) }

    LaunchedEffect(triggerId, accumulatedSeconds, visible) {
        if (visible && triggerId > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(triggerId, accumulatedSeconds) {
        if (visible && triggerId > 0) {
            textBounceScale.snapTo(1.26f)
            textBounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val chevronTransition = rememberInfiniteTransition(label = "yt_skip_chevrons")
    val wavePhase by chevronTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 660, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chevron_wave_phase"
    )

    AnimatedVisibility(
        visible = visible && accumulatedSeconds > 0,
        enter = fadeIn(animationSpec = tween(130)),
        exit = fadeOut(animationSpec = tween(260)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("youtube_skip_overlay")
        ) {
            val sideAlignment = if (isForward) Alignment.CenterEnd else Alignment.CenterStart

            Box(
                modifier = Modifier
                    .align(sideAlignment)
                    .fillMaxWidth(0.46f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                // Curved YouTube-like half-ellipse backdrop + expanding circular ripple wave
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val centerY = h / 2f

                    val curvedClip = Path().apply {
                        if (isForward) {
                            moveTo(w, 0f)
                            lineTo(w * 0.24f, 0f)
                            quadraticTo(
                                -w * 0.14f,
                                centerY,
                                w * 0.24f,
                                h
                            )
                            lineTo(w, h)
                            close()
                        } else {
                            moveTo(0f, 0f)
                            lineTo(w * 0.76f, 0f)
                            quadraticTo(
                                w * 1.14f,
                                centerY,
                                w * 0.76f,
                                h
                            )
                            lineTo(0f, h)
                            close()
                        }
                    }

                    clipPath(curvedClip) {
                        val rippleCenter = Offset(
                            x = if (isForward) w * 0.58f else w * 0.42f,
                            y = centerY
                        )
                        val maxRadius = maxOf(w, h) * 0.95f

                        // Soft translucent curved backdrop
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    CyanAccent.copy(alpha = 0.10f),
                                    Color.White.copy(alpha = 0.08f)
                                ),
                                center = rippleCenter,
                                radius = maxRadius
                            )
                        )

                        // Expanding ripple wave on each skip tap
                        val p = rippleProgress.value
                        if (p > 0f && p < 1f) {
                            val currentRadius = maxRadius * (0.18f + 0.82f * p)
                            val waveAlpha = (1f - p) * 0.34f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = waveAlpha * 0.65f),
                                        CyanAccent.copy(alpha = waveAlpha),
                                        Color.Transparent
                                    ),
                                    center = rippleCenter,
                                    radius = currentRadius
                                ),
                                radius = currentRadius,
                                center = rippleCenter
                            )
                        }
                    }
                }

                // Triple animated chevron arrows + bounced skip duration text
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(
                        start = if (isForward) 20.dp else 0.dp,
                        end = if (!isForward) 20.dp else 0.dp
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0..2) {
                            // Forward animates left -> right (0, 1, 2); Rewind animates right -> left (2, 1, 0)
                            val orderIndex = if (isForward) i else (2 - i)
                            val dist = kotlin.math.abs(wavePhase - orderIndex.toFloat())
                            val wrappedDist = minOf(dist, kotlin.math.abs(wavePhase - (orderIndex + 3f)))
                            val intensity = (1f - (wrappedDist / 1.15f)).coerceIn(0.28f, 1f)

                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = intensity),
                                modifier = Modifier
                                    .size(30.dp)
                                    .graphicsLayer {
                                        rotationY = if (isForward) 0f else 180f
                                        val s = 0.88f + 0.24f * ((intensity - 0.28f) / 0.72f)
                                        scaleX = s
                                        scaleY = s
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val skipText = formatYouTubeSkipLabel(accumulatedSeconds, isForward)
                    Text(
                        text = skipText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            letterSpacing = 0.3.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.graphicsLayer {
                            scaleX = textBounceScale.value
                            scaleY = textBounceScale.value
                        }
                    )
                }
            }
        }
    }
}

private fun formatYouTubeSkipLabel(seconds: Int, isForward: Boolean): String {
    val prefix = if (isForward) "+" else "-"
    return if (seconds < 60) {
        "$prefix$seconds seconds"
    } else {
        val mins = seconds / 60
        val remSec = seconds % 60
        if (remSec == 0) "$prefix$mins min (${seconds}s)" else "$prefix${mins}m ${remSec}s"
    }
}

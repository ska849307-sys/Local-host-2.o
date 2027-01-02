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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.SurfaceOverlay
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.max

/**
 * YouTube-style half-screen curved dome + expanding touch ripple + sequential 3-chevron wave
 * animation + spring-popped accumulated seconds counter (+10s -> +20s -> +30s...).
 */
@Composable
fun YoutubeSkipEffectOverlay(
    visible: Boolean,
    isForward: Boolean,
    badgeText: String,
    targetTimeText: String?,
    triggerSeq: Int,
    tapOffset: Offset? = null,
    isTvLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Strip static arrow glyphs from TvSeekManager ("+10s  »»»" -> "+10s") since animated wave chevrons render them
    val cleanLabel = remember(badgeText) {
        badgeText.replace("»", "").replace("«", "").trim()
    }

    // Cache last visible values so AnimatedVisibility's fadeOut exit stays on the EXACT same side with its text
    var activeIsForward by remember { mutableStateOf(isForward) }
    var activeLabel by remember { mutableStateOf(cleanLabel) }
    var activeTargetTimeText by remember { mutableStateOf(targetTimeText) }
    var activeTapOffset by remember { mutableStateOf(tapOffset) }

    if (visible) {
        activeIsForward = isForward
        if (cleanLabel.isNotBlank()) activeLabel = cleanLabel
        activeTargetTimeText = targetTimeText
        activeTapOffset = tapOffset
    }

    if (isTvLayout) {
        SimpleTvSkipOverlay(
            visible = visible,
            isForward = activeIsForward,
            label = activeLabel,
            targetTimeText = activeTargetTimeText,
            triggerSeq = triggerSeq,
            modifier = modifier
        )
        return
    }

    val rippleProgress = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    // Trigger expanding circle ripple + elastic badge bounce on every skip tap/press
    LaunchedEffect(triggerSeq) {
        if (visible && triggerSeq > 0) {
            launch {
                rippleProgress.snapTo(0f)
                rippleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                )
            }
            launch {
                popScale.snapTo(1.22f)
                popScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    // Continuous 3-chevron wave phase (loops cleanly 0..3 while overlay is visible)
    val infiniteTransition = rememberInfiniteTransition(label = "yt_skip_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 660, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "yt_skip_wave_phase"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(100)),
        exit = fadeOut(animationSpec = tween(150)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val panelWidthFraction = if (isTvLayout) 0.40f else 0.48f
            // Half-screen YouTube curved oval dome + clipped expanding radial ripple
            Box(
                modifier = Modifier
                    .align(if (activeIsForward) Alignment.CenterEnd else Alignment.CenterStart)
                    .fillMaxHeight()
                    .fillMaxWidth(panelWidthFraction),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Signature curved inner arc (YouTube half-dome silhouette)
                    val domePath = Path().apply {
                        if (activeIsForward) {
                            moveTo(w, 0f)
                            lineTo(w * 0.24f, 0f)
                            quadraticTo(-w * 0.14f, h * 0.5f, w * 0.24f, h)
                            lineTo(w, h)
                            close()
                        } else {
                            moveTo(0f, 0f)
                            lineTo(w * 0.76f, 0f)
                            quadraticTo(w * 1.14f, h * 0.5f, w * 0.76f, h)
                            lineTo(0f, h)
                            close()
                        }
                    }

                    // Soft gradient fill inside curved arc
                    val scrimBrush = Brush.horizontalGradient(
                        colors = if (activeIsForward) {
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.18f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        }
                    )
                    drawPath(path = domePath, brush = scrimBrush)

                    // Subtle glowing arc rim for crisp separation over bright/dark video scenes
                    val arcBorderPath = Path().apply {
                        if (activeIsForward) {
                            moveTo(w * 0.24f, 0f)
                            quadraticTo(-w * 0.14f, h * 0.5f, w * 0.24f, h)
                        } else {
                            moveTo(w * 0.76f, 0f)
                            quadraticTo(w * 1.14f, h * 0.5f, w * 0.76f, h)
                        }
                    }
                    drawPath(
                        path = arcBorderPath,
                        color = Color.White.copy(alpha = 0.16f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Circular expanding touch ripple clipped cleanly inside the curved dome
                    clipPath(path = domePath) {
                        val t = rippleProgress.value
                        val origin = if (activeTapOffset != null) {
                            val tap = activeTapOffset!!
                            val localX = if (activeIsForward) {
                                val panelStart = (w / panelWidthFraction) - w
                                (tap.x - panelStart).coerceIn(w * 0.12f, w * 0.88f)
                            } else {
                                tap.x.coerceIn(w * 0.12f, w * 0.88f)
                            }
                            Offset(localX, tap.y.coerceIn(h * 0.12f, h * 0.88f))
                        } else {
                            Offset(if (activeIsForward) w * 0.55f else w * 0.45f, h * 0.5f)
                        }

                        val maxR = max(w, h) * 0.92f
                        val currentR = maxR * (0.18f + 0.82f * t)
                        val rippleAlpha = (1f - t).coerceIn(0f, 1f)

                        if (rippleAlpha > 0.01f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.26f * rippleAlpha),
                                        CyanAccent.copy(alpha = 0.12f * rippleAlpha),
                                        Color.Transparent
                                    ),
                                    center = origin,
                                    radius = currentR.coerceAtLeast(1f)
                                ),
                                radius = currentR,
                                center = origin
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.24f * rippleAlpha),
                                radius = currentR * 0.72f,
                                center = origin,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }

                // Foreground Content inside Curved Arc: Staggered 3 Chevrons + Popped Skip Seconds + Target Timestamp
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = if (isTvLayout) 28.dp else 18.dp)
                ) {
                    // 3 Sequential Animated Chevrons (▸ ▸ ▸ or ◂ ◂ ◂)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (isTvLayout) 8.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (index in 0..2) {
                            // Forward lights up 0 -> 1 -> 2; Rewind lights up 2 -> 1 -> 0
                            val orderedIdx = if (activeIsForward) index else (2 - index)
                            val distance = ((wavePhase - orderedIdx + 3f) % 3f)
                            val activeFactor = when {
                                distance < 1f -> 1f - distance * 0.65f
                                distance > 2.2f -> (distance - 2.2f) / 0.8f * 0.65f
                                else -> 0.28f
                            }.coerceIn(0.28f, 1f)

                            YoutubeSkipChevron(
                                pointingRight = activeIsForward,
                                alpha = activeFactor,
                                scale = 0.92f + 0.16f * activeFactor,
                                sizeDp = if (isTvLayout) 26 else 20
                            )
                        }
                    }

                    Spacer(Modifier.height(if (isTvLayout) 12.dp else 8.dp))

                    // Bold Accumulated Delta Text (+10s, +20s, +30s...) with Elastic Pop
                    Text(
                        text = activeLabel,
                        style = (if (isTvLayout) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge).copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.graphicsLayer {
                            scaleX = popScale.value
                            scaleY = popScale.value
                        }
                    )

                    // Sleek Target Time Pill (e.g. "01:40 / 28:10")
                    val shownTime = activeTargetTimeText
                    if (!shownTime.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = shownTime,
                                style = (if (isTvLayout) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium).copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = CyanAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean, minimal frosted-pill skip indicator designed for 10-foot Android TV playback.
 * Leaves the center frame and bottom subtitles completely unobstructed and uses only
 * GPU-accelerated alpha/scale/translation transforms (zero Canvas or infinite loops).
 */
@Composable
private fun SimpleTvSkipOverlay(
    visible: Boolean,
    isForward: Boolean,
    label: String,
    targetTimeText: String?,
    triggerSeq: Int,
    modifier: Modifier = Modifier
) {
    val nudgePx = remember { Animatable(0f) }
    val labelScale = remember { Animatable(1f) }
    val nudgeDistancePx = with(LocalDensity.current) { 10.dp.toPx() }

    LaunchedEffect(triggerSeq) {
        if (visible && triggerSeq > 0) {
            val dir = if (isForward) 1f else -1f
            launch {
                nudgePx.snapTo(dir * nudgeDistancePx)
                nudgePx.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                labelScale.snapTo(1.08f)
                labelScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(110)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(140, easing = FastOutSlowInEasing)
            ),
            exit = fadeOut(animationSpec = tween(180)) + scaleOut(
                targetScale = 0.95f,
                animationSpec = tween(180)
            ),
            modifier = Modifier
                .align(if (isForward) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = 64.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .graphicsLayer {
                        translationX = nudgePx.value
                    }
                    .clip(RoundedCornerShape(50))
                    .background(SurfaceOverlay.copy(alpha = 0.86f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                val iconBadge: @Composable () -> Unit = {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = if (isForward) Icons.Default.FastForward else Icons.Default.FastRewind,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                val textBlock: @Composable () -> Unit = {
                    Column(
                        horizontalAlignment = if (isForward) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = TextPrimary,
                            modifier = Modifier.graphicsLayer {
                                scaleX = labelScale.value
                                scaleY = labelScale.value
                            }
                        )
                        if (!targetTimeText.isNullOrBlank()) {
                            Text(
                                text = targetTimeText,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (isForward) {
                    textBlock()
                    iconBadge()
                } else {
                    iconBadge()
                    textBlock()
                }
            }
        }
    }
}

@Composable
private fun YoutubeSkipChevron(
    pointingRight: Boolean,
    alpha: Float,
    scale: Float,
    sizeDp: Int
) {
    Canvas(
        modifier = Modifier
            .size(sizeDp.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            if (pointingRight) {
                moveTo(w * 0.18f, h * 0.14f)
                lineTo(w * 0.86f, h * 0.50f)
                lineTo(w * 0.18f, h * 0.86f)
                close()
            } else {
                moveTo(w * 0.82f, h * 0.14f)
                lineTo(w * 0.14f, h * 0.50f)
                lineTo(w * 0.82f, h * 0.86f)
                close()
            }
        }
        drawPath(
            path = path,
            color = Color.White
        )
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
    }
}
